package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BadgeDefinition
import com.example.data.BadgesCatalog
import com.example.data.OfflineDictionary
import com.example.data.PhraseCategory
import com.example.data.ProgressSnapshot
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralPeach
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafGreenSoft
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealSoft

@Composable
fun BadgesScreen(
    progress: ProgressSnapshot,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val customPracticedCount = progress.phraseStars.keys.count { it.startsWith("dyn_") }
    val earnedBadges = BadgesCatalog.allBadges.filter { it.id in progress.unlockedBadgeIds }
    val lockedBadges = BadgesCatalog.allBadges.filter { it.id !in progress.unlockedBadgeIds }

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
            Text(
                text = "🏆 ${stringResource(R.string.badges_title)}",
                style = MaterialTheme.typography.headlineMedium,
                color = RobbyTealDark,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Hero Stars Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(RobbyTeal, RobbyTealDark)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatPill(
                                emoji = "⭐",
                                value = "${progress.totalStars}",
                                label = stringResource(R.string.total_stars)
                            )
                            StatPill(
                                emoji = "🎯",
                                value = "${progress.practicedPhraseCount}",
                                label = stringResource(R.string.practiced_phrases)
                            )
                            StatPill(
                                emoji = "🔤",
                                value = "${progress.spelledWordsCount}",
                                label = "स्पेलिंग"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            color = CardWhite.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (customPracticedCount > 0) {
                                    "✨ अमर्यादित वाक्ये शिका! (नवीन विचारलेली: $customPracticedCount)"
                                } else {
                                    "✨ वाक्यांना कोणतीही मर्यादा नाही — कितीही वाक्ये शिका!"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MarigoldLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Earned Badges Section
            Text(
                text = "🎉 ${stringResource(R.string.badges_earned)} (${earnedBadges.size})",
                style = MaterialTheme.typography.titleLarge,
                color = LeafGreen,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (earnedBadges.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MarigoldSoft,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, Marigold)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🌟", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "यादव सरांसोबत पहिले वाक्य बोलून तुमचा पहिला बॅज जिंका!",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                BadgeGrid(badges = earnedBadges, unlocked = true)
            }

            // Locked Badges Section
            if (lockedBadges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "🔒 ${stringResource(R.string.badges_locked)} (${lockedBadges.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                BadgeGrid(badges = lockedBadges, unlocked = false)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Category Mastery Bars
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                border = BorderStroke(1.5.dp, OutlineSoft)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📚 तयार उदाहरणे (सराव प्रगती)",
                        style = MaterialTheme.typography.titleMedium,
                        color = RobbyTealDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "हे फक्त सरावासाठी तयार उदाहरणे आहेत — मुख्य पानावर अमर्यादित नवीन वाक्ये शिका!",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PhraseCategory.entries.forEach { cat ->
                        val itemsInCat = OfflineDictionary.phrases.filter { it.category == cat }
                        val done = itemsInCat.count { (progress.phraseStars[it.id] ?: 0) > 0 }
                        val catRatio = if (itemsInCat.isNotEmpty()) done.toFloat() / itemsInCat.size else 0f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${cat.emoji} ${stringResource(cat.labelRes)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkDark,
                                modifier = Modifier.width(126.dp)
                            )
                            LinearProgressIndicator(
                                progress = { catRatio.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = RobbyTeal,
                                trackColor = RobbyTealSoft
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$done/${itemsInCat.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RobbyTealDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Reset Progress Button
            OutlinedButton(
                onClick = { showResetDialog = true },
                border = BorderStroke(1.5.dp, CoralPeach.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPeach),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.reset_progress),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.reset_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_confirm_msg),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.confirm),
                        color = CoralPeach,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(text = stringResource(R.string.cancel), color = RobbyTealDark)
                }
            }
        )
    }
}

@Composable
private fun StatPill(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(CardWhite.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
            color = CardWhite
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = CardWhite.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun BadgeGrid(
    badges: List<BadgeDefinition>,
    unlocked: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        badges.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { badge ->
                    BadgeCard(
                        badge = badge,
                        unlocked = unlocked,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeDefinition,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .alpha(if (unlocked) 1f else 0.78f)
            .testTag("badge_card_${badge.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) CardWhite else RobbyTealSoft.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (unlocked) 2.dp else 1.5.dp,
            color = if (unlocked) Marigold else OutlineSoft
        ),
        shadowElevation = if (unlocked) 3.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (unlocked) MarigoldSoft else CardWhite.copy(alpha = 0.7f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Text(text = badge.emoji, fontSize = 28.sp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "लॉक आहे",
                        tint = InkMedium,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = badge.titleMarathi,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) InkDark else InkMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (unlocked) badge.descriptionMarathi else badge.requirementMarathi,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMedium,
                textAlign = TextAlign.Center
            )
            if (unlocked) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = LeafGreenSoft,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MarigoldDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "मिळाले!",
                            style = MaterialTheme.typography.labelMedium,
                            color = LeafGreen
                        )
                    }
                }
            }
        }
    }
}
