package com.example.data

import com.example.model.KnowledgeFact
import com.example.model.WordPair

object KnowledgeRepository {

    fun getKnowledgeForPair(pair: WordPair): KnowledgeFact {
        val specific = specificFacts[pair.playerWord]
        if (specific != null) return specific

        val topicInfo = topicFacts[pair.topic]
        if (topicInfo != null) {
            return KnowledgeFact(
                topic = pair.topic,
                region = pair.region,
                explanationEn = "${pair.playerWord} belongs to the '${pair.topic}' group under the broader category '${pair.imposterWord}'. ${topicInfo.explanationEn}",
                explanationBn = "${pair.playerWord} হলো '${pair.imposterWord}' শ্রেণির অন্তর্ভুক্ত '${pair.topic}' বিষয়ের একটি পরিচিত নাম। ${topicInfo.explanationBn}",
                verifiedFactEn = topicInfo.verifiedFactEn,
                verifiedFactBn = topicInfo.verifiedFactBn
            )
        }

        return KnowledgeFact(
            topic = pair.topic,
            region = pair.region,
            explanationEn = "'${pair.playerWord}' is a specific subject within the broader category '${pair.imposterWord}' (${pair.region}).",
            explanationBn = "'${pair.playerWord}' হলো '${pair.imposterWord}' সাধারণ শ্রেণির অধীনে একটি নির্দিষ্ট বিষয় (${pair.region})।",
            verifiedFactEn = "In Imposter, normal players receive the specific clue while the Imposter only sees the broader category.",
            verifiedFactBn = "Imposter খেলায় সাধারণ খেলোয়াড়েরা নির্দিষ্ট শব্দ পান এবং ছদ্মবেশী কেবল বৃহত্তর শ্রেণিটি দেখতে পান।"
        )
    }

    private val topicFacts: Map<String, KnowledgeFact> = mapOf(
        "Bangladeshi Cricketers" to KnowledgeFact(
            topic = "Bangladeshi Cricketers",
            region = "Bangladesh",
            explanationEn = "Cricket is the most popular team sport in Bangladesh, governed by the Bangladesh Cricket Board (BCB).",
            explanationBn = "ক্রিকেট বাংলাদেশের সবচেয়ে জনপ্রিয় দলগত খেলা, যা বাংলাদেশ ক্রিকেট বোর্ড (বিসিবি) দ্বারা পরিচালিত হয়।",
            verifiedFactEn = "Bangladesh was granted Test cricket status by the ICC in 2000 and played its first Test match later that year against India in Dhaka.",
            verifiedFactBn = "বাংলাদেশ ২০০০ সালে আইসিসি থেকে টেস্ট ক্রিকেটের মর্যাদা লাভ করে এবং সে বছরই ঢাকায় ভারতের বিপক্ষে প্রথম টেস্ট ম্যাচ খেলে।"
        ),
        "Bangladeshi Cities" to KnowledgeFact(
            topic = "Bangladeshi Cities",
            region = "Bangladesh",
            explanationEn = "Bangladesh is divided into eight administrative divisions, each anchored by major urban and cultural centers.",
            explanationBn = "বাংলাদেশ আটটি প্রশাসনিক বিভাগে বিভক্ত, যার প্রতিটি প্রধান নগর ও সাংস্কৃতিক কেন্দ্রের মাধ্যমে পরিচিত।",
            verifiedFactEn = "Dhaka is the capital and largest city of Bangladesh, while Chattogram serves as the country's principal seaport.",
            verifiedFactBn = "ঢাকা বাংলাদেশের রাজধানী ও বৃহত্তম শহর, এবং চট্টগ্রাম দেশের প্রধান সমুদ্রবন্দর হিসেবে পরিচিত।"
        ),
        "Rivers of Bangladesh" to KnowledgeFact(
            topic = "Rivers of Bangladesh",
            region = "Bangladesh",
            explanationEn = "Bangladesh sits on the world's largest river delta, shaped by hundreds of interconnected rivers and tributaries.",
            explanationBn = "বাংলাদেশ বিশ্বের বৃহত্তম ব-দ্বীপ অঞ্চলে অবস্থিত, যা শত শত নদ-নদী ও শাখানদী দ্বারা গঠিত।",
            verifiedFactEn = "The Padma, Jamuna, and Meghna river systems drain into the Bay of Bengal and sustain the country's fertile alluvial plains.",
            verifiedFactBn = "পদ্মা, যমুনা ও মেঘনা নদীপ্রবাহ বঙ্গোপসাগরে মিলিত হয়ে দেশের উর্বর পলিমাটির সমভূমি গঠন করেছে।"
        ),
        "Bangladeshi Foods" to KnowledgeFact(
            topic = "Bangladeshi Foods",
            region = "Bangladesh",
            explanationEn = "Bangladeshi cuisine blends aromatic spices, rice, lentils, fish, and slow-cooked meat dishes with rich regional traditions.",
            explanationBn = "বাংলাদেশি রন্ধনশিল্পে সুগন্ধি মসলা, ভাত, ডাল, মাছ এবং ঐতিহ্যবাহী মাংসের পদের অনন্য সমন্বয় দেখা যায়।",
            verifiedFactEn = "Steamed rice and fish ('Mache Bhate Bangali') form a culinary staple, alongside festive dishes like Kacchi Biryani and street snacks such as Fuchka.",
            verifiedFactBn = "'মাছে ভাতে বাঙালি' প্রবাদের মতোই ভাত ও মাছ প্রধান খাদ্য, পাশাপাশি কাচ্চি বিরিয়ানি ও ফুচকার মতো খাবারও দারুণ জনপ্রিয়।"
        ),
        "Fruits Common in Bangladesh" to KnowledgeFact(
            topic = "Fruits Common in Bangladesh",
            region = "Bangladesh",
            explanationEn = "Bangladesh's tropical monsoon climate produces a rich variety of seasonal fruits across summer, monsoon, and winter.",
            explanationBn = "বাংলাদেশের ক্রান্তীয় মৌসুমি জলবায়ুতে গ্রীষ্ম, বর্ষা ও শীতকালজুড়ে নানা ধরনের সুস্বাদু মৌসুমি ফল জন্মে।",
            verifiedFactEn = "Jackfruit (Kathal) is the national fruit of Bangladesh, while Rajshahi and Chapainawabganj are especially renowned for mango cultivation.",
            verifiedFactBn = "কাঁঠাল বাংলাদেশের জাতীয় ফল এবং রাজশাহী ও চাঁপাইনবাবগঞ্জ আমের জন্য বিশেষভাবে বিখ্যাত।"
        ),
        "Fish in Bangladesh" to KnowledgeFact(
            topic = "Fish in Bangladesh",
            region = "Bangladesh",
            explanationEn = "Freshwater rivers, haors, beels, and coastal waters make fisheries vital to Bangladesh's culture and economy.",
            explanationBn = "নদ-নদী, হাওর, বিল ও উপকূলীয় জলরাশি বাংলাদেশের সংস্কৃতি ও অর্থনীতিতে মৎস্যসম্পদকে অত্যন্ত গুরুত্বপূর্ণ করেছে।",
            verifiedFactEn = "Hilsa (Ilish) is the national fish of Bangladesh, while Rui, Katla, and Pabda are staple freshwater species in everyday cuisine.",
            verifiedFactBn = "ইলিশ বাংলাদেশের জাতীয় মাছ এবং রুই, কাতলা ও পাবদা প্রতিদিনের রান্নায় অত্যন্ত জনপ্রিয় স্বাদুপানির মাছ।"
        ),
        "Bangladesh Landmarks" to KnowledgeFact(
            topic = "Bangladesh Landmarks",
            region = "Bangladesh",
            explanationEn = "Bangladesh's landmarks span ancient Buddhist viharas, Mughal forts, colonial-era halls, and modern national monuments.",
            explanationBn = "বাংলাদেশের স্থাপত্য নিদর্শনের মধ্যে প্রাচীন বৌদ্ধ বিহার, মুঘল দুর্গ, ঔপনিবেশিক ভবন এবং আধুনিক জাতীয় স্মৃতিসৌধ অন্তর্ভুক্ত।",
            verifiedFactEn = "Somapura Mahavihara (Paharpur) and the Historic Mosque City of Bagerhat (Sixty Dome Mosque) are UNESCO World Heritage Sites in Bangladesh.",
            verifiedFactBn = "পাহাড়পুরের সোমপুর মহাবিহার এবং বাগেরহাটের ঐতিহাসিক মসজিদ নগরী (ষাট গম্বুজ মসজিদ) বাংলাদেশের ইউনেস্কো বিশ্ব ঐতিহ্যবাহী স্থান।"
        ),
        "Bangladeshi Festivals and Traditions" to KnowledgeFact(
            topic = "Bangladeshi Festivals and Traditions",
            region = "Bangladesh",
            explanationEn = "Cultural, seasonal, and religious celebrations bring communities together across Bangladesh throughout the year.",
            explanationBn = "সাংস্কৃতিক, ঋতুভিত্তিক ও ধর্মীয় উৎসব সারা বছর জুড়ে বাংলাদেশের মানুষকে একত্রিত করে।",
            verifiedFactEn = "UNESCO inscribed Mangal Shobhajatra on Pohela Boishakh onto the Representative List of the Intangible Cultural Heritage of Humanity in 2016.",
            verifiedFactBn = "পহেলা বৈশাখের মঙ্গল শোভাযাত্রা ২০১৬ সালে ইউনেস্কোর মানবতার অমূল্য সাংস্কৃতিক ঐতিহ্যের তালিকায় অন্তর্ভুক্ত হয়।"
        ),
        "Wildlife of Bangladesh" to KnowledgeFact(
            topic = "Wildlife of Bangladesh",
            region = "Bangladesh",
            explanationEn = "From the Sundarbans mangrove forest to northeastern hills and river basins, Bangladesh hosts diverse native wildlife.",
            explanationBn = "সুন্দরবনের ম্যানগ্রোভ বন থেকে শুরু করে উত্তর-পূর্বাঞ্চলের পাহাড় ও নদী অববাহিকা পর্যন্ত বাংলাদেশে বৈচিত্র্যময় বন্যপ্রাণীর বসবাস রয়েছে।",
            verifiedFactEn = "The Sundarbans, shared between Bangladesh and India, is the largest mangrove forest in the world and home to the Royal Bengal Tiger.",
            verifiedFactBn = "বাংলাদেশ ও ভারতে বিস্তৃত সুন্দরবন বিশ্বের বৃহত্তম ম্যানগ্রোভ বন এবং রয়্যাল বেঙ্গল টাইগারের প্রধান আবাসস্থল।"
        ),
        "Bangladeshi Writers and Poets" to KnowledgeFact(
            topic = "Bangladeshi Writers and Poets",
            region = "Bangladesh",
            explanationEn = "Bengali literature has a rich heritage of poetry, novels, essays, and drama reflecting social life, nature, and language.",
            explanationBn = "বাংলা সাহিত্যে কবিতা, উপন্যাস, প্রবন্ধ ও নাটকের এক সমৃদ্ধ ঐতিহ্য রয়েছে যা সমাজ, প্রকৃতি ও ভাষাকে ধারণ করে।",
            verifiedFactEn = "Kazi Nazrul Islam is the National Poet of Bangladesh, known for his 'Bidrohi' (The Rebel) and extensive musical compositions.",
            verifiedFactBn = "কাজী নজরুল ইসলাম বাংলাদেশের জাতীয় কবি, যিনি তাঁর 'বিদ্রোহী' কবিতা ও অসংখ্য সংগীত রচনার জন্য সুপরিচিত।"
        ),
        "Bangladeshi Crafts and Textiles" to KnowledgeFact(
            topic = "Bangladeshi Crafts and Textiles",
            region = "Bangladesh",
            explanationEn = "Artisans across Bangladesh preserve centuries-old handloom weaving, embroidery, pottery, bamboo, and folk painting traditions.",
            explanationBn = "বাংলাদেশের কারিগররা শতাব্দী প্রাচীন তাঁতশিল্প, সূচিকর্ম, মৃৎশিল্প, বাঁশশিল্প ও লোকচিত্রের ঐতিহ্য ধরে রেখেছেন।",
            verifiedFactEn = "Traditional Jamdani weaving of Dhaka was recognized by UNESCO in 2013 as Intangible Cultural Heritage of Humanity.",
            verifiedFactBn = "ঢাকার ঐতিহ্যবাহী জামদানি বুননশিল্প ২০১৩ সালে ইউনেস্কো কর্তৃক মানবতার অমূল্য সাংস্কৃতিক ঐতিহ্য হিসেবে স্বীকৃতি পায়।"
        ),
        "Transport in Bangladesh" to KnowledgeFact(
            topic = "Transport in Bangladesh",
            region = "Bangladesh",
            explanationEn = "Transport in Bangladesh spans vibrant cycle rickshaws, river launches, intercity trains, and modern urban metro rail.",
            explanationBn = "বাংলাদেশের পরিবহন ব্যবস্থায় রিকশা, নদীপথের লঞ্চ, আন্তঃনগর ট্রেন এবং আধুনিক মেট্রোরেল সবই অন্তর্ভুক্ত।",
            verifiedFactEn = "Dhaka's MRT Line-6 began commercial passenger service in December 2022 as Bangladesh's first urban metro rail system.",
            verifiedFactBn = "ঢাকার এমআরটি লাইন-৬ বাংলাদেশের প্রথম নগর মেট্রোরেল হিসেবে ২০২২ সালের ডিসেম্বরে বাণিজ্যিক যাত্রী চলাচল শুরু করে।"
        ),
        "Countries Around the World" to KnowledgeFact(
            topic = "Countries Around the World",
            region = "International",
            explanationEn = "Sovereign nations across six inhabited continents vary widely in geography, governance, languages, and culture.",
            explanationBn = "বিশ্বের বিভিন্ন মহাদেশের সার্বভৌম দেশগুলো ভৌগোলিক অবস্থান, শাসনব্যবস্থা, ভাষা ও সংস্কৃতিতে বৈচিত্র্যময়।",
            verifiedFactEn = "There are 193 member states in the United Nations, spanning every continent except Antarctica.",
            verifiedFactBn = "জাতিসংঘের সদস্য রাষ্ট্রের সংখ্যা ১৯৩টি, যা অ্যান্টার্কটিকা বাদে পৃথিবীর সকল মহাদেশে বিস্তৃত।"
        ),
        "Famous World Cities" to KnowledgeFact(
            topic = "Famous World Cities",
            region = "International",
            explanationEn = "Major global cities serve as hubs for commerce, architecture, history, diplomacy, and international culture.",
            explanationBn = "বিশ্বের বিখ্যাত শহরগুলো বাণিজ্য, স্থাপত্য, ইতিহাস, কূটনীতি এবং আন্তর্জাতিক সংস্কৃতির প্রধান কেন্দ্র হিসেবে কাজ করে।",
            verifiedFactEn = "Tokyo is the world's most populous metropolitan area, while cities like London, Paris, and New York anchor global finance and culture.",
            verifiedFactBn = "টোকিও বিশ্বের সবচেয়ে জনবহুল মহানগর এলাকা, আর লন্ডন, প্যারিস ও নিউ ইয়র্ক বিশ্ব বাণিজ্য ও সংস্কৃতির অন্যতম কেন্দ্র।"
        ),
        "World Landmarks" to KnowledgeFact(
            topic = "World Landmarks",
            region = "International",
            explanationEn = "Iconic monuments and natural wonders around the globe represent engineering milestones and cultural heritage.",
            explanationBn = "বিশ্বজুড়ে পরিচিত স্থাপনা ও প্রাকৃতিক বিস্ময় মানবসভ্যতার প্রকৌশল দক্ষতা এবং সাংস্কৃতিক ঐতিহ্যের প্রতীক।",
            verifiedFactEn = "Among the Ancient Wonders, the Great Pyramid of Giza is the oldest and the only one still largely intact today.",
            verifiedFactBn = "প্রাচীন বিশ্বের সপ্তাশ্চর্যের মধ্যে গিজার মহাপিরামিড সবচেয়ে প্রাচীন এবং একমাত্র টিকে থাকা নিদর্শন।"
        ),
        "International Foods" to KnowledgeFact(
            topic = "International Foods",
            region = "International",
            explanationEn = "Popular dishes from Italy, Japan, Mexico, the Middle East, and beyond have become beloved worldwide.",
            explanationBn = "ইতালি, জাপান, মেক্সিকো, মধ্যপ্রাচ্যসহ বিশ্বের নানা দেশের জনপ্রিয় খাবার আজ বিশ্বজুড়ে পরিচিত।",
            verifiedFactEn = "Neapolitan pizza craftsmanship and traditional washoku Japanese cuisine are both recognized on UNESCO's Intangible Cultural Heritage list.",
            verifiedFactBn = "নেপোলিটান পিৎজা তৈরির ঐতিহ্য এবং জাপানি 'ওয়াশোকু' রন্ধনশৈলী উভয়ই ইউনেস্কোর সাংস্কৃতিক ঐতিহ্যের স্বীকৃতি পেয়েছে।"
        ),
        "Fruits Around the World" to KnowledgeFact(
            topic = "Fruits Around the World",
            region = "International",
            explanationEn = "Fruits cultivated across temperate, Mediterranean, and tropical regions supply essential vitamins and culinary variety.",
            explanationBn = "নাতিশীতোষ্ণ, ভূমধ্যসাগরীয় ও ক্রান্তীয় অঞ্চলে উৎপাদিত নানা ফল পুষ্টি ও স্বাদের অনন্য উৎস।",
            verifiedFactEn = "Botanically, fruits like apples and peaches belong to the rose family (Rosaceae), while bananas and kiwis are classified as berries.",
            verifiedFactBn = "উদ্ভিদবিজ্ঞানের দৃষ্টিতে আপেল ও পিচ গোলাপ পরিবারের অন্তর্ভুক্ত, আর কলা ও কিউই হলো বেরি জাতীয় ফল।"
        ),
        "Popular Sports" to KnowledgeFact(
            topic = "Popular Sports",
            region = "International",
            explanationEn = "Global sports range from team games like football and basketball to individual Olympic disciplines.",
            explanationBn = "বিশ্বব্যাপী জনপ্রিয় খেলাগুলোর মধ্যে ফুটবল ও বাস্কেটবলের মতো দলগত খেলা থেকে শুরু করে একক অলিম্পিক ক্রীড়াও রয়েছে।",
            verifiedFactEn = "Association football (soccer) is the most widely watched and played sport globally, governed internationally by FIFA.",
            verifiedFactBn = "ফুটবল বিশ্বের সবচেয়ে জনপ্রিয় ও বহুল দর্শকপ্রিয় খেলা, যা আন্তর্জাতিকভাবে ফিফা দ্বারা পরিচালিত হয়।"
        ),
        "International Footballers" to KnowledgeFact(
            topic = "International Footballers",
            region = "International",
            explanationEn = "Star footballers inspire millions of fans across domestic leagues, continental cups, and the FIFA World Cup.",
            explanationBn = "আন্তর্জাতিক ফুটবল তারকারা ঘরোয়া লিগ, মহাদেশীয় টুর্নামেন্ট এবং ফিফা বিশ্বকাপে কোটি দর্শককে অনুপ্রাণিত করেন।",
            verifiedFactEn = "Lionel Messi has won a record eight Ballon d'Or awards, while Pele remains the only player to win three FIFA World Cups.",
            verifiedFactBn = "লিওনেল মেসি রেকর্ড আটবার ব্যালন ডি'অর জয় করেছেন এবং পেলে একমাত্র খেলোয়াড় যিনি তিনটি ফিফা বিশ্বকাপ জিতেছেন।"
        ),
        "Technology and Gadgets" to KnowledgeFact(
            topic = "Technology and Gadgets",
            region = "International",
            explanationEn = "Modern consumer hardware connects people, powers mobile computing, and transforms everyday productivity.",
            explanationBn = "আধুনিক প্রযুক্তি ও গ্যাজেট মানুষের যোগাযোগ, মোবাইল কম্পিউটিং এবং দৈনন্দিন কাজের ধরনকে সহজ করে তুলেছে।",
            verifiedFactEn = "Semiconductor miniaturization has enabled modern smartphones to carry billions of transistors in a pocket-sized device.",
            verifiedFactBn = "সেমিকন্ডাক্টর প্রযুক্তির উন্নতির ফলে আজকের একটি স্মার্টফোনের ভেতরেই কোটি কোটি ট্রানজিস্টর স্থান পায়।"
        ),
        "Popular Apps and Platforms" to KnowledgeFact(
            topic = "Popular Apps and Platforms",
            region = "International",
            explanationEn = "Digital platforms power social networking, messaging, video streaming, navigation, and productivity worldwide.",
            explanationBn = "ডিজিটাল অ্যাপ ও প্ল্যাটফর্মগুলো বিশ্বব্যাপী সামাজিক যোগাযোগ, বার্তা আদান-প্রদান, ভিডিও স্ট্রিমিং ও নেভিগেশনে ব্যবহৃত হয়।",
            verifiedFactEn = "Over five billion people globally use the internet, with mobile apps accounting for the majority of daily digital interaction.",
            verifiedFactBn = "বিশ্বে পাঁচ বিলিয়নেরও বেশি মানুষ ইন্টারনেট ব্যবহার করে, যার বড় অংশই মোবাইল অ্যাপের মাধ্যমে পরিচালিত হয়।"
        ),
        "Famous Car Models" to KnowledgeFact(
            topic = "Famous Car Models",
            region = "International",
            explanationEn = "Automotive engineering spans reliable everyday sedans, rugged off-roaders, electric vehicles, and high-performance sports cars.",
            explanationBn = "অটোমোবাইল শিল্পে দৈনন্দিন ব্যবহারের সেডান, অফ-রোড এসইউভি, বৈদ্যুতিক গাড়ি এবং উচ্চগতির স্পোর্টস কার অন্তর্ভুক্ত।",
            verifiedFactEn = "The Toyota Corolla, first introduced in 1966, is the best-selling automobile nameplate in automotive history.",
            verifiedFactBn = "১৯৬৬ সালে প্রথম বাজারে আসা টয়োটা করোলা অটোমোবাইল ইতিহাসের সর্বাধিক বিক্রিত গাড়ির মডেল।"
        ),
        "Popular Movies" to KnowledgeFact(
            topic = "Popular Movies",
            region = "International",
            explanationEn = "Cinema brings together storytelling, visual effects, music, and cultural perspectives from around the world.",
            explanationBn = "চলচ্চিত্র গল্প বলা, ভিজ্যুয়াল ইফেক্ট, সংগীত ও বিশ্বসংস্কৃতিকে একত্রিত করে দর্শকদের সামনে তুলে ধরে।",
            verifiedFactEn = "South Korea's 'Parasite' (2019) became the first non-English language film to win the Academy Award for Best Picture.",
            verifiedFactBn = "দক্ষিণ কোরিয়ার 'প্যারাসাইট' (২০১৯) প্রথম অ-ইংরেজি ভাষার চলচ্চিত্র হিসেবে সেরা চলচ্চিত্রের অস্কার পুরস্কার জয় করে।"
        ),
        "Famous Fictional Characters" to KnowledgeFact(
            topic = "Famous Fictional Characters",
            region = "International",
            explanationEn = "Memorable characters from literature, comics, animation, and cinema become enduring icons across generations.",
            explanationBn = "সাহিত্য, কমিকস, অ্যানিমেশন ও চলচ্চিত্রের জনপ্রিয় কাল্পনিক চরিত্রগুলো প্রজন্মের পর প্রজন্ম ধরে মানুষের মনে জায়গা করে নেয়।",
            verifiedFactEn = "Sherlock Holmes, created by Arthur Conan Doyle in 1887, is one of the most frequently adapted literary detectives in screen history.",
            verifiedFactBn = "১৮৮৭ সালে আর্থার কোনান ডয়েল সৃষ্ট শার্লক হোমস পর্দায় সবচেয়ে বেশি রূপায়িত সাহিত্যিক গোয়েন্দা চরিত্রগুলোর একটি।"
        ),
        "Famous Animals" to KnowledgeFact(
            topic = "Famous Animals",
            region = "International",
            explanationEn = "Earth's ecosystems support remarkable mammals, reptiles, birds, and marine species adapted to diverse habitats.",
            explanationBn = "পৃথিবীর নানা বাস্তুতন্ত্রে স্তন্যপায়ী, সরীসৃপ, পাখি ও সামুদ্রিক প্রাণীদের বিচিত্র প্রজাতি বসবাস করে।",
            verifiedFactEn = "The cheetah is the fastest land mammal on Earth, capable of rapid short-burst acceleration during hunts.",
            verifiedFactBn = "চিতাবাঘ পৃথিবীর দ্রুততম স্থলচর স্তন্যপায়ী প্রাণী, যা শিকারের সময় অল্প দূরত্বে অসাধারণ গতিতে ছুটতে পারে।"
        )
    )

    private val specificFacts: Map<String, KnowledgeFact> = mapOf(
        "Shakib Al Hasan" to KnowledgeFact(
            topic = "Bangladeshi Cricketers",
            region = "Bangladesh",
            explanationEn = "Shakib Al Hasan is a Bangladeshi left-handed batting all-rounder and former national team captain across all three formats.",
            explanationBn = "সাকিব আল হাসান বাংলাদেশের একজন বাঁহাতি অলরাউন্ডার এবং তিন সংস্করণেই বাংলাদেশ জাতীয় দলের সাবেক অধিনায়ক।",
            verifiedFactEn = "He has held the #1 ICC all-rounder ranking in Test, ODI, and T20I cricket during his career and became the fastest player to reach the double of 6,000 ODI runs and 250 wickets.",
            verifiedFactBn = "তিনি ক্যারিয়ারে টেস্ট, ওয়ানডে ও টি-টোয়েন্টি—তিন সংস্করণেই আইসিসি অলরাউন্ডার র‍্যাঙ্কিংয়ে শীর্ষস্থান অর্জন করেছেন।"
        ),
        "Dhaka" to KnowledgeFact(
            topic = "Bangladeshi Cities",
            region = "Bangladesh",
            explanationEn = "Dhaka is the capital of Bangladesh, located along the Buriganga River in the central delta region.",
            explanationBn = "ঢাকা বাংলাদেশের রাজধানী, যা দেশের মধ্যাঞ্চলের বুড়িগঙ্গা নদীর তীরে অবস্থিত।",
            verifiedFactEn = "Historically known as Jahangirnagar during the Mughal period, Dhaka is celebrated for its rich heritage, rickshaw art, and vibrant literary culture.",
            verifiedFactBn = "মুঘল আমলে জাহাঙ্গীরনগর নামে পরিচিত ঢাকা শহর তার ঐতিহ্য, রিকশাচিত্র ও সমৃদ্ধ সংস্কৃতির জন্য বিশ্বজুড়ে পরিচিত।"
        ),
        "Jatiya Sangsad Bhaban" to KnowledgeFact(
            topic = "Bangladesh Landmarks",
            region = "Bangladesh",
            explanationEn = "Jatiya Sangsad Bhaban is the National Parliament House of Bangladesh, located at Sher-e-Bangla Nagar in Dhaka.",
            explanationBn = "জাতীয় সংসদ ভবন ঢাকার শেরেবাংলা নগরে অবস্থিত বাংলাদেশের জাতীয় সংসদ।",
            verifiedFactEn = "Designed by renowned architect Louis I. Kahn, it is one of the largest legislative complexes in the world and an icon of modernist concrete architecture.",
            verifiedFactBn = "বিখ্যাত স্থপতি লুই আই কানের নকশায় নির্মিত এই ভবনটি বিশ্বের অন্যতম বৃহৎ সংসদীয় কমপ্লেক্স এবং আধুনিক স্থাপত্যের অনন্য নিদর্শন।"
        ),
        "Shaheed Minar" to KnowledgeFact(
            topic = "Bangladesh Landmarks",
            region = "Bangladesh",
            explanationEn = "The Central Shaheed Minar in Dhaka commemorates the martyrs of the 1952 Bengali Language Movement.",
            explanationBn = "ঢাকার কেন্দ্রীয় শহিদ মিনার ১৯৫২ সালের ভাষা আন্দোলনের শহিদদের স্মরণে নির্মিত।",
            verifiedFactEn = "The 1952 Language Movement led UNESCO to proclaim February 21 as International Mother Language Day in 1999.",
            verifiedFactBn = "১৯৫২ সালের ভাষা আন্দোলনের স্বীকৃতিস্বরূপ ইউনেস্কো ১৯৯৯ সালে ২১শে ফেব্রুয়ারিকে আন্তর্জাতিক মাতৃভাষা দিবস ঘোষণা করে।"
        ),
        "Sixty Dome Mosque" to KnowledgeFact(
            topic = "Bangladesh Landmarks",
            region = "Bangladesh",
            explanationEn = "The Sixty Dome Mosque (Shat Gombuj Masjid) in Bagerhat is a 15th-century Sultanate-era mosque built under Khan Jahan Ali.",
            explanationBn = "বাগেরহাটের ষাট গম্বুজ মসজিদ পঞ্চদশ শতাব্দীতে খান জাহান আলীর সময়ে নির্মিত একটি ঐতিহাসিক মসজিদ।",
            verifiedFactEn = "Despite its name, the mosque actually features 77 low domes over its prayer hall (plus 4 corner tower domes) and is a UNESCO World Heritage Site.",
            verifiedFactBn = "নাম ষাট গম্বুজ হলেও এর মূল ছাদে ৭৭টি (এবং চার কোণার মিনারসহ মোট ৮১টি) গম্বুজ রয়েছে এবং এটি ইউনেস্কো বিশ্ব ঐতিহ্যের অংশ।"
        ),
        "Royal Bengal Tiger" to KnowledgeFact(
            topic = "Wildlife of Bangladesh",
            region = "Bangladesh",
            explanationEn = "The Royal Bengal Tiger (Panthera tigris tigris) is the national animal of Bangladesh and the apex predator of the Sundarbans.",
            explanationBn = "রয়্যাল বেঙ্গল টাইগার বাংলাদেশের জাতীয় প্রাণী এবং সুন্দরবনের প্রধান বন্যপ্রাণী।",
            verifiedFactEn = "Tigers in the Sundarbans are uniquely adapted to tidal mangrove swamps and are strong swimmers across wide estuarine channels.",
            verifiedFactBn = "সুন্দরবনের বাঘ জোয়ার-ভাটার ম্যানগ্রোভ বনাঞ্চলের পরিবেশে অভিযোজিত এবং প্রশস্ত নদী সাঁতরে পার হতে সক্ষম।"
        ),
        "Pohela Boishakh" to KnowledgeFact(
            topic = "Bangladeshi Festivals and Traditions",
            region = "Bangladesh",
            explanationEn = "Pohela Boishakh marks the first day of the Bengali calendar, celebrated every year on April 14 in Bangladesh.",
            explanationBn = "পহেলা বৈশাখ বাংলা নববর্ষের প্রথম দিন, যা বাংলাদেশে প্রতি বছর ১৪ই এপ্রিল উদযাপিত হয়।",
            verifiedFactEn = "Traditional celebrations include Chhayanaut's dawn musical gathering at Ramna Batamul, Mangal Shobhajatra, and festive meals such as Panta-Ilish.",
            verifiedFactBn = "রমনার বটমূলে ছায়ানটের প্রভাতী অনুষ্ঠান, মঙ্গল শোভাযাত্রা এবং পহেলা বৈশাখের মেলা এই উৎসবের প্রধান আকর্ষণ।"
        ),
        "Jamdani Weaving" to KnowledgeFact(
            topic = "Bangladeshi Crafts and Textiles",
            region = "Bangladesh",
            explanationEn = "Jamdani is a fine handloom-woven cotton muslin fabric adorned with geometric and floral motifs woven directly on the loom.",
            explanationBn = "জামদানি হলো হাতে বোনা সূক্ষ্ম সুতি মসলিন বস্ত্র, যাতে তাঁতেই জ্যামিতিক ও ফুলের নকশা তোলা হয়।",
            verifiedFactEn = "Historically centered along the Shitalakshya River near Dhaka, Jamdani weaving received Geographical Indication (GI) status in Bangladesh.",
            verifiedFactBn = "ঢাকার নিকটবর্তী শীতলক্ষ্যা নদীর তীরবর্তী অঞ্চলে বিকশিত জামদানি বুননশিল্প বাংলাদেশের ভৌগোলিক নির্দেশক (জিআই) পণ্য হিসেবে স্বীকৃত।"
        )
    )
}
