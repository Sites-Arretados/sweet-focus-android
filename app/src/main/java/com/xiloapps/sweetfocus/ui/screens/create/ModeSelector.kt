package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush as GraphicsBrush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
fun ModeSelector(
    selectedMode: SessionMode,
    onModeSelected: (SessionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(VeryLightLavender)
            .padding(4.dp)
            .testTag("mode_selector"),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ModeTab(
            mode = SessionMode.TIMER,
            selected = selectedMode == SessionMode.TIMER,
            icon = Icons.Rounded.Timer,
            label = stringResource(R.string.session_mode_timer),
            onClick = { onModeSelected(SessionMode.TIMER) },
            modifier = Modifier.weight(1f)
        )
        ModeTab(
            mode = SessionMode.STOPWATCH,
            selected = selectedMode == SessionMode.STOPWATCH,
            icon = Icons.Rounded.Alarm,
            label = stringResource(R.string.session_mode_stopwatch),
            onClick = { onModeSelected(SessionMode.STOPWATCH) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModeTab(
    mode: SessionMode,
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerModifier = if (selected) {
        modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                spotColor = SoftPurple.copy(alpha = 0.2f),
                ambientColor = SoftPurple.copy(alpha = 0.2f)
            )
            .background(
                brush = GraphicsBrush.linearGradient(
                    colors = listOf(SoftPurple, Color(0xFF9B6FC4))
                ),
                shape = RoundedCornerShape(12.dp)
            )
    } else {
        modifier.background(Color.Transparent, RoundedCornerShape(12.dp))
    }

    Row(
        modifier = containerModifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .height(44.dp)
            .testTag("mode_tab_${mode.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else Color(0xFF9C9B99),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color(0xFF9C9B99)
            )
        )
    }
}
