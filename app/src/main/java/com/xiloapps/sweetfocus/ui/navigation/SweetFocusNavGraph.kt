package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.xiloapps.sweetfocus.data.local.preferences.OnboardingPreferences
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences
import com.xiloapps.sweetfocus.data.local.preferences.StreakMilestonePreferences
import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import com.xiloapps.sweetfocus.data.sessionruntime.SessionRuntimeCoordinator
import com.xiloapps.sweetfocus.data.sessionruntime.SharedPreferencesSessionRuntimeStore
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionAmbientAudioPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionTransitionFeedbackPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionCoordinator
import com.xiloapps.sweetfocus.data.sessionimmersion.SharedPreferencesSessionImmersionStore
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.reminders.AndroidReminderScheduler
import com.xiloapps.sweetfocus.reminders.ReminderSettingsCoordinator
import com.xiloapps.sweetfocus.auth.AuthCoordinator
import com.xiloapps.sweetfocus.data.local.preferences.AuthPreferences
import com.xiloapps.sweetfocus.data.backup.AppCloudBackupDataSource
import com.xiloapps.sweetfocus.data.backup.CloudBackupCoordinator
import com.xiloapps.sweetfocus.data.backup.SharedPreferencesCloudBackupStore
import com.xiloapps.sweetfocus.data.premium.PlayBillingGateway
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionCoordinator
import com.xiloapps.sweetfocus.data.premium.SharedPreferencesPremiumSubscriptionStore
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.components.SweetFocusSnackbar
import com.xiloapps.sweetfocus.ui.event.SnackbarType
import com.xiloapps.sweetfocus.ui.event.UiEvent
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.CREATE_SESSION
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.FOCUS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HISTORY
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HOME
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.LOGIN
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.ONBOARDING_INTRO_TEMPLATE
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.ONBOARDING_NAME
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SETTINGS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SHARE
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.STATISTICS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SUMMARY_ROUTE_TEMPLATE
import com.xiloapps.sweetfocus.ui.screens.create.CreateSessionScreen
import com.xiloapps.sweetfocus.ui.screens.focus.FocusScreen
import com.xiloapps.sweetfocus.ui.screens.history.HistoryScreen
import com.xiloapps.sweetfocus.ui.screens.home.HomeScreen
import com.xiloapps.sweetfocus.ui.screens.onboarding.OnboardingIntroScreen
import com.xiloapps.sweetfocus.ui.screens.onboarding.OnboardingNameScreen
import com.xiloapps.sweetfocus.ui.screens.settings.SettingsScreen
import com.xiloapps.sweetfocus.ui.screens.statistics.StatisticsScreen
import com.xiloapps.sweetfocus.ui.screens.summary.SummaryScreen
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel
import java.util.UUID
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun SweetFocusNavGraph(
    repository: StudySessionRepository,
    analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled()
) {
    val context = LocalContext.current
    val onboardingPreferences = remember(context) { OnboardingPreferences(context) }
    val streakMilestonePreferences = remember(context) { StreakMilestonePreferences(context) }
    val authPreferences = remember(context) { AuthPreferences(context) }
    val premiumCoordinator = remember(context) {
        PremiumSubscriptionCoordinator(
            billingGateway = PlayBillingGateway(context),
            store = SharedPreferencesPremiumSubscriptionStore(context),
            analytics = analytics
        )
    }
    val backupCoordinator = remember(context, repository) {
        CloudBackupCoordinator(
            authStore = authPreferences,
            sessions = repository.getSessions(),
            streak = repository.getDailyStreak(),
            dataSource = AppCloudBackupDataSource(
                studySessionRepository = repository,
                reminderPreferences = ReminderPreferences(context),
                authPreferences = authPreferences,
                onboardingPreferences = onboardingPreferences
            ),
            backupStore = SharedPreferencesCloudBackupStore(context)
        )
    }
    val reminderCoordinator = remember(context) {
        ReminderSettingsCoordinator(
            reminderStore = ReminderPreferences(context),
            reminderScheduler = AndroidReminderScheduler(context),
            analytics = analytics,
            notificationsPermissionChecker = {
                if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
                    true
                } else {
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                }
            }
        )
    }
    val sessionImmersionCoordinator = remember(context) {
        SessionImmersionCoordinator(
            store = SharedPreferencesSessionImmersionStore(context),
            ambientAudioPlayer = AndroidSessionAmbientAudioPlayer(context),
            feedbackPlayer = AndroidSessionTransitionFeedbackPlayer(context),
            analytics = analytics
        )
    }
    val sessionRuntimeCoordinator = remember(context) {
        SessionRuntimeCoordinator(
            store = SharedPreferencesSessionRuntimeStore(context)
        )
    }
    val startDestination = remember(onboardingPreferences) {
        onboardingPreferences.initializeIfNeeded()
        if (onboardingPreferences.isOnboardingComplete()) HOME else ONBOARDING_NAME
    }
    val studyViewModel: StudySessionViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudySessionViewModel(
                    repository = repository,
                    milestoneStore = streakMilestonePreferences,
                    analytics = analytics,
                    sessionRuntimeController = sessionRuntimeCoordinator
                ) as T
            }
        }
    )
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val sessions by studyViewModel.sessions.collectAsState()
    val activeSessionConfig by studyViewModel.activeSessionConfig.collectAsState()
    val backupUiState by backupCoordinator.uiState.collectAsState()
    val premiumUiState by premiumCoordinator.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    DisposableEffect(lifecycleOwner, backupUiState.isSignedIn, premiumCoordinator) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    premiumCoordinator.refresh()
                }
                Lifecycle.Event.ON_STOP -> {
                    if (backupUiState.isSignedIn) {
                        coroutineScope.launch {
                            backupCoordinator.syncNow()
                        }
                    }
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(premiumCoordinator) {
        onDispose {
            premiumCoordinator.close()
        }
    }

    DisposableEffect(sessionImmersionCoordinator) {
        onDispose {
            sessionImmersionCoordinator.release()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarType by remember { mutableStateOf(SnackbarType.SUCCESS) }

    LaunchedEffect(studyViewModel.uiEvents) {
        studyViewModel.uiEvents.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarType = event.type
                    val message = event.message ?: event.messageRes?.let {
                        context.getString(it, *event.messageArgs.toTypedArray())
                    } ?: ""
                    val actionLabel =
                        event.actionLabel ?: event.actionLabelRes?.let { context.getString(it) }

                    snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val onNavigate: (String) -> Unit = { route ->
        if (route == HOME) {
            if (!navController.popBackStack(HOME, false)) {
                navController.navigate(HOME) {
                    launchSingleTop = true
                    restoreState = true
                }
            }
        } else {
            navController.navigate(route) {
                popUpTo(HOME) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    val navigateToFocusFromCreate: () -> Unit = {
        navController.navigate(FOCUS) {
            popUpTo(CREATE_SESSION) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                SweetFocusSnackbar(
                    message = data.visuals.message,
                    type = snackbarType,
                    actionLabel = data.visuals.actionLabel,
                    onActionClick = { data.performAction() }
                )
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ONBOARDING_NAME) {
                OnboardingNameScreen(
                    analytics = analytics,
                    onContinue = { displayName ->
                        navController.navigate(
                            SweetFocusDestinations.createOnboardingIntroRoute(displayName)
                        )
                    }
                )
            }
            composable(
                route = ONBOARDING_INTRO_TEMPLATE,
                arguments = listOf(navArgument("displayName") { defaultValue = "" })
            ) { backStackEntry ->
                val displayName = backStackEntry.arguments?.getString("displayName").orEmpty()
                OnboardingIntroScreen(
                    displayName = displayName,
                    onFinish = {
                        onboardingPreferences.completeOnboarding(displayName)
                        analytics.trackOnboardingCompleted()
                        navController.navigate(HOME) {
                            popUpTo(ONBOARDING_NAME) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(HOME) {
                HomeScreen(
                    studyViewModel = studyViewModel,
                    activeSessionConfig = activeSessionConfig,
                    premiumController = premiumCoordinator,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    greetingName = onboardingPreferences.getDisplayName(),
                    onStartSession = { config ->
                        studyViewModel.startSession(config) {
                            onNavigate(FOCUS)
                        }
                    }
                )
            }
            composable(CREATE_SESSION) {
                CreateSessionScreen(
                    onStartSession = { config ->
                        studyViewModel.startSession(config) {
                            navigateToFocusFromCreate()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(FOCUS) {
                FocusScreen(
                    activeSession = activeSessionConfig,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    onCreateSession = { navController.navigate(CREATE_SESSION) },
                    onSessionFinished = { s, f, b, totalFocusSessions -> 
                        studyViewModel.clearActiveSession()
                        sessionRuntimeCoordinator.stopSession()
                        navController.navigate(
                            SweetFocusDestinations.createSummaryRoute(s, f, b, totalFocusSessions)
                        ) {
                            popUpTo(FOCUS) { inclusive = true }
                        }
                    },
                    onSessionStopped = {
                        studyViewModel.clearActiveSession()
                        sessionRuntimeCoordinator.stopSession()
                    },
                    sessionRuntimeController = sessionRuntimeCoordinator,
                    sessionImmersionController = sessionImmersionCoordinator
                )
            }
            composable(route = SUMMARY_ROUTE_TEMPLATE) { backStackEntry ->
                val subject = backStackEntry.arguments?.getString("subject") ?: ""
                val focusMinutes = backStackEntry.arguments?.getInt("focusMinutes") ?: 0
                val breakMinutes = backStackEntry.arguments?.getInt("breakMinutes") ?: 0
                val totalFocusSessions = backStackEntry.arguments?.getInt("totalFocusSessions") ?: 1

                SummaryScreen(
                    subject = subject,
                    focusMinutes = focusMinutes,
                    breakMinutes = breakMinutes,
                    totalFocusSessions = totalFocusSessions,
                    onSave = {
                        val session = StudySession(
                            id = UUID.randomUUID().toString(),
                            subject = subject,
                            focusMinutes = focusMinutes,
                            breakMinutes = breakMinutes,
                            totalFocusSessions = totalFocusSessions,
                            completedAt = System.currentTimeMillis()
                        )
                        studyViewModel.saveSession(session)
                        studyViewModel.clearActiveSession()
                        onNavigate(HOME)
                    },
                    onDiscard = {
                        studyViewModel.clearActiveSession()
                        onNavigate(HOME)
                    }
                )
            }
            composable(HISTORY) {
                HistoryScreen(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    sessions = sessions,
                    activeSessionConfig = activeSessionConfig
                )
            }
            composable(STATISTICS) {
                StatisticsScreen(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    sessions = sessions,
                    premiumController = premiumCoordinator,
                    activeSessionConfig = activeSessionConfig
                )
            }
            composable(SETTINGS) {
                SettingsScreen(
                    authController = remember {
                        AuthCoordinator(authStore = authPreferences, analytics = analytics)
                    },
                    backupController = backupCoordinator,
                    premiumController = premiumCoordinator,
                    reminderController = reminderCoordinator,
                    sessionImmersionController = sessionImmersionCoordinator,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            composable(SHARE) {
                PlaceholderDestinationScreen(name = "Share Screen", currentRoute, onNavigate)
            }
            composable(LOGIN) {
                PlaceholderDestinationScreen(name = "Login Screen", currentRoute, onNavigate)
            }
        }
    }
}
