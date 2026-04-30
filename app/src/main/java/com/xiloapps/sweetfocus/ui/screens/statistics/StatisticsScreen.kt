package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumEntitlementStatus
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.domain.logic.AdvancedAnalyticsCalculator
import com.xiloapps.sweetfocus.domain.logic.WeeklyProgressCalculator
import com.xiloapps.sweetfocus.domain.logic.StatisticsCalculator
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.EmptyState
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.resolveSessionEntryAction
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import java.time.LocalDate

@Composable
fun StatisticsScreen(
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    sessions: List<StudySession> = emptyList(),
    premiumController: PremiumSubscriptionController? = null,
    activeSessionConfig: StudySessionConfig? = null
) {
    val stats = remember(sessions) { StatisticsCalculator.calculate(sessions) }
    val analytics = remember(sessions) { AdvancedAnalyticsCalculator.calculate(sessions) }
    val weeklySummary = remember(sessions) {
        WeeklyProgressCalculator.calculate(sessions, today = LocalDate.now())
    }
    val sessionEntryAction = remember(activeSessionConfig) {
        resolveSessionEntryAction(activeSessionConfig)
    }
    val premiumUiState = premiumController?.uiState?.collectAsState()
    val hasPremiumAccess = premiumUiState?.value?.status == PremiumEntitlementStatus.ACTIVE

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
                        center = Offset(0.2f, 0.15f)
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
            val bodyModifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)

            if (sessions.isEmpty()) {
                Column(
                    modifier = bodyModifier,
                    verticalArrangement = Arrangement.Top
                ) {
                    SpacerHeight()
                    StatisticsHeader()
                    EmptyState(
                        title = stringResource(R.string.statistics_empty_title),
                        message = stringResource(R.string.statistics_empty_message),
                        icon = Icons.Rounded.BarChart,
                        ctaText = stringResource(sessionEntryAction.textResId),
                        ctaIcon = Icons.Rounded.PlayArrow,
                        onCtaClick = { onNavigate(sessionEntryAction.destination) }
                    )
                }
            } else {
                Column(
                    modifier = bodyModifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SpacerHeight()
                    StatisticsHeader()
                    if (hasPremiumAccess) {
                        if (analytics.insights.isLowData) {
                            LowDataStatisticsSection(
                                analytics = analytics,
                                onStartSession = { onNavigate(sessionEntryAction.destination) }
                            )
                        } else {
                            PremiumStatisticsSection(
                                stats = stats,
                                analytics = analytics
                            )
                        }
                    } else {
                        FreeStatisticsSection(
                            stats = stats,
                            weeklySummary = weeklySummary,
                            analytics = analytics,
                            premiumController = premiumController
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.statistics_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DeepPurple
        )
        Text(
            text = stringResource(R.string.statistics_subtitle),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MutedText
        )
    }
}

@Composable
private fun SpacerHeight() {
    Spacer(modifier = Modifier.height(24.dp))
}

@Preview(showBackground = true)
@Composable
fun StatisticsScreenPreview() {
    SweetFocusTheme {
        StatisticsScreen()
    }
}
