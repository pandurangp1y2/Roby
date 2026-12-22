package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.EnglishToDevanagari
import com.example.audio.ListeningMode
import com.example.audio.OfflineTranslator
import com.example.audio.RobbyVoiceManager
import com.example.audio.SpeechEvaluator
import com.example.audio.TranslatorModelState
import com.example.data.AppTab
import com.example.data.BadgeDefinition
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
    val selectedCategory: PhraseCategory? = null,
    val dictionaryQuery: String = "",
    val celebrating: Boolean = false,
    val isTranslating: Boolean = false,
    val statusMessage: String? = null,
    val showBadgeBanner: BadgeDefinition? = null
)

class RobbyViewModel(application: Application) : AndroidViewModel(application) {

    private val voiceManager = RobbyVoiceManager(application.applicationContext)
    private val progressRepo = ProgressRepository(application.applicationContext)
    private val offlineTranslator = OfflineTranslator()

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
    val translatorModelState: StateFlow<TranslatorModelState> = offlineTranslator.modelState

    fun retryTranslatorDownload() {
        offlineTranslator.downloadModel()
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
    private var lastEncouragementIdx: Int = -1

    private val dynamicEncouragements = listOf(
        "शाब्बास! हे वाक्य मोठ्याने ऐक, स्पेलिंग बघ आणि बोलून दाखव!",
        "खूप छान प्रश्न विचारलास! आता हे इंग्लिशमध्ये ऐक आणि सराव कर!",
        "वाह मित्रा! हे नवीन इंग्लिश वाक्य नीट ऐक आणि म्हणून दाखव!",
        "मस्तच! एकेक शब्द टॅप करून स्पेलिंग पण शिकून घे!",
        "उत्तम प्रयत्न! आता यादव सरांनंतर मोठ्याने बोलून दाखव!"
    )

    private fun nextDynamicEncouragement(): String {
        val nextIdx = (lastEncouragementIdx + 1) % dynamicEncouragements.size
        lastEncouragementIdx = nextIdx
        return dynamicEncouragements[nextIdx]
    }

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
        val exactCurated = OfflineDictionary.phrases.firstOrNull { item ->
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

        // 2. Translate ANY Marathi sentence live on-device via free Google ML Kit Translate!
        translationJob?.cancel()
        _uiState.update {
            it.copy(
                marathiInput = "",
                lastQuery = cleaned,
                isTranslating = true,
                noExactMatch = false,
                statusMessage = null,
                robbyMessage = if (offlineTranslator.modelState.value == TranslatorModelState.READY) {
                    "यादव सर हे वाक्य इंग्रजीत करत आहेत..."
                } else {
                    "एक क्षण थांबा! पहिल्या वेळी मोफत ऑफलाईन मराठी-इंग्रजी पॅक डाऊनलोड होत आहे..."
                }
            )
        }

        translationJob = viewModelScope.launch {
            val result = offlineTranslator.translateToEnglish(cleaned)
            result.onSuccess { rawEnglish ->
                val englishSentence = formatSentence(rawEnglish)
                val pronunciation = EnglishToDevanagari.transliterate(englishSentence)
                val dynamicPhrase = PhraseItem(
                    id = "dyn_${cleaned.hashCode().toUInt()}",
                    marathi = cleaned,
                    keywords = emptyList(),
                    english = englishSentence,
                    devanagariPronunciation = pronunciation,
                    encouragementMarathi = nextDynamicEncouragement(),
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
            }.onFailure {
                // Never substitute a different/wrong sentence for what the student spoke!
                _uiState.update {
                    it.copy(
                        isTranslating = false,
                        activePhrase = null,
                        noExactMatch = true,
                        suggestions = OfflineDictionary.quickStarters.take(4),
                        robbyMessage = "तुम्ही विचारले: \"$cleaned\"\nया वाक्याचे भाषांतर करण्यासाठी फक्त पहिल्या वेळी इंटरनेट चालू करून वरचा मोफत ऑफलाईन पॅक डाऊनलोड करा. एकदा पॅक डाऊनलोड झाला की कुठलेही वाक्य कायमचे ऑफलाईन भाषांतर होईल!",
                        practiceResult = null,
                        statusMessage = null
                    )
                }
                voiceManager.speakMarathi("पहिल्या वेळी मोफत ऑफलाईन पॅक डाऊनलोड करण्यासाठी इंटरनेट चालू करा.")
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
            "तुम्ही विचारले: \"$askedQuery\"\n${phrase.encouragementMarathi}"
        } else {
            phrase.encouragementMarathi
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
            voiceManager.speakIntroAndEnglish(
                marathiIntro = phrase.encouragementMarathi,
                englishSentence = phrase.english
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

    fun openSpelling(word: String) {
        val clean = word.filter { it.isLetter() }
        if (clean.isEmpty()) return
        _uiState.update { it.copy(spellingWord = clean) }
        voiceManager.spellWordAloud(clean)
        viewModelScope.launch {
            val unlocked = progressRepo.recordSpelledWord()
            if (unlocked.isNotEmpty()) {
                showBadgeBanner(unlocked.first())
            }
        }
    }

    fun replaySpelling() {
        val word = _uiState.value.spellingWord ?: return
        voiceManager.spellWordAloud(word)
    }

    fun speakSingleLetter(letter: Char) {
        voiceManager.speakLetter(letter)
    }

    fun closeSpelling() {
        voiceManager.stopSpeaking()
        _uiState.update { it.copy(spellingWord = null) }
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
        offlineTranslator.close()
    }
}
