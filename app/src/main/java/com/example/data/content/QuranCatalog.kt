package com.example.data.content

import com.example.domain.model.JuzInfo
import com.example.domain.model.QuranAyah
import com.example.domain.model.SurahInfo

object QuranCatalog {

    val allSurahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", 7, true, 1),
        SurahInfo(2, "البقرة", "Al-Baqarah", 286, false, 1),
        SurahInfo(3, "آل عمران", "Ali 'Imran", 200, false, 3),
        SurahInfo(4, "النساء", "An-Nisa'", 176, false, 4),
        SurahInfo(5, "المائدة", "Al-Ma'idah", 120, false, 6),
        SurahInfo(6, "الأنعام", "Al-An'am", 165, true, 7),
        SurahInfo(7, "الأعراف", "Al-A'raf", 206, true, 8),
        SurahInfo(8, "الأنفال", "Al-Anfal", 75, false, 9),
        SurahInfo(9, "التوبة", "At-Taubah", 129, false, 10),
        SurahInfo(10, "يونس", "Yunus", 109, true, 11),
        SurahInfo(11, "هود", "Hud", 123, true, 11),
        SurahInfo(12, "يوسف", "Yusuf", 111, true, 12),
        SurahInfo(13, "الرعد", "Ar-Ra'd", 43, false, 13),
        SurahInfo(14, "إبراهيم", "Ibrahim", 52, true, 13),
        SurahInfo(15, "الحجر", "Al-Hijr", 99, true, 14),
        SurahInfo(16, "النحل", "An-Nahl", 128, true, 14),
        SurahInfo(17, "الإسراء", "Al-Isra'", 111, true, 15),
        SurahInfo(18, "الكهف", "Al-Kahf", 110, true, 15),
        SurahInfo(19, "مريم", "Maryam", 98, true, 16),
        SurahInfo(20, "طه", "Taha", 135, true, 16),
        SurahInfo(21, "الأنبياء", "Al-Anbiya'", 112, true, 17),
        SurahInfo(22, "الحج", "Al-Hajj", 78, false, 17),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", 118, true, 18),
        SurahInfo(24, "النور", "An-Nur", 64, false, 18),
        SurahInfo(25, "الفرقان", "Al-Furqan", 77, true, 18),
        SurahInfo(26, "الشعراء", "Asy-Syu'ara'", 227, true, 19),
        SurahInfo(27, "النمل", "An-Naml", 93, true, 19),
        SurahInfo(28, "القصص", "Al-Qasas", 88, true, 20),
        SurahInfo(29, "العنكبوت", "Al-'Ankabut", 69, true, 20),
        SurahInfo(30, "الروم", "Ar-Rum", 60, true, 21),
        SurahInfo(31, "لقمان", "Luqman", 34, true, 21),
        SurahInfo(32, "السجدة", "As-Sajdah", 30, true, 21),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", 73, false, 21),
        SurahInfo(34, "سبأ", "Saba'", 54, true, 22),
        SurahInfo(35, "فاطر", "Fatir", 45, true, 22),
        SurahInfo(36, "يس", "Yasin", 83, true, 22),
        SurahInfo(37, "الصافات", "As-Saffat", 182, true, 23),
        SurahInfo(38, "ص", "Sad", 88, true, 23),
        SurahInfo(39, "الزمر", "Az-Zumar", 75, true, 23),
        SurahInfo(40, "غافر", "Ghafir", 85, true, 24),
        SurahInfo(41, "فصلت", "Fussilat", 54, true, 24),
        SurahInfo(42, "الشورى", "Asy-Syura", 53, true, 25),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", 89, true, 25),
        SurahInfo(44, "الدخان", "Ad-Dukhan", 59, true, 25),
        SurahInfo(45, "الجاثية", "Al-Jasiyah", 37, true, 25),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", 35, true, 26),
        SurahInfo(47, "محمد", "Muhammad", 38, false, 26),
        SurahInfo(48, "الفتح", "Al-Fath", 29, false, 26),
        SurahInfo(49, "الحجرات", "Al-Hujurat", 18, false, 26),
        SurahInfo(50, "ق", "Qaf", 45, true, 26),
        SurahInfo(51, "الذاريات", "Az-Zariyat", 60, true, 26),
        SurahInfo(52, "الطور", "At-Tur", 49, true, 27),
        SurahInfo(53, "النجم", "An-Najm", 62, true, 27),
        SurahInfo(54, "القمر", "Al-Qamar", 55, true, 27),
        SurahInfo(55, "الرحمن", "Ar-Rahman", 78, false, 27),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", 96, true, 27),
        SurahInfo(57, "الحديد", "Al-Hadid", 29, false, 27),
        SurahInfo(58, "المجادلة", "Al-Mujadilah", 22, false, 28),
        SurahInfo(59, "الحشر", "Al-Hasyr", 24, false, 28),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", 13, false, 28),
        SurahInfo(61, "الصف", "As-Saff", 14, false, 28),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", 11, false, 28),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", 11, false, 28),
        SurahInfo(64, "التغابن", "At-Taghabun", 18, false, 28),
        SurahInfo(65, "الطلاق", "At-Talaq", 12, false, 28),
        SurahInfo(66, "التحريم", "At-Tahrim", 12, false, 28),
        SurahInfo(67, "الملك", "Al-Mulk", 30, true, 29),
        SurahInfo(68, "القلم", "Al-Qalam", 52, true, 29),
        SurahInfo(69, "الحاقة", "Al-Haqqah", 52, true, 29),
        SurahInfo(70, "المعارج", "Al-Ma'arij", 44, true, 29),
        SurahInfo(71, "نوح", "Nuh", 28, true, 29),
        SurahInfo(72, "الجن", "Al-Jinn", 28, true, 29),
        SurahInfo(73, "المزمل", "Al-Muzzammil", 20, true, 29),
        SurahInfo(74, "المدثر", "Al-Muddassir", 56, true, 29),
        SurahInfo(75, "القيامة", "Al-Qiyamah", 40, true, 29),
        SurahInfo(76, "الإنسان", "Al-Insan", 31, false, 29),
        SurahInfo(77, "المرسلات", "Al-Mursalat", 50, true, 29),
        SurahInfo(78, "النبأ", "An-Naba'", 40, true, 30),
        SurahInfo(79, "النازعات", "An-Nazi'at", 46, true, 30),
        SurahInfo(80, "عبس", "'Abasa", 42, true, 30),
        SurahInfo(81, "التكوير", "At-Takwir", 29, true, 30),
        SurahInfo(82, "الانفطار", "Al-Infitar", 19, true, 30),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", 36, true, 30),
        SurahInfo(84, "الانشقاق", "Al-Insyiqaq", 25, true, 30),
        SurahInfo(85, "البروج", "Al-Buruj", 22, true, 30),
        SurahInfo(86, "الطارق", "At-Tariq", 17, true, 30),
        SurahInfo(87, "الأعلى", "Al-A'la", 19, true, 30),
        SurahInfo(88, "الغاشية", "Al-Ghasyiyah", 26, true, 30),
        SurahInfo(89, "الفجر", "Al-Fajr", 30, true, 30),
        SurahInfo(90, "البلد", "Al-Balad", 20, true, 30),
        SurahInfo(91, "الشمس", "Asy-Syams", 15, true, 30),
        SurahInfo(92, "الليل", "Al-Lail", 21, true, 30),
        SurahInfo(93, "الضحى", "Ad-Duha", 11, true, 30),
        SurahInfo(94, "الشرح", "Asy-Syarh", 8, true, 30),
        SurahInfo(95, "التين", "At-Tin", 8, true, 30),
        SurahInfo(96, "العلق", "Al-'Alaq", 19, true, 30),
        SurahInfo(97, "القدر", "Al-Qadr", 5, true, 30),
        SurahInfo(98, "البينة", "Al-Bayyinah", 8, false, 30),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", 8, false, 30),
        SurahInfo(100, "العاديات", "Al-'Adiyat", 11, true, 30),
        SurahInfo(101, "القارعة", "Al-Qari'ah", 11, true, 30),
        SurahInfo(102, "التكاثر", "At-Takasur", 8, true, 30),
        SurahInfo(103, "العصر", "Al-'Asr", 3, true, 30),
        SurahInfo(104, "الهمزة", "Al-Humazah", 9, true, 30),
        SurahInfo(105, "الفيل", "Al-Fil", 5, true, 30),
        SurahInfo(106, "قريش", "Quraisy", 4, true, 30),
        SurahInfo(107, "الماعون", "Al-Ma'un", 7, true, 30),
        SurahInfo(108, "الكوثر", "Al-Kausar", 3, true, 30),
        SurahInfo(109, "الكافرون", "Al-Kafirun", 6, true, 30),
        SurahInfo(110, "النصر", "An-Nasr", 3, false, 30),
        SurahInfo(111, "المسد", "Al-Lahab", 5, true, 30),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", 4, true, 30),
        SurahInfo(113, "الفلق", "Al-Falaq", 5, true, 30),
        SurahInfo(114, "الناس", "An-Nas", 6, true, 30)
    )

    val allJuzs: List<JuzInfo> = listOf(
        JuzInfo(1, "آلم", "Alif Lam Mim", 1, 1, 2, 141),
        JuzInfo(2, "سيقول", "Sayaqul", 2, 142, 2, 252),
        JuzInfo(3, "تلك الرسل", "Tilkal Rusul", 2, 253, 3, 92),
        JuzInfo(4, "لن تنالوا", "Lan Tanalu", 3, 93, 4, 23),
        JuzInfo(5, "والمحصنات", "Wal Muhsanat", 4, 24, 4, 147),
        JuzInfo(6, "لا يحب الله", "La Yuhibbullah", 4, 148, 5, 81),
        JuzInfo(7, "وإذا سمعوا", "Wa Idha Sami'u", 5, 82, 6, 110),
        JuzInfo(8, "ولو أننا", "Wa Lau Annana", 6, 111, 7, 87),
        JuzInfo(9, "قال الملأ", "Qalal Mala'u", 7, 88, 8, 40),
        JuzInfo(10, "واعلموا", "Wa'lamu", 8, 41, 9, 92),
        JuzInfo(11, "يعتذرون", "Ya'tazirun", 9, 93, 11, 5),
        JuzInfo(12, "وما من دابة", "Wa Ma Min Dabbah", 11, 6, 12, 52),
        JuzInfo(13, "وما أبرئ", "Wa Ma Ubarri'u", 12, 53, 14, 52),
        JuzInfo(14, "ربما", "Rubama", 15, 1, 16, 128),
        JuzInfo(15, "سبحان الذي", "Subhanallazi", 17, 1, 18, 74),
        JuzInfo(16, "قال ألم", "Qala Alam", 18, 75, 20, 135),
        JuzInfo(17, "اقترب للناس", "Iqtaraba Linnas", 21, 1, 22, 78),
        JuzInfo(18, "قد أفلح", "Qad Aflaha", 23, 1, 25, 20),
        JuzInfo(19, "وقال الذين", "Wa Qalallazina", 25, 21, 27, 55),
        JuzInfo(20, "أمن خلق", "Amman Khalaq", 27, 56, 29, 45),
        JuzInfo(21, "اتل ما أوحي", "Utlu Ma Uhiya", 29, 46, 33, 30),
        JuzInfo(22, "ومن يقنت", "Wa Man Yaqnut", 33, 31, 36, 27),
        JuzInfo(23, "ومالي", "Wa Mali", 36, 28, 39, 31),
        JuzInfo(24, "فمن أظلم", "Faman Azlamu", 39, 32, 41, 46),
        JuzInfo(25, "إليه يرد", "Ilaihi Yuraddu", 41, 47, 45, 37),
        JuzInfo(26, "حم", "Ha Mim", 46, 1, 51, 30),
        JuzInfo(27, "قال فما خطبكم", "Qala Fama Khatbukum", 51, 31, 57, 29),
        JuzInfo(28, "قد سمع الله", "Qad Sami'allahu", 58, 1, 66, 12),
        JuzInfo(29, "تبارك الذي", "Tabarakallazi", 67, 1, 77, 50),
        JuzInfo(30, "عم", "'Amma", 78, 1, 114, 6)
    )

    fun getSurah(number: Int): SurahInfo {
        return allSurahs.firstOrNull { it.number == number } ?: allSurahs.first()
    }

    fun getJuz(number: Int): JuzInfo {
        return allJuzs.firstOrNull { it.number == number } ?: allJuzs.first()
    }

    fun getGlobalAyahStartForSurah(surahNumber: Int): Int {
        val clamped = surahNumber.coerceIn(1, 114)
        var start = 1
        for (surah in allSurahs) {
            if (surah.number >= clamped) break
            start += surah.versesCount
        }
        return start
    }

    fun getGlobalAyahRangeForSurah(surahNumber: Int): IntRange {
        val surah = getSurah(surahNumber.coerceIn(1, 114))
        val start = getGlobalAyahStartForSurah(surah.number)
        return start until (start + surah.versesCount)
    }

    fun toArabicIndicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }

    /**
     * Built-in offline fallback for core short Surahs (Al-Fatihah, Al-Ikhlas, Al-Falaq, An-Nas)
     * so users can always read them even before downloading the full 30 Juz offline bundle.
     */
    fun getOfflineFallbackSurah(surahNumber: Int, langTag: String): List<QuranAyah>? {
        val isIndoOrMalay = langTag == "in" || langTag == "id" || langTag == "ms"
        return when (surahNumber) {
            1 -> buildFallbackSurah(
                surahNumber = 1,
                globalStart = 1,
                surahArabicName = "الفاتحة",
                surahLatinName = "Al-Fatihah",
                juz = 1,
                page = 1,
                arabic = listOf(
                    "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                    "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    "مَٰلِكِ يَوْمِ ٱلدِّينِ",
                    "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                    "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
                    "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ"
                ),
                translations = if (isIndoOrMalay) {
                    listOf(
                        "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang.",
                        "Segala puji bagi Allah, Tuhan semesta alam.",
                        "Yang Maha Pengasih lagi Maha Penyayang.",
                        "Pemilik hari pembalasan.",
                        "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan.",
                        "Tunjukilah kami jalan yang lurus,",
                        "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepada mereka; bukan (jalan) mereka yang dimurkai dan bukan (pula jalan) mereka yang sesat."
                    )
                } else {
                    listOf(
                        "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                        "[All] praise is [due] to Allah, Lord of the worlds -",
                        "The Entirely Merciful, the Especially Merciful,",
                        "Sovereign of the Day of Recompense.",
                        "It is You we worship and You we ask for help.",
                        "Guide us to the straight path -",
                        "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray."
                    )
                },
                translit = listOf(
                    "Bismillaahir Rahmaanir Rahiim",
                    "Alhamdu lillaahi Rabbil 'aalamiin",
                    "Ar-Rahmaanir-Rahiim",
                    "Maaliki Yawmid-Diin",
                    "Iyyaaka na'budu wa iyyaaka nasta'iin",
                    "Ihdinas-Siraatal-Mustaqiim",
                    "Siraatal-laziina an'amta 'alaihim ghairil-maghduubi 'alaihim wa lad-daaaalliin"
                )
            )
            112 -> buildFallbackSurah(
                surahNumber = 112,
                globalStart = 6222,
                surahArabicName = "الإخلاص",
                surahLatinName = "Al-Ikhlas",
                juz = 30,
                page = 604,
                arabic = listOf(
                    "قُلْ هُوَ ٱللَّهُ أَحَدٌ",
                    "ٱللَّهُ ٱلصَّمَدُ",
                    "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                    "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ"
                ),
                translations = if (isIndoOrMalay) {
                    listOf(
                        "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa.",
                        "Allah tempat meminta segala sesuatu.",
                        "(Allah) tidak beranak dan tidak pula diperanakkan.",
                        "Dan tidak ada sesuatu yang setara dengan Dia.\""
                    )
                } else {
                    listOf(
                        "Say, \"He is Allah, [who is] One,",
                        "Allah, the Eternal Refuge.",
                        "He neither begets nor is born,",
                        "Nor is there to Him any equivalent.\""
                    )
                },
                translit = listOf(
                    "Qul Huwallaahu Ahad",
                    "Allaahus-Samad",
                    "Lam yalid wa lam yuulad",
                    "Wa lam yakul-lahuu kufuwan ahad"
                )
            )
            113 -> buildFallbackSurah(
                surahNumber = 113,
                globalStart = 6226,
                surahArabicName = "الفلق",
                surahLatinName = "Al-Falaq",
                juz = 30,
                page = 604,
                arabic = listOf(
                    "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ",
                    "مِن شَرِّ مَا خَلَقَ",
                    "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                    "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ",
                    "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ"
                ),
                translations = if (isIndoOrMalay) {
                    listOf(
                        "Katakanlah, \"Aku berlindung kepada Tuhan yang menguasai subuh (fajar),",
                        "dari kejahatan (makhluk yang) Dia ciptakan,",
                        "dan dari kejahatan malam apabila telah gelap gulita,",
                        "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),",
                        "dan dari kejahatan orang yang dengki apabila dia dengki.\""
                    )
                } else {
                    listOf(
                        "Say, \"I seek refuge in the Lord of daybreak",
                        "From the evil of that which He created",
                        "And from the evil of darkness when it settles",
                        "And from the evil of the blowers in knots",
                        "And from the evil of an envier when he envies.\""
                    )
                },
                translit = listOf(
                    "Qul a'uuzu bi Rabbil-falaq",
                    "Min sharri maa khalaq",
                    "Wa min sharri ghaasiqin izaa waqab",
                    "Wa min sharrin-naffaasaati fil-'uqad",
                    "Wa min sharri haasidin izaa hasad"
                )
            )
            114 -> buildFallbackSurah(
                surahNumber = 114,
                globalStart = 6231,
                surahArabicName = "الناس",
                surahLatinName = "An-Nas",
                juz = 30,
                page = 604,
                arabic = listOf(
                    "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ",
                    "مَلِكِ ٱلنَّاسِ",
                    "إِلَٰهِ ٱلنَّاسِ",
                    "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ",
                    "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ",
                    "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ"
                ),
                translations = if (isIndoOrMalay) {
                    listOf(
                        "Katakanlah, \"Aku berlindung kepada Tuhannya manusia,",
                        "Raja manusia,",
                        "sembahan manusia,",
                        "dari kejahatan (bisikan) setan yang bersembunyi,",
                        "yang membisikkan (kejahatan) ke dalam dada manusia,",
                        "dari (golongan) jin dan manusia.\""
                    )
                } else {
                    listOf(
                        "Say, \"I seek refuge in the Lord of mankind,",
                        "The Sovereign of mankind,",
                        "The God of mankind,",
                        "From the evil of the retreating whisperer -",
                        "Who whispers [evil] into the breasts of mankind -",
                        "From among the jinn and mankind.\""
                    )
                },
                translit = listOf(
                    "Qul a'uuzu bi Rabbin-naas",
                    "Malikin-naas",
                    "Ilaahin-naas",
                    "Min sharril-waswaasil-khannaas",
                    "Allazii yuwaswisu fii suduurin-naas",
                    "Minal-jinnati wan-naas"
                )
            )
            else -> null
        }
    }

    private fun buildFallbackSurah(
        surahNumber: Int,
        globalStart: Int,
        surahArabicName: String,
        surahLatinName: String,
        juz: Int,
        page: Int,
        arabic: List<String>,
        translations: List<String>,
        translit: List<String>
    ): List<QuranAyah> = arabic.indices.map { idx ->
        QuranAyah(
            globalNumber = globalStart + idx,
            numberInSurah = idx + 1,
            surahNumber = surahNumber,
            surahArabicName = surahArabicName,
            surahLatinName = surahLatinName,
            juz = juz,
            page = page,
            arabicText = arabic[idx],
            translationText = translations[idx],
            transliterationText = translit[idx]
        )
    }
}
