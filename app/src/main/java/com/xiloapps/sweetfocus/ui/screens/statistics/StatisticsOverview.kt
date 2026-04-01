package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.logic.StudyStatistics

@Composable
internal fun OverviewSection(stats: StudyStatistics) {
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
internal fun StatCard(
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
