package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextSecondary
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink

@Composable
fun FocusSessionCard(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.deep_focus_default),
    subtitle: String = stringResource(R.string.personal_productivity_default),
    buttonText: String = stringResource(R.string.btn_start_focus_session),
    buttonModifier: Modifier = Modifier,
    onStartClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = SoftPurple.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(VeryLightLavender, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = SoftPurple
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SoftPurple
                        )
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimerSettingItem(
                    label = stringResource(R.string.focus_time_label),
                    value = stringResource(R.string.duration_minutes_short, 25),
                    backgroundColor = VeryLightPink,
                    modifier = Modifier.weight(1f)
                )
                TimerSettingItem(
                    label = stringResource(R.string.break_time_label),
                    value = stringResource(R.string.duration_minutes_short, 5),
                    backgroundColor = VeryLightLavender,
                    modifier = Modifier.weight(1f)
                )
            }

            PrimaryButton(
                text = buttonText,
                onClick = onStartClick,
                modifier = buttonModifier.fillMaxWidth()
            )
        }
    }
}
