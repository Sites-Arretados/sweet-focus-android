package com.xiloapps.sweetfocus.ui.screens.settings

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.reminders.ReminderUiState
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextSecondary
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import java.util.Calendar

@Composable
internal fun ReminderSettingsSection(
    uiState: ReminderUiState,
    onToggleChanged: (Boolean) -> Unit,
    onTimeClick: () -> Unit,
    onRetryPermissionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_settings_section"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(VeryLightLavender, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = SoftPurple
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_daily_reminder_title),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        text = stringResource(R.string.settings_daily_reminder_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    )
                }

                Switch(
                    checked = uiState.enabled,
                    onCheckedChange = onToggleChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SoftPurple,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFE0D4F0),
                        uncheckedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .graphicsLayer(scaleX = 0.8f, scaleY = 0.8f)
                        .testTag("daily_reminder_switch")
                )
            }

            if (uiState.enabled) {
                TimeSelectionRow(
                    formattedTime = rememberFormattedTime(uiState.hour, uiState.minute),
                    onClick = onTimeClick
                )

                ToneSelectionRow(
                    tone = uiState.tone,
                    onClick = { /* Defer for now */ }
                )

                HelperRow(
                    icon = Icons.Rounded.Shield,
                    message = stringResource(R.string.settings_daily_reminder_helper)
                )
            } else {
                DisabledReminderState(
                    permissionDenied = uiState.permissionDenied,
                    onRetryPermissionClick = onRetryPermissionClick
                )
            }
        }
    }
}

@Composable
private fun TimeSelectionRow(
    formattedTime: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("reminder_time_row"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFEFBFF),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = null,
                tint = SoftPurple
            )
            Text(
                text = stringResource(R.string.settings_daily_reminder_time_label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SoftPurple,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFD4CCE0)
            )
        }
    }
}

@Composable
private fun ToneSelectionRow(
    tone: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("reminder_tone_row"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFEFBFF),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = SoftPurple
            )
            Text(
                text = stringResource(R.string.settings_daily_reminder_tone_label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = tone,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF9C9B99),
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun HelperRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFB08ADE),
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun DisabledReminderState(
    permissionDenied: Boolean,
    onRetryPermissionClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("disabled_reminder_state"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xFFF6F0FE), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = Color(0xFFB8A5CC)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (permissionDenied) {
                            stringResource(R.string.settings_reminder_permission_denied_title)
                        } else {
                            stringResource(R.string.settings_reminder_disabled_title)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = if (permissionDenied) {
                            stringResource(R.string.settings_reminder_permission_denied_body)
                        } else {
                            stringResource(R.string.settings_reminder_disabled_body)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        )
                    )
                }
            }

            if (permissionDenied) {
                Text(
                    text = stringResource(R.string.settings_reminder_retry_cta),
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable(onClick = onRetryPermissionClick)
                        .testTag("reminder_retry_button"),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SoftPurple,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

@Composable
private fun rememberFormattedTime(hour: Int, minute: Int): String {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }
    return DateFormat.getTimeFormat(context).format(calendar.time)
}
