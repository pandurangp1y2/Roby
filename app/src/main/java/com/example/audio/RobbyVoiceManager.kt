package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

enum class ListeningMode {
    NONE,
    ASK_MARATHI,
    PRACTICE_ENGLISH,
    ESSAY_MARATHI
}

class RobbyVoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private val utteranceCounter = AtomicInteger(0)

    private var marathiLocale: Locale = Locale.forLanguageTag("mr-IN")
    private var englishLocale: Locale = Locale.forLanguageTag("en-IN")
    private var marathiVoice: Voice? = null
    private var englishVoice: Voice? = null
    private var marathiIsNativeMale: Boolean = false
    private var englishIsNativeMale: Boolean = false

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

        // Actively choose male voices for "यादव सर" (preferring offline local voices!)
        val allVoices = runCatching { engine.voices?.toList() }.getOrNull().orEmpty()
        val mrPick = pickPreferredMaleVoice(allVoices, marathiLocale, MARATHI_MALE_HINTS)
        marathiVoice = mrPick.first
        marathiIsNativeMale = mrPick.second

        val enPick = pickPreferredMaleVoice(allVoices, englishLocale, ENGLISH_MALE_HINTS)
        englishVoice = enPick.first
        englishIsNativeMale = enPick.second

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

    /**
     * Picks the best male Voice matching [targetLocale], preferring offline/local voices.
     * Returns Pair(selectedVoice, isConfirmedMaleVoice).
     */
    private fun pickPreferredMaleVoice(
        voices: List<Voice>,
        targetLocale: Locale,
        maleHints: List<String>
    ): Pair<Voice?, Boolean> {
        val targetLang = targetLocale.language.lowercase()
        val targetCountry = targetLocale.country.lowercase()

        val langVoices = voices.filter { v ->
            v.locale.language.lowercase() == targetLang &&
                (targetCountry.isEmpty() || v.locale.country.lowercase() == targetCountry)
        }.ifEmpty {
            voices.filter { it.locale.language.lowercase() == targetLang }
        }

        if (langVoices.isEmpty()) return null to false

        val confirmedMale = langVoices.filter { voice ->
            val name = voice.name.lowercase()
            val features = runCatching { voice.features }.getOrNull().orEmpty()
                .joinToString(" ").lowercase()
            val looksFemale = name.contains("female") || features.contains("female") ||
                FEMALE_HINTS.any { name.contains(it) }
            val looksMale = maleHints.any { name.contains(it) } ||
                (name.contains("male") && !name.contains("female")) ||
                (features.contains("male") && !features.contains("female"))
            looksMale && !looksFemale
        }

        if (confirmedMale.isNotEmpty()) {
            val best = confirmedMale.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.first()
            return best to true
        }

        // No distinct male voice installed — return best local voice and tune pitch down warmly
        val fallbackLocal = langVoices.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.firstOrNull()
        return fallbackLocal to false
    }

    private fun applyMarathiTeacherVoice(engine: TextToSpeech) {
        marathiVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = marathiLocale }
        // Natural male pitch if native male voice exists; deeper warm teacher pitch if only default female voice is installed
        engine.setPitch(if (marathiIsNativeMale) 0.96f else 0.78f)
        engine.setSpeechRate(0.90f)
    }

    private fun applyEnglishTeacherVoice(engine: TextToSpeech, slow: Boolean = false) {
        englishVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = englishLocale }
        engine.setPitch(if (englishIsNativeMale) 0.96f else 0.80f)
        engine.setSpeechRate(if (slow) 0.55f else 0.80f)
    }

    private fun isLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val result = engine.isLanguageAvailable(locale)
        return result >= TextToSpeech.LANG_AVAILABLE
    }

    fun speakIntroAndEnglish(marathiIntro: String, englishSentence: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        applyMarathiTeacherVoice(engine)
        val id1 = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(marathiIntro, TextToSpeech.QUEUE_FLUSH, null, id1)
        engine.playSilentUtterance(280L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")

        applyEnglishTeacherVoice(engine, slow = false)
        val id2 = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(englishSentence, TextToSpeech.QUEUE_ADD, null, id2)
    }

    fun speakEnglish(englishSentence: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        applyEnglishTeacherVoice(engine, slow = slow)
        val id = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(englishSentence, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun speakMarathi(text: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        applyMarathiTeacherVoice(engine)
        val id = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun speakLetter(letter: Char) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        applyEnglishTeacherVoice(engine, slow = false)
        engine.setSpeechRate(0.75f)
        val id = "letter_${utteranceCounter.incrementAndGet()}"
        engine.speak(letter.uppercaseChar().toString(), TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun spellWordAloud(word: String, marathiMeaning: String = "") {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        val clean = word.filter { it.isLetter() }
        if (clean.isEmpty()) return

        stopSpeaking()
        applyEnglishTeacherVoice(engine, slow = false)
        engine.setSpeechRate(0.75f)

        clean.forEachIndexed { index, ch ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val id = "spell_letter_${index}_${utteranceCounter.incrementAndGet()}"
            engine.speak(ch.uppercaseChar().toString(), mode, null, id)
            engine.playSilentUtterance(160L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
        }

        engine.setSpeechRate(0.78f)
        val finalId = "spell_word_end_${utteranceCounter.incrementAndGet()}"
        engine.speak(clean, TextToSpeech.QUEUE_ADD, null, finalId)

        if (marathiMeaning.isNotBlank()) {
            engine.playSilentUtterance(280L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
            applyMarathiTeacherVoice(engine)
            val mrId = "spell_mr_${utteranceCounter.incrementAndGet()}"
            engine.speak("म्हणजे $marathiMeaning", TextToSpeech.QUEUE_ADD, null, mrId)
        }
    }

    fun speakMeaningOnly(marathiMeaning: String) {
        val engine = tts ?: return
        if (!_ttsReady.value || marathiMeaning.isBlank()) return
        applyMarathiTeacherVoice(engine)
        val id = "spell_mr_only_${utteranceCounter.incrementAndGet()}"
        engine.speak("म्हणजे $marathiMeaning", TextToSpeech.QUEUE_ADD, null, id)
    }

    fun speakEssayAloud(englishLines: List<String>, slow: Boolean = false) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        val cleanLines = englishLines.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanLines.isEmpty()) return

        stopSpeaking()
        applyEnglishTeacherVoice(engine, slow = slow)
        cleanLines.forEachIndexed { index, line ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val id = "essay_${index}_${utteranceCounter.incrementAndGet()}"
            engine.speak(line, mode, null, id)
            engine.playSilentUtterance(if (slow) 520L else 360L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
        }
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

    fun buildRecognizeIntent(mode: ListeningMode): Intent {
        val lang = when (mode) {
            ListeningMode.ASK_MARATHI, ListeningMode.ESSAY_MARATHI -> "mr-IN"
            ListeningMode.PRACTICE_ENGLISH -> "en-IN"
            ListeningMode.NONE -> "mr-IN"
        }
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, if (mode == ListeningMode.ESSAY_MARATHI) 8000L else 5000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, if (mode == ListeningMode.ESSAY_MARATHI) 3500L else 2500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, if (mode == ListeningMode.ESSAY_MARATHI) 3500L else 2500L)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                when (mode) {
                    ListeningMode.ASK_MARATHI -> "यादव सरांना मराठीत विचारा..."
                    ListeningMode.ESSAY_MARATHI -> "निबंधाची मराठी ओळ बोला..."
                    else -> "आता मोठ्याने इंग्रजीत बोला..."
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

    private companion object {
        // Common Google TTS male voice identifiers for Indian English & Marathi/Hindi
        val ENGLISH_MALE_HINTS = listOf(
            "en-in-x-end", "en-in-x-ene", "wavenet-b", "wavenet-c", "neural2-b",
            "en-us-x-tpd", "en-us-x-iom", "en-gb-x-rjs", "en-gb-x-gbd"
        )
        val MARATHI_MALE_HINTS = listOf(
            "mr-in-x-mrb", "mr-in-x-mrd", "hi-in-x-hid", "hi-in-x-hic",
            "wavenet-b", "neural2-b", "standard-b"
        )
        val FEMALE_HINTS = listOf(
            "en-in-x-ena", "en-in-x-enc", "en-in-x-ahp", "mr-in-x-mrf",
            "hi-in-x-hia", "wavenet-a", "wavenet-c", "neural2-a"
        )
    }
}
