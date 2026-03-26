package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FrontHand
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
import androidx.compose.ui.res.stringResource
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.ProgressRing
import com.xiloapps.sweetfocus.ui.components.SweetFocusConfirmationDialog
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.delay

enum class TimerPhase {
    FOCUS, BREAK
}

@Composable
fun TimerScreen(
    subject: String = "Mathematics",
    mode: SessionMode = SessionMode.TIMER,
    focusMinutes: Int = 25,
    breakMinutes: Int = 5,
    totalFocusSessions: Int = 1,
    secondsPerMinute: Int = 60,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    onTimerFinished: (String, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onSessionStopped: () -> Unit = {}
) {
    val isStopwatch = mode == SessionMode.STOPWATCH
    var currentPhase by remember { mutableStateOf(TimerPhase.FOCUS) }
    var currentSession by remember { mutableIntStateOf(1) }

    val safeSecondsPerMinute = secondsPerMinute.coerceAtLeast(1)
    val focusSeconds = focusMinutes * safeSecondsPerMinute
    val breakSeconds = breakMinutes * safeSecondsPerMinute

    var remainingSeconds by remember {
        mutableIntStateOf(if (currentPhase == TimerPhase.FOCUS) focusSeconds else breakSeconds)
    }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }
    var isStarted by remember { mutableStateOf(false) }
    var showStopConfirmation by remember { mutableStateOf(false) }

    val isCompleted = !isStopwatch && remainingSeconds == 0
    val totalDurationSeconds = if (currentPhase == TimerPhase.FOCUS) focusSeconds else breakSeconds
    val hasProgress = if (isStopwatch) elapsedSeconds > 0 else remainingSeconds < totalDurationSeconds

    val statusLabel = when {
        isStopwatch && isRunning -> stringResource(R.string.timer_status_tracking)
        isStopwatch && isStarted -> stringResource(R.string.timer_status_paused)
        isStopwatch -> stringResource(R.string.timer_status_ready_stopwatch)
        isRunning -> {
            if (currentPhase == TimerPhase.FOCUS) {
                stringResource(R.string.timer_status_focusing)
            } else {
                stringResource(R.string.timer_status_break)
            }
        }
        isCompleted -> stringResource(R.string.timer_status_completed)
        isStarted -> stringResource(R.string.timer_status_paused)
        else -> stringResource(R.string.timer_status_ready)
    }

    // Primary Button Text logic
    val primaryButtonText = when {
        isRunning -> stringResource(R.string.btn_pause)
        isStarted -> stringResource(R.string.btn_resume)
        else -> stringResource(R.string.btn_start)
    }

    LaunchedEffect(isRunning, currentPhase, currentSession) {
        if (isRunning) {
            if (isStopwatch) {
                while (isRunning) {
                    delay(1000L)
                    elapsedSeconds += 1
                }
            } else {
                while (remainingSeconds > 0 && isRunning) {
                    delay(1000L)
                    remainingSeconds -= 1
                }
            }
        }
    }

    LaunchedEffect(isCompleted, currentPhase, currentSession) {
        if (!isStopwatch && isCompleted) {
            isRunning = false
            isStarted = false

            when (currentPhase) {
                TimerPhase.FOCUS -> {
                    if (currentSession < totalFocusSessions) {
                        delay(1000L)
                        currentPhase = TimerPhase.BREAK
                        remainingSeconds = breakSeconds
                        isRunning = true
                        isStarted = true
                    } else {
                        delay(1200L)
                        onTimerFinished(subject, focusMinutes, breakMinutes, totalFocusSessions)
                    }
                }
                TimerPhase.BREAK -> {
                    delay(1000L)
                    currentSession += 1
                    currentPhase = TimerPhase.FOCUS
                    remainingSeconds = focusSeconds
                    isRunning = true
                    isStarted = true
                }
            }
        }
    }

    if (showStopConfirmation) {
        SweetFocusConfirmationDialog(
            onDismissRequest = { showStopConfirmation = false },
            onConfirm = {
                showStopConfirmation = false
                isRunning = false
                isStarted = false
                if (isStopwatch) {
                    elapsedSeconds = 0
                } else {
                    currentPhase = TimerPhase.FOCUS
                    currentSession = 1
                    remainingSeconds = focusSeconds
                }
                onSessionStopped()
            },
            title = stringResource(R.string.stop_dialog_title),
            message = stringResource(R.string.stop_dialog_message),
            confirmButtonText = stringResource(R.string.btn_stop),
            cancelButtonText = stringResource(R.string.btn_keep_editing),
            icon = Icons.Rounded.FrontHand,
            isDestructive = true,
            confirmButtonTag = "confirm_stop_button"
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isStopwatch || currentPhase == TimerPhase.FOCUS) {
                        Text(
                            text = subject,
                            color = Color(0xFF7A4DA3),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.timer_relax_phase),
                            color = Color(0xFFB8A5CC),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    Text(
                        text = statusLabel.uppercase(),
                        color = if (isCompleted) Color(0xFF4CAF50) else Color(0xFFB8A5CC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.testTag("timer_status_label")
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                val progress = when {
                    isStopwatch -> 1f
                    totalDurationSeconds > 0 -> remainingSeconds.toFloat() / totalDurationSeconds.toFloat()
                    else -> 0f
                }
                ProgressRing(
                    progress = progress,
                    modifier = Modifier.size(280.dp)
                ) {
                    Text(
                        text = formatSecondsToTime(if (isStopwatch) elapsedSeconds else remainingSeconds),
                        color = Color(0xFF7A4DA3),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("timer_display_text")
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (!isStopwatch) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(totalFocusSessions) { index ->
                            SessionDot(
                                isActive = index + 1 == currentSession &&
                                    currentPhase == TimerPhase.FOCUS
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(
                            R.string.timer_session_progress,
                            currentSession,
                            totalFocusSessions
                        ),
                        color = Color(0xFFB8A5CC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.testTag("session_progress_label")
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }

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
                        text = stringResource(R.string.btn_stop),
                        onClick = {
                            if (!hasProgress || isCompleted) {
                                isRunning = false
                                isStarted = false
                                if (isStopwatch) {
                                    elapsedSeconds = 0
                                } else {
                                    currentPhase = TimerPhase.FOCUS
                                    currentSession = 1
                                    remainingSeconds = focusSeconds
                                }
                                onSessionStopped()
                            } else {
                                showStopConfirmation = true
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
