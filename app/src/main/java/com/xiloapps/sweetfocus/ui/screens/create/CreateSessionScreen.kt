package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.theme.*

import androidx.compose.ui.platform.testTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSessionScreen(
    onStartFocus: (String, Int, Int, Int) -> Unit,
    onBack: () -> Unit = {}
) {
    var subject by remember { mutableStateOf("") }
    var focusMinutes by remember { mutableStateOf("25") }
    var breakMinutes by remember { mutableStateOf("5") }
    var totalFocusSessions by remember { mutableStateOf("1") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFBFF))
    ) {
        // Background gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(SoftPink.copy(alpha = 0.1f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.8f, 0.2f)
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "New Session",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SoftPurple
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = SoftPurple
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Subject Input
                InputField(
                    label = "What are you focusing on?",
                    value = subject,
                    onValueChange = { subject = it },
                    placeholder = "e.g. Mathematics, Design, Reading",
                    testTag = "subject_input"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Focus Time Input
                    InputField(
                        label = "Focus (min)",
                        value = focusMinutes,
                        onValueChange = { if (it.all { char -> char.isDigit() }) focusMinutes = it },
                        placeholder = "25",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "focus_input"
                    )

                    // Break Time Input
                    InputField(
                        label = "Break (min)",
                        value = breakMinutes,
                        onValueChange = { if (it.all { char -> char.isDigit() }) breakMinutes = it },
                        placeholder = "5",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "break_input"
                    )
                }

                // Total Focus Sessions Input
                InputField(
                    label = "Focus Sessions",
                    value = totalFocusSessions,
                    onValueChange = { if (it.all { char -> char.isDigit() }) totalFocusSessions = it },
                    placeholder = "1",
                    keyboardType = KeyboardType.Number,
                    testTag = "sessions_input"
                )

                Spacer(modifier = Modifier.weight(1f))

                PrimaryButton(
                    text = "Start Focus",
                    onClick = {
                        val fMins = focusMinutes.toIntOrNull() ?: 25
                        val bMins = breakMinutes.toIntOrNull() ?: 5
                        val tSessions = totalFocusSessions.toIntOrNull() ?: 1
                        val sub = subject.ifBlank { "Deep Focus" }
                        onStartFocus(sub, fMins, bMins, tSessions)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_focus_button")
                )
            }
        }
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String = ""
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = TextSecondary.copy(alpha = 0.5f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SoftPurple,
                unfocusedBorderColor = VeryLightLavender,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = SoftPurple
            ),
            singleLine = true
        )
    }
}
