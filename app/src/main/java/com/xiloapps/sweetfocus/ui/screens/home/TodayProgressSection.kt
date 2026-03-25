package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun TodayProgressSection(
    sessions: Int,
    focusMinutes: Int,
    streak: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.todays_progress_title),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = SoftPurple,
                fontSize = 15.sp
            )
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = SoftPurple.copy(alpha = 0.08f)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatItem(
                    value = sessions.toString(),
                    label = stringResource(R.string.sessions_label),
                    icon = Icons.Rounded.EventAvailable,
                    iconBackground = VeryLightPink,
                    modifier = Modifier.weight(1f)
                )

                VerticalStatDivider()

                StatItem(
                    value = stringResource(R.string.duration_minutes_short, focusMinutes),
                    label = stringResource(R.string.total_focus_label),
                    icon = Icons.Rounded.QueryStats,
                    iconBackground = VeryLightLavender,
                    modifier = Modifier.weight(1f)
                )

                VerticalStatDivider()

                StatItem(
                    value = streak.toString(),
                    label = stringResource(R.string.streak_label),
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconBackground = Color(0xFFFFF0E6),
                    iconTint = Color(0xFFE8945A),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("streak_stat")
                )
            }
        }
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(VeryLightLavender)
    )
}

@Composable
fun StatItem(
    value: String,
    label: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color = SoftPurple,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = iconTint
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = SoftPurple,
                fontSize = 22.sp
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
