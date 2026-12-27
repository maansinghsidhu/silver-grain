package io.appfactory.silvergrain.ui

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.appfactory.silvergrain.AppContainer
import io.appfactory.silvergrain.MainActivity
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.ThemeMode
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthProvider
import io.appfactory.silvergrain.platform.BillingCatalogState
import io.appfactory.silvergrain.platform.BillingPlanOption
import io.appfactory.silvergrain.platform.CloudSyncState
import io.appfactory.silvergrain.platform.DeleteAccountResult
import io.appfactory.silvergrain.ui.screens.auth.AuthScreen
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomScreen
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomTab
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomUiState
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomViewModel
import io.appfactory.silvergrain.ui.screens.logbook.LogbookScreen
import io.appfactory.silvergrain.ui.screens.logbook.LogbookUiState
import io.appfactory.silvergrain.ui.screens.logbook.LogbookViewModel
import io.appfactory.silvergrain.ui.screens.meter.MeterScreen
import io.appfactory.silvergrain.ui.screens.meter.MeterUiState
import io.appfactory.silvergrain.ui.screens.meter.MeterViewModel
import io.appfactory.silvergrain.ui.screens.settings.DeleteAccountStepDialog
import io.appfactory.silvergrain.ui.screens.settings.LegalDocType
import io.appfactory.silvergrain.ui.screens.settings.LegalDocumentDialog
import io.appfactory.silvergrain.ui.screens.settings.LogoutConfirmDialog
import io.appfactory.silvergrain.ui.screens.settings.ReauthBeforeDeleteDialog
import io.appfactory.silvergrain.ui.screens.settings.SettingsScreen
import io.appfactory.silvergrain.ui.screens.subscription.SubscriptionScreen
import io.appfactory.silvergrain.ui.theme.SilverGrainTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class SilverGrainDest(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
) {
    METER(MainActivity.ROUTE_METER, R.string.nav_meter, Icons.Default.Camera, "tab_meter"),
    LOGBOOK(MainActivity.ROUTE_LOGBOOK, R.string.nav_logbook, Icons.Default.Book, "tab_logbook"),
    DARKROOM(MainActivity.ROUTE_DARKROOM, R.string.nav_darkroom, Icons.Default.Timer, "tab_darkroom"),
    SETTINGS(MainActivity.ROUTE_SETTINGS, R.string.nav_settings, Icons.Default.Settings, "tab_settings"),
}

@Composable
fun AppRoot(
    initialRoute: String = MainActivity.ROUTE_METER,
    routeTrigger: Int = 0,
    containerOverride: AppContainer? = null,
    onDarkThemeChanged: (Boolean) -> Unit = {},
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
        viewModel(factory = singleFactory { DarkroomViewModel(container.aiAdvisorRepository) })

    val meterState by meterViewModel.uiState.collectAsStateWithLifecycle()
    val logbookState by logbookViewModel.uiState.collectAsStateWithLifecycle()
    val darkroomState by darkroomViewModel.uiState.collectAsStateWithLifecycle()
    val tier by container.entitlementRepository.tier.collectAsStateWithLifecycle()
    val selectedPlan by container.entitlementRepository.selectedPlan.collectAsStateWithLifecycle()
    val billingCatalog by container.entitlementRepository.billingCatalog.collectAsStateWithLifecycle()
    val accountState by container.accountAuthRepository.accountState.collectAsStateWithLifecycle()
    val syncState by container.cloudSyncRepository.syncState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleScope = rememberCoroutineScope()

    DisposableEffect(lifecycleOwner, container, lifecycleScope) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    lifecycleScope.launch {
                        container.entitlementRepository.refreshEntitlements()
                    }
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val darkTheme =
        when (meterState.preferences.themeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }

    LaunchedEffect(darkTheme) { onDarkThemeChanged(darkTheme) }

    SilverGrainTheme(darkTheme = darkTheme, dynamicColor = meterState.preferences.dynamicColor) {
        SilverGrainShell(
            initialRoute = initialRoute,
            routeTrigger = routeTrigger,
            container = container,
            meterViewModel = meterViewModel,
            logbookViewModel = logbookViewModel,
            darkroomViewModel = darkroomViewModel,
            meterState = meterState,
            logbookState = logbookState,
            darkroomState = darkroomState,
            tier = tier,
            selectedPlan = selectedPlan,
            billingCatalog = billingCatalog,
            accountState = accountState,
            syncState = syncState,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SilverGrainShell(
    initialRoute: String,
    routeTrigger: Int,
    container: AppContainer,
    meterViewModel: MeterViewModel,
    logbookViewModel: LogbookViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: MeterUiState,
    logbookState: LogbookUiState,
    darkroomState: DarkroomUiState,
    tier: AppTier,
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    accountState: AccountState,
    syncState: CloudSyncState,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute !in setOf(MainActivity.ROUTE_AUTH, MainActivity.ROUTE_SUBSCRIPTION)

    SilverGrainShellEffects(
        initialRoute = initialRoute,
        routeTrigger = routeTrigger,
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
        bottomBar = { if (showBottomBar) SilverGrainBottomBar(navController = navController) },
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
            selectedPlan = selectedPlan,
            billingCatalog = billingCatalog,
            accountState = accountState,
            syncState = syncState,
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onSetProPreview = { enabled ->
                scope.launch {
                    container.entitlementRepository.setPreviewTier(if (enabled) AppTier.PRO else AppTier.FREE)
                }
            },
            modifier = if (showBottomBar) Modifier.padding(innerPadding) else Modifier,
        )
    }
}

@Composable
private fun SilverGrainShellEffects(
    initialRoute: String,
    routeTrigger: Int,
    tier: AppTier,
    meterStatus: String?,
    logbookMessage: String?,
    exportedFile: File?,
    navController: NavHostController,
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
    var lastHandledTrigger by rememberSaveable { mutableIntStateOf(routeTrigger) }
    var previousTier by rememberSaveable { mutableStateOf<AppTier?>(null) }

    LaunchedEffect(routeTrigger) {
        if (routeTrigger > lastHandledTrigger) {
            lastHandledTrigger = routeTrigger
            val target = SilverGrainDest.entries.firstOrNull { it.route == initialRoute }?.route
            val current = navController.currentDestination?.route
            if (target != null && current != null && current != target) {
                navController.navigate(target) { launchSingleTop = true }
            }
        }
    }
    LaunchedEffect(tier) {
        val prev = previousTier
        previousTier = tier
        if (prev == AppTier.PRO && tier != AppTier.PRO) {
            onResetDarkroomTimer()
        }
    }
}

@Composable
private fun SilverGrainBottomBar(navController: NavHostController) {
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
                icon = { Icon(imageVector = dest.icon, contentDescription = stringResource(dest.labelRes)) },
                label = {
                    Text(
                        text = stringResource(dest.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
                        maxLines = 2,
                        lineHeight = 13.sp,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag(dest.testTag),
            )
        }
    }
}

@Composable
private fun SilverGrainNavHost(
    navController: NavHostController,
    startDest: String,
    container: AppContainer,
    meterViewModel: MeterViewModel,
    logbookViewModel: LogbookViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: MeterUiState,
    logbookState: LogbookUiState,
    darkroomState: DarkroomUiState,
    tier: AppTier,
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    accountState: AccountState,
    syncState: CloudSyncState,
    onShowMessage: (String) -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var activeLegalDocName by rememberSaveable { mutableStateOf<String?>(null) }

    activeLegalDocName?.let { name ->
        runCatching { LegalDocType.valueOf(name) }.getOrNull()?.let { doc ->
            LegalDocumentDialog(
                docType = doc,
                onShowMessage = onShowMessage,
                onDismiss = { activeLegalDocName = null },
            )
        }
    }

    val openSub = { navController.navigate(MainActivity.ROUTE_SUBSCRIPTION) { launchSingleTop = true } }

    NavHost(navController = navController, startDestination = startDest, modifier = modifier) {
        composable(MainActivity.ROUTE_METER) {
            MeterRoute(navController, meterViewModel, darkroomViewModel, meterState)
        }
        composable(MainActivity.ROUTE_LOGBOOK) {
            LogbookRoute(logbookViewModel, logbookState, meterState, tier, openSub)
        }
        composable(MainActivity.ROUTE_DARKROOM) {
            DarkroomRoute(
                navController,
                meterViewModel,
                darkroomViewModel,
                meterState,
                darkroomState.copy(advisorEngineLabel = container.aiAdvisorRepository.engineLabel),
                tier,
                openSub,
            )
        }
        composable(MainActivity.ROUTE_SETTINGS) {
            SettingsRoute(
                container = container,
                preferences = meterState.preferences,
                tier = tier,
                accountState = accountState,
                syncState = syncState,
                onOpenAuth = { navController.navigate(MainActivity.ROUTE_AUTH) { launchSingleTop = true } },
                onOpenSubscription = openSub,
                onSetProPreview = onSetProPreview,
                onOpenLegalDoc = { doc -> activeLegalDocName = doc.name },
                onShowMessage = onShowMessage,
            )
        }
        composable(MainActivity.ROUTE_AUTH) {
            AuthScreen(
                capabilities = container.accountAuthRepository.capabilities,
                authRepository = container.accountAuthRepository,
                onAuthenticated = { msg ->
                    navController.popBackStack()
                    onShowMessage(msg)
                },
                onContinueOffline = { navController.popBackStack() },
                onShowMessage = onShowMessage,
            )
        }
        composable(MainActivity.ROUTE_SUBSCRIPTION) {
            SubscriptionRoute(
                container = container,
                tier = tier,
                selectedPlan = selectedPlan,
                billingCatalog = billingCatalog,
                scope = scope,
                onSetProPreview = onSetProPreview,
                onOpenLegalDoc = { doc -> activeLegalDocName = doc.name },
                onShowMessage = onShowMessage,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun SubscriptionRoute(
    container: AppContainer,
    tier: AppTier,
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    scope: CoroutineScope,
    onSetProPreview: (Boolean) -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(container) {
        container.entitlementRepository.refreshEntitlements()
    }
    SubscriptionScreen(
        tier = tier,
        isBillingLive = container.entitlementRepository.isBillingLive,
        selectedPlan = selectedPlan,
        billingCatalog = billingCatalog,
        onSelectPlan = { plan ->
            scope.launch { container.entitlementRepository.selectPlan(plan) }
        },
        onActivatePro = { plan, activity ->
            scope.launch {
                container.entitlementRepository
                    .purchaseOrPreviewUpgrade(plan, activity)
                    .onSuccess { resolvedTier ->
                        if (resolvedTier == AppTier.PRO) {
                            val msg =
                                if (container.entitlementRepository.isBillingLive) {
                                    context.getString(
                                        R.string.sub_msg_unlocked_live_format,
                                        context.getString(plan.titleRes),
                                    )
                                } else {
                                    context.getString(R.string.sub_msg_unlocked_preview)
                                }
                            onShowMessage(msg)
                        }
                    }.onFailure { err ->
                        onShowMessage(
                            err.message ?: context.getString(R.string.sub_msg_restored_preview),
                        )
                    }
            }
        },
        onSwitchToFree = {
            onSetProPreview(false)
            onShowMessage(context.getString(R.string.sub_msg_switched_free))
        },
        onRestorePurchases = {
            scope.launch {
                container.entitlementRepository
                    .restorePurchases()
                    .onSuccess {
                        val msgRes =
                            if (container.entitlementRepository.isBillingLive) {
                                R.string.sub_msg_restored_live
                            } else {
                                R.string.sub_msg_restored_preview
                            }
                        onShowMessage(context.getString(msgRes))
                    }.onFailure { err ->
                        onShowMessage(
                            err.message ?: context.getString(R.string.sub_msg_restored_live),
                        )
                    }
            }
        },
        onOpenPrivacyPolicy = { onOpenLegalDoc(LegalDocType.PRIVACY) },
        onOpenTermsOfService = { onOpenLegalDoc(LegalDocType.TERMS) },
        onShowMessage = onShowMessage,
        onBack = onBack,
    )
}

@Composable
private fun MeterRoute(
    navController: NavHostController,
    meterViewModel: MeterViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: MeterUiState,
) {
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

@Composable
private fun LogbookRoute(
    logbookViewModel: LogbookViewModel,
    logbookState: LogbookUiState,
    meterState: MeterUiState,
    tier: AppTier,
    onOpenSubscription: () -> Unit,
) {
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
        onEnableProPreview = onOpenSubscription,
    )
}

@Composable
private fun DarkroomRoute(
    navController: NavHostController,
    meterViewModel: MeterViewModel,
    darkroomViewModel: DarkroomViewModel,
    meterState: MeterUiState,
    darkroomState: DarkroomUiState,
    tier: AppTier,
    onOpenSubscription: () -> Unit,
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
        onEnableProPreview = onOpenSubscription,
    )
}

@Composable
private fun SettingsRoute(
    container: AppContainer,
    preferences: io.appfactory.silvergrain.data.MeterPreferences,
    tier: AppTier,
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    accountState: AccountState,
    syncState: CloudSyncState,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var deleteStep by rememberSaveable { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        SettingsScreen(
            preferences = preferences,
            tier = tier,
            selectedPlan = selectedPlan,
            billingCatalog = billingCatalog,
            accountState = accountState,
            authCapabilities = container.accountAuthRepository.capabilities,
            syncState = syncState,
            onOpenAuth = onOpenAuth,
            onOpenSubscription = onOpenSubscription,
            onSyncNow = {
                val uid = (accountState as? AccountState.SignedIn)?.uid.orEmpty()
                scope.launch {
                    val res = container.cloudSyncRepository.syncNow(uid)
                    res
                        .onSuccess { state ->
                            onShowMessage(state.message ?: context.getString(R.string.settings_cloud_sync_complete))
                        }.onFailure { err ->
                            onShowMessage(err.message ?: context.getString(R.string.settings_cloud_sync_error))
                        }
                }
            },
            onRequestLogout = { showLogoutDialog = true },
            onRequestDeleteAccount = { deleteStep = 1 },
            onToggleProPreview = onSetProPreview,
            onCalibrationCChange = { c -> scope.launch { container.preferencesRepository.setCalibrationC(c) } },
            onEvOffsetChange = { off -> scope.launch { container.preferencesRepository.setEvOffset(off) } },
            onThemeModeChange = { m -> scope.launch { container.preferencesRepository.setThemeMode(m) } },
            onDynamicColorChange = { d -> scope.launch { container.preferencesRepository.setDynamicColor(d) } },
            onHapticsChange = { h -> scope.launch { container.preferencesRepository.setHapticsEnabled(h) } },
            onExportLocalBackup = {
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            try {
                                val (json, _) = container.repository.exportBoundedBackupSnapshot()
                                container.exporter.exportLocalBackupJson(json)
                            } catch (err: CancellationException) {
                                throw err
                            } catch (err: IllegalStateException) {
                                Result.failure(err)
                            }
                        }
                    result
                        .onSuccess { file ->
                            shareExportedFile(context, file)
                            onShowMessage(context.getString(R.string.settings_exported_backup_format, file.name))
                        }.onFailure {
                            onShowMessage(context.getString(R.string.settings_export_backup_error))
                        }
                }
            },
            onClearExportCache = {
                scope.launch {
                    val deleted = withContext(Dispatchers.IO) { container.exporter.clearExportCache() }
                    onShowMessage(context.getString(R.string.settings_cleared_cache_format, deleted))
                }
            },
            onOpenLegalDoc = onOpenLegalDoc,
            onShowMessage = onShowMessage,
        )

        AccountDeletionDialogsHost(
            container = container,
            scope = scope,
            showLogoutDialog = showLogoutDialog,
            deleteStep = deleteStep,
            onDismissLogout = { showLogoutDialog = false },
            onStepChange = { deleteStep = it },
            onShowMessage = onShowMessage,
        )
    }
}

@Composable
private fun AccountDeletionDialogsHost(
    container: AppContainer,
    scope: CoroutineScope,
    showLogoutDialog: Boolean,
    deleteStep: Int,
    onDismissLogout: () -> Unit,
    onStepChange: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var isDeleting by remember { mutableStateOf(false) }
    var reauthProviderName by rememberSaveable { mutableStateOf<String?>(null) }
    var reauthEmail by rememberSaveable { mutableStateOf("") }
    var reauthError by rememberSaveable { mutableStateOf<String?>(null) }

    fun executeDeletion() {
        isDeleting = true
        scope.launch {
            val result =
                container.accountAuthRepository.deleteAccount { uid ->
                    container.cloudSyncRepository.deleteUserCloudData(uid)
                }
            isDeleting = false
            onStepChange(0)
            when (result) {
                DeleteAccountResult.Success -> {
                    container.cloudSyncRepository.resetLocalSyncMetadata()
                    reauthProviderName = null
                    onShowMessage(context.getString(R.string.settings_account_deleted_message))
                }

                is DeleteAccountResult.RequiresRecentLogin -> {
                    reauthProviderName = result.provider.name
                    reauthEmail = result.email
                    reauthError = null
                }

                is DeleteAccountResult.Failure -> onShowMessage(result.message)
            }
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                onDismissLogout()
                scope.launch {
                    container.accountAuthRepository.signOut()
                    container.cloudSyncRepository.resetLocalSyncMetadata()
                    onShowMessage(context.getString(R.string.settings_logged_out_message))
                }
            },
            onDismiss = onDismissLogout,
        )
    }

    if (deleteStep in 1..2) {
        DeleteAccountStepDialog(
            step = deleteStep,
            isBusy = isDeleting,
            onNextStep = { onStepChange(2) },
            onConfirmDelete = { executeDeletion() },
            onShowMessage = onShowMessage,
            onDismiss = { onStepChange(0) },
        )
    }

    ReauthHostDialog(
        container = container,
        scope = scope,
        reauthProviderName = reauthProviderName,
        reauthEmail = reauthEmail,
        isDeleting = isDeleting,
        reauthError = reauthError,
        onSetBusy = { isDeleting = it },
        onSetError = { reauthError = it },
        onRetryDeletion = { executeDeletion() },
        onDismiss = {
            reauthProviderName = null
            reauthError = null
        },
    )
}

@Composable
private fun ReauthHostDialog(
    container: AppContainer,
    scope: CoroutineScope,
    reauthProviderName: String?,
    reauthEmail: String,
    isDeleting: Boolean,
    reauthError: String?,
    onSetBusy: (Boolean) -> Unit,
    onSetError: (String?) -> Unit,
    onRetryDeletion: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val providerName = reauthProviderName ?: return
    val provider = runCatching { AuthProvider.valueOf(providerName) }.getOrDefault(AuthProvider.EMAIL_FIREBASE)
    ReauthBeforeDeleteDialog(
        provider = provider,
        email = reauthEmail,
        isBusy = isDeleting,
        errorMessage = reauthError,
        onReauthGoogle = {
            onSetBusy(true)
            onSetError(null)
            scope.launch {
                val res = container.accountAuthRepository.reauthenticateWithGoogle(context)
                if (res.isSuccess) {
                    onRetryDeletion()
                } else {
                    onSetBusy(false)
                    onSetError(
                        res.exceptionOrNull()?.message
                            ?: context.getString(R.string.settings_reauth_google_failed),
                    )
                }
            }
        },
        onReauthPassword = { password ->
            onSetBusy(true)
            onSetError(null)
            scope.launch {
                val res = container.accountAuthRepository.reauthenticateWithEmail(password)
                if (res.isSuccess) {
                    onRetryDeletion()
                } else {
                    onSetBusy(false)
                    onSetError(
                        res.exceptionOrNull()?.message ?: context.getString(R.string.settings_reauth_password_failed),
                    )
                }
            }
        },
        onDismiss = onDismiss,
    )
}

private fun shareExportedFile(
    context: Context,
    file: File,
) {
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mime =
            when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                "json" -> "application/json"
                else -> "text/csv"
            }
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser = Intent.createChooser(intent, context.getString(R.string.share_file_chooser_format, file.name))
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
