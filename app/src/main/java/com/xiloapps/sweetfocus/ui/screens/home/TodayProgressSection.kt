package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink

@Composable
fun TodayProgressSection(
    sessions: Int,
    focusMinutes: Int,
    streak: Int,
    streakState: HomeStreakState
) {
    val streakValue = pluralStringResource(R.plurals.home_streak_days, streak, streak)
    val streakLabel = when (streakState) {
        HomeStreakState.ZERO -> stringResource(R.string.home_streak_label_zero)
        HomeStreakState.SINGLE_DAY -> stringResource(R.string.home_streak_label_single)
        HomeStreakState.MULTIPLE_DAYS -> stringResource(R.string.home_streak_label_multiple)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.home_today_title),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = SoftPurple,
                fontSize = 15.sp
            )
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("today_progress_section")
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
                TodayProgressStatItem(
                    value = sessions.toString(),
                    label = stringResource(R.string.sessions_label),
                    icon = Icons.Rounded.EventAvailable,
                    iconBackground = VeryLightPink,
                    modifier = Modifier.weight(1f)
                )

                VerticalStatDivider()

                TodayProgressStatItem(
                    value = stringResource(R.string.duration_minutes_short, focusMinutes),
                    label = stringResource(R.string.total_focus_label),
                    icon = Icons.Rounded.QueryStats,
                    iconBackground = VeryLightLavender,
                    modifier = Modifier.weight(1f)
                )

                VerticalStatDivider()

                TodayProgressStatItem(
                    value = streakValue,
                    label = streakLabel,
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
