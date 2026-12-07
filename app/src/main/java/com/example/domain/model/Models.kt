package com.example.domain.model

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import com.example.R

enum class AppLanguageOption(
    val tag: String,
    val nativeLabel: String
) {
    SYSTEM("", "System"),
    INDONESIA("in", "Bahasa Indonesia"),
    ENGLISH("en", "English"),
    CHINESE("zh", "中文 (简体)"),
    JAPANESE("ja", "日本語"),
    RUSSIAN("ru", "Русский"),
    KOREAN("ko", "한국어"),
    MALAY("ms", "Bahasa Melayu"),
    VIETNAMESE("vi", "Tiếng Việt"),
    THAI("th", "ภาษาไทย")
}

enum class PrayerType(
    val displayName: String,
    @StringRes val nameResId: Int,
    val arabicName: String,
    val isMandatoryPrayer: Boolean
) {
    SUBUH("Subuh", R.string.prayer_subuh, "الفجر", true),
    SYURUQ("Syuruq", R.string.prayer_syuruq, "الشروق", false),
    DZUHUR("Dzuhur", R.string.prayer_dzuhur, "الظهر", true),
    ASHAR("Ashar", R.string.prayer_ashar, "العصر", true),
    MAGHRIB("Maghrib", R.string.prayer_maghrib, "المغرب", true),
    ISYA("Isya", R.string.prayer_isya, "العشاء", true)
}

enum class PrayerNotificationMode(
    val label: String,
    @StringRes val labelResId: Int
) {
    SILENT("Senyap", R.string.mode_silent),
    NOTIFICATION("Notifikasi", R.string.mode_notification),
    ADZAN("Suara Adzan", R.string.mode_adzan)
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val formattedTime: String,
    val totalMinutes: Int,
    val notificationMode: PrayerNotificationMode,
    val isNext: Boolean = false,
    val isPassed: Boolean = false
)

enum class CalculationMethod(
    val title: String,
    val subtitle: String,
    @StringRes val titleResId: Int,
    @StringRes val subtitleResId: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null
) {
    KEMENAG("Kemenag RI", "Fajr 20° · Isya 18°", R.string.calc_kemenag_title, R.string.calc_kemenag_sub, 20.0, 18.0),
    MWL("Muslim World League", "Fajr 18° · Isya 17°", R.string.calc_mwl_title, R.string.calc_mwl_sub, 18.0, 17.0),
    UMM_AL_QURA("Umm Al-Qura", "Fajr 18.5° · Isya +90 mnt", R.string.calc_umm_title, R.string.calc_umm_sub, 18.5, 0.0, 90),
    EGYPT("Egyptian General", "Fajr 19.5° · Isya 17.5°", R.string.calc_egypt_title, R.string.calc_egypt_sub, 19.5, 17.5),
    ISNA("ISNA", "Fajr 15° · Isya 15°", R.string.calc_isna_title, R.string.calc_isna_sub, 15.0, 15.0)
}

enum class AdzanSoundOption(
    val id: String,
    val title: String,
    val muadzinDesc: String,
    @StringRes val titleResId: Int,
    @StringRes val descResId: Int,
    @RawRes val rawResId: Int,
    val remoteUrl: String? = null
) {
    FAJR(
        id = "fajr",
        title = "Adzan Subuh MP3",
        muadzinDesc = "Adzan Subuh (Fajr) · MP3",
        titleResId = R.string.sound_fajr_title,
        descResId = R.string.sound_fajr_desc,
        rawResId = R.raw.adzan_makkah,
        remoteUrl = "https://islamdownload.net/r/123801/fajr_128_44.mp3"
    ),
    MESIR(
        id = "mesir",
        title = "Adzan Mesir 3",
        muadzinDesc = "Adzan Mesir · Selain Subuh",
        titleResId = R.string.sound_mesir_title,
        descResId = R.string.sound_mesir_desc,
        rawResId = R.raw.adzan_makkah,
        remoteUrl = "https://islamdownload.net/r/123801/adzan-mesir-3.mp3"
    ),
    MAKKAH("makkah", "Adzan Makkah", "Maqam Hijaz · Masjidil Haram", R.string.sound_makkah_title, R.string.sound_makkah_desc, R.raw.adzan_makkah),
    MADINAH("madinah", "Adzan Madinah", "Maqam Bayati · Masjid Nabawi", R.string.sound_madinah_title, R.string.sound_madinah_desc, R.raw.adzan_madinah),
    NUSANTARA("nusantara", "Adzan Nusantara", "Bedug & Lantunan Merdu", R.string.sound_nusantara_title, R.string.sound_nusantara_desc, R.raw.adzan_nusantara),
    LEMBUT("lembut", "Nada Lembut", "Dentingan Kristal Tenang", R.string.sound_lembut_title, R.string.sound_lembut_desc, R.raw.adzan_lembut)
}

enum class AppThemeOption(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val subtitleResId: Int
) {
    ZAMRUD_MADINAH("zamrud", R.string.theme_zamrud_title, R.string.theme_zamrud_sub),
    SENJA_MAKKAH("senja", R.string.theme_senja_title, R.string.theme_senja_sub),
    MALAM_QAMAR("qamar", R.string.theme_qamar_title, R.string.theme_qamar_sub),
    FAJAR_NUSANTARA("fajar", R.string.theme_fajar_title, R.string.theme_fajar_sub)
}

enum class DarkModeOption(
    val id: String,
    @StringRes val labelResId: Int
) {
    SYSTEM("system", R.string.dark_mode_system),
    LIGHT("light", R.string.dark_mode_light),
    DARK("dark", R.string.dark_mode_dark)
}

enum class QuranFontOption(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val descResId: Int
) {
    LPMQ_ISEP_MISBAH(
        id = "lpmq_isep_misbah",
        titleResId = R.string.quran_font_lpmq_title,
        descResId = R.string.quran_font_lpmq_desc
    ),
    AMIRI_QURAN(
        id = "amiri_quran",
        titleResId = R.string.quran_font_amiri_title,
        descResId = R.string.quran_font_amiri_desc
    )
}

data class GpsLocationState(
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val locationName: String = "Jakarta Pusat, Indonesia",
    val accuracyMeters: Float? = null,
    val isLiveGps: Boolean = false,
    val isTracking: Boolean = false,
    val lastUpdatedEpochMs: Long = 0L,
    val permissionGranted: Boolean = false,
    val finePermissionGranted: Boolean = false,
    val isDeviceLocationEnabled: Boolean = true,
    val statusMessage: String = ""
)

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthName: String,
    val arabicMonthName: String
) {
    val formatted: String get() = "$day $monthName $year H"
}

data class IslamicEvent(
    val id: String,
    @StringRes val titleResId: Int,
    @StringRes val categoryResId: Int,
    @StringRes val summaryResId: Int,
    @StringRes val amalanResId: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val relatedProphetId: String,
    val gregorianYear: Int = 0,
    val gregorianMonth: Int = 0,
    val gregorianDay: Int = 0,
    val daysUntil: Long = 0L,
    val reminderEnabled: Boolean = false
)

enum class ProphetFeatureTag {
    JADWAL_SHOLAT,
    MASJID_TERDEKAT,
    KALENDER_HIJRIAH,
    IBADAH_HARIAN
}

data class ProphetStory(
    val id: String,
    val prophetName: String,
    val title: String,
    val eraOrTitle: String,
    val surahReference: String,
    val arabicVerse: String,
    val transliteration: String,
    val indonesianTranslation: String,
    val storyParagraphs: List<String>,
    val keyLessons: List<String>,
    val featureTags: List<ProphetFeatureTag>,
    val readingMinutes: Int = 3
)

data class DailyWorshipReminder(
    val id: String,
    val title: String,
    val description: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val completedToday: Boolean,
    val relatedProphetId: String,
    val category: String,
    val isCustom: Boolean = false
) {
    val formattedTime: String
        get() = "%02d:%02d".format(hour, minute)
}

data class NearbyMosque(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double,
    val bearingDegrees: Double,
    val cardinalDirection: String,
    val address: String,
    val facilities: List<String>
)

data class UserPreferences(
    val themeOption: AppThemeOption = AppThemeOption.ZAMRUD_MADINAH,
    val darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    val languageOption: AppLanguageOption = AppLanguageOption.SYSTEM,
    val adzanSound: AdzanSoundOption = AdzanSoundOption.FAJR,
    val nonSubuhAdzanSound: AdzanSoundOption = AdzanSoundOption.MESIR,
    val calculationMethod: CalculationMethod = CalculationMethod.KEMENAG,
    val prayerModes: Map<PrayerType, PrayerNotificationMode> = mapOf(
        PrayerType.SUBUH to PrayerNotificationMode.ADZAN,
        PrayerType.SYURUQ to PrayerNotificationMode.NOTIFICATION,
        PrayerType.DZUHUR to PrayerNotificationMode.ADZAN,
        PrayerType.ASHAR to PrayerNotificationMode.ADZAN,
        PrayerType.MAGHRIB to PrayerNotificationMode.ADZAN,
        PrayerType.ISYA to PrayerNotificationMode.ADZAN
    ),
    val savedLatitude: Double = -6.2088,
    val savedLongitude: Double = 106.8456,
    val savedLocationName: String = "Jakarta Pusat, Indonesia",
    val hasSavedLocation: Boolean = false,
    val bookmarkedProphetIds: Set<String> = emptySet(),
    val eventReminderIds: Set<String> = setOf("idul_fitri", "idul_adha", "awal_ramadhan"),
    val quranFontSizeSp: Float = 26f,
    val quranFontOption: QuranFontOption = QuranFontOption.AMIRI_QURAN,
    val showQuranTransliteration: Boolean = true,
    val showQuranTranslation: Boolean = true,
    val quranOfflineMode: Boolean = false,
    val quranReciter: QuranReciter = QuranReciter.HANI_AR_RIFAI
) {
    fun soundForPrayer(prayerType: PrayerType): AdzanSoundOption =
        if (prayerType == PrayerType.SUBUH) adzanSound else nonSubuhAdzanSound
}
