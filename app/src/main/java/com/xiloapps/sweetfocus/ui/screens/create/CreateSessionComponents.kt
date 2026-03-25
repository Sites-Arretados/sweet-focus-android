package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush as GraphicsBrush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.ui.theme.*

@Composable
fun CreateSessionBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Simple mesh-like gradient approximation with radial gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.25f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(VeryLightLavender.copy(alpha = 0.2f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.8f, 0.2f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(Lilac.copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.75f, 0.7f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    GraphicsBrush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.8f)
                    )
                )
        )

        content()
    }
}

@Composable
fun CreateSessionHeader(
    onBack: () -> Unit,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(VeryLightLavender)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.btn_cancel),
                tint = SoftPurple,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.create_session_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPurple
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF9C9B99)
                )
            )
        }
    }
}

@Composable
fun SessionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = SoftPurple.copy(alpha = 0.1f),
                ambientColor = SoftPurple.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun CardHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(VeryLightLavender),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SoftPurple,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SoftPurple
            )
        )
    }
}

@Composable
fun SubjectInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = stringResource(R.string.subject_placeholder),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFB8A5CC),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .border(1.5.dp, Color(0xFFE0D6EC), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = SoftPurple
        ),
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = Color(0xFFB8A5CC),
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true
    )
}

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

@Composable
fun StepperControl(
    label: String,
    value: Int,
    unit: String,
    testTagPrefix: String,
    onValueChange: (Int) -> Unit,
    containerColor: Color,
    borderColor: Color,
    maxValue: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF9C9B99)
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                StepperButton(
                    icon = Icons.Rounded.Remove,
                    onClick = { if (value > 1) onValueChange(value - 1) },
                    borderColor = borderColor,
                    size = 32.dp,
                    modifier = Modifier.testTag("${testTagPrefix}_minus")
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftPurple
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("${testTagPrefix}_value")
                )
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                StepperButton(
                    icon = Icons.Rounded.Add,
                    onClick = {
                        if (value < maxValue) {
                            onValueChange(value + 1)
                        }
                    },
                    borderColor = borderColor,
                    size = 32.dp,
                    modifier = Modifier.testTag("${testTagPrefix}_plus")
                )
            }
        }
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB8A5CC)
            )
        )
    }
}

@Composable
fun SessionStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(VeryLightLavender)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperButton(
            icon = Icons.Rounded.Remove,
            onClick = { if (value > 1) onValueChange(value - 1) },
            borderColor = Color(0xFFE0D6EC),
            modifier = Modifier.testTag("sessions_minus")
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftPurple
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("sessions_value")
                    )
                }
                Text(
                    text = stringResource(R.string.sessions_unit),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFB8A5CC)
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
            }
        }
        StepperButton(
            icon = Icons.Rounded.Add,
            onClick = { onValueChange(value + 1) },
            borderColor = Color(0xFFE0D6EC),
            modifier = Modifier.testTag("sessions_plus")
        )
    }
}

@Composable
fun StepperButton(
    icon: ImageVector,
    onClick: () -> Unit,
    borderColor: Color,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .requiredSize(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = SoftPurple,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun SessionSummaryBar(
    totalTimeFormatted: String,
    details: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(VeryLightLavender.copy(alpha = 0.4f))
            .border(1.dp, VeryLightLavender, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = Lilac,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.session_summary_bar_total, totalTimeFormatted, details),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SoftPurple
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}

@Composable
fun StopwatchTipBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(VeryLightLavender.copy(alpha = 0.4f))
            .border(1.dp, VeryLightLavender, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) {}
            .testTag("stopwatch_tip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = Lilac,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.stopwatch_tip),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = SoftPurple
            ),
            textAlign = TextAlign.Center
        )
    }
}
