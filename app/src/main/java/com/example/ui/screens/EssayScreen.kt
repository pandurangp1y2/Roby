package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EssayLine
import com.example.data.EssayResult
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

private val QUICK_TOPICS = listOf(
    "माझी शाळा" to "🏫",
    "माझी आई" to "👩",
    "गाय" to "🐄",
    "माझा मित्र" to "🤝",
    "झाडे आपले मित्र" to "🌳"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EssayScreen(
    essayInput: String,
    isListening: Boolean,
    isGenerating: Boolean,
    essayResult: EssayResult?,
    essayError: String?,
    onInputChange: (String) -> Unit,
    onMicClick: () -> Unit,
    onSelectTopic: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onClearClick: () -> Unit,
    onSpeakFullNormal: () -> Unit,
    onSpeakFullSlow: () -> Unit,
    onSpeakLine: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val lineCount = essayInput.lines().count { it.isNotBlank() }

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
                text = "📝 निबंध लिहा (मराठी → इंग्लिश)",
                style = MaterialTheme.typography.headlineMedium,
                color = RobbyTealDark,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "विषय निवडा किंवा माईक दाबून ८–१० मराठी ओळी बोला!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick topic chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_TOPICS.forEach { (topic, emoji) ->
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, RobbyTeal.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                focusManager.clearFocus()
                                onSelectTopic(topic)
                            }
                            .testTag("essay_topic_$topic")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Big append-by-mic button
            val bgBrush = if (isListening) {
                Brush.horizontalGradient(listOf(CoralPeach, MarigoldDeep))
            } else {
                Brush.horizontalGradient(listOf(RobbyTeal, RobbyTealDark))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brush = bgBrush, shape = RoundedCornerShape(24.dp))
                    .clickable {
                        focusManager.clearFocus()
                        onMicClick()
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("essay_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = if (isListening) CardWhite else Marigold,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = "निबंधाची मराठी ओळ बोला",
                            tint = if (isListening) CoralPeach else InkDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isListening) "थांबा..." else "बोला आणि ओळ जोडा",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CardWhite
                        )
                        Text(
                            text = if (isListening) "मराठी ओळ बोला — ती खाली आपोआप जोडली जाईल!" else "प्रत्येक वेळी दाबून नवीन ओळ बोला (८–१० ओळी)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isListening) CardWhite.copy(alpha = 0.92f) else MarigoldLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-line editable Marathi box
            OutlinedTextField(
                value = essayInput,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "उदा.\nमाझ्या शाळेचे नाव...\nमाझी शाळा खूप सुंदर आहे.\nइथे आम्ही खेळतो आणि शिकतो.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMedium
                    )
                },
                minLines = 4,
                maxLines = 10,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    focusedBorderColor = RobbyTeal,
                    unfocusedBorderColor = OutlineSoft,
                    focusedTextColor = InkDark,
                    unfocusedTextColor = InkDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("essay_input_field")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ओळी: $lineCount",
                    style = MaterialTheme.typography.labelLarge,
                    color = RobbyTealDark
                )
                if (essayInput.isNotBlank() || essayResult != null) {
                    OutlinedButton(
                        onClick = onClearClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineSoft),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("essay_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = CoralPeach,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "साफ करा",
                            style = MaterialTheme.typography.labelLarge,
                            color = CoralPeach
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Generate Essay button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onGenerateClick()
                },
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Marigold,
                    contentColor = InkDark
                ),
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("generate_essay_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isGenerating) "इंग्रजी निबंध तयार होत आहे..." else "इंग्रजी निबंध तयार करा",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            AnimatedVisibility(visible = isGenerating) {
                LinearProgressIndicator(
                    color = RobbyTeal,
                    trackColor = RobbyTealSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .height(6.dp)
                )
            }

            AnimatedVisibility(visible = essayError != null) {
                if (essayError != null) {
                    Surface(
                        color = MarigoldSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, Marigold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            text = essayError,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MarigoldDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Essay result card
            AnimatedVisibility(
                visible = essayResult != null,
                enter = fadeIn() + expandVertically()
            ) {
                if (essayResult != null) {
                    EssayResultCard(
                        result = essayResult,
                        onSpeakFullNormal = onSpeakFullNormal,
                        onSpeakFullSlow = onSpeakFullSlow,
                        onSpeakLine = onSpeakLine,
                        onCopy = {
                            val textToCopy = buildString {
                                appendLine("${essayResult.titleEnglish} (${essayResult.titleMarathi})")
                                appendLine()
                                essayResult.lines.forEachIndexed { idx, line ->
                                    appendLine("${idx + 1}. ${line.english}")
                                    appendLine("   उच्चार: ${line.devanagariPronunciation}")
                                    appendLine("   अर्थ: ${line.marathiMeaning}")
                                }
                            }
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("English Essay", textToCopy))
                            Toast.makeText(context, "निबंध कॉपी झाला! आता कोठेही पेस्ट करा.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EssayResultCard(
    result: EssayResult,
    onSpeakFullNormal: () -> Unit,
    onSpeakFullSlow: () -> Unit,
    onSpeakLine: (String) -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("essay_result_card"),
        shape = RoundedCornerShape(26.dp),
        color = CardWhite,
        border = BorderStroke(2.dp, RobbyTeal.copy(alpha = 0.45f)),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = result.titleEnglish,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = RobbyTealDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = result.titleMarathi,
                style = MaterialTheme.typography.titleMedium,
                color = InkMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Audio + Copy action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSpeakFullNormal,
                    colors = ButtonDefaults.buttonColors(containerColor = RobbyTeal, contentColor = CardWhite),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("essay_listen_full_button")
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("संपूर्ण ऐका", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onSpeakFullSlow,
                    border = BorderStroke(1.5.dp, RobbyTeal),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("essay_listen_slow_button")
                ) {
                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, tint = RobbyTealDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("हळू ऐका", style = MaterialTheme.typography.labelLarge, color = RobbyTealDark)
                }

                OutlinedButton(
                    onClick = onCopy,
                    border = BorderStroke(1.5.dp, Marigold),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("essay_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "कॉपी करा", tint = MarigoldDark, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = OutlineSoft)
            Spacer(modifier = Modifier.height(10.dp))

            result.lines.forEachIndexed { index, line ->
                EssayLineItem(
                    number = index + 1,
                    line = line,
                    onSpeak = { onSpeakLine(line.english) }
                )
                if (index < result.lines.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun EssayLineItem(
    number: Int,
    line: EssayLine,
    onSpeak: () -> Unit
) {
    Surface(
        color = if (number % 2 == 0) RobbyTealSoft.copy(alpha = 0.45f) else LeafGreenSoft.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(RobbyTealDark, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$number",
                    style = MaterialTheme.typography.labelLarge,
                    color = CardWhite
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = line.english,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = line.devanagariPronunciation,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MarigoldDark
                )
                if (line.marathiMeaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = line.marathiMeaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = LeafGreen
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.testTag("essay_line_speak_$number")
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "ही ओळ ऐका",
                    tint = RobbyTealDark
                )
            }
        }
    }
}
