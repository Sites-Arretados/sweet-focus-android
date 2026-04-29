package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.logic.HomeNudgeType
import com.xiloapps.sweetfocus.ui.theme.Lilac
import com.xiloapps.sweetfocus.ui.theme.Nunito
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
fun GentleDailyNudgeCard(
    nudgeType: HomeNudgeType
) {
    val nudgeText = when (nudgeType) {
        HomeNudgeType.START_TODAY -> stringResource(R.string.home_nudge_start_today)
        HomeNudgeType.KEEP_STREAK -> stringResource(R.string.home_nudge_keep_streak)
        HomeNudgeType.PROGRESS_TODAY -> stringResource(R.string.home_nudge_progress_today)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gentle_daily_nudge")
            .border(1.dp, VeryLightLavender, RoundedCornerShape(16.dp))
            .background(VeryLightLavender.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Spa,
            contentDescription = null,
            tint = Lilac
        )
        Text(
            text = nudgeText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                color = SoftPurple,
                fontSize = 12.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}
