package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.logic.StudyStatistics

@Composable
internal fun OverviewSection(stats: StudyStatistics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatisticsStatCard(
            label = stringResource(R.string.total_sessions_label),
            value = stats.totalSessions.toString(),
            modifier = Modifier.weight(1f),
            color = Color(0xFFF1ECFF),
            textColor = Color(0xFF7A4DA3)
        )
        StatisticsStatCard(
            label = stringResource(R.string.total_focus_label),
            value = stringResource(R.string.duration_minutes_short, stats.totalFocusMinutes),
            modifier = Modifier.weight(1f),
            color = Color(0xFFFFEAF4),
            textColor = Color(0xFFF8C8DC)
        )
    }
}
