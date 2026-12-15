package ai.elimu.hesabu.speech

import ai.elimu.hesabu.counting.HindiNumberParser
import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService
import java.io.IOException

/**
 * Listens for Hindi number words using Vosk. Recognition runs entirely on the device, with a model
 * which is packaged in the app.
 *
 * Must only be called from the main thread.
 */
class HindiSpeechRecognizer(private val context: Context) {

    interface Listener {
        /** Everything heard so far in the current utterance. May still change. */
        fun onPartialResult(transcript: String)

        /** The final transcript of an utterance, after a short pause. Listening continues. */
        fun onUtterance(transcript: String)

        /** The microphone does not work at the moment. */
        fun onUnavailable()
    }

    private class Session(val recognizer: Recognizer, val speechService: SpeechService)

    private var model: Model? = null
    private var session: Session? = null
    private var isClosed = false

    /** Restricting recognition to these words makes it far more accurate. */
    private val grammar = JSONArray(HindiNumberParser.vocabulary + UNKNOWN_WORD).toString()

    /** Prepares the model, which takes a while the first time the app is opened. */
    fun load(onLoaded: () -> Unit, onFailed: () -> Unit) {
        StorageService.unpack(
            context,
            MODEL_ASSET_PATH,
            "model",
            { loadedModel ->
                if (isClosed) {
                    loadedModel.close()
                } else {
                    model = loadedModel
                    onLoaded()
                }
            },
            { exception ->
                Log.e(TAG, "Failed to load the speech recognition model", exception)
                onFailed()
            },
        )
    }

    /** Listens until [stop] is called. Requires the model to be loaded. */
    fun start(listener: Listener) {
        stop()

        val loadedModel = model
        if (loadedModel == null) {
            listener.onUnavailable()
            return
        }
        var recognizer: Recognizer? = null
        try {
            recognizer = Recognizer(loadedModel, SAMPLE_RATE, grammar)
            val speechService = SpeechService(recognizer, SAMPLE_RATE)
            val newSession = Session(recognizer, speechService)
            session = newSession
            speechService.startListening(SessionListener(newSession, listener))
        } catch (e: IOException) {
            Log.e(TAG, "Failed to start listening", e)
            recognizer?.close()
            listener.onUnavailable()
        }
    }

    /** Cancels the current session, if any. Its listener receives no further calls. */
    fun stop() {
        val previous = session ?: return
        session = null
        previous.speechService.cancel()
        previous.speechService.shutdown()
        previous.recognizer.close()
    }

    fun close() {
        isClosed = true
        stop()
        model?.close()
        model = null
    }

    private inner class SessionListener(
        private val owner: Session,
        private val listener: Listener,
    ) : RecognitionListener {

        // Results which were already queued when the session was stopped are dropped
        private val isCurrent get() = session === owner

        override fun onPartialResult(hypothesis: String) = deliver(hypothesis, "partial", listener::onPartialResult)

        override fun onResult(hypothesis: String) = deliver(hypothesis, "text", listener::onUtterance)

        override fun onFinalResult(hypothesis: String) = deliver(hypothesis, "text", listener::onUtterance)

        override fun onError(exception: Exception) {
            if (!isCurrent) return
            Log.e(TAG, "Speech recognition error", exception)
            stop()
            listener.onUnavailable()
        }

        override fun onTimeout() = Unit

        private fun deliver(hypothesis: String, key: String, callback: (String) -> Unit) {
            if (!isCurrent) return
            val transcript = JSONObject(hypothesis).optString(key)
            if (transcript.isNotBlank()) callback(transcript)
        }
    }

    private companion object {
        const val TAG = "HindiSpeechRecognizer"
        const val MODEL_ASSET_PATH = "model-hi"
        const val UNKNOWN_WORD = "[unk]"
        const val SAMPLE_RATE = 16_000f
    }
}
