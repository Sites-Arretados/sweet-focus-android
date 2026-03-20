package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.ProgressRing
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    subject: String = "Mathematics",
    focusMinutes: Int = 25,
    breakMinutes: Int = 5,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    onTimerFinished: (String, Int, Int) -> Unit = { _, _, _ -> }
) {
    // Timer State
    val totalDurationSeconds = focusMinutes * 60
    var remainingSeconds by remember(totalDurationSeconds) { mutableIntStateOf(totalDurationSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var isStarted by remember { mutableStateOf(false) }
    var showStopConfirmation by remember { mutableStateOf(false) }

    val isCompleted = remainingSeconds == 0
    val hasProgress = remainingSeconds < totalDurationSeconds

    // Status Label logic
    val statusLabel = when {
        isCompleted -> "Completed"
        isRunning -> "Focusing"
        isStarted -> "Paused"
        else -> "Ready to focus"
    }

    // Primary Button Text logic
    val primaryButtonText = when {
        isRunning -> "Pause"
        isStarted -> "Resume"
        else -> "Start"
    }

    // Countdown Logic
    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (remainingSeconds > 0 && isRunning) {
                delay(1000L)
                remainingSeconds -= 1
            }
        }
    }

    // Completion Handling
    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            isRunning = false
            isStarted = false
            delay(1200L)
            onTimerFinished(subject, focusMinutes, breakMinutes)
        }
    }

    if (showStopConfirmation) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text(text = "Stop Session?", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Are you sure you want to stop this session? Your progress will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isRunning = false
                        isStarted = false
                        remainingSeconds = totalDurationSeconds
                    },
                    modifier = Modifier.testTag("confirm_stop_button")
                ) {
                    Text("Stop", color = Color(0xFFF8C8DC))
                }
            },
            dismissButton = {
                TextButton(onClick = { }) {
                    Text("Cancel", color = Color(0xFF7A4DA3))
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Simplified background gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.15f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.8f, 0.2f)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                HomeBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Top Section
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = subject,
                        color = Color(0xFF7A4DA3),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = statusLabel.uppercase(),
                        color = if (isCompleted) Color(0xFF4CAF50) else Color(0xFFB8A5CC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.testTag("timer_status_label")
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Progress Ring with Timer
                val progress = remainingSeconds.toFloat() / totalDurationSeconds.toFloat()
                ProgressRing(
                    progress = progress,
                    modifier = Modifier.size(280.dp)
                ) {
                    Text(
                        text = formatSecondsToTime(remainingSeconds),
                        color = Color(0xFF7A4DA3),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("timer_display_text")
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Session Progress Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SessionDot(isActive = true)
                    SessionDot(isActive = false)
                    SessionDot(isActive = false)
                    SessionDot(isActive = false)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Session 1 of 4",
                    color = Color(0xFFB8A5CC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TimerButton(
                        text = primaryButtonText,
                        onClick = { 
                            if (!isCompleted) {
                                if (!isStarted) isStarted = true
                                isRunning = !isRunning
                            }
                        },
                        containerColor = Color(0xFFF1ECFF),
                        contentColor = Color(0xFF7A4DA3),
                        borderColor = Color(0xFFE0D4F0),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("primary_timer_button")
                    )
                    TimerButton(
                        text = "Stop",
                        onClick = {
                            if (!hasProgress || isCompleted) {
                                isRunning = false
                                isStarted = false
                                remainingSeconds = totalDurationSeconds
                            }
                        },
                        containerColor = Color(0xFFFFEAF4),
                        contentColor = Color(0xFFF8C8DC),
                        borderColor = Color(0xFFF8C8DC).copy(alpha = 0.3f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stop_timer_button")
                    )
                }
            }
        }
    }
}

private fun formatSecondsToTime(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

@Composable
private fun SessionDot(isActive: Boolean) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(if (isActive) Color(0xFF7A4DA3) else Color(0xFFE8D5F5))
            .then(
                if (!isActive) Modifier.border(1.dp, Color(0xFFCFA5FF), CircleShape)
                else Modifier
            )
    )
}

@Composable
private fun TimerButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(54.dp)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TimerScreenPreview() {
    SweetFocusTheme {
        TimerScreen()
    }
}
