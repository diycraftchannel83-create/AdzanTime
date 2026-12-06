package com.example.domain.engine

import com.example.domain.model.HijriDate
import java.util.Calendar
import kotlin.math.floor

object HijriCalendarEngine {

    private val hijriMonthsIndo = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah"
    )

    private val hijriMonthsArabic = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    private val gregorianMonthsIndo = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val dayNamesIndo = listOf(
        "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    )

    fun toHijri(calendar: Calendar): HijriDate {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        return gregorianToHijri(year, month, day)
    }

    fun gregorianToHijri(gYear: Int, gMonth: Int, gDay: Int): HijriDate {
        // Kuwaiti / Civil Astronomical Tabular Hijri Algorithm
        var m = gMonth
        var y = gYear
        if (m < 3) {
            y -= 1
            m += 12
        }
        var a = floor(y / 100.0)
        var b = 2 - a + floor(a / 4.0)
        if (y < 1583) b = 0.0
        if (y == 1582) {
            if (m > 10) b = -10.0
            if (m == 10) {
                b = 0.0
                if (gDay > 4) b = -10.0
            }
        }
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + gDay + b - 1524.0
        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0

        var z = jd - epochAstro
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear)
        val iy = 30.0 * cyc + j
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5)
        if (im == 13.0) im = 12.0
        val id = z - floor(29.5001 * im - 29.0)

        val hDay = id.toInt().coerceIn(1, 30)
        val hMonth = im.toInt().coerceIn(1, 12)
        val hYear = iy.toInt()

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthName = hijriMonthsIndo[hMonth - 1],
            arabicMonthName = hijriMonthsArabic[hMonth - 1]
        )
    }

    fun formatGregorianIndo(calendar: Calendar): String {
        val dayName = dayNamesIndo[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = gregorianMonthsIndo[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName, $day $monthName $year"
    }

    fun formatMonthYearIndo(year: Int, monthZeroBased: Int): String {
        return "${gregorianMonthsIndo[monthZeroBased]} $year"
    }

    fun isAyyamulBidh(hijriDate: HijriDate): Boolean {
        return hijriDate.day in 13..15
    }

    fun isSunnahMondayThursday(calendar: Calendar): Boolean {
        val dow = calendar.get(Calendar.DAY_OF_WEEK)
        return dow == Calendar.MONDAY || dow == Calendar.THURSDAY
    }

    fun findNextGregorianDateForHijri(hijriMonth: Int, hijriDay: Int, fromCalendar: Calendar = Calendar.getInstance()): Pair<Calendar, Long> {
        val probe = (fromCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        for (offset in 0..380) {
            val h = toHijri(probe)
            if (h.month == hijriMonth && h.day == hijriDay) {
                return probe to offset.toLong()
            }
            probe.add(Calendar.DAY_OF_YEAR, 1)
        }
        return fromCalendar to 0L
    }
}
