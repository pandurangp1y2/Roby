package com.example.audio

import java.util.concurrent.ConcurrentHashMap

/**
 * Instant 0ms Marathi meaning lookup for English words:
 * 1) Checks dynamic meanings returned inline by SmartTranslator for the active sentence.
 * 2) Falls back to a built-in dictionary of common primary-school English words.
 */
object MarathiWordMeanings {

    private val dynamicCache = ConcurrentHashMap<String, String>()

    fun rememberMeanings(meanings: Map<String, String>) {
        meanings.forEach { (rawWord, rawMeaning) ->
            val key = normalize(rawWord)
            val meaning = rawMeaning.trim()
            if (key.isNotEmpty() && meaning.isNotEmpty()) {
                if (dynamicCache.size > 500) dynamicCache.clear()
                dynamicCache[key] = meaning
            }
        }
    }

    fun rememberMeaning(word: String, meaning: String) {
        val key = normalize(word)
        val clean = meaning.trim()
        if (key.isNotEmpty() && clean.isNotEmpty()) {
            dynamicCache[key] = clean
        }
    }

    fun lookup(word: String): String? {
        val key = normalize(word)
        if (key.isEmpty()) return null
        return dynamicCache[key]
            ?: builtInMeanings[key]
            ?: builtInMeanings[key.removeSuffix("s")]
            ?: builtInMeanings[key.removeSuffix("es")]
            ?: builtInMeanings[key.removeSuffix("ing")]
            ?: builtInMeanings[key.removeSuffix("ed")]
    }

    private fun normalize(word: String): String =
        word.lowercase().replace(Regex("[^a-z']"), "").trim('\'')

    private val builtInMeanings: Map<String, String> = mapOf(
        // Pronouns & basic grammar
        "i" to "मी", "me" to "मला", "my" to "माझे", "mine" to "माझे",
        "we" to "आम्ही", "us" to "आम्हाला", "our" to "आमचे",
        "you" to "तू / तुम्ही", "your" to "तुमचे",
        "he" to "तो", "him" to "त्याला", "his" to "त्याचे",
        "she" to "ती", "her" to "तिचे",
        "it" to "ते", "its" to "त्याचे",
        "they" to "ते / त्या", "them" to "त्यांना", "their" to "त्यांचे",
        "this" to "हे", "that" to "ते", "these" to "ही", "those" to "ती",
        "here" to "इथे", "there" to "तिथे", "where" to "कुठे",
        "what" to "काय", "when" to "केव्हा", "why" to "का", "who" to "कोण", "which" to "कोणते", "how" to "कसे",
        "is" to "आहे", "am" to "आहे", "are" to "आहेत", "was" to "होता / होते", "were" to "होते",
        "have" to "आहे / जवळ आहे", "has" to "आहे", "had" to "होते",
        "can" to "शकतो", "may" to "परवानगी / शकतो", "will" to "करेल", "must" to "पाहिजेच",
        "should" to "पाहिजे", "would" to "करेल / होईल", "do" to "करणे", "does" to "करतो", "did" to "केले",
        "not" to "नाही", "no" to "नाही", "yes" to "होय", "and" to "आणि", "or" to "किंवा",
        "but" to "पण", "because" to "कारण", "with" to "सोबत", "without" to "शिवाय",
        "in" to "मध्ये", "on" to "वर", "at" to "ला / जवळ", "to" to "कडे / ला", "from" to "पासून",
        "for" to "साठी", "of" to "चे", "near" to "जवळ", "far" to "दूर", "under" to "खाली", "over" to "वरून",
        "before" to "आधी", "after" to "नंतर", "very" to "खूप", "much" to "जास्त", "many" to "अनेक",
        "all" to "सर्व", "every" to "प्रत्येक", "some" to "काही", "always" to "नेहमी", "never" to "कधीही नाही",
        "again" to "पुन्हा", "together" to "एकत्र", "now" to "आता", "today" to "आज",
        "tomorrow" to "उद्या", "yesterday" to "काल", "daily" to "दररोज",

        // Manners & greetings
        "hello" to "नमस्कार", "hi" to "हाय", "please" to "कृपया", "thank" to "धन्यवाद",
        "thanks" to "धन्यवाद", "sorry" to "माफ करा", "welcome" to "स्वागत आहे",
        "excuse" to "माफ करा", "good" to "चांगले", "great" to "उत्तम", "nice" to "छान",
        "happy" to "आनंदी", "birthday" to "वाढदिवस", "morning" to "सकाळ",
        "afternoon" to "दुपार", "evening" to "संध्याकाळ", "night" to "रात्र",

        // School & classroom
        "school" to "शाळा", "class" to "वर्ग", "classroom" to "वर्गखोली",
        "teacher" to "शिक्षक", "sir" to "सर", "madam" to "मॅडम", "student" to "विद्यार्थी",
        "book" to "पुस्तक", "books" to "पुस्तके", "notebook" to "वही", "bag" to "दप्तर",
        "pen" to "पेन", "pencil" to "पेन्सिल", "eraser" to "खोडरबर", "board" to "फळा",
        "blackboard" to "काळा फळा", "homework" to "गृहपाठ", "lesson" to "धडा",
        "exam" to "परीक्षा", "story" to "गोष्ट", "song" to "गाणे", "game" to "खेळ",
        "playground" to "खेळाचे मैदान", "library" to "ग्रंथालय", "uniform" to "गणवेश",
        "english" to "इंग्रजी", "marathi" to "मराठी", "hindi" to "हिंदी",
        "maths" to "गणित", "science" to "विज्ञान",

        // Family & people
        "name" to "नाव", "friend" to "मित्र", "friends" to "मित्र", "best" to "सर्वात चांगला",
        "boy" to "मुलगा", "girl" to "मुलगी", "child" to "मूल", "children" to "मुले",
        "mother" to "आई", "mom" to "आई", "father" to "वडील", "dad" to "बाबा",
        "brother" to "भाऊ", "sister" to "बहीण", "family" to "कुटुंब",
        "grandfather" to "आजोबा", "grandmother" to "आजी", "elder" to "मोठी माणसे",
        "elders" to "मोठी माणसे", "people" to "लोक", "farmer" to "शेतकरी",
        "doctor" to "डॉक्टर", "police" to "पोलीस",

        // Home & daily objects
        "home" to "घर", "house" to "घर", "room" to "खोली", "kitchen" to "स्वयंपाकघर",
        "village" to "गाव", "city" to "शहर", "market" to "बाजार", "road" to "रस्ता",
        "door" to "दार", "window" to "खिडकी", "chair" to "खुर्ची", "table" to "टेबल",
        "light" to "दिवा / लाईट", "fan" to "पंखा", "switch" to "बटण", "phone" to "फोन",
        "mobile" to "मोबाईल", "charging" to "चार्जिंग", "full" to "पूर्ण / भरलेले",
        "clothes" to "कपडे", "shirt" to "शर्ट", "shoes" to "बूट", "umbrella" to "छत्री",
        "dustbin" to "कचरापेटी", "garbage" to "कचरा", "washroom" to "शौचालय", "bathroom" to "बाथरूम",
        "water" to "पाणी", "milk" to "दूध", "tea" to "चहा", "food" to "जेवण / अन्न",
        "lunch" to "दुपारचे जेवण", "dinner" to "रात्रीचे जेवण", "breakfast" to "नाश्ता",
        "rice" to "भात", "bread" to "पोळी / ब्रेड", "fruit" to "फळ", "fruits" to "फळे",
        "mango" to "आंबा", "banana" to "केळ", "apple" to "सफरचंद",

        // Nature & animals
        "tree" to "झाड", "trees" to "झाडे", "flower" to "फूल", "sun" to "सूर्य",
        "moon" to "चंद्र", "sky" to "आकाश", "star" to "तारा", "rain" to "पाऊस",
        "raining" to "पाऊस पडत आहे", "bird" to "पक्षी", "dog" to "कुत्रा", "cat" to "मांजर",
        "cow" to "गाय", "mouse" to "उंदीर", "rat" to "उंदीर", "elephant" to "हत्ती",
        "tiger" to "वाघ", "lion" to "सिंह", "monkey" to "माकड", "nature" to "निसर्ग",

        // Body & health
        "hand" to "हात", "hands" to "हात", "head" to "डोके", "eye" to "डोळा", "eyes" to "डोळे",
        "ear" to "कान", "nose" to "नाक", "mouth" to "तोंड", "teeth" to "दात", "leg" to "पाय",
        "stomach" to "पोट", "fever" to "ताप", "pain" to "दुखणे", "healthy" to "निरोगी",
        "hungry" to "भुकेलेला", "thirsty" to "तहानलेला", "tired" to "थकलेला", "sleepy" to "झोप आलेला",

        // Common verbs
        "go" to "जाणे", "come" to "येणे", "eat" to "खाणे", "drink" to "पिणे",
        "play" to "खेळणे", "read" to "वाचणे", "write" to "लिहिणे", "study" to "अभ्यास करणे",
        "learn" to "शिकणे", "listen" to "ऐकणे", "speak" to "बोलणे", "talk" to "बोलणे",
        "say" to "सांगणे", "tell" to "सांगणे", "ask" to "विचारणे", "answer" to "उत्तर देणे",
        "see" to "पाहणे", "look" to "पाहणे", "watch" to "बघणे", "sit" to "बसणे",
        "stand" to "उभे राहणे", "walk" to "चालणे", "run" to "धावणे", "jump" to "उडी मारणे",
        "sleep" to "झोपणे", "wake" to "जागे होणे", "open" to "उघडणे", "close" to "बंद करणे",
        "give" to "देणे", "take" to "घेणे", "bring" to "आणणे", "help" to "मदत करणे",
        "love" to "प्रेम करणे", "want" to "हवे असणे", "need" to "गरज असणे",
        "know" to "माहित असणे", "think" to "विचार करणे", "understand" to "समजणे",
        "make" to "तयार करणे", "work" to "काम करणे", "wash" to "धुणे", "clean" to "स्वच्छ करणे",
        "brush" to "घासणे", "sing" to "गाणे", "dance" to "नाचणे", "draw" to "चित्र काढणे",
        "cook" to "स्वयंपाक करणे", "live" to "राहणे", "wait" to "थांबणे", "start" to "सुरू करणे",
        "stop" to "थांबणे", "finish" to "पूर्ण करणे", "finished" to "पूर्ण झाले",
        "show" to "दाखवणे", "find" to "शोधणे", "found" to "सापडले", "try" to "प्रयत्न करणे",
        "keep" to "ठेवणे", "save" to "वाचवणे", "plant" to "लागवड करणे",
        "share" to "वाटून घेणे", "respect" to "आदर करणे", "explain" to "समजावून सांगणे",
        "turn" to "फिरवणे / करणे", "raise" to "वर करणे", "hold" to "धरणे",
        "smile" to "हसणे", "laugh" to "हसणे", "cry" to "रडणे", "pray" to "प्रार्थना करणे",
        "throw" to "फेकणे", "line" to "रांग", "queue" to "रांग", "quiet" to "शांत",

        // Adjectives & values
        "big" to "मोठा", "small" to "लहान", "tall" to "उंच", "short" to "बुटका / छोटा",
        "new" to "नवीन", "old" to "जुना / वयस्कर", "hot" to "गरम", "cold" to "थंड",
        "fast" to "वेगवान", "slow" to "हळू", "early" to "लवकर", "late" to "उशिरा",
        "beautiful" to "सुंदर", "strong" to "मजबूत", "clever" to "हुशार", "smart" to "हुशार",
        "kind" to "दयाळू", "honest" to "प्रामाणिक", "truth" to "सत्य / खरे", "lie" to "खोटे",
        "tasty" to "चविष्ट", "sweet" to "गोड", "right" to "बरोबर", "wrong" to "चुकीचे",
        "fine" to "छान / ठीक", "favorite" to "आवडता", "favourite" to "आवडता",
        "easy" to "सोपे", "hard" to "कठीण", "important" to "महत्त्वाचे",
        "red" to "लाल", "blue" to "निळा", "green" to "हिरवा", "yellow" to "पिवळा",
        "black" to "काळा", "white" to "पांढरा", "pink" to "गुलाबी",
        "time" to "वेळ", "day" to "दिवस", "week" to "आठवडा", "year" to "वर्ष",
        "holiday" to "सुट्टी", "india" to "भारत", "maharashtra" to "महाराष्ट्र",
        "country" to "देश", "world" to "जग", "life" to "आयुष्य", "friendliness" to "मैत्री"
    )
}
