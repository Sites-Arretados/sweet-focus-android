package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionAmbientAudioPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.AndroidSessionTransitionFeedbackPlayer
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionCoordinator
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionController
import com.xiloapps.sweetfocus.data.sessionimmersion.SharedPreferencesSessionImmersionStore
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.ProgressRing
import com.xiloapps.sweetfocus.ui.components.SessionAmbientSoundSheet
import com.xiloapps.sweetfocus.ui.components.SweetFocusConfirmationDialog
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.delay

enum class TimerPhase {
    FOCUS, BREAK
}

private enum class AdvanceTarget {
    BREAK, FOCUS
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
    onSessionStopped: () -> Unit = {},
    sessionImmersionController: SessionImmersionController? = null,
    analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled()
) {
    val context = LocalContext.current
    val resolvedSessionImmersionController = sessionImmersionController ?: remember(context) {
        SessionImmersionCoordinator(
            store = SharedPreferencesSessionImmersionStore(context),
            ambientAudioPlayer = AndroidSessionAmbientAudioPlayer(context),
            feedbackPlayer = AndroidSessionTransitionFeedbackPlayer(context)
        )
    }
    val immersionState by resolvedSessionImmersionController.uiState.collectAsState()

    BackHandler {
        onNavigate(SweetFocusDestinations.HOME)
    }

    val isStopwatch = mode == SessionMode.STOPWATCH
    val safeSecondsPerMinute = secondsPerMinute.coerceAtLeast(1)
    val focusSeconds = focusMinutes * safeSecondsPerMinute
    val breakSeconds = breakMinutes * safeSecondsPerMinute
    val sourceScreen = currentRoute ?: SweetFocusDestinations.FOCUS
    val sessionConfig = remember(subject, mode, focusMinutes, breakMinutes, totalFocusSessions) {
        StudySessionConfig.createOrNull(
            subject = subject,
            mode = mode,
            focusMinutes = focusMinutes,
            breakMinutes = breakMinutes,
            totalFocusSessions = totalFocusSessions
        )
    }
    var currentPhase by rememberSaveable { mutableStateOf(TimerPhase.FOCUS) }
    var currentSession by rememberSaveable { mutableIntStateOf(1) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(focusSeconds) }
    var elapsedSeconds by rememberSaveable { mutableIntStateOf(0) }
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var isStarted by rememberSaveable { mutableStateOf(false) }
    var showStopConfirmation by rememberSaveable { mutableStateOf(false) }
    var showAdvancePrompt by rememberSaveable { mutableStateOf(false) }
    var pendingAdvanceTargetName by rememberSaveable { mutableStateOf<String?>(null) }
    var completionActionHandled by rememberSaveable { mutableStateOf(false) }
    var showAmbientSheet by rememberSaveable { mutableStateOf(false) }

    fun advanceToNextPhase(target: AdvanceTarget) {
        when (target) {
            AdvanceTarget.BREAK -> {
                analytics.trackFocusCompleted(sourceScreen, focusMinutes)
                analytics.trackBreakStarted(sourceScreen)
                currentPhase = TimerPhase.BREAK
                remainingSeconds = breakSeconds
            }
            AdvanceTarget.FOCUS -> {
                analytics.trackBreakCompleted(sourceScreen)
                currentSession += 1
                currentPhase = TimerPhase.FOCUS
                remainingSeconds = focusSeconds
            }
        }
        isRunning = true
        isStarted = true
        showAdvancePrompt = false
        pendingAdvanceTargetName = null
        completionActionHandled = false
    }

    val totalDurationSeconds = if (currentPhase == TimerPhase.FOCUS) focusSeconds else breakSeconds
    val hasProgress = if (isStopwatch) elapsedSeconds > 0 else remainingSeconds < totalDurationSeconds
    val isCompleted = !isStopwatch && remainingSeconds == 0 && !showAdvancePrompt

    val statusLabel = when {
        isStopwatch && isRunning -> stringResource(R.string.timer_status_tracking)
        isStopwatch && isStarted -> stringResource(R.string.timer_status_paused)
        isStopwatch -> stringResource(R.string.timer_status_ready_stopwatch)
        showAdvancePrompt -> stringResource(R.string.timer_status_transition_pending)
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

    val primaryButtonText = when {
        isRunning -> stringResource(R.string.btn_pause)
        isStarted -> stringResource(R.string.btn_resume)
        else -> stringResource(R.string.btn_start)
    }

    LaunchedEffect(
        isRunning,
        currentPhase,
        currentSession,
        immersionState.ambientEnabled,
        immersionState.ambientSoundPreset,
        immersionState.ambientVolume
    ) {
        if (isRunning) {
            resolvedSessionImmersionController.startAmbient()
        } else {
            resolvedSessionImmersionController.stopAmbient()
        }
    }

    LaunchedEffect(isRunning, isStopwatch, currentPhase, currentSession) {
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

    LaunchedEffect(
        isCompleted,
        currentPhase,
        currentSession,
        immersionState.autoAdvancePhases
    ) {
        if (!isStopwatch && isCompleted && !completionActionHandled) {
            completionActionHandled = true
            isRunning = false
            isStarted = false
            resolvedSessionImmersionController.stopAmbient()

            val nextTarget = when (currentPhase) {
                TimerPhase.FOCUS -> {
                    if (currentSession < totalFocusSessions) AdvanceTarget.BREAK else null
                }
                TimerPhase.BREAK -> AdvanceTarget.FOCUS
            }

            if (nextTarget == null) {
                analytics.trackFocusCompleted(sourceScreen, focusMinutes)
                analytics.trackSessionCompleted(sourceScreen, focusMinutes, currentSession)
                resolvedSessionImmersionController.playCompletionFeedback()
                delay(900L)
                onTimerFinished(subject, focusMinutes, breakMinutes, totalFocusSessions)
            } else {
                resolvedSessionImmersionController.playTransitionFeedback()
                if (immersionState.autoAdvancePhases) {
                    delay(550L)
                    advanceToNextPhase(nextTarget)
                } else {
                    pendingAdvanceTargetName = nextTarget.name
                    showAdvancePrompt = true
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
                showAdvancePrompt = false
                pendingAdvanceTargetName = null
                completionActionHandled = false
                if (isStopwatch) {
                    analytics.trackStopwatchCompleted(sourceScreen)
                    elapsedSeconds = 0
                } else {
                    analytics.trackTimerCanceled(sourceScreen, mode)
                    currentPhase = TimerPhase.FOCUS
                    currentSession = 1
                    remainingSeconds = focusSeconds
                }
                resolvedSessionImmersionController.stopAmbient()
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

    if (showAdvancePrompt) {
        val nextTarget = pendingAdvanceTargetName?.let { runCatching { AdvanceTarget.valueOf(it) }.getOrNull() }
        val promptTitle = when (nextTarget) {
            AdvanceTarget.BREAK -> stringResource(R.string.session_focus_complete_title)
            AdvanceTarget.FOCUS -> stringResource(R.string.session_break_complete_title)
            null -> stringResource(R.string.session_focus_complete_title)
        }
        val promptMessage = when (nextTarget) {
            AdvanceTarget.BREAK -> stringResource(R.string.session_focus_complete_message)
            AdvanceTarget.FOCUS -> stringResource(R.string.session_break_complete_message)
            null -> stringResource(R.string.session_focus_complete_message)
        }
        val primaryActionText = when (nextTarget) {
            AdvanceTarget.BREAK -> stringResource(R.string.session_start_break_cta)
            AdvanceTarget.FOCUS -> stringResource(R.string.session_start_focus_cta)
            null -> stringResource(R.string.session_start_break_cta)
        }
        val secondaryActionText = stringResource(R.string.btn_cancel)
        val note = stringResource(
            R.string.session_auto_advance_note,
            stringResource(if (immersionState.autoAdvancePhases) R.string.session_auto_advance_on else R.string.session_confirm_first)
        )

        SessionPhaseAdvanceDialog(
            title = promptTitle,
            message = promptMessage,
            note = note,
            primaryActionText = primaryActionText,
            secondaryActionText = secondaryActionText,
            onPrimaryAction = {
                advanceToNextPhase(nextTarget ?: AdvanceTarget.BREAK)
            },
            onSecondaryAction = {
                showAdvancePrompt = false
            }
        )
    }

    if (showAmbientSheet) {
        SessionAmbientSoundSheet(
            uiState = immersionState,
            onDismiss = { showAmbientSheet = false },
            onAmbientEnabledChange = { enabled ->
                resolvedSessionImmersionController.setAmbientEnabled(enabled)
                if (!enabled) {
                    resolvedSessionImmersionController.stopAmbient()
                } else if (isRunning) {
                    resolvedSessionImmersionController.startAmbient()
                }
            },
            onPresetSelected = { preset ->
                resolvedSessionImmersionController.setAmbientSoundPreset(preset)
                if (isRunning && immersionState.ambientEnabled) {
                    resolvedSessionImmersionController.startAmbient()
                }
            },
            onVolumeChange = { volume ->
                resolvedSessionImmersionController.setAmbientVolume(volume)
                if (isRunning && immersionState.ambientEnabled) {
                    resolvedSessionImmersionController.startAmbient()
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(0.2f, 0.15f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(0.8f, 0.2f)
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SessionInfoChip(
                            text = if (currentPhase == TimerPhase.FOCUS) {
                                stringResource(R.string.session_phase_focus)
                            } else {
                                stringResource(R.string.session_phase_break)
                            },
                            backgroundColor = Color(0xFFF1ECFF),
                            contentColor = Color(0xFF7A4DA3)
                        )
                        SessionInfoChip(
                            text = if (immersionState.ambientEnabled) {
                                stringResource(immersionState.ambientSoundPreset.labelRes)
                            } else {
                                stringResource(R.string.session_ambient_off)
                            },
                            backgroundColor = Color.White,
                            contentColor = if (immersionState.ambientEnabled) Color(0xFF7A4DA3) else Color(0xFF9C9B99),
                            onClick = { showAmbientSheet = true }
                        )
                    }

                    Text(
                        text = subject,
                        color = Color(0xFF7A4DA3),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = statusLabel.uppercase(),
                        color = if (isCompleted) Color(0xFF4CAF50) else Color(0xFFB8A5CC),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("timer_status_label")
                    )

                    if (!isStopwatch) {
                        Text(
                            text = stringResource(
                                R.string.timer_cycle_label,
                                currentSession,
                                totalFocusSessions
                            ),
                            color = Color(0xFF9C9B99),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("timer_cycle_label")
                        )
                    }
                }

                val progress = when {
                    isStopwatch -> 1f
                    totalDurationSeconds > 0 -> remainingSeconds.toFloat() / totalDurationSeconds.toFloat()
                    else -> 0f
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 350),
                    label = "timer_progress"
                )

                Box(
                    modifier = Modifier.size(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProgressRing(
                        progress = animatedProgress,
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 10.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatSecondsToTime(if (isStopwatch) elapsedSeconds else remainingSeconds),
                                color = Color(0xFF7A4DA3),
                                fontSize = 50.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("timer_display_text")
                            )
                            if (!isStopwatch) {
                                Text(
                                    text = if (currentPhase == TimerPhase.FOCUS) {
                                        stringResource(R.string.timer_focus_phase_detail)
                                    } else {
                                        stringResource(R.string.timer_break_phase_detail)
                                    },
                                    color = Color(0xFFB8A5CC),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                if (!isStopwatch) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(totalFocusSessions) { index ->
                            SessionDot(
                                isActive = index + 1 == currentSession &&
                                    currentPhase == TimerPhase.FOCUS
                            )
                            if (index < totalFocusSessions - 1) {
                                Spacer(modifier = Modifier.size(8.dp))
                            }
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.timer_session_progress,
                            currentSession,
                            totalFocusSessions
                        ),
                        color = Color(0xFFB8A5CC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                        modifier = Modifier.testTag("session_progress_label")
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.session_next_phase_title),
                                color = Color(0xFF7A4DA3),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (currentPhase == TimerPhase.FOCUS) {
                                    stringResource(R.string.session_next_break_summary)
                                } else {
                                    stringResource(R.string.session_next_focus_summary)
                                },
                                color = Color(0xFF9C9B99),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = stringResource(
                                    R.string.session_auto_advance_state,
                                    if (immersionState.autoAdvancePhases) {
                                        stringResource(R.string.session_auto_advance_on)
                                    } else {
                                        stringResource(R.string.session_confirm_first)
                                    }
                                ),
                                color = Color(0xFFB08ADE),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimerButton(
                        text = primaryButtonText,
                        onClick = {
                            if (!showAdvancePrompt) {
                                if (isCompleted && pendingAdvanceTargetName != null) {
                                    val pendingTarget = pendingAdvanceTargetName?.let {
                                        runCatching { AdvanceTarget.valueOf(it) }.getOrNull()
                                    }
                                    if (pendingTarget != null) {
                                        advanceToNextPhase(pendingTarget)
                                    }
                                    return@TimerButton
                                }
                                if (!isStarted) {
                                    sessionConfig?.let { analytics.trackSessionStarted(it, sourceScreen) }
                                    isStarted = true
                                }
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
                                showAdvancePrompt = false
                                pendingAdvanceTargetName = null
                                completionActionHandled = false
                                if (isStopwatch) {
                                    elapsedSeconds = 0
                                } else {
                                    currentPhase = TimerPhase.FOCUS
                                    currentSession = 1
                                    remainingSeconds = focusSeconds
                                }
                                resolvedSessionImmersionController.stopAmbient()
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

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun SessionInfoChip(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    onClick: (() -> Unit)? = null
) {
    FilterChip(
        selected = true,
        onClick = onClick ?: {},
        label = {
            Text(
                text = text,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = backgroundColor,
            selectedLabelColor = contentColor
        ),
        border = null,
        modifier = Modifier.testTag("session_chip_$text")
    )
}

@Preview(showBackground = true)
@Composable
fun TimerScreenPreview() {
    SweetFocusTheme {
        TimerScreen()
    }
}
