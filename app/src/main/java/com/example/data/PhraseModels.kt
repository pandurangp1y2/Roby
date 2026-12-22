package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class PhraseCategory(
    val id: String,
    @StringRes val labelRes: Int,
    val emoji: String
) {
    SCHOOL("school", R.string.cat_school, "🏫"),
    HOME("home", R.string.cat_home, "🏠"),
    FRIENDS("friends", R.string.cat_friends, "🤝"),
    MANNERS("manners", R.string.cat_manners, "🙏"),
    HABITS("habits", R.string.cat_habits, "🌟")
}

data class PhraseItem(
    val id: String,
    val marathi: String,
    val keywords: List<String>,
    val english: String,
    val devanagariPronunciation: String,
    val encouragementMarathi: String,
    val category: PhraseCategory,
    val emoji: String
) {
    /** Words cleanly stripped of trailing punctuation for tappable spelling helper */
    val spellingWords: List<String>
        get() = english
            .split(Regex("\\s+"))
            .map { it.replace(Regex("[^A-Za-z']"), "") }
            .filter { it.isNotBlank() }
}

data class WordMatch(
    val word: String,
    val matched: Boolean
)

data class PracticeResult(
    val phraseId: String,
    val heardText: String,
    val stars: Int,
    val feedbackMarathi: String,
    val wordMatches: List<WordMatch>,
    val isNewBest: Boolean,
    val newlyUnlockedBadges: List<BadgeDefinition> = emptyList()
)

data class BadgeDefinition(
    val id: String,
    val titleMarathi: String,
    val descriptionMarathi: String,
    val emoji: String,
    val requirementMarathi: String,
    val isUnlocked: (ProgressSnapshot) -> Boolean
)

data class ProgressSnapshot(
    val phraseStars: Map<String, Int> = emptyMap(),
    val totalAttempts: Int = 0,
    val spelledWordsCount: Int = 0,
    val unlockedBadgeIds: Set<String> = emptySet()
) {
    val totalStars: Int get() = phraseStars.values.sum()
    val practicedPhraseCount: Int get() = phraseStars.size
    val perfectThreeStarCount: Int get() = phraseStars.values.count { it >= 3 }
}

enum class AppTab(@StringRes val labelRes: Int) {
    HOME(R.string.nav_home),
    ESSAY(R.string.nav_essay),
    DICTIONARY(R.string.nav_dictionary),
    BADGES(R.string.nav_badges)
}

data class EssayLine(
    val english: String,
    val devanagariPronunciation: String,
    val marathiMeaning: String
)

data class EssayResult(
    val titleEnglish: String,
    val titleMarathi: String,
    val lines: List<EssayLine>
)

enum class RobbyMood {
    IDLE,
    LISTENING,
    SPEAKING,
    THINKING,
    CELEBRATING,
    ENCOURAGING
}
