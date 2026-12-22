package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class ListeningMode {
    NONE,
    ASK_MARATHI,
    PRACTICE_ENGLISH
}

class RobbyVoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private val utteranceCounter = AtomicInteger(0)

    private var marathiLocale: Locale = Locale("mr", "IN")
    private var englishLocale: Locale = Locale("en", "IN")
    private var activeUtteranceCount = 0

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _listeningMode = MutableStateFlow(ListeningMode.NONE)
    val listeningMode: StateFlow<ListeningMode> = _listeningMode.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _activeSpellingIndex = MutableStateFlow(-1)
    val activeSpellingIndex: StateFlow<Int> = _activeSpellingIndex.asStateFlow()

    private var activeResultCallback: ((List<String>) -> Unit)? = null
    private var activeErrorCallback: ((String) -> Unit)? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _ttsReady.value = false
            return
        }
        val engine = tts ?: return

        // Choose Marathi voice with graceful fallback to Hindi / default if mr-IN pack is absent
        val mr = Locale("mr", "IN")
        val hi = Locale("hi", "IN")
        marathiLocale = when {
            isLocaleUsable(engine, mr) -> mr
            isLocaleUsable(engine, hi) -> hi
            else -> Locale.getDefault()
        }

        // Choose Indian English voice with graceful fallback to US/UK
        val enIn = Locale("en", "IN")
        val enGb = Locale.UK
        englishLocale = when {
            isLocaleUsable(engine, enIn) -> enIn
            isLocaleUsable(engine, Locale.US) -> Locale.US
            isLocaleUsable(engine, enGb) -> enGb
            else -> Locale.ENGLISH
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                activeUtteranceCount++
                _isSpeaking.value = true
                if (utteranceId != null && utteranceId.startsWith("spell_letter_")) {
                    val idx = utteranceId.removePrefix("spell_letter_").substringBefore("_").toIntOrNull()
                    if (idx != null) _activeSpellingIndex.value = idx
                }
            }

            override fun onDone(utteranceId: String?) {
                activeUtteranceCount = (activeUtteranceCount - 1).coerceAtLeast(0)
                if (activeUtteranceCount == 0) {
                    _isSpeaking.value = false
                }
                if (utteranceId != null && utteranceId.startsWith("spell_word_end_")) {
                    _activeSpellingIndex.value = -1
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                activeUtteranceCount = (activeUtteranceCount - 1).coerceAtLeast(0)
                if (activeUtteranceCount == 0) {
                    _isSpeaking.value = false
                }
                _activeSpellingIndex.value = -1
            }
        })

        _ttsReady.value = true
    }

    private fun isLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val result = engine.isLanguageAvailable(locale)
        return result >= TextToSpeech.LANG_AVAILABLE
    }

    /**
     * Speaks encouraging Marathi intro (mr-IN), then the English sentence (en-IN, rate 0.8f).
     */
    fun speakIntroAndEnglish(marathiIntro: String, englishSentence: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = marathiLocale
        engine.setSpeechRate(0.92f)
        engine.setPitch(1.06f)
        val id1 = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(marathiIntro, TextToSpeech.QUEUE_FLUSH, null, id1)
        engine.playSilentUtterance(280L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")

        engine.language = englishLocale
        engine.setSpeechRate(0.8f)
        engine.setPitch(1.02f)
        val id2 = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(englishSentence, TextToSpeech.QUEUE_ADD, null, id2)
    }

    /**
     * Speaks only the English sentence at normal (0.8f) or slow (0.55f) speed.
     */
    fun speakEnglish(englishSentence: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = englishLocale
        engine.setSpeechRate(if (slow) 0.55f else 0.8f)
        engine.setPitch(1.02f)
        val id = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(englishSentence, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    /**
     * Speaks a short Marathi encouragement or greeting.
     */
    fun speakMarathi(text: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = marathiLocale
        engine.setSpeechRate(0.92f)
        engine.setPitch(1.06f)
        val id = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    /**
     * Speaks a single letter clearly.
     */
    fun speakLetter(letter: Char) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = englishLocale
        engine.setSpeechRate(0.75f)
        engine.setPitch(1.06f)
        val id = "letter_${utteranceCounter.incrementAndGet()}"
        engine.speak(letter.uppercaseChar().toString(), TextToSpeech.QUEUE_FLUSH, null, id)
    }

    /**
     * Spells a word letter-by-letter with visual index updates, then speaks the full word.
     */
    fun spellWordAloud(word: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        val clean = word.filter { it.isLetter() }
        if (clean.isEmpty()) return

        stopSpeaking()
        engine.language = englishLocale
        engine.setPitch(1.04f)
        engine.setSpeechRate(0.75f)

        clean.forEachIndexed { index, ch ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val id = "spell_letter_${index}_${utteranceCounter.incrementAndGet()}"
            engine.speak(ch.uppercaseChar().toString(), mode, null, id)
            engine.playSilentUtterance(180L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
        }

        engine.setSpeechRate(0.78f)
        val finalId = "spell_word_end_${utteranceCounter.incrementAndGet()}"
        engine.speak(clean, TextToSpeech.QUEUE_ADD, null, finalId)
    }

    fun stopSpeaking() {
        activeUtteranceCount = 0
        _isSpeaking.value = false
        _activeSpellingIndex.value = -1
        runCatching { tts?.stop() }
    }

    fun isSpeechRecognitionAvailable(): Boolean {
        return runCatching {
            SpeechRecognizer.isRecognitionAvailable(context)
        }.getOrDefault(false)
    }

    fun startListening(
        mode: ListeningMode,
        onResults: (List<String>) -> Unit,
        onError: (String) -> Unit
    ) {
        stopSpeaking()
        stopListening()

        if (!isSpeechRecognitionAvailable()) {
            onError("या फोनवर व्हॉइस सेवा उपलब्ध नाही. खाली मराठीत लिहा!")
            return
        }

        activeResultCallback = onResults
        activeErrorCallback = onError
        _listeningMode.value = mode
        _audioLevel.value = 0.1f

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _audioLevel.value = 0.15f
            }

            override fun onBeginningOfSpeech() {
                _audioLevel.value = 0.45f
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _audioLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                _audioLevel.value = 0f
            }

            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "काही ऐकू आले नाही. पुन्हा मोठ्याने बोला!"
                    SpeechRecognizer.ERROR_AUDIO -> "मायक्रोफोन अडचण. पुन्हा प्रयत्न करा."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "मायक्रोफोनची परवानगी द्या."
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "ऑफलाईन व्हॉइस पॅक नाही. खाली मराठीत लिहा!"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "एक क्षण थांबा आणि पुन्हा दाबा."
                    else -> "आवाज ओळखता आला नाही. पुन्हा प्रयत्न करा!"
                }
                _listeningMode.value = ListeningMode.NONE
                _audioLevel.value = 0f
                val cb = activeErrorCallback
                activeErrorCallback = null
                activeResultCallback = null
                cb?.invoke(msg)
            }

            override fun onResults(results: Bundle?) {
                val matches = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()
                _listeningMode.value = ListeningMode.NONE
                _audioLevel.value = 0f
                val cb = activeResultCallback
                activeErrorCallback = null
                activeResultCallback = null
                cb?.invoke(matches)
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val lang = when (mode) {
            ListeningMode.ASK_MARATHI -> "mr-IN"
            ListeningMode.PRACTICE_ENGLISH -> "en-IN"
            ListeningMode.NONE -> "mr-IN"
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (mode == ListeningMode.ASK_MARATHI) "मराठीत बोला..." else "इंग्रजीत बोला..."
            )
        }

        runCatching {
            recognizer.startListening(intent)
        }.onFailure {
            _listeningMode.value = ListeningMode.NONE
            _audioLevel.value = 0f
            onError("मायक्रोफोन सुरू करता आला नाही. खाली मराठीत लिहा!")
        }
    }

    fun stopListening() {
        _listeningMode.value = ListeningMode.NONE
        _audioLevel.value = 0f
        activeResultCallback = null
        activeErrorCallback = null
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching {
            tts?.shutdown()
        }
        tts = null
    }
}
