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

enum class VoiceGenderHint {
    MALE,
    FEMALE,
    UNKNOWN
}

data class VoiceOption(
    val name: String,
    val label: String,
    val localeTag: String,
    val isIndian: Boolean,
    val isOffline: Boolean,
    val gender: VoiceGenderHint
)

data class VoiceInventory(
    val englishVoices: List<VoiceOption> = emptyList(),
    val marathiVoices: List<VoiceOption> = emptyList(),
    val activeEnglishVoiceName: String? = null,
    val activeMarathiVoiceName: String? = null,
    val isUsingIndianEnglish: Boolean = false,
    val isMarathiConfirmedMale: Boolean = false
)

class RobbyVoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var triedFallbackEngine: Boolean = false
    private var speechRecognizer: SpeechRecognizer? = null
    private val utteranceCounter = AtomicInteger(0)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var marathiLocale: Locale = Locale.forLanguageTag("mr-IN")
    private var englishLocale: Locale = Locale.forLanguageTag("en-IN")
    private var marathiVoice: Voice? = null
    private var englishVoice: Voice? = null
    private var marathiIsNativeMale: Boolean = false
    private var englishIsNativeMale: Boolean = false

    private var preferredEnglishVoiceName: String? = null
    private var preferredMarathiVoiceName: String? = null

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

    private val _voiceInventory = MutableStateFlow(VoiceInventory())
    val voiceInventory: StateFlow<VoiceInventory> = _voiceInventory.asStateFlow()

    private var activeResultCallback: ((List<String>) -> Unit)? = null
    private var activeErrorCallback: ((String) -> Unit)? = null

    init {
        initTtsEngine(preferGoogle = true)
    }

    private fun initTtsEngine(preferGoogle: Boolean) {
        runCatching {
            tts?.shutdown()
        }
        tts = null
        val ok = runCatching {
            tts = if (preferGoogle) {
                TextToSpeech(context.applicationContext, this, GOOGLE_TTS_PACKAGE)
            } else {
                TextToSpeech(context.applicationContext, this)
            }
            true
        }.getOrDefault(false)
        if (!ok && preferGoogle && !triedFallbackEngine) {
            triedFallbackEngine = true
            initTtsEngine(preferGoogle = false)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            if (!triedFallbackEngine) {
                triedFallbackEngine = true
                initTtsEngine(preferGoogle = false)
            } else {
                _ttsReady.value = false
            }
            return
        }
        val engine = tts ?: return

        resolveAndApplyBestVoices(engine)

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
                        }, 240L)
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

    fun applyPreferredVoices(englishVoiceName: String?, marathiVoiceName: String?) {
        preferredEnglishVoiceName = englishVoiceName?.takeIf { it.isNotBlank() }
        preferredMarathiVoiceName = marathiVoiceName?.takeIf { it.isNotBlank() }
        val engine = tts ?: return
        if (_ttsReady.value) {
            resolveAndApplyBestVoices(engine)
        }
    }

    private fun resolveAndApplyBestVoices(engine: TextToSpeech) {
        val enIn = Locale.forLanguageTag("en-IN")
        val mrIn = Locale.forLanguageTag("mr-IN")
        val hiIn = Locale.forLanguageTag("hi-IN")

        englishLocale = when {
            isCountryLocaleUsable(engine, enIn) -> enIn
            isLocaleUsable(engine, enIn) -> enIn
            isCountryLocaleUsable(engine, Locale.UK) -> Locale.UK
            else -> Locale.forLanguageTag("en-IN")
        }

        marathiLocale = when {
            isCountryLocaleUsable(engine, mrIn) -> mrIn
            isLocaleUsable(engine, mrIn) -> mrIn
            isCountryLocaleUsable(engine, hiIn) -> hiIn
            else -> Locale.forLanguageTag("mr-IN")
        }

        val allVoices = runCatching { engine.voices?.toList() }.getOrNull().orEmpty()

        // Manual English preference first; otherwise STRICTLY prefer Indian English (en-IN) over US/UK!
        val manualEn = preferredEnglishVoiceName?.let { name ->
            allVoices.firstOrNull { it.name == name }
        }
        val enPick = if (manualEn != null) {
            manualEn to (detectGender(manualEn) == VoiceGenderHint.MALE)
        } else {
            pickStrictIndianEnglishVoice(allVoices)
        }
        englishVoice = enPick.first
        englishIsNativeMale = enPick.second
        englishVoice?.locale?.let { englishLocale = it }

        // Manual Marathi/Devanagari preference first; otherwise prefer confirmed MALE mr-IN / hi-IN voice
        val manualMr = preferredMarathiVoiceName?.let { name ->
            allVoices.firstOrNull { it.name == name }
        }
        val mrPick = if (manualMr != null) {
            manualMr to (detectGender(manualMr) == VoiceGenderHint.MALE)
        } else {
            pickBestMaleDevanagariVoice(allVoices, marathiLocale)
        }
        marathiVoice = mrPick.first
        marathiIsNativeMale = mrPick.second
        marathiVoice?.locale?.let { marathiLocale = it }

        publishVoiceInventory(allVoices)
    }

    /**
     * Strictly prioritizes Indian English (en-IN) so ZP primary students hear clear Indian
     * pronunciation instead of US/UK accents:
     * 1) Confirmed male local en-IN
     * 2) Confirmed male network en-IN
     * 3) Any local en-IN (pitch gently lowered if non-male)
     * 4) Any network en-IN
     * 5) Fallback to en-GB / en-US only if zero en-IN voices exist on the device
     */
    private fun pickStrictIndianEnglishVoice(voices: List<Voice>): Pair<Voice?, Boolean> {
        val enInVoices = voices.filter { isIndianEnglish(it) }
        if (enInVoices.isNotEmpty()) {
            val localMale = enInVoices.firstOrNull {
                !it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
            }
            if (localMale != null) return localMale to true

            val netMale = enInVoices.firstOrNull {
                it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
            }
            if (netMale != null) return netMale to true

            val localAny = enInVoices.firstOrNull { !it.isNetworkConnectionRequired }
            if (localAny != null) return localAny to (detectGender(localAny) == VoiceGenderHint.MALE)

            val firstEnIn = enInVoices.first()
            return firstEnIn to (detectGender(firstEnIn) == VoiceGenderHint.MALE)
        }

        // Only reached if the phone truly has zero en-IN voices installed
        val otherEnglish = voices.filter { it.locale.language.lowercase() == "en" }
        val otherMaleLocal = otherEnglish.firstOrNull {
            !it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
        }
        if (otherMaleLocal != null) return otherMaleLocal to true
        val otherLocal = otherEnglish.firstOrNull { !it.isNetworkConnectionRequired }
        return otherLocal to (otherLocal?.let { detectGender(it) == VoiceGenderHint.MALE } ?: false)
    }

    /**
     * Preference order keeps "यादव सर" consistently male across letters, words, and Marathi meanings:
     * 1) Confirmed male local mr-IN voice
     * 2) Confirmed male local hi-IN Devanagari voice
     * 3) Confirmed male network mr-IN voice
     * 4) Confirmed male network hi-IN voice
     * 5) Best local mr-IN voice with noticeably deeper teacher pitch
     */
    private fun pickBestMaleDevanagariVoice(
        voices: List<Voice>,
        preferredMarathi: Locale
    ): Pair<Voice?, Boolean> {
        val mrVoices = voices.filter { isMarathi(it) }
        val hiVoices = voices.filter { isHindi(it) }

        val mrLocalMale = mrVoices.firstOrNull {
            !it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
        }
        if (mrLocalMale != null) return mrLocalMale to true

        val hiLocalMale = hiVoices.firstOrNull {
            !it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
        }
        if (hiLocalMale != null) return hiLocalMale to true

        val mrNetMale = mrVoices.firstOrNull {
            it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
        }
        if (mrNetMale != null) return mrNetMale to true

        val hiNetMale = hiVoices.firstOrNull {
            it.isNetworkConnectionRequired && detectGender(it) == VoiceGenderHint.MALE
        }
        if (hiNetMale != null) return hiNetMale to true

        val preferredLocal = mrVoices.ifEmpty {
            voices.filter { it.locale.language.lowercase() == preferredMarathi.language.lowercase() }
        }.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }.firstOrNull()

        return preferredLocal to false
    }

    private fun isIndianEnglish(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        val lang = voice.locale.language.lowercase()
        val country = voice.locale.country.lowercase()
        return (lang == "en" && country == "in") || name.startsWith("en-in")
    }

    private fun isMarathi(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        return voice.locale.language.lowercase() == "mr" || name.startsWith("mr-in")
    }

    private fun isHindi(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        return voice.locale.language.lowercase() == "hi" || name.startsWith("hi-in")
    }

    private fun detectGender(voice: Voice): VoiceGenderHint {
        val name = voice.name.lowercase()
        val features = runCatching { voice.features }.getOrNull().orEmpty()
            .joinToString(" ").lowercase()

        val looksFemale = name.contains("#female") ||
            name.contains("female") ||
            features.contains("female") ||
            FEMALE_HINTS.any { name.contains(it) }
        if (looksFemale) return VoiceGenderHint.FEMALE

        val looksMale = name.contains("#male") ||
            (name.contains("male") && !name.contains("female")) ||
            (features.contains("male") && !features.contains("female")) ||
            ALL_MALE_HINTS.any { name.contains(it) }
        if (looksMale) return VoiceGenderHint.MALE

        return VoiceGenderHint.UNKNOWN
    }

    private fun publishVoiceInventory(allVoices: List<Voice>) {
        val enOptions = allVoices
            .filter { it.locale.language.lowercase() == "en" }
            .sortedWith(
                compareByDescending<Voice> { isIndianEnglish(it) }
                    .thenBy { if (detectGender(it) == VoiceGenderHint.MALE) 0 else 1 }
                    .thenBy { if (it.isNetworkConnectionRequired) 1 else 0 }
                    .thenBy { it.name }
            )
            .take(10)
            .mapIndexed { idx, v -> toVoiceOption(v, idx + 1) }

        val mrOptions = allVoices
            .filter { isMarathi(it) || isHindi(it) }
            .sortedWith(
                compareByDescending<Voice> { isMarathi(it) }
                    .thenBy { if (detectGender(it) == VoiceGenderHint.MALE) 0 else 1 }
                    .thenBy { if (it.isNetworkConnectionRequired) 1 else 0 }
                    .thenBy { it.name }
            )
            .take(10)
            .mapIndexed { idx, v -> toVoiceOption(v, idx + 1) }

        _voiceInventory.value = VoiceInventory(
            englishVoices = enOptions,
            marathiVoices = mrOptions,
            activeEnglishVoiceName = englishVoice?.name,
            activeMarathiVoiceName = marathiVoice?.name,
            isUsingIndianEnglish = englishVoice?.let { isIndianEnglish(it) } ?: false,
            isMarathiConfirmedMale = marathiIsNativeMale
        )
    }

    private fun toVoiceOption(voice: Voice, index: Int): VoiceOption {
        val langLabel = when {
            isIndianEnglish(voice) -> "भारतीय इंग्लिश"
            voice.locale.language.lowercase() == "en" && voice.locale.country.equals("GB", true) -> "ब्रिटिश इंग्लिश"
            voice.locale.language.lowercase() == "en" && voice.locale.country.equals("US", true) -> "अमेरिकन इंग्लिश"
            isMarathi(voice) -> "मराठी"
            isHindi(voice) -> "हिंदी (देवनागरी)"
            else -> voice.locale.displayLanguage
        }
        val gender = detectGender(voice)
        val genderText = when (gender) {
            VoiceGenderHint.MALE -> "पुरुष"
            VoiceGenderHint.FEMALE -> "स्त्री"
            VoiceGenderHint.UNKNOWN -> "सामान्य"
        }
        return VoiceOption(
            name = voice.name,
            label = "$langLabel #$index ($genderText)",
            localeTag = voice.locale.toLanguageTag(),
            isIndian = isIndianEnglish(voice) || isMarathi(voice) || isHindi(voice),
            isOffline = !voice.isNetworkConnectionRequired,
            gender = gender
        )
    }

    private fun applyMarathiTeacherVoice(engine: TextToSpeech) {
        marathiVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = marathiLocale }
        // Stronger pitch drop when forced onto a non-male fallback so it sounds closer to a male teacher
        engine.setPitch(if (marathiIsNativeMale) 0.96f else 0.62f)
        engine.setSpeechRate(0.88f)
    }

    private fun applyEnglishTeacherVoice(engine: TextToSpeech, slow: Boolean = false) {
        englishVoice?.let { runCatching { engine.voice = it } }
            ?: runCatching { engine.language = englishLocale }
        engine.setPitch(if (englishIsNativeMale) 0.96f else 0.72f)
        engine.setSpeechRate(if (slow) SLOW_ENGLISH_RATE else NORMAL_ENGLISH_RATE)
    }

    private fun isCountryLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val result = engine.isLanguageAvailable(locale)
        return result >= TextToSpeech.LANG_COUNTRY_AVAILABLE
    }

    private fun isLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val result = engine.isLanguageAvailable(locale)
        return result >= TextToSpeech.LANG_AVAILABLE
    }

    private fun speakEnglishInternal(englishSentence: String, slow: Boolean, flush: Boolean) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        applyEnglishTeacherVoice(engine, slow = slow)

        if (slow) {
            // Speak WORD-BY-WORD with real silence gaps so slow mode is unmistakably slow on EVERY phone brand
            val words = englishSentence.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.isEmpty()) return
            words.forEachIndexed { idx, w ->
                val mode = if (flush && idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(w, mode, null, "en_slow_${idx}_${utteranceCounter.incrementAndGet()}")
                if (idx < words.lastIndex) {
                    engine.playSilentUtterance(
                        SLOW_WORD_GAP_MS,
                        TextToSpeech.QUEUE_ADD,
                        "sil_${utteranceCounter.incrementAndGet()}"
                    )
                }
            }
        } else {
            val id = "en_${utteranceCounter.incrementAndGet()}"
            engine.speak(
                englishSentence,
                if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                id
            )
        }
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

    fun previewVoice(voiceName: String, isEnglish: Boolean) {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        val target = engine.voices?.firstOrNull { it.name == voiceName } ?: return
        stopSpeaking()
        runCatching { engine.voice = target }
        val gender = detectGender(target)
        engine.setPitch(if (gender == VoiceGenderHint.MALE) 0.96f else 0.72f)
        engine.setSpeechRate(if (isEnglish) NORMAL_ENGLISH_RATE else 0.88f)
        val sample = if (isEnglish) "Hello students! Please open your English book." else "नमस्कार मुलांनो! शाब्बास, खूप छान!"
        engine.speak(sample, TextToSpeech.QUEUE_FLUSH, null, "preview_${utteranceCounter.incrementAndGet()}")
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
        engine.setSpeechRate(0.76f)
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
        engine.setSpeechRate(0.76f)

        clean.forEachIndexed { index, ch ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val id = "spell_letter_${index}_${utteranceCounter.incrementAndGet()}"
            engine.speak(ch.uppercaseChar().toString(), mode, null, id)
            engine.playSilentUtterance(180L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
        }

        engine.setSpeechRate(0.80f)
        val finalId = "spell_word_end_${utteranceCounter.incrementAndGet()}"
        pendingSpellEndUtteranceId = finalId
        engine.speak(clean, TextToSpeech.QUEUE_ADD, null, finalId)
    }

    fun speakMeaningOnly(marathiMeaning: String) {
        if (!_ttsReady.value || marathiMeaning.isBlank()) return
        if (isSpellingSequenceActive) {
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
            if (slow) {
                val words = line.split(Regex("\\s+")).filter { it.isNotBlank() }
                words.forEachIndexed { wIdx, w ->
                    val mode = if (index == 0 && wIdx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    engine.speak(w, mode, null, "essay_w_${index}_${wIdx}_${utteranceCounter.incrementAndGet()}")
                    if (wIdx < words.lastIndex) {
                        engine.playSilentUtterance(260L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
                    }
                }
                engine.playSilentUtterance(620L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
            } else {
                val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val id = "essay_${index}_${utteranceCounter.incrementAndGet()}"
                engine.speak(line, mode, null, id)
                engine.playSilentUtterance(380L, TextToSpeech.QUEUE_ADD, "sil_${utteranceCounter.incrementAndGet()}")
            }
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
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        const val NORMAL_ENGLISH_RATE = 0.90f
        const val SLOW_ENGLISH_RATE = 0.46f
        const val SLOW_WORD_GAP_MS = 360L

        // Verified Google Android TTS voice gender identifiers
        val ALL_MALE_HINTS = listOf(
            "en-in-x-end", "en-in-x-ene",
            "mr-in-x-mrb", "mr-in-x-mrd",
            "hi-in-x-hid", "hi-in-x-hie",
            "en-us-x-tpd", "en-us-x-iom", "en-gb-x-rjs", "en-gb-x-gbd",
            "wavenet-b", "neural2-b", "standard-b"
        )
        val FEMALE_HINTS = listOf(
            "en-in-x-ena", "en-in-x-enc", "en-in-x-ahp", "en-in-x-cxx#female",
            "mr-in-x-mrf",
            "hi-in-x-hia", "hi-in-x-hic", "hi-in-x-cfn#female",
            "wavenet-a", "wavenet-c", "neural2-a"
        )
    }
}
