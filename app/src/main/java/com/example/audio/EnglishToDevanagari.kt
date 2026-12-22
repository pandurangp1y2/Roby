package com.example.audio

/**
 * Offline English-to-Marathi Devanagari pronunciation helper for dynamically translated sentences.
 * Uses a curated dictionary of high-frequency school/everyday English words plus rule-based
 * phonics transliteration so ANY English sentence gets a kid-friendly Devanagari reading guide.
 */
object EnglishToDevanagari {

    private val commonWordMap: Map<String, String> = mapOf(
        // Pronouns & common small words
        "i" to "आय", "i'm" to "आय ॲम", "i'll" to "आय विल", "i've" to "आय हॅव्ह",
        "me" to "मी", "my" to "माय", "mine" to "माईन", "myself" to "मायसेल्फ",
        "we" to "वी", "us" to "अस", "our" to "अवर", "ours" to "अवर्स",
        "you" to "यू", "your" to "युअर", "yours" to "युअर्स", "you're" to "यू आर",
        "he" to "ही", "him" to "हिम", "his" to "हिज",
        "she" to "शी", "her" to "हर", "hers" to "हर्स",
        "it" to "इट", "its" to "इट्स", "it's" to "इट इज",
        "they" to "दे", "them" to "देम", "their" to "देअर",
        "this" to "धिस", "that" to "दॅट", "these" to "दीज", "those" to "दोज",
        "here" to "हिअर", "there" to "देअर", "where" to "व्हेअर",
        "what" to "व्हॉट", "what's" to "व्हॉट इज", "when" to "व्हेन",
        "why" to "व्हाय", "who" to "हू", "whom" to "हूम", "whose" to "हूज",
        "which" to "व्हिच", "how" to "हाऊ",
        "a" to "अ", "an" to "ॲन", "the" to "द",
        "is" to "इज", "am" to "ॲम", "are" to "आर", "was" to "वॉज", "were" to "वेअर",
        "be" to "बी", "been" to "बीन", "being" to "बीइंग",
        "have" to "हॅव्ह", "has" to "हॅज", "had" to "हॅड",
        "do" to "डू", "does" to "डज", "did" to "डिड", "done" to "डन",
        "don't" to "डोन्ट", "doesn't" to "डझन्ट", "didn't" to "डिडन्ट",
        "can" to "कॅन", "can't" to "कान्ट", "cannot" to "कॅनॉट", "could" to "कुड",
        "will" to "विल", "won't" to "वोन्ट", "would" to "वुड",
        "shall" to "शॅल", "should" to "शुड", "may" to "मे", "might" to "माईट", "must" to "मस्ट",
        "let" to "लेट", "let's" to "लेट्स",
        "not" to "नॉट", "no" to "नो", "yes" to "येस", "ok" to "ओके", "okay" to "ओके",
        "and" to "अँड", "or" to "ऑर", "but" to "बट", "because" to "बिकॉज", "so" to "सो",
        "if" to "इफ", "then" to "देन", "than" to "दॅन", "also" to "ऑल्सो", "too" to "टू",
        "very" to "व्हेरी", "much" to "मच", "many" to "मेनी", "more" to "मोर", "most" to "मोस्ट",
        "some" to "सम", "any" to "एनी", "all" to "ऑल", "every" to "एव्हरी", "each" to "ईच",
        "only" to "ओन्ली", "just" to "जस्ट", "now" to "नाऊ", "always" to "ऑल्वेज",
        "never" to "नेव्हर", "sometimes" to "समटाईम्स", "often" to "ऑफन",
        "in" to "इन", "on" to "ऑन", "at" to "ॲट", "to" to "टू", "from" to "फ्रॉम",
        "for" to "फॉर", "of" to "ऑफ", "with" to "विथ", "without" to "विदाऊट",
        "about" to "अबाऊट", "into" to "इनटू", "out" to "आऊट", "up" to "अप", "down" to "डाऊन",
        "over" to "ओव्हर", "under" to "अंडर", "near" to "निअर", "far" to "फार",
        "before" to "बिफोर", "after" to "आफ्टर", "between" to "बिटवीन", "behind" to "बिहाईंड",
        "again" to "अगेन", "together" to "टुगेदर", "away" to "अवे", "back" to "बॅक",
        "by" to "बाय", "as" to "ॲज", "like" to "लाईक",

        // Greetings & manners
        "hello" to "हॅलो", "hi" to "हाय", "hey" to "हे", "bye" to "बाय", "goodbye" to "गुडबाय",
        "please" to "प्लीज", "thank" to "थँक", "thanks" to "थँक्स", "sorry" to "सॉरी",
        "welcome" to "वेलकम", "excuse" to "एक्सक्यूज", "good" to "गुड", "great" to "ग्रेट",
        "nice" to "नाईस", "happy" to "हॅपी", "birthday" to "बर्थडे", "congratulations" to "काँग्रॅच्युलेशन्स",
        "morning" to "मॉर्निंग", "afternoon" to "आफ्टरनून", "evening" to "इव्हिनिंग", "night" to "नाईट",
        "today" to "टुडे", "tomorrow" to "टुमॉरो", "yesterday" to "यस्टरडे", "daily" to "डेली",

        // Common verbs
        "go" to "गो", "going" to "गोइंग", "went" to "वेन्ट", "gone" to "गॉन",
        "come" to "कम", "coming" to "कमिंग", "came" to "केम",
        "eat" to "ईट", "eating" to "इटिंग", "ate" to "एट",
        "drink" to "ड्रिंक", "drinking" to "ड्रिंकिंग",
        "play" to "प्ले", "playing" to "प्लेइंग", "played" to "प्लेड",
        "read" to "रीड", "reading" to "रीडिंग",
        "write" to "राईट", "writing" to "रायटिंग", "wrote" to "रोट",
        "study" to "स्टडी", "studying" to "स्टडींग", "learn" to "लर्न", "learning" to "लर्निंग",
        "listen" to "लिसन", "hear" to "हिअर", "speak" to "स्पीक", "speaking" to "स्पीकिंग",
        "talk" to "टॉक", "tell" to "टेल", "say" to "से", "said" to "सेड", "ask" to "आस्क",
        "answer" to "आन्सर", "see" to "सी", "look" to "लुक", "watch" to "वॉच",
        "sit" to "सिट", "stand" to "स्टँड", "walk" to "वॉक", "run" to "रन", "running" to "रनिंग",
        "jump" to "जंप", "sleep" to "स्लीप", "sleeping" to "स्लीपिंग", "sleepy" to "स्लीपी",
        "wake" to "वेक", "open" to "ओपन", "close" to "क्लोज", "shut" to "शट",
        "give" to "गिव्ह", "take" to "टेक", "bring" to "ब्रिंग", "buy" to "बाय",
        "help" to "हेल्प", "love" to "लव्ह", "want" to "वॉन्ट", "need" to "नीड",
        "know" to "नो", "think" to "थिंक", "understand" to "अंडरस्टँड", "understood" to "अंडरस्टुड",
        "make" to "मेक", "making" to "मेकिंग", "work" to "वर्क", "working" to "वर्किंग",
        "wash" to "वॉश", "clean" to "क्लीन", "brush" to "ब्रश", "sing" to "सिंग", "dance" to "डान्स",
        "draw" to "ड्रॉ", "paint" to "पेन्ट", "cook" to "कुक", "cooking" to "कुकिंग",
        "call" to "कॉल", "called" to "कॉल्ड", "live" to "लिव्ह", "living" to "लिव्हिंग",
        "stay" to "स्टे", "wait" to "वेट", "start" to "स्टार्ट", "stop" to "स्टॉप",
        "finish" to "फिनिश", "finished" to "फिनिश्ड", "show" to "शो", "find" to "फाईंड",
        "forget" to "फॉरगेट", "remember" to "रिमेम्बर", "try" to "ट्राय", "use" to "यूज",
        "put" to "पुट", "keep" to "कीप", "feel" to "फील", "feeling" to "फिलिंग",
        "laugh" to "लाफ", "smile" to "स्माईल", "cry" to "क्राय", "crying" to "क्राईंग",
        "rain" to "रेन", "raining" to "रेनिंग", "save" to "सेव्ह", "plant" to "प्लांट",
        "cut" to "कट", "hold" to "होल्ड", "raise" to "रेज", "turn" to "टर्न", "off" to "ऑफ",
        "share" to "शेअर", "respect" to "रिस्पेक्ट", "explain" to "एक्सप्लेन",
        "meet" to "मीट", "win" to "विन", "lost" to "लॉस्ट", "wear" to "वेअर", "wearing" to "वेअरिंग",
        "pray" to "प्रे", "fly" to "फ्लाय", "swim" to "स्विम", "ride" to "राईड",

        // School, home & everyday nouns
        "school" to "स्कूल", "class" to "क्लास", "classroom" to "क्लासरूम",
        "teacher" to "टीचर", "sir" to "सर", "madam" to "मॅडम", "student" to "स्टुडंट",
        "friend" to "फ्रेंड", "friends" to "फ्रेंड्स", "best" to "बेस्ट",
        "name" to "नेम", "age" to "एज", "year" to "इयर", "years" to "इयर्स", "old" to "ओल्ड",
        "boy" to "बॉय", "girl" to "गर्ल", "child" to "चाईल्ड", "children" to "चिल्ड्रन",
        "mother" to "मदर", "mom" to "मॉम", "father" to "फादर", "dad" to "डॅड",
        "brother" to "ब्रदर", "sister" to "सिस्टर", "family" to "फॅमिली",
        "grandfather" to "ग्रँडफादर", "grandmother" to "ग्रँडमदर", "uncle" to "अंकल", "aunt" to "आन्ट",
        "home" to "होम", "house" to "हाऊस", "room" to "रूम", "kitchen" to "किचन",
        "village" to "व्हिलेज", "city" to "सिटी", "market" to "मार्केट", "temple" to "टेम्पल",
        "water" to "वॉटर", "milk" to "मिल्क", "tea" to "टी", "food" to "फूड",
        "lunch" to "लंच", "dinner" to "डिनर", "breakfast" to "ब्रेकफास्ट", "rice" to "राईस",
        "bread" to "ब्रेड", "fruit" to "फ्रूट", "fruits" to "फ्रुट्स", "mango" to "मँगो",
        "banana" to "बनाना", "apple" to "ॲपल", "orange" to "ऑरेंज", "grapes" to "ग्रेप्स",
        "book" to "बुक", "books" to "बुक्स", "notebook" to "नोटबुक", "bag" to "बॅग",
        "pen" to "पेन", "pencil" to "पेन्सिल", "eraser" to "इरेजर", "board" to "बोर्ड",
        "homework" to "होमवर्क", "exam" to "एक्झाम", "test" to "टेस्ट", "lesson" to "लेसन",
        "story" to "स्टोरी", "song" to "सॉंग", "songs" to "सॉंग्ज", "game" to "गेम",
        "cricket" to "क्रिकेट", "football" to "फुटबॉल", "ball" to "बॉल", "playground" to "प्लेग्राऊंड",
        "hand" to "हँड", "hands" to "हँड्स", "head" to "हेड", "eye" to "आय", "eyes" to "आईज",
        "ear" to "इअर", "nose" to "नोज", "mouth" to "माऊथ", "teeth" to "टीथ", "leg" to "लेग",
        "stomach" to "स्टमक", "fever" to "फीव्हर", "pain" to "पेन", "paining" to "पेनिंग",
        "clothes" to "क्लोद्स", "shirt" to "शर्ट", "shoes" to "शूज", "umbrella" to "अंब्रेला",
        "light" to "लाईट", "fan" to "फॅन", "door" to "डोअर", "window" to "विंडो",
        "chair" to "चेअर", "table" to "टेबल", "bed" to "बेड", "bus" to "बस", "bicycle" to "बायसिकल",
        "tree" to "ट्री", "trees" to "ट्रीज", "flower" to "फ्लॉवर", "sun" to "सन", "moon" to "मून",
        "sky" to "स्काय", "star" to "स्टार", "bird" to "बर्ड", "dog" to "डॉग", "cat" to "कॅट",
        "cow" to "काऊ", "elephant" to "एलिफंट", "tiger" to "टायगर", "lion" to "लायन", "monkey" to "मंकी",
        "time" to "टाईम", "clock" to "क्लॉक", "day" to "डे", "week" to "वीक", "month" to "मंथ",
        "monday" to "मंडे", "tuesday" to "ट्यूजडे", "wednesday" to "वेन्सडे",
        "thursday" to "थर्सडे", "friday" to "फ्रायडे", "saturday" to "सॅटरडे", "sunday" to "संडे",
        "holiday" to "हॉलिडे", "color" to "कलर", "colour" to "कलर",
        "english" to "इंग्लिश", "marathi" to "मराठी", "hindi" to "हिंदी", "maths" to "मॅथ्स",
        "science" to "सायन्स", "india" to "इंडिया", "maharashtra" to "महाराष्ट्र",
        "money" to "मनी", "people" to "पीपल", "world" to "वर्ल्ड", "life" to "लाईफ",
        "thing" to "थिंग", "place" to "प्लेस", "road" to "रोड", "shop" to "शॉप", "farm" to "फार्म",
        "farmer" to "फार्मर", "doctor" to "डॉक्टर", "police" to "पोलीस",
        "garbage" to "गार्बेज", "dustbin" to "डस्टबिन", "washroom" to "वॉशरूम", "bathroom" to "बाथरूम",
        "truth" to "ट्रुथ", "lie" to "लाय", "elder" to "एल्डर", "elders" to "एल्डर्स",

        // Adjectives & numbers
        "big" to "बिग", "small" to "स्मॉल", "tall" to "टॉल", "short" to "शॉर्ट",
        "new" to "न्यू", "hot" to "हॉट", "cold" to "कोल्ड", "warm" to "वॉर्म",
        "fast" to "फास्ट", "slow" to "स्लो", "early" to "अर्ली", "late" to "लेट",
        "beautiful" to "ब्युटीफुल", "pretty" to "प्रिटी", "strong" to "स्ट्रॉंग", "weak" to "वीक",
        "clever" to "क्लेव्हर", "smart" to "स्मार्ट", "kind" to "काईंड", "honest" to "ऑनेस्ट",
        "tasty" to "टेस्टी", "sweet" to "स्वीट", "hungry" to "हंग्री", "thirsty" to "थर्स्टी",
        "tired" to "टायर्ड", "sad" to "सॅड", "angry" to "ॲंग्री", "quiet" to "क्वाएट",
        "right" to "राईट", "wrong" to "रॉंग", "true" to "ट्रू", "false" to "फॉल्स",
        "fine" to "फाईन", "well" to "वेल", "sick" to "सिक", "healthy" to "हेल्दी",
        "favorite" to "फेव्हरिट", "favourite" to "फेव्हरिट", "easy" to "इझी", "hard" to "हार्ड",
        "red" to "रेड", "blue" to "ब्लू", "green" to "ग्रीन", "yellow" to "येलो",
        "black" to "ब्लॅक", "white" to "व्हाईट", "pink" to "पिंक", "brown" to "ब्राऊन", "purple" to "पर्पल",
        "one" to "वन", "two" to "टू", "three" to "थ्री", "four" to "फोर", "five" to "फाईव्ह",
        "six" to "सिक्स", "seven" to "सेव्हन", "eight" to "एट", "nine" to "नाईन", "ten" to "टेन",
        "eleven" to "इलेव्हन", "twelve" to "ट्वेल्व्ह", "twenty" to "ट्वेन्टी", "hundred" to "हंड्रेड",
        "first" to "फर्स्ट", "second" to "सेकंड", "third" to "थर्ड", "fourth" to "फोर्थ",
        "dear" to "डिअर", "ones" to "वन्स", "mouse" to "माऊस", "rat" to "रॅट",
        "mobile" to "मोबाईल", "charging" to "चार्जिंग", "full" to "फुल", "found" to "फाउंड",
        "phone" to "फोन", "battery" to "बॅटरी", "switch" to "स्विच", "important" to "इम्पॉर्टंट"
    )

    fun transliterate(englishSentence: String): String {
        val tokens = englishSentence.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return ""
        return tokens.joinToString(" ") { token ->
            val leading = token.takeWhile { !it.isLetterOrDigit() && it != '\'' }
            val trailing = token.takeLastWhile { !it.isLetterOrDigit() && it != '\'' }
            val core = token.removePrefix(leading).removeSuffix(trailing)
            if (core.isEmpty()) return@joinToString token
            val lower = core.lowercase().replace("’", "'")
            val dev = commonWordMap[lower]
                ?: commonWordMap[lower.removeSuffix("s")]?.let { "$it"+"्स" }
                ?: transliteratePhonics(lower)
            "$leading$dev$trailing"
        }
    }

    /**
     * Rule-based phonics transliteration fallback for words not in [commonWordMap].
     */
    private fun transliteratePhonics(word: String): String {
        if (word.all { it.isDigit() }) return word
        var s = word.replace(Regex("[^a-z]"), "")
        if (s.isEmpty()) return word

        // Handle common endings
        val suffixOut = StringBuilder()
        when {
            s.endsWith("tion") && s.length > 4 -> {
                s = s.dropLast(4); suffixOut.append("शन")
            }
            s.endsWith("sion") && s.length > 4 -> {
                s = s.dropLast(4); suffixOut.append("जन")
            }
            s.endsWith("ing") && s.length > 4 -> {
                s = s.dropLast(3); suffixOut.append("इंग")
            }
            s.endsWith("ness") && s.length > 5 -> {
                s = s.dropLast(4); suffixOut.append("नेस")
            }
            s.endsWith("ment") && s.length > 5 -> {
                s = s.dropLast(4); suffixOut.append("मेंट")
            }
            s.endsWith("ful") && s.length > 4 -> {
                s = s.dropLast(3); suffixOut.append("फुल")
            }
            s.endsWith("ly") && s.length > 3 -> {
                s = s.dropLast(2); suffixOut.append("ली")
            }
            s.endsWith("er") && s.length > 3 -> {
                s = s.dropLast(2); suffixOut.append("र")
            }
            s.endsWith("e") && s.length > 2 && s.dropLast(1).any { it in "aeiou" } -> {
                // Silent trailing 'e'
                s = s.dropLast(1)
            }
        }

        val out = StringBuilder()
        var i = 0
        while (i < s.length) {
            val rem = s.substring(i)
            when {
                rem.startsWith("igh") -> { out.append("ाय"); i += 3 }
                rem.startsWith("ch") -> { out.append("च"); i += 2 }
                rem.startsWith("sh") -> { out.append("श"); i += 2 }
                rem.startsWith("th") -> { out.append("थ"); i += 2 }
                rem.startsWith("ph") -> { out.append("फ"); i += 2 }
                rem.startsWith("wh") -> { out.append("व्ह"); i += 2 }
                rem.startsWith("ck") -> { out.append("क"); i += 2 }
                rem.startsWith("qu") -> { out.append("क्व"); i += 2 }
                rem.startsWith("ng") -> { out.append("ंग"); i += 2 }
                rem.startsWith("ee") || rem.startsWith("ea") -> { out.append("ी"); i += 2 }
                rem.startsWith("oo") -> { out.append("ू"); i += 2 }
                rem.startsWith("ai") || rem.startsWith("ay") -> { out.append("े"); i += 2 }
                rem.startsWith("oa") -> { out.append("ो"); i += 2 }
                rem.startsWith("oi") || rem.startsWith("oy") -> { out.append("ॉय"); i += 2 }
                rem.startsWith("ou") || rem.startsWith("ow") -> { out.append("ाऊ"); i += 2 }
                else -> {
                    val ch = s[i]
                    val next = s.getOrNull(i + 1)
                    // Skip doubled consonant
                    if (next == ch && ch !in "aeiou") {
                        i++
                        continue
                    }
                    val mapped = when (ch) {
                        'a' -> if (i == 0) "ॲ" else "ा"
                        'e' -> if (i == 0) "ए" else "े"
                        'i' -> if (i == 0) "इ" else "ि"
                        'o' -> if (i == 0) "ऑ" else "ो"
                        'u' -> if (i == 0) "अ" else "ु"
                        'b' -> "ब"
                        'c' -> if (next in listOf('e', 'i', 'y')) "स" else "क"
                        'd' -> "ड"
                        'f' -> "फ"
                        'g' -> if (next in listOf('e', 'i', 'y')) "ज" else "ग"
                        'h' -> "ह"
                        'j' -> "ज"
                        'k' -> "क"
                        'l' -> "ल"
                        'm' -> "म"
                        'n' -> "न"
                        'p' -> "प"
                        'q' -> "क"
                        'r' -> "र"
                        's' -> "स"
                        't' -> "ट"
                        'v' -> "व्ह"
                        'w' -> "व"
                        'x' -> "क्स"
                        'y' -> if (i == 0) "य" else "ी"
                        'z' -> "झ"
                        else -> ""
                    }
                    out.append(mapped)
                    i++
                }
            }
        }
        out.append(suffixOut)
        return out.toString().ifBlank { word }
    }
}
