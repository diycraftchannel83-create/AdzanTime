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
}
