package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
    private val mainHandler = Handler(Looper.getMainLooper())

    private var marathiLocale: Locale = Locale.forLanguageTag("mr-IN")
    private var englishLocale: Locale = Locale.forLanguageTag("en-IN")
    private var marathiVoice: Voice? = null
    private var englishVoice: Voice? = null
    private var marathiIsNativeMale: Boolean = false
    private var englishIsNativeMale: Boolean = false

    private var activeUtteranceCount = 0
    private var listenStartTimeMs = 0L

    // Deferred chaining so engine.voice is never mutated while queued utterances of another language play
    private var pendingSpellEndUtteranceId: String? = null
    private var pendingSpellingMeaning: String? = null
    private var isSpellingSequenceActive: Boolean = false
    private var pendingAfterIntroUtteranceId: String? = null
    private var pendingAfterIntroEnglish: String? = null
    private var speechGeneration: Int = 0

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

        val allVoices = runCatching { engine.voices?.toList() }.getOrNull().orEmpty()

        // Pick a true male Devanagari voice so "यादव सर" NEVER flips from male (English) to female (Marathi)
        val devanagariPick = pickBestMaleDevanagariVoice(allVoices, marathiLocale)
        marathiVoice = devanagariPick.first
        marathiIsNativeMale = devanagariPick.second
        marathiVoice?.locale?.let { marathiLocale = it }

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
                if (utteranceId != null && utteranceId == pendingSpellEndUtteranceId) {
                    val gen = speechGeneration
                    val meaning = pendingSpellingMeaning
                    pendingSpellEndUtteranceId = null
                    pendingSpellingMeaning = null
                    _activeSpellingIndex.value = -1
                    isSpellingSequenceActive = false
                    if (!meaning.isNullOrBlank()) {
                        mainHandler.postDelayed({
                            if (gen == speechGeneration) {
                                speakMarathiInternal("म्हणजे $meaning", flush = false)
                            }
                        }, 220L)
                        return
                    }
                } else if (utteranceId != null && utteranceId == pendingAfterIntroUtteranceId) {
                    val gen = speechGeneration
                    val eng = pendingAfterIntroEnglish
                    pendingAfterIntroUtteranceId = null
                    pendingAfterIntroEnglish = null
                    if (!eng.isNullOrBlank()) {
                        mainHandler.postDelayed({
                            if (gen == speechGeneration) {
                                speakEnglishInternal(eng, slow = false, flush = false)
                            }
                        }, 220L)
                        return
                    }
                } else if (utteranceId != null && utteranceId.startsWith("spell_word_end_")) {
                    _activeSpellingIndex.value = -1
                    isSpellingSequenceActive = false
                }
                if (activeUtteranceCount == 0) {
                    _isSpeaking.value = false
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                activeUtteranceCount = (activeUtteranceCount - 1).coerceAtLeast(0)
                if (utteranceId == pendingSpellEndUtteranceId) {
                    pendingSpellEndUtteranceId = null
                    pendingSpellingMeaning = null
                    isSpellingSequenceActive = false
                }
                if (utteranceId == pendingAfterIntroUtteranceId) {
                    pendingAfterIntroUtteranceId = null
                    pendingAfterIntroEnglish = null
                }
                if (activeUtteranceCount == 0) {
                    _isSpeaking.value = false
                }
                _activeSpellingIndex.value = -1
            }
        })

        _ttsReady.value = true
    }

    /**
     * Most Android phones only ship a single FEMALE voice for Marathi (mr-in-x-mrf-local),
     * while Google TTS ships real MALE voices for Hindi Devanagari (hi-in-x-hid / hi-in-x-hie).
     * Preference order keeps "यादव सर" consistently male across letters, words, and meanings:
     * 1) Confirmed male local mr-IN voice
     * 2) Confirmed male local hi-IN Devanagari voice
     * 3) Confirmed male network mr-IN / hi-IN voice
     * 4) Best local mr-IN voice pitched deeper
     */
    private fun pickBestMaleDevanagariVoice(
        voices: List<Voice>,
        preferredMarathi: Locale
    ): Pair<Voice?, Boolean> {
        val mrVoices = voices.filter { it.locale.language.lowercase() == "mr" }
        val hiVoices = voices.filter { it.locale.language.lowercase() == "hi" }

        val mrLocalMale = findConfirmedMale(mrVoices, MARATHI_MALE_HINTS, localOnly = true)
        if (mrLocalMale != null) return mrLocalMale to true

        val hiLocalMale = findConfirmedMale(hiVoices, HINDI_MALE_HINTS, localOnly = true)
        if (hiLocalMale != null) return hiLocalMale to true

        val mrNetMale = findConfirmedMale(mrVoices, MARATHI_MALE_HINTS, localOnly = false)
        if (mrNetMale != null) return mrNetMale to true

        val hiNetMale = findConfirmedMale(hiVoices, HINDI_MALE_HINTS, localOnly = false)
        if (hiNetMale != null) return hiNetMale to true

        val preferredLocal = mrVoices.ifEmpty {
            voices.filter { it.locale.language.lowercase() == preferredMarathi.language.lowercase() }
        }.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.firstOrNull()

        return preferredLocal to false
    }

    private fun findConfirmedMale(
        voices: List<Voice>,
        maleHints: List<String>,
        localOnly: Boolean
    ): Voice? {
        return voices.filter { voice ->
            if (localOnly && voice.isNetworkConnectionRequired) return@filter false
            val name = voice.name.lowercase()
            val features = runCatching { voice.features }.getOrNull().orEmpty()
                .joinToString(" ").lowercase()
            val looksFemale = name.contains("female") || features.contains("female") ||
                name.contains("#female") || FEMALE_HINTS.any { name.contains(it) }
            val looksMale = maleHints.any { name.contains(it) } ||
                name.contains("#male") ||
                (name.contains("male") && !name.contains("female")) ||
                (features.contains("male") && !features.contains("female"))
            looksMale && !looksFemale
        }.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.firstOrNull()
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

        val localMale = findConfirmedMale(langVoices, maleHints, localOnly = true)
        if (localMale != null) return localMale to true

        val anyMale = findConfirmedMale(langVoices, maleHints, localOnly = false)
        if (anyMale != null) return anyMale to true

        val fallbackLocal = langVoices.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.firstOrNull()
        return fallbackLocal to false
    }

    private fun applyMarathiTeacherVoice(engine: TextToSpeech) {
        marathiVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = marathiLocale }
        engine.setPitch(if (marathiIsNativeMale) 0.96f else 0.72f)
        engine.setSpeechRate(0.90f)
    }

    private fun applyEnglishTeacherVoice(engine: TextToSpeech, slow: Boolean = false) {
        englishVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = englishLocale }
        engine.setPitch(if (englishIsNativeMale) 0.96f else 0.76f)
        engine.setSpeechRate(if (slow) 0.55f else 0.80f)
    }

    private fun isLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val result = engine.isLanguageAvailable(locale)
        return result >= TextToSpeech.LANG_AVAILABLE
    }

    private fun speakEnglishInternal(englishSentence: String, slow: Boolean, flush: Boolean) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        applyEnglishTeacherVoice(engine, slow = slow)
        val id = "en_${utteranceCounter.incrementAndGet()}"
        engine.speak(
            englishSentence,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            null,
            id
        )
    }

    private fun speakMarathiInternal(text: String, flush: Boolean) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        applyMarathiTeacherVoice(engine)
        val id = "mr_${utteranceCounter.incrementAndGet()}"
        engine.speak(
            text,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            null,
            id
        )
    }

    fun speakIntroAndEnglish(marathiIntro: String, englishSentence: String) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        stopSpeaking()

        val id1 = "mr_intro_${utteranceCounter.incrementAndGet()}"
        pendingAfterIntroUtteranceId = id1
        pendingAfterIntroEnglish = englishSentence

        applyMarathiTeacherVoice(engine)
        engine.speak(marathiIntro, TextToSpeech.QUEUE_FLUSH, null, id1)
    }

    fun speakEnglish(englishSentence: String, slow: Boolean = false) {
        if (!_ttsReady.value) return
        stopSpeaking()
        speakEnglishInternal(englishSentence, slow = slow, flush = true)
    }

    fun speakMarathi(text: String) {
        if (!_ttsReady.value) return
        stopSpeaking()
        speakMarathiInternal(text, flush = true)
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
        isSpellingSequenceActive = true
        pendingSpellingMeaning = marathiMeaning.takeIf { it.isNotBlank() }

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
        pendingSpellEndUtteranceId = finalId
        engine.speak(clean, TextToSpeech.QUEUE_ADD, null, finalId)
    }

    fun speakMeaningOnly(marathiMeaning: String) {
        if (!_ttsReady.value || marathiMeaning.isBlank()) return
        if (isSpellingSequenceActive) {
            // Queue cleanly to run right after the English word finishes without changing voice mid-spelling
            pendingSpellingMeaning = marathiMeaning
            return
        }
        speakMarathiInternal("म्हणजे $marathiMeaning", flush = false)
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
        speechGeneration++
        mainHandler.removeCallbacksAndMessages(null)
        pendingSpellEndUtteranceId = null
        pendingSpellingMeaning = null
        isSpellingSequenceActive = false
        pendingAfterIntroUtteranceId = null
        pendingAfterIntroEnglish = null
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
        // Verified Google Android TTS voice gender identifiers
        val ENGLISH_MALE_HINTS = listOf(
            "en-in-x-end", "en-in-x-ene", "wavenet-b", "wavenet-c", "neural2-b",
            "en-us-x-tpd", "en-us-x-iom", "en-gb-x-rjs", "en-gb-x-gbd"
        )
        val MARATHI_MALE_HINTS = listOf(
            "mr-in-x-mrb", "mr-in-x-mrd", "wavenet-b", "neural2-b", "standard-b"
        )
        val HINDI_MALE_HINTS = listOf(
            "hi-in-x-hid", "hi-in-x-hie", "wavenet-b", "neural2-b", "standard-b"
        )
        val FEMALE_HINTS = listOf(
            "en-in-x-ena", "en-in-x-enc", "en-in-x-ahp",
            "mr-in-x-mrf",
            "hi-in-x-hia", "hi-in-x-hic", "hi-in-x-cfn#female",
            "wavenet-a", "wavenet-c", "neural2-a"
        )
    }
}
