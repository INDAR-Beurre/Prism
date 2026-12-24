package app.prism.data

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import app.prism.core.model.ProviderId
import java.util.Locale

/**
 * Wraps Android's built-in TextToSpeech engine to read a lane's answer aloud.
 * Exposes [speaking] state via callback so UI reflects active speech playback.
 */
class TtsController(context: Context, private val onSpeakingChange: (ProviderId?) -> Unit) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: Pair<ProviderId, String>? = null
    @Volatile var currentProvider: ProviderId? = null
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    tts?.language = Locale.US
                    val toSpeak = pending
                    pending = null
                    if (toSpeak != null) startSpeech(toSpeak.first, toSpeak.second)
                }
            }
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (utteranceId != null) {
                        currentProvider = null
                        onSpeakingChange(null)
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    currentProvider = null
                    onSpeakingChange(null)
                }
            })
        } catch (_: Exception) {
            onSpeakingChange(null)
        }
    }

    fun speakOrStop(provider: ProviderId, text: String) {
        if (currentProvider == provider) {
            stop()
            return
        }
        if (text.isBlank()) return
        if (ready && tts != null) startSpeech(provider, text) else pending = provider to text
    }

    private fun startSpeech(provider: ProviderId, text: String) {
        currentProvider = provider
        onSpeakingChange(provider)
        try {
            tts?.stop()
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "prism_${provider.name}")
        } catch (_: Exception) {
            currentProvider = null
            onSpeakingChange(null)
        }
    }

    fun stop() {
        pending = null
        try { tts?.stop() } catch (_: Exception) {}
        currentProvider = null
        onSpeakingChange(null)
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
    }
}
