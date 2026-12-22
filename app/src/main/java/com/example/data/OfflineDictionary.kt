package com.example.data

object OfflineDictionary {

    val phrases: List<PhraseItem> = listOf(
        // ==================== SCHOOL (शाळा) - 18 phrases ====================
        PhraseItem(
            id = "school_1",
            marathi = "मी आत येऊ का?",
            keywords = listOf("आत येऊ", "येऊ का", "वर्गात येऊ", "कम इन", "मे आय कम"),
            english = "May I come in?",
            devanagariPronunciation = "मे आय कम इन?",
            encouragementMarathi = "शाब्बास! वर्गात शिरण्यापूर्वी असे छान विचारतात!",
            category = PhraseCategory.SCHOOL,
            emoji = "🚪"
        ),
        PhraseItem(
            id = "school_2",
            marathi = "मला पाणी प्यायचे आहे",
            keywords = listOf("पाणी", "तहान", "प्यायचे", "पाणी पिऊ", "पाणी हवे", "वॉटर", "पिण्यासाठी"),
            english = "I want to drink water.",
            devanagariPronunciation = "आय वॉन्ट टू ड्रिंक वॉटर.",
            encouragementMarathi = "खूप छान! तहान लागल्यावर हे वाक्य नक्की बोल!",
            category = PhraseCategory.SCHOOL,
            emoji = "💧"
        ),
        PhraseItem(
            id = "school_3",
            marathi = "मी स्वच्छतागृहात जाऊ का?",
            keywords = listOf("बाथरूम", "टॉयलेट", "स्वच्छतागृह", "वॉशरूम", "लघवी", "शौचालय", "संडास"),
            english = "May I go to the washroom?",
            devanagariPronunciation = "मे आय गो टू द वॉशरूम?",
            encouragementMarathi = "अतिशय छान! शिक्षकांना असे नम्रपणे विचारायचे!",
            category = PhraseCategory.SCHOOL,
            emoji = "🚻"
        ),
        PhraseItem(
            id = "school_4",
            marathi = "शुभ सकाळ बाई / सर",
            keywords = listOf("शुभ सकाळ", "सुप्रभात", "गुड मॉर्निंग", "सकाळ"),
            english = "Good morning, teacher!",
            devanagariPronunciation = "गुड मॉर्निंग, टीचर!",
            encouragementMarathi = "वा! सकाळी हसून असे म्हटले की दिवस छान जातो!",
            category = PhraseCategory.SCHOOL,
            emoji = "🌅"
        ),
        PhraseItem(
            id = "school_5",
            marathi = "माझ्याकडे पेन्सिल नाही",
            keywords = listOf("पेन्सिल", "पेन", "खोडरबर", "हरवली", "लिहायला"),
            english = "I do not have a pencil.",
            devanagariPronunciation = "आय डू नॉट हॅव्ह अ पेन्सिल.",
            encouragementMarathi = "छान शिकलास! आता हे स्पष्ट आवाजात बोलून बघ!",
            category = PhraseCategory.SCHOOL,
            emoji = "✏️"
        ),
        PhraseItem(
            id = "school_6",
            marathi = "मला पुन्हा समजावून सांगा",
            keywords = listOf("पुन्हा सांगा", "समजले नाही", "समजावून", "रिपीट", "पुन्हा समजावून"),
            english = "Please explain it again.",
            devanagariPronunciation = "प्लीज एक्सप्लेन इट अगेन.",
            encouragementMarathi = "हुशार मूल! न समजल्यास असे बिनधास्त विचारायचे!",
            category = PhraseCategory.SCHOOL,
            emoji = "🙋"
        ),
        PhraseItem(
            id = "school_7",
            marathi = "माझा गृहपाठ पूर्ण झाला",
            keywords = listOf("गृहपाठ", "अभ्यास पूर्ण", "होमवर्क", "पूर्ण झाला", "लिहून झाले"),
            english = "I finished my homework.",
            devanagariPronunciation = "आय फिनिश्ड माय होमवर्क.",
            encouragementMarathi = "अरे वा! तू तर खूप मेहनती विद्यार्थी आहेस!",
            category = PhraseCategory.SCHOOL,
            emoji = "📚"
        ),
        PhraseItem(
            id = "school_8",
            marathi = "हे माझे दप्तर आहे",
            keywords = listOf("दप्तर", "स्कूल बॅग", "दप्तर आहे"),
            english = "This is my school bag.",
            devanagariPronunciation = "धिस इज माय स्कूल बॅग.",
            encouragementMarathi = "मस्त! 'स्कूल बॅग' हे दोन सोपे शब्द आहेत!",
            category = PhraseCategory.SCHOOL,
            emoji = "🎒"
        ),
        PhraseItem(
            id = "school_9",
            marathi = "कृपया तुमची वही उघडा",
            keywords = listOf("वही", "पुस्तक उघडा", "बुक", "नोटबुक", "वही उघडा", "पान उघडा"),
            english = "Open your notebook, please.",
            devanagariPronunciation = "ओपन युअर नोटबुक, प्लीज.",
            encouragementMarathi = "शाब्बास! हे वाक्य रोज वर्गात ऐकू येते!",
            category = PhraseCategory.SCHOOL,
            emoji = "📓"
        ),
        PhraseItem(
            id = "school_10",
            marathi = "मला शाळा खूप आवडते",
            keywords = listOf("शाळा आवडते", "लव्ह स्कूल", "शाळेवर प्रेम"),
            english = "I love my school.",
            devanagariPronunciation = "आय लव्ह माय स्कूल.",
            encouragementMarathi = "वा वा! शाळेत रोज नवीन गोष्टी शिकायला मजा येते!",
            category = PhraseCategory.SCHOOL,
            emoji = "🏫"
        ),
        PhraseItem(
            id = "school_11",
            marathi = "कृपया शांत बसा",
            keywords = listOf("शांत", "शांत बसा", "गप्प", "आवाज करू नका", "गोंगाट"),
            english = "Please keep quiet.",
            devanagariPronunciation = "प्लीज कीप क्वायट.",
            encouragementMarathi = "छान! शांत वर्गात सगळ्यांना चांगले समजते!",
            category = PhraseCategory.SCHOOL,
            emoji = "🤫"
        ),
        PhraseItem(
            id = "school_12",
            marathi = "रांगेत उभे राहा",
            keywords = listOf("रांग", "रांगेत", "उभे राहा", "ओळ", "लाईन"),
            english = "Stand in a line.",
            devanagariPronunciation = "स्टँड इन अ लाईन.",
            encouragementMarathi = "शाब्बास! परिपाठ आणि जेवणासाठी रांगेत उभे राहा!",
            category = PhraseCategory.SCHOOL,
            emoji = "🧍"
        ),
        PhraseItem(
            id = "school_13",
            marathi = "तुमचा हात वर करा",
            keywords = listOf("हात वर", "उत्तर द्यायला", "बोट वर"),
            english = "Raise your hand.",
            devanagariPronunciation = "रेज युअर हँड.",
            encouragementMarathi = "उत्तम! उत्तर येताना आधी हात वर करा!",
            category = PhraseCategory.SCHOOL,
            emoji = "🙋‍♂️"
        ),
        PhraseItem(
            id = "school_14",
            marathi = "मला फळ्यावर लिहू का?",
            keywords = listOf("फळा", "फळ्यावर", "ब्लॅकबोर्ड", "बोर्डवर", "खडू"),
            english = "May I write on the board?",
            devanagariPronunciation = "मे आय राईट ऑन द बोर्ड?",
            encouragementMarathi = "वाह! फळ्यावर सुवाच्य अक्षरात लिहा!",
            category = PhraseCategory.SCHOOL,
            emoji = "🧑‍🏫"
        ),
        PhraseItem(
            id = "school_15",
            marathi = "सर, मला समजले",
            keywords = listOf("समजले", "कळले", "लक्षात आले", "अंडरस्टुड"),
            english = "Yes sir, I understood.",
            devanagariPronunciation = "येस सर, आय अंडरस्टुड.",
            encouragementMarathi = "अरे वा! असे आत्मविश्वासाने सांगत जा!",
            category = PhraseCategory.SCHOOL,
            emoji = "👍"
        ),
        PhraseItem(
            id = "school_16",
            marathi = "सर, मला घरी जायचे आहे",
            keywords = listOf("घरी जायचे", "घरी जाऊ", "लवकर जायचे"),
            english = "Sir, I want to go home.",
            devanagariPronunciation = "सर, आय वॉन्ट टू गो होम.",
            encouragementMarathi = "छान! शिक्षकांना नेहमी परवानगी घेऊनच जा!",
            category = PhraseCategory.SCHOOL,
            emoji = "🏡"
        ),
        PhraseItem(
            id = "school_17",
            marathi = "सर, माझे पोट दुखत आहे",
            keywords = listOf("पोट दुखत", "पोट दुखते", "डोकं दुखत", "बरं वाटत नाही", "ताप", "दुखत आहे"),
            english = "Sir, my stomach is paining.",
            devanagariPronunciation = "सर, माय स्टमक इज पेनिंग.",
            encouragementMarathi = "अरेरे! असे दुखल्यास लगेच शिक्षकांना व आई-बाबांना सांग!",
            category = PhraseCategory.SCHOOL,
            emoji = "🤒"
        ),
        PhraseItem(
            id = "school_18",
            marathi = "सर, आज सुट्टी आहे का?",
            keywords = listOf("सुट्टी", "हॉलिडे", "शाळा बंद", "आज सुट्टी"),
            english = "Sir, is today a holiday?",
            devanagariPronunciation = "सर, इज टुडे अ हॉलिडे?",
            encouragementMarathi = "हाहा, छान प्रश्न! सुट्टीतही थोडा सराव कर!",
            category = PhraseCategory.SCHOOL,
            emoji = "📅"
        ),

        // ==================== HOME (घर) - 14 phrases ====================
        PhraseItem(
            id = "home_1",
            marathi = "आई, मला भूक लागली आहे",
            keywords = listOf("भूक", "जेवण हवे", "खायला द्या", "खाऊ द्या", "भूक लागली"),
            english = "Mom, I am hungry.",
            devanagariPronunciation = "मॉम, आय ॲम हंग्री.",
            encouragementMarathi = "हाहा, छान! भूक लागल्यावर असे गोड आवाजात सांग!",
            category = PhraseCategory.HOME,
            emoji = "🍛"
        ),
        PhraseItem(
            id = "home_2",
            marathi = "बाबा, मी घरी आलो",
            keywords = listOf("घरी आलो", "घरी आले", "घरी पोहोचलो", "बाबा मी आलो"),
            english = "Dad, I am home.",
            devanagariPronunciation = "डॅड, आय ॲम होम.",
            encouragementMarathi = "अरे वा! किती छोटे आणि गोड वाक्य आहे!",
            category = PhraseCategory.HOME,
            emoji = "🏠"
        ),
        PhraseItem(
            id = "home_3",
            marathi = "मला झोप येत आहे",
            keywords = listOf("झोप", "झोपायचे", "दमलो", "विश्रांती", "झोप येत"),
            english = "I am feeling sleepy.",
            devanagariPronunciation = "आय ॲम फिलिंग स्लीपी.",
            encouragementMarathi = "छान! वेळेवर झोपणे आरोग्यासाठी खूप चांगले असते!",
            category = PhraseCategory.HOME,
            emoji = "😴"
        ),
        PhraseItem(
            id = "home_4",
            marathi = "शुभ रात्री, आई आणि बाबा",
            keywords = listOf("शुभ रात्री", "गुड नाईट", "झोपताना"),
            english = "Good night, mom and dad!",
            devanagariPronunciation = "गुड नाईट, मॉम अँड डॅड!",
            encouragementMarathi = "खूप गोड! रोज रात्री झोपताना हे नक्की म्हण!",
            category = PhraseCategory.HOME,
            emoji = "🌙"
        ),
        PhraseItem(
            id = "home_5",
            marathi = "हे जेवण खूप चविष्ट आहे",
            keywords = listOf("चविष्ट", "भाजी छान", "जेवण छान", "जेवण मस्त", "खाऊ छान"),
            english = "This food is very tasty.",
            devanagariPronunciation = "धिस फूड इज व्हेरी टेस्टी.",
            encouragementMarathi = "आई खुश होईल! जेवण झाल्यावर हे नक्की बोल!",
            category = PhraseCategory.HOME,
            emoji = "😋"
        ),
        PhraseItem(
            id = "home_6",
            marathi = "कृपया दिवा बंद करा",
            keywords = listOf("दिवा", "लाईट", "लाईट बंद", "वीज", "पंखा बंद"),
            english = "Please turn off the light.",
            devanagariPronunciation = "प्लीज टर्न ऑफ द लाईट.",
            encouragementMarathi = "शाब्बास! वीज वाचवणे ही खूप चांगली सवय आहे!",
            category = PhraseCategory.HOME,
            emoji = "💡"
        ),
        PhraseItem(
            id = "home_7",
            marathi = "मी मदत करू का?",
            keywords = listOf("मदत करू", "आईला मदत", "बाबांना मदत"),
            english = "Can I help you?",
            devanagariPronunciation = "कॅन आय हेल्प यू?",
            encouragementMarathi = "तू तर खूप आज्ञाधारक आणि मदतनीस आहेस!",
            category = PhraseCategory.HOME,
            emoji = "🤲"
        ),
        PhraseItem(
            id = "home_8",
            marathi = "माझे कपडे कुठे आहेत?",
            keywords = listOf("कपडे", "युनिफॉर्म", "गणवेश", "शर्ट", "पँट"),
            english = "Where are my clothes?",
            devanagariPronunciation = "व्हेअर आर माय क्लोद्स?",
            encouragementMarathi = "छान उच्चार केलास! 'क्लोद्स' म्हणजे कपडे!",
            category = PhraseCategory.HOME,
            emoji = "👕"
        ),
        PhraseItem(
            id = "home_9",
            marathi = "मी माझे घर स्वच्छ ठेवतो",
            keywords = listOf("घर स्वच्छ", "खोली स्वच्छ", "नीटनेटके", "साफसफाई"),
            english = "I keep my home clean.",
            devanagariPronunciation = "आय कीप माय होम क्लीन.",
            encouragementMarathi = "अप्रतिम! स्वच्छ घरात मन प्रसन्न राहते!",
            category = PhraseCategory.HOME,
            emoji = "🧹"
        ),
        PhraseItem(
            id = "home_10",
            marathi = "आता किती वाजले आहेत?",
            keywords = listOf("किती वाजले", "वेळ", "टाइम", "घड्याळ", "वाजले"),
            english = "What time is it now?",
            devanagariPronunciation = "व्हॉट टाईम इज इट नाऊ?",
            encouragementMarathi = "छान! घड्याळ पाहून वेळ सांगण्याचा सराव कर!",
            category = PhraseCategory.HOME,
            emoji = "⌚"
        ),
        PhraseItem(
            id = "home_11",
            marathi = "आज पाऊस पडत आहे",
            keywords = listOf("पाऊस", "पाऊस पडत", "छत्री", "रेन"),
            english = "It is raining today.",
            devanagariPronunciation = "इट इज रेनिंग टुडे.",
            encouragementMarathi = "वाह! पावसात जाताना छत्री किंवा रेनकोट घ्या!",
            category = PhraseCategory.HOME,
            emoji = "🌧️"
        ),
        PhraseItem(
            id = "home_12",
            marathi = "मला आज खूप थंडी वाजत आहे",
            keywords = listOf("थंडी", "हिवाळा", "स्वेटर", "गार"),
            english = "I am feeling cold today.",
            devanagariPronunciation = "आय ॲम फिलिंग कोल्ड टुडे.",
            encouragementMarathi = "मस्त! थंडीत उबदार स्वेटर आणि कानटोपी घाला!",
            category = PhraseCategory.HOME,
            emoji = "🧣"
        ),
        PhraseItem(
            id = "home_13",
            marathi = "मला फळे खायला आवडतात",
            keywords = listOf("फळे", "आंबा", "केळी", "सफरचंद", "द्राक्षे"),
            english = "I like to eat fruits.",
            devanagariPronunciation = "आय लाईक टू ईट फ्रुट्स.",
            encouragementMarathi = "शाब्बास! रोज ताजी फळे खाल्ल्याने आपण निरोगी राहतो!",
            category = PhraseCategory.HOME,
            emoji = "🍎"
        ),
        PhraseItem(
            id = "home_14",
            marathi = "मी आता अभ्यास करत आहे",
            keywords = listOf("अभ्यास करत", "वाचत आहे", "लिहित आहे"),
            english = "I am studying now.",
            devanagariPronunciation = "आय ॲम स्टडींग नाऊ.",
            encouragementMarathi = "अप्रतिम! दररोज थोडा वेळ मन लावून अभ्यास कर!",
            category = PhraseCategory.HOME,
            emoji = "📖"
        ),

        // ==================== FRIENDS (मित्र) - 15 phrases ====================
        PhraseItem(
            id = "friends_1",
            marathi = "तुझे नाव काय आहे?",
            keywords = listOf("तुझे नाव", "नाव काय", "तुमचे नाव", "ओळख", "व्हॉट इज युअर नेम"),
            english = "What is your name?",
            devanagariPronunciation = "व्हॉट इज युअर नेम?",
            encouragementMarathi = "नवीन मित्र बनवण्याची ही पहिली आणि सोपी पायरी!",
            category = PhraseCategory.FRIENDS,
            emoji = "👋"
        ),
        PhraseItem(
            id = "friends_2",
            marathi = "माझे नाव आरव आहे",
            keywords = listOf("माझे नाव", "इंट्रोडक्शन", "माझी ओळख"),
            english = "My name is Aarav.",
            devanagariPronunciation = "माय नेम इज आरव.",
            encouragementMarathi = "छान! शेवटी 'आरव' ऐवजी तू तुझे स्वतःचे नाव बोल!",
            category = PhraseCategory.FRIENDS,
            emoji = "😊"
        ),
        PhraseItem(
            id = "friends_3",
            marathi = "तू कसा आहेस / कशी आहेस?",
            keywords = listOf("कसा आहेस", "कशी आहेस", "कसे आहात", "हाऊ आर यू", "तब्येत कशी"),
            english = "How are you?",
            devanagariPronunciation = "हाऊ आर यू?",
            encouragementMarathi = "खूप छान! मित्राची चौकशी नक्की करायची!",
            category = PhraseCategory.FRIENDS,
            emoji = "🤗"
        ),
        PhraseItem(
            id = "friends_4",
            marathi = "मी मजेत आहे, धन्यवाद!",
            keywords = listOf("मजेत आहे", "मी ठीक", "मी बरी", "मी बरा", "फाइन थँक यू"),
            english = "I am fine, thank you!",
            devanagariPronunciation = "आय ॲम फाइन, थँक यू!",
            encouragementMarathi = "शाब्बास! कोणी विचारल्यावर हे हसून उत्तर दे!",
            category = PhraseCategory.FRIENDS,
            emoji = "😄"
        ),
        PhraseItem(
            id = "friends_5",
            marathi = "चल आपण एकत्र खेळूया!",
            keywords = listOf("खेळूया", "खेळायला", "मैदान", "चेंडू", "बॉल", "एकत्र खेळ"),
            english = "Let us play together!",
            devanagariPronunciation = "लेट अस प्ले टुगेदर!",
            encouragementMarathi = "येस! एकत्र खेळण्यात दुप्पट मजा येते!",
            category = PhraseCategory.FRIENDS,
            emoji = "⚽"
        ),
        PhraseItem(
            id = "friends_6",
            marathi = "तू माझा सर्वात चांगला मित्र आहेस",
            keywords = listOf("चांगला मित्र", "बेस्ट फ्रेंड", "दोस्त", "मैत्रीण", "खास मित्र"),
            english = "You are my best friend.",
            devanagariPronunciation = "यू आर माय बेस्ट फ्रेंड.",
            encouragementMarathi = "किती सुंदर वाक्य! यादव सरही तुझे बेस्ट फ्रेंड आहेत!",
            category = PhraseCategory.FRIENDS,
            emoji = "💛"
        ),
        PhraseItem(
            id = "friends_7",
            marathi = "आपण डबा वाटून खाऊया",
            keywords = listOf("डबा", "टिफिन", "वाटून खाऊ", "शेअर लंच"),
            english = "Let us share our lunch.",
            devanagariPronunciation = "लेट अस शेअर अवर लंच.",
            encouragementMarathi = "अरे वा! वाटून खाल्ल्याने मैत्री आणखी घट्ट होते!",
            category = PhraseCategory.FRIENDS,
            emoji = "🍱"
        ),
        PhraseItem(
            id = "friends_8",
            marathi = "पुन्हा भेटूया, बाय!",
            keywords = listOf("बाय", "भेटूया", "टाटा", "पुन्हा भेटू"),
            english = "See you again, bye!",
            devanagariPronunciation = "सी यू अगेन, बाय!",
            encouragementMarathi = "छान! शाळा सुटताना मित्रांना असे आनंदाने सांग!",
            category = PhraseCategory.FRIENDS,
            emoji = "🙋‍♂️"
        ),
        PhraseItem(
            id = "friends_9",
            marathi = "तुझे वय किती आहे?",
            keywords = listOf("वय किती", "किती वर्षांचा", "किती वर्षांची", "वय"),
            english = "How old are you?",
            devanagariPronunciation = "हाऊ ओल्ड आर यू?",
            encouragementMarathi = "मस्त! मित्राचे वय विचारण्यासाठी हे छान वाक्य आहे!",
            category = PhraseCategory.FRIENDS,
            emoji = "🎂"
        ),
        PhraseItem(
            id = "friends_10",
            marathi = "माझे वय आठ वर्षे आहे",
            keywords = listOf("वर्षांचा आहे", "वर्षांची आहे", "आठ वर्षे", "वय आठ", "सात वर्षे", "नऊ वर्षे"),
            english = "I am eight years old.",
            devanagariPronunciation = "आय ॲम एट इयर्स ओल्ड.",
            encouragementMarathi = "छान! 'एट' ऐवजी तू तुझे खरे वय सांगू शकतोस!",
            category = PhraseCategory.FRIENDS,
            emoji = "8️⃣"
        ),
        PhraseItem(
            id = "friends_11",
            marathi = "तू कुठे राहतोस / राहतेस?",
            keywords = listOf("कुठे राहतोस", "कुठे राहतेस", "गाव कुठे", "कोणत्या गावचा", "कोणत्या गावाचे", "राहतो"),
            english = "Where do you live?",
            devanagariPronunciation = "व्हेअर डू यू लिव्ह?",
            encouragementMarathi = "वाह! मित्राचे गाव किंवा पत्ता विचारण्यासाठी हे वापर!",
            category = PhraseCategory.FRIENDS,
            emoji = "📍"
        ),
        PhraseItem(
            id = "friends_12",
            marathi = "तू कोणत्या इयत्तेत शिकतोस?",
            keywords = listOf("कोणत्या इयत्तेत", "इयत्ता", "वर्गात शिकतोस", "कितावी", "तिसरीत", "चौथीत", "दुसरीत"),
            english = "Which class are you in?",
            devanagariPronunciation = "व्हिच क्लास आर यू इन?",
            encouragementMarathi = "शाब्बास! इयत्ता विचारण्यासाठी एकदम अचूक इंग्रजी वाक्य!",
            category = PhraseCategory.FRIENDS,
            emoji = "🎓"
        ),
        PhraseItem(
            id = "friends_13",
            marathi = "माझा आवडता रंग निळा आहे",
            keywords = listOf("रंग", "आवडता रंग", "निळा", "लाल", "पिवळा", "हिरवा", "कलर"),
            english = "My favorite color is blue.",
            devanagariPronunciation = "माय फेव्हरिट कलर इज ब्लू.",
            encouragementMarathi = "छान! 'ब्लू' ऐवजी तुझ्या आवडीच्या रंगाचे नाव घे!",
            category = PhraseCategory.FRIENDS,
            emoji = "🎨"
        ),
        PhraseItem(
            id = "friends_14",
            marathi = "वाढदिवसाच्या हार्दिक शुभेच्छा!",
            keywords = listOf("वाढदिवस", "बर्थडे", "हॅपी बर्थडे", "शुभेच्छा"),
            english = "Happy birthday to you!",
            devanagariPronunciation = "हॅपी बर्थडे टू यू!",
            encouragementMarathi = "वाह! मित्राच्या वाढदिवसाला हे आनंदाने गाऊन सांग!",
            category = PhraseCategory.FRIENDS,
            emoji = "🎉"
        ),
        PhraseItem(
            id = "friends_15",
            marathi = "मला क्रिकेट खेळायला आवडते",
            keywords = listOf("क्रिकेट", "खो-खो", "कबड्डी", "आवडता खेळ"),
            english = "I like to play cricket.",
            devanagariPronunciation = "आय लाईक टू प्ले क्रिकेट.",
            encouragementMarathi = "सुपर! दररोज मैदानावर खेळणे आरोग्यासाठी उत्तम असते!",
            category = PhraseCategory.FRIENDS,
            emoji = "🏏"
        ),

        // ==================== MANNERS (चांगले वागणे) - 9 phrases ====================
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
            keywords = listOf("माफ करा", "सॉरी", "चूक झाली", "क्षमा करा", "चुकलो"),
            english = "I am sorry.",
            devanagariPronunciation = "आय ॲम सॉरी.",
            encouragementMarathi = "शाब्बास! चूक मान्य करणारे मुले मोठी होतात!",
            category = PhraseCategory.MANNERS,
            emoji = "😔"
        ),
        PhraseItem(
            id = "manners_3",
            marathi = "कृपया मला मदत करा",
            keywords = listOf("कृपया मदत", "प्लीज हेल्प", "मदत करा"),
            english = "Please help me.",
            devanagariPronunciation = "प्लीज हेल्प मी.",
            encouragementMarathi = "'प्लीज' म्हटले की सगळे आनंदाने मदत करतात!",
            category = PhraseCategory.MANNERS,
            emoji = "🌟"
        ),
        PhraseItem(
            id = "manners_4",
            marathi = "तुमचे स्वागत आहे",
            keywords = listOf("स्वागत", "वेलकम", "हरकत नाही"),
            english = "You are welcome!",
            devanagariPronunciation = "यू आर वेलकम!",
            encouragementMarathi = "कोणी 'थँक यू' म्हटले की हे हसून उत्तर दे!",
            category = PhraseCategory.MANNERS,
            emoji = "💐"
        ),
        PhraseItem(
            id = "manners_5",
            marathi = "माफ करा, एक मिनिट ऐका",
            keywords = listOf("एक्सक्यूज मी", "ऐका ना", "बाजूला व्हा", "एक मिनिट"),
            english = "Excuse me, please.",
            devanagariPronunciation = "एक्सक्यूज मी, प्लीज.",
            encouragementMarathi = "छान! गर्दीतून वाट मागताना हे नम्रपणे बोल!",
            category = PhraseCategory.MANNERS,
            emoji = "✨"
        ),
        PhraseItem(
            id = "manners_6",
            marathi = "मी नेहमी खरे बोलतो",
            keywords = listOf("खरे बोलतो", "सत्य", "खोटे बोलत", "प्रामाणिक"),
            english = "I always tell the truth.",
            devanagariPronunciation = "आय ऑल्वेज टेल द ट्रुथ.",
            encouragementMarathi = "वाह! खरे बोलणे हीच सर्वात मोठी ताकद आहे!",
            category = PhraseCategory.MANNERS,
            emoji = "💎"
        ),
        PhraseItem(
            id = "manners_7",
            marathi = "मी मोठ्यांचा आदर करतो",
            keywords = listOf("आदर", "मोठ्यांचा", "सन्मान", "आजोबा", "आजी"),
            english = "I respect my elders.",
            devanagariPronunciation = "आय रिस्पेक्ट माय एल्डर्स.",
            encouragementMarathi = "अप्रतिम! आजी-आजोबांनाही खूप अभिमान वाटेल!",
            category = PhraseCategory.MANNERS,
            emoji = "🙌"
        ),
        PhraseItem(
            id = "manners_8",
            marathi = "तुमचा दिवस शुभ जावो!",
            keywords = listOf("दिवस शुभ", "नाईस डे", "चांगला दिवस"),
            english = "Have a nice day!",
            devanagariPronunciation = "हॅव्ह अ नाईस डे!",
            encouragementMarathi = "किती गोड शुभेच्छा! आज तू सगळ्यांना हसवशील!",
            category = PhraseCategory.MANNERS,
            emoji = "☀️"
        ),
        PhraseItem(
            id = "manners_9",
            marathi = "मला गाणे म्हणायला आवडते",
            keywords = listOf("गाणे", "गाणे म्हणायला", "सॉंग", "गीत"),
            english = "I like to sing songs.",
            devanagariPronunciation = "आय लाईक टू सिंग सॉंग्ज.",
            encouragementMarathi = "अरे वा! गाणी गायल्याने आनंद मिळतो व इंग्रजी सुधारते!",
            category = PhraseCategory.MANNERS,
            emoji = "🎵"
        ),

        // ==================== HABITS (चांगल्या सवयी) - 8 phrases ====================
        PhraseItem(
            id = "habits_1",
            marathi = "मी रोज दात घासतो",
            keywords = listOf("दात", "ब्रश", "घासतो", "घासणे"),
            english = "I brush my teeth daily.",
            devanagariPronunciation = "आय ब्रश माय टीथ डेली.",
            encouragementMarathi = "चमकणारे दात! सकाळी आणि रात्री दोनदा ब्रश कर!",
            category = PhraseCategory.HABITS,
            emoji = "🪥"
        ),
        PhraseItem(
            id = "habits_2",
            marathi = "जेवणापूर्वी हात धुवा",
            keywords = listOf("हात धुवा", "हात धुणे", "साबण", "वॉश हँड्स", "जेवणापूर्वी"),
            english = "Wash your hands before eating.",
            devanagariPronunciation = "वॉश युअर हँड्स बिफोर इटिंग.",
            encouragementMarathi = "अतिशय महत्त्वाची सवय! साबणाने २० सेकंद हात धुवा!",
            category = PhraseCategory.HABITS,
            emoji = "🧼"
        ),
        PhraseItem(
            id = "habits_3",
            marathi = "कचरा कचरापेटीत टाका",
            keywords = listOf("कचरा", "डस्टबिन", "कचरापेटी", "घाण"),
            english = "Put garbage in the dustbin.",
            devanagariPronunciation = "पुट गार्बेज इन द डस्टबिन.",
            encouragementMarathi = "शाब्बास! आपली शाळा आणि गाव स्वच्छ ठेवूया!",
            category = PhraseCategory.HABITS,
            emoji = "🗑️"
        ),
        PhraseItem(
            id = "habits_4",
            marathi = "मी रोज सकाळी लवकर उठतो",
            keywords = listOf("लवकर उठतो", "लवकर उठणे", "सकाळी लवकर", "वेक अप"),
            english = "I wake up early daily.",
            devanagariPronunciation = "आय वेक अप अर्ली डेली.",
            encouragementMarathi = "मस्त! लवकर उठणाऱ्या मुलांना भरपूर वेळ मिळतो!",
            category = PhraseCategory.HABITS,
            emoji = "⏰"
        ),
        PhraseItem(
            id = "habits_5",
            marathi = "झाडे लावा, पाणी वाचवा",
            keywords = listOf("झाडे", "पाणी वाचवा", "निसर्ग", "पर्यावरण", "हिरवळ"),
            english = "Plant trees and save water.",
            devanagariPronunciation = "प्लांट ट्रीज अँड सेव्ह वॉटर.",
            encouragementMarathi = "वा! तू तर पृथ्वीचा खरा मित्र आहेस!",
            category = PhraseCategory.HABITS,
            emoji = "🌳"
        ),
        PhraseItem(
            id = "habits_6",
            marathi = "मी दररोज खूप पाणी पितो",
            keywords = listOf("खूप पाणी", "भरपूर पाणी", "पाणी पितो"),
            english = "I drink plenty of water.",
            devanagariPronunciation = "आय ड्रिंक प्लेन्टी ऑफ वॉटर.",
            encouragementMarathi = "छान! पाणी आपल्याला दिवसभर ताजेतवाने ठेवते!",
            category = PhraseCategory.HABITS,
            emoji = "🥤"
        ),
        PhraseItem(
            id = "habits_7",
            marathi = "मी रोज अभ्यास आणि व्यायाम करतो",
            keywords = listOf("व्यायाम", "तंदुरुस्त", "सूर्यनमस्कार", "योगा"),
            english = "I study and exercise daily.",
            devanagariPronunciation = "आय स्टडी अँड एक्सरसाईज डेली.",
            encouragementMarathi = "सुपरस्टार! अभ्यास आणि खेळ दोन्ही महत्त्वाचे आहेत!",
            category = PhraseCategory.HABITS,
            emoji = "🏃"
        ),
        PhraseItem(
            id = "habits_8",
            marathi = "आज कोणता वार आहे?",
            keywords = listOf("कोणता वार", "आज वार", "वार आहे", "सोमवार", "मंगळवार", "रविवार"),
            english = "What day is it today?",
            devanagariPronunciation = "व्हॉट डे इज इट टुडे?",
            encouragementMarathi = "छान! आठवड्याचे सातही वार इंग्रजीत बोलून पहा!",
            category = PhraseCategory.HABITS,
            emoji = "🗓️"
        )
    )

    // Generic Marathi filler words ignored during fuzzy matching so unrelated questions
    // never accidentally match on words like "काय", "आहे", "माझे", "तुझे", "नाही", etc.
    private val marathiStopwords = setOf(
        "मी", "मला", "माझे", "माझा", "माझी", "माझ्या", "आपण", "आम्ही",
        "तू", "तुला", "तुझे", "तुझा", "तुझी", "तुझ्या", "तुम्ही", "तुमचे", "तुमचा", "तुमची",
        "आहे", "आहेस", "आहेत", "होते", "होता", "होती", "असते", "असतो", "असतात", "नाही", "नव्हते",
        "का", "काय", "कसे", "कसा", "कशी", "कुठे", "कधी", "कोण", "किती", "कोणता", "कोणती", "कोणते",
        "पण", "आणि", "व", "किंवा", "तर", "मग", "ते", "तो", "ती", "हे", "हा", "ही", "या", "त्या",
        "खूप", "थोडा", "थोडे", "सर्व", "सगळे", "रोज", "आज", "आता", "पुन्हा", "हवे", "हवा", "हवी",
        "पाहिजे", "झाला", "झाली", "झाले", "करतो", "करते", "करतात", "करा", "करू", "कर",
        "असे", "असा", "अशी", "हो", "ना", "रे", "अग", "अरे", "मला", "सांग", "सांगा", "दाखव",
        "इंग्रजीत", "मराठीत", "इंग्लिशमध्ये", "इंग्रजीमध्ये", "कसं", "म्हणायचं", "म्हणतात", "बोलतात", "अर्थ", "वाक्य",
        "is", "are", "am", "the", "a", "an", "in", "on", "to", "of", "for", "and", "my", "your", "i", "you", "it", "do", "does"
    )

    val quickStarterIds: List<String> = listOf(
        "school_2", "school_1", "friends_1", "friends_11", "manners_1", "home_10"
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
     * Strict offline Marathi/English lookup that strips question fillers
     * ("इंग्रजीत काय म्हणतात", "आहे", "माझे", "काय", etc.) so unrelated questions
     * never produce a wrong random answer!
     */
    fun findMatch(rawQuery: String): Pair<PhraseItem?, List<PhraseItem>> {
        val query = rawQuery.trim().lowercase()
            .replace(Regex("[?!.,।/\"'()]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (query.isEmpty()) return null to quickStarters

        val meaningfulTokens = query.split(" ")
            .filter { it.length >= 2 && it !in marathiStopwords }

        // If user only said stopwords ("काय आहे"), ask them gently without guessing wrongly!
        val normalizedQuery = if (meaningfulTokens.isNotEmpty()) {
            meaningfulTokens.joinToString(" ")
        } else {
            query
        }

        val scored = phrases.map { item ->
            val marathiClean = item.marathi.lowercase()
                .replace(Regex("[?!.,।/\"'()]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val englishClean = item.english.lowercase()
                .replace(Regex("[?!.,\"'()]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val marathiContentWords = marathiClean.split(" ")
                .filter { it.length >= 2 && it !in marathiStopwords }
            val englishContentWords = englishClean.split(" ")
                .filter { it.length >= 2 && it !in marathiStopwords }

            var score = 0

            // 1. Exact/near-exact full sentence match
            if (query == marathiClean || query == englishClean) {
                score += 200
            } else if (marathiClean.contains(query) && query.length >= 5) {
                score += 120
            } else if (query.contains(marathiClean) && marathiClean.length >= 5) {
                score += 120
            } else if (englishClean.contains(query) && query.length >= 5) {
                score += 110
            } else if (query.contains(englishClean) && englishClean.length >= 5) {
                score += 110
            }

            // 2. Meaningful multi-word or exact keyword hits
            item.keywords.forEach { kw ->
                val kwLow = kw.lowercase().trim()
                if (kwLow.isNotEmpty() && kwLow !in marathiStopwords) {
                    if (query.contains(kwLow)) {
                        score += if (kwLow.contains(" ")) 85 else 55
                    } else if (kwLow.contains(normalizedQuery) && normalizedQuery.length >= 4) {
                        score += 45
                    }
                }
            }

            // 3. Meaningful word-level overlap (stopwords already excluded!)
            var matchedContentTokens = 0
            meaningfulTokens.forEach { token ->
                val exactMr = marathiContentWords.any { it == token }
                val partialMr = !exactMr && token.length >= 4 && marathiContentWords.any {
                    it.length >= 4 && (it.startsWith(token) || token.startsWith(it))
                }
                val exactEn = englishContentWords.any { it == token }
                val partialEn = !exactEn && token.length >= 4 && englishContentWords.any {
                    it.length >= 4 && (it.startsWith(token) || token.startsWith(it))
                }

                when {
                    exactMr -> {
                        score += 42
                        matchedContentTokens++
                    }
                    exactEn -> {
                        score += 38
                        matchedContentTokens++
                    }
                    partialMr -> {
                        score += 24
                        matchedContentTokens++
                    }
                    partialEn -> {
                        score += 20
                        matchedContentTokens++
                    }
                }
            }

            // Bonus when multiple meaningful words from the user's question match this phrase
            if (meaningfulTokens.isNotEmpty() && matchedContentTokens >= 2) {
                score += matchedContentTokens * 18
            }

            // Check coverage so a 1-word coincidence inside a long unrelated question is rejected
            val coverage = if (meaningfulTokens.isNotEmpty()) {
                matchedContentTokens.toFloat() / meaningfulTokens.size.toFloat()
            } else {
                0f
            }

            // Strong penalty for a tiny 1-word overlap inside a long 4+ word sentence unless keyword hit
            val hasDirectKeyword = item.keywords.any { kw ->
                val kwLow = kw.lowercase().trim()
                kwLow.length >= 3 && query.contains(kwLow)
            }
            if (meaningfulTokens.size >= 4 && coverage < 0.35f && !hasDirectKeyword && score < 110) {
                score = (score * 0.4f).toInt()
            }

            item to score
        }.sortedByDescending { it.second }

        val top = scored.firstOrNull()
        val threshold = 48

        return if (top != null && top.second >= threshold) {
            val suggestions = scored.drop(1).filter { it.second >= 30 }.take(3).map { it.first }
            top.first to suggestions
        } else {
            val suggestions = scored.filter { it.second >= 18 }.take(4).map { it.first }
                .ifEmpty { quickStarters.take(4) }
            null to suggestions
        }
    }
}
