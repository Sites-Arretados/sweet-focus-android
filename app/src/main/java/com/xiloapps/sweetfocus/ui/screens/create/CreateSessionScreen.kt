package com.xiloapps.sweetfocus.ui.screens.create

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.components.SweetFocusConfirmationDialog
import com.xiloapps.sweetfocus.ui.theme.SoftPink
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

private val DurationStepperCompactWidth = 304.dp

@Composable
fun CreateSessionScreen(
    onStartSession: (StudySessionConfig) -> Unit,
    onBack: () -> Unit = {},
    initialSubject: String = "",
    initialMode: SessionMode = SessionMode.TIMER,
    initialFocusMinutes: Int = 25,
    initialBreakMinutes: Int = 5,
    initialTotalFocusSessions: Int = 3
) {
    var subject by remember(initialSubject) { mutableStateOf(initialSubject) }
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var focusMinutes by remember(initialFocusMinutes) { mutableIntStateOf(initialFocusMinutes) }
    var breakMinutes by remember(initialBreakMinutes) { mutableIntStateOf(initialBreakMinutes) }
    var totalFocusSessions by remember(initialTotalFocusSessions) {
        mutableIntStateOf(initialTotalFocusSessions)
    }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasChanges = subject != initialSubject ||
        mode != initialMode ||
        focusMinutes != initialFocusMinutes ||
        breakMinutes != initialBreakMinutes ||
        totalFocusSessions != initialTotalFocusSessions

    val handleBack = {
        if (hasChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleBack)

    val totalMinutes =
        (totalFocusSessions * focusMinutes) +
            ((totalFocusSessions - 1).coerceAtLeast(0) * breakMinutes)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    val totalTimeFormatted = if (hours > 0) {
        stringResource(R.string.time_format_h_m, hours, minutes)
    } else {
        stringResource(R.string.time_format_m, minutes)
    }

    val summaryDetails = stringResource(
        R.string.session_summary_details,
        totalFocusSessions,
        focusMinutes,
        if (totalFocusSessions > 1) (totalFocusSessions - 1) else 0,
        breakMinutes
    )
    val subtitle = stringResource(
        if (mode == SessionMode.TIMER) {
            R.string.create_session_subtitle
        } else {
            R.string.create_session_stopwatch_subtitle
        }
    )
    val trimmedSubject = subject.trim()
    val isSubjectValid = trimmedSubject.length >= 2

    if (showDiscardDialog) {
        SweetFocusConfirmationDialog(
            onDismissRequest = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            title = stringResource(R.string.discard_dialog_title),
            message = stringResource(R.string.discard_dialog_message),
            confirmButtonText = stringResource(R.string.btn_discard),
            cancelButtonText = stringResource(R.string.btn_keep_editing),
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            confirmButtonTag = "confirm_discard_button",
            cancelButtonTag = "discard_cancel_button"
        )
    }

    CreateSessionBackground {
        Scaffold(
            containerColor = Color.Transparent,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                CreateSessionHeader(
                    onBack = handleBack,
                    subtitle = subtitle
                )

                ModeSelector(
                    selectedMode = mode,
                    onModeSelected = { mode = it }
                )

                SessionCard {
                    CardHeader(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = stringResource(R.string.subject_label)
                    )
                    SubjectInput(
                        value = subject,
                        onValueChange = { subject = it },
                        modifier = Modifier.testTag("subject_input")
                    )
                }

                if (mode == SessionMode.TIMER) {
                    SessionCard {
                        CardHeader(
                            icon = Icons.Rounded.Timer,
                            title = stringResource(R.string.duration_label)
                        )
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (this.maxWidth < DurationStepperCompactWidth) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StepperControl(
                                        label = stringResource(R.string.focus_label),
                                        value = focusMinutes,
                                        unit = stringResource(R.string.minutes_unit),
                                        testTagPrefix = "focus",
                                        onValueChange = { focusMinutes = it },
                                        containerColor = SoftPink.copy(alpha = 0.4f),
                                        borderColor = SoftPink,
                                        maxValue = StudySessionConfig.MAX_DURATION_MINUTES,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("focus_stepper")
                                    )
                                    StepperControl(
                                        label = stringResource(R.string.break_label),
                                        value = breakMinutes,
                                        unit = stringResource(R.string.minutes_unit),
                                        testTagPrefix = "break",
                                        onValueChange = { breakMinutes = it },
                                        containerColor = VeryLightLavender,
                                        borderColor = VeryLightLavender,
                                        maxValue = StudySessionConfig.MAX_DURATION_MINUTES,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("break_stepper")
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StepperControl(
                                        label = stringResource(R.string.focus_label),
                                        value = focusMinutes,
                                        unit = stringResource(R.string.minutes_unit),
                                        testTagPrefix = "focus",
                                        onValueChange = { focusMinutes = it },
                                        containerColor = SoftPink.copy(alpha = 0.4f),
                                        borderColor = SoftPink,
                                        maxValue = StudySessionConfig.MAX_DURATION_MINUTES,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("focus_stepper")
                                    )
                                    StepperControl(
                                        label = stringResource(R.string.break_label),
                                        value = breakMinutes,
                                        unit = stringResource(R.string.minutes_unit),
                                        testTagPrefix = "break",
                                        onValueChange = { breakMinutes = it },
                                        containerColor = VeryLightLavender,
                                        borderColor = VeryLightLavender,
                                        maxValue = StudySessionConfig.MAX_DURATION_MINUTES,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("break_stepper")
                                    )
                                }
                            }
                        }
                    }

                    SessionCard {
                        CardHeader(
                            icon = Icons.Rounded.Repeat,
                            title = stringResource(R.string.sessions_label)
                        )
                        SessionStepper(
                            value = totalFocusSessions,
                            onValueChange = { totalFocusSessions = it },
                            modifier = Modifier.testTag("sessions_stepper")
                        )
                    }

                    SessionSummaryBar(
                        totalTimeFormatted = totalTimeFormatted,
                        details = summaryDetails,
                        modifier = Modifier.testTag("session_summary")
                    )
                } else {
                    StopwatchTipBar()
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrimaryButton(
                        text = stringResource(R.string.btn_start_session),
                        onClick = {
                            if (!isSubjectValid) return@PrimaryButton
                            onStartSession(
                                StudySessionConfig(
                                    subject = trimmedSubject,
                                    mode = mode,
                                    focusMinutes = focusMinutes,
                                    breakMinutes = breakMinutes,
                                    totalFocusSessions = totalFocusSessions
                                )
                            )
                        },
                        enabled = isSubjectValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_focus_button")
                    )
                    SecondaryButton(
                        text = stringResource(R.string.btn_cancel),
                        onClick = handleBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cancel_button")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
