package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OfflineDictionary
import com.example.data.PhraseCategory
import com.example.data.PhraseItem
import com.example.data.ProgressSnapshot
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMedium
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.MarigoldSoft
import com.example.ui.theme.OutlineSoft
import com.example.ui.theme.RobbyTeal
import com.example.ui.theme.RobbyTealDark
import com.example.ui.theme.RobbyTealSoft

@Composable
fun DictionaryScreen(
    selectedCategory: PhraseCategory?,
    searchQuery: String,
    progress: ProgressSnapshot,
    onSelectCategory: (PhraseCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPhraseClick: (PhraseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredPhrases = remember(selectedCategory, searchQuery) {
        OfflineDictionary.filter(selectedCategory, searchQuery)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(top = 12.dp)
        ) {
            // Header
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "📖 ${stringResource(R.string.nav_dictionary)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = RobbyTealDark
                )
                Text(
                    text = "${OfflineDictionary.phrases.size} तयार उदाहरणे • मुख्य पानावर अमर्यादित वाक्ये विचारा!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.dictionary_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMedium
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = RobbyTeal
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                tint = InkMedium
                            )
                        }
                    }
                },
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
                    .padding(horizontal = 16.dp)
                    .testTag("dictionary_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterChip(
                    label = "✨ ${stringResource(R.string.cat_all)}",
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    testTag = "cat_chip_all"
                )
                PhraseCategory.entries.forEach { cat ->
                    CategoryFilterChip(
                        label = "${cat.emoji} ${stringResource(cat.labelRes)}",
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        testTag = "cat_chip_${cat.id}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredPhrases.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔍", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.dictionary_empty),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPhrases, key = { it.id }) { phrase ->
                        DictionaryPhraseCard(
                            phrase = phrase,
                            stars = progress.phraseStars[phrase.id] ?: 0,
                            onClick = { onPhraseClick(phrase) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = if (selected) RobbyTeal else CardWhite,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, if (selected) RobbyTealDark else OutlineSoft),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) CardWhite else InkDark
            )
        }
    }
}

@Composable
private fun DictionaryPhraseCard(
    phrase: PhraseItem,
    stars: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("dict_phrase_${phrase.id}"),
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (stars > 0) Marigold else OutlineSoft
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emoji circle
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(RobbyTealSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = phrase.emoji, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phrase.marathi,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = phrase.english,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = InkDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "उच्चार: ${phrase.devanagariPronunciation}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RobbyTealDark
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .background(MarigoldSoft, RoundedCornerShape(10.dp))
                        .padding(horizontal = 5.dp, vertical = 3.dp)
                ) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = if (i <= stars) MarigoldDeep else Marigold.copy(alpha = 0.45f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(RobbyTeal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = "ऐका",
                        tint = CardWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
