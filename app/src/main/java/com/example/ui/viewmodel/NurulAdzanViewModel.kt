package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.content.IslamicEventsRepository
import com.example.data.content.ProphetStoriesRepository
import com.example.data.location.LocationTracker
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.MosqueRepository
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.engine.PrayerTimeCalculator
import com.example.domain.engine.QiblaCalculator
import com.example.domain.model.AdzanSoundOption
import com.example.domain.model.AppLanguageOption
import com.example.domain.model.AppThemeOption
import com.example.domain.model.CalculationMethod
import com.example.domain.model.DailyWorshipReminder
import com.example.domain.model.DarkModeOption
import com.example.domain.model.GpsLocationState
import com.example.domain.model.HijriDate
import com.example.domain.model.IslamicEvent
import com.example.domain.model.NearbyMosque
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.PrayerTimeEntry
import com.example.domain.model.PrayerType
import com.example.domain.model.ProphetFeatureTag
import com.example.domain.model.ProphetStory
import com.example.domain.model.UserPreferences
import com.example.notifications.AdzanAudioPlayer
import com.example.notifications.NotificationScheduler
import com.example.ui.i18n.LocalizationHelper
import com.example.ui.i18n.ProphetStoriesLocalization
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

sealed interface MosquesUiState {
    data object Idle : MosquesUiState
    data object Loading : MosquesUiState
    data class Success(val mosques: List<NearbyMosque>, val radiusMeters: Int) : MosquesUiState
    data class Error(val message: String) : MosquesUiState
}

data class CalendarDayCell(
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val hijriDate: HijriDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isAyyamulBidh: Boolean,
    val isMondayThursday: Boolean,
    val events: List<IslamicEvent>
)

data class MainUiState(
    val preferences: UserPreferences = UserPreferences(),
    val gpsLocation: GpsLocationState = GpsLocationState(),
    val prayers: List<PrayerTimeEntry> = emptyList(),
    val nextPrayer: PrayerTimeEntry? = null,
    val nextPrayerCountdown: String = "--:--:--",
    val todayGregorianText: String = "",
    val todayHijri: HijriDate = HijriCalendarEngine.toHijri(Calendar.getInstance()),
    val qiblaBearingDegrees: Double = 295.1,
    val distanceToKaabaKm: Double = 7915.0,
    val deviceAzimuthDegrees: Float = 0f,
    val hasCompassSensor: Boolean = false,
    val calendarYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val calendarMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val calendarCells: List<CalendarDayCell> = emptyList(),
    val selectedDayCell: CalendarDayCell? = null,
    val upcomingEvents: List<IslamicEvent> = emptyList(),
    val worshipReminders: List<DailyWorshipReminder> = UserPreferencesRepository.defaultWorshipReminders(),
    val mosquesState: MosquesUiState = MosquesUiState.Idle,
    val mosqueRadiusMeters: Int = 3000,
    val mosqueSearchQuery: String = "",
    val prophetStories: List<ProphetStory> = ProphetStoriesRepository.allStories,
    val prophetSearchQuery: String = "",
    val prophetFilterTag: ProphetFeatureTag? = null,
    val showBookmarkedProphetsOnly: Boolean = false,
    val selectedProphet: ProphetStory? = null,
    val playingAudioId: String? = null,
    val hasNotificationPermission: Boolean = false,
    val snackbarMessage: String? = null
)

class NurulAdzanViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val appContext = application.applicationContext
    private val prefsRepo = UserPreferencesRepository(appContext)
    private val locationTracker = LocationTracker(appContext)
    private val mosqueRepo = MosqueRepository()
    private val audioPlayer = AdzanAudioPlayer(appContext)
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var locationJob: Job? = null
    private var lastGeocodedLat: Double = Double.NaN
    private var lastGeocodedLon: Double = Double.NaN

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false

    private fun localizedCtx(): Context =
        LocalizationHelper.createLocalizedContext(appContext, _uiState.value.preferences.languageOption)

    private fun effectiveLang(): String =
        LocalizationHelper.effectiveLanguageTag(localizedCtx(), _uiState.value.preferences.languageOption)

    init {
        NotificationScheduler.ensureChannels(appContext)
        observePreferencesAndReminders()
        observeAudioState()
        startClockTicker()
        refreshCalendarGrid()
        if (locationTracker.hasLocationPermission()) {
            startRealtimeLocationTracking()
        }
    }

    private fun observePreferencesAndReminders() {
        viewModelScope.launch {
            combine(
                prefsRepo.preferencesFlow,
                prefsRepo.worshipRemindersFlow
            ) { prefs, reminders ->
                prefs to reminders
            }.collectLatest { (prefs, reminders) ->
                val currentGps = _uiState.value.gpsLocation
                val effectiveLat = if (currentGps.isLiveGps) currentGps.latitude else prefs.savedLatitude
                val effectiveLon = if (currentGps.isLiveGps) currentGps.longitude else prefs.savedLongitude
                val effectiveName = if (currentGps.isLiveGps && currentGps.locationName.isNotBlank()) {
                    currentGps.locationName
                } else {
                    prefs.savedLocationName
                }

                val updatedGps = currentGps.copy(
                    latitude = effectiveLat,
                    longitude = effectiveLon,
                    locationName = effectiveName,
                    permissionGranted = locationTracker.hasLocationPermission()
                )

                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        gpsLocation = updatedGps,
                        worshipReminders = reminders,
                        upcomingEvents = IslamicEventsRepository.getUpcomingEvents(prefs.eventReminderIds),
                        qiblaBearingDegrees = QiblaCalculator.calculateQiblaBearing(effectiveLat, effectiveLon),
                        distanceToKaabaKm = QiblaCalculator.calculateDistanceToKaabaKm(effectiveLat, effectiveLon)
                    )
                }
                recalculatePrayerSchedule()
                NotificationScheduler.scheduleAll(
                    appContext,
                    prefs.copy(
                        savedLatitude = effectiveLat,
                        savedLongitude = effectiveLon,
                        savedLocationName = effectiveName
                    ),
                    reminders
                )
            }
        }
    }

    private fun observeAudioState() {
        viewModelScope.launch {
            audioPlayer.playingId.collect { playingId ->
                _uiState.update { it.copy(playingAudioId = playingId) }
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                recalculatePrayerSchedule()
                delay(1000L)
            }
        }
    }

    private fun recalculatePrayerSchedule() {
        val state = _uiState.value
        val now = Calendar.getInstance()
        val nowTotalSec = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)
        val nowMinutes = nowTotalSec / 60

        val prayers = PrayerTimeCalculator.calculateForDate(
            latitude = state.gpsLocation.latitude,
            longitude = state.gpsLocation.longitude,
            calendar = now,
            method = state.preferences.calculationMethod,
            prayerModes = state.preferences.prayerModes,
            currentMinutesOfDay = nowMinutes
        )

        val nextEntry = prayers.firstOrNull { it.isNext }
        val countdownText = if (nextEntry != null) {
            val targetSec = nextEntry.totalMinutes * 60
            val diff = (targetSec - nowTotalSec).coerceAtLeast(0)
            val h = diff / 3600
            val m = (diff % 3600) / 60
            val s = diff % 60
            "%02d:%02d:%02d".format(Locale.US, h, m, s)
        } else {
            // Next is tomorrow's Subuh
            val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tmrSubuh = PrayerTimeCalculator.calculateForDate(
                latitude = state.gpsLocation.latitude,
                longitude = state.gpsLocation.longitude,
                calendar = tomorrow,
                method = state.preferences.calculationMethod,
                prayerModes = state.preferences.prayerModes,
                currentMinutesOfDay = 0
            ).firstOrNull()
            if (tmrSubuh != null) {
                val diff = (86400 - nowTotalSec) + tmrSubuh.totalMinutes * 60
                val h = diff / 3600
                val m = (diff % 3600) / 60
                val s = diff % 60
                "%02d:%02d:%02d".format(Locale.US, h, m, s)
            } else {
                "--:--:--"
            }
        }

        val todayHijri = HijriCalendarEngine.toHijri(now)
        val todayGreg = LocalizationHelper.formatGregorianDate(localizedCtx(), now)

        _uiState.update {
            it.copy(
                prayers = prayers,
                nextPrayer = nextEntry ?: prayers.firstOrNull(),
                nextPrayerCountdown = countdownText,
                todayGregorianText = todayGreg,
                todayHijri = todayHijri
            )
        }
    }

    fun refreshNotificationSchedules() {
        viewModelScope.launch {
            NotificationScheduler.scheduleAll(
                appContext,
                _uiState.value.preferences,
                _uiState.value.worshipReminders
            )
            _uiState.update { it.copy(snackbarMessage = "Status izin pengingat diperbarui.") }
        }
    }

    fun onPermissionsUpdated(locationGranted: Boolean, notificationGranted: Boolean) {
        _uiState.update {
            it.copy(
                hasNotificationPermission = notificationGranted,
                gpsLocation = it.gpsLocation.copy(permissionGranted = locationGranted)
            )
        }
        if (locationGranted) {
            startRealtimeLocationTracking()
            refreshLocationNow()
        }
    }

    fun startRealtimeLocationTracking() {
        if (!locationTracker.hasLocationPermission()) return
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            val prefs = _uiState.value.preferences
            locationTracker.observeRealtimeLocation(
                fallbackLat = prefs.savedLatitude,
                fallbackLon = prefs.savedLongitude,
                fallbackName = prefs.savedLocationName
            ).collect { gps ->
                val needsGeocode = gps.isLiveGps && (
                    lastGeocodedLat.isNaN() ||
                        QiblaCalculator.calculateDistanceMeters(
                            lastGeocodedLat,
                            lastGeocodedLon,
                            gps.latitude,
                            gps.longitude
                        ) > 400.0
                    )
                val resolvedName = if (needsGeocode) {
                    lastGeocodedLat = gps.latitude
                    lastGeocodedLon = gps.longitude
                    val name = locationTracker.reverseGeocode(gps.latitude, gps.longitude)
                    prefsRepo.saveLocation(gps.latitude, gps.longitude, name)
                    name
                } else {
                    _uiState.value.gpsLocation.locationName.ifBlank { prefs.savedLocationName }
                }

                _uiState.update { state ->
                    state.copy(
                        gpsLocation = gps.copy(locationName = resolvedName),
                        qiblaBearingDegrees = QiblaCalculator.calculateQiblaBearing(gps.latitude, gps.longitude),
                        distanceToKaabaKm = QiblaCalculator.calculateDistanceToKaabaKm(gps.latitude, gps.longitude)
                    )
                }
                recalculatePrayerSchedule()
                NotificationScheduler.scheduleAll(
                    appContext,
                    _uiState.value.preferences.copy(
                        savedLatitude = gps.latitude,
                        savedLongitude = gps.longitude,
                        savedLocationName = resolvedName
                    ),
                    _uiState.value.worshipReminders
                )
            }
        }
    }

    fun refreshLocationNow() {
        viewModelScope.launch {
            val ctx = localizedCtx()
            if (!locationTracker.hasLocationPermission()) {
                _uiState.update {
                    it.copy(snackbarMessage = ctx.getString(R.string.snack_enable_gps))
                }
                return@launch
            }
            _uiState.update {
                it.copy(gpsLocation = it.gpsLocation.copy(statusMessage = ctx.getString(R.string.gps_updating)))
            }
            val loc = locationTracker.fetchCurrentLocation()
            if (loc != null) {
                val placeName = locationTracker.reverseGeocode(loc.latitude, loc.longitude)
                lastGeocodedLat = loc.latitude
                lastGeocodedLon = loc.longitude
                prefsRepo.saveLocation(loc.latitude, loc.longitude, placeName)
                _uiState.update { state ->
                    state.copy(
                        gpsLocation = GpsLocationState(
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            locationName = placeName,
                            accuracyMeters = loc.accuracy,
                            isLiveGps = true,
                            isTracking = true,
                            lastUpdatedEpochMs = System.currentTimeMillis(),
                            permissionGranted = true,
                            statusMessage = ctx.getString(R.string.gps_updated_fmt, loc.accuracy.toInt())
                        ),
                        qiblaBearingDegrees = QiblaCalculator.calculateQiblaBearing(loc.latitude, loc.longitude),
                        distanceToKaabaKm = QiblaCalculator.calculateDistanceToKaabaKm(loc.latitude, loc.longitude),
                        snackbarMessage = ctx.getString(R.string.snack_loc_updated_fmt, placeName)
                    )
                }
                recalculatePrayerSchedule()
                if (_uiState.value.mosquesState !is MosquesUiState.Idle) {
                    loadNearbyMosques(_uiState.value.mosqueRadiusMeters)
                }
            } else {
                _uiState.update {
                    it.copy(snackbarMessage = ctx.getString(R.string.snack_gps_unavailable))
                }
            }
        }
    }

    fun setThemeOption(option: AppThemeOption) {
        viewModelScope.launch { prefsRepo.setTheme(option) }
    }

    fun setDarkModeOption(option: DarkModeOption) {
        viewModelScope.launch { prefsRepo.setDarkMode(option) }
    }

    fun setLanguageOption(option: AppLanguageOption) {
        viewModelScope.launch { prefsRepo.setLanguage(option) }
    }

    fun setAdzanSound(option: AdzanSoundOption) {
        viewModelScope.launch { prefsRepo.setAdzanSound(option) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prefsRepo.setCalculationMethod(method) }
    }

    fun cyclePrayerNotificationMode(type: PrayerType) {
        val current = _uiState.value.preferences.prayerModes[type] ?: PrayerNotificationMode.ADZAN
        val next = when (current) {
            PrayerNotificationMode.ADZAN -> PrayerNotificationMode.NOTIFICATION
            PrayerNotificationMode.NOTIFICATION -> PrayerNotificationMode.SILENT
            PrayerNotificationMode.SILENT -> PrayerNotificationMode.ADZAN
        }
        viewModelScope.launch {
            prefsRepo.setPrayerMode(type, next)
            val ctx = localizedCtx()
            _uiState.update {
                it.copy(
                    snackbarMessage = ctx.getString(
                        R.string.snack_prayer_mode_fmt,
                        ctx.getString(type.nameResId),
                        ctx.getString(next.labelResId)
                    )
                )
            }
        }
    }

    fun setPrayerNotificationMode(type: PrayerType, mode: PrayerNotificationMode) {
        viewModelScope.launch {
            prefsRepo.setPrayerMode(type, mode)
        }
    }

    fun togglePlayAdzanSound(option: AdzanSoundOption) {
        audioPlayer.togglePlay("adzan_${option.id}", option.rawResId)
    }

    fun togglePlayWorshipChime() {
        audioPlayer.togglePlay("worship_chime", R.raw.ibadah_chime)
    }

    fun stopAudioPreview() {
        audioPlayer.stop()
    }

    fun testAdzanNotification() {
        val prefs = _uiState.value.preferences
        val ctx = localizedCtx()
        val next = _uiState.value.nextPrayer
        val story = ProphetStoriesLocalization.localize(
            ProphetStoriesRepository.getContextualForPrayer(next?.type ?: PrayerType.DZUHUR),
            effectiveLang()
        )
        val soundTitle = ctx.getString(prefs.adzanSound.titleResId)
        NotificationScheduler.showImmediateTestNotification(
            context = ctx,
            title = ctx.getString(R.string.notif_test_adzan_title_fmt, soundTitle),
            body = "${_uiState.value.gpsLocation.locationName} · ${story.prophetName}: ${story.surahReference}",
            sound = prefs.adzanSound
        )
        _uiState.update {
            it.copy(snackbarMessage = ctx.getString(R.string.snack_test_adzan_sent_fmt, soundTitle))
        }
    }

    fun testWorshipNotification() {
        val ctx = localizedCtx()
        NotificationScheduler.showImmediateTestNotification(
            context = ctx,
            title = ctx.getString(R.string.notif_test_worship_title),
            body = ctx.getString(R.string.notif_test_worship_body),
            sound = null
        )
        _uiState.update {
            it.copy(snackbarMessage = ctx.getString(R.string.snack_test_worship_sent))
        }
    }

    // --- Nearby Mosques (Overpass API) ---
    fun loadNearbyMosques(radiusMeters: Int = _uiState.value.mosqueRadiusMeters) {
        viewModelScope.launch {
            val gps = _uiState.value.gpsLocation
            _uiState.update {
                it.copy(
                    mosqueRadiusMeters = radiusMeters,
                    mosquesState = MosquesUiState.Loading
                )
            }
            val result = mosqueRepo.findNearbyMosques(gps.latitude, gps.longitude, radiusMeters)
            result.fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(mosquesState = MosquesUiState.Success(list, radiusMeters))
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            mosquesState = MosquesUiState.Error(
                                err.localizedMessage ?: "Tidak dapat terhubung ke layanan peta masjid."
                            )
                        )
                    }
                }
            )
        }
    }

    fun setMosqueSearchQuery(query: String) {
        _uiState.update { it.copy(mosqueSearchQuery = query) }
    }

    // --- Hijri Calendar & Events ---
    fun prevCalendarMonth() {
        val state = _uiState.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, state.calendarYear)
            set(Calendar.MONTH, state.calendarMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        _uiState.update {
            it.copy(
                calendarYear = cal.get(Calendar.YEAR),
                calendarMonth = cal.get(Calendar.MONTH)
            )
        }
        refreshCalendarGrid()
    }

    fun nextCalendarMonth() {
        val state = _uiState.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, state.calendarYear)
            set(Calendar.MONTH, state.calendarMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, 1)
        }
        _uiState.update {
            it.copy(
                calendarYear = cal.get(Calendar.YEAR),
                calendarMonth = cal.get(Calendar.MONTH)
            )
        }
        refreshCalendarGrid()
    }

    fun jumpCalendarToToday() {
        val now = Calendar.getInstance()
        _uiState.update {
            it.copy(
                calendarYear = now.get(Calendar.YEAR),
                calendarMonth = now.get(Calendar.MONTH)
            )
        }
        refreshCalendarGrid(selectToday = true)
    }

    fun selectCalendarCell(cell: CalendarDayCell) {
        _uiState.update { it.copy(selectedDayCell = cell) }
    }

    private fun refreshCalendarGrid(selectToday: Boolean = false) {
        val state = _uiState.value
        val year = state.calendarYear
        val month = state.calendarMonth
        val today = Calendar.getInstance()
        val firstOfMonth = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        // Sunday = 1 .. Saturday = 7; grid starts on Sunday
        val leadingEmpty = firstOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val startCal = (firstOfMonth.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -leadingEmpty)
        }

        val cells = (0 until 42).map { offset ->
            val c = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            val gYear = c.get(Calendar.YEAR)
            val gMonth = c.get(Calendar.MONTH)
            val gDay = c.get(Calendar.DAY_OF_MONTH)
            val hijri = HijriCalendarEngine.toHijri(c)
            val isToday = gYear == today.get(Calendar.YEAR) &&
                gMonth == today.get(Calendar.MONTH) &&
                gDay == today.get(Calendar.DAY_OF_MONTH)
            val isFriday = c.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val events = IslamicEventsRepository.getEventsForHijriDate(hijri.month, hijri.day)

            CalendarDayCell(
                gregorianYear = gYear,
                gregorianMonth = gMonth,
                gregorianDay = gDay,
                hijriDate = hijri,
                isCurrentMonth = gMonth == month,
                isToday = isToday,
                isFriday = isFriday,
                isAyyamulBidh = HijriCalendarEngine.isAyyamulBidh(hijri),
                isMondayThursday = HijriCalendarEngine.isSunnahMondayThursday(c),
                events = events
            )
        }

        val selected = if (selectToday || state.selectedDayCell == null) {
            cells.firstOrNull { it.isToday } ?: cells.firstOrNull { it.isCurrentMonth }
        } else {
            cells.firstOrNull {
                it.gregorianYear == state.selectedDayCell.gregorianYear &&
                    it.gregorianMonth == state.selectedDayCell.gregorianMonth &&
                    it.gregorianDay == state.selectedDayCell.gregorianDay
            } ?: cells.firstOrNull { it.isCurrentMonth }
        }

        _uiState.update {
            it.copy(calendarCells = cells, selectedDayCell = selected)
        }
    }

    fun toggleEventReminder(eventId: String) {
        viewModelScope.launch {
            prefsRepo.toggleEventReminder(eventId)
        }
    }

    // --- Daily Worship Reminders ---
    fun toggleWorshipEnabled(reminderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.worshipReminders.map {
                if (it.id == reminderId) it.copy(enabled = !it.enabled) else it
            }
            prefsRepo.saveWorshipReminders(updated)
        }
    }

    fun toggleWorshipCompleted(reminderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.worshipReminders.map {
                if (it.id == reminderId) it.copy(completedToday = !it.completedToday) else it
            }
            prefsRepo.saveWorshipReminders(updated)
        }
    }

    fun updateWorshipTime(reminderId: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.worshipReminders.map {
                if (it.id == reminderId) it.copy(hour = hour, minute = minute, enabled = true) else it
            }
            prefsRepo.saveWorshipReminders(updated)
            val ctx = localizedCtx()
            _uiState.update {
                it.copy(snackbarMessage = ctx.getString(R.string.snack_worship_time_fmt, hour, minute))
            }
        }
    }

    fun addCustomWorshipReminder(title: String, description: String, hour: Int, minute: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val ctx = localizedCtx()
            val newItem = DailyWorshipReminder(
                id = "custom_${System.currentTimeMillis()}",
                title = title.trim(),
                description = description.trim().ifBlank { ctx.getString(R.string.worship_subtitle) },
                hour = hour,
                minute = minute,
                enabled = true,
                completedToday = false,
                relatedProphetId = "sulaiman_syukur",
                category = "Custom",
                isCustom = true
            )
            val updated = _uiState.value.worshipReminders + newItem
            prefsRepo.saveWorshipReminders(updated)
            _uiState.update {
                it.copy(snackbarMessage = ctx.getString(R.string.snack_worship_added_fmt, newItem.title))
            }
        }
    }

    fun deleteCustomWorshipReminder(reminderId: String) {
        viewModelScope.launch {
            val updated = _uiState.value.worshipReminders.filterNot { it.id == reminderId && it.isCustom }
            prefsRepo.saveWorshipReminders(updated)
        }
    }

    // --- Prophet Stories ---
    fun setProphetSearchQuery(query: String) {
        _uiState.update { it.copy(prophetSearchQuery = query) }
    }

    fun setProphetFilterTag(tag: ProphetFeatureTag?) {
        _uiState.update { it.copy(prophetFilterTag = tag, showBookmarkedProphetsOnly = false) }
    }

    fun toggleBookmarkedProphetsFilter() {
        _uiState.update {
            it.copy(
                showBookmarkedProphetsOnly = !it.showBookmarkedProphetsOnly,
                prophetFilterTag = null
            )
        }
    }

    fun openProphetStory(prophetId: String) {
        val story = ProphetStoriesRepository.getById(prophetId)
        _uiState.update { it.copy(selectedProphet = story) }
    }

    fun closeProphetStory() {
        _uiState.update { it.copy(selectedProphet = null) }
    }

    fun toggleProphetBookmark(prophetId: String) {
        viewModelScope.launch {
            prefsRepo.toggleProphetBookmark(prophetId)
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // --- Qibla Compass Sensors ---
    fun startCompass() {
        val rotVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotVector != null) {
            sensorManager.registerListener(this, rotVector, SensorManager.SENSOR_DELAY_UI)
            _uiState.update { it.copy(hasCompassSensor = true) }
        } else {
            val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            if (accel != null && mag != null) {
                sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(this, mag, SensorManager.SENSOR_DELAY_UI)
                _uiState.update { it.copy(hasCompassSensor = true) }
            } else {
                _uiState.update { it.copy(hasCompassSensor = false) }
            }
        }
    }

    fun stopCompass() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotMatrix = FloatArray(9)
                val orientation = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                SensorManager.getOrientation(rotMatrix, orientation)
                val azimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                _uiState.update { it.copy(deviceAzimuthDegrees = azimuth) }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravity, 0, 3)
                hasGravity = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                hasGeomagnetic = true
            }
        }

        if (hasGravity && hasGeomagnetic && event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) {
            val r = FloatArray(9)
            val i = FloatArray(9)
            if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                val orientation = FloatArray(3)
                SensorManager.getOrientation(r, orientation)
                val azimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                _uiState.update { it.copy(deviceAzimuthDegrees = azimuth) }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stop()
        stopCompass()
    }
}
