package com.xiloapps.sweetfocus.ui.screens.focus

import androidx.compose.runtime.Composable
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionController
import com.xiloapps.sweetfocus.data.sessionruntime.SessionRuntimeController
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.screens.timer.TimerScreen

@Composable
fun FocusScreen(
    activeSession: StudySessionConfig?,
    currentRoute: String? = null,
    onNavigate: (String) -> Unit = {},
    onCreateSession: () -> Unit = {},
    onSessionFinished: (String, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onSessionStopped: () -> Unit = {},
    sessionRuntimeController: SessionRuntimeController? = null,
    sessionImmersionController: SessionImmersionController? = null
) {
    val startableSession = activeSession?.takeIf { it.isValid }

    if (startableSession == null) {
        FocusIdleState(
            currentRoute = currentRoute,
            onNavigate = onNavigate,
            onCreateSession = onCreateSession
        )
    } else {
        TimerScreen(
            subject = startableSession.subject,
            mode = startableSession.mode,
            focusMinutes = startableSession.focusMinutes,
            breakMinutes = startableSession.breakMinutes,
            totalFocusSessions = startableSession.totalFocusSessions,
            currentRoute = currentRoute ?: SweetFocusDestinations.FOCUS,
            onNavigate = onNavigate,
            onTimerFinished = onSessionFinished,
            onSessionStopped = onSessionStopped,
            sessionRuntimeController = sessionRuntimeController,
            sessionImmersionController = sessionImmersionController
        )
    }
}
