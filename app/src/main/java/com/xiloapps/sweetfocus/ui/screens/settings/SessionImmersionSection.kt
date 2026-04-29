package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.HdrAuto
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionUiState
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
internal fun SessionImmersionSection(
    uiState: SessionImmersionUiState,
    onAutoAdvanceChanged: (Boolean) -> Unit,
    onTransitionSoundChanged: (Boolean) -> Unit,
    onVibrationChanged: (Boolean) -> Unit,
    onAmbientClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_immersion_section"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.session_immersion_title),
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = stringResource(R.string.session_immersion_subtitle),
                    color = MutedText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            ImmersionToggleRow(
                icon = Icons.Rounded.HdrAuto,
                title = stringResource(R.string.session_auto_advance_title),
                subtitle = stringResource(R.string.session_auto_advance_subtitle),
                checked = uiState.autoAdvancePhases,
                onCheckedChange = onAutoAdvanceChanged
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            ImmersionToggleRow(
                icon = Icons.Rounded.Hearing,
                title = stringResource(R.string.session_transition_sound_title),
                subtitle = stringResource(R.string.session_transition_sound_subtitle),
                checked = uiState.transitionSoundEnabled,
                onCheckedChange = onTransitionSoundChanged
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            ImmersionToggleRow(
                icon = Icons.Rounded.Vibration,
                title = stringResource(R.string.session_vibration_title),
                subtitle = stringResource(R.string.session_vibration_subtitle),
                checked = uiState.vibrationEnabled,
                onCheckedChange = onVibrationChanged
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 1.dp,
                color = VeryLightLavender
            )

            AmbientSummaryRow(
                preset = uiState.ambientSoundPreset,
                enabled = uiState.ambientEnabled,
                volume = uiState.ambientVolume,
                onClick = onAmbientClick
            )
        }
    }
}

@Composable
private fun ImmersionToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(VeryLightLavender, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SoftPurple,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = DeepPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                color = MutedText,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AmbientSummaryRow(
    preset: AmbientSoundPreset,
    enabled: Boolean,
    volume: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("session_ambient_row")
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(VeryLightLavender, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Audiotrack,
                contentDescription = null,
                tint = SoftPurple,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.session_ambient_title),
                color = DeepPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = if (enabled) {
                    stringResource(
                        R.string.session_ambient_enabled_summary,
                        stringResource(preset.labelRes),
                        volume
                    )
                } else {
                    stringResource(R.string.session_ambient_disabled_summary)
                },
                color = MutedText,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (enabled) {
                Text(
                    text = stringResource(preset.labelRes),
                    color = SoftPurple,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    text = stringResource(R.string.session_ambient_off),
                    color = Color(0xFF9C9B99),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFD4CCE0),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
