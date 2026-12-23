package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.core.network.ApiResult
import com.example.domain.model.SettingsFocusField
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.VitaraSplashScreen
import com.example.ui.detail.BlockDetailScreen
import com.example.ui.detail.BlockDetailViewModel
import com.example.ui.history.HistoryScreen
import com.example.ui.history.HistoryViewModel
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.onboarding.OnboardingViewModel
import com.example.ui.preview.VitaraPreviewShell
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.setup.MissingSecretsScreen
import com.example.ui.today.TodayScreen
import com.example.ui.today.TodayViewModel
import kotlinx.coroutines.delay

@Composable
fun VitaraApp(container: AppContainer) {
    val config = container.appConfig
    val reduceMotion by container.vitaraRepository.reduceMotionOverride.collectAsStateWithLifecycle(initialValue = false)

    // Cold-start splash screen state with replay support from Brand Tokens / Advisor
    var splashTrigger by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(splashTrigger) {
        showSplash = true
        delay(if (reduceMotion) 650L else 1050L)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!config.isConfigured) {
            var unconfiguredRoute by remember { mutableStateOf("auth") }
            when (unconfiguredRoute) {
                "setup" -> {
                    androidx.activity.compose.BackHandler { unconfiguredRoute = "auth" }
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { outerPadding ->
                        MissingSecretsScreen(
                            config = config,
                            onExplorePreview = { unconfiguredRoute = "preview" },
                            modifier = Modifier.padding(outerPadding),
                        )
                    }
                }
                "preview" -> {
                    androidx.activity.compose.BackHandler { unconfiguredRoute = "auth" }
                    VitaraPreviewShell(
                        onOpenSetup = { unconfiguredRoute = "setup" },
                        onReplaySplash = { splashTrigger += 1 },
                    )
                }
                else -> {
                    val authVm: AuthViewModel = viewModel(
                        factory = AuthViewModel.Factory(container.vitaraRepository)
                    )
                    val authState by authVm.uiState.collectAsStateWithLifecycle()
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { outerPadding ->
                        AuthScreen(
                            uiState = authState,
                            onModeChange = authVm::onModeChange,
                            onEmailChange = authVm::onEmailChange,
                            onPasswordChange = authVm::onPasswordChange,
                            onSubmit = authVm::onSubmit,
                            googleWebClientId = config.normalizedGoogleWebClientId,
                            onGoogleSignInStarted = authVm::onGoogleSignInStarted,
                            onGoogleSignInCancelled = authVm::onGoogleSignInCancelled,
                            onGoogleSignInFailed = authVm::onGoogleSignInFailed,
                            onGoogleIdTokenReceived = authVm::onGoogleIdTokenReceived,
                            isBackendConfigured = false,
                            onOpenSetup = { unconfiguredRoute = "setup" },
                            onExplorePreview = { unconfiguredRoute = "preview" },
                            modifier = Modifier.padding(outerPadding),
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { outerPadding ->
                val session by container.vitaraRepository.session.collectAsStateWithLifecycle(initialValue = null)
                val cachedProfile by container.vitaraRepository.cachedProfile.collectAsStateWithLifecycle(initialValue = null)

                if (session == null) {
                    val authVm: AuthViewModel = viewModel(
                        factory = AuthViewModel.Factory(container.vitaraRepository)
                    )
                    val authState by authVm.uiState.collectAsStateWithLifecycle()
                    AuthScreen(
                        uiState = authState,
                        onModeChange = authVm::onModeChange,
                        onEmailChange = authVm::onEmailChange,
                        onPasswordChange = authVm::onPasswordChange,
                        onSubmit = authVm::onSubmit,
                        googleWebClientId = config.normalizedGoogleWebClientId,
                        onGoogleSignInStarted = authVm::onGoogleSignInStarted,
                        onGoogleSignInCancelled = authVm::onGoogleSignInCancelled,
                        onGoogleSignInFailed = authVm::onGoogleSignInFailed,
                        onGoogleIdTokenReceived = authVm::onGoogleIdTokenReceived,
                        modifier = Modifier.padding(outerPadding),
                    )
                    return@Scaffold
                }

                var profileChecked by remember(session?.userId) { mutableStateOf(false) }
                var forceMain by remember(session?.userId) { mutableStateOf(false) }

                LaunchedEffect(session?.userId) {
                    val res = container.vitaraRepository.fetchProfile()
                    if (res is ApiResult.Unauthorized) {
                        container.vitaraRepository.signOut()
                    }
                    profileChecked = true
                }

                if (!profileChecked && cachedProfile == null) {
                    CalmLoadingState(
                        message = "Loading your profile…",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(outerPadding),
                    )
                    return@Scaffold
                }

                if (cachedProfile == null && !forceMain) {
                    val onboardingVm: OnboardingViewModel = viewModel(
                        factory = OnboardingViewModel.Factory(
                            repository = container.vitaraRepository,
                            locationHelper = container.deviceLocationHelper,
                            validateProfile = container.validateProfileUseCase,
                        )
                    )
                    val onboardingState by onboardingVm.uiState.collectAsStateWithLifecycle()
                    OnboardingScreen(
                        uiState = onboardingState,
                        reduceMotion = reduceMotion,
                        vm = onboardingVm,
                        onCompleted = { forceMain = true },
                        modifier = Modifier.padding(outerPadding),
                    )
                    return@Scaffold
                }

                MainVitaraShell(
                    container = container,
                    modifier = Modifier.padding(outerPadding),
                )
            }
        }

        // Restrained 380ms ease-out dissolve (or instant 0ms crossfade when Reduce Motion is active)
        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(
                animationSpec = tween(
                    durationMillis = if (reduceMotion) 0 else 380,
                    easing = FastOutSlowInEasing,
                )
            ),
        ) {
            VitaraSplashScreen()
        }
    }
}

@Composable
private fun MainVitaraShell(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopLevelDestination.entries.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.routePattern } == true
    }

    val navigateTop: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    androidx.compose.foundation.layout.Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp,
                        ) {
                            TopLevelDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.routePattern } == true
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navigateTop(
                                            if (dest == TopLevelDestination.SETTINGS) VitaraRoutes.settingsRoute()
                                            else dest.navigationRoute
                                        )
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        TopLevelDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.routePattern } == true
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navigateTop(
                                        if (dest == TopLevelDestination.SETTINGS) VitaraRoutes.settingsRoute()
                                        else dest.navigationRoute
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = VitaraRoutes.TODAY,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(VitaraRoutes.TODAY) {
                        val vm: TodayViewModel = viewModel(
                            factory = TodayViewModel.Factory(container.vitaraRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        LaunchedEffect(state.needsSignIn) {
                            if (state.needsSignIn) container.vitaraRepository.signOut()
                        }
                        TodayScreen(
                            uiState = state,
                            onSelectDay = vm::onSelectDay,
                            onRefresh = vm::onRefreshOrGenerate,
                            onBlockClick = { planId, blockId ->
                                navController.navigate(VitaraRoutes.blockDetailRoute(planId, blockId))
                            },
                            onFixInSettings = { focus ->
                                navController.navigate(VitaraRoutes.settingsRoute(focus)) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }

                    composable(VitaraRoutes.HISTORY) {
                        val vm: HistoryViewModel = viewModel(
                            factory = HistoryViewModel.Factory(container.vitaraRepository)
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        LaunchedEffect(state.needsSignIn) {
                            if (state.needsSignIn) container.vitaraRepository.signOut()
                        }
                        HistoryScreen(
                            uiState = state,
                            onRefresh = vm::refresh,
                            onPlanClick = { planId, firstBlockId ->
                                if (firstBlockId != null) {
                                    navController.navigate(VitaraRoutes.blockDetailRoute(planId, firstBlockId))
                                } else {
                                    navigateTop(VitaraRoutes.TODAY)
                                }
                            },
                        )
                    }

                    composable(
                        route = VitaraRoutes.SETTINGS,
                        arguments = listOf(
                            navArgument("focus") {
                                type = NavType.StringType
                                defaultValue = SettingsFocusField.GENERAL.name
                            }
                        ),
                    ) { entry ->
                        val focusArg = entry.arguments?.getString("focus")
                        val focusField = SettingsFocusField.entries.firstOrNull { it.name == focusArg }
                            ?: SettingsFocusField.GENERAL
                        val vm: SettingsViewModel = viewModel(
                            factory = SettingsViewModel.Factory(
                                repository = container.vitaraRepository,
                                appConfig = container.appConfig,
                                locationHelper = container.deviceLocationHelper,
                                validateProfile = container.validateProfileUseCase,
                                initialFocusField = focusField,
                            )
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        SettingsScreen(
                            uiState = state,
                            vm = vm,
                            onSignedOut = { /* session Flow returns to AuthScreen automatically */ },
                        )
                    }

                    composable(
                        route = VitaraRoutes.BLOCK_DETAIL,
                        arguments = listOf(
                            navArgument("planId") { type = NavType.StringType },
                            navArgument("blockId") { type = NavType.StringType },
                        ),
                    ) { entry ->
                        val planId = entry.arguments?.getString("planId").orEmpty()
                        val blockId = entry.arguments?.getString("blockId").orEmpty()
                        val vm: BlockDetailViewModel = viewModel(
                            factory = BlockDetailViewModel.Factory(
                                planId = planId,
                                blockId = blockId,
                                repository = container.vitaraRepository,
                            )
                        )
                        val state by vm.uiState.collectAsStateWithLifecycle()
                        BlockDetailScreen(
                            uiState = state,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
