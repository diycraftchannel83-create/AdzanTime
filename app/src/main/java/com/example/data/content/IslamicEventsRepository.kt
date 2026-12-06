package com.example.data.content

import com.example.R
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.model.IslamicEvent
import java.util.Calendar

object IslamicEventsRepository {

    private val baseEvents = listOf(
        IslamicEvent(
            id = "tahun_baru_hijriah",
            titleResId = R.string.ev_tahun_baru_title,
            categoryResId = R.string.ev_tahun_baru_cat,
            summaryResId = R.string.ev_tahun_baru_sum,
            amalanResId = R.string.ev_tahun_baru_amalan,
            hijriMonth = 1,
            hijriDay = 1,
            relatedProphetId = "muhammad_hijrah"
        ),
        IslamicEvent(
            id = "hari_asyura",
            titleResId = R.string.ev_asyura_title,
            categoryResId = R.string.ev_asyura_cat,
            summaryResId = R.string.ev_asyura_sum,
            amalanResId = R.string.ev_asyura_amalan,
            hijriMonth = 1,
            hijriDay = 10,
            relatedProphetId = "musa_asyura"
        ),
        IslamicEvent(
            id = "maulid_nabi",
            titleResId = R.string.ev_maulid_title,
            categoryResId = R.string.ev_maulid_cat,
            summaryResId = R.string.ev_maulid_sum,
            amalanResId = R.string.ev_maulid_amalan,
            hijriMonth = 3,
            hijriDay = 12,
            relatedProphetId = "muhammad_sholat"
        ),
        IslamicEvent(
            id = "isra_miraj",
            titleResId = R.string.ev_isra_title,
            categoryResId = R.string.ev_isra_cat,
            summaryResId = R.string.ev_isra_sum,
            amalanResId = R.string.ev_isra_amalan,
            hijriMonth = 7,
            hijriDay = 27,
            relatedProphetId = "muhammad_sholat"
        ),
        IslamicEvent(
            id = "nisfu_syaban",
            titleResId = R.string.ev_nisfu_title,
            categoryResId = R.string.ev_nisfu_cat,
            summaryResId = R.string.ev_nisfu_sum,
            amalanResId = R.string.ev_nisfu_amalan,
            hijriMonth = 8,
            hijriDay = 15,
            relatedProphetId = "adam_taubat"
        ),
        IslamicEvent(
            id = "awal_ramadhan",
            titleResId = R.string.ev_ramadhan_title,
            categoryResId = R.string.ev_ramadhan_cat,
            summaryResId = R.string.ev_ramadhan_sum,
            amalanResId = R.string.ev_ramadhan_amalan,
            hijriMonth = 9,
            hijriDay = 1,
            relatedProphetId = "yusuf_sabar"
        ),
        IslamicEvent(
            id = "nuzulul_quran",
            titleResId = R.string.ev_nuzulul_title,
            categoryResId = R.string.ev_nuzulul_cat,
            summaryResId = R.string.ev_nuzulul_sum,
            amalanResId = R.string.ev_nuzulul_amalan,
            hijriMonth = 9,
            hijriDay = 17,
            relatedProphetId = "muhammad_sholat"
        ),
        IslamicEvent(
            id = "idul_fitri",
            titleResId = R.string.ev_fitri_title,
            categoryResId = R.string.ev_fitri_cat,
            summaryResId = R.string.ev_fitri_sum,
            amalanResId = R.string.ev_fitri_amalan,
            hijriMonth = 10,
            hijriDay = 1,
            relatedProphetId = "adam_taubat"
        ),
        IslamicEvent(
            id = "hari_arafah",
            titleResId = R.string.ev_arafah_title,
            categoryResId = R.string.ev_arafah_cat,
            summaryResId = R.string.ev_arafah_sum,
            amalanResId = R.string.ev_arafah_amalan,
            hijriMonth = 12,
            hijriDay = 9,
            relatedProphetId = "ibrahim_kabah"
        ),
        IslamicEvent(
            id = "idul_adha",
            titleResId = R.string.ev_adha_title,
            categoryResId = R.string.ev_adha_cat,
            summaryResId = R.string.ev_adha_sum,
            amalanResId = R.string.ev_adha_amalan,
            hijriMonth = 12,
            hijriDay = 10,
            relatedProphetId = "ibrahim_qurban"
        )
    )

    fun getUpcomingEvents(
        reminderIds: Set<String> = emptySet(),
        fromCalendar: Calendar = Calendar.getInstance()
    ): List<IslamicEvent> {
        return baseEvents.map { event ->
            val (gregCal, daysUntil) = HijriCalendarEngine.findNextGregorianDateForHijri(
                hijriMonth = event.hijriMonth,
                hijriDay = event.hijriDay,
                fromCalendar = fromCalendar
            )
            event.copy(
                gregorianYear = gregCal.get(Calendar.YEAR),
                gregorianMonth = gregCal.get(Calendar.MONTH) + 1,
                gregorianDay = gregCal.get(Calendar.DAY_OF_MONTH),
                daysUntil = daysUntil,
                reminderEnabled = event.id in reminderIds
            )
        }.sortedBy { it.daysUntil }
    }

    fun getEventsForHijriDate(hijriMonth: Int, hijriDay: Int): List<IslamicEvent> {
        return baseEvents.filter { it.hijriMonth == hijriMonth && it.hijriDay == hijriDay }
    }
}
