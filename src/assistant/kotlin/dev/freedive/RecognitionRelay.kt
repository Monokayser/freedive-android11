package dev.freedive

import android.content.Intent
import android.os.Bundle
import android.os.RemoteException
import android.speech.RecognitionListener
import android.speech.RecognitionService
import android.speech.SpeechRecognizer

/**
 * Android 11 replaces the default speech recognizer with the one named by the chosen assistant.
 * Pass other apps' requests to the recognizer that came with the phone so their voice input keeps working.
 * Android checks the caller's microphone permission first. Freedive does not read or keep the audio or text.
 */
class RecognitionRelay : RecognitionService() {
    private var recognizer: SpeechRecognizer? = null

    override fun onStartListening(intent: Intent, listener: Callback) {
        release()
        val engine = systemRecognizer() ?: return listener.send { error(SpeechRecognizer.ERROR_CLIENT) }
        try {
            val next = SpeechRecognizer.createSpeechRecognizer(this, engine)
            recognizer = next
            next.setRecognitionListener(Relay(next, listener))
            next.startListening(intent)
        } catch (_: RuntimeException) {
            release()
            listener.send { error(SpeechRecognizer.ERROR_CLIENT) }
        }
    }

    override fun onStopListening(listener: Callback) {
        recognizer?.stopListening()
    }

    override fun onCancel(listener: Callback) = release()

    override fun onDestroy() {
        release()
        super.onDestroy()
    }

    private fun release() {
        val old = recognizer ?: return
        recognizer = null
        try {
            old.destroy()
        } catch (_: RuntimeException) {
            // The recognizer can disconnect while stopping.
        }
    }

    private fun Callback.send(event: Callback.() -> Unit) {
        try {
            event()
        } catch (_: RemoteException) {
            release()
        }
    }

    private inner class Relay(val source: SpeechRecognizer, val client: Callback) : RecognitionListener {
        private fun pass(last: Boolean = false, event: Callback.() -> Unit) {
            // A cancelled recognizer can still deliver a queued event.
            if (recognizer !== source) return
            if (last) release()
            client.send(event)
        }

        override fun onReadyForSpeech(params: Bundle?) = pass { readyForSpeech(params ?: Bundle()) }
        override fun onBeginningOfSpeech() = pass { beginningOfSpeech() }
        override fun onRmsChanged(rmsdB: Float) = pass { rmsChanged(rmsdB) }
        override fun onBufferReceived(buffer: ByteArray?) = pass { bufferReceived(buffer ?: return@pass) }
        override fun onEndOfSpeech() = pass { endOfSpeech() }
        override fun onPartialResults(results: Bundle?) = pass { partialResults(results ?: Bundle()) }
        override fun onResults(results: Bundle?) = pass(last = true) { results(results ?: Bundle()) }
        override fun onError(error: Int) = pass(last = true) { error(error) }
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }
}
