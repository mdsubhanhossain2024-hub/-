package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * On-device Bangla Text-to-Speech manager using Android's built-in TTS engine.
 * Prioritizes bn-BD (Bangladesh), falling back to bn-IN (West Bengal) if needed.
 */
class BanglaVoiceManager(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isBanglaReady = false

    private val _isBanglaAvailable = MutableStateFlow(true)
    val isBanglaAvailable: StateFlow<Boolean> = _isBanglaAvailable.asStateFlow()

    private val _activeTag = MutableStateFlow<String?>(null)
    val activeTag: StateFlow<String?> = _activeTag.asStateFlow()

    private var pendingText: Pair<String, String?>? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureBanglaLocale()
                isInitialized = true
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        _activeTag.value = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _activeTag.value = null
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _activeTag.value = null
                    }
                })
                pendingText?.let { (text, tag) ->
                    pendingText = null
                    speakInternal(text, tag, flush = true)
                }
            } else {
                isBanglaReady = false
                _isBanglaAvailable.value = false
            }
        }
    }

    private fun configureBanglaLocale() {
        val engine = tts ?: return
        val candidates = listOf(
            Locale("bn", "BD"),
            Locale("bn", "IN"),
            Locale("bn")
        )
        for (locale in candidates) {
            val result = engine.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isBanglaReady = true
                _isBanglaAvailable.value = true
                // Prefer a matching Bangla voice when multiple voices exist
                val matchedVoice = engine.voices?.firstOrNull { voice ->
                    voice.locale.language.equals("bn", ignoreCase = true) &&
                        !voice.isNetworkConnectionRequired
                } ?: engine.voices?.firstOrNull { voice ->
                    voice.locale.language.equals("bn", ignoreCase = true)
                }
                if (matchedVoice != null) {
                    engine.voice = matchedVoice
                }
                return
            }
        }
        isBanglaReady = false
        _isBanglaAvailable.value = false
    }

    fun speak(text: String, tag: String? = null, flush: Boolean = true) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (!isInitialized) {
            pendingText = clean to tag
            return
        }
        speakInternal(clean, tag, flush)
    }

    private fun speakInternal(text: String, tag: String?, flush: Boolean) {
        val engine = tts ?: return
        if (!isBanglaReady) {
            configureBanglaLocale()
            if (!isBanglaReady) return
        }
        _activeTag.value = tag
        val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val utteranceId = tag ?: "jtv_${UUID.randomUUID().toString().take(8)}"
        engine.speak(text, queueMode, null, utteranceId)
    }

    fun stop() {
        pendingText = null
        _activeTag.value = null
        runCatching { tts?.stop() }
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
