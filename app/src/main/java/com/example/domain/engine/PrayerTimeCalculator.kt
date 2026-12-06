package com.example.domain.engine

import com.example.domain.model.CalculationMethod
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.PrayerTimeEntry
import com.example.domain.model.PrayerType
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        calendar: Calendar,
        method: CalculationMethod,
        prayerModes: Map<PrayerType, PrayerNotificationMode> = emptyMap(),
        currentMinutesOfDay: Int? = null
    ): List<PrayerTimeEntry> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0

        val julianDay = computeJulianDay(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = 5.0
        var sunrise = 6.0
        var dhuhr = 12.0
        var asr = 15.0
        var maghrib = 18.0
        var isha = 19.2

        // Iterative refinement for solar position at each prayer time
        repeat(2) {
            fajr = computeSunAngleTime(julianDay + fajr / 24.0, latitude, method.fajrAngle, ccw = true)
            sunrise = computeSunAngleTime(julianDay + sunrise / 24.0, latitude, 0.833, ccw = true)
            dhuhr = computeMidDay(julianDay + dhuhr / 24.0)
            asr = computeAsrTime(julianDay + asr / 24.0, latitude, factor = 1.0) // Shafi'i standard (Indonesia)
            maghrib = computeSunAngleTime(julianDay + maghrib / 24.0, latitude, 0.833, ccw = false)
            isha = if (method.ishaIntervalMinutes != null) {
                maghrib + method.ishaIntervalMinutes / 60.0
            } else {
                computeSunAngleTime(julianDay + isha / 24.0, latitude, method.ishaAngle, ccw = false)
            }
        }

        // Adjust to local timezone
        val offset = tzHours - longitude / 15.0
        // Kemenag RI adds 2 minutes ihtiyat (safety buffer)
        val ihtiyatMinutes = if (method == CalculationMethod.KEMENAG) 2 else 0

        val rawTimes = listOf(
            PrayerType.SUBUH to toTotalMinutes(fajr + offset, ihtiyatMinutes),
            PrayerType.SYURUQ to toTotalMinutes(sunrise + offset, 0),
            PrayerType.DZUHUR to toTotalMinutes(dhuhr + offset, ihtiyatMinutes),
            PrayerType.ASHAR to toTotalMinutes(asr + offset, ihtiyatMinutes),
            PrayerType.MAGHRIB to toTotalMinutes(maghrib + offset, ihtiyatMinutes),
            PrayerType.ISYA to toTotalMinutes(isha + offset, ihtiyatMinutes)
        )

        val nowMin = currentMinutesOfDay ?: run {
            val now = Calendar.getInstance(TimeZone.getDefault())
            now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        }

        val nextIndex = rawTimes.indexOfFirst { it.second > nowMin }

        return rawTimes.mapIndexed { index, (type, totalMin) ->
            val hour = (totalMin / 60).coerceIn(0, 23)
            val minute = (totalMin % 60).coerceIn(0, 59)
            val isNext = index == nextIndex
            val isPassed = if (nextIndex == -1) true else index < nextIndex
            PrayerTimeEntry(
                type = type,
                hour = hour,
                minute = minute,
                formattedTime = "%02d:%02d".format(hour, minute),
                totalMinutes = totalMin,
                notificationMode = prayerModes[type] ?: PrayerNotificationMode.ADZAN,
                isNext = isNext,
                isPassed = isPassed
            )
        }
    }

    private fun toTotalMinutes(hoursDecimal: Double, addMinutes: Int): Int {
        var normalized = hoursDecimal % 24.0
        if (normalized < 0) normalized += 24.0
        val total = kotlin.math.round(normalized * 60.0).toInt() + addMinutes
        return ((total % 1440) + 1440) % 1440
    }

    private fun computeJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * DEG_TO_RAD) + 0.020 * sin(2 * g * DEG_TO_RAD))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cos(e * DEG_TO_RAD) * sin(l * DEG_TO_RAD), cos(l * DEG_TO_RAD)) * RAD_TO_DEG / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asin(sin(e * DEG_TO_RAD) * sin(l * DEG_TO_RAD)) * RAD_TO_DEG
        return decl to eqt
    }

    private fun computeMidDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt)
    }

    private fun computeSunAngleTime(jd: Double, lat: Double, angle: Double, ccw: Boolean): Double {
        val (decl, _) = sunPosition(jd)
        val noon = computeMidDay(jd)
        val num = -sin(angle * DEG_TO_RAD) - sin(decl * DEG_TO_RAD) * sin(lat * DEG_TO_RAD)
        val den = cos(decl * DEG_TO_RAD) * cos(lat * DEG_TO_RAD)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = acos(ratio) * RAD_TO_DEG / 15.0
        return noon + if (ccw) -t else t
    }

    private fun computeAsrTime(jd: Double, lat: Double, factor: Double): Double {
        val (decl, _) = sunPosition(jd)
        val elevationDeg = atan(1.0 / (factor + tan(kotlin.math.abs(lat - decl) * DEG_TO_RAD))) * RAD_TO_DEG
        return computeSunAngleTime(jd, lat, -elevationDeg, ccw = false)
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }
}
