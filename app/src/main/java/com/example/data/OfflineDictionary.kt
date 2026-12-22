package com.example.data

object OfflineDictionary {

    val phrases: List<PhraseItem> = listOf(
        // ==================== SCHOOL (शाळा) - 10 phrases ====================
        PhraseItem(
            id = "school_1",
            marathi = "मी आत येऊ का?",
            keywords = listOf("आत", "येऊ", "येणे", "वर्गात", "कम इन", "मे आय"),
            english = "May I come in?",
            devanagariPronunciation = "मे आय कम इन?",
            encouragementMarathi = "शाब्बास! वर्गात शिरण्यापूर्वी असे छान विचारतात!",
            category = PhraseCategory.SCHOOL,
            emoji = "🚪"
        ),
        PhraseItem(
            id = "school_2",
            marathi = "मला पाणी प्यायचे आहे",
            keywords = listOf("पाणी", "तहान", "प्यायचे", "पिऊ", "वॉटर", "हवे", "पाहिजे"),
            english = "I want to drink water.",
            devanagariPronunciation = "आय वॉन्ट टू ड्रिंक वॉटर.",
            encouragementMarathi = "खूप छान! तहान लागल्यावर हे वाक्य नक्की बोल!",
            category = PhraseCategory.SCHOOL,
            emoji = "💧"
        ),
        PhraseItem(
            id = "school_3",
            marathi = "मी स्वच्छतागृहात जाऊ का?",
            keywords = listOf("बाथरूम", "टॉयलेट", "स्वच्छतागृह", "वॉशरूम", "लघवी", "जाऊ का"),
            english = "May I go to the washroom?",
            devanagariPronunciation = "मे आय गो टू द वॉशरूम?",
            encouragementMarathi = "अतिशय छान! शिक्षकांना असे नम्रपणे विचारायचे!",
            category = PhraseCategory.SCHOOL,
            emoji = "🚻"
        ),
        PhraseItem(
            id = "school_4",
            marathi = "शुभ सकाळ बाई / सर",
            keywords = listOf("शुभ सकाळ", "सुप्रभात", "गुड मॉर्निंग", "सकाळ", "बाई", "सर", "शिक्षक"),
            english = "Good morning, teacher!",
            devanagariPronunciation = "गुड मॉर्निंग, टीचर!",
            encouragementMarathi = "वा! सकाळी हसून असे म्हटले की दिवस छान जातो!",
            category = PhraseCategory.SCHOOL,
            emoji = "🌅"
        ),
        PhraseItem(
            id = "school_5",
            marathi = "माझ्याकडे पेन्सिल नाही",
            keywords = listOf("पेन्सिल", "नाही", "हरवली", "लिहायला", "पेन"),
            english = "I do not have a pencil.",
            devanagariPronunciation = "आय डू नॉट हॅव्ह अ पेन्सिल.",
            encouragementMarathi = "छान शिकलास! आता हे स्पष्ट आवाजात बोलून बघ!",
            category = PhraseCategory.SCHOOL,
            emoji = "✏️"
        ),
        PhraseItem(
            id = "school_6",
            marathi = "मला पुन्हा समजावून सांगा",
            keywords = listOf("पुन्हा", "समजले नाही", "समजावून", "सांगा", "रिपीट", "बाई", "सर"),
            english = "Please explain it again.",
            devanagariPronunciation = "प्लीज एक्सप्लेन इट अगेन.",
            encouragementMarathi = "हुशार मूल! न समजल्यास असे बिनधास्त विचारायचे!",
            category = PhraseCategory.SCHOOL,
            emoji = "🙋"
        ),
        PhraseItem(
            id = "school_7",
            marathi = "माझा गृहपाठ पूर्ण झाला",
            keywords = listOf("गृहपाठ", "अभ्यास", "होमवर्क", "पूर्ण", "झाला", "लिहून"),
            english = "I finished my homework.",
            devanagariPronunciation = "आय फिनिश्ड माय होमवर्क.",
            encouragementMarathi = "अरे वा! तू तर खूप मेहनती विद्यार्थी आहेस!",
            category = PhraseCategory.SCHOOL,
            emoji = "📚"
        ),
        PhraseItem(
            id = "school_8",
            marathi = "हा माझा दप्तर आहे",
            keywords = listOf("दप्तर", "बॅग", "स्कूल बॅग", "माझे", "माझा"),
            english = "This is my school bag.",
            devanagariPronunciation = "धिस इज माय स्कूल बॅग.",
            encouragementMarathi = "मस्त! 'स्कूल बॅग' हे दोन सोपे शब्द आहेत!",
            category = PhraseCategory.SCHOOL,
            emoji = "🎒"
        ),
        PhraseItem(
            id = "school_9",
            marathi = "मला माझी वही उघडायची आहे",
            keywords = listOf("वही", "पुस्तक", "उघड", "बुक", "नोटबुक", "पान"),
            english = "Open your notebook, please.",
            devanagariPronunciation = "ओपन युअर नोटबुक, प्लीज.",
            encouragementMarathi = "शाब्बास! हे वाक्य रोज वर्गात ऐकू येते!",
            category = PhraseCategory.SCHOOL,
            emoji = "📓"
        ),
        PhraseItem(
            id = "school_10",
            marathi = "मला शाळा खूप आवडते",
            keywords = listOf("शाळा", "आवडते", "लव्ह", "प्रेम", "मजा"),
            english = "I love my school.",
            devanagariPronunciation = "आय लव्ह माय स्कूल.",
            encouragementMarathi = "वा वा! शाळेत रोज नवीन गोष्टी शिकायला मजा येते!",
            category = PhraseCategory.SCHOOL,
            emoji = "🏫"
        ),

        // ==================== HOME (घर) - 9 phrases ====================
        PhraseItem(
            id = "home_1",
            marathi = "आई, मला भूक लागली आहे",
            keywords = listOf("भूक", "आई", "जेवण", "खायला", "खाऊ", "हवे", "डबा"),
            english = "Mom, I am hungry.",
            devanagariPronunciation = "मॉम, आय ॲम हंग्री.",
            encouragementMarathi = "हाहा, छान! भूक लागल्यावर असे गोड आवाजात सांग!",
            category = PhraseCategory.HOME,
            emoji = "🍛"
        ),
        PhraseItem(
            id = "home_2",
            marathi = "बाबा, मी घरी आलो",
            keywords = listOf("बाबा", "घरी", "आलो", "आले", "पोहोचलो", "घर"),
            english = "Dad, I am home.",
            devanagariPronunciation = "डॅड, आय ॲम होम.",
            encouragementMarathi = "अरे वा! किती छोटे आणि गोड वाक्य आहे!",
            category = PhraseCategory.HOME,
            emoji = "🏠"
        ),
        PhraseItem(
            id = "home_3",
            marathi = "मला झोप येत आहे",
            keywords = listOf("झोप", "झोपायचे", "कंटाळा", "दमलो", "विश्रांती", "रात्र"),
            english = "I am feeling sleepy.",
            devanagariPronunciation = "आय ॲम फिलिंग स्लीपी.",
            encouragementMarathi = "छान! वेळेवर झोपणे आरोग्यासाठी खूप चांगले असते!",
            category = PhraseCategory.HOME,
            emoji = "😴"
        ),
        PhraseItem(
            id = "home_4",
            marathi = "शुभ रात्री, आई आणि बाबा",
            keywords = listOf("शुभ रात्री", "गुड नाईट", "रात्री", "झोपताना"),
            english = "Good night, mom and dad!",
            devanagariPronunciation = "गुड नाईट, मॉम अँड डॅड!",
            encouragementMarathi = "खूप गोड! रोज रात्री झोपताना हे नक्की म्हण!",
            category = PhraseCategory.HOME,
            emoji = "🌙"
        ),
        PhraseItem(
            id = "home_5",
            marathi = "हे जेवण खूप चविष्ट आहे",
            keywords = listOf("चविष्ट", "छान", "भाजी", "जेवण", "मस्त", "आवडले", "खाऊ"),
            english = "This food is very tasty.",
            devanagariPronunciation = "धिस फूड इज व्हेरी टेस्टी.",
            encouragementMarathi = "आई खुश होईल! जेवण झाल्यावर हे नक्की बोल!",
            category = PhraseCategory.HOME,
            emoji = "😋"
        ),
        PhraseItem(
            id = "home_6",
            marathi = "कृपया दिवा बंद करा",
            keywords = listOf("दिवा", "लाईट", "बंद", "वीज", "पंखा", "बटन"),
            english = "Please turn off the light.",
            devanagariPronunciation = "प्लीज टर्न ऑफ द लाईट.",
            encouragementMarathi = "शाब्बास! वीज वाचवणे ही खूप चांगली सवय आहे!",
            category = PhraseCategory.HOME,
            emoji = "💡"
        ),
        PhraseItem(
            id = "home_7",
            marathi = "मी मदत करू का?",
            keywords = listOf("मदत", "काम", "करू का", "हेल्प", "आईला"),
            english = "Can I help you?",
            devanagariPronunciation = "कॅन आय हेल्प यू?",
            encouragementMarathi = "तू तर खूप आज्ञाधारक आणि मदतनीस आहेस!",
            category = PhraseCategory.HOME,
            emoji = "🤲"
        ),
        PhraseItem(
            id = "home_8",
            marathi = "माझे कपडे कुठे आहेत?",
            keywords = listOf("कपडे", "युनिफॉर्म", "गणवेश", "शर्ट", "कुठे", "सापडत"),
            english = "Where are my clothes?",
            devanagariPronunciation = "व्हेअर आर माय क्लोद्स?",
            encouragementMarathi = "छान उच्चार केलास! 'क्लोद्स' म्हणजे कपडे!",
            category = PhraseCategory.HOME,
            emoji = "👕"
        ),
        PhraseItem(
            id = "home_9",
            marathi = "मी माझे घर स्वच्छ ठेवतो",
            keywords = listOf("स्वच्छ", "साफ", "घर", "खोली", "नीटनेटके"),
            english = "I keep my home clean.",
            devanagariPronunciation = "आय कीप माय होम क्लीन.",
            encouragementMarathi = "अप्रतिम! स्वच्छ घरात मन प्रसन्न राहते!",
            category = PhraseCategory.HOME,
            emoji = "🧹"
        ),

        // ==================== FRIENDS (मित्र) - 8 phrases ====================
        PhraseItem(
            id = "friends_1",
            marathi = "तुझे नाव काय आहे?",
            keywords = listOf("नाव", "काय", "ओळख", "कोण", "तुझे"),
            english = "What is your name?",
            devanagariPronunciation = "व्हॉट इज युअर नेम?",
            encouragementMarathi = "नवीन मित्र बनवण्याची ही पहिली आणि सोपी पायरी!",
            category = PhraseCategory.FRIENDS,
            emoji = "👋"
        ),
        PhraseItem(
            id = "friends_2",
            marathi = "माझे नाव आरव आहे",
            keywords = listOf("माझे नाव", "मी आहे", "ओळख", "इंट्रोडक्शन"),
            english = "My name is Aarav.",
            devanagariPronunciation = "माय नेम इज आरव.",
            encouragementMarathi = "छान! शेवटी 'आरव' ऐवजी तू तुझे स्वतःचे नाव बोल!",
            category = PhraseCategory.FRIENDS,
            emoji = "😊"
        ),
        PhraseItem(
            id = "friends_3",
            marathi = "तू कसा आहेस / कशी आहेस?",
            keywords = listOf("कसा", "कशी", "तब्येत", "काय चाललंय", "हाऊ आर यू"),
            english = "How are you?",
            devanagariPronunciation = "हाऊ आर यू?",
            encouragementMarathi = "खूप छान! मित्राची चौकशी नक्की करायची!",
            category = PhraseCategory.FRIENDS,
            emoji = "🤗"
        ),
        PhraseItem(
            id = "friends_4",
            marathi = "मी मजेत आहे, धन्यवाद!",
            keywords = listOf("मजेत", "छान", "ठीक", "बरी", "बरा", "फाइन"),
            english = "I am fine, thank you!",
            devanagariPronunciation = "आय ॲम फाइन, थँक यू!",
            encouragementMarathi = "शाब्बास! कोणी विचारल्यावर हे हसून उत्तर दे!",
            category = PhraseCategory.FRIENDS,
            emoji = "😄"
        ),
        PhraseItem(
            id = "friends_5",
            marathi = "चल आपण एकत्र खेळूया!",
            keywords = listOf("खेळूया", "खेळ", "मैदान", "चला", "एकत्र", "चेंडू", "बॉल"),
            english = "Let us play together!",
            devanagariPronunciation = "लेट अस प्ले टुगेदर!",
            encouragementMarathi = "येस! एकत्र खेळण्यात दुप्पट मजा येते!",
            category = PhraseCategory.FRIENDS,
            emoji = "⚽"
        ),
        PhraseItem(
            id = "friends_6",
            marathi = "तू माझा सर्वात चांगला मित्र आहेस",
            keywords = listOf("मित्र", "दोस्त", "बेस्ट फ्रेंड", "मैत्रीण", "चांगला", "खास"),
            english = "You are my best friend.",
            devanagariPronunciation = "यू आर माय बेस्ट फ्रेंड.",
            encouragementMarathi = "किती सुंदर वाक्य! यादव सरही तुझे बेस्ट फ्रेंड आहेत!",
            category = PhraseCategory.FRIENDS,
            emoji = "💛"
        ),
        PhraseItem(
            id = "friends_7",
            marathi = "आपण डबा वाटून खाऊया",
            keywords = listOf("डबा", "टिफिन", "वाटून", "शेअर", "देणे", "खाऊ"),
            english = "Let us share our lunch.",
            devanagariPronunciation = "लेट अस शेअर अवर लंच.",
            encouragementMarathi = "अरे वा! वाटून खाल्ल्याने मैत्री आणखी घट्ट होते!",
            category = PhraseCategory.FRIENDS,
            emoji = "🍱"
        ),
        PhraseItem(
            id = "friends_8",
            marathi = "पुन्हा भेटूया, बाय!",
            keywords = listOf("बाय", "भेटूया", "टाटा", "निघतो", "पुन्हा", "जातो"),
            english = "See you again, bye!",
            devanagariPronunciation = "सी यू अगेन, बाय!",
            encouragementMarathi = "छान! शाळा सुटताना मित्रांना असे आनंदाने सांग!",
            category = PhraseCategory.FRIENDS,
            emoji = "🙋‍♂️"
        ),

        // ==================== MANNERS (चांगले वागणे) - 8 phrases ====================
        PhraseItem(
            id = "manners_1",
            marathi = "खूप खूप धन्यवाद!",
            keywords = listOf("धन्यवाद", "थँक यू", "आभारी", "थँक्स", "उपकार"),
            english = "Thank you very much!",
            devanagariPronunciation = "थँक यू व्हेरी मच!",
            encouragementMarathi = "हा जादूचा शब्द आहे! मदत मिळाल्यावर नक्की बोल!",
            category = PhraseCategory.MANNERS,
            emoji = "🙏"
        ),
        PhraseItem(
            id = "manners_2",
            marathi = "मला माफ करा",
            keywords = listOf("माफ", "सॉरी", "चूक", "क्षमा", "चुकलो"),
            english = "I am sorry.",
            devanagariPronunciation = "आय ॲम सॉरी.",
            encouragementMarathi = "शाब्बास! चूक मान्य करणारे मुले मोठी होतात!",
            category = PhraseCategory.MANNERS,
            emoji = "😔"
        ),
        PhraseItem(
            id = "manners_3",
            marathi = "कृपया मला मदत करा",
            keywords = listOf("कृपया", "प्लीज", "मदत", "विनंती"),
            english = "Please help me.",
            devanagariPronunciation = "प्लीज हेल्प मी.",
            encouragementMarathi = "'प्लीज' म्हटले की सगळे आनंदाने मदत करतात!",
            category = PhraseCategory.MANNERS,
            emoji = "🌟"
        ),
        PhraseItem(
            id = "manners_4",
            marathi = "तुमचे स्वागत आहे",
            keywords = listOf("स्वागत", "वेलकम", "हरकत नाही", "धन्यवाद नंतर"),
            english = "You are welcome!",
            devanagariPronunciation = "यू आर वेलकम!",
            encouragementMarathi = "कोणी 'थँक यू' म्हटले की हे हसून उत्तर दे!",
            category = PhraseCategory.MANNERS,
            emoji = "💐"
        ),
        PhraseItem(
            id = "manners_5",
            marathi = "माफ करा, मी थोडा बोलू का?",
            keywords = listOf("एक्सक्यूज मी", "ऐका ना", "बाजूला", "एक मिनिट", "क्षमा"),
            english = "Excuse me, please.",
            devanagariPronunciation = "एक्सक्यूज मी, प्लीज.",
            encouragementMarathi = "छान! गर्दीतून वाट मागताना हे नम्रपणे बोल!",
            category = PhraseCategory.MANNERS,
            emoji = "✨"
        ),
        PhraseItem(
            id = "manners_6",
            marathi = "मी नेहमी खरे बोलतो",
            keywords = listOf("खरे", "सत्य", "खोटे", "प्रामाणिक"),
            english = "I always tell the truth.",
            devanagariPronunciation = "आय ऑल्वेज टेल द ट्रुथ.",
            encouragementMarathi = "वाह! खरे बोलणे हीच सर्वात मोठी ताकद आहे!",
            category = PhraseCategory.MANNERS,
            emoji = "💎"
        ),
        PhraseItem(
            id = "manners_7",
            marathi = "मी मोठ्यांचा आदर करतो",
            keywords = listOf("आदर", "मोठ्यांचा", "सन्मान", "आजोबा", "आजी", "आईबाबा"),
            english = "I respect my elders.",
            devanagariPronunciation = "आय रिस्पेक्ट माय एल्डर्स.",
            encouragementMarathi = "अप्रतिम! आजी-आजोबांनाही खूप अभिमान वाटेल!",
            category = PhraseCategory.MANNERS,
            emoji = "🙌"
        ),
        PhraseItem(
            id = "manners_8",
            marathi = "तुमचा दिवस शुभ जावो!",
            keywords = listOf("दिवस", "शुभेच्छा", "नाईस डे", "चांगला दिवस"),
            english = "Have a nice day!",
            devanagariPronunciation = "हॅव्ह अ नाईस डे!",
            encouragementMarathi = "किती गोड शुभेच्छा! आज तू सगळ्यांना हसवशील!",
            category = PhraseCategory.MANNERS,
            emoji = "☀️"
        ),

        // ==================== HABITS (चांगल्या सवयी) - 7 phrases ====================
        PhraseItem(
            id = "habits_1",
            marathi = "मी रोज दात घासतो",
            keywords = listOf("दात", "ब्रश", "घासणे", "सकाळी", "स्वच्छता"),
            english = "I brush my teeth daily.",
            devanagariPronunciation = "आय ब्रश माय टीथ डेली.",
            encouragementMarathi = "चमकणारे दात! सकाळी आणि रात्री दोनदा ब्रश कर!",
            category = PhraseCategory.HABITS,
            emoji = "🪥"
        ),
        PhraseItem(
            id = "habits_2",
            marathi = "जेवणापूर्वी हात धुवा",
            keywords = listOf("हात", "धुणे", "साबण", "वॉश", "जेवणापूर्वी", "स्वच्छ"),
            english = "Wash your hands before eating.",
            devanagariPronunciation = "वॉश युअर हँड्स बिफोर इटिंग.",
            encouragementMarathi = "अतिशय महत्त्वाची सवय! साबणाने २० सेकंद हात धुवा!",
            category = PhraseCategory.HABITS,
            emoji = "🧼"
        ),
        PhraseItem(
            id = "habits_3",
            marathi = "कचरा कचरापेटीत टाका",
            keywords = listOf("कचरा", "डस्टबिन", "कचरापेटी", "घाण", "टाका"),
            english = "Put garbage in the dustbin.",
            devanagariPronunciation = "पुट गार्बेज इन द डस्टबिन.",
            encouragementMarathi = "शाब्बास! आपली शाळा आणि गाव स्वच्छ ठेवूया!",
            category = PhraseCategory.HABITS,
            emoji = "🗑️"
        ),
        PhraseItem(
            id = "habits_4",
            marathi = "मी रोज सकाळी लवकर उठतो",
            keywords = listOf("लवकर", "उठतो", "उठणे", "सकाळ", "सूर्योदय"),
            english = "I wake up early daily.",
            devanagariPronunciation = "आय वेक अप अर्ली डेली.",
            encouragementMarathi = "मस्त! लवकर उठणाऱ्या मुलांना भरपूर वेळ मिळतो!",
            category = PhraseCategory.HABITS,
            emoji = "⏰"
        ),
        PhraseItem(
            id = "habits_5",
            marathi = "झाडे लावा, पाणी वाचवा",
            keywords = listOf("झाडे", "पाणी", "निसर्ग", "वाचवा", "पर्यावरण", "हिरवळ"),
            english = "Plant trees and save water.",
            devanagariPronunciation = "प्लांट ट्रीज अँड सेव्ह वॉटर.",
            encouragementMarathi = "वा! तू तर पृथ्वीचा खरा मित्र आहेस!",
            category = PhraseCategory.HABITS,
            emoji = "🌳"
        ),
        PhraseItem(
            id = "habits_6",
            marathi = "मी दररोज खूप पाणी पितो",
            keywords = listOf("भरपूर", "आरोग्य", "दररोज", "निरोगी", "पिणे"),
            english = "I drink plenty of water.",
            devanagariPronunciation = "आय ड्रिंक प्लेन्टी ऑफ वॉटर.",
            encouragementMarathi = "छान! पाणी आपल्याला दिवसभर ताजेतवाने ठेवते!",
            category = PhraseCategory.HABITS,
            emoji = "🥤"
        ),
        PhraseItem(
            id = "habits_7",
            marathi = "मी रोज अभ्यास आणि व्यायाम करतो",
            keywords = listOf("व्यायाम", "खेळ", "अभ्यास", "आरोग्य", "तंदुरुस्त", "सूर्यनमस्कार"),
            english = "I study and exercise daily.",
            devanagariPronunciation = "आय स्टडी अँड एक्सरसाईज डेली.",
            encouragementMarathi = "सुपरस्टार! अभ्यास आणि खेळ दोन्ही महत्त्वाचे आहेत!",
            category = PhraseCategory.HABITS,
            emoji = "🏃"
        )
    )

    val quickStarterIds: List<String> = listOf(
        "school_2", "school_1", "friends_1", "manners_1", "home_1", "habits_2"
    )

    val quickStarters: List<PhraseItem>
        get() = quickStarterIds.mapNotNull { id -> phrases.firstOrNull { it.id == id } }

    fun byId(id: String): PhraseItem? = phrases.firstOrNull { it.id == id }

    fun filter(category: PhraseCategory?, query: String): List<PhraseItem> {
        val cleaned = query.trim().lowercase()
        return phrases.filter { item ->
            val catOk = category == null || item.category == category
            if (!catOk) return@filter false
            if (cleaned.isEmpty()) return@filter true
            item.marathi.lowercase().contains(cleaned) ||
                item.english.lowercase().contains(cleaned) ||
                item.devanagariPronunciation.lowercase().contains(cleaned) ||
                item.keywords.any { it.lowercase().contains(cleaned) }
        }
    }

    /**
     * Offline fuzzy Marathi/English lookup returning (bestMatch, suggestions).
     */
    fun findMatch(rawQuery: String): Pair<PhraseItem?, List<PhraseItem>> {
        val query = rawQuery.trim().lowercase()
            .replace(Regex("[?!.,।]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (query.isEmpty()) return null to quickStarters

        val queryTokens = query.split(" ").filter { it.length >= 2 }

        val scored = phrases.map { item ->
            val marathiClean = item.marathi.lowercase().replace(Regex("[?!.,।/]+"), " ")
            val englishClean = item.english.lowercase().replace(Regex("[?!.,]+"), " ")
            var score = 0

            // Exact / direct substring boost
            if (marathiClean.contains(query) || query.contains(marathiClean.trim())) {
                score += 100
            }
            if (englishClean.contains(query) || query.contains(englishClean.trim())) {
                score += 90
            }

            // Keyword matches
            item.keywords.forEach { kw ->
                val kwLow = kw.lowercase()
                if (query.contains(kwLow)) {
                    score += 35 + kwLow.length
                } else if (kwLow.contains(query) && query.length >= 2) {
                    score += 22
                }
            }

            // Token overlap against Marathi & English sentence words
            val marathiWords = marathiClean.split(" ").filter { it.length >= 2 }
            val englishWords = englishClean.split(" ").filter { it.length >= 2 }
            queryTokens.forEach { token ->
                if (marathiWords.any { it == token || it.contains(token) || token.contains(it) }) {
                    score += 18
                }
                if (englishWords.any { it == token || it.startsWith(token) || token.startsWith(it) }) {
                    score += 14
                }
            }

            item to score
        }.sortedByDescending { it.second }

        val top = scored.firstOrNull()
        return if (top != null && top.second >= 20) {
            val suggestions = scored.drop(1).filter { it.second >= 14 }.take(3).map { it.first }
            top.first to suggestions
        } else {
            val suggestions = scored.filter { it.second > 0 }.take(4).map { it.first }
                .ifEmpty { quickStarters.take(4) }
            null to suggestions
        }
    }
}
