package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.ListeningMode
import com.example.audio.TranslatorModelState
import com.example.data.PhraseItem
import com.example.data.ProgressSnapshot
import com.example.data.RobbyMood
import com.example.ui.components.FlashcardView
import com.example.ui.components.RobbyMascot
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafGreenSoft
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDark
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealLight
import com.example.ui.theme.RobbyTealSoft
import com.example.viewmodel.RobbyUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: RobbyUiState,
    progress: ProgressSnapshot,
    mood: RobbyMood,
    listeningMode: ListeningMode,
    audioLevel: Float,
    translatorModelState: TranslatorModelState,
    onRetryModelDownload: () -> Unit,
    onMicAskClick: () -> Unit,
    onMarathiInputChange: (String) -> Unit,
    onSubmitQuery: () -> Unit,
    onSelectPhrase: (PhraseItem) -> Unit,
    onListenNormal: () -> Unit,
    onListenSlow: () -> Unit,
    onTapWord: (String) -> Unit,
    onPracticeClick: () -> Unit,
    onNextPhrase: () -> Unit,
    onCloseFlashcard: () -> Unit,
    onDismissStatus: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onRetryLastQuery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val isAskListening = listeningMode == ListeningMode.ASK_MARATHI
    val isPracticeListening = listeningMode == ListeningMode.PRACTICE_ENGLISH

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // === Cheerful Top Header ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_full_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = RobbyTealDark
                    )
                    Surface(
                        color = LeafGreenSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .testTag("translator_status_pill")
                    ) {
                        Text(
                            text = "✨ स्मार्ट AI • अचूक भाषांतर तयार!",
                            style = MaterialTheme.typography.labelMedium,
                            color = LeafGreen,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = RobbyTealSoft,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, RobbyTeal.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onOpenVoiceSettings() }
                            .testTag("open_voice_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = "आवाज सेटिंग",
                                tint = RobbyTealDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Total stars pill (clickable to open Badges tab!)
                    Surface(
                        color = MarigoldSoft,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(2.dp, Marigold),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onOpenBadges() }
                            .testTag("header_stars_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = stringResource(R.string.total_stars),
                                tint = MarigoldDeep,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${progress.totalStars}",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // === Animated Robby Mascot Stage ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MarigoldSoft.copy(alpha = 0.65f),
                                RobbyTealSoft.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(top = 4.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                RobbyMascot(
                    mood = mood,
                    audioLevel = audioLevel,
                    modifier = Modifier
                        .width(if (uiState.activePhrase != null) 168.dp else 210.dp)
                )
            }

            // Warm speech bubble from Robby
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CardWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, RobbyTealLight.copy(alpha = 0.6f)),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.robbyMessage,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        textAlign = TextAlign.Center
                    )
                    AnimatedVisibility(visible = uiState.isTranslating) {
                        LinearProgressIndicator(
                            color = RobbyTeal,
                            trackColor = RobbyTealSoft,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .padding(top = 8.dp)
                                .height(6.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = uiState.noExactMatch && uiState.lastQuery.isNotBlank() && !uiState.isTranslating
                    ) {
                        Button(
                            onClick = onRetryLastQuery,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RobbyTeal,
                                contentColor = CardWhite
                            ),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .heightIn(min = 48.dp)
                                .testTag("retry_translation_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "पुन्हा प्रयत्न करा",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Transient status message banner (only show when different from Robby's bubble)
            AnimatedVisibility(
                visible = uiState.statusMessage != null && uiState.statusMessage != uiState.robbyMessage
            ) {
                if (uiState.statusMessage != null) {
                    Surface(
                        color = MarigoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, Marigold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.statusMessage,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MarigoldDark,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onDismissStatus) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close),
                                    tint = MarigoldDark
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // === BIG MIC BUTTON ("दाबा आणि मराठीत विचारा") ===
            BigAskMicButton(
                isListening = isAskListening,
                onClick = {
                    focusManager.clearFocus()
                    onMicAskClick()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // === Marathi Text Input Fallback ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.marathiInput,
                    onValueChange = onMarathiInputChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.type_fallback_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMedium
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = RobbyTeal,
                        unfocusedBorderColor = OutlineSoft,
                        focusedTextColor = InkDark,
                        unfocusedTextColor = InkDark
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSubmitQuery()
                        }
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = RobbyTeal
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("marathi_input_field")
                )

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onSubmitQuery()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RobbyTeal,
                        contentColor = CardWhite
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    modifier = Modifier
                        .heightIn(min = 56.dp)
                        .testTag("search_marathi_button")
                ) {
                    Text(
                        text = stringResource(R.string.search_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // === BIG INTERACTIVE FLASHCARD ===
            AnimatedVisibility(
                visible = uiState.activePhrase != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (uiState.activePhrase != null) {
                    val savedStars = progress.phraseStars[uiState.activePhrase.id] ?: 0
                    FlashcardView(
                        phrase = uiState.activePhrase,
                        bestStars = savedStars,
                        isPracticeListening = isPracticeListening,
                        practiceResult = uiState.practiceResult,
                        onListenNormal = onListenNormal,
                        onListenSlow = onListenSlow,
                        onTapWord = onTapWord,
                        onPracticeClick = onPracticeClick,
                        onNextPhrase = onNextPhrase,
                        onClose = onCloseFlashcard
                    )
                }
            }

            // === Quick Starter / Suggestion Chips ===
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MarigoldDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (uiState.noExactMatch) {
                        "यासारखी वाक्ये निवडा:"
                    } else if (uiState.activePhrase != null) {
                        "अजून काही वाक्ये:"
                    } else {
                        stringResource(R.string.ask_examples_title)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = RobbyTealDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.suggestions.forEach { item ->
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, RobbyTeal.copy(alpha = 0.35f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                focusManager.clearFocus()
                                onSelectPhrase(item)
                            }
                            .testTag("starter_chip_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.emoji, fontSize = 17.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.marathi,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BigAskMicButton(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "mic_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val buttonScale = if (isListening) pulse else 1f
    val bgBrush = if (isListening) {
        Brush.horizontalGradient(listOf(CoralPeach, MarigoldDeep))
    } else {
        Brush.horizontalGradient(listOf(RobbyTeal, RobbyTealDark))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(buttonScale)
            .shadow(elevation = if (isListening) 12.dp else 6.dp, shape = RoundedCornerShape(28.dp))
            .background(brush = bgBrush, shape = RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("ask_mic_button"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isListening) CardWhite else Marigold,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = stringResource(R.string.mic_prompt),
                    tint = if (isListening) CoralPeach else InkDark,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = if (isListening) {
                        stringResource(R.string.mic_stop)
                    } else {
                        stringResource(R.string.mic_prompt)
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = CardWhite
                )
                Text(
                    text = if (isListening) {
                        stringResource(R.string.mic_listening)
                    } else {
                        "मराठीत बोल → यादव सर इंग्रजीत शिकवतील!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isListening) CardWhite.copy(alpha = 0.92f) else MarigoldLight
                )
            }
        }
    }
}
