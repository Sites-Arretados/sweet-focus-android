package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.logic.StatisticsCalculator
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.components.EmptyState
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.CREATE_SESSION
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme

@Composable
fun StatisticsScreen(
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    sessions: List<StudySession> = emptyList()
) {
    val stats = remember(sessions) { StatisticsCalculator.calculate(sessions) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Background gradients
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
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = stringResource(R.string.statistics_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF5B2D8E)
                )

                Text(
                    text = stringResource(R.string.statistics_subtitle),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFB8A5CC)
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (sessions.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.statistics_empty_title),
                        message = stringResource(R.string.statistics_empty_message),
                        icon = Icons.Rounded.BarChart,
                        ctaText = stringResource(R.string.btn_start_session),
                        ctaIcon = Icons.Rounded.PlayArrow,
                        onCtaClick = { onNavigate(CREATE_SESSION) }
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        item {
                            OverviewSection(stats)
                        }
                        item {
                            SubjectDistributionCard(stats.minutesBySubject)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatisticsScreenPreview() {
    SweetFocusTheme {
        StatisticsScreen()
    }
}
