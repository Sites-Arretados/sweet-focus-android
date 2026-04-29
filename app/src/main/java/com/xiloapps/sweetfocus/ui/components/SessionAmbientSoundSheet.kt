package com.xiloapps.sweetfocus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionAmbientSoundSheet(
    uiState: SessionImmersionUiState,
    onDismiss: () -> Unit,
    onAmbientEnabledChange: (Boolean) -> Unit,
    onPresetSelected: (AmbientSoundPreset) -> Unit,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("ambient_sound_sheet"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(44.dp)
                    .background(VeryLightLavender, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Audiotrack,
                    contentDescription = null,
                    tint = SoftPurple
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.session_ambient_sheet_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                )
                Text(
                    text = stringResource(R.string.session_ambient_sheet_subtitle),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedText,
                        lineHeight = 18.sp
                    )
                )
            }

            SessionAmbientToggleCard(
                enabled = uiState.ambientEnabled,
                onCheckedChange = onAmbientEnabledChange
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AmbientPresetOption(
                    label = stringResource(R.string.session_ambient_rain),
                    selected = uiState.ambientSoundPreset == AmbientSoundPreset.RAIN,
                    onClick = { onPresetSelected(AmbientSoundPreset.RAIN) }
                )
                AmbientPresetOption(
                    label = stringResource(R.string.session_ambient_cafe),
                    selected = uiState.ambientSoundPreset == AmbientSoundPreset.CAFE,
                    onClick = { onPresetSelected(AmbientSoundPreset.CAFE) }
                )
                AmbientPresetOption(
                    label = stringResource(R.string.session_ambient_forest),
                    selected = uiState.ambientSoundPreset == AmbientSoundPreset.FOREST,
                    onClick = { onPresetSelected(AmbientSoundPreset.FOREST) }
                )
                AmbientPresetOption(
                    label = stringResource(R.string.session_ambient_brown_noise),
                    selected = uiState.ambientSoundPreset == AmbientSoundPreset.BROWN_NOISE,
                    onClick = { onPresetSelected(AmbientSoundPreset.BROWN_NOISE) }
                )
                AmbientPresetOption(
                    label = stringResource(R.string.session_ambient_white_noise),
                    selected = uiState.ambientSoundPreset == AmbientSoundPreset.WHITE_NOISE,
                    onClick = { onPresetSelected(AmbientSoundPreset.WHITE_NOISE) }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.session_ambient_volume_label),
                        color = DeepPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = stringResource(
                            R.string.session_ambient_volume_value,
                            uiState.ambientVolume
                        ),
                        color = SoftPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Slider(
                    value = uiState.ambientVolume.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = SoftPurple,
                        activeTrackColor = SoftPurple,
                        inactiveTrackColor = VeryLightLavender
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SessionAmbientToggleCard(
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, VeryLightLavender)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!enabled) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(VeryLightLavender, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = SoftPurple,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.session_ambient_toggle_title),
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = stringResource(R.string.session_ambient_toggle_subtitle),
                    color = MutedText,
                    fontSize = 12.sp
                )
            }

            androidx.compose.material3.Switch(
                checked = enabled,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun AmbientPresetOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) VeryLightLavender else Color.White
        ),
        border = BorderStroke(1.dp, if (selected) SoftPurple else VeryLightLavender),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        if (selected) SoftPurple.copy(alpha = 0.12f) else VeryLightLavender,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Audiotrack,
                    contentDescription = null,
                    tint = if (selected) SoftPurple else Color(0xFFC7B0E0),
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = label,
                color = DeepPurple,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            if (selected) {
                Text(
                    text = stringResource(R.string.session_ambient_selected),
                    color = SoftPurple,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
