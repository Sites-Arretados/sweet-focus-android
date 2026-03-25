package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.logic.StatisticsCalculator
import com.xiloapps.sweetfocus.domain.logic.StudyStatistics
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

@Composable
private fun OverviewSection(stats: StudyStatistics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatCard(
            label = stringResource(R.string.total_sessions_label),
            value = stats.totalSessions.toString(),
            modifier = Modifier.weight(1f),
            color = Color(0xFFF1ECFF),
            textColor = Color(0xFF7A4DA3)
        )
        StatCard(
            label = stringResource(R.string.total_focus_label),
            value = stringResource(R.string.duration_minutes_short, stats.totalFocusMinutes),
            modifier = Modifier.weight(1f),
            color = Color(0xFFFFEAF4),
            textColor = Color(0xFFF8C8DC)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.shadow(
            elevation = 12.dp,
            shape = RoundedCornerShape(24.dp),
            spotColor = textColor.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder for icon if needed
            }
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5B2D8E)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFFB8A5CC),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SubjectDistributionCard(bySubject: Map<String, Int>) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(
            elevation = 12.dp,
            shape = RoundedCornerShape(24.dp),
            spotColor = Color(0xFF7A4DA3).copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.study_by_subject_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5B2D8E)
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val totalMinutes = bySubject.values.sum().coerceAtLeast(1)
                bySubject.forEach { (subject, minutes) ->
                    SubjectRow(subject, minutes, minutes.toFloat() / totalMinutes)
                }
            }
        }
    }
}

@Composable
private fun SubjectRow(subject: String, minutes: Int, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subject,
                fontSize = 15.sp,
                color = Color(0xFF7A4DA3),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.duration_minutes_short, minutes),
                fontSize = 15.sp,
                color = Color(0xFF5B2D8E),
                fontWeight = FontWeight.Bold
            )
        }
        
        // Simple horizontal bar "chart"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color(0xFFF1ECFF), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF7A4DA3), Color(0xFF9B6FC4))
                        ),
                        RoundedCornerShape(4.dp)
                    )
            )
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
