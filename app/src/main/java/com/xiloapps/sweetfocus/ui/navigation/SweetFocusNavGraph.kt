package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.SweetFocusSnackbar
import com.xiloapps.sweetfocus.ui.event.SnackbarType
import com.xiloapps.sweetfocus.ui.event.UiEvent
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.CREATE_SESSION
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HISTORY
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HOME
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.LOGIN
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SETTINGS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SHARE
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.STATISTICS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SUMMARY_ROUTE_TEMPLATE
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.TIMER_ROUTE_TEMPLATE
import com.xiloapps.sweetfocus.ui.screens.create.CreateSessionScreen
import com.xiloapps.sweetfocus.ui.screens.history.HistoryScreen
import com.xiloapps.sweetfocus.ui.screens.home.HomeScreen
import com.xiloapps.sweetfocus.ui.screens.settings.SettingsScreen
import com.xiloapps.sweetfocus.ui.screens.statistics.StatisticsScreen
import com.xiloapps.sweetfocus.ui.screens.summary.SummaryScreen
import com.xiloapps.sweetfocus.ui.screens.timer.TimerScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel
import kotlinx.coroutines.flow.collectLatest
import java.util.UUID

@Composable
fun SweetFocusNavGraph(
    repository: StudySessionRepository
) {
    val studyViewModel: StudySessionViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudySessionViewModel(repository) as T
            }
        }
    )
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val sessions by studyViewModel.sessions.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarType by remember { mutableStateOf(SnackbarType.SUCCESS) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(studyViewModel.uiEvents) {
        studyViewModel.uiEvents.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarType = event.type
                    val message = event.message ?: event.messageRes?.let { context.getString(it) } ?: ""
                    val actionLabel = event.actionLabel ?: event.actionLabelRes?.let { context.getString(it) }
                    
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
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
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
        containerColor = androidx.compose.ui.graphics.Color.Transparent
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(HOME) {
                HomeScreen(
                    studyViewModel = studyViewModel,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            composable(CREATE_SESSION) {
                CreateSessionScreen(
                    onStartSession = { config ->
                        navController.navigate(
                            SweetFocusDestinations.createTimerRoute(
                                subject = config.subject,
                                mode = config.mode,
                                focusMinutes = config.focusMinutes,
                                breakMinutes = config.breakMinutes,
                                totalFocusSessions = config.totalFocusSessions
                            )
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = TIMER_ROUTE_TEMPLATE,
                arguments = listOf(
                    navArgument("subject") { type = NavType.StringType },
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("focusMinutes") { type = NavType.IntType },
                    navArgument("breakMinutes") { type = NavType.IntType },
                    navArgument("totalFocusSessions") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val subject = backStackEntry.arguments?.getString("subject") ?: ""
                val mode = backStackEntry.arguments
                    ?.getString("mode")
                    ?.let(SessionMode::valueOf)
                    ?: SessionMode.TIMER
                val focusMinutes = backStackEntry.arguments?.getInt("focusMinutes") ?: 25
                val breakMinutes = backStackEntry.arguments?.getInt("breakMinutes") ?: 5
                val totalFocusSessions = backStackEntry.arguments?.getInt("totalFocusSessions") ?: 1

                TimerScreen(
                    subject = subject,
                    mode = mode,
                    focusMinutes = focusMinutes,
                    breakMinutes = breakMinutes,
                    totalFocusSessions = totalFocusSessions,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    onTimerFinished = { s, f, b ->
                        navController.navigate(
                            SweetFocusDestinations.createSummaryRoute(s, f, b, totalFocusSessions)
                        ) {
                            popUpTo(TIMER_ROUTE_TEMPLATE) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = SUMMARY_ROUTE_TEMPLATE,
                arguments = listOf(
                    navArgument("subject") { type = NavType.StringType },
                    navArgument("focusMinutes") { type = NavType.IntType },
                    navArgument("breakMinutes") { type = NavType.IntType },
                    navArgument("totalFocusSessions") { type = NavType.IntType }
                )
            ) { backStackEntry ->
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
                        onNavigate(HOME)
                    },
                    onDiscard = { onNavigate(HOME) }
                )
            }
            composable(HISTORY) {
                HistoryScreen(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    sessions = sessions
                )
            }
            composable(STATISTICS) {
                StatisticsScreen(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    sessions = sessions
                )
            }
            composable(SETTINGS) {
                SettingsScreen(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            composable(SHARE) {
                PlaceholderScreen(name = "Share Screen", currentRoute, onNavigate)
            }
            composable(LOGIN) {
                PlaceholderScreen(name = "Login Screen", currentRoute, onNavigate)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    name: String,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(text = name)
        }
    }
}
