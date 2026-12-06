package com.example.data.content

import com.example.domain.model.PrayerType
import com.example.domain.model.ProphetFeatureTag
import com.example.domain.model.ProphetStory

object ProphetStoriesRepository {

    val allStories: List<ProphetStory> = listOf(
        ProphetStory(
            id = "ibrahim_kabah",
            prophetName = "Nabi Ibrahim AS & Nabi Ismail AS",
            title = "Membangun Ka'bah & Doa Pemakmuran Masjid",
            eraOrTitle = "Khalilullah · Bapak Para Nabi",
            surahReference = "QS. Al-Baqarah (2): 127",
            arabicVerse = "وَإِذْ يَرْفَعُ إِبْرَاهِيمُ الْقَوَاعِدَ مِنَ الْبَيْتِ وَإِسْمَاعِيلُ رَبَّنَا تَقَبَّلْ مِنَّا ۖ إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Wa idz yarfa'u Ibraahiimul-qawaa'ida minal-baiti wa Ismaa'iil, Rabbanaa taqabbal minnaa innaka Antas-Samii'ul-'Aliim.",
            indonesianTranslation = "Dan (ingatlah) ketika Ibrahim meninggikan pondasi Baitullah bersama Ismail (seraya berdoa), 'Ya Tuhan kami, terimalah (amal) dari kami. Sungguh, Engkaulah Yang Maha Mendengar, Maha Mengetahui.'",
            storyParagraphs = listOf(
                "Atas perintah Allah SWT, Nabi Ibrahim AS menempuh perjalanan jauh menuju lembah tandus Makkah untuk menemui putranya, Nabi Ismail AS. Bersama-sama, ayah dan anak ini mengangkat batu-batu besar untuk meninggikan kembali pondasi Ka'bah sebagai kiblat umat manusia sepanjang masa.",
                "Meski melakukan pekerjaan mulia membangun rumah Allah yang paling agung, hati Nabi Ibrahim dan Ismail justru dipenuhi rasa harap dan cemas. Mereka terus berdoa agar amal ibadahnya diterima, mengajarkan kita bahwa keikhlasan dan kerendahan hati adalah ruh dari setiap kunjungan ke masjid."
            ),
            keyLessons = listOf(
                "Menghadirkan niat ikhlas setiap kali melangkah menuju masjid.",
                "Berdoa agar setiap sholat dan amal jariyah diterima oleh Allah SWT.",
                "Menjadikan masjid sebagai pusat persatuan keluarga dan masyarakat."
            ),
            featureTags = listOf(ProphetFeatureTag.MASJID_TERDEKAT, ProphetFeatureTag.JADWAL_SHOLAT)
        ),
        ProphetStory(
            id = "muhammad_sholat",
            prophetName = "Nabi Muhammad ﷺ",
            title = "Isra Mi'raj & Hadiah Agung Sholat Lima Waktu",
            eraOrTitle = "Khatamul Anbiya · Rahmatan lil 'Alamin",
            surahReference = "QS. Al-Isra (17): 1",
            arabicVerse = "سُبْحَانَ الَّذِي أَسْرَىٰ بِعَبْدِهِ لَيْلًا مِنَ الْمَسْجِدِ الْحَرَامِ إِلَى الْمَسْجِدِ الْأَقْصَى الَّذِي بَارَكْنَا حَوْلَهُ",
            transliteration = "Subhaanal-ladzii asraa bi'abdihii lailam minal-Masjidil-Haraami ilal-Masjidil-Aqshal-ladzii baaraknaa haulah.",
            indonesianTranslation = "Mahasuci (Allah), yang telah memperjalankan hamba-Nya (Muhammad) pada malam hari dari Masjidil Haram ke Masjidil Aqsa yang telah Kami berkahi sekelilingnya.",
            storyParagraphs = listOf(
                "Di masa duka setelah wafatnya Khadijah RA dan Abu Thalib, Allah SWT memuliakan Rasulullah ﷺ dengan perjalanan malam agung dari Masjidil Haram menuju Masjidil Aqsa, lalu naik menembus langit ketujuh hingga Sidratul Muntaha.",
                "Berbeda dari syariat lain yang disampaikan melalui Malaikat Jibril, perintah sholat lima waktu diterima langsung oleh Rasulullah ﷺ sebagai dialog intim antara hamba dan Rabb-nya. Karena itulah sholat menjadi penyejuk hati di setiap pergantian waktu fajar hingga malam."
            ),
            keyLessons = listOf(
                "Menjaga sholat tepat waktu adalah wujud syukur atas anugerah Mi'raj spiritual seorang mukmin.",
                "Masjidil Haram dan Masjidil Aqsa memiliki ikatan suci yang mempersatukan hati umat Islam.",
                "Di tengah kesulitan hidup, sholat menjadi tempat berpulang dan memohon ketenangan."
            ),
            featureTags = listOf(ProphetFeatureTag.JADWAL_SHOLAT, ProphetFeatureTag.KALENDER_HIJRIAH)
        ),
        ProphetStory(
            id = "muhammad_hijrah",
            prophetName = "Nabi Muhammad ﷺ",
            title = "Peristiwa Hijrah & Kelahiran Kalender Hijriah",
            eraOrTitle = "Tahun 1 Hijriah · Gua Tsur menuju Madinah",
            surahReference = "QS. At-Taubah (9): 40",
            arabicVerse = "لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا ۖ فَأَنْزَلَ اللَّهُ سَكِينَتَهُ عَلَيْهِ وَأَيَّدَهُ بِجُنُودٍ لَمْ تَرَوْهَا",
            transliteration = "Laa tahzan innallaaha ma'anaa, fa anzalallaahu sakiinatahuu 'alaihi wa ayyadahuu bijunuudil lam tarauhaa.",
            indonesianTranslation = "Janganlah engkau bersedih, sesungguhnya Allah bersama kita. Maka Allah menurunkan ketenangan kepada (Muhammad) dan membantunya dengan bala tentara yang tidak kamu lihat.",
            storyParagraphs = listOf(
                "Ketika kaum Quraisy mengepung Gua Tsur dalam perjalanan hijrah menuju Yatsrib (Madinah), Abu Bakar Ash-Shiddiq RA merasa khawatir bila keselamatan Rasulullah ﷺ terancam. Dengan tenang Nabi bersabda: 'Jangan bersedih, sesungguhnya Allah bersama kita.'",
                "Peristiwa Hijrah bukan sekadar perpindahan geografis, melainkan titik balik berdirinya masyarakat Madani yang berlandaskan masjid, persaudaraan, dan keadilan. Kelak pada masa Khalifah Umar bin Khattab RA, momentum agung inilah yang ditetapkan sebagai awal penanggalan Kalender Hijriah."
            ),
            keyLessons = listOf(
                "Kalender Hijriah mengingatkan kita pada semangat hijrah menuju pribadi yang lebih bertakwa.",
                "Pertolongan dan ketenangan (sakinah) selalu hadir bersama orang-orang yang bertawakal.",
                "Langkah pertama Rasulullah setiba di Madinah adalah membangun Masjid Quba dan Masjid Nabawi."
            ),
            featureTags = listOf(ProphetFeatureTag.KALENDER_HIJRIAH, ProphetFeatureTag.MASJID_TERDEKAT)
        ),
        ProphetStory(
            id = "dawud_dzikir",
            prophetName = "Nabi Dawud AS",
            title = "Bertasbih Bersama Alam di Waktu Pagi & Petang",
            eraOrTitle = "Nabi & Raja Bani Israil · Pemilik Suara Merdu",
            surahReference = "QS. Sad (38): 18",
            arabicVerse = "إِنَّا سَخَّرْنَا الْجِبَالَ مَعَهُ يُسَبِّحْنَ بِالْعَشِيِّ وَالْإِشْرَاقِ",
            transliteration = "Innaa sakhkharnal-jibaala ma'ahuu yusabbihna bil-'asyiyyi wal-isyraaq.",
            indonesianTranslation = "Sungguh, Kamilah yang menundukkan gunung-gunung untuk bertasbih bersama dia (Dawud) pada waktu petang dan pagi.",
            storyParagraphs = listOf(
                "Nabi Dawud AS dikenal memiliki ketekunan luar biasa dalam beribadah harian. Beliau membagi malamnya untuk sholat, membiasakan puasa selang-seling (Puasa Dawud), dan mengisi pagi serta petangnya dengan tasbih memuji keagungan Allah SWT.",
                "Saking tulus dan merdunya lantunan dzikir serta Kitab Zabur yang beliau baca, Al-Qur'an mengisahkan bahwa gunung-gunung dan burung-burung turut berkumpul menggemakan tasbih bersamanya setiap terbit matahari (Isyraq/Dhuha) dan menjelang petang."
            ),
            keyLessons = listOf(
                "Membiasakan dzikir pagi dan petang serta sholat Dhuha menghubungkan hati kita dengan harmoni semesta.",
                "Konsistensi ibadah harian jauh lebih dicintai Allah daripada amal besar yang terputus-putus.",
                "Keindahan suara dan lisan paling mulia dipakai untuk memuji Allah SWT."
            ),
            featureTags = listOf(ProphetFeatureTag.IBADAH_HARIAN, ProphetFeatureTag.JADWAL_SHOLAT)
        ),
        ProphetStory(
            id = "yunus_doa",
            prophetName = "Nabi Yunus AS",
            title = "Dzikir di Tengah Gelapnya Malam & Dasar Lautan",
            eraOrTitle = "Dzun Nun · Pengingat Keajaiban Istighfar",
            surahReference = "QS. Al-Anbiya (21): 87",
            arabicVerse = "فَنَادَىٰ فِي الظُّلُمَاتِ أَنْ لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "Fanaadaa fizh-zhulumaati al laa ilaaha illaa Anta subhaanaka innii kuntu minazh-zhaalimiin.",
            indonesianTranslation = "Maka dia berdoa dalam keadaan yang sangat gelap: 'Tidak ada tuhan selain Engkau, Mahasuci Engkau. Sungguh, aku termasuk orang-orang yang zalim.'",
            storyParagraphs = listOf(
                "Ketika berada di dalam tiga lapis kegelapan—gelapnya malam, gelapnya dasar laut, dan gelapnya perut ikan besar—Nabi Yunus AS tidak pernah berputus asa dari rahmat Allah. Beliau terus bertasbih dan mengakui kekhilafannya dengan tulus.",
                "Allah SWT menjawab doa tersebut dan menyelamatkan Nabi Yunus AS ke daratan yang penuh naungan. Ayat ini menjadi pegangan utama umat Islam saat bermuhasabah di waktu Maghrib, Isya, dan sepertiga malam."
            ),
            keyLessons = listOf(
                "Tidak ada kegelapan hidup yang terlalu pekat bagi cahaya dzikir dan taubat.",
                "Mengawali doa dengan tasbih dan pengakuan kerendahan hati membuka pintu pertolongan Allah.",
                "Biasakan berdoa dengan dzikir Dzun Nun setiap malam sebelum tidur atau saat Tahajud."
            ),
            featureTags = listOf(ProphetFeatureTag.IBADAH_HARIAN, ProphetFeatureTag.JADWAL_SHOLAT)
        ),
        ProphetStory(
            id = "musa_asyura",
            prophetName = "Nabi Musa AS",
            title = "Terbelahnya Laut Merah & Syukur Hari Asyura",
            eraOrTitle = "Kalimullah · Pembebas Bani Israil",
            surahReference = "QS. Asy-Syu'ara (26): 62-63",
            arabicVerse = "قَالَ كَلَّا ۖ إِنَّ مَعِيَ رَبِّي سَيَهْدِينِ ۝ فَأَوْحَيْنَا إِلَىٰ مُوسَىٰ أَنِ اضْرِبْ بِعَصَاكَ الْبَحْرَ",
            transliteration = "Qaala kallaa, inna ma'iya Rabbii sayahdiin. Fa auhainaa ilaa Muusaa anidrib bi'ashaakal-bahr.",
            indonesianTranslation = "Dia (Musa) menjawab: 'Sekali-kali tidak akan tersusul! Sesungguhnya Tuhanku bersamaku, Dia akan memberi petunjuk kepadaku.' Lalu Kami wahyukan kepada Musa: 'Pukullah laut itu dengan tongkatmu.'",
            storyParagraphs = listOf(
                "Di tepi Laut Merah, ketika pasukan Fir'aun mengepung dari belakang dan lautan membentang di depan, keyakinan Nabi Musa AS tidak goyah sedikit pun. Atas izin Allah, tongkat beliau membelah lautan menjadi jalan kering bagi orang-orang beriman.",
                "Peristiwa penyelamatan agung tersebut terjadi pada tanggal 10 Muharram (Hari Asyura). Ketika Rasulullah ﷺ tiba di Madinah dan melihat hari bersejarah itu diperingati dengan puasa syukur, beliau pun bersabda bahwa umat Islam lebih berhak mensyukurinya dengan berpuasa Asyura."
            ),
            keyLessons = listOf(
                "Puasa Asyura (10 Muharram) dan Tasu'a (9 Muharram) adalah wujud syukur atas pertolongan Allah.",
                "Keyakinan 'Inna ma'iya Rabbii' menumbuhkan keberanian saat menghadapi jalan buntu.",
                "Keselamatan sejati datang dari ketaatan pada wahyu Ilahi."
            ),
            featureTags = listOf(ProphetFeatureTag.KALENDER_HIJRIAH, ProphetFeatureTag.IBADAH_HARIAN)
        ),
        ProphetStory(
            id = "ibrahim_qurban",
            prophetName = "Nabi Ibrahim AS",
            title = "Pengorbanan Agung & Hikmah Idul Adha",
            eraOrTitle = "Teladan Ketaatan Mutlak · Bulan Dzulhijjah",
            surahReference = "QS. As-Saffat (37): 102",
            arabicVerse = "يَا أَبَتِ افْعَلْ مَا تُؤْمَرُ ۖ سَتَجِدُنِي إِنْ شَاءَ اللَّهُ مِنَ الصَّابِرِينَ",
            transliteration = "Yaa abatif'al maa tu'mar, satajidunii in syaa'allaahu minash-shaabiriin.",
            indonesianTranslation = "Wahai ayahku! Lakukanlah apa yang diperintahkan (Allah) kepadamu; insya Allah engkau akan mendapatiku termasuk orang yang sabar.",
            storyParagraphs = listOf(
                "Melalui mimpi yang merupakan wahyu kenabian, Nabi Ibrahim AS diuji dengan perintah paling berat: mengorbankan putra tercinta, Ismail AS. Dengan dialog penuh adab dan kasih sayang, Ismail justru menguatkan hati sang ayah untuk tunduk pada perintah Allah.",
                "Ketika keduanya telah membuktikan ketulusan tertinggi, Allah SWT menggantikan pengorbanan itu dengan sembelihan yang agung. Sejak saat itu, 10 Dzulhijjah diperingati sebagai Hari Raya Idul Adha dan ibadah haji di Tanah Suci."
            ),
            keyLessons = listOf(
                "Cinta kepada Allah SWT berada di atas segala kecintaan duniawi.",
                "Pendidikan keluarga yang baik melahirkan anak-anak yang sabar dan taat.",
                "Semangat berbagi kurban di bulan Dzulhijjah meneladani pengorbanan Nabi Ibrahim AS."
            ),
            featureTags = listOf(ProphetFeatureTag.KALENDER_HIJRIAH)
        ),
        ProphetStory(
            id = "sulaiman_syukur",
            prophetName = "Nabi Sulaiman AS",
            title = "Kerajaan Agung & Doa Syukur di Tengah Kesibukan",
            eraOrTitle = "Nabi & Raja · Pemimpin Bijaksana",
            surahReference = "QS. An-Naml (27): 19",
            arabicVerse = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ",
            transliteration = "Rabbi auzi'nii an asykura ni'matakal-latii an'amta 'alayya wa 'alaa waalidayya wa an a'mala shaalihan tardhaah.",
            indonesianTranslation = "Ya Tuhanku, anugerahkanlah aku ilham untuk tetap mensyukuri nikmat-Mu yang telah Engkau anugerahkan kepadaku dan kepada kedua orang tuaku, serta untuk mengerjakan kebajikan yang Engkau ridai.",
            storyParagraphs = listOf(
                "Nabi Sulaiman AS dianugerahi kekuasaan yang belum pernah dimiliki manusia sesudahnya—mampu memahami bahasa semut dan burung serta menundukkan angin. Namun saat mendengar seekor semut kecil mengingatkan koloninya agar tidak terinjak pasukan Sulaiman, beliau tersenyum penuh tawaduk.",
                "Di tengah puncak kesibukan memimpin kerajaan pada siang hari, Nabi Sulaiman tidak terlena oleh kekuasaan. Beliau langsung memanjatkan doa syukur agar tetap rendah hati dan beramal saleh—pelajaran indah bagi kita saat berhenti sejenak dari pekerjaan untuk menunaikan sholat Dzuhur dan Ashar."
            ),
            keyLessons = listOf(
                "Menghentikan kesibukan kerja saat adzan Dzuhur & Ashar adalah bentuk syukur atas rezeki.",
                "Kekuasaan dan ilmu tinggi seharusnya menjadikan seseorang semakin lembut dan peduli pada makhluk kecil.",
                "Doa Nabi Sulaiman (QS. An-Naml: 19) sangat baik diamalkan sebagai doa harian."
            ),
            featureTags = listOf(ProphetFeatureTag.JADWAL_SHOLAT, ProphetFeatureTag.IBADAH_HARIAN)
        ),
        ProphetStory(
            id = "yusuf_sabar",
            prophetName = "Nabi Yusuf AS",
            title = "Kesabaran, Menjaga Kehormatan & Cahaya Tilawah",
            eraOrTitle = "Ash-Shiddiq · Kisah Terbaik (Ahsanul Qasas)",
            surahReference = "QS. Yusuf (12): 90",
            arabicVerse = "إِنَّهُ مَنْ يَتَّقِ وَيَصْبِرْ فَإِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ",
            transliteration = "Innahuu may yattaqi wa yashbir fa innallaaha laa yudhii'u ajral-muhsiniin.",
            indonesianTranslation = "Sesungguhnya barang siapa bertakwa dan bersabar, maka sungguh, Allah tidak menyia-nyiakan pahala orang yang berbuat baik.",
            storyParagraphs = listOf(
                "Dari sumur gelap pengkhianatan saudara-saudaranya hingga fitnah yang membuatnya dipenjara bertahun-tahun, Nabi Yusuf AS selalu menjaga ketakwaan dan kesabaran yang indah (shabrun jamil). Di dalam penjara pun beliau tetap berdakwah dan berdoa dengan lembut.",
                "Allah SWT akhirnya mengangkat derajat Nabi Yusuf AS menjadi bendaharawan negeri Mesir dan mempertemukannya kembali dengan ayahandanya, Nabi Ya'qub AS. Al-Qur'an menyebut kisah beliau sebagai Ahsanul Qasas—kisah terbaik untuk direnungkan saat tilawah harian."
            ),
            keyLessons = listOf(
                "Ketakwaan dan kesabaran selalu berakhir dengan kemuliaan yang tidak disangka-sangka.",
                "Membaca dan merenungi kisah Al-Qur'an setiap hari menguatkan ketahanan mental seorang mukmin.",
                "Memaafkan kesalahan orang lain saat memiliki kuasa adalah akhlak para nabi."
            ),
            featureTags = listOf(ProphetFeatureTag.IBADAH_HARIAN)
        ),
        ProphetStory(
            id = "nuh_ikhtiar",
            prophetName = "Nabi Nuh AS",
            title = "Keteguhan Dakwah & Ikhtiar Membangun Bahtera",
            eraOrTitle = "Ulul Azmi · Rasul Pertama",
            surahReference = "QS. Hud (11): 41",
            arabicVerse = "وَقَالَ ارْكَبُوا فِيهَا بِسْمِ اللَّهِ مَجْرَاهَا وَمُرْسَاهَا ۚ إِنَّ رَبِّي لَغَفُورٌ رَحِيمٌ",
            transliteration = "Wa qaalar-kabuu fiihaa bismillaahi majraahaa wa mursaahaa, inna Rabbii laGhafuurur-Rahiim.",
            indonesianTranslation = "Dan dia (Nuh) berkata: 'Naiklah kamu semua ke dalamnya (bahtera) dengan (menyebut) nama Allah pada waktu berlayar dan berlabuhnya. Sesungguhnya Tuhanku Maha Pengampun, Maha Penyayang.'",
            storyParagraphs = listOf(
                "Selama ratusan tahun Nabi Nuh AS berdakwah dengan penuh kesabaran siang dan malam. Ketika wahyu memerintahkannya membangun bahtera besar di daratan yang jauh dari laut, kaumnya mencemooh. Namun beliau tetap tekun menunaikan perintah Allah tanpa ragu.",
                "Saat badai besar datang dan bahtera mulai berlayar, Nabi Nuh AS mengajarkan adab mulia: mengawali setiap perjalanan dan mobilitas dengan menyebut nama Allah (Bismillah). Doa ini menjadi pengingat indah saat kita bepergian mencari masjid atau beraktivitas sehari-hari."
            ),
            keyLessons = listOf(
                "Memulai setiap perjalanan menuju masjid atau tempat kerja dengan Basmalah.",
                "Tetap konsisten menjalankan ketaatan meski lingkungan sekitar tidak mendukung.",
                "Ikhtiar maksimal harus selalu disandarkan pada pertolongan Allah Yang Maha Penyayang."
            ),
            featureTags = listOf(ProphetFeatureTag.MASJID_TERDEKAT)
        ),
        ProphetStory(
            id = "adam_taubat",
            prophetName = "Nabi Adam AS",
            title = "Kalimat Taubat Pertama & Awal Kehidupan Manusia",
            eraOrTitle = "Abul Basyar · Manusia & Nabi Pertama",
            surahReference = "QS. Al-A'raf (7): 23",
            arabicVerse = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbanaa zhalamnaa anfusanaa wa il lam taghfir lanaa wa tarhamnaa lanakuunanna minal-khaasiriin.",
            indonesianTranslation = "Ya Tuhan kami, kami telah menzalimi diri kami sendiri. Jika Engkau tidak mengampuni kami dan memberi rahmat kepada kami, niscaya kami termasuk orang-orang yang rugi.",
            storyParagraphs = listOf(
                "Nabi Adam AS adalah manusia pertama yang diajarkan langsung oleh Allah SWT nama-nama segala sesuatu. Ketika beliau dan Hawa tergelincir oleh tipu daya iblis di surga, mereka tidak mencari pembenaran atau menyalahkan takdir.",
                "Sebaliknya, Nabi Adam AS segera memohon ampun dengan kalimat taubat yang diajarkan Allah. Kisah ini menanamkan budaya muhasabah setiap malam sebelum tidur: manusia boleh keliru, namun kemuliaan terletak pada kesegeraan kembali kepada Allah."
            ),
            keyLessons = listOf(
                "Mengakui kesalahan dan segera bertaubat adalah sifat asli keturunan Adam yang mulia.",
                "Doa QS. Al-A'raf: 23 menjadi bacaan muhasabah harian sebelum beristirahat.",
                "Pintu ampunan Allah selalu lebih luas daripada kesalahan hamba-Nya."
            ),
            featureTags = listOf(ProphetFeatureTag.IBADAH_HARIAN)
        ),
        ProphetStory(
            id = "isa_berkah",
            prophetName = "Nabi Isa AS",
            title = "Berbakti Kepada Ibu & Menjaga Sholat Sepanjang Hayat",
            eraOrTitle = "Ruhullah · Al-Masih Putra Maryam",
            surahReference = "QS. Maryam (19): 31",
            arabicVerse = "وَجَعَلَنِي مُبَارَكًا أَيْنَ مَا كُنْتُ وَأَوْصَانِي بِالصَّلَاةِ وَالزَّكَاةِ مَا دُمْتُ حَيًّا",
            transliteration = "Wa ja'alanii mubaarakan aina maa kuntu wa aushaanii bish-shalaati waz-zakaati maa dumtu hayyaa.",
            indonesianTranslation = "Dan Dia menjadikan aku seorang yang diberkahi di mana saja aku berada, dan Dia memerintahkan kepadaku (melaksanakan) sholat dan (menunaikan) zakat selama aku hidup.",
            storyParagraphs = listOf(
                "Salah satu mukjizat terbesar dalam Al-Qur'an adalah saat Nabi Isa AS yang masih berada dalam buaian berbicara membela kehormatan ibundanya, Sayyidah Maryam AS. Di antara kalimat pertamanya adalah kesaksian bahwa Allah mewajibkannya menjaga sholat dan zakat di mana pun ia berada.",
                "Ayat ini menegaskan bahwa keberkahan hidup seorang hamba di setiap tempat dan perjalanan—baik di kampung halaman maupun saat merantau—selalu bertumpu pada terjaganya sholat lima waktu dan kepedulian berbagi (zakat/sedekah)."
            ),
            keyLessons = listOf(
                "Menjaga sholat di mana saja kita berada menjadikan langkah kita penuh keberkahan.",
                "Keseimbangan ibadah vertikal (sholat) dan kepedulian sosial (zakat/sedekah).",
                "Keutamaan berbakti kepada orang tua sebagai sumber keberkahan hidup."
            ),
            featureTags = listOf(ProphetFeatureTag.JADWAL_SHOLAT, ProphetFeatureTag.MASJID_TERDEKAT)
        )
    )

    fun getById(id: String): ProphetStory {
        return allStories.find { it.id == id } ?: allStories.first()
    }

    fun getContextualForPrayer(prayerType: PrayerType): ProphetStory {
        return when (prayerType) {
            PrayerType.SUBUH, PrayerType.SYURUQ -> getById("dawud_dzikir")
            PrayerType.DZUHUR, PrayerType.ASHAR -> getById("sulaiman_syukur")
            PrayerType.MAGHRIB -> getById("yunus_doa")
            PrayerType.ISYA -> getById("muhammad_sholat")
        }
    }

    fun getForFeature(tag: ProphetFeatureTag): ProphetStory {
        return allStories.firstOrNull { tag in it.featureTags } ?: allStories.first()
    }
}
