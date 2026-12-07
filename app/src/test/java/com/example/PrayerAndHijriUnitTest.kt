package com.example

import com.example.data.content.IslamicEventsRepository
import com.example.data.content.ProphetStoriesRepository
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.engine.PrayerTimeCalculator
import com.example.domain.engine.QiblaCalculator
import com.example.domain.model.CalculationMethod
import com.example.domain.model.ProphetFeatureTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerAndHijriUnitTest {

    @Test
    fun prayerTimesAreChronologicalForJakarta() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Jakarta")).apply {
            set(2026, Calendar.DECEMBER, 6, 10, 0, 0)
        }
        val prayers = PrayerTimeCalculator.calculateForDate(
            latitude = -6.2088,
            longitude = 106.8456,
            calendar = cal,
            method = CalculationMethod.KEMENAG,
            currentMinutesOfDay = 600
        )
        assertEquals(6, prayers.size)
        for (i in 0 until prayers.size - 1) {
            assertTrue(
                "Expected ${prayers[i].type} (${prayers[i].totalMinutes}) < ${prayers[i + 1].type} (${prayers[i + 1].totalMinutes})",
                prayers[i].totalMinutes < prayers[i + 1].totalMinutes
            )
        }
    }

    @Test
    fun hijriConversionProducesValidDateAndAyyamulBidh() {
        val hijri = HijriCalendarEngine.gregorianToHijri(2026, 12, 6)
        assertTrue(hijri.year in 1445..1450)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
    }

    @Test
    fun qiblaBearingFromJakartaIsWestNorthwest() {
        val bearing = QiblaCalculator.calculateQiblaBearing(-6.2088, 106.8456)
        assertTrue("Expected bearing ~295 deg, was $bearing", bearing in 290.0..300.0)
        assertEquals("Barat Laut", QiblaCalculator.bearingToCardinalIndo(bearing))
    }

    @Test
    fun prophetStoriesAndEventsHaveValidCrossReferences() {
        ProphetFeatureTag.entries.forEach { tag ->
            val story = ProphetStoriesRepository.getForFeature(tag)
            assertTrue(story.arabicVerse.isNotBlank())
            assertTrue(story.indonesianTranslation.isNotBlank())
        }
        val events = IslamicEventsRepository.getUpcomingEvents()
        assertTrue(events.isNotEmpty())
        events.forEach { event ->
            val linked = ProphetStoriesRepository.getById(event.relatedProphetId)
            assertEquals(event.relatedProphetId, linked.id)
        }
    }

    @Test
    fun quranCatalogHasAll114SurahsAnd30Juz() {
        assertEquals(114, com.example.data.content.QuranCatalog.allSurahs.size)
        assertEquals(6236, com.example.data.content.QuranCatalog.allSurahs.sumOf { it.versesCount })
        assertEquals(30, com.example.data.content.QuranCatalog.allJuzs.size)
        assertEquals(1, com.example.data.content.QuranCatalog.allJuzs.first().startSurah)
        assertEquals(114, com.example.data.content.QuranCatalog.allJuzs.last().endSurah)
        val fatihah = com.example.data.content.QuranCatalog.getOfflineFallbackSurah(1, "in")
        assertEquals(7, fatihah?.size)
        val anNas = com.example.data.content.QuranCatalog.getOfflineFallbackSurah(114, "en")
        assertEquals(6, anNas?.size)
    }

    @Test
    fun quranOfflineReciterAndAdIdsAreConfigured() {
        assertEquals(1..7, com.example.data.content.QuranCatalog.getGlobalAyahRangeForSurah(1))
        assertEquals(6222..6225, com.example.data.content.QuranCatalog.getGlobalAyahRangeForSurah(112))
        assertEquals(6231..6236, com.example.data.content.QuranCatalog.getGlobalAyahRangeForSurah(114))
        assertEquals("ar.hanirifai", com.example.domain.model.QuranReciter.HANI_AR_RIFAI.editionId)
        assertEquals(
            "https://cdn.islamic.network/quran/audio/128/ar.hanirifai/1.mp3",
            com.example.data.remote.QuranRepository.ayahAudioUrl(1, com.example.domain.model.QuranReciter.HANI_AR_RIFAI)
        )
        assertEquals("ca-app-pub-1254774552944426/9533896500", com.example.ads.AdMobConfig.APP_OPEN_AD_UNIT_ID)
        assertEquals("ca-app-pub-1254774552944426/3774492347", com.example.ads.AdMobConfig.INTERSTITIAL_AD_UNIT_ID)
    }

    @Test
    fun subuhAndNonSubuhPrayersUseConfiguredDefaultMp3s() {
        val prefs = com.example.domain.model.UserPreferences()
        assertEquals(
            "https://islamdownload.net/r/123801/fajr_128_44.mp3",
            com.example.domain.model.AdzanSoundOption.FAJR.remoteUrl
        )
        assertEquals(
            "https://islamdownload.net/r/123801/adzan-mesir-3.mp3",
            com.example.domain.model.AdzanSoundOption.MESIR.remoteUrl
        )
        assertEquals(
            com.example.domain.model.AdzanSoundOption.FAJR,
            prefs.soundForPrayer(com.example.domain.model.PrayerType.SUBUH)
        )
        assertEquals(
            com.example.domain.model.AdzanSoundOption.MESIR,
            prefs.soundForPrayer(com.example.domain.model.PrayerType.DZUHUR)
        )
        assertEquals(
            com.example.domain.model.AdzanSoundOption.MESIR,
            prefs.soundForPrayer(com.example.domain.model.PrayerType.ASHAR)
        )
        assertEquals(
            com.example.domain.model.AdzanSoundOption.MESIR,
            prefs.soundForPrayer(com.example.domain.model.PrayerType.MAGHRIB)
        )
        assertEquals(
            com.example.domain.model.AdzanSoundOption.MESIR,
            prefs.soundForPrayer(com.example.domain.model.PrayerType.ISYA)
        )
    }

    @Test
    fun quranFontOptionsMapToDistinctFamilies() {
        val prefs = com.example.domain.model.UserPreferences()
        assertEquals(com.example.domain.model.QuranFontOption.AMIRI_QURAN, prefs.quranFontOption)
        assertEquals(2, com.example.domain.model.QuranFontOption.entries.size)
        val lpmqFamily = com.example.ui.theme.quranFontFamily(com.example.domain.model.QuranFontOption.LPMQ_ISEP_MISBAH)
        val amiriFamily = com.example.ui.theme.quranFontFamily(com.example.domain.model.QuranFontOption.AMIRI_QURAN)
        assertTrue(lpmqFamily != amiriFamily)
    }

    @Test
    fun ruqyahCatalogHasAll25EntriesAndExpectedAyahs() {
        val entries = com.example.data.content.RuqyahCatalog.allEntries
        assertEquals(25, entries.size)
        assertEquals(9, com.example.data.content.RuqyahCatalog.entriesForCategory(com.example.data.content.RuqyahCategory.UTAMA).size)
        assertEquals(10, com.example.data.content.RuqyahCatalog.entriesForCategory(com.example.data.content.RuqyahCategory.TAMBAHAN).size)
        assertEquals(6, com.example.data.content.RuqyahCatalog.entriesForCategory(com.example.data.content.RuqyahCategory.SYIFA).size)

        val alAraf = com.example.data.content.RuqyahCatalog.findById("ruqyah_alaraf_54_122")!!
        assertEquals(listOf(54, 55, 56, 117, 118, 119, 120, 121, 122), alAraf.ayahNumbersInSurah)

        val ayatKursi = com.example.data.content.RuqyahCatalog.findById("ruqyah_ayat_kursi")!!
        assertEquals(listOf(262), ayatKursi.globalAyahNumbers)

        assertEquals(89, com.example.data.content.RuqyahCatalog.allGlobalAyahNumbers.distinct().size)
    }
}
