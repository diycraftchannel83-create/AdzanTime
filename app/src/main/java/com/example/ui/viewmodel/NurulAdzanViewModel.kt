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
import com.example.data.content.QuranCatalog
import com.example.data.content.RuqyahCatalog
import com.example.data.content.RuqyahCategory
import com.example.data.content.RuqyahEntry
import com.example.data.location.LocationTracker
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.MosqueRepository
import com.example.data.remote.OfflineNotAvailableException
import com.example.data.remote.QuranRepository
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
import com.example.domain.model.QuranAyah
import com.example.domain.model.QuranBookmark
import com.example.domain.model.QuranDownloadProgress
import com.example.domain.model.QuranFontOption
import com.example.domain.model.QuranLastRead
import com.example.domain.model.QuranOfflineStats
import com.example.domain.model.QuranReaderMode
import com.example.domain.model.QuranReciter
import com.example.domain.model.UserPreferences
import com.example.notifications.AdzanAudioPlayer
import com.example.notifications.NotificationScheduler
import com.example.notifications.QuranAudioErrorType
import com.example.notifications.QuranAudioPlayer
import com.example.notifications.QuranAudioState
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

sealed interface QuranContentUiState {
    data object Idle : QuranContentUiState
    data object Loading : QuranContentUiState
    data class Success(
        val mode: QuranReaderMode,
        val targetNumber: Int,
        val headerTitle: String,
        val headerArabic: String,
        val subtitle: String,
        val ayahs: List<QuranAyah>,
        val translationEditionLabel: String,
        val scrollToAyahNumber: Int? = null
    ) : QuranContentUiState
    data class Error(
        val message: String,
        val isOfflineMissing: Boolean = false
    ) : QuranContentUiState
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
    val snackbarMessage: String? = null,
    val quranIndexTab: Int = 0,
    val quranSearchQuery: String = "",
    val quranReaderMode: QuranReaderMode = QuranReaderMode.SURAH,
    val quranActiveTargetNumber: Int = 1,
    val quranContentState: QuranContentUiState = QuranContentUiState.Idle,
    val quranBookmarks: List<QuranBookmark> = emptyList(),
    val quranLastRead: QuranLastRead? = null,
    val quranAudioState: QuranAudioState = QuranAudioState(),
    val quranOfflineStats: QuranOfflineStats = QuranOfflineStats(),
    val quranDownloadProgress: QuranDownloadProgress = QuranDownloadProgress(),
    val ruqyahSelectedCategory: RuqyahCategory? = null,
    val ruqyahVersesMap: Map<String, List<QuranAyah>> = emptyMap(),
    val ruqyahVersesLoading: Boolean = false,
    val ruqyahAudioQueue: List<Int> = emptyList(),
    val ruqyahActiveEntryId: String? = null,
    val ruqyahIsLooping: Boolean = false,
    val ruqyahCachedAudioCount: Int = 0,
    val ruqyahTotalAudioCount: Int = RuqyahCatalog.allGlobalAyahNumbers.distinct().size
)

class NurulAdzanViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val appContext = application.applicationContext
    private val prefsRepo = UserPreferencesRepository(appContext)
    private val locationTracker = LocationTracker(appContext)
    private val mosqueRepo = MosqueRepository()
    private val quranRepo = QuranRepository(appContext)
    private val audioPlayer = AdzanAudioPlayer(appContext)
    private val quranAudioPlayer = QuranAudioPlayer(quranRepo)
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var locationJob: Job? = null
    private var quranLoadJob: Job? = null
    private var quranDownloadJob: Job? = null
    private var ruqyahLoadJob: Job? = null
    private var isRefreshingLocation: Boolean = false
    private var lastGeocodedLat: Double = Double.NaN
    private var lastGeocodedLon: Double = Double.NaN
    private var lastGeocodedLang: String = ""
    private var lastMosqueFetchLat: Double = Double.NaN
    private var lastMosqueFetchLon: Double = Double.NaN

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
        viewModelScope.launch {
            AdzanAudioPlayer.prefetchSound(appContext, AdzanSoundOption.FAJR)
            AdzanAudioPlayer.prefetchSound(appContext, AdzanSoundOption.MESIR)
        }
    }

    private fun observePreferencesAndReminders() {
        viewModelScope.launch {
            combine(
                prefsRepo.preferencesFlow,
                prefsRepo.worshipRemindersFlow,
                prefsRepo.quranBookmarksFlow,
                prefsRepo.quranLastReadFlow
            ) { prefs, reminders, bookmarks, lastRead ->
                listOf(prefs, reminders, bookmarks, lastRead)
            }.collectLatest { tuple ->
                @Suppress("UNCHECKED_CAST")
                val prefs = tuple[0] as UserPreferences
                @Suppress("UNCHECKED_CAST")
                val reminders = tuple[1] as List<DailyWorshipReminder>
                @Suppress("UNCHECKED_CAST")
                val bookmarks = tuple[2] as List<QuranBookmark>
                val lastRead = tuple[3] as QuranLastRead?

                val currentGps = _uiState.value.gpsLocation
                val effectiveLat = if (currentGps.isLiveGps) currentGps.latitude else prefs.savedLatitude
                val effectiveLon = if (currentGps.isLiveGps) currentGps.longitude else prefs.savedLongitude
                val effectiveName = when {
                    currentGps.isLiveGps && currentGps.locationName.isNotBlank() -> currentGps.locationName
                    prefs.hasSavedLocation && prefs.savedLocationName.isNotBlank() -> prefs.savedLocationName
                    else -> LocalizationHelper.createLocalizedContext(appContext, prefs.languageOption)
                        .getString(R.string.gps_default_location)
                }

                val updatedGps = currentGps.copy(
                    latitude = effectiveLat,
                    longitude = effectiveLon,
                    locationName = effectiveName,
                    permissionGranted = locationTracker.hasLocationPermission(),
                    finePermissionGranted = locationTracker.hasFineLocationPermission(),
                    isDeviceLocationEnabled = locationTracker.isDeviceLocationEnabled()
                )

                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        gpsLocation = updatedGps,
                        worshipReminders = reminders,
                        quranBookmarks = bookmarks,
                        quranLastRead = lastRead,
                        upcomingEvents = IslamicEventsRepository.getUpcomingEvents(prefs.eventReminderIds),
                        qiblaBearingDegrees = QiblaCalculator.calculateQiblaBearing(effectiveLat, effectiveLon),
                        distanceToKaabaKm = QiblaCalculator.calculateDistanceToKaabaKm(effectiveLat, effectiveLon)
                    )
                }
                recalculatePrayerSchedule()
                refreshQuranOfflineStats(
                    langOpt = prefs.languageOption,
                    reciter = prefs.quranReciter
                )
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
        quranAudioPlayer.onAyahCompleted = { completedGlobal ->
            val currentState = _uiState.value
            val ruqyahQueue = currentState.ruqyahAudioQueue
            if (ruqyahQueue.isNotEmpty()) {
                val idx = ruqyahQueue.indexOf(completedGlobal)
                val nextGlobal = when {
                    idx >= 0 && idx + 1 < ruqyahQueue.size -> ruqyahQueue[idx + 1]
                    idx >= 0 && currentState.ruqyahIsLooping -> ruqyahQueue.firstOrNull()
                    else -> null
                }
                if (nextGlobal != null) {
                    val nextEntryId = RuqyahCatalog.findEntryByGlobalAyah(nextGlobal)?.id
                    _uiState.update { it.copy(ruqyahActiveEntryId = nextEntryId) }
                    val prefs = currentState.preferences
                    quranAudioPlayer.playFreshAyah(
                        globalAyahNumber = nextGlobal,
                        reciter = prefs.quranReciter,
                        offlineOnly = prefs.quranOfflineMode
                    )
                } else {
                    _uiState.update {
                        it.copy(ruqyahAudioQueue = emptyList(), ruqyahActiveEntryId = null)
                    }
                }
            } else {
                val content = currentState.quranContentState
                if (content is QuranContentUiState.Success) {
                    val idx = content.ayahs.indexOfFirst { it.globalNumber == completedGlobal }
                    val nextAyah = if (idx >= 0) content.ayahs.getOrNull(idx + 1) else null
                    if (nextAyah != null) {
                        val prefs = currentState.preferences
                        quranAudioPlayer.playFreshAyah(
                            globalAyahNumber = nextAyah.globalNumber,
                            reciter = prefs.quranReciter,
                            offlineOnly = prefs.quranOfflineMode
                        )
                    }
                }
            }
        }
        quranAudioPlayer.onAyahCached = {
            refreshQuranOfflineStats()
            refreshRuqyahCachedCount()
        }
        viewModelScope.launch {
            quranAudioPlayer.state.collect { qState ->
                _uiState.update { it.copy(quranAudioState = qState) }
                if (qState.errorType != null) {
                    val ctx = localizedCtx()
                    val msg = when (qState.errorType) {
                        QuranAudioErrorType.OFFLINE_AUDIO_MISSING ->
                            ctx.getString(R.string.quran_offline_missing_audio, qState.reciter.shortName)
                        QuranAudioErrorType.PLAYBACK_FAILED ->
                            ctx.getString(R.string.quran_error_title)
                    }
                    _uiState.update { it.copy(snackbarMessage = msg) }
                    quranAudioPlayer.clearError()
                }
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
                gpsLocation = it.gpsLocation.copy(
                    permissionGranted = locationGranted,
                    finePermissionGranted = locationTracker.hasFineLocationPermission(),
                    isDeviceLocationEnabled = locationTracker.isDeviceLocationEnabled()
                )
            )
        }
        if (locationGranted) {
            startRealtimeLocationTracking()
            refreshLocationNow(silent = true)
        }
    }

    fun startRealtimeLocationTracking() {
        if (!locationTracker.hasLocationPermission()) return
        locationJob?.cancel()
        locationJob = viewModelScope.launch {
            val prefs = _uiState.value.preferences
            val fallbackLabel = if (prefs.hasSavedLocation) {
                prefs.savedLocationName
            } else {
                localizedCtx().getString(R.string.gps_default_location)
            }
            locationTracker.observeRealtimeLocation(
                fallbackLat = prefs.savedLatitude,
                fallbackLon = prefs.savedLongitude,
                fallbackName = fallbackLabel
            ).collect { gps ->
                val langTag = effectiveLang()
                val currentGpsName = _uiState.value.gpsLocation.locationName
                val distFromLastGeocode = if (lastGeocodedLat.isNaN()) {
                    Double.MAX_VALUE
                } else {
                    QiblaCalculator.calculateDistanceMeters(
                        lastGeocodedLat,
                        lastGeocodedLon,
                        gps.latitude,
                        gps.longitude
                    )
                }
                val distFromSaved = QiblaCalculator.calculateDistanceMeters(
                    prefs.savedLatitude,
                    prefs.savedLongitude,
                    gps.latitude,
                    gps.longitude
                )

                val needsGeocode = gps.isLiveGps && (
                    lastGeocodedLat.isNaN() ||
                        distFromLastGeocode > 150.0 ||
                        lastGeocodedLang != langTag ||
                        !prefs.hasSavedLocation
                    )
                val resolvedName = if (needsGeocode) {
                    val name = locationTracker.reverseGeocode(gps.latitude, gps.longitude, langTag)
                    lastGeocodedLat = gps.latitude
                    lastGeocodedLon = gps.longitude
                    lastGeocodedLang = langTag
                    prefsRepo.saveLocation(gps.latitude, gps.longitude, name)
                    name
                } else if (distFromSaved < 1_500.0 && currentGpsName.isNotBlank()) {
                    currentGpsName
                } else {
                    "%.4f, %.4f".format(Locale.US, gps.latitude, gps.longitude)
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
                        savedLocationName = resolvedName,
                        hasSavedLocation = true
                    ),
                    _uiState.value.worshipReminders
                )

                if (gps.isLiveGps && _uiState.value.mosquesState is MosquesUiState.Success) {
                    val movedSinceMosques = if (lastMosqueFetchLat.isNaN()) {
                        Double.MAX_VALUE
                    } else {
                        QiblaCalculator.calculateDistanceMeters(
                            lastMosqueFetchLat,
                            lastMosqueFetchLon,
                            gps.latitude,
                            gps.longitude
                        )
                    }
                    if (movedSinceMosques > 300.0) {
                        loadNearbyMosques(_uiState.value.mosqueRadiusMeters)
                    }
                }
            }
        }
    }

    fun refreshLocationNow(silent: Boolean = false) {
        if (isRefreshingLocation) return
        viewModelScope.launch {
            isRefreshingLocation = true
            try {
                val ctx = localizedCtx()
                if (!locationTracker.hasLocationPermission()) {
                    if (!silent) {
                        _uiState.update {
                            it.copy(snackbarMessage = ctx.getString(R.string.snack_enable_gps))
                        }
                    }
                    return@launch
                }
                val deviceEnabled = locationTracker.isDeviceLocationEnabled()
                if (!deviceEnabled) {
                    _uiState.update {
                        it.copy(
                            gpsLocation = it.gpsLocation.copy(
                                isDeviceLocationEnabled = false,
                                isLiveGps = false,
                                isTracking = false,
                                statusMessage = ctx.getString(R.string.gps_settings_disabled)
                            ),
                            snackbarMessage = if (silent) it.snackbarMessage else ctx.getString(R.string.gps_settings_disabled)
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        gpsLocation = it.gpsLocation.copy(
                            isDeviceLocationEnabled = true,
                            finePermissionGranted = locationTracker.hasFineLocationPermission(),
                            statusMessage = ctx.getString(R.string.gps_updating)
                        )
                    )
                }

                val loc = locationTracker.fetchCurrentLocation()
                if (loc != null) {
                    val langTag = effectiveLang()
                    val placeName = locationTracker.reverseGeocode(loc.latitude, loc.longitude, langTag)
                    lastGeocodedLat = loc.latitude
                    lastGeocodedLon = loc.longitude
                    lastGeocodedLang = langTag
                    prefsRepo.saveLocation(loc.latitude, loc.longitude, placeName)
                    _uiState.update { state ->
                        state.copy(
                            gpsLocation = GpsLocationState(
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                locationName = placeName,
                                accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else null,
                                isLiveGps = true,
                                isTracking = true,
                                lastUpdatedEpochMs = System.currentTimeMillis(),
                                permissionGranted = true,
                                finePermissionGranted = locationTracker.hasFineLocationPermission(),
                                isDeviceLocationEnabled = true,
                                statusMessage = ctx.getString(
                                    R.string.gps_updated_fmt,
                                    if (loc.hasAccuracy()) loc.accuracy.toInt() else 0
                                )
                            ),
                            qiblaBearingDegrees = QiblaCalculator.calculateQiblaBearing(loc.latitude, loc.longitude),
                            distanceToKaabaKm = QiblaCalculator.calculateDistanceToKaabaKm(loc.latitude, loc.longitude),
                            snackbarMessage = if (silent) state.snackbarMessage else ctx.getString(R.string.snack_loc_updated_fmt, placeName)
                        )
                    }
                    recalculatePrayerSchedule()
                } else if (!silent) {
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.snack_gps_unavailable))
                    }
                }
            } catch (_: Exception) {
                if (!silent) {
                    val ctx = localizedCtx()
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.snack_gps_unavailable))
                    }
                }
            } finally {
                isRefreshingLocation = false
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
        viewModelScope.launch {
            prefsRepo.setLanguage(option)
            // Re-geocode in the newly chosen language if we have live GPS coordinates
            val gps = _uiState.value.gpsLocation
            if (gps.isLiveGps) {
                val langTag = LocalizationHelper.effectiveLanguageTag(
                    LocalizationHelper.createLocalizedContext(appContext, option),
                    option
                )
                val localizedPlace = locationTracker.reverseGeocode(gps.latitude, gps.longitude, langTag)
                lastGeocodedLang = langTag
                prefsRepo.saveLocation(gps.latitude, gps.longitude, localizedPlace)
                _uiState.update { state ->
                    state.copy(gpsLocation = state.gpsLocation.copy(locationName = localizedPlace))
                }
            }
            if (_uiState.value.quranContentState !is QuranContentUiState.Idle) {
                loadQuranContent(
                    mode = _uiState.value.quranReaderMode,
                    targetNumber = _uiState.value.quranActiveTargetNumber,
                    scrollToAyah = null,
                    overrideLangOption = option
                )
            }
        }
    }

    fun setAdzanSound(option: AdzanSoundOption) {
        viewModelScope.launch {
            prefsRepo.setAdzanSound(option)
            if (option.remoteUrl != null) {
                AdzanAudioPlayer.prefetchSound(appContext, option)
            }
        }
    }

    fun setNonSubuhAdzanSound(option: AdzanSoundOption) {
        viewModelScope.launch {
            prefsRepo.setNonSubuhAdzanSound(option)
            if (option.remoteUrl != null) {
                AdzanAudioPlayer.prefetchSound(appContext, option)
            }
        }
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

    fun togglePlayAdzanSound(option: AdzanSoundOption, keyPrefix: String = "subuh") {
        audioPlayer.togglePlaySound(option, keyPrefix)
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
        val targetType = next?.type ?: PrayerType.DZUHUR
        val sound = prefs.soundForPrayer(targetType)
        val story = ProphetStoriesLocalization.localize(
            ProphetStoriesRepository.getContextualForPrayer(targetType),
            effectiveLang()
        )
        val soundTitle = ctx.getString(sound.titleResId)
        NotificationScheduler.showImmediateTestNotification(
            context = ctx,
            title = ctx.getString(R.string.notif_test_adzan_title_fmt, soundTitle),
            body = "${_uiState.value.gpsLocation.locationName} · ${story.prophetName}: ${story.surahReference}",
            sound = sound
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
            lastMosqueFetchLat = gps.latitude
            lastMosqueFetchLon = gps.longitude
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
                                err.localizedMessage ?: localizedCtx().getString(R.string.mosques_error_title)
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

    // --- Al-Qur'an 30 Juz ---
    fun setQuranIndexTab(tab: Int) {
        _uiState.update { it.copy(quranIndexTab = tab) }
    }

    fun setQuranSearchQuery(query: String) {
        _uiState.update { it.copy(quranSearchQuery = query) }
    }

    fun openQuranSurah(surahNumber: Int, scrollToAyah: Int? = null) {
        val clamped = surahNumber.coerceIn(1, 114)
        loadQuranContent(QuranReaderMode.SURAH, clamped, scrollToAyah)
    }

    fun openQuranJuz(juzNumber: Int, scrollToAyah: Int? = null) {
        val clamped = juzNumber.coerceIn(1, 30)
        loadQuranContent(QuranReaderMode.JUZ, clamped, scrollToAyah)
    }

    fun reloadCurrentQuran() {
        val s = _uiState.value
        loadQuranContent(s.quranReaderMode, s.quranActiveTargetNumber, null)
    }

    private fun loadQuranContent(
        mode: QuranReaderMode,
        targetNumber: Int,
        scrollToAyah: Int?,
        overrideLangOption: AppLanguageOption? = null
    ) {
        quranAudioPlayer.stop()
        quranLoadJob?.cancel()
        _uiState.update {
            it.copy(
                quranReaderMode = mode,
                quranActiveTargetNumber = targetNumber,
                quranContentState = QuranContentUiState.Loading
            )
        }
        quranLoadJob = viewModelScope.launch {
            val langOpt = overrideLangOption ?: _uiState.value.preferences.languageOption
            val ctx = LocalizationHelper.createLocalizedContext(appContext, langOpt)
            val langTag = LocalizationHelper.effectiveLanguageTag(ctx, langOpt)
            val offlineOnly = _uiState.value.preferences.quranOfflineMode

            val result = if (mode == QuranReaderMode.SURAH) {
                quranRepo.getSurahAyahs(targetNumber, langTag, offlineOnly = offlineOnly)
            } else {
                quranRepo.getJuzAyahs(targetNumber, langTag, offlineOnly = offlineOnly)
            }

            result.fold(
                onSuccess = { ayahs ->
                    val (title, arabic, subtitle) = if (mode == QuranReaderMode.SURAH) {
                        val info = QuranCatalog.getSurah(targetNumber)
                        val placeLabel = if (info.isMakkiyah) {
                            ctx.getString(R.string.quran_makkiyah)
                        } else {
                            ctx.getString(R.string.quran_madaniyah)
                        }
                        Triple(
                            "${info.number}. ${info.latinName}",
                            info.arabicName,
                            "$placeLabel · ${ctx.getString(R.string.quran_ayahs_fmt, info.versesCount)} · ${ctx.getString(R.string.quran_juz_fmt, info.startJuz)}"
                        )
                    } else {
                        val juz = QuranCatalog.getJuz(targetNumber)
                        val startS = QuranCatalog.getSurah(juz.startSurah).latinName
                        val endS = QuranCatalog.getSurah(juz.endSurah).latinName
                        Triple(
                            ctx.getString(R.string.quran_juz_title_fmt, juz.number),
                            juz.arabicName,
                            "$startS ${juz.startSurah}:${juz.startAyah} – $endS ${juz.endSurah}:${juz.endAyah}"
                        )
                    }

                    val firstAyah = ayahs.firstOrNull()
                    if (firstAyah != null) {
                        prefsRepo.saveQuranLastRead(
                            QuranLastRead(
                                mode = mode,
                                targetNumber = targetNumber,
                                surahNumber = firstAyah.surahNumber,
                                ayahNumber = scrollToAyah ?: firstAyah.numberInSurah,
                                label = if (mode == QuranReaderMode.SURAH) {
                                    "${QuranCatalog.getSurah(targetNumber).latinName} · Ayah ${scrollToAyah ?: firstAyah.numberInSurah}"
                                } else {
                                    "Juz $targetNumber · ${firstAyah.surahLatinName}"
                                }
                            )
                        )
                    }

                    _uiState.update {
                        it.copy(
                            quranContentState = QuranContentUiState.Success(
                                mode = mode,
                                targetNumber = targetNumber,
                                headerTitle = title,
                                headerArabic = arabic,
                                subtitle = subtitle,
                                ayahs = ayahs,
                                translationEditionLabel = quranRepo.editionDisplayLabel(langTag),
                                scrollToAyahNumber = scrollToAyah
                            )
                        )
                    }
                    refreshQuranOfflineStats(langOpt)
                },
                onFailure = { err ->
                    val isOfflineMissing = err is OfflineNotAvailableException
                    _uiState.update {
                        it.copy(
                            quranContentState = QuranContentUiState.Error(
                                message = if (isOfflineMissing) {
                                    ctx.getString(R.string.quran_offline_missing_text)
                                } else {
                                    err.localizedMessage ?: ctx.getString(R.string.quran_error_title)
                                },
                                isOfflineMissing = isOfflineMissing
                            )
                        )
                    }
                }
            )
        }
    }

    fun markQuranLastRead(ayah: QuranAyah) {
        viewModelScope.launch {
            val state = _uiState.value
            prefsRepo.saveQuranLastRead(
                QuranLastRead(
                    mode = state.quranReaderMode,
                    targetNumber = state.quranActiveTargetNumber,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    label = "${ayah.surahLatinName} (${ayah.surahNumber}:${ayah.numberInSurah})"
                )
            )
        }
    }

    fun toggleQuranBookmark(ayah: QuranAyah) {
        viewModelScope.launch {
            val ctx = localizedCtx()
            val added = prefsRepo.toggleQuranBookmark(
                QuranBookmark(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    surahLatinName = ayah.surahLatinName,
                    juz = ayah.juz,
                    arabicSnippet = ayah.arabicText.take(90),
                    translationSnippet = ayah.translationText.take(120)
                )
            )
            _uiState.update {
                it.copy(
                    snackbarMessage = ctx.getString(
                        if (added) R.string.quran_bookmark_added else R.string.quran_bookmark_removed
                    )
                )
            }
        }
    }

    fun setQuranFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setQuranFontSize(sizeSp) }
    }

    fun setQuranFontOption(option: QuranFontOption) {
        viewModelScope.launch { prefsRepo.setQuranFontOption(option) }
    }

    fun setQuranShowTransliteration(show: Boolean) {
        viewModelScope.launch { prefsRepo.setQuranShowTransliteration(show) }
    }

    fun setQuranShowTranslation(show: Boolean) {
        viewModelScope.launch { prefsRepo.setQuranShowTranslation(show) }
    }

    fun setQuranOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setQuranOfflineMode(enabled)
            if (_uiState.value.quranContentState is QuranContentUiState.Error) {
                reloadCurrentQuran()
            }
        }
    }

    fun setQuranReciter(reciter: QuranReciter) {
        viewModelScope.launch {
            val activeAyah = _uiState.value.quranAudioState.activeGlobalAyah
            val wasPlaying = _uiState.value.quranAudioState.isPlaying
            quranAudioPlayer.stop()
            prefsRepo.setQuranReciter(reciter)
            refreshQuranOfflineStats(reciter = reciter)
            refreshRuqyahCachedCount(reciter = reciter)
            if (activeAyah != null && wasPlaying) {
                quranAudioPlayer.playOrToggleAyah(
                    globalAyahNumber = activeAyah,
                    reciter = reciter,
                    offlineOnly = _uiState.value.preferences.quranOfflineMode
                )
            }
        }
    }

    fun refreshQuranOfflineStats(
        langOpt: AppLanguageOption = _uiState.value.preferences.languageOption,
        reciter: QuranReciter = _uiState.value.preferences.quranReciter
    ) {
        viewModelScope.launch {
            val ctx = LocalizationHelper.createLocalizedContext(appContext, langOpt)
            val langTag = LocalizationHelper.effectiveLanguageTag(ctx, langOpt)
            val stats = quranRepo.getOfflineStats(langTag, reciter)
            val (ruqyahCached, ruqyahTotal) = quranRepo.countCachedRuqyahAudio(reciter)
            _uiState.update {
                it.copy(
                    quranOfflineStats = stats,
                    ruqyahCachedAudioCount = ruqyahCached,
                    ruqyahTotalAudioCount = ruqyahTotal
                )
            }
        }
    }

    private fun refreshRuqyahCachedCount(
        reciter: QuranReciter = _uiState.value.preferences.quranReciter
    ) {
        viewModelScope.launch {
            val (cached, total) = quranRepo.countCachedRuqyahAudio(reciter)
            _uiState.update {
                it.copy(ruqyahCachedAudioCount = cached, ruqyahTotalAudioCount = total)
            }
        }
    }

    fun downloadAllQuranTextOffline() {
        if (quranDownloadJob?.isActive == true) return
        val langOpt = _uiState.value.preferences.languageOption
        val ctx = LocalizationHelper.createLocalizedContext(appContext, langOpt)
        val langTag = LocalizationHelper.effectiveLanguageTag(ctx, langOpt)
        val label = ctx.getString(R.string.quran_download_30juz_text)

        quranDownloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    quranDownloadProgress = QuranDownloadProgress(
                        isDownloading = true,
                        taskLabel = label,
                        completed = 0,
                        total = 114
                    )
                )
            }
            val result = quranRepo.downloadFullQuranOffline(langTag) { done, total ->
                _uiState.update {
                    it.copy(
                        quranDownloadProgress = QuranDownloadProgress(
                            isDownloading = true,
                            taskLabel = label,
                            completed = done,
                            total = total
                        )
                    )
                }
            }
            _uiState.update { it.copy(quranDownloadProgress = QuranDownloadProgress()) }
            refreshQuranOfflineStats(langOpt)
            result.fold(
                onSuccess = { count ->
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.quran_download_done, count))
                    }
                    if (_uiState.value.quranContentState is QuranContentUiState.Error) {
                        reloadCurrentQuran()
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: ctx.getString(R.string.quran_error_title))
                    }
                }
            )
        }
    }

    fun downloadSurahAudioOffline(surahNumber: Int) {
        if (quranDownloadJob?.isActive == true) return
        val reciter = _uiState.value.preferences.quranReciter
        val surahName = QuranCatalog.getSurah(surahNumber).latinName
        val ctx = localizedCtx()
        val label = "$surahName · ${reciter.shortName}"

        quranDownloadJob = viewModelScope.launch {
            val totalAyahs = QuranCatalog.getSurah(surahNumber).versesCount
            _uiState.update {
                it.copy(
                    quranDownloadProgress = QuranDownloadProgress(
                        isDownloading = true,
                        taskLabel = label,
                        completed = 0,
                        total = totalAyahs
                    )
                )
            }
            val result = quranRepo.downloadSurahAudio(surahNumber, reciter) { done, total ->
                _uiState.update {
                    it.copy(
                        quranDownloadProgress = QuranDownloadProgress(
                            isDownloading = true,
                            taskLabel = label,
                            completed = done,
                            total = total
                        )
                    )
                }
            }
            _uiState.update { it.copy(quranDownloadProgress = QuranDownloadProgress()) }
            refreshQuranOfflineStats(reciter = reciter)
            result.fold(
                onSuccess = { count ->
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.quran_download_done, count))
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: ctx.getString(R.string.quran_error_title))
                    }
                }
            )
        }
    }

    fun downloadAllQuranAudioOffline() {
        if (quranDownloadJob?.isActive == true) return
        val reciter = _uiState.value.preferences.quranReciter
        val ctx = localizedCtx()
        val label = "${ctx.getString(R.string.quran_download_all_audio)} · ${reciter.shortName}"

        quranDownloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    quranDownloadProgress = QuranDownloadProgress(
                        isDownloading = true,
                        taskLabel = label,
                        completed = 0,
                        total = 6236
                    )
                )
            }
            val result = quranRepo.downloadFullQuranAudio(reciter) { done, total ->
                _uiState.update {
                    it.copy(
                        quranDownloadProgress = QuranDownloadProgress(
                            isDownloading = true,
                            taskLabel = label,
                            completed = done,
                            total = total
                        )
                    )
                }
            }
            _uiState.update { it.copy(quranDownloadProgress = QuranDownloadProgress()) }
            refreshQuranOfflineStats(reciter = reciter)
            result.fold(
                onSuccess = { count ->
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.quran_download_done, count))
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: ctx.getString(R.string.quran_error_title))
                    }
                }
            )
        }
    }

    fun cancelQuranDownload() {
        quranDownloadJob?.cancel()
        quranDownloadJob = null
        _uiState.update { it.copy(quranDownloadProgress = QuranDownloadProgress()) }
        refreshQuranOfflineStats()
    }

    fun playOrToggleQuranAyah(ayah: QuranAyah) {
        val prefs = _uiState.value.preferences
        _uiState.update { it.copy(ruqyahAudioQueue = emptyList(), ruqyahActiveEntryId = null) }
        quranAudioPlayer.playOrToggleAyah(
            globalAyahNumber = ayah.globalNumber,
            reciter = prefs.quranReciter,
            offlineOnly = prefs.quranOfflineMode
        )
        markQuranLastRead(ayah)
    }

    fun playNextQuranAyah() {
        val content = _uiState.value.quranContentState as? QuranContentUiState.Success ?: return
        val active = _uiState.value.quranAudioState.activeGlobalAyah ?: return
        val idx = content.ayahs.indexOfFirst { it.globalNumber == active }
        val next = if (idx >= 0) content.ayahs.getOrNull(idx + 1) else null
        if (next != null) {
            val prefs = _uiState.value.preferences
            quranAudioPlayer.playOrToggleAyah(
                globalAyahNumber = next.globalNumber,
                reciter = prefs.quranReciter,
                offlineOnly = prefs.quranOfflineMode
            )
        } else {
            quranAudioPlayer.stop()
        }
    }

    fun playPrevQuranAyah() {
        val content = _uiState.value.quranContentState as? QuranContentUiState.Success ?: return
        val active = _uiState.value.quranAudioState.activeGlobalAyah ?: return
        val idx = content.ayahs.indexOfFirst { it.globalNumber == active }
        val prev = if (idx > 0) content.ayahs.getOrNull(idx - 1) else null
        if (prev != null) {
            val prefs = _uiState.value.preferences
            quranAudioPlayer.playOrToggleAyah(
                globalAyahNumber = prev.globalNumber,
                reciter = prefs.quranReciter,
                offlineOnly = prefs.quranOfflineMode
            )
        }
    }

    fun stopQuranAudio() {
        quranAudioPlayer.stop()
        _uiState.update { it.copy(ruqyahAudioQueue = emptyList(), ruqyahActiveEntryId = null) }
    }

    // --- Ayat-Ayat Ruqyah ---
    fun loadRuqyahVerses(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.ruqyahVersesMap.size == RuqyahCatalog.allEntries.size &&
            _uiState.value.ruqyahVersesMap.values.all { it.isNotEmpty() }
        ) {
            refreshRuqyahCachedCount()
            return
        }
        ruqyahLoadJob?.cancel()
        ruqyahLoadJob = viewModelScope.launch {
            _uiState.update { it.copy(ruqyahVersesLoading = true) }
            val prefs = _uiState.value.preferences
            val ctx = LocalizationHelper.createLocalizedContext(appContext, prefs.languageOption)
            val langTag = LocalizationHelper.effectiveLanguageTag(ctx, prefs.languageOption)
            val map = quranRepo.getRuqyahVersesMap(
                entries = RuqyahCatalog.allEntries,
                langTag = langTag,
                offlineOnly = prefs.quranOfflineMode
            )
            val (cached, total) = quranRepo.countCachedRuqyahAudio(prefs.quranReciter)
            _uiState.update {
                it.copy(
                    ruqyahVersesMap = map,
                    ruqyahVersesLoading = false,
                    ruqyahCachedAudioCount = cached,
                    ruqyahTotalAudioCount = total
                )
            }
        }
    }

    fun selectRuqyahCategory(category: RuqyahCategory?) {
        _uiState.update { it.copy(ruqyahSelectedCategory = category) }
    }

    fun playRuqyahAll() {
        startRuqyahQueue(RuqyahCatalog.allGlobalAyahNumbers)
    }

    fun playRuqyahCategory(category: RuqyahCategory) {
        startRuqyahQueue(RuqyahCatalog.globalAyahNumbersForCategory(category))
    }

    fun playRuqyahEntry(entry: RuqyahEntry) {
        val state = _uiState.value
        val activeGlobal = state.quranAudioState.activeGlobalAyah
        if (state.ruqyahActiveEntryId == entry.id &&
            activeGlobal != null &&
            activeGlobal in entry.globalAyahNumbers
        ) {
            quranAudioPlayer.playOrToggleAyah(
                globalAyahNumber = activeGlobal,
                reciter = state.preferences.quranReciter,
                offlineOnly = state.preferences.quranOfflineMode
            )
            return
        }
        startRuqyahQueue(entry.globalAyahNumbers, initialEntryId = entry.id)
    }

    fun playRuqyahAyah(entry: RuqyahEntry, globalAyahNumber: Int) {
        val state = _uiState.value
        val activeGlobal = state.quranAudioState.activeGlobalAyah
        if (activeGlobal == globalAyahNumber && state.ruqyahAudioQueue.isNotEmpty()) {
            quranAudioPlayer.playOrToggleAyah(
                globalAyahNumber = globalAyahNumber,
                reciter = state.preferences.quranReciter,
                offlineOnly = state.preferences.quranOfflineMode
            )
            return
        }
        val queue = entry.globalAyahNumbers
        val startIdx = queue.indexOf(globalAyahNumber).coerceAtLeast(0)
        startRuqyahQueue(
            queue = queue.drop(startIdx),
            initialEntryId = entry.id
        )
    }

    private fun startRuqyahQueue(
        queue: List<Int>,
        initialEntryId: String? = null
    ) {
        val firstGlobal = queue.firstOrNull() ?: return
        val prefs = _uiState.value.preferences
        val resolvedEntryId = initialEntryId ?: RuqyahCatalog.findEntryByGlobalAyah(firstGlobal)?.id
        _uiState.update {
            it.copy(
                ruqyahAudioQueue = queue,
                ruqyahActiveEntryId = resolvedEntryId
            )
        }
        quranAudioPlayer.playFreshAyah(
            globalAyahNumber = firstGlobal,
            reciter = prefs.quranReciter,
            offlineOnly = prefs.quranOfflineMode
        )
    }

    fun toggleRuqyahPauseOrResume() {
        val state = _uiState.value
        val active = state.quranAudioState.activeGlobalAyah ?: return
        quranAudioPlayer.playOrToggleAyah(
            globalAyahNumber = active,
            reciter = state.preferences.quranReciter,
            offlineOnly = state.preferences.quranOfflineMode
        )
    }

    fun playNextRuqyahAyah() {
        val state = _uiState.value
        val queue = state.ruqyahAudioQueue
        val active = state.quranAudioState.activeGlobalAyah ?: return
        val idx = queue.indexOf(active)
        val next = when {
            idx >= 0 && idx + 1 < queue.size -> queue[idx + 1]
            idx >= 0 && state.ruqyahIsLooping -> queue.firstOrNull()
            else -> null
        }
        if (next != null) {
            val nextEntryId = RuqyahCatalog.findEntryByGlobalAyah(next)?.id
            _uiState.update { it.copy(ruqyahActiveEntryId = nextEntryId) }
            quranAudioPlayer.playFreshAyah(
                globalAyahNumber = next,
                reciter = state.preferences.quranReciter,
                offlineOnly = state.preferences.quranOfflineMode
            )
        } else {
            stopQuranAudio()
        }
    }

    fun playPrevRuqyahAyah() {
        val state = _uiState.value
        val queue = state.ruqyahAudioQueue
        val active = state.quranAudioState.activeGlobalAyah ?: return
        val idx = queue.indexOf(active)
        val prev = when {
            idx > 0 -> queue[idx - 1]
            idx == 0 && state.ruqyahIsLooping -> queue.lastOrNull()
            else -> null
        }
        if (prev != null) {
            val prevEntryId = RuqyahCatalog.findEntryByGlobalAyah(prev)?.id
            _uiState.update { it.copy(ruqyahActiveEntryId = prevEntryId) }
            quranAudioPlayer.playFreshAyah(
                globalAyahNumber = prev,
                reciter = state.preferences.quranReciter,
                offlineOnly = state.preferences.quranOfflineMode
            )
        }
    }

    fun toggleRuqyahLoop() {
        val nextLoop = !_uiState.value.ruqyahIsLooping
        if (nextLoop) {
            // Repeat All always plays the complete Ruqyah sequence from its first ayah.
            _uiState.update { it.copy(ruqyahIsLooping = true) }
            startRuqyahQueue(RuqyahCatalog.allGlobalAyahNumbers)
        } else {
            _uiState.update { it.copy(ruqyahIsLooping = false) }
        }
    }

    fun downloadAllRuqyahOffline() {
        if (quranDownloadJob?.isActive == true) return
        val prefs = _uiState.value.preferences
        val ctx = LocalizationHelper.createLocalizedContext(appContext, prefs.languageOption)
        val langTag = LocalizationHelper.effectiveLanguageTag(ctx, prefs.languageOption)
        val reciter = prefs.quranReciter
        val label = "${ctx.getString(R.string.ruqyah_title)} · ${reciter.shortName}"
        val totalUnits = RuqyahCatalog.distinctSurahNumbers.size + RuqyahCatalog.allGlobalAyahNumbers.distinct().size

        quranDownloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    quranDownloadProgress = QuranDownloadProgress(
                        isDownloading = true,
                        taskLabel = label,
                        completed = 0,
                        total = totalUnits
                    )
                )
            }
            val result = quranRepo.downloadAllRuqyahOffline(langTag, reciter) { done, total ->
                _uiState.update {
                    it.copy(
                        quranDownloadProgress = QuranDownloadProgress(
                            isDownloading = true,
                            taskLabel = label,
                            completed = done,
                            total = total
                        )
                    )
                }
            }
            _uiState.update { it.copy(quranDownloadProgress = QuranDownloadProgress()) }
            refreshQuranOfflineStats(prefs.languageOption, reciter)
            loadRuqyahVerses(forceRefresh = true)
            result.fold(
                onSuccess = { count ->
                    _uiState.update {
                        it.copy(snackbarMessage = ctx.getString(R.string.quran_download_done, count))
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: ctx.getString(R.string.quran_error_title))
                    }
                }
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onCleared() {
        super.onCleared()
        quranDownloadJob?.cancel()
        ruqyahLoadJob?.cancel()
        audioPlayer.stop()
        quranAudioPlayer.destroy()
        stopCompass()
    }
}
