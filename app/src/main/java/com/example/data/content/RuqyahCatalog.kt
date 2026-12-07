package com.example.data.content

import androidx.annotation.StringRes
import com.example.R
import com.example.domain.model.SurahInfo

enum class RuqyahCategory(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val subtitleResId: Int
) {
    UTAMA(
        id = "utama",
        titleResId = R.string.ruqyah_cat_utama_title,
        subtitleResId = R.string.ruqyah_cat_utama_sub
    ),
    TAMBAHAN(
        id = "tambahan",
        titleResId = R.string.ruqyah_cat_tambahan_title,
        subtitleResId = R.string.ruqyah_cat_tambahan_sub
    ),
    SYIFA(
        id = "syifa",
        titleResId = R.string.ruqyah_cat_syifa_title,
        subtitleResId = R.string.ruqyah_cat_syifa_sub
    )
}

data class RuqyahEntry(
    val id: String,
    val category: RuqyahCategory,
    val surahNumber: Int,
    val ayahRanges: List<IntRange>,
    val referenceSuffix: String,
    @StringRes val benefitResId: Int
) {
    val surahInfo: SurahInfo
        get() = QuranCatalog.getSurah(surahNumber)

    val ayahNumbersInSurah: List<Int>
        get() = ayahRanges.flatMap { it.toList() }

    val globalAyahNumbers: List<Int>
        get() {
            val start = QuranCatalog.getGlobalAyahStartForSurah(surahNumber)
            return ayahNumbersInSurah.map { start + (it - 1) }
        }

    val displayReference: String
        get() = "QS. ${surahInfo.latinName} ($referenceSuffix)"
}

object RuqyahCatalog {

    val allEntries: List<RuqyahEntry> = listOf(
        // 1. Ayat-Ayat Utama & Perlindungan Harian
        RuqyahEntry(
            id = "ruqyah_alfatihah",
            category = RuqyahCategory.UTAMA,
            surahNumber = 1,
            ayahRanges = listOf(1..7),
            referenceSuffix = "1–7",
            benefitResId = R.string.ruqyah_desc_alfatihah
        ),
        RuqyahEntry(
            id = "ruqyah_baqarah_1_5",
            category = RuqyahCategory.UTAMA,
            surahNumber = 2,
            ayahRanges = listOf(1..5),
            referenceSuffix = "1–5",
            benefitResId = R.string.ruqyah_desc_baqarah_1_5
        ),
        RuqyahEntry(
            id = "ruqyah_baqarah_102",
            category = RuqyahCategory.UTAMA,
            surahNumber = 2,
            ayahRanges = listOf(102..102),
            referenceSuffix = "102",
            benefitResId = R.string.ruqyah_desc_baqarah_102
        ),
        RuqyahEntry(
            id = "ruqyah_baqarah_163_164",
            category = RuqyahCategory.UTAMA,
            surahNumber = 2,
            ayahRanges = listOf(163..164),
            referenceSuffix = "163–164",
            benefitResId = R.string.ruqyah_desc_baqarah_163_164
        ),
        RuqyahEntry(
            id = "ruqyah_ayat_kursi",
            category = RuqyahCategory.UTAMA,
            surahNumber = 2,
            ayahRanges = listOf(255..255),
            referenceSuffix = "255 · Ayat Kursi",
            benefitResId = R.string.ruqyah_desc_ayat_kursi
        ),
        RuqyahEntry(
            id = "ruqyah_baqarah_284_286",
            category = RuqyahCategory.UTAMA,
            surahNumber = 2,
            ayahRanges = listOf(284..286),
            referenceSuffix = "284–286",
            benefitResId = R.string.ruqyah_desc_baqarah_284_286
        ),
        RuqyahEntry(
            id = "ruqyah_alikhlas",
            category = RuqyahCategory.UTAMA,
            surahNumber = 112,
            ayahRanges = listOf(1..4),
            referenceSuffix = "1–4",
            benefitResId = R.string.ruqyah_desc_alikhlas
        ),
        RuqyahEntry(
            id = "ruqyah_alfalaq",
            category = RuqyahCategory.UTAMA,
            surahNumber = 113,
            ayahRanges = listOf(1..5),
            referenceSuffix = "1–5",
            benefitResId = R.string.ruqyah_desc_alfalaq
        ),
        RuqyahEntry(
            id = "ruqyah_annas",
            category = RuqyahCategory.UTAMA,
            surahNumber = 114,
            ayahRanges = listOf(1..6),
            referenceSuffix = "1–6",
            benefitResId = R.string.ruqyah_desc_annas
        ),

        // 2. Ayat-Ayat Tambahan dalam Rangkaian Ruqyah Standar
        RuqyahEntry(
            id = "ruqyah_ali_imran_18_19",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 3,
            ayahRanges = listOf(18..19),
            referenceSuffix = "18–19",
            benefitResId = R.string.ruqyah_desc_ali_imran_18_19
        ),
        RuqyahEntry(
            id = "ruqyah_alaraf_54_122",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 7,
            ayahRanges = listOf(54..56, 117..122),
            referenceSuffix = "54–56 & 117–122",
            benefitResId = R.string.ruqyah_desc_alaraf
        ),
        RuqyahEntry(
            id = "ruqyah_yunus_81_82",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 10,
            ayahRanges = listOf(81..82),
            referenceSuffix = "81–82",
            benefitResId = R.string.ruqyah_desc_yunus_81_82
        ),
        RuqyahEntry(
            id = "ruqyah_thaha_69",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 20,
            ayahRanges = listOf(69..69),
            referenceSuffix = "69",
            benefitResId = R.string.ruqyah_desc_thaha_69
        ),
        RuqyahEntry(
            id = "ruqyah_muminun_115_118",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 23,
            ayahRanges = listOf(115..118),
            referenceSuffix = "115–118",
            benefitResId = R.string.ruqyah_desc_muminun_115_118
        ),
        RuqyahEntry(
            id = "ruqyah_shaffat_1_10",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 37,
            ayahRanges = listOf(1..10),
            referenceSuffix = "1–10",
            benefitResId = R.string.ruqyah_desc_shaffat_1_10
        ),
        RuqyahEntry(
            id = "ruqyah_ahqaf_29_32",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 46,
            ayahRanges = listOf(29..32),
            referenceSuffix = "29–32",
            benefitResId = R.string.ruqyah_desc_ahqaf_29_32
        ),
        RuqyahEntry(
            id = "ruqyah_arrahman_33_36",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 55,
            ayahRanges = listOf(33..36),
            referenceSuffix = "33–36",
            benefitResId = R.string.ruqyah_desc_arrahman_33_36
        ),
        RuqyahEntry(
            id = "ruqyah_alhasyr_21_24",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 59,
            ayahRanges = listOf(21..24),
            referenceSuffix = "21–24",
            benefitResId = R.string.ruqyah_desc_alhasyr_21_24
        ),
        RuqyahEntry(
            id = "ruqyah_aljin_1_9",
            category = RuqyahCategory.TAMBAHAN,
            surahNumber = 72,
            ayahRanges = listOf(1..9),
            referenceSuffix = "1–9",
            benefitResId = R.string.ruqyah_desc_aljin_1_9
        ),

        // 3. Ayat-Ayat yang Sering Dibaca untuk Kesembuhan (Syifa')
        RuqyahEntry(
            id = "ruqyah_attaubah_14",
            category = RuqyahCategory.SYIFA,
            surahNumber = 9,
            ayahRanges = listOf(14..14),
            referenceSuffix = "14",
            benefitResId = R.string.ruqyah_desc_attaubah_14
        ),
        RuqyahEntry(
            id = "ruqyah_yunus_57",
            category = RuqyahCategory.SYIFA,
            surahNumber = 10,
            ayahRanges = listOf(57..57),
            referenceSuffix = "57",
            benefitResId = R.string.ruqyah_desc_yunus_57
        ),
        RuqyahEntry(
            id = "ruqyah_annahl_69",
            category = RuqyahCategory.SYIFA,
            surahNumber = 16,
            ayahRanges = listOf(69..69),
            referenceSuffix = "69",
            benefitResId = R.string.ruqyah_desc_annahl_69
        ),
        RuqyahEntry(
            id = "ruqyah_alisra_82",
            category = RuqyahCategory.SYIFA,
            surahNumber = 17,
            ayahRanges = listOf(82..82),
            referenceSuffix = "82",
            benefitResId = R.string.ruqyah_desc_alisra_82
        ),
        RuqyahEntry(
            id = "ruqyah_syuara_80",
            category = RuqyahCategory.SYIFA,
            surahNumber = 26,
            ayahRanges = listOf(80..80),
            referenceSuffix = "80",
            benefitResId = R.string.ruqyah_desc_syuara_80
        ),
        RuqyahEntry(
            id = "ruqyah_fussilat_44",
            category = RuqyahCategory.SYIFA,
            surahNumber = 41,
            ayahRanges = listOf(44..44),
            referenceSuffix = "44",
            benefitResId = R.string.ruqyah_desc_fussilat_44
        )
    )

    val distinctSurahNumbers: List<Int> = allEntries.map { it.surahNumber }.distinct()

    val allGlobalAyahNumbers: List<Int> = allEntries.flatMap { it.globalAyahNumbers }

    fun entriesForCategory(category: RuqyahCategory): List<RuqyahEntry> =
        allEntries.filter { it.category == category }

    fun globalAyahNumbersForCategory(category: RuqyahCategory): List<Int> =
        entriesForCategory(category).flatMap { it.globalAyahNumbers }

    fun findEntryByGlobalAyah(globalAyahNumber: Int): RuqyahEntry? =
        allEntries.firstOrNull { globalAyahNumber in it.globalAyahNumbers }

    fun findById(id: String): RuqyahEntry? =
        allEntries.firstOrNull { it.id == id }
}
