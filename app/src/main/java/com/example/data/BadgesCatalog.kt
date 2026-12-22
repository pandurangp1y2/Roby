package com.example.data

object BadgesCatalog {
    val allBadges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "first_step",
            titleMarathi = "पहिले पाऊल",
            descriptionMarathi = "पहिले इंग्रजी वाक्य बोलून दाखवले!",
            emoji = "🌱",
            requirementMarathi = "१ वाक्य सराव करा",
            isUnlocked = { it.practicedPhraseCount >= 1 }
        ),
        BadgeDefinition(
            id = "star_collector",
            titleMarathi = "तारा संग्राहक",
            descriptionMarathi = "एकूण १० चमकणारे तारे मिळवले!",
            emoji = "⭐",
            requirementMarathi = "१० तारे मिळवा",
            isUnlocked = { it.totalStars >= 10 }
        ),
        BadgeDefinition(
            id = "super_speller",
            titleMarathi = "सुपर स्पेलर",
            descriptionMarathi = "५ शब्दांचे स्पेलिंग शिकलात!",
            emoji = "🔤",
            requirementMarathi = "५ शब्द स्पेल करा",
            isUnlocked = { it.spelledWordsCount >= 5 }
        ),
        BadgeDefinition(
            id = "school_hero",
            titleMarathi = "शाळा हिरो",
            descriptionMarathi = "शाळेतील ३ वाक्ये बोलून दाखवली!",
            emoji = "🏫",
            requirementMarathi = "शाळेची ३ वाक्ये",
            isUnlocked = { snap ->
                OfflineDictionary.phrases
                    .filter { it.category == PhraseCategory.SCHOOL }
                    .count { (snap.phraseStars[it.id] ?: 0) > 0 } >= 3
            }
        ),
        BadgeDefinition(
            id = "polite_friend",
            titleMarathi = "नम्र मित्र",
            descriptionMarathi = "चांगल्या वागण्याची ३ वाक्ये शिकलात!",
            emoji = "🙏",
            requirementMarathi = "चांगले वागणे ३ वाक्ये",
            isUnlocked = { snap ->
                OfflineDictionary.phrases
                    .filter { it.category == PhraseCategory.MANNERS }
                    .count { (snap.phraseStars[it.id] ?: 0) > 0 } >= 3
            }
        ),
        BadgeDefinition(
            id = "good_habits_champ",
            titleMarathi = "सवयींचा चॅम्पियन",
            descriptionMarathi = "चांगल्या सवयींची ३ वाक्ये बोललात!",
            emoji = "🌿",
            requirementMarathi = "चांगल्या सवयी ३ वाक्ये",
            isUnlocked = { snap ->
                OfflineDictionary.phrases
                    .filter { it.category == PhraseCategory.HABITS }
                    .count { (snap.phraseStars[it.id] ?: 0) > 0 } >= 3
            }
        ),
        BadgeDefinition(
            id = "perfect_speaker",
            titleMarathi = "उत्तम वक्ता",
            descriptionMarathi = "५ वाक्यांना पूर्ण ३ तारे मिळवले!",
            emoji = "🎤",
            requirementMarathi = "५ वेळा ३ तारे",
            isUnlocked = { it.perfectThreeStarCount >= 5 }
        ),
        BadgeDefinition(
            id = "robby_best_friend",
            titleMarathi = "यादव सरांचा बेस्ट फ्रेंड",
            descriptionMarathi = "एकूण ३० तारे मिळवून यादव सरांना खुश केले!",
            emoji = "🤖",
            requirementMarathi = "३० तारे मिळवा",
            isUnlocked = { it.totalStars >= 30 }
        )
    )
}
