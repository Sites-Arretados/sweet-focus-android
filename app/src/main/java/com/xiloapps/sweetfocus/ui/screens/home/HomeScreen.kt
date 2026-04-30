package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumConversionPromptPolicy
import com.xiloapps.sweetfocus.data.premium.PremiumEntitlementStatus
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.data.premium.SharedPreferencesPremiumConversionPromptStore
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.resolveSessionEntryAction
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel

@Composable
fun HomeScreen(
    studyViewModel: StudySessionViewModel? = null,
    activeSessionConfig: StudySessionConfig? = null,
    premiumController: PremiumSubscriptionController? = null,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    greetingName: String? = null,
    onStartSession: (StudySessionConfig) -> Unit = {}
) {
    val lastSessionConfig by studyViewModel?.lastSessionConfig?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val activeSessionConfigFromViewModel by studyViewModel?.activeSessionConfig?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val resolvedActiveSessionConfig = activeSessionConfig ?: activeSessionConfigFromViewModel
    val quickPresets by studyViewModel?.quickPresets?.collectAsState()
        ?: remember { mutableStateOf(emptyList()) }
    val homeRetentionState by studyViewModel?.homeRetentionState?.collectAsState()
        ?: remember { mutableStateOf(HomeRetentionUiState()) }
    val premiumUiState by premiumController?.uiState?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val premiumPromptStore = remember(context) { SharedPreferencesPremiumConversionPromptStore(context) }
    var premiumPromptState by remember { mutableStateOf(premiumPromptStore.getState()) }
    val premiumPromptDecision = remember(
        homeRetentionState.totalSessions,
        homeRetentionState.currentStreak,
        premiumUiState?.status,
        premiumPromptState
    ) {
        PremiumConversionPromptPolicy.shouldShowHomePrompt(
            totalSessions = homeRetentionState.totalSessions,
            currentStreak = homeRetentionState.currentStreak,
            premiumStatus = premiumUiState?.status ?: PremiumEntitlementStatus.FREE,
            promptState = premiumPromptState
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                HomeBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                GreetingSection(name = greetingName)

                if (quickPresets.isNotEmpty()) {
                    QuickPresetsSection(
                        presets = quickPresets,
                        onPresetClick = onStartSession
                    )
                }

                val sessionEntryAction = remember(resolvedActiveSessionConfig) {
                    resolveSessionEntryAction(resolvedActiveSessionConfig)
                }

                lastSessionConfig?.let { config ->
                    FocusSessionCard(
                        title = stringResource(R.string.last_session_title),
                        subtitle = "${config.subject} • ${
                            stringResource(R.string.duration_minutes_short, config.focusMinutes)
                        }",
                        buttonText = stringResource(R.string.btn_start_last_session),
                        onStartClick = { onStartSession(config) },
                        modifier = Modifier.testTag("start_last_session_card")
                    )
                }

                FocusSessionCard(
                    buttonText = stringResource(sessionEntryAction.textResId),
                    buttonModifier = Modifier.testTag("home_session_entry_button"),
                    onStartClick = { onNavigate(sessionEntryAction.destination) }
                )
                TodayProgressSection(
                    sessions = homeRetentionState.todaySessions,
                    focusMinutes = homeRetentionState.todayFocusMinutes,
                    streak = homeRetentionState.currentStreak,
                    streakState = homeRetentionState.streakState
                )
                WeeklyProgressSection(summary = homeRetentionState.weeklyProgress)
                if (premiumPromptDecision != null) {
                    PremiumMomentumPromptCard(
                        decision = premiumPromptDecision,
                        onViewPremiumClick = {
                            premiumPromptStore.markHomePromptShown()
                            premiumPromptState = premiumPromptStore.getState()
                            premiumController?.requestUpgrade(
                                PremiumPaywallEntryPoint.HOME_PROMPT,
                                trigger = premiumPromptDecision.trigger
                            )
                        },
                        onDismissClick = {
                            premiumPromptStore.markHomePromptShown()
                            premiumPromptState = premiumPromptStore.getState()
                        }
                    )
                }
                GentleDailyNudgeCard(nudgeType = homeRetentionState.nudgeType)

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SweetFocusTheme {
        HomeScreen()
    }
}
