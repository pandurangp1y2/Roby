package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.configureAppCheck
import com.example.data.AppTab
import com.example.data.BadgeDefinition
import com.example.ui.components.SpellingDialog
import com.example.ui.components.VoiceSettingsDialog
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.EssayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamBgBottom
import com.example.ui.theme.CreamBgTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealSoft
import com.example.ui.theme.RobbyTheme
import com.example.viewmodel.RobbyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            RobbyTheme {
                RobbyAppRoot()
            }
        }
    }
}

private enum class PendingMicAction {
    ASK_MARATHI,
    PRACTICE_ENGLISH,
    ESSAY_MARATHI
}

@Composable
private fun RobbyAppRoot(
    viewModel: RobbyViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val mood by viewModel.robbyMood.collectAsStateWithLifecycle()
    val listeningMode by viewModel.listeningMode.collectAsStateWithLifecycle()
    val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
    val activeSpellingIndex by viewModel.activeSpellingIndex.collectAsStateWithLifecycle()
    val systemMicRequest by viewModel.systemMicRequest.collectAsStateWithLifecycle()
    val translatorModelState by viewModel.translatorModelState.collectAsStateWithLifecycle()
    val voiceInventory by viewModel.voiceInventory.collectAsStateWithLifecycle()

    var pendingMicAction by remember { mutableStateOf<PendingMicAction?>(null) }
    var activeSystemMicMode by remember { mutableStateOf(com.example.audio.ListeningMode.NONE) }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val mode = activeSystemMicMode
        activeSystemMicMode = com.example.audio.ListeningMode.NONE
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            viewModel.handleSystemMicResults(mode, matches)
        }
    }

    LaunchedEffect(systemMicRequest) {
        val mode = systemMicRequest ?: return@LaunchedEffect
        viewModel.consumeSystemMicRequest()
        activeSystemMicMode = mode
        runCatching {
            systemVoiceLauncher.launch(viewModel.buildSystemVoiceIntent(mode))
        }.onFailure {
            activeSystemMicMode = com.example.audio.ListeningMode.NONE
            viewModel.reportSystemMicUnavailable()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingMicAction
        pendingMicAction = null
        if (granted) {
            when (action) {
                PendingMicAction.ASK_MARATHI -> viewModel.toggleAskMarathiMic()
                PendingMicAction.PRACTICE_ENGLISH -> viewModel.togglePracticeEnglishMic()
                PendingMicAction.ESSAY_MARATHI -> viewModel.toggleEssayMic()
                null -> Unit
            }
        } else {
            viewModel.reportMicPermissionDenied()
        }
    }

    fun runWithMicPermission(action: PendingMicAction) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            when (action) {
                PendingMicAction.ASK_MARATHI -> viewModel.toggleAskMarathiMic()
                PendingMicAction.PRACTICE_ENGLISH -> viewModel.togglePracticeEnglishMic()
                PendingMicAction.ESSAY_MARATHI -> viewModel.toggleEssayMic()
            }
        } else {
            pendingMicAction = action
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Back button behavior for secondary tabs & open flashcards
    BackHandler(enabled = uiState.currentTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }
    BackHandler(enabled = uiState.currentTab == AppTab.HOME && uiState.activePhrase != null && uiState.spellingWord == null) {
        viewModel.clearActivePhrase()
    }

    val warmBackground = Brush.verticalGradient(
        colors = listOf(CreamBgTop, CreamBgBottom)
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(warmBackground)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = CardWhite.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = uiState.currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = RobbyTealDark,
                                selectedTextColor = RobbyTealDark,
                                indicatorColor = RobbyTealSoft,
                                unselectedIconColor = InkMedium,
                                unselectedTextColor = InkMedium
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TabContent(
                        uiState = uiState,
                        progress = progress,
                        mood = mood,
                        listeningMode = listeningMode,
                        audioLevel = audioLevel,
                        translatorModelState = translatorModelState,
                        onMicAskClick = { runWithMicPermission(PendingMicAction.ASK_MARATHI) },
                        onPracticeClick = { runWithMicPermission(PendingMicAction.PRACTICE_ENGLISH) },
                        onEssayMicClick = { runWithMicPermission(PendingMicAction.ESSAY_MARATHI) },
                        viewModel = viewModel
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = CardWhite,
                        tonalElevation = 6.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RobbyTealDark,
                                    selectedTextColor = RobbyTealDark,
                                    indicatorColor = RobbyTealSoft,
                                    unselectedIconColor = InkMedium,
                                    unselectedTextColor = InkMedium
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    TabContent(
                        uiState = uiState,
                        progress = progress,
                        mood = mood,
                        listeningMode = listeningMode,
                        audioLevel = audioLevel,
                        translatorModelState = translatorModelState,
                        onMicAskClick = { runWithMicPermission(PendingMicAction.ASK_MARATHI) },
                        onPracticeClick = { runWithMicPermission(PendingMicAction.PRACTICE_ENGLISH) },
                        onEssayMicClick = { runWithMicPermission(PendingMicAction.ESSAY_MARATHI) },
                        viewModel = viewModel
                    )
                }
            }
        }

        // Floating celebratory badge unlocked banner
        AnimatedVisibility(
            visible = uiState.showBadgeBanner != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            uiState.showBadgeBanner?.let { badge ->
                BadgeUnlockedBanner(
                    badge = badge,
                    onClick = {
                        viewModel.dismissBadgeBanner()
                        viewModel.selectTab(AppTab.BADGES)
                    }
                )
            }
        }
    }

    // Spelling Helper Modal Dialog
    uiState.spellingWord?.let { word ->
        SpellingDialog(
            word = word,
            activeLetterIndex = activeSpellingIndex,
            marathiMeaning = uiState.spellingMeaning,
            isLoadingMeaning = uiState.isLoadingSpellingMeaning,
            onReplaySpelling = viewModel::replaySpelling,
            onTapLetter = viewModel::speakSingleLetter,
            onDismiss = viewModel::closeSpelling
        )
    }

    // Voice Settings Dialog (Indian English & Male Marathi/Hindi selector)
    if (uiState.showVoiceDialog) {
        VoiceSettingsDialog(
            inventory = voiceInventory,
            onSelectEnglishVoice = viewModel::selectEnglishVoice,
            onSelectMarathiVoice = viewModel::selectMarathiVoice,
            onPreviewEnglish = viewModel::previewEnglishVoice,
            onPreviewMarathi = viewModel::previewMarathiVoice,
            onResetAuto = viewModel::resetVoicesToAuto,
            onOpenTtsSettings = {
                runCatching {
                    val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
            },
            onDismiss = viewModel::closeVoiceDialog
        )
    }
}

@Composable
private fun TabContent(
    uiState: com.example.viewmodel.RobbyUiState,
    progress: com.example.data.ProgressSnapshot,
    mood: com.example.data.RobbyMood,
    listeningMode: com.example.audio.ListeningMode,
    audioLevel: Float,
    translatorModelState: com.example.audio.TranslatorModelState,
    onMicAskClick: () -> Unit,
    onPracticeClick: () -> Unit,
    onEssayMicClick: () -> Unit,
    viewModel: RobbyViewModel
) {
    when (uiState.currentTab) {
        AppTab.HOME -> HomeScreen(
            uiState = uiState,
            progress = progress,
            mood = mood,
            listeningMode = listeningMode,
            audioLevel = audioLevel,
            translatorModelState = translatorModelState,
            onRetryModelDownload = viewModel::retryTranslatorDownload,
            onMicAskClick = onMicAskClick,
            onMarathiInputChange = viewModel::updateMarathiInput,
            onSubmitQuery = { viewModel.submitMarathiQuery() },
            onSelectPhrase = { viewModel.showPhrase(it, autoSpeak = true) },
            onListenNormal = viewModel::speakActiveNormal,
            onListenSlow = viewModel::speakActiveSlow,
            onTapWord = viewModel::openSpelling,
            onPracticeClick = onPracticeClick,
            onNextPhrase = viewModel::showNextPhrase,
            onCloseFlashcard = viewModel::clearActivePhrase,
            onDismissStatus = viewModel::dismissStatus,
            onOpenBadges = { viewModel.selectTab(AppTab.BADGES) },
            onOpenVoiceSettings = viewModel::openVoiceDialog,
            onRetryLastQuery = viewModel::retryLastQuery
        )

        AppTab.ESSAY -> EssayScreen(
            essayInput = uiState.essayInput,
            isListening = listeningMode == com.example.audio.ListeningMode.ESSAY_MARATHI,
            isGenerating = uiState.isGeneratingEssay,
            essayResult = uiState.essayResult,
            essayError = uiState.essayError,
            onInputChange = viewModel::updateEssayInput,
            onMicClick = onEssayMicClick,
            onSelectTopic = viewModel::selectEssayTopic,
            onGenerateClick = { viewModel.generateEssay() },
            onClearClick = viewModel::clearEssay,
            onSpeakFullNormal = viewModel::speakEssayNormal,
            onSpeakFullSlow = viewModel::speakEssaySlow,
            onSpeakLine = viewModel::speakEssayLine
        )

        AppTab.DICTIONARY -> DictionaryScreen(
            selectedCategory = uiState.selectedCategory,
            searchQuery = uiState.dictionaryQuery,
            progress = progress,
            onSelectCategory = viewModel::selectDictionaryCategory,
            onSearchQueryChange = viewModel::updateDictionaryQuery,
            onPhraseClick = { viewModel.showPhrase(it, autoSpeak = true) }
        )

        AppTab.BADGES -> BadgesScreen(
            progress = progress,
            onResetProgress = viewModel::resetProgress
        )
    }
}

@Composable
private fun BadgeUnlockedBanner(
    badge: BadgeDefinition,
    onClick: () -> Unit
) {
    Surface(
        color = MarigoldSoft,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.5.dp, Marigold),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("badge_unlocked_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = badge.emoji, fontSize = 30.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "🎉 नवीन बॅज मिळाला!",
                    style = MaterialTheme.typography.labelLarge,
                    color = RobbyTealDark
                )
                Text(
                    text = badge.titleMarathi,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkDark
                )
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.SmartToy else Icons.Outlined.SmartToy
    AppTab.ESSAY -> if (selected) Icons.Rounded.EditNote else Icons.Outlined.EditNote
    AppTab.DICTIONARY -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    AppTab.BADGES -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
}
