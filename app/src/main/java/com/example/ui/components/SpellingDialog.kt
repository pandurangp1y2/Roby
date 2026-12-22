package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.EnglishToDevanagari
import com.example.ui.theme.BlockColors
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamBgTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafGreenSoft
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpellingDialog(
    word: String,
    activeLetterIndex: Int,
    marathiMeaning: String?,
    isLoadingMeaning: Boolean,
    onReplaySpelling: () -> Unit,
    onTapLetter: (Char) -> Unit,
    onDismiss: () -> Unit
) {
    val letters = word.uppercase().filter { it.isLetter() }.toList()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("spelling_dialog"),
            shape = RoundedCornerShape(30.dp),
            color = CreamBgTop,
            tonalElevation = 8.dp,
            border = BorderStroke(3.dp, RobbyTeal)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                            text = "🔤 स्पेलिंग शिका",
                            style = MaterialTheme.typography.titleMedium,
                            color = RobbyTealDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_spelling_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = InkDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Whole word headline
                Text(
                    text = word.uppercase(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        letterSpacing = 2.sp
                    ),
                    color = RobbyTealDark,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "कोणत्याही अक्षरावर दाबून त्याचा आवाज ऐका!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Big chunky colorful letter blocks: W - A - T - E - R
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    letters.forEachIndexed { index, ch ->
                        val isHighlighted = index == activeLetterIndex
                        val blockColor = BlockColors[index % BlockColors.size]
                        val scale by animateFloatAsState(
                            targetValue = if (isHighlighted) 1.18f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "letter_scale_$index"
                        )

                        Box(
                            modifier = Modifier
                                .scale(scale)
                                .shadow(
                                    elevation = if (isHighlighted) 10.dp else 4.dp,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .background(
                                    color = if (isHighlighted) Marigold else blockColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onTapLetter(ch) }
                                .padding(horizontal = 2.dp)
                                .size(width = 50.dp, height = 58.dp)
                                .testTag("letter_block_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            // Subtle bottom tactile lip
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(
                                        color = Color.Black.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                                    )
                            )
                            Text(
                                text = ch.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isHighlighted) InkDark else CardWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Devanagari pronunciation badge (avoids repeating the spelling twice)
                val pronunciation = remember(word) { EnglishToDevanagari.transliterate(word) }
                Surface(
                    color = MarigoldLight.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("spelling_pronunciation")
                ) {
                    Text(
                        text = "उच्चार: $pronunciation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = InkDark,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }

                if (isLoadingMeaning || !marathiMeaning.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = LeafGreenSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, LeafGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spelling_marathi_meaning")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "मराठी अर्थ",
                                style = MaterialTheme.typography.labelMedium,
                                color = LeafGreen
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            if (isLoadingMeaning && marathiMeaning.isNullOrBlank()) {
                                CircularProgressIndicator(
                                    color = LeafGreen,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = marathiMeaning.orEmpty(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Replay spelling button
                Button(
                    onClick = onReplaySpelling,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RobbyTeal,
                        contentColor = CardWhite
                    ),
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("replay_spelling_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.spell_word_listen),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Circular helper badge showing letter count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Marigold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "एकूण अक्षरे: ${letters.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMedium
                    )
                }
            }
        }
    }
}
