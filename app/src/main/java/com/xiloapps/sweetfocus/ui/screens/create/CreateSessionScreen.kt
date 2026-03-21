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
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.components.SweetFocusConfirmationDialog
import com.xiloapps.sweetfocus.ui.theme.SoftPink
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
fun CreateSessionScreen(
    onStartFocus: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit = {}
) {
    var subject by remember { mutableStateOf("") }
    var focusMinutes by remember { mutableIntStateOf(25) }
    var breakMinutes by remember { mutableIntStateOf(5) }
    var totalFocusSessions by remember { mutableIntStateOf(3) } // Design shows 3
    
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasChanges = subject.isNotEmpty() || focusMinutes != 25 || breakMinutes != 5 || totalFocusSessions != 3

    val handleBack = {
        if (hasChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleBack)

    val totalMinutes = (totalFocusSessions * focusMinutes) + ((totalFocusSessions - 1).coerceAtLeast(0) * breakMinutes)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val totalTimeFormatted = if (hours > 0) "${hours}h ${minutes}min" else "${minutes}min"
    val summaryDetails = "$totalFocusSessions × ${focusMinutes}min focus + ${if (totalFocusSessions > 1) (totalFocusSessions - 1) else 0} × ${breakMinutes}min break"

    if (showDiscardDialog) {
        SweetFocusConfirmationDialog(
            onDismissRequest = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            title = "Discard session setup?",
            message = "Your changes won't be saved.",
            confirmButtonText = "Discard",
            cancelButtonText = "Keep editing",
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CreateSessionHeader(onBack = handleBack)

                // Subject Card
                SessionCard {
                    CardHeader(icon = Icons.AutoMirrored.Rounded.MenuBook, title = "Subject")
                    SubjectInput(
                        value = subject,
                        onValueChange = { subject = it },
                        modifier = Modifier.testTag("subject_input")
                    )
                }

                // Duration Card
                SessionCard {
                    CardHeader(icon = Icons.Rounded.Timer, title = "Duration")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StepperControl(
                            label = "Focus",
                            value = focusMinutes,
                            unit = "minutes",
                            onValueChange = { focusMinutes = it },
                            containerColor = SoftPink.copy(alpha = 0.4f), // Approximating #FFEAF4
                            borderColor = SoftPink,
                            modifier = Modifier.weight(1f).testTag("focus_stepper")
                        )
                        StepperControl(
                            label = "Break",
                            value = breakMinutes,
                            unit = "minutes",
                            onValueChange = { breakMinutes = it },
                            containerColor = VeryLightLavender,
                            borderColor = VeryLightLavender,
                            modifier = Modifier.weight(1f).testTag("break_stepper")
                        )
                    }
                }

                // Sessions Card
                SessionCard {
                    CardHeader(icon = Icons.Rounded.Repeat, title = "Sessions")
                    SessionStepper(
                        value = totalFocusSessions,
                        onValueChange = { totalFocusSessions = it },
                        modifier = Modifier.testTag("sessions_stepper")
                    )
                }

                // Summary Bar
                SessionSummaryBar(
                    totalTimeFormatted = totalTimeFormatted,
                    details = summaryDetails,
                    modifier = Modifier.testTag("session_summary")
                )

                // Button Group
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryButton(
                        text = "Start Session",
                        onClick = {
                            val sub = subject.ifBlank { "Deep Focus" }
                            onStartFocus(sub, focusMinutes, breakMinutes, totalFocusSessions)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_focus_button")
                    )
                    SecondaryButton(
                        text = "Cancel",
                        onClick = handleBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp) // Design shows 40dp for cancel button
                            .testTag("cancel_button")
                    )
                }
                
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
