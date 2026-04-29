package com.xiloapps.sweetfocus.ui.screens.settings

import android.text.format.DateFormat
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.backup.CloudBackupController
import com.xiloapps.sweetfocus.data.backup.CloudBackupErrorType
import com.xiloapps.sweetfocus.data.backup.CloudBackupUiState
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import java.util.Calendar

@Composable
internal fun CloudBackupSection(
    controller: CloudBackupController,
    onRestoreClick: () -> Unit,
    onSyncNowClick: () -> Unit
) {
    val uiState by controller.uiState.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_backup_section"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeaderRow(uiState = uiState)

            BackupSummaryCard(uiState = uiState)

            uiState.errorType?.let { errorType ->
                BackupErrorBanner(
                    errorType = errorType,
                    onDismiss = controller::clearError
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cloud_backup_sync_now),
                    onClick = onSyncNowClick,
                    enabled = uiState.isSignedIn && uiState.hasLocalData && !uiState.isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cloud_backup_sync_now_button")
                )
                SecondaryButton(
                    text = stringResource(R.string.cloud_backup_restore_action),
                    onClick = onRestoreClick,
                    enabled = uiState.hasBackup && !uiState.isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cloud_backup_restore_button")
                )
            }
        }
    }
}

@Composable
private fun HeaderRow(uiState: CloudBackupUiState) {
    Row(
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
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = null,
                tint = SoftPurple
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.cloud_backup_title),
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            )
            Text(
                text = if (uiState.isSignedIn) {
                    stringResource(R.string.cloud_backup_signed_in_subtitle)
                } else {
                    stringResource(R.string.cloud_backup_guest_subtitle)
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MutedText,
                    fontWeight = FontWeight.Medium
                )
            )
            if (uiState.lastSyncAtMillis != null) {
                Text(
                    text = rememberBackupTimestamp(uiState.lastSyncAtMillis),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SoftPurple,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun BackupSummaryCard(uiState: CloudBackupUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = androidx.compose.ui.graphics.Color(0xFFFEFBFF),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudUpload,
                contentDescription = null,
                tint = SoftPurple
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.cloud_backup_summary_title),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = stringResource(R.string.cloud_backup_summary_body),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                )
            }

            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = SoftPurple.copy(alpha = if (uiState.isSyncing) 1f else 0.45f)
            )
        }
    }
}

@Composable
private fun BackupErrorBanner(
    errorType: CloudBackupErrorType,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = androidx.compose.ui.graphics.Color(0xFFFDF3EE),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFF4D1C3))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color(0xFFB86745)
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = when (errorType) {
                        CloudBackupErrorType.SIGN_IN_REQUIRED -> stringResource(R.string.cloud_backup_error_sign_in_required)
                        CloudBackupErrorType.SYNC_FAILED -> stringResource(R.string.cloud_backup_error_sync_failed)
                        CloudBackupErrorType.RESTORE_FAILED -> stringResource(R.string.cloud_backup_error_restore_failed)
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = stringResource(R.string.cloud_backup_error_reassurance),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                )
            }

            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.btn_cancel),
                    color = SoftPurple,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun rememberBackupTimestamp(lastSyncAtMillis: Long): String {
    val context = LocalContext.current
    val calendar = remember(lastSyncAtMillis) {
        Calendar.getInstance().apply {
            timeInMillis = lastSyncAtMillis
        }
    }
    val now = Calendar.getInstance()

    val sameDay =
        calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

    return if (sameDay) {
        stringResource(
            R.string.cloud_backup_synced_today_at,
            DateFormat.getTimeFormat(context).format(calendar.time)
        )
    } else {
        stringResource(
            R.string.cloud_backup_synced_on_date,
            DateFormat.getDateFormat(context).format(calendar.time)
        )
    }
}
