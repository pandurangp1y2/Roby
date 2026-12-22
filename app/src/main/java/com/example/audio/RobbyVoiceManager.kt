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

    private var marathiLocale: Locale = Locale.forLanguageTag("mr-IN")
    private var englishLocale: Locale = Locale.forLanguageTag("en-IN")
    private var activeUtteranceCount = 0
    private var listenStartTimeMs = 0L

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

        val mr = Locale.forLanguageTag("mr-IN")
        val hi = Locale.forLanguageTag("hi-IN")
        marathiLocale = when {
            isLocaleUsable(engine, mr) -> mr
            isLocaleUsable(engine, hi) -> hi
            else -> Locale.getDefault()
        }

        val enIn = Locale.forLanguageTag("en-IN")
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

    fun speakIntroAndEnglish(marathiIntro: String, englishSentence: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = marathiLocale
        engine.setSpeechRate(0.92f)
        engine.setPitch(1.04f)
        val id1 = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(marathiIntro, TextToSpeech.QUEUE_FLUSH, null, id1)
        engine.playSilentUtterance(280L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")

        engine.language = englishLocale
        engine.setSpeechRate(0.8f)
        engine.setPitch(1.02f)
        val id2 = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(englishSentence, TextToSpeech.QUEUE_ADD, null, id2)
    }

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

    fun speakMarathi(text: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = marathiLocale
        engine.setSpeechRate(0.92f)
        engine.setPitch(1.04f)
        val id = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun speakLetter(letter: Char) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        engine.language = englishLocale
        engine.setSpeechRate(0.75f)
        engine.setPitch(1.05f)
        val id = "letter_${utteranceCounter.incrementAndGet()}"
        engine.speak(letter.uppercaseChar().toString(), TextToSpeech.QUEUE_FLUSH, null, id)
    }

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

    /**
     * Shared RecognizerIntent builder — avoids strict EXTRA_PREFER_OFFLINE which fails instantly
     * on phones without downloaded mr-IN offline voice packs, and sets generous silence timeouts
     * so 2nd–4th grade kids have plenty of time to speak.
     */
    fun buildRecognizeIntent(mode: ListeningMode): Intent {
        val lang = when (mode) {
            ListeningMode.ASK_MARATHI -> "mr-IN"
            ListeningMode.PRACTICE_ENGLISH -> "en-IN"
            ListeningMode.NONE -> "mr-IN"
        }
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 5000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (mode == ListeningMode.ASK_MARATHI) {
                    "यादव सरांना मराठीत विचारा..."
                } else {
                    "आता मोठ्याने इंग्रजीत बोला..."
                }
            )
        }
    }

    fun startListening(
        mode: ListeningMode,
        onResults: (List<String>) -> Unit,
        onError: (String) -> Unit,
        onFallbackToSystemDialog: (ListeningMode) -> Unit
    ) {
        stopSpeaking()
        stopListening()

        if (!isSpeechRecognitionAvailable()) {
            onFallbackToSystemDialog(mode)
            return
        }

        activeResultCallback = onResults
        activeErrorCallback = onError
        _listeningMode.value = mode
        _audioLevel.value = 0.1f
        listenStartTimeMs = System.currentTimeMillis()

        val recognizer = runCatching {
            SpeechRecognizer.createSpeechRecognizer(context)
        }.getOrElse {
            _listeningMode.value = ListeningMode.NONE
            _audioLevel.value = 0f
            onFallbackToSystemDialog(mode)
            return
        }

        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _audioLevel.value = 0.18f
            }

            override fun onBeginningOfSpeech() {
                _audioLevel.value = 0.48f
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
                val elapsed = System.currentTimeMillis() - listenStartTimeMs
                val immediateSystemIssue = elapsed < 1800L && (
                    error == SpeechRecognizer.ERROR_CLIENT ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                        error == SpeechRecognizer.ERROR_SERVER ||
                        error == SpeechRecognizer.ERROR_SERVER_DISCONNECTED ||
                        error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                        error == SpeechRecognizer.ERROR_AUDIO ||
                        error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_NETWORK ||
                        error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                    )

                _listeningMode.value = ListeningMode.NONE
                _audioLevel.value = 0f
                val errCb = activeErrorCallback
                activeErrorCallback = null
                activeResultCallback = null

                if (immediateSystemIssue) {
                    // Seamlessly open Android's native Google Voice popup which works reliably
                    // on Oppo/Realme/Vivo/Xiaomi devices when headless recognition quits early!
                    onFallbackToSystemDialog(mode)
                    return
                }

                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "काही ऐकू आले नाही. पुन्हा मोठ्याने बोला!"
                    SpeechRecognizer.ERROR_AUDIO -> "मायक्रोफोन अडचण. पुन्हा प्रयत्न करा."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "मायक्रोफोनची परवानगी द्या."
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "या फोनवर मराठी आवाज पॅक उपलब्ध नाही. खाली लिहा!"
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "आवाज सेवेसाठी इंटरनेट तपासा किंवा खाली मराठीत लिहा!"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "एक क्षण थांबा आणि पुन्हा दाबा."
                    else -> "आवाज ओळखता आला नाही. पुन्हा प्रयत्न करा!"
                }
                errCb?.invoke(msg)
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

        runCatching {
            recognizer.startListening(buildRecognizeIntent(mode))
        }.onFailure {
            _listeningMode.value = ListeningMode.NONE
            _audioLevel.value = 0f
            onFallbackToSystemDialog(mode)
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
