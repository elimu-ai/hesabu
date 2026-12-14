package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import ai.elimu.hesabu.counting.COUNTING_TASKS
import ai.elimu.hesabu.counting.CountingEvaluator
import ai.elimu.hesabu.mastery.Mastery
import ai.elimu.hesabu.mastery.MasteryStore
import ai.elimu.hesabu.mastery.unlockedTaskCount
import ai.elimu.hesabu.speech.HindiSpeaker
import ai.elimu.hesabu.speech.HindiSpeechRecognizer
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Phase {
    /** The robot is speaking, so the microphone is off to avoid hearing it. */
    ROBOT_TURN,
    READY,
    LISTENING,
    CELEBRATING,
}

data class CountingUiState(
    val masteries: List<Mastery>,
    val taskIndex: Int,
    val phase: Phase = Phase.ROBOT_TURN,
    /** The number of lit slots. */
    val counted: Int = 0,
    val isRobotTalking: Boolean = false,
    val isMicUnavailable: Boolean = false,
    /** The index of a task which was just unlocked. */
    val newlyUnlockedTask: Int? = null,
) {
    val task get() = COUNTING_TASKS[taskIndex]
    val unlockedCount get() = unlockedTaskCount(masteries)
}

class CountingViewModel(application: Application) : AndroidViewModel(application) {

    private val masteryStore = MasteryStore(application)
    private val speaker = HindiSpeaker(application)
    private val recognizer = HindiSpeechRecognizer(application)

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<CountingUiState> = _uiState.asStateFlow()

    private var robotJob: Job? = null

    /** Whether the robot has sounded out the numbers during the current attempt. */
    private var wasHelped = false

    /** The count reached before the current recognition session. */
    private var countedBeforeSession = 0
    private var silentSessions = 0

    private val state get() = _uiState.value

    private fun initialState(): CountingUiState {
        val masteries = COUNTING_TASKS.map { masteryStore.load(it) }
        // Continue with the most advanced task which has been unlocked
        return CountingUiState(masteries, taskIndex = unlockedTaskCount(masteries) - 1)
    }

    fun onStart() = beginTask(state.taskIndex)

    fun onStop() {
        robotJob?.cancel()
        recognizer.stop()
        speaker.stop()
    }

    fun onTaskSelected(index: Int) {
        if (index < state.unlockedCount && state.phase != Phase.CELEBRATING) {
            beginTask(index)
        }
    }

    fun onRobotTapped() {
        if (state.phase == Phase.READY || state.phase == Phase.LISTENING) {
            startRobotTurn { soundOut() }
        }
    }

    fun onMicTapped() {
        when (state.phase) {
            Phase.READY -> {
                _uiState.update { it.copy(phase = Phase.LISTENING, isMicUnavailable = false) }
                silentSessions = 0
                listen()
            }
            Phase.LISTENING -> {
                recognizer.stop()
                endAttempt()
            }
            else -> Unit
        }
    }

    fun onMicUnavailable() {
        recognizer.stop()
        _uiState.update { it.copy(phase = Phase.READY, isMicUnavailable = true) }
    }

    private fun beginTask(index: Int) {
        wasHelped = false
        _uiState.update {
            it.copy(taskIndex = index, counted = 0, newlyUnlockedTask = null)
        }
        startRobotTurn {
            say(string(R.string.spoken_prompt, numberWord(state.task.target)))
        }
    }

    /** Replaces whatever the robot or the microphone is doing, then hands over to the child. */
    private fun startRobotTurn(turn: suspend () -> Unit) {
        robotJob?.cancel()
        recognizer.stop()
        _uiState.update { it.copy(phase = Phase.ROBOT_TURN) }
        robotJob = viewModelScope.launch {
            turn()
            _uiState.update { it.copy(phase = Phase.READY) }
        }
    }

    /** The robot counts aloud, lighting up one slot per number. */
    private suspend fun soundOut() {
        wasHelped = true
        _uiState.update { it.copy(counted = 0) }
        for (number in 1..state.task.target) {
            _uiState.update { it.copy(counted = number) }
            say(numberWord(number))
            delay(PAUSE_BETWEEN_NUMBERS_MILLIS)
        }
        _uiState.update { it.copy(counted = 0) }
    }

    private fun listen() {
        countedBeforeSession = state.counted
        recognizer.start(object : HindiSpeechRecognizer.Listener {
            override fun onPartialResult(transcripts: List<String>) {
                // Only final results are judged as mistakes, as partial ones may still change
                val progress = evaluate(transcripts)
                _uiState.update { it.copy(counted = progress.counted) }
                if (progress.counted == state.task.target) succeed()
            }

            override fun onSessionEnd(transcripts: List<String>) {
                val progress = evaluate(transcripts)
                _uiState.update { it.copy(counted = progress.counted) }
                silentSessions =
                    if (progress.counted > countedBeforeSession) 0 else silentSessions + 1
                when {
                    progress.counted == state.task.target -> succeed()
                    progress.isWrong -> miss()
                    // Children may pause while counting, which ends the recognizer's session
                    silentSessions < MAX_SILENT_SESSIONS -> listen()
                    else -> endAttempt()
                }
            }

            override fun onUnavailable() = onMicUnavailable()
        })
    }

    private fun evaluate(transcripts: List<String>) =
        CountingEvaluator.evaluateBest(countedBeforeSession, state.task.target, transcripts)

    /** The child stopped before reaching the target. */
    private fun endAttempt() {
        // Saying nothing at all is not counted as a mistake
        if (state.counted > 0) miss() else _uiState.update { it.copy(phase = Phase.READY) }
    }

    private fun miss() {
        saveMastery(state.masteries[state.taskIndex].afterMistake())
        _uiState.update { it.copy(counted = 0) }
        startRobotTurn {
            say(string(R.string.spoken_try_again))
            soundOut()
        }
    }

    private fun succeed() {
        recognizer.stop()
        val unlockedBefore = state.unlockedCount
        saveMastery(state.masteries[state.taskIndex].afterSuccess(wasHelped))
        _uiState.update { it.copy(phase = Phase.CELEBRATING) }
        robotJob?.cancel()
        robotJob = viewModelScope.launch {
            say(string(R.string.spoken_praise))
            delay(CELEBRATION_MILLIS)
            val unlockedNow = state.unlockedCount
            if (unlockedNow > unlockedBefore) {
                _uiState.update { it.copy(newlyUnlockedTask = unlockedNow - 1) }
                delay(CELEBRATION_MILLIS)
                beginTask(unlockedNow - 1)
            } else {
                beginTask(state.taskIndex)
            }
        }
    }

    private fun saveMastery(mastery: Mastery) {
        val index = state.taskIndex
        masteryStore.save(COUNTING_TASKS[index], mastery)
        _uiState.update {
            it.copy(masteries = it.masteries.toMutableList().apply { set(index, mastery) })
        }
    }

    private suspend fun say(text: String) {
        _uiState.update { it.copy(isRobotTalking = true) }
        try {
            speaker.speak(text)
        } finally {
            _uiState.update { it.copy(isRobotTalking = false) }
        }
    }

    private fun string(id: Int, vararg args: Any) = getApplication<Application>().getString(id, *args)

    private fun numberWord(number: Int) =
        getApplication<Application>().resources.getStringArray(R.array.spoken_numbers)[number - 1]

    override fun onCleared() {
        recognizer.stop()
        speaker.shutdown()
    }

    private companion object {
        const val MAX_SILENT_SESSIONS = 2
        const val PAUSE_BETWEEN_NUMBERS_MILLIS = 400L
        const val CELEBRATION_MILLIS = 2_000L
    }
}
