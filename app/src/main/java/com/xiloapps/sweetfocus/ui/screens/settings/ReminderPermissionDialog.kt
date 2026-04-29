package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextSecondary
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
internal fun ReminderPermissionDialog(
    onDismiss: () -> Unit,
    onAllowClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.testTag("reminder_permission_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(VeryLightLavender, CircleShape)
                        .padding(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = SoftPurple
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reminder_permission_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.reminder_permission_body),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrustPoint(text = stringResource(R.string.reminder_permission_point_optional))
                    TrustPoint(text = stringResource(R.string.reminder_permission_point_change_anytime))
                    TrustPoint(text = stringResource(R.string.reminder_permission_point_only_if_allowed))
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PermissionDialogButton(
                        text = stringResource(R.string.reminder_permission_allow),
                        filled = true,
                        onClick = onAllowClick,
                        modifier = Modifier.testTag("reminder_permission_allow")
                    )
                    PermissionDialogButton(
                        text = stringResource(R.string.reminder_permission_not_now),
                        filled = false,
                        onClick = onDismiss,
                        modifier = Modifier.testTag("reminder_permission_not_now")
                    )
                }

                Text(
                    text = stringResource(R.string.reminder_permission_note),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFB8A5CC),
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TrustPoint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = SoftPurple
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = DeepPurple,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun PermissionDialogButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (filled) SoftPurple else Color.White,
        border = if (filled) null else androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (filled) Color.White else SoftPurple,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}
