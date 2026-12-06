package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AdzanSoundOption
import com.example.domain.model.AppLanguageOption
import com.example.domain.model.AppThemeOption
import com.example.domain.model.CalculationMethod
import com.example.domain.model.DailyWorshipReminder
import com.example.domain.model.DarkModeOption
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.PrayerType
import com.example.domain.model.UserPreferences
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nurul_adzan_prefs")

@JsonClass(generateAdapter = true)
data class WorshipReminderDto(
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
)

class UserPreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val reminderListType = Types.newParameterizedType(List::class.java, WorshipReminderDto::class.java)
    private val reminderAdapter = moshi.adapter<List<WorshipReminderDto>>(reminderListType)

    private object Keys {
        val THEME = stringPreferencesKey("theme_option")
        val DARK_MODE = stringPreferencesKey("dark_mode_option")
        val LANGUAGE = stringPreferencesKey("language_option")
        val ADZAN_SOUND = stringPreferencesKey("adzan_sound")
        val CALC_METHOD = stringPreferencesKey("calculation_method")
        val SAVED_LAT = doublePreferencesKey("saved_lat")
        val SAVED_LON = doublePreferencesKey("saved_lon")
        val SAVED_LOC_NAME = stringPreferencesKey("saved_loc_name")
        val BOOKMARKED_PROPHETS = stringSetPreferencesKey("bookmarked_prophets")
        val EVENT_REMINDERS = stringSetPreferencesKey("event_reminders")
        val WORSHIP_REMINDERS_JSON = stringPreferencesKey("worship_reminders_json")
        val CHECKLIST_DATE = stringPreferencesKey("checklist_date")
        fun prayerMode(type: PrayerType) = stringPreferencesKey("prayer_mode_${type.name}")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = AppThemeOption.entries.find { it.id == prefs[Keys.THEME] } ?: AppThemeOption.ZAMRUD_MADINAH
        val darkMode = DarkModeOption.entries.find { it.id == prefs[Keys.DARK_MODE] } ?: DarkModeOption.SYSTEM
        val language = AppLanguageOption.entries.find { it.tag == prefs[Keys.LANGUAGE] } ?: AppLanguageOption.SYSTEM
        val adzanSound = AdzanSoundOption.entries.find { it.id == prefs[Keys.ADZAN_SOUND] } ?: AdzanSoundOption.MAKKAH
        val calcMethod = CalculationMethod.entries.find { it.name == prefs[Keys.CALC_METHOD] } ?: CalculationMethod.KEMENAG

        val prayerModes = PrayerType.entries.associateWith { type ->
            val stored = prefs[Keys.prayerMode(type)]
            PrayerNotificationMode.entries.find { it.name == stored }
                ?: if (type == PrayerType.SYURUQ) PrayerNotificationMode.NOTIFICATION else PrayerNotificationMode.ADZAN
        }

        UserPreferences(
            themeOption = theme,
            darkModeOption = darkMode,
            languageOption = language,
            adzanSound = adzanSound,
            calculationMethod = calcMethod,
            prayerModes = prayerModes,
            savedLatitude = prefs[Keys.SAVED_LAT] ?: -6.2088,
            savedLongitude = prefs[Keys.SAVED_LON] ?: 106.8456,
            savedLocationName = prefs[Keys.SAVED_LOC_NAME] ?: "Jakarta Pusat, Indonesia",
            bookmarkedProphetIds = prefs[Keys.BOOKMARKED_PROPHETS] ?: emptySet(),
            eventReminderIds = prefs[Keys.EVENT_REMINDERS] ?: setOf("idul_fitri", "idul_adha", "awal_ramadhan")
        )
    }

    val worshipRemindersFlow: Flow<List<DailyWorshipReminder>> = context.dataStore.data.map { prefs ->
        val today = todayDateKey()
        val storedDate = prefs[Keys.CHECKLIST_DATE]
        val json = prefs[Keys.WORSHIP_REMINDERS_JSON]
        val parsed = if (!json.isNullOrBlank()) {
            runCatching { reminderAdapter.fromJson(json) }.getOrNull()
        } else null

        val baseList = parsed?.map { dto ->
            DailyWorshipReminder(
                id = dto.id,
                title = dto.title,
                description = dto.description,
                hour = dto.hour,
                minute = dto.minute,
                enabled = dto.enabled,
                completedToday = if (storedDate == today) dto.completedToday else false,
                relatedProphetId = dto.relatedProphetId,
                category = dto.category,
                isCustom = dto.isCustom
            )
        } ?: defaultWorshipReminders()

        baseList
    }

    suspend fun getPreferencesSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun getWorshipRemindersSnapshot(): List<DailyWorshipReminder> = worshipRemindersFlow.first()

    suspend fun setTheme(option: AppThemeOption) {
        context.dataStore.edit { it[Keys.THEME] = option.id }
    }

    suspend fun setDarkMode(option: DarkModeOption) {
        context.dataStore.edit { it[Keys.DARK_MODE] = option.id }
    }

    suspend fun setLanguage(option: AppLanguageOption) {
        context.dataStore.edit { it[Keys.LANGUAGE] = option.tag }
    }

    suspend fun setAdzanSound(option: AdzanSoundOption) {
        context.dataStore.edit { it[Keys.ADZAN_SOUND] = option.id }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setPrayerMode(type: PrayerType, mode: PrayerNotificationMode) {
        context.dataStore.edit { it[Keys.prayerMode(type)] = mode.name }
    }

    suspend fun saveLocation(lat: Double, lon: Double, name: String) {
        context.dataStore.edit {
            it[Keys.SAVED_LAT] = lat
            it[Keys.SAVED_LON] = lon
            it[Keys.SAVED_LOC_NAME] = name
        }
    }

    suspend fun toggleProphetBookmark(prophetId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_PROPHETS] ?: emptySet()
            prefs[Keys.BOOKMARKED_PROPHETS] = if (prophetId in current) current - prophetId else current + prophetId
        }
    }

    suspend fun toggleEventReminder(eventId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EVENT_REMINDERS] ?: setOf("idul_fitri", "idul_adha", "awal_ramadhan")
            prefs[Keys.EVENT_REMINDERS] = if (eventId in current) current - eventId else current + eventId
        }
    }

    suspend fun saveWorshipReminders(reminders: List<DailyWorshipReminder>) {
        val dtos = reminders.map {
            WorshipReminderDto(
                id = it.id,
                title = it.title,
                description = it.description,
                hour = it.hour,
                minute = it.minute,
                enabled = it.enabled,
                completedToday = it.completedToday,
                relatedProphetId = it.relatedProphetId,
                category = it.category,
                isCustom = it.isCustom
            )
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.CHECKLIST_DATE] = todayDateKey()
            prefs[Keys.WORSHIP_REMINDERS_JSON] = reminderAdapter.toJson(dtos)
        }
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    companion object {
        fun defaultWorshipReminders(): List<DailyWorshipReminder> = listOf(
            DailyWorshipReminder(
                id = "tahajud",
                title = "Sholat Tahajud & Witir",
                description = "Bangun di sepertiga malam terakhir untuk bermunajat dan berdoa.",
                hour = 3,
                minute = 30,
                enabled = true,
                completedToday = false,
                relatedProphetId = "yunus_doa",
                category = "Qiyamul Lail"
            ),
            DailyWorshipReminder(
                id = "dzikir_pagi",
                title = "Dzikir Pagi (Al-Ma'tsurat)",
                description = "Membaca wirid pagi untuk perlindungan dan ketenangan hati sepanjang hari.",
                hour = 6,
                minute = 0,
                enabled = true,
                completedToday = false,
                relatedProphetId = "dawud_dzikir",
                category = "Dzikir"
            ),
            DailyWorshipReminder(
                id = "dhuha",
                title = "Sholat Sunnah Dhuha",
                description = "2–4 rakaat di waktu dhuha sebagai sedekah syukur atas seluruh persendian.",
                hour = 8,
                minute = 15,
                enabled = true,
                completedToday = false,
                relatedProphetId = "dawud_dzikir",
                category = "Sholat Sunnah"
            ),
            DailyWorshipReminder(
                id = "tilawah",
                title = "Tilawah Al-Qur'an Harian",
                description = "Membaca minimal 1 halaman atau 10 ayat disertai tadabbur maknanya.",
                hour = 12,
                minute = 45,
                enabled = true,
                completedToday = false,
                relatedProphetId = "yusuf_sabar",
                category = "Al-Qur'an"
            ),
            DailyWorshipReminder(
                id = "dzikir_petang",
                title = "Dzikir Petang & Doa Sore",
                description = "Menutup aktivitas sore dengan tasbih, tahmid, dan istighfar.",
                hour = 17,
                minute = 0,
                enabled = true,
                completedToday = false,
                relatedProphetId = "sulaiman_syukur",
                category = "Dzikir"
            ),
            DailyWorshipReminder(
                id = "muhasabah",
                title = "Muhasabah & Doa Sebelum Tidur",
                description = "Membaca istighfar, Ayat Kursi, dan doa taubat Nabi Adam AS sebelum tidur.",
                hour = 21,
                minute = 30,
                enabled = true,
                completedToday = false,
                relatedProphetId = "adam_taubat",
                category = "Muhasabah"
            )
        )
    }
}
