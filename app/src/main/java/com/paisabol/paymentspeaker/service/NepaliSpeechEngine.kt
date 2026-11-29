package com.paisabol.paymentspeaker.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.paisabol.paymentspeaker.model.SpeechLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue

data class TtsStatus(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeLocaleTag: String = "ne-NP",
    val errorMessage: String? = null,
    val lastSpokenText: String? = null
)

class NepaliSpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager

    private val lock = Any()
    private val ttsExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()
    private var tts: TextToSpeech? = null
    private var initialized = false
    private var initializing = false

    private data class QueuedSpeech(
        val text: String,
        val language: SpeechLanguage,
        val speechRate: Float,
        val boostVolume: Boolean,
        val flush: Boolean,
        val retried: Boolean = false
    )

    private val pendingQueue = ConcurrentLinkedQueue<QueuedSpeech>()
    private val activeUtteranceIds = mutableSetOf<String>()
    private var previousVolume: Int? = null
    private var activeFocusRequest: AudioFocusRequest? = null
    private var activeWakeLock: PowerManager.WakeLock? = null

    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    init {
        initEngineLocked()
    }

    private fun initEngineLocked() {
        if (initializing) return
        initializing = true
        initialized = false
        runCatching {
            tts = TextToSpeech(appContext, this)
        }.onFailure {
            initializing = false
            initialized = false
            tts = null
            _status.value = _status.value.copy(
                isReady = false,
                isSpeaking = false,
                errorMessage = "Text-to-speech engine unavailable on this device"
            )
        }
    }

    fun reinitializeIfNeeded() {
        ttsExecutor.execute {
            synchronized(lock) {
                if (!initialized && !initializing) {
                    initEngineLocked()
                }
            }
        }
    }

    override fun onInit(status: Int) {
        ttsExecutor.execute {
            synchronized(lock) {
                initializing = false
                val engine = tts
                if (status == TextToSpeech.SUCCESS && engine != null) {
                    engine.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            synchronized(lock) {
                                _status.value = _status.value.copy(isSpeaking = true, errorMessage = null)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            onUtteranceFinished(utteranceId)
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            onUtteranceFinished(utteranceId)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            onUtteranceFinished(utteranceId)
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            onUtteranceFinished(utteranceId)
                        }
                    })
                    initialized = true
                    val detectedLocale = detectPreferredLocaleTag(engine)
                    _status.value = _status.value.copy(
                        isReady = true,
                        activeLocaleTag = detectedLocale,
                        errorMessage = null
                    )
                    drainQueueLocked()
                } else {
                    initialized = false
                    runCatching { tts?.shutdown() }
                    tts = null
                    pendingQueue.clear()
                    _status.value = _status.value.copy(
                        isReady = false,
                        isSpeaking = false,
                        errorMessage = "Install Google Speech Services or enable a TTS voice in settings"
                    )
                }
            }
        }
    }

    fun speak(
        text: String,
        language: SpeechLanguage,
        speechRate: Float = 0.95f,
        boostVolume: Boolean = true,
        flush: Boolean = false
    ) {
        if (text.isBlank()) return
        val item = QueuedSpeech(text, language, speechRate, boostVolume, flush)
        ttsExecutor.execute {
            synchronized(lock) {
                if (!initialized || tts == null) {
                    if (flush) pendingQueue.clear()
                    while (pendingQueue.size >= MAX_PENDING_ITEMS) {
                        pendingQueue.poll()
                    }
                    pendingQueue.add(item)
                    if (!initializing) {
                        initEngineLocked()
                    }
                    return@execute
                }
                speakInternalLocked(item)
            }
        }
    }

    private fun drainQueueLocked() {
        while (true) {
            val next = pendingQueue.poll() ?: break
            speakInternalLocked(next)
        }
    }

    private fun speakInternalLocked(item: QueuedSpeech) {
        val engine = tts ?: return

        val (effectiveText, appliedLocale) = configureLocaleAndGetText(engine, item.text, item.language)
        engine.setSpeechRate(item.speechRate.coerceIn(0.65f, 1.35f))
        engine.setPitch(1.0f)

        val utteranceId = "pb_${UUID.randomUUID()}"
        if (item.flush) {
            activeUtteranceIds.clear()
        }
        activeUtteranceIds.add(utteranceId)
        acquireAudioAndWakeLockLocked(item.boostVolume)

        _status.value = _status.value.copy(
            isReady = true,
            isSpeaking = true,
            activeLocaleTag = appliedLocale,
            lastSpokenText = effectiveText,
            errorMessage = null
        )

        val params = Bundle().apply {
            putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val queueMode = if (item.flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val result = runCatching {
            engine.speak(effectiveText, queueMode, params, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (result == TextToSpeech.ERROR) {
            activeUtteranceIds.remove(utteranceId)
            if (activeUtteranceIds.isEmpty()) {
                releaseAudioAndWakeLockLocked()
                _status.value = _status.value.copy(isSpeaking = false)
            }
            // Recover automatically once if the system TTS binder died after long background uptime
            if (!item.retried) {
                runCatching { tts?.shutdown() }
                tts = null
                initialized = false
                initializing = false
                pendingQueue.add(item.copy(retried = true))
                initEngineLocked()
            } else {
                _status.value = _status.value.copy(
                    errorMessage = "Could not speak right now. Check TTS voice settings."
                )
            }
        }
    }

    private fun onUtteranceFinished(utteranceId: String?) {
        synchronized(lock) {
            if (utteranceId != null) {
                activeUtteranceIds.remove(utteranceId)
            } else {
                activeUtteranceIds.clear()
            }
            if (activeUtteranceIds.isEmpty()) {
                releaseAudioAndWakeLockLocked()
                _status.value = _status.value.copy(isSpeaking = false)
            }
        }
    }

    private fun detectPreferredLocaleTag(engine: TextToSpeech): String {
        val nepaliLocale = Locale.Builder().setLanguage("ne").setRegion("NP").build()
        val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
        val indianEnglishLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
        return when {
            engine.isLanguageAvailable(nepaliLocale) >= TextToSpeech.LANG_AVAILABLE -> "ne-NP"
            engine.isLanguageAvailable(hindiLocale) >= TextToSpeech.LANG_AVAILABLE -> "hi-IN"
            engine.isLanguageAvailable(indianEnglishLocale) >= TextToSpeech.LANG_AVAILABLE -> "en-IN"
            else -> Locale.getDefault().toLanguageTag()
        }
    }

    private fun configureLocaleAndGetText(
        engine: TextToSpeech,
        text: String,
        language: SpeechLanguage
    ): Pair<String, String> {
        val nepaliLocale = Locale.Builder().setLanguage("ne").setRegion("NP").build()
        val hindiLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
        val indianEnglishLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

        return when (language) {
            SpeechLanguage.NEPALI -> {
                when {
                    trySetLocale(engine, nepaliLocale) -> text to "ne-NP"
                    trySetLocale(engine, hindiLocale) -> text to "hi-IN"
                    else -> {
                        val tag = when {
                            trySetLocale(engine, indianEnglishLocale) -> "en-IN"
                            trySetLocale(engine, Locale.US) -> "en-US"
                            else -> {
                                trySetLocale(engine, Locale.getDefault())
                                Locale.getDefault().toLanguageTag()
                            }
                        }
                        transliterateBasicNepaliFallback(text) to tag
                    }
                }
            }
            SpeechLanguage.ROMAN_NEPALI, SpeechLanguage.ENGLISH -> {
                val tag = when {
                    trySetLocale(engine, indianEnglishLocale) -> "en-IN"
                    trySetLocale(engine, Locale.US) -> "en-US"
                    else -> {
                        trySetLocale(engine, Locale.getDefault())
                        Locale.getDefault().toLanguageTag()
                    }
                }
                text to tag
            }
        }
    }

    private fun trySetLocale(engine: TextToSpeech, locale: Locale): Boolean {
        val avail = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (avail < TextToSpeech.LANG_AVAILABLE) return false
        val applied = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        return applied >= TextToSpeech.LANG_AVAILABLE
    }

    private fun transliterateBasicNepaliFallback(devanagari: String): String {
        val asciiDigits = com.paisabol.paymentspeaker.domain.PaymentParser.convertDevanagariDigits(devanagari)
        return asciiDigits
            .replace("ई-सेवा मार्फत", "eSewa bata")
            .replace("खल्ती मार्फत", "Khalti bata")
            .replace("आइएमई पे मार्फत", "IME Pay bata")
            .replace("फोनपे मार्फत", "Fonepay bata")
            .replace("कनेक्ट आइपिएस मार्फत", "ConnectIPS bata")
            .replace("बैंक मार्फत", "Bank bata")
            .replace("रुपैयाँ", "rupaiya")
            .replace("पैसा", "paisa")
            .replace("प्राप्त भयो", "prapta bhayo")
    }

    private fun acquireAudioAndWakeLockLocked(boostVolume: Boolean) {
        if (activeWakeLock == null || activeWakeLock?.isHeld == false) {
            activeWakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "PaisaBol::PaymentSpeakerWakeLock"
            ).apply {
                setReferenceCounted(false)
                acquire(15_000L)
            }
        } else {
            runCatching { activeWakeLock?.acquire(15_000L) }
        }

        if (activeFocusRequest == null) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setWillPauseWhenDucked(false)
                .build()
            activeFocusRequest = request
            runCatching { audioManager.requestAudioFocus(request) }
        }

        if (boostVolume && previousVolume == null) {
            runCatching {
                val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val target = (max * 0.90f).toInt().coerceAtLeast(current)
                if (target > current) {
                    previousVolume = current
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                }
            }
        }
    }

    private fun releaseAudioAndWakeLockLocked() {
        previousVolume?.let { prev ->
            runCatching {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, prev, 0)
            }
            previousVolume = null
        }
        activeFocusRequest?.let { req ->
            runCatching { audioManager.abandonAudioFocusRequest(req) }
            activeFocusRequest = null
        }
        activeWakeLock?.let { wl ->
            if (wl.isHeld) {
                runCatching { wl.release() }
            }
            activeWakeLock = null
        }
    }

    fun stopSpeaking() {
        _status.value = _status.value.copy(isSpeaking = false)
        ttsExecutor.execute {
            synchronized(lock) {
                pendingQueue.clear()
                activeUtteranceIds.clear()
                runCatching { tts?.stop() }
                releaseAudioAndWakeLockLocked()
                _status.value = _status.value.copy(isSpeaking = false)
            }
        }
    }

    fun shutdown() {
        synchronized(lock) {
            pendingQueue.clear()
            activeUtteranceIds.clear()
            releaseAudioAndWakeLockLocked()
            runCatching { tts?.stop() }
            runCatching { tts?.shutdown() }
            tts = null
            initialized = false
            initializing = false
            _status.value = _status.value.copy(isReady = false, isSpeaking = false)
        }
    }

    companion object {
        private const val MAX_PENDING_ITEMS = 10
    }
}
