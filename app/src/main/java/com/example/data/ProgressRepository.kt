package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.robbyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "robby_progress_prefs"
)

class ProgressRepository(private val context: Context) {

    private companion object {
        val KEY_TOTAL_ATTEMPTS = intPreferencesKey("total_attempts")
        val KEY_SPELLED_COUNT = intPreferencesKey("spelled_words_count")
        val KEY_UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badge_ids")
        val KEY_PREFERRED_EN_VOICE = stringPreferencesKey("preferred_en_voice")
        val KEY_PREFERRED_MR_VOICE = stringPreferencesKey("preferred_mr_voice")
        const val PHRASE_STAR_PREFIX = "phrase_stars_"
    }

    val preferredEnglishVoiceFlow: Flow<String?> = context.robbyDataStore.data.map { prefs ->
        prefs[KEY_PREFERRED_EN_VOICE]?.takeIf { it.isNotBlank() }
    }

    val preferredMarathiVoiceFlow: Flow<String?> = context.robbyDataStore.data.map { prefs ->
        prefs[KEY_PREFERRED_MR_VOICE]?.takeIf { it.isNotBlank() }
    }

    suspend fun savePreferredEnglishVoice(voiceName: String?) {
        context.robbyDataStore.edit { prefs ->
            if (voiceName.isNullOrBlank()) prefs.remove(KEY_PREFERRED_EN_VOICE)
            else prefs[KEY_PREFERRED_EN_VOICE] = voiceName
        }
    }

    suspend fun savePreferredMarathiVoice(voiceName: String?) {
        context.robbyDataStore.edit { prefs ->
            if (voiceName.isNullOrBlank()) prefs.remove(KEY_PREFERRED_MR_VOICE)
            else prefs[KEY_PREFERRED_MR_VOICE] = voiceName
        }
    }

    val progressFlow: Flow<ProgressSnapshot> = context.robbyDataStore.data.map { prefs ->
        val starMap = mutableMapOf<String, Int>()
        prefs.asMap().forEach { (key, value) ->
            if (key.name.startsWith(PHRASE_STAR_PREFIX) && value is Int && value > 0) {
                val phraseId = key.name.removePrefix(PHRASE_STAR_PREFIX)
                starMap[phraseId] = value.coerceIn(1, 3)
            }
        }
        val baseSnapshot = ProgressSnapshot(
            phraseStars = starMap,
            totalAttempts = prefs[KEY_TOTAL_ATTEMPTS] ?: 0,
            spelledWordsCount = prefs[KEY_SPELLED_COUNT] ?: 0,
            unlockedBadgeIds = prefs[KEY_UNLOCKED_BADGES] ?: emptySet()
        )
        // Reconcile computed unlocked badges so UI stays always accurate
        val computedBadges = BadgesCatalog.allBadges
            .filter { it.isUnlocked(baseSnapshot) }
            .map { it.id }
            .toSet()
        baseSnapshot.copy(unlockedBadgeIds = baseSnapshot.unlockedBadgeIds + computedBadges)
    }

    suspend fun recordPracticeAttempt(
        phraseId: String,
        starsEarned: Int
    ): Pair<Boolean, List<BadgeDefinition>> {
        var isNewBest = false
        val newlyUnlocked = mutableListOf<BadgeDefinition>()

        context.robbyDataStore.edit { prefs ->
            val currentAttempts = prefs[KEY_TOTAL_ATTEMPTS] ?: 0
            prefs[KEY_TOTAL_ATTEMPTS] = currentAttempts + 1

            val starKey = intPreferencesKey("$PHRASE_STAR_PREFIX$phraseId")
            val prevBest = prefs[starKey] ?: 0
            val clamped = starsEarned.coerceIn(1, 3)
            if (clamped > prevBest) {
                prefs[starKey] = clamped
                isNewBest = true
            }

            val updatedSnapshot = buildSnapshotFromPrefs(prefs)
            val prevBadges = prefs[KEY_UNLOCKED_BADGES] ?: emptySet()
            val nowUnlocked = mutableSetOf<String>().apply { addAll(prevBadges) }
            BadgesCatalog.allBadges.forEach { badge ->
                if (badge.id !in prevBadges && badge.isUnlocked(updatedSnapshot)) {
                    nowUnlocked.add(badge.id)
                    newlyUnlocked.add(badge)
                }
            }
            prefs[KEY_UNLOCKED_BADGES] = nowUnlocked
        }
        return isNewBest to newlyUnlocked
    }

    suspend fun recordSpelledWord(): List<BadgeDefinition> {
        val newlyUnlocked = mutableListOf<BadgeDefinition>()
        context.robbyDataStore.edit { prefs ->
            val current = prefs[KEY_SPELLED_COUNT] ?: 0
            prefs[KEY_SPELLED_COUNT] = current + 1

            val updatedSnapshot = buildSnapshotFromPrefs(prefs)
            val prevBadges = prefs[KEY_UNLOCKED_BADGES] ?: emptySet()
            val nowUnlocked = mutableSetOf<String>().apply { addAll(prevBadges) }
            BadgesCatalog.allBadges.forEach { badge ->
                if (badge.id !in prevBadges && badge.isUnlocked(updatedSnapshot)) {
                    nowUnlocked.add(badge.id)
                    newlyUnlocked.add(badge)
                }
            }
            prefs[KEY_UNLOCKED_BADGES] = nowUnlocked
        }
        return newlyUnlocked
    }

    suspend fun resetAll() {
        context.robbyDataStore.edit { it.clear() }
    }

    private fun buildSnapshotFromPrefs(prefs: Preferences): ProgressSnapshot {
        val starMap = mutableMapOf<String, Int>()
        prefs.asMap().forEach { (key, value) ->
            if (key.name.startsWith(PHRASE_STAR_PREFIX) && value is Int && value > 0) {
                starMap[key.name.removePrefix(PHRASE_STAR_PREFIX)] = value.coerceIn(1, 3)
            }
        }
        return ProgressSnapshot(
            phraseStars = starMap,
            totalAttempts = prefs[KEY_TOTAL_ATTEMPTS] ?: 0,
            spelledWordsCount = prefs[KEY_SPELLED_COUNT] ?: 0,
            unlockedBadgeIds = prefs[KEY_UNLOCKED_BADGES] ?: emptySet()
        )
    }
}
