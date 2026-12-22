package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PhraseItem
import com.example.data.PracticeResult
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
import com.example.ui.theme.RobbyTealSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlashcardView(
    phrase: PhraseItem,
    bestStars: Int,
    isPracticeListening: Boolean,
    practiceResult: PracticeResult?,
    onListenNormal: () -> Unit,
    onListenSlow: () -> Unit,
    onTapWord: (String) -> Unit,
    onPracticeClick: () -> Unit,
    onNextPhrase: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = RobbyTeal.copy(alpha = 0.25f))
            .testTag("phrase_flashcard"),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        border = BorderStroke(2.5.dp, RobbyTeal.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: category pill + saved stars + close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = RobbyTealSoft,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "${phrase.category.emoji} ${stringResource(phrase.category.labelRes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RobbyTealDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Saved stars for this phrase
                    Row(
                        modifier = Modifier
                            .background(MarigoldSoft, RoundedCornerShape(14.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= bestStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (i <= bestStars) MarigoldDeep else Marigold.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_flashcard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = InkMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Marathi source sentence with emoji
            Text(
                text = "${phrase.emoji}  ${phrase.marathi}",
                style = MaterialTheme.typography.titleMedium,
                color = InkMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Big English Sentence Highlight Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(RobbyTealSoft.copy(alpha = 0.7f), CardWhite)
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.label_english_sentence),
                        style = MaterialTheme.typography.labelMedium,
                        color = RobbyTealDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = phrase.english,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 29.sp,
                            lineHeight = 36.sp
                        ),
                        color = InkDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("english_sentence_text")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Devanagari pronunciation badge
                    Surface(
                        color = MarigoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, Marigold)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.label_pronunciation),
                                style = MaterialTheme.typography.labelMedium,
                                color = MarigoldDark
                            )
                            Text(
                                text = phrase.devanagariPronunciation,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp
                                ),
                                color = InkDark,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Marathi encouragement ribbon
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = LeafGreenSoft,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "💚 ${phrase.encouragementMarathi}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LeafGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Audio Buttons: Normal (0.8f) & Slow (0.55f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onListenNormal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RobbyTeal,
                        contentColor = CardWhite
                    ),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("listen_normal_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.listen_normal),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onListenSlow,
                    border = BorderStroke(2.dp, RobbyTeal),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = RobbyTealSoft.copy(alpha = 0.4f),
                        contentColor = RobbyTealDark
                    ),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("listen_slow_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.listen_slow),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = OutlineSoft)
            Spacer(modifier = Modifier.height(12.dp))

            // Word-by-word spelling helper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spellcheck,
                    contentDescription = null,
                    tint = RobbyTealDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.label_spelling_helper),
                    style = MaterialTheme.typography.titleMedium,
                    color = RobbyTealDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                phrase.spellingWords.forEachIndexed { idx, word ->
                    Surface(
                        color = if (idx % 2 == 0) RobbyTealSoft else MarigoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (idx % 2 == 0) RobbyTeal.copy(alpha = 0.55f) else Marigold
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onTapWord(word) }
                            .testTag("spelling_word_$word")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                                color = InkDark
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "🔤",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Big Practice Mode Button ("मी बोलून दाखवतो")
            Button(
                onClick = onPracticeClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPracticeListening) CoralPeach else Marigold,
                    contentColor = if (isPracticeListening) CardWhite else InkDark
                ),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 15.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .testTag("practice_speak_button")
            ) {
                Icon(
                    imageVector = when {
                        isPracticeListening -> Icons.Rounded.Stop
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isPracticeListening) {
                        stringResource(R.string.practice_stop)
                    } else {
                        stringResource(R.string.practice_button)
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // Live listening indicator when practicing English
            AnimatedVisibility(visible = isPracticeListening) {
                Row(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .background(MarigoldSoft, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MarigoldDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.practice_listening),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkDark
                    )
                }
            }

            // Practice evaluation result card
            AnimatedVisibility(
                visible = practiceResult != null && practiceResult.phraseId == phrase.id,
                enter = fadeIn() + expandVertically()
            ) {
                if (practiceResult != null) {
                    PracticeResultCard(
                        result = practiceResult,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Next phrase action
            OutlinedButton(
                onClick = onNextPhrase,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, OutlineSoft),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("next_phrase_button")
            ) {
                Text(
                    text = "पुढचे वाक्य शिका",
                    style = MaterialTheme.typography.labelLarge,
                    color = RobbyTealDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = RobbyTealDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeResultCard(
    result: PracticeResult,
    modifier: Modifier = Modifier
) {
    val bgColor = when (result.stars) {
        3 -> LeafGreenSoft
        2 -> MarigoldSoft
        else -> RobbyTealSoft
    }
    val borderColor = when (result.stars) {
        3 -> LeafGreen
        2 -> MarigoldDeep
        else -> RobbyTeal
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("practice_result_card"),
        color = bgColor,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Big Stars Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    val filled = i <= result.stars
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = if (filled) Marigold else CardWhite.copy(alpha = 0.7f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (filled) Color.White else Marigold.copy(alpha = 0.6f),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (result.isNewBest) {
                Surface(
                    color = MarigoldLight,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "🎉 नवीन विक्रम!",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = result.feedbackMarathi,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Word-by-word match feedback chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                result.wordMatches.forEach { wm ->
                    Surface(
                        color = if (wm.matched) LeafGreen else MarigoldLight,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (wm.matched) "✓ ${wm.word}" else wm.word,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (wm.matched) CardWhite else InkDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${stringResource(R.string.practice_heard)} \"${result.heardText}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
