package com.example

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Mosque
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MosquesScreen
import com.example.ui.screens.ProphetsScreen
import com.example.ui.screens.WorshipScreen
import com.example.ui.theme.NurulAdzanTheme
import com.example.ui.viewmodel.NurulAdzanViewModel

object Routes {
    const val JADWAL = "jadwal_screen"
    const val MASJID = "masjid_screen"
    const val KALENDER = "kalender_screen"
    const val IBADAH = "ibadah_screen"
    const val KISAH_NABI = "kisah_nabi_screen"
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

    val exactAlarmPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshNotificationSchedules()
    }

    val canScheduleExactAlarms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (baseContext.getSystemService(android.content.Context.ALARM_SERVICE) as AlarmManager)
            .canScheduleExactAlarms()
    } else {
        true
    }

    LaunchedEffect(Unit) {
        checkPermissionsAndSync()
        val locMissing = ContextCompat.checkSelfPermission(
            baseContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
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
                route = Routes.MASJID,
                labelResId = R.string.nav_mosques,
                selectedIcon = Icons.Filled.Mosque,
                unselectedIcon = Icons.Outlined.Mosque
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
                route = Routes.KISAH_NABI,
                labelResId = R.string.nav_prophets,
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
            )
        )
    }

    CompositionLocalProvider(LocalContext provides localizedContext) {
        NurulAdzanTheme(
            themeOption = state.preferences.themeOption,
            darkModeOption = state.preferences.darkModeOption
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
                if (route == Routes.MASJID || route == Routes.KALENDER) {
                    appInstance?.interstitialAdManager?.trackActionAndShowIfReady(activity) {
                        performNavigate()
                    } ?: performNavigate()
                } else {
                    performNavigate()
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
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
                        if (useRail) {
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
                                        onCyclePrayerMode = { viewModel.cyclePrayerNotificationMode(it) },
                                        onOpenProphetStory = { viewModel.openProphetStory(it) }
                                    )
                                }
                                composable(Routes.MASJID) {
                                    MosquesScreen(
                                        state = state,
                                        onLoadMosques = { viewModel.loadNearbyMosques(it) },
                                        onSearchQueryChange = { viewModel.setMosqueSearchQuery(it) },
                                        onRefreshGps = { viewModel.refreshLocationNow() },
                                        onOpenProphetStory = { viewModel.openProphetStory(it) }
                                    )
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
                                        onOpenProphetStory = { viewModel.openProphetStory(it) }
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
                        canScheduleExactAlarms = canScheduleExactAlarms,
                        onSelectTheme = { viewModel.setThemeOption(it) },
                        onSelectDarkMode = { viewModel.setDarkModeOption(it) },
                        onSelectLanguage = { viewModel.setLanguageOption(it) },
                        onSelectAdzanSound = { viewModel.setAdzanSound(it) },
                        onTogglePreviewSound = { viewModel.togglePlayAdzanSound(it) },
                        onSelectCalcMethod = { viewModel.setCalculationMethod(it) },
                        onTestAdzanNotification = { viewModel.testAdzanNotification() },
                        onRequestPermissions = { permissionLauncher.launch(requiredPermissions) },
                        onRequestExactAlarmPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = android.net.Uri.parse("package:${baseContext.packageName}")
                                }
                                exactAlarmPermissionLauncher.launch(intent)
                            }
                        },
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
