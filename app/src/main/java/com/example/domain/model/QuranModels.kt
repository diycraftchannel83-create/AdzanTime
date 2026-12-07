package com.example.domain.model

enum class QuranReaderMode {
    SURAH,
    JUZ
}

enum class QuranReciter(
    val editionId: String,
    val displayName: String,
    val shortName: String
) {
    HANI_AR_RIFAI("ar.hanirifai", "Syeikh Hani Ar-Rifai", "Hani Ar-Rifai"),
    ALAFASY("ar.alafasy", "Syeikh Mishary Rashid Alafasy", "Alafasy")
}

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val latinName: String,
    val versesCount: Int,
    val isMakkiyah: Boolean,
    val startJuz: Int
)

data class JuzInfo(
    val number: Int,
    val arabicName: String,
    val latinTitle: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

data class QuranAyah(
    val globalNumber: Int,
    val numberInSurah: Int,
    val surahNumber: Int,
    val surahArabicName: String,
    val surahLatinName: String,
    val juz: Int,
    val page: Int,
    val arabicText: String,
    val translationText: String,
    val transliterationText: String
)

data class QuranBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahLatinName: String,
    val juz: Int,
    val arabicSnippet: String,
    val translationSnippet: String,
    val savedAtMs: Long = System.currentTimeMillis()
)

data class QuranLastRead(
    val mode: QuranReaderMode,
    val targetNumber: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val label: String
)

data class QuranOfflineStats(
    val cachedTextSurahsCount: Int = 0,
    val cachedTextJuzCount: Int = 0,
    val cachedAudioSurahsCount: Int = 0,
    val cachedAudioSurahNumbers: Set<Int> = emptySet(),
    val cachedTextSurahNumbers: Set<Int> = emptySet()
)

data class QuranDownloadProgress(
    val isDownloading: Boolean = false,
    val taskLabel: String = "",
    val completed: Int = 0,
    val total: Int = 0
)
