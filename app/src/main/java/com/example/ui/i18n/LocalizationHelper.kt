package com.example.ui.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.R
import com.example.domain.model.AppLanguageOption
import com.example.domain.model.DailyWorshipReminder
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

object LocalizationHelper {

    fun createLocalizedContext(base: Context, option: AppLanguageOption): Context {
        if (option == AppLanguageOption.SYSTEM) return base
        val locale = Locale.Builder().setLanguage(option.tag).build()
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
        }
        return base.createConfigurationContext(config)
    }

    fun effectiveLanguageTag(context: Context, option: AppLanguageOption): String {
        val raw = if (option == AppLanguageOption.SYSTEM) {
            context.resources.configuration.locales[0]?.language ?: "en"
        } else {
            option.tag
        }
        return when (raw.lowercase(Locale.US)) {
            "id", "in" -> "in"
            "ms" -> "ms"
            "zh" -> "zh"
            "ja" -> "ja"
            "ru" -> "ru"
            "ko" -> "ko"
            "vi" -> "vi"
            "th" -> "th"
            else -> "en"
        }
    }

    fun formatGregorianDate(context: Context, calendar: Calendar): String {
        val weekdays = context.resources.getStringArray(R.array.weekdays_full)
        val months = context.resources.getStringArray(R.array.gregorian_months)
        val dayName = weekdays[(calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = months[calendar.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName, $day $monthName $year"
    }

    fun formatMonthYear(context: Context, year: Int, monthZeroBased: Int): String {
        val months = context.resources.getStringArray(R.array.gregorian_months)
        return "${months[monthZeroBased.coerceIn(0, 11)]} $year"
    }

    fun localizedCardinalDirection(context: Context, bearing: Double): String {
        val resIds = intArrayOf(
            R.string.dir_n,
            R.string.dir_ne,
            R.string.dir_e,
            R.string.dir_se,
            R.string.dir_s,
            R.string.dir_sw,
            R.string.dir_w,
            R.string.dir_nw
        )
        val idx = ((bearing / 45.0).roundToInt() % 8 + 8) % 8
        return context.getString(resIds[idx])
    }

    fun localizedWorshipTitle(context: Context, item: DailyWorshipReminder): String {
        return when (item.id) {
            "tahajud" -> context.getString(R.string.worship_tahajud_title)
            "dzikir_pagi" -> context.getString(R.string.worship_dzikir_pagi_title)
            "dhuha" -> context.getString(R.string.worship_dhuha_title)
            "tilawah" -> context.getString(R.string.worship_tilawah_title)
            "dzikir_petang" -> context.getString(R.string.worship_dzikir_petang_title)
            "muhasabah" -> context.getString(R.string.worship_muhasabah_title)
            else -> item.title
        }
    }

    fun localizedWorshipDescription(context: Context, item: DailyWorshipReminder): String {
        return when (item.id) {
            "tahajud" -> context.getString(R.string.worship_tahajud_desc)
            "dzikir_pagi" -> context.getString(R.string.worship_dzikir_pagi_desc)
            "dhuha" -> context.getString(R.string.worship_dhuha_desc)
            "tilawah" -> context.getString(R.string.worship_tilawah_desc)
            "dzikir_petang" -> context.getString(R.string.worship_dzikir_petang_desc)
            "muhasabah" -> context.getString(R.string.worship_muhasabah_desc)
            else -> item.description
        }
    }

    fun localizedFacilityLabel(context: Context, keyOrRaw: String): String {
        return when (keyOrRaw) {
            "Akses Kursi Roda", "fac_wheelchair" -> context.getString(R.string.fac_wheelchair)
            "Ber-AC", "fac_ac" -> context.getString(R.string.fac_ac)
            "Toilet & Wudhu", "fac_wudu" -> context.getString(R.string.fac_wudu)
            "Sholat Jamaah", "fac_jamaah" -> context.getString(R.string.fac_jamaah)
            "Mushola", "fac_mushola" -> context.getString(R.string.fac_mushola)
            else -> keyOrRaw
        }
    }
}

@Composable
fun rememberLocalizedContext(baseContext: Context, option: AppLanguageOption): Context {
    return remember(baseContext, option) {
        LocalizationHelper.createLocalizedContext(baseContext, option)
    }
}
