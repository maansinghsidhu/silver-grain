package io.appfactory.silvergrain.ui

import android.content.Intent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.appfactory.silvergrain.AppContainer
import io.appfactory.silvergrain.MainActivity
import io.appfactory.silvergrain.data.ThemeMode
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomScreen
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomTab
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomViewModel
import io.appfactory.silvergrain.ui.screens.logbook.LogbookScreen
import io.appfactory.silvergrain.ui.screens.logbook.LogbookViewModel
import io.appfactory.silvergrain.ui.screens.meter.MeterScreen
import io.appfactory.silvergrain.ui.screens.meter.MeterViewModel
import io.appfactory.silvergrain.ui.screens.settings.SettingsScreen
import io.appfactory.silvergrain.ui.theme.SilverGrainTheme
import kotlinx.coroutines.launch
import java.io.File

private enum class SilverGrainDest(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String,
) {
    METER(MainActivity.ROUTE_METER, "Meter", Icons.Default.Camera, "tab_meter"),
    LOGBOOK(MainActivity.ROUTE_LOGBOOK, "Logbook", Icons.Default.Book, "tab_logbook"),
    DARKROOM(MainActivity.ROUTE_DARKROOM, "Darkroom", Icons.Default.Timer, "tab_darkroom"),
    SETTINGS(MainActivity.ROUTE_SETTINGS, "Settings", Icons.Default.Settings, "tab_settings"),
}

@Composable
fun AppRoot(
    initialRoute: String = MainActivity.ROUTE_METER,
    containerOverride: AppContainer? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = remember(context, containerOverride) { containerOverride ?: AppContainer.getInstance(context) }

    val meterViewModel: MeterViewModel =
        viewModel(
            factory =
                singleFactory {
                    MeterViewModel(
                        appContext = context.applicationContext,
                        repository = container.repository,
                        preferencesRepository = container.preferencesRepository,
                        ambientLightMonitor = container.ambientLightMonitor,
                    )
                },
        )
    val logbookViewModel: LogbookViewModel =
        viewModel(
            factory =
                singleFactory {
                    LogbookViewModel(
                        appContext = context.applicationContext,
                        repository = container.repository,
                        exporter = container.exporter,
                    )
                },
        )
    val darkroomViewModel: DarkroomViewModel =
        viewModel(
            factory = singleFactory { DarkroomViewModel(container.aiAdvisorRepository) },
        )

    val meterState by meterViewModel.uiState.collectAsStateWithLifecycle()
    val logbookState by logbookViewModel.uiState.collectAsStateWithLifecycle()
    val darkroomState by darkroomViewModel.uiState.collectAsStateWithLifecycle()
    val tier by container.entitlementRepository.tier.collectAsStateWithLifecycle()
    val entitlementSource by container.entitlementRepository.source.collectAsStateWithLifecycle()
    val accountState by container.accountAuthRepository.accountState.collectAsStateWithLifecycle()

    val darkTheme =
        when (meterState.preferences.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }

    SilverGrainTheme(
        darkTheme = darkTheme,
        dynamicColor = meterState.preferences.dynamicColor,
    ) {
        SilverGrainShell(
            initialRoute = initialRoute,
            container = container,
            meterViewModel = meterViewModel,
            logbookViewModel = logbookViewModel,
            darkroomViewModel = darkroomViewModel,
            meterState = meterState,
            logbookState = logbookState,
            darkroomState = darkroomState,
            tier = tier,
            entitlementSource = entitlementSource,
            accountState = accountState,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SilverGrainShell(
    initialRoute: String,
    container: AppContainer,
    meterViewModel: MeterViewModel,
    logbookViewModel: LogbookViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: io.appfactory.silvergrain.ui.screens.meter.MeterUiState,
    logbookState: io.appfactory.silvergrain.ui.screens.logbook.LogbookUiState,
    darkroomState: io.appfactory.silvergrain.ui.screens.darkroom.DarkroomUiState,
    tier: AppTier,
    entitlementSource: io.appfactory.silvergrain.platform.EntitlementSource,
    accountState: io.appfactory.silvergrain.platform.AccountState,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    SilverGrainShellEffects(
        initialRoute = initialRoute,
        tier = tier,
        meterStatus = meterState.statusMessage,
        logbookMessage = logbookState.exportMessage,
        exportedFile = logbookState.lastExportedFile,
        navController = navController,
        snackbarHostState = snackbarHostState,
        onClearMeterStatus = meterViewModel::clearStatusMessage,
        onClearLogbookMessage = logbookViewModel::clearExportMessage,
        onResetDarkroomTimer = darkroomViewModel::resetTimer,
    )

    val startDest =
        SilverGrainDest.entries.firstOrNull { it.route == initialRoute }?.route ?: MainActivity.ROUTE_METER

    Scaffold(
        modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { SilverGrainBottomBar(navController = navController) },
    ) { innerPadding ->
        SilverGrainNavHost(
            navController = navController,
            startDest = startDest,
            container = container,
            meterViewModel = meterViewModel,
            logbookViewModel = logbookViewModel,
            darkroomViewModel = darkroomViewModel,
            meterState = meterState,
            logbookState = logbookState,
            darkroomState = darkroomState,
            tier = tier,
            entitlementSource = entitlementSource,
            accountState = accountState,
            onEnableProPreview = {
                scope.launch { container.entitlementRepository.setPreviewTier(AppTier.PRO) }
            },
            onSetProPreview = { enabled ->
                scope.launch {
                    container.entitlementRepository.setPreviewTier(if (enabled) AppTier.PRO else AppTier.FREE)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun SilverGrainShellEffects(
    initialRoute: String,
    tier: AppTier,
    meterStatus: String?,
    logbookMessage: String?,
    exportedFile: File?,
    navController: androidx.navigation.NavHostController,
    snackbarHostState: SnackbarHostState,
    onClearMeterStatus: () -> Unit,
    onClearLogbookMessage: () -> Unit,
    onResetDarkroomTimer: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(meterStatus) {
        meterStatus?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearMeterStatus()
        }
    }
    LaunchedEffect(logbookMessage) {
        logbookMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            exportedFile?.let { file -> shareExportedFile(context, file) }
            onClearLogbookMessage()
        }
    }
    LaunchedEffect(initialRoute) {
        val target = SilverGrainDest.entries.firstOrNull { it.route == initialRoute }?.route
        val current = navController.currentDestination?.route
        if (target != null && current != null && current != target) {
            navController.navigate(target) { launchSingleTop = true }
        }
    }
    LaunchedEffect(tier) {
        if (tier != AppTier.PRO) {
            onResetDarkroomTimer()
        }
    }
}

@Composable
private fun SilverGrainBottomBar(navController: androidx.navigation.NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    NavigationBar {
        SilverGrainDest.entries.forEach { dest ->
            val selected = currentDest?.hierarchy?.any { it.route == dest.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = dest.icon, contentDescription = dest.label) },
                label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(dest.testTag),
            )
        }
    }
}

@Composable
private fun SilverGrainNavHost(
    navController: androidx.navigation.NavHostController,
    startDest: String,
    container: AppContainer,
    meterViewModel: MeterViewModel,
    logbookViewModel: LogbookViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: io.appfactory.silvergrain.ui.screens.meter.MeterUiState,
    logbookState: io.appfactory.silvergrain.ui.screens.logbook.LogbookUiState,
    darkroomState: io.appfactory.silvergrain.ui.screens.darkroom.DarkroomUiState,
    tier: AppTier,
    entitlementSource: io.appfactory.silvergrain.platform.EntitlementSource,
    accountState: io.appfactory.silvergrain.platform.AccountState,
    onEnableProPreview: () -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDest,
        modifier = modifier,
    ) {
        composable(MainActivity.ROUTE_METER) {
            MeterScreen(
                uiState = meterState,
                onStepDial = meterViewModel::stepDial,
                onToggleLockMode = meterViewModel::toggleLockMode,
                onSelectStock = meterViewModel::selectStock,
                onPushPullChange = meterViewModel::setPushPullStops,
                onCompensationChange = meterViewModel::setCompensationEv,
                onFilterSelect = meterViewModel::setFilter,
                onManualEvChange = { ev -> meterViewModel.updateManualEv(ev100 = ev, manual = true) },
                onUseManualEvChange = { manual -> meterViewModel.updateManualEv(manual = manual) },
                onLogFrame = { meterViewModel.logCurrentFrame() },
                onOpenReciprocity = {
                    darkroomViewModel.selectStock(meterState.selectedStock)
                    darkroomViewModel.setMeteredSeconds(meterState.solution.exactShutterSeconds)
                    darkroomViewModel.selectTab(DarkroomTab.RECIPROCITY)
                    navController.navigate(MainActivity.ROUTE_DARKROOM) { launchSingleTop = true }
                },
                onDismissOnboarding = meterViewModel::dismissOnboarding,
            )
        }
        composable(MainActivity.ROUTE_LOGBOOK) {
            LogbookScreen(
                uiState = logbookState,
                tier = tier,
                currentMeterAperture = meterState.solution.aperture,
                currentMeterShutter = meterState.solution.nearestShutterSeconds,
                currentMeterEv100 = meterState.activeEv100,
                onSelectRoll = logbookViewModel::selectRoll,
                onCreateRoll = logbookViewModel::createRoll,
                onLogQuickFrame = logbookViewModel::logQuickFrame,
                onDeleteFrame = logbookViewModel::deleteFrame,
                onArchiveRoll = logbookViewModel::archiveRoll,
                onAddGearBody = logbookViewModel::addGearBody,
                onDeleteGearBody = logbookViewModel::deleteGearBody,
                onExportRoll = logbookViewModel::exportRoll,
                onEnableProPreview = onEnableProPreview,
            )
        }
        composable(MainActivity.ROUTE_DARKROOM) {
            DarkroomRoute(
                navController = navController,
                meterViewModel = meterViewModel,
                darkroomViewModel = darkroomViewModel,
                meterState = meterState,
                darkroomState = darkroomState,
                tier = tier,
                onEnableProPreview = onEnableProPreview,
            )
        }
        composable(MainActivity.ROUTE_SETTINGS) {
            SettingsRoute(
                container = container,
                preferences = meterState.preferences,
                tier = tier,
                entitlementSource = entitlementSource,
                accountState = accountState,
                onSetProPreview = onSetProPreview,
            )
        }
    }
}

@Composable
private fun DarkroomRoute(
    navController: androidx.navigation.NavHostController,
    meterViewModel: MeterViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: io.appfactory.silvergrain.ui.screens.meter.MeterUiState,
    darkroomState: io.appfactory.silvergrain.ui.screens.darkroom.DarkroomUiState,
    tier: AppTier,
    onEnableProPreview: () -> Unit,
) {
    DarkroomScreen(
        uiState = darkroomState,
        tier = tier,
        currentEv100 = meterState.activeEv100,
        onSelectTab = darkroomViewModel::selectTab,
        onSelectStock = darkroomViewModel::selectStock,
        onMeteredSecondsChange = darkroomViewModel::setMeteredSeconds,
        onToggleTimer = darkroomViewModel::toggleTimer,
        onResetTimer = darkroomViewModel::resetTimer,
        onDofFormatChange = { fmt -> darkroomViewModel.updateDof(format = fmt) },
        onDofFocalChange = { mm -> darkroomViewModel.updateDof(focalLengthMm = mm) },
        onDofApertureChange = { f -> darkroomViewModel.updateDof(aperture = f) },
        onDofFocusChange = { m -> darkroomViewModel.updateDof(focusMeters = m) },
        onApplySunny16Ev = { ev ->
            meterViewModel.updateManualEv(ev100 = ev, manual = true)
            navController.navigate(MainActivity.ROUTE_METER) { launchSingleTop = true }
        },
        onAdvisorNotesChange = darkroomViewModel::setAdvisorNotes,
        onRequestAdvice = {
            darkroomViewModel.requestAdvice(
                sceneEv100 = meterState.activeEv100,
                pushPullStops = meterState.pushPullStops,
                filter = meterState.filterPreset,
            )
        },
        onEnableProPreview = onEnableProPreview,
    )
}

@Composable
private fun SettingsRoute(
    container: AppContainer,
    preferences: io.appfactory.silvergrain.data.MeterPreferences,
    tier: AppTier,
    entitlementSource: io.appfactory.silvergrain.platform.EntitlementSource,
    accountState: io.appfactory.silvergrain.platform.AccountState,
    onSetProPreview: (Boolean) -> Unit,
) {
    val scope = rememberCoroutineScope()
    SettingsScreen(
        preferences = preferences,
        tier = tier,
        entitlementSource = entitlementSource,
        accountState = accountState,
        onToggleProPreview = onSetProPreview,
        onCalibrationCChange = { c -> scope.launch { container.preferencesRepository.setCalibrationC(c) } },
        onEvOffsetChange = { off -> scope.launch { container.preferencesRepository.setEvOffset(off) } },
        onThemeModeChange = { m -> scope.launch { container.preferencesRepository.setThemeMode(m) } },
        onDynamicColorChange = { d -> scope.launch { container.preferencesRepository.setDynamicColor(d) } },
        onHapticsChange = { h -> scope.launch { container.preferencesRepository.setHapticsEnabled(h) } },
        onSignIn = { act -> scope.launch { container.accountAuthRepository.signIn(act) } },
        onSignOut = { scope.launch { container.accountAuthRepository.signOut() } },
    )
}

private fun shareExportedFile(
    context: android.content.Context,
    file: File,
) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mime = if (file.extension.equals("pdf", ignoreCase = true)) "application/pdf" else "text/csv"
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser = Intent.createChooser(intent, "Share ${file.name}")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}

private inline fun <reified T : ViewModel> singleFactory(crossinline create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            @Suppress("UNCHECKED_CAST")
            return create() as VM
        }
    }
