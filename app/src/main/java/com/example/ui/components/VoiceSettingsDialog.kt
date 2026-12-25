package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.audio.VoiceInventory
import com.example.audio.VoiceOption
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamBgTop
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.LeafGreenSoft
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDark
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealSoft

@Composable
fun VoiceSettingsDialog(
    inventory: VoiceInventory,
    onSelectEnglishVoice: (String) -> Unit,
    onSelectMarathiVoice: (String) -> Unit,
    onPreviewEnglish: (String) -> Unit,
    onPreviewMarathi: (String) -> Unit,
    onResetAuto: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("voice_settings_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CreamBgTop,
            border = BorderStroke(2.5.dp, RobbyTeal),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🔊 आवाज सेटिंग",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = RobbyTealDark
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_voice_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "बंद करा",
                            tint = InkDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 390.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Status summary
                    Surface(
                        color = if (inventory.isUsingIndianEnglish) LeafGreenSoft else MarigoldSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (inventory.isUsingIndianEnglish) {
                                "✓ भारतीय इंग्रजी उच्चार (en-IN) सुरू आहे!"
                            } else {
                                "⚠ या फोनवर भारतीय इंग्रजी आवाज पॅक डाउनलोड केलेला नाही. खालील 'आवाज डाउनलोड करा' बटण दाबून English (India) डाउनलोड करा!"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (inventory.isUsingIndianEnglish) LeafGreen else MarigoldDark,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = "इंग्रजी आवाज (भारतीय निवडा):",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RobbyTealDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    if (inventory.englishVoices.isEmpty()) {
                        Text(
                            text = "इंग्रजी आवाज यादी उपलब्ध नाही.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMedium
                        )
                    } else {
                        inventory.englishVoices.forEach { option ->
                            VoiceOptionRow(
                                option = option,
                                selected = option.name == inventory.activeEnglishVoiceName,
                                onSelect = { onSelectEnglishVoice(option.name) },
                                onPreview = { onPreviewEnglish(option.name) }
                            )
                        }
                    }

                    HorizontalDivider(color = OutlineSoft, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "मराठी / देवनागरी अर्थ आवाज (पुरुष निवडा):",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = RobbyTealDark
                    )

                    if (!inventory.isMarathiConfirmedMale) {
                        Surface(
                            color = MarigoldSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "टीप: या फोनवर मराठी/हिंदी पुरुषाचा आवाज पॅक नसल्यास आवाज वेगळा ऐकू येतो. 'आवाज डाउनलोड करा' मधून Hindi (India) पुरुषाचा आवाज डाउनलोड करा.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MarigoldDark,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                    }

                    if (inventory.marathiVoices.isEmpty()) {
                        Text(
                            text = "मराठी/हिंदी आवाज यादी उपलब्ध नाही.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMedium
                        )
                    } else {
                        inventory.marathiVoices.forEach { option ->
                            VoiceOptionRow(
                                option = option,
                                selected = option.name == inventory.activeMarathiVoiceName,
                                onSelect = { onSelectMarathiVoice(option.name) },
                                onPreview = { onPreviewMarathi(option.name) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetAuto,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, RobbyTeal),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("voice_reset_auto_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = RobbyTealDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "स्वयंचलित",
                            style = MaterialTheme.typography.labelLarge,
                            color = RobbyTealDark
                        )
                    }

                    Button(
                        onClick = onOpenTtsSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RobbyTeal,
                            contentColor = CardWhite
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("open_tts_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "आवाज डाउनलोड",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceOptionRow(
    option: VoiceOption,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        color = if (selected) RobbyTealSoft else CardWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) RobbyTeal else OutlineSoft
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "निवडलेले",
                    tint = RobbyTealDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = InkDark
                )
                Text(
                    text = if (option.isOffline) "ऑफलाईन तयार" else "इंटरनेट आवाज",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (option.isOffline) LeafGreen else MarigoldDark
                )
            }
            IconButton(
                onClick = onPreview,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "चाचणी ऐका",
                    tint = if (selected) RobbyTealDark else Marigold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
