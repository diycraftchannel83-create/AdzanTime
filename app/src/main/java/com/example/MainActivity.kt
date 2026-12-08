package com.example

import android.Manifest
import android.app.Activity
import android.content.res.Configuration
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ProphetDetailDialog
import com.example.ui.components.QiblaCompassDialog
import com.example.ui.components.SettingsSheet
import com.example.ui.i18n.rememberLocalizedContext
import com.example.ui.screens.CalendarEventsScreen
import com.example.ui.screens.DzikirRatibScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProphetsScreen
import com.example.ui.screens.QuranIndexScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.RuqyahScreen
import com.example.ui.screens.ShadaqahInfakScreen
import com.example.ui.screens.RatibHaddadScreen
import com.example.ui.screens.WorshipScreen
import com.example.ui.theme.NurulAdzanTheme
import com.example.ui.viewmodel.NurulAdzanViewModel

object Routes {
    const val JADWAL = "jadwal_screen"
    const val KALENDER = "kalender_screen"
    const val IBADAH = "ibadah_screen"
    const val SHADAQAH_INFAK = "shadaqah_infak_screen"
    const val KISAH_NABI = "kisah_nabi_screen"
    const val QURAN_INDEX = "quran_index_screen"
    const val QURAN_READER = "quran_reader_screen"
    const val RUQYAH = "ruqyah_screen"
    const val DZIKIR_RATIB = "dzikir_ratib_screen"
    const val RATIB_HADDAD = "ratib_haddad_screen"
}

private data class NavDestinationItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdzanTimeApp(activity = this)
        }
    }
}

@Composable
fun AdzanTimeApp(
    activity: Activity? = null,
    viewModel: NurulAdzanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val baseContext = LocalContext.current
    val localizedContext = rememberLocalizedContext(baseContext, state.preferences.languageOption)
    val appInstance = baseContext.applicationContext as? AdzanTimeApplication
    val snackbarHostState = remember { SnackbarHostState() }

    var showQiblaDialog by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val requiredPermissions = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    fun checkPermissionsAndSync() {
        val locGranted = ContextCompat.checkSelfPermission(
            baseContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            baseContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                baseContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        viewModel.onPermissionsUpdated(locGranted, notifGranted)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        checkPermissionsAndSync()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        checkPermissionsAndSync()
    }

    LaunchedEffect(Unit) {
        checkPermissionsAndSync()
        val locMissing = ContextCompat.checkSelfPermission(
            baseContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
        val notifMissing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                baseContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (locMissing || notifMissing) {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val destinations = remember {
        listOf(
            NavDestinationItem(
                route = Routes.JADWAL,
                labelResId = R.string.nav_schedule,
                selectedIcon = Icons.Filled.AccessTimeFilled,
                unselectedIcon = Icons.Outlined.AccessTime
            ),
            NavDestinationItem(
                route = Routes.QURAN_INDEX,
                labelResId = R.string.nav_quran,
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
            ),
            NavDestinationItem(
                route = Routes.KALENDER,
                labelResId = R.string.nav_calendar,
                selectedIcon = Icons.Filled.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth
            ),
            NavDestinationItem(
                route = Routes.IBADAH,
                labelResId = R.string.nav_worship,
                selectedIcon = Icons.Filled.CheckCircle,
                unselectedIcon = Icons.Outlined.CheckCircle
            ),
            NavDestinationItem(
                route = Routes.DZIKIR_RATIB,
                labelResId = R.string.nav_dzikir_ratib,
                selectedIcon = Icons.Filled.Spa,
                unselectedIcon = Icons.Filled.Spa
            ),
            NavDestinationItem(
                route = Routes.KISAH_NABI,
                labelResId = R.string.nav_prophets,
                selectedIcon = Icons.Filled.AutoStories,
                unselectedIcon = Icons.Outlined.AutoStories
            )
        )
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration
    ) {
        NurulAdzanTheme(
            themeOption = state.preferences.themeOption,
            darkModeOption = state.preferences.darkModeOption,
            quranFontOption = state.preferences.quranFontOption
        ) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: Routes.JADWAL

            fun navigateTo(route: String) {
                val performNavigate = {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                if (route == Routes.KALENDER) {
                    appInstance?.interstitialAdManager?.trackActionAndShowIfReady(activity) {
                        performNavigate()
                    } ?: performNavigate()
                } else {
                    performNavigate()
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val showTopNav = currentRoute != Routes.QURAN_READER &&
                    currentRoute != Routes.RUQYAH && currentRoute != Routes.RATIB_HADDAD
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (showTopNav && !useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.navigationBarsPadding()
                            ) {
                                destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelResId)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showTopNav && useRail) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelResId)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        modifier = Modifier.testTag("rail_${dest.route}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.JADWAL
                            ) {
                                composable(Routes.JADWAL) {
                                    HomeScreen(
                                        state = state,
                                        onRefreshGps = { viewModel.refreshLocationNow() },
                                        onRequestLocationPermission = { permissionLauncher.launch(requiredPermissions) },
                                        onOpenQibla = { showQiblaDialog = true },
                                        onOpenSettings = { showSettingsSheet = true },
                                        onOpenQuran = { navigateTo(Routes.QURAN_INDEX) },
                                        onOpenRuqyah = { navController.navigate(Routes.RUQYAH) },
                                        onOpenDonation = { navController.navigate(Routes.SHADAQAH_INFAK) },
                                        onCyclePrayerMode = { viewModel.cyclePrayerNotificationMode(it) },
                                        onOpenProphetStory = { viewModel.openProphetStory(it) }
                                    )
                                }
                                composable(Routes.SHADAQAH_INFAK) {
                                    ShadaqahInfakScreen(onBack = { navController.popBackStack() })
                                }
                                composable(Routes.KALENDER) {
                                    CalendarEventsScreen(
                                        state = state,
                                        onPrevMonth = { viewModel.prevCalendarMonth() },
                                        onNextMonth = { viewModel.nextCalendarMonth() },
                                        onJumpToToday = { viewModel.jumpCalendarToToday() },
                                        onSelectCell = { viewModel.selectCalendarCell(it) },
                                        onToggleEventReminder = { viewModel.toggleEventReminder(it) },
                                        onOpenProphetStory = { viewModel.openProphetStory(it) }
                                    )
                                }
                                composable(Routes.IBADAH) {
                                    WorshipScreen(
                                        state = state,
                                        onToggleEnabled = { viewModel.toggleWorshipEnabled(it) },
                                        onToggleCompleted = { viewModel.toggleWorshipCompleted(it) },
                                        onUpdateTime = { id, h, m -> viewModel.updateWorshipTime(id, h, m) },
                                        onAddCustomReminder = { title, desc, h, m ->
                                            viewModel.addCustomWorshipReminder(title, desc, h, m)
                                        },
                                        onDeleteCustomReminder = { viewModel.deleteCustomWorshipReminder(it) },
                                        onTogglePreviewWorshipChime = { viewModel.togglePlayWorshipChime() },
                                        onTestWorshipNotification = { viewModel.testWorshipNotification() },
                                        onOpenProphetStory = { viewModel.openProphetStory(it) },
                                        onOpenQuran = { navigateTo(Routes.QURAN_INDEX) }
                                    )
                                }
                                composable(Routes.KISAH_NABI) {
                                    ProphetsScreen(
                                        state = state,
                                        onSearchQueryChange = { viewModel.setProphetSearchQuery(it) },
                                        onSelectTag = { viewModel.setProphetFilterTag(it) },
                                        onToggleBookmarkedOnly = { viewModel.toggleBookmarkedProphetsFilter() },
                                        onToggleBookmark = { viewModel.toggleProphetBookmark(it) },
                                        onOpenStory = { viewModel.openProphetStory(it) }
                                    )
                                }
                                composable(Routes.QURAN_INDEX) {
                                    QuranIndexScreen(
                                        state = state,
                                        onSelectTab = { viewModel.setQuranIndexTab(it) },
                                        onSearchQueryChange = { viewModel.setQuranSearchQuery(it) },
                                        onOpenSurah = { surahNum, ayahNum ->
                                            viewModel.openQuranSurah(surahNum, ayahNum)
                                            navController.navigate(Routes.QURAN_READER)
                                        },
                                        onOpenJuz = { juzNum, ayahNum ->
                                            viewModel.openQuranJuz(juzNum, ayahNum)
                                            navController.navigate(Routes.QURAN_READER)
                                        },
                                        onOpenRuqyah = { navController.navigate(Routes.RUQYAH) },
                                        onToggleOfflineMode = { viewModel.setQuranOfflineMode(it) },
                                        onSelectReciter = { viewModel.setQuranReciter(it) },
                                        onDownloadAllTextOffline = { viewModel.downloadAllQuranTextOffline() },
                                        onDownloadAllAudioOffline = { viewModel.downloadAllQuranAudioOffline() },
                                        onCancelDownload = { viewModel.cancelQuranDownload() },
                                        showBackButton = false,
                                        onBack = { navigateTo(Routes.JADWAL) }
                                    )
                                }
                                composable(Routes.DZIKIR_RATIB) {
                                    DzikirRatibScreen(
                                        onOpenRatib = { navController.navigate(Routes.RATIB_HADDAD) }
                                    )
                                }
                                composable(Routes.RATIB_HADDAD) {
                                    RatibHaddadScreen(onBack = { navController.popBackStack() })
                                }
                                composable(Routes.RUQYAH) {
                                    RuqyahScreen(
                                        state = state,
                                        onLoadVerses = { viewModel.loadRuqyahVerses() },
                                        onSelectCategory = { viewModel.selectRuqyahCategory(it) },
                                        onSelectReciter = { viewModel.setQuranReciter(it) },
                                        onPlayAll = { viewModel.playRuqyahAll() },
                                        onPlayCategory = { viewModel.playRuqyahCategory(it) },
                                        onPlayEntry = { viewModel.playRuqyahEntry(it) },
                                        onPlayAyah = { entry, globalAyah -> viewModel.playRuqyahAyah(entry, globalAyah) },
                                        onTogglePauseOrResume = { viewModel.toggleRuqyahPauseOrResume() },
                                        onPlayPrev = { viewModel.playPrevRuqyahAyah() },
                                        onPlayNext = { viewModel.playNextRuqyahAyah() },
                                        onToggleLoop = { viewModel.toggleRuqyahLoop() },
                                        onStopAudio = { viewModel.stopQuranAudio() },
                                        onDownloadAllOffline = { viewModel.downloadAllRuqyahOffline() },
                                        onCancelDownload = { viewModel.cancelQuranDownload() },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Routes.QURAN_READER) {
                                    QuranReaderScreen(
                                        state = state,
                                        onRetry = { viewModel.reloadCurrentQuran() },
                                        onOpenSurah = { viewModel.openQuranSurah(it) },
                                        onOpenJuz = { viewModel.openQuranJuz(it) },
                                        onToggleBookmark = { viewModel.toggleQuranBookmark(it) },
                                        onPlayOrToggleAyah = { viewModel.playOrToggleQuranAyah(it) },
                                        onPlayPrevAyah = { viewModel.playPrevQuranAyah() },
                                        onPlayNextAyah = { viewModel.playNextQuranAyah() },
                                        onStopAudio = { viewModel.stopQuranAudio() },
                                        onFontSizeChange = { viewModel.setQuranFontSize(it) },
                                        onSelectQuranFont = { viewModel.setQuranFontOption(it) },
                                        onToggleTransliteration = { viewModel.setQuranShowTransliteration(it) },
                                        onToggleTranslation = { viewModel.setQuranShowTranslation(it) },
                                        onToggleOfflineMode = { viewModel.setQuranOfflineMode(it) },
                                        onSelectReciter = { viewModel.setQuranReciter(it) },
                                        onDownloadAllTextOffline = { viewModel.downloadAllQuranTextOffline() },
                                        onDownloadSurahAudioOffline = { viewModel.downloadSurahAudioOffline(it) },
                                        onCancelDownload = { viewModel.cancelQuranDownload() },
                                        onBack = {
                                            appInstance?.interstitialAdManager?.trackActionAndShowIfReady(activity) {
                                                navController.popBackStack()
                                            } ?: navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (showQiblaDialog) {
                    QiblaCompassDialog(
                        qiblaBearingDegrees = state.qiblaBearingDegrees,
                        distanceToKaabaKm = state.distanceToKaabaKm,
                        deviceAzimuthDegrees = state.deviceAzimuthDegrees,
                        hasCompassSensor = state.hasCompassSensor,
                        locationName = state.gpsLocation.locationName,
                        onStartCompass = { viewModel.startCompass() },
                        onStopCompass = { viewModel.stopCompass() },
                        onDismiss = {
                            showQiblaDialog = false
                            appInstance?.interstitialAdManager?.trackActionAndShowIfReady(activity)
                        }
                    )
                }

                if (showSettingsSheet) {
                    SettingsSheet(
                        preferences = state.preferences,
                        playingAudioId = state.playingAudioId,
                        hasLocationPermission = state.gpsLocation.permissionGranted,
                        hasNotificationPermission = state.hasNotificationPermission,
                        canScheduleExactAlarms = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                            baseContext.getSystemService(AlarmManager::class.java).canScheduleExactAlarms(),
                        onRequestExactAlarmPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                baseContext.startActivity(
                                    Intent(
                                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        Uri.parse("package:${baseContext.packageName}")
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                        onSelectTheme = { viewModel.setThemeOption(it) },
                        onSelectDarkMode = { viewModel.setDarkModeOption(it) },
                        onSelectLanguage = { viewModel.setLanguageOption(it) },
                        onSelectAdzanSound = { viewModel.setAdzanSound(it) },
                        onSelectNonSubuhAdzanSound = { viewModel.setNonSubuhAdzanSound(it) },
                        onTogglePreviewSound = { sound, prefix -> viewModel.togglePlayAdzanSound(sound, prefix) },
                        onSelectQuranFont = { viewModel.setQuranFontOption(it) },
                        onSelectCalcMethod = { viewModel.setCalculationMethod(it) },
                        onTestAdzanNotification = { viewModel.testAdzanNotification() },
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                        onDismiss = {
                            viewModel.stopAudioPreview()
                            showSettingsSheet = false
                        }
                    )
                }

                state.selectedProphet?.let { story ->
                    ProphetDetailDialog(
                        story = story,
                        languageOption = state.preferences.languageOption,
                        isBookmarked = story.id in state.preferences.bookmarkedProphetIds,
                        onToggleBookmark = { viewModel.toggleProphetBookmark(story.id) },
                        onDismiss = {
                            viewModel.closeProphetStory()
                            appInstance?.interstitialAdManager?.trackActionAndShowIfReady(activity)
                        }
                    )
                }
            }
        }
    }
}
