package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ListeningMode
import com.example.audio.MarathiWordMeanings
import com.example.audio.RobbyVoiceManager
import com.example.audio.SmartTranslator
import com.example.audio.SpeechEvaluator
import com.example.audio.TranslatorModelState
import com.example.audio.VoiceInventory
import com.example.data.AppTab
import com.example.data.BadgeDefinition
import com.example.data.EssayResult
import com.example.data.OfflineDictionary
import com.example.data.PhraseCategory
import com.example.data.PhraseItem
import com.example.data.PracticeResult
import com.example.data.ProgressRepository
import com.example.data.ProgressSnapshot
import com.example.data.RobbyMood
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RobbyUiState(
    val currentTab: AppTab = AppTab.HOME,
    val activePhrase: PhraseItem? = null,
    val marathiInput: String = "",
    val lastQuery: String = "",
    val suggestions: List<PhraseItem> = OfflineDictionary.quickStarters,
    val noExactMatch: Boolean = false,
    val robbyMessage: String = "नमस्कार मित्रा! मी यादव सर! मला मराठीत विचार, मी तुला इंग्लिश शिकवेन!",
    val practiceResult: PracticeResult? = null,
    val spellingWord: String? = null,
    val spellingMeaning: String? = null,
    val isLoadingSpellingMeaning: Boolean = false,
    val essayInput: String = "",
    val isGeneratingEssay: Boolean = false,
    val essayResult: EssayResult? = null,
    val essayError: String? = null,
    val selectedCategory: PhraseCategory? = null,
    val dictionaryQuery: String = "",
    val celebrating: Boolean = false,
    val isTranslating: Boolean = false,
    val showVoiceDialog: Boolean = false,
    val statusMessage: String? = null,
    val showBadgeBanner: BadgeDefinition? = null
)

class RobbyViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val voiceManager = RobbyVoiceManager(appContext)
    private val progressRepo = ProgressRepository(appContext)
    private val smartTranslator = SmartTranslator()

    private fun hasInternetConnection(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true // fail open — let actual request decide
        val activeCaps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        if (activeCaps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) {
            return true
        }
        // Handle dual-SIM / Wi-Fi-to-5G handoffs where activeNetwork can be briefly null
        @Suppress("DEPRECATION")
        return cm.allNetworks.any { net ->
            cm.getNetworkCapabilities(net)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }
    }

    private val _uiState = MutableStateFlow(RobbyUiState())
    val uiState: StateFlow<RobbyUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ProgressSnapshot> = progressRepo.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressSnapshot()
    )

    val listeningMode: StateFlow<ListeningMode> = voiceManager.listeningMode
    val audioLevel: StateFlow<Float> = voiceManager.audioLevel
    val activeSpellingIndex: StateFlow<Int> = voiceManager.activeSpellingIndex
    val isSpeaking: StateFlow<Boolean> = voiceManager.isSpeaking
    val voiceInventory: StateFlow<VoiceInventory> = voiceManager.voiceInventory
    private val _translatorModelState = MutableStateFlow(TranslatorModelState.READY)
    val translatorModelState: StateFlow<TranslatorModelState> = _translatorModelState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                progressRepo.preferredEnglishVoiceFlow,
                progressRepo.preferredMarathiVoiceFlow,
                voiceManager.ttsReady
            ) { enPref, mrPref, ready ->
                Triple(enPref, mrPref, ready)
            }.collect { (enPref, mrPref, ready) ->
                if (ready) {
                    voiceManager.applyPreferredVoices(enPref, mrPref)
                }
            }
        }
    }

    fun retryTranslatorDownload() = Unit

    fun openVoiceDialog() {
        _uiState.update { it.copy(showVoiceDialog = true) }
    }

    fun closeVoiceDialog() {
        voiceManager.stopSpeaking()
        _uiState.update { it.copy(showVoiceDialog = false) }
    }

    fun selectEnglishVoice(voiceName: String) {
        viewModelScope.launch {
            progressRepo.savePreferredEnglishVoice(voiceName)
            voiceManager.previewVoice(voiceName, isEnglish = true)
        }
    }

    fun selectMarathiVoice(voiceName: String) {
        viewModelScope.launch {
            progressRepo.savePreferredMarathiVoice(voiceName)
            voiceManager.previewVoice(voiceName, isEnglish = false)
        }
    }

    fun previewEnglishVoice(voiceName: String) {
        voiceManager.previewVoice(voiceName, isEnglish = true)
    }

    fun previewMarathiVoice(voiceName: String) {
        voiceManager.previewVoice(voiceName, isEnglish = false)
    }

    fun resetVoicesToAuto() {
        viewModelScope.launch {
            progressRepo.savePreferredEnglishVoice(null)
            progressRepo.savePreferredMarathiVoice(null)
            voiceManager.applyPreferredVoices(null, null)
        }
    }

    fun retryLastQuery() {
        val last = _uiState.value.lastQuery.trim()
        if (last.isNotEmpty()) {
            submitMarathiQuery(last)
        }
    }

    private val _systemMicRequest = MutableStateFlow<ListeningMode?>(null)
    val systemMicRequest: StateFlow<ListeningMode?> = _systemMicRequest.asStateFlow()

    fun buildSystemVoiceIntent(mode: ListeningMode): Intent = voiceManager.buildRecognizeIntent(mode)

    fun consumeSystemMicRequest() {
        _systemMicRequest.value = null
    }

    fun handleSystemMicResults(mode: ListeningMode, matches: List<String>) {
        when (mode) {
            ListeningMode.ASK_MARATHI -> handleAskMarathiResults(matches)
            ListeningMode.PRACTICE_ENGLISH -> handlePracticeEnglishResults(matches)
            ListeningMode.ESSAY_MARATHI -> handleEssayMicResults(matches)
            ListeningMode.NONE -> Unit
        }
    }

    fun reportSystemMicUnavailable() {
        val msg = "या फोनवर व्हॉइस सेवा उपलब्ध नाही. खाली मराठीत लिहा!"
        _uiState.update { it.copy(robbyMessage = msg, statusMessage = msg) }
    }

    val robbyMood: StateFlow<RobbyMood> = combine(
        _uiState,
        voiceManager.listeningMode,
        voiceManager.isSpeaking
    ) { ui, listening, speaking ->
        when {
            listening != ListeningMode.NONE -> RobbyMood.LISTENING
            ui.isTranslating -> RobbyMood.THINKING
            ui.celebrating -> RobbyMood.CELEBRATING
            speaking -> RobbyMood.SPEAKING
            ui.practiceResult != null && ui.practiceResult.stars == 1 -> RobbyMood.ENCOURAGING
            else -> RobbyMood.IDLE
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RobbyMood.IDLE
    )

    private var celebrationJob: Job? = null
    private var badgeBannerJob: Job? = null
    private var translationJob: Job? = null
    private var prefetchJob: Job? = null

    fun selectTab(tab: AppTab) {
        if (tab != AppTab.HOME) {
            voiceManager.stopListening()
        }
        _uiState.update { it.copy(currentTab = tab, statusMessage = null) }
    }

    fun updateMarathiInput(text: String) {
        _uiState.update { it.copy(marathiInput = text) }
    }

    fun submitMarathiQuery(rawQuery: String = _uiState.value.marathiInput) {
        val cleaned = rawQuery.trim()
        if (cleaned.isEmpty()) {
            _uiState.update {
                it.copy(statusMessage = "कृपया मराठीत एखादा शब्द किंवा वाक्य बोला किंवा लिहा!")
            }
            return
        }

        // 1. Check curated 64 school/everyday phrases ONLY for an exact/very close match
        val queryNorm = cleaned.lowercase()
            .replace(Regex("[?!.,।/\"'()]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val exactAliasId = mapOf(
            "मला पाणी हवे आहे" to "school_2",
            "पाणी हवे आहे" to "school_2"
        )[queryNorm]

        val exactCurated = OfflineDictionary.phrases.firstOrNull { item ->
            if (exactAliasId != null && item.id == exactAliasId) return@firstOrNull true
            val mrNorm = item.marathi.lowercase()
                .replace(Regex("[?!.,।/\"'()]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val enNorm = item.english.lowercase()
                .replace(Regex("[?!.,\"'()]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            queryNorm == mrNorm || queryNorm == enNorm
        }

        if (exactCurated != null) {
            showPhrase(exactCurated, autoSpeak = true, askedQuery = cleaned)
            _uiState.update {
                it.copy(marathiInput = "", lastQuery = cleaned, noExactMatch = false, statusMessage = null)
            }
            return
        }

        // 2. Translate ANY Marathi sentence accurately via Firebase AI Logic (Gemini)
        if (!hasInternetConnection()) {
            _uiState.update {
                it.copy(
                    marathiInput = "",
                    lastQuery = cleaned,
                    activePhrase = null,
                    isTranslating = false,
                    noExactMatch = true,
                    suggestions = OfflineDictionary.quickStarters.take(4),
                    robbyMessage = "तुम्ही विचारले: \"$cleaned\"\nअचूक इंग्रजी भाषांतरासाठी कृपया इंटरनेट चालू करा आणि पुन्हा प्रयत्न करा! (सध्या खालील ६४ तयार वाक्ये ऑफलाईन शिका.)",
                    practiceResult = null,
                    statusMessage = null
                )
            }
            voiceManager.speakMarathi("अचूक भाषांतरासाठी कृपया इंटरनेट चालू करा.")
            return
        }

        translationJob?.cancel()
        prefetchJob?.cancel()
        _uiState.update {
            it.copy(
                marathiInput = "",
                lastQuery = cleaned,
                activePhrase = null,
                practiceResult = null,
                isTranslating = true,
                noExactMatch = false,
                statusMessage = null,
                robbyMessage = "भाषांतर होत आहे..."
            )
        }

        translationJob = viewModelScope.launch {
            val result = smartTranslator.translate(cleaned)
            result.onSuccess { smart ->
                val englishSentence = formatSentence(smart.english)
                val dynamicPhrase = PhraseItem(
                    id = "dyn_${cleaned.hashCode().toUInt()}",
                    marathi = cleaned,
                    keywords = emptyList(),
                    english = englishSentence,
                    devanagariPronunciation = smart.devanagariPronunciation,
                    encouragementMarathi = "",
                    category = PhraseCategory.SCHOOL,
                    emoji = "✨"
                )
                _uiState.update { it.copy(isTranslating = false) }
                showPhrase(
                    phrase = dynamicPhrase,
                    suggestions = OfflineDictionary.quickStarters.take(4),
                    autoSpeak = true,
                    askedQuery = cleaned
                )
                // Prefetch meanings for unknown words silently so word taps are instant with 0ms translation overhead
                prefetchJob = viewModelScope.launch {
                    smartTranslator.prefetchWordMeanings(englishSentence, cleaned)
                }
            }.onFailure { err ->
                // Transparent error reporting — never teach kids a wrong/guessed translation!
                val rawErr = err.message.orEmpty().trim()
                val errText = rawErr.lowercase()
                val shortCode = rawErr.take(90).ifBlank { err.javaClass.simpleName }
                val friendlyMessage = when {
                    "app check" in errText || "token is invalid" in errText || "403" in errText || "attestation" in errText ->
                        "सुरक्षा पडताळणी टोकन जुने झाले आहे. कृपया फोनची तारीख व वेळ 'Automatic' तपासा आणि 'पुन्हा प्रयत्न करा' दाबा! ($shortCode)"
                    "quota" in errText || "429" in errText ->
                        "आत्ता खूप विनंत्या आल्या आहेत. कृपया काही सेकंदांनी पुन्हा प्रयत्न करा!"
                    "timeout" in errText ->
                        "इंटरनेट हळू असल्यामुळे वेळ लागला. कृपया पुन्हा प्रयत्न करा!"
                    else ->
                        "भाषांतर करताना अडचण आली ($shortCode). कृपया पुन्हा बोला!"
                }
                _uiState.update {
                    it.copy(
                        isTranslating = false,
                        activePhrase = null,
                        noExactMatch = true,
                        suggestions = OfflineDictionary.quickStarters.take(4),
                        robbyMessage = "तुम्ही विचारले: \"$cleaned\"\n$friendlyMessage",
                        practiceResult = null,
                        statusMessage = friendlyMessage
                    )
                }
            }
        }
    }

    private fun formatSentence(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return trimmed
        val capitalized = trimmed.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
        return if (capitalized.last() in listOf('.', '!', '?')) capitalized else "$capitalized."
    }

    fun showPhrase(
        phrase: PhraseItem,
        suggestions: List<PhraseItem> = OfflineDictionary.phrases
            .filter { it.category == phrase.category && it.id != phrase.id }
            .take(3),
        autoSpeak: Boolean = true,
        askedQuery: String = ""
    ) {
        celebrationJob?.cancel()
        val displayMsg = if (askedQuery.isNotBlank()) {
            "तुम्ही विचारले: \"$askedQuery\"\nइंग्रजी उच्चार ऐका आणि खालील माईक दाबून बोलून दाखवा!"
        } else {
            "इंग्रजी उच्चार ऐका आणि खालील माईक दाबून बोलून दाखवा!"
        }
        _uiState.update {
            it.copy(
                currentTab = AppTab.HOME,
                activePhrase = phrase,
                suggestions = suggestions,
                noExactMatch = false,
                practiceResult = null,
                celebrating = false,
                robbyMessage = displayMsg,
                statusMessage = null
            )
        }
        if (autoSpeak) {
            voiceManager.speakEnglish(
                englishSentence = phrase.english,
                slow = false
            )
        }
    }

    fun showNextPhrase() {
        val all = OfflineDictionary.phrases
        val currentIdx = _uiState.value.activePhrase?.let { cur ->
            all.indexOfFirst { it.id == cur.id }
        } ?: -1
        val next = all[(currentIdx + 1) % all.size]
        showPhrase(next, autoSpeak = true)
    }

    fun clearActivePhrase() {
        translationJob?.cancel()
        prefetchJob?.cancel()
        voiceManager.stopSpeaking()
        voiceManager.stopListening()
        _uiState.update {
            it.copy(
                activePhrase = null,
                isTranslating = false,
                practiceResult = null,
                noExactMatch = false,
                celebrating = false,
                suggestions = OfflineDictionary.quickStarters,
                robbyMessage = "पुढचा प्रश्न विचार! मी ऐकायला तयार आहे!"
            )
        }
    }

    fun speakActiveNormal() {
        val phrase = _uiState.value.activePhrase ?: return
        voiceManager.speakEnglish(phrase.english, slow = false)
    }

    fun speakActiveSlow() {
        val phrase = _uiState.value.activePhrase ?: return
        voiceManager.speakEnglish(phrase.english, slow = true)
    }

    private var wordMeaningJob: Job? = null
    private var essayJob: Job? = null

    fun openSpelling(word: String) {
        val clean = word.filter { it.isLetter() }
        if (clean.isEmpty()) return
        wordMeaningJob?.cancel()

        val cachedMeaning = MarathiWordMeanings.lookup(clean)
        _uiState.update {
            it.copy(
                spellingWord = clean,
                spellingMeaning = cachedMeaning,
                isLoadingSpellingMeaning = cachedMeaning == null && hasInternetConnection()
            )
        }

        // Spell letter-by-letter -> English word -> Marathi meaning (if already cached)
        voiceManager.spellWordAloud(clean, cachedMeaning.orEmpty())

        viewModelScope.launch {
            val unlocked = progressRepo.recordSpelledWord()
            if (unlocked.isNotEmpty()) {
                showBadgeBanner(unlocked.first())
            }
        }

        if (cachedMeaning == null && hasInternetConnection()) {
            val sentenceContext = _uiState.value.activePhrase?.english.orEmpty()
            wordMeaningJob = viewModelScope.launch {
                val meaning = smartTranslator.getWordMeaning(clean, sentenceContext)
                if (_uiState.value.spellingWord?.equals(clean, ignoreCase = true) == true) {
                    _uiState.update {
                        it.copy(
                            spellingMeaning = meaning,
                            isLoadingSpellingMeaning = false
                        )
                    }
                    if (!meaning.isNullOrBlank()) {
                        voiceManager.speakMeaningOnly(meaning)
                    }
                }
            }
        }
    }

    fun replaySpelling() {
        val word = _uiState.value.spellingWord ?: return
        val meaning = _uiState.value.spellingMeaning.orEmpty()
        voiceManager.spellWordAloud(word, meaning)
    }

    fun speakSingleLetter(letter: Char) {
        voiceManager.speakLetter(letter)
    }

    fun closeSpelling() {
        wordMeaningJob?.cancel()
        voiceManager.stopSpeaking()
        _uiState.update {
            it.copy(
                spellingWord = null,
                spellingMeaning = null,
                isLoadingSpellingMeaning = false
            )
        }
    }

    // === Essay Tab Actions ===
    fun updateEssayInput(text: String) {
        _uiState.update { it.copy(essayInput = text, essayError = null) }
    }

    fun selectEssayTopic(topic: String) {
        _uiState.update { it.copy(essayInput = topic, essayError = null) }
        generateEssay(topic)
    }

    fun toggleEssayMic() {
        if (voiceManager.listeningMode.value == ListeningMode.ESSAY_MARATHI) {
            voiceManager.stopListening()
            return
        }
        _uiState.update { it.copy(essayError = null) }
        voiceManager.startListening(
            mode = ListeningMode.ESSAY_MARATHI,
            onResults = { matches -> handleEssayMicResults(matches) },
            onError = { err -> _uiState.update { it.copy(essayError = err) } },
            onFallbackToSystemDialog = { mode -> _systemMicRequest.value = mode }
        )
    }

    private fun handleEssayMicResults(matches: List<String>) {
        val spoken = matches.firstOrNull()?.trim().orEmpty()
        if (spoken.isBlank()) return
        val formattedLine = if (spoken.last() in listOf('.', '।', '?', '!')) spoken else "$spoken."
        _uiState.update { cur ->
            val updated = if (cur.essayInput.isBlank()) {
                formattedLine
            } else {
                "${cur.essayInput.trimEnd()}\n$formattedLine"
            }
            cur.copy(essayInput = updated, essayError = null)
        }
    }

    fun generateEssay(rawInput: String = _uiState.value.essayInput) {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) {
            _uiState.update {
                it.copy(essayError = "कृपया निबंधाचा विषय निवडा किंवा माईक दाबून मराठी ओळी बोला!")
            }
            return
        }
        if (!hasInternetConnection()) {
            _uiState.update {
                it.copy(essayError = "निबंध तयार करण्यासाठी कृपया इंटरनेट चालू करा!")
            }
            return
        }
        essayJob?.cancel()
        _uiState.update {
            it.copy(
                isGeneratingEssay = true,
                essayError = null
            )
        }
        essayJob = viewModelScope.launch {
            val res = smartTranslator.generateEssay(cleaned)
            res.onSuccess { essay ->
                _uiState.update {
                    it.copy(
                        isGeneratingEssay = false,
                        essayResult = essay,
                        essayError = null
                    )
                }
            }.onFailure { err ->
                val shortCode = err.message.orEmpty().take(80).ifBlank { err.javaClass.simpleName }
                _uiState.update {
                    it.copy(
                        isGeneratingEssay = false,
                        essayError = "निबंध तयार करताना अडचण आली ($shortCode). पुन्हा प्रयत्न करा!"
                    )
                }
            }
        }
    }

    fun speakEssayNormal() {
        val essay = _uiState.value.essayResult ?: return
        voiceManager.speakEssayAloud(essay.lines.map { it.english }, slow = false)
    }

    fun speakEssaySlow() {
        val essay = _uiState.value.essayResult ?: return
        voiceManager.speakEssayAloud(essay.lines.map { it.english }, slow = true)
    }

    fun speakEssayLine(englishLine: String) {
        voiceManager.speakEnglish(englishLine, slow = false)
    }

    fun clearEssay() {
        essayJob?.cancel()
        voiceManager.stopSpeaking()
        _uiState.update {
            it.copy(
                essayInput = "",
                isGeneratingEssay = false,
                essayResult = null,
                essayError = null
            )
        }
    }

    fun toggleAskMarathiMic() {
        if (voiceManager.listeningMode.value == ListeningMode.ASK_MARATHI) {
            voiceManager.stopListening()
            return
        }
        _uiState.update {
            it.copy(
                robbyMessage = "यादव सर ऐकत आहेत... मराठीत बोला!",
                statusMessage = null,
                celebrating = false
            )
        }
        voiceManager.startListening(
            mode = ListeningMode.ASK_MARATHI,
            onResults = { matches -> handleAskMarathiResults(matches) },
            onError = { err ->
                _uiState.update {
                    it.copy(
                        robbyMessage = err,
                        statusMessage = err
                    )
                }
            },
            onFallbackToSystemDialog = { mode ->
                _systemMicRequest.value = mode
            }
        )
    }

    private fun handleAskMarathiResults(matches: List<String>) {
        val best = matches.firstOrNull().orEmpty()
        if (best.isNotBlank()) {
            _uiState.update { it.copy(marathiInput = best) }
            submitMarathiQuery(best)
        } else {
            val msg = "काही ऐकू आले नाही. पुन्हा बोला किंवा खाली लिहा!"
            _uiState.update { it.copy(robbyMessage = msg, statusMessage = msg) }
        }
    }

    fun togglePracticeEnglishMic() {
        val phrase = _uiState.value.activePhrase ?: return
        if (voiceManager.listeningMode.value == ListeningMode.PRACTICE_ENGLISH) {
            voiceManager.stopListening()
            return
        }
        _uiState.update {
            it.copy(
                robbyMessage = "आता मोठ्याने इंग्रजीत बोल: ${phrase.english}",
                statusMessage = null,
                celebrating = false
            )
        }
        voiceManager.startListening(
            mode = ListeningMode.PRACTICE_ENGLISH,
            onResults = { matches -> handlePracticeEnglishResults(matches) },
            onError = { err ->
                _uiState.update {
                    it.copy(
                        statusMessage = err,
                        robbyMessage = err
                    )
                }
            },
            onFallbackToSystemDialog = { mode ->
                _systemMicRequest.value = mode
            }
        )
    }

    private fun handlePracticeEnglishResults(matches: List<String>) {
        val phrase = _uiState.value.activePhrase ?: return
        val eval = SpeechEvaluator.evaluate(
            phraseId = phrase.id,
            expectedSentence = phrase.english,
            heardAlternatives = matches
        )
        viewModelScope.launch {
            val (isNewBest, newBadges) = progressRepo.recordPracticeAttempt(
                phraseId = phrase.id,
                starsEarned = eval.stars
            )
            val fullResult = eval.copy(
                isNewBest = isNewBest,
                newlyUnlockedBadges = newBadges
            )
            _uiState.update {
                it.copy(
                    practiceResult = fullResult,
                    robbyMessage = fullResult.feedbackMarathi,
                    celebrating = fullResult.stars >= 2
                )
            }
            voiceManager.speakMarathi(fullResult.feedbackMarathi)
            if (newBadges.isNotEmpty()) {
                showBadgeBanner(newBadges.first())
            }
            if (fullResult.stars >= 2) {
                triggerCelebrationWindow()
            }
        }
    }

    fun reportMicPermissionDenied() {
        val msg = "बोलण्यासाठी मायक्रोफोनची परवानगी द्या, किंवा खाली मराठीत लिहा!"
        _uiState.update { it.copy(statusMessage = msg, robbyMessage = msg) }
    }

    fun selectDictionaryCategory(category: PhraseCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateDictionaryQuery(query: String) {
        _uiState.update { it.copy(dictionaryQuery = query) }
    }

    fun dismissStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun dismissBadgeBanner() {
        badgeBannerJob?.cancel()
        _uiState.update { it.copy(showBadgeBanner = null) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressRepo.resetAll()
            _uiState.update {
                it.copy(
                    practiceResult = null,
                    statusMessage = "सर्व तारे व बॅज पुन्हा शून्यापासून सुरू झाले!"
                )
            }
        }
    }

    private fun triggerCelebrationWindow() {
        celebrationJob?.cancel()
        celebrationJob = viewModelScope.launch {
            delay(3600L)
            _uiState.update { it.copy(celebrating = false) }
        }
    }

    private fun showBadgeBanner(badge: BadgeDefinition) {
        badgeBannerJob?.cancel()
        _uiState.update { it.copy(showBadgeBanner = badge) }
        badgeBannerJob = viewModelScope.launch {
            delay(4200L)
            _uiState.update { it.copy(showBadgeBanner = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
