package ai.elimu.hesabu.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Listens for Hindi speech using the recognizer built into Android. The on-device recognizer is
 * used when possible, so that it works offline and the child's voice stays on the device.
 *
 * Must only be called from the main thread.
 */
class HindiSpeechRecognizer(private val context: Context) {

    interface Listener {
        /** The alternative transcripts of everything heard so far in this session. */
        fun onPartialResult(transcripts: List<String>)

        /** The session ended. [transcripts] is empty if no speech was recognized. */
        fun onSessionEnd(transcripts: List<String>)

        /** Speech recognition does not work on this device at the moment. */
        fun onUnavailable()
    }

    private var recognizer: SpeechRecognizer? = null
    private var useOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    fun start(listener: Listener) {
        stop()

        val newRecognizer = when {
            useOnDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            SpeechRecognizer.isRecognitionAvailable(context) ->
                SpeechRecognizer.createSpeechRecognizer(context)
            else -> {
                listener.onUnavailable()
                return
            }
        }
        recognizer = newRecognizer
        newRecognizer.setRecognitionListener(SessionListener(newRecognizer, listener))
        newRecognizer.startListening(
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        )
    }

    /** Cancels the current session, if any. Its listener receives no further calls. */
    fun stop() {
        val previous = recognizer ?: return
        recognizer = null
        previous.cancel()
        previous.destroy()
    }

    private inner class SessionListener(
        private val session: SpeechRecognizer,
        private val listener: Listener,
    ) : RecognitionListener {

        // Some recognizers end with an empty result, even after returning partial results
        private var lastPartial = emptyList<String>()

        private val isCurrent get() = recognizer === session

        override fun onPartialResults(partialResults: Bundle) {
            val transcripts = partialResults.transcripts()
            if (!isCurrent || transcripts.isEmpty()) return
            lastPartial = transcripts
            listener.onPartialResult(transcripts)
        }

        override fun onResults(results: Bundle) {
            if (!isCurrent) return
            stop()
            listener.onSessionEnd(results.transcripts().ifEmpty { lastPartial })
        }

        override fun onError(error: Int) {
            if (!isCurrent) return
            Log.w(TAG, "Speech recognition error: $error")
            stop()
            when {
                error == SpeechRecognizer.ERROR_NO_MATCH ||
                    error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> listener.onSessionEnd(lastPartial)
                // The on-device recognizer may not have Hindi installed
                useOnDevice && (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) -> {
                    useOnDevice = false
                    start(listener)
                }
                else -> listener.onUnavailable()
            }
        }

        private fun Bundle.transcripts(): List<String> =
            getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                .filter { it.isNotBlank() }

        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private companion object {
        const val TAG = "HindiSpeechRecognizer"
    }
}
