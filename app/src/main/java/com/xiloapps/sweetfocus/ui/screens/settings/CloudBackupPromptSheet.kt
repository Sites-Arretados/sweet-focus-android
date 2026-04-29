package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CloudBackupPromptSheet(
    title: String,
    message: String,
    primaryActionLabel: String,
    secondaryActionLabel: String,
    footerNote: String,
    onDismiss: () -> Unit,
    onPrimaryActionClick: () -> Unit,
    onSecondaryActionClick: () -> Unit,
    primaryActionEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("cloud_backup_prompt_sheet"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(VeryLightLavender, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudQueue,
                    contentDescription = null,
                    tint = SoftPurple
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedText,
                        lineHeight = 18.sp
                    )
                )
            }

            PrimaryButton(
                text = primaryActionLabel,
                onClick = onPrimaryActionClick,
                enabled = primaryActionEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cloud_backup_prompt_primary")
            )

            TextButton(
                onClick = onSecondaryActionClick,
                modifier = Modifier.testTag("cloud_backup_prompt_secondary")
            ) {
                Text(
                    text = secondaryActionLabel,
                    color = SoftPurple,
                    fontWeight = FontWeight.SemiBold
                )
            }

            HorizontalDivider(color = VeryLightLavender)

            Text(
                text = footerNote,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MutedText,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp
                )
            )
        }
    }
}
