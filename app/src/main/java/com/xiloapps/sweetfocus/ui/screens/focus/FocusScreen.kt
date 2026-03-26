package com.xiloapps.sweetfocus.ui.screens.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.components.HomeBottomNavigation
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.screens.timer.TimerScreen
import com.xiloapps.sweetfocus.ui.theme.Lilac
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender

@Composable
fun FocusScreen(
    activeSession: StudySessionConfig?,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    onCreateSession: () -> Unit = {},
    onSessionFinished: (String, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onSessionStopped: () -> Unit = {}
) {
    val startableSession = activeSession?.takeIf { it.isValid }

    if (startableSession == null) {
        FocusIdleScreen(
            currentRoute = currentRoute,
            onNavigate = onNavigate,
            onCreateSession = onCreateSession
        )
    } else {
        key(startableSession) {
            TimerScreen(
                subject = startableSession.subject,
                mode = startableSession.mode,
                focusMinutes = startableSession.focusMinutes,
                breakMinutes = startableSession.breakMinutes,
                totalFocusSessions = startableSession.totalFocusSessions,
                currentRoute = currentRoute ?: SweetFocusDestinations.FOCUS,
                onNavigate = onNavigate,
                onTimerFinished = onSessionFinished,
                onSessionStopped = onSessionStopped
            )
        }
    }
}

@Composable
private fun FocusIdleScreen(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onCreateSession: () -> Unit
) {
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
                        colors = listOf(Color(0xFFF8C8DC).copy(alpha = 0.25f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(0.2f, 0.15f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE8D5F5).copy(alpha = 0.2f), Color.Transparent),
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
                    .padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .testTag("focus_idle_illustration"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .background(VeryLightLavender.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(VeryLightLavender.copy(alpha = 0.4f))
                    )
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = null,
                        tint = Lilac,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Column(
                    modifier = Modifier.padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.focus_idle_title),
                        color = Color(0xFF5B2D8E),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("focus_idle_title")
                    )
                    Text(
                        text = stringResource(R.string.focus_idle_message),
                        color = Color(0xFF9C9B99),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("focus_idle_message")
                    )
                }

                PrimaryButton(
                    text = stringResource(R.string.focus_idle_cta),
                    onClick = onCreateSession,
                    icon = Icons.Rounded.Add,
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .testTag("focus_idle_cta")
                )
            }
        }
    }
}
