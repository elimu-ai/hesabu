package ai.elimu.hesabu.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Speaks Hindi clearly and slowly, using the device's Text-to-Speech engine. */
class HindiSpeaker(context: Context) {

    private val isReady = CompletableDeferred<Boolean>()
    private val utterances = ConcurrentHashMap<String, CompletableDeferred<Unit>>()
    private var nextUtteranceId = 0

    private val textToSpeech = TextToSpeech(context.applicationContext) { status ->
        isReady.complete(status == TextToSpeech.SUCCESS)
    }

    init {
        textToSpeech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) = Unit

            override fun onDone(utteranceId: String) = finish(utteranceId)

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String) = finish(utteranceId)

            override fun onStop(utteranceId: String, interrupted: Boolean) = finish(utteranceId)
        })
    }

    private fun finish(utteranceId: String) {
        utterances.remove(utteranceId)?.complete(Unit)
    }

    /** Suspends until [text] has been spoken. */
    suspend fun speak(text: String) {
        val ready = withTimeoutOrNull(INIT_TIMEOUT_MILLIS) { isReady.await() } ?: false
        if (!ready || textToSpeech.setLanguage(HINDI) < TextToSpeech.LANG_AVAILABLE) {
            // Without a Hindi voice, pause so that the animations still play at a readable pace
            delay(SILENT_PAUSE_MILLIS)
            return
        }
        textToSpeech.setSpeechRate(SPEECH_RATE)

        val utteranceId = "utterance-${nextUtteranceId++}"
        val done = CompletableDeferred<Unit>()
        utterances[utteranceId] = done
        if (textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) == TextToSpeech.ERROR) {
            finish(utteranceId)
        }
        withTimeoutOrNull(UTTERANCE_TIMEOUT_MILLIS) { done.await() }
    }

    fun stop() {
        textToSpeech.stop()
    }

    fun shutdown() {
        textToSpeech.shutdown()
    }

    private companion object {
        val HINDI = Locale("hi", "IN")
        const val SPEECH_RATE = 0.7f
        const val INIT_TIMEOUT_MILLIS = 5_000L
        const val UTTERANCE_TIMEOUT_MILLIS = 10_000L
        const val SILENT_PAUSE_MILLIS = 800L
    }
}
