package com.xiloapps.sweetfocus.data.sessionruntime

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionRuntimeController {
    val uiState: StateFlow<SessionRuntimeSnapshot?>
    val activeSessionConfig: StateFlow<com.xiloapps.sweetfocus.domain.model.StudySessionConfig?>

    fun activateSession(
        config: com.xiloapps.sweetfocus.domain.model.StudySessionConfig,
        secondsPerMinute: Int = SessionRuntimeSnapshot.DEFAULT_SECONDS_PER_MINUTE
    )

    fun toggleRunning(nowMillis: Long = System.currentTimeMillis())
    fun dismissAdvancePrompt()
    fun setAdvancePrompt(
        target: AdvanceTarget?,
        nowMillis: Long = System.currentTimeMillis()
    )
    fun advanceToNextPhase(
        target: AdvanceTarget,
        nowMillis: Long = System.currentTimeMillis()
    )
    fun stopSession()
}

class SessionRuntimeCoordinator(
    private val store: SessionRuntimeStore
) : SessionRuntimeController {
    private val _uiState = MutableStateFlow(store.getSessionRuntimeSnapshot())
    override val uiState: StateFlow<SessionRuntimeSnapshot?> = _uiState.asStateFlow()

    private val _activeSessionConfig =
        MutableStateFlow(store.getSessionRuntimeSnapshot()?.sessionConfig)
    override val activeSessionConfig = _activeSessionConfig.asStateFlow()

    override fun activateSession(
        config: com.xiloapps.sweetfocus.domain.model.StudySessionConfig,
        secondsPerMinute: Int
    ) {
        if (!config.isValid) {
            stopSession()
            return
        }

        val snapshot = SessionRuntimeSnapshot(
            subject = config.subject,
            mode = config.mode,
            focusMinutes = config.focusMinutes,
            breakMinutes = config.breakMinutes,
            totalFocusSessions = config.totalFocusSessions,
            secondsPerMinute = secondsPerMinute.coerceAtLeast(1)
        )
        persist(snapshot)
    }

    override fun toggleRunning(nowMillis: Long) {
        val snapshot = _uiState.value ?: return
        if (snapshot.isRunning) {
            pause(snapshot, nowMillis)
        } else {
            resumeOrStart(snapshot, nowMillis)
        }
    }

    override fun dismissAdvancePrompt() {
        val snapshot = _uiState.value ?: return
        persist(snapshot.copy(showAdvancePrompt = false, pendingAdvanceTarget = null))
    }

    override fun setAdvancePrompt(target: AdvanceTarget?, nowMillis: Long) {
        val snapshot = _uiState.value ?: return
        persist(
            snapshot.copy(
                isRunning = false,
                isStarted = false,
                showAdvancePrompt = target != null,
                pendingAdvanceTarget = target,
                pausedRemainingSeconds = snapshot.remainingSeconds(nowMillis),
                pausedElapsedSeconds = snapshot.elapsedSeconds(nowMillis)
            )
        )
    }

    override fun advanceToNextPhase(target: AdvanceTarget, nowMillis: Long) {
        val snapshot = _uiState.value ?: return
        val secondsPerMinute = snapshot.secondsPerMinute.coerceAtLeast(1)
        val nextPhase = when (target) {
            AdvanceTarget.BREAK -> SessionPhase.BREAK
            AdvanceTarget.FOCUS -> SessionPhase.FOCUS
        }
        val nextDurationSeconds = when (nextPhase) {
            SessionPhase.FOCUS -> snapshot.focusMinutes.coerceAtLeast(0) * secondsPerMinute
            SessionPhase.BREAK -> snapshot.breakMinutes.coerceAtLeast(0) * secondsPerMinute
        }
        persist(
            snapshot.copy(
                phase = nextPhase,
                currentSession = when (target) {
                    AdvanceTarget.BREAK -> snapshot.currentSession
                    AdvanceTarget.FOCUS -> snapshot.currentSession + 1
                },
                isRunning = true,
                isStarted = true,
                showAdvancePrompt = false,
                pendingAdvanceTarget = null,
                phaseStartedAtMillis = nowMillis,
                phaseEndsAtMillis = nowMillis + nextDurationSeconds * 1000L,
                pausedRemainingSeconds = 0,
                pausedElapsedSeconds = 0
            )
        )
    }

    override fun stopSession() {
        persist(null)
    }

    private fun pause(snapshot: SessionRuntimeSnapshot, nowMillis: Long) {
        val pausedRemainingSeconds = snapshot.remainingSeconds(nowMillis)
        val pausedElapsedSeconds = snapshot.elapsedSeconds(nowMillis)
        persist(
            snapshot.copy(
                isRunning = false,
                pausedRemainingSeconds = pausedRemainingSeconds,
                pausedElapsedSeconds = pausedElapsedSeconds
            )
        )
    }

    private fun resumeOrStart(snapshot: SessionRuntimeSnapshot, nowMillis: Long) {
        if (!snapshot.isStarted) {
            startFresh(snapshot, nowMillis)
            return
        }

        if (snapshot.isStopwatch) {
            val elapsedSeconds = snapshot.pausedElapsedSeconds.coerceAtLeast(0)
            persist(
                snapshot.copy(
                    isRunning = true,
                    stopwatchStartedAtMillis = nowMillis - elapsedSeconds * 1000L,
                    pausedElapsedSeconds = 0
                )
            )
            return
        }

        val remainingSeconds = snapshot.pausedRemainingSeconds.takeIf { it > 0 }
            ?: snapshot.currentPhaseDurationSeconds()
        persist(
            snapshot.copy(
                isRunning = true,
                phaseStartedAtMillis = nowMillis,
                phaseEndsAtMillis = nowMillis + remainingSeconds * 1000L,
                pausedRemainingSeconds = 0
            )
        )
    }

    private fun startFresh(snapshot: SessionRuntimeSnapshot, nowMillis: Long) {
        if (snapshot.isStopwatch) {
            persist(
                snapshot.copy(
                    isRunning = true,
                    isStarted = true,
                    stopwatchStartedAtMillis = nowMillis,
                    pausedElapsedSeconds = 0,
                    pausedRemainingSeconds = 0
                )
            )
            return
        }

        val durationSeconds = snapshot.currentPhaseDurationSeconds()
        persist(
            snapshot.copy(
                isRunning = true,
                isStarted = true,
                phaseStartedAtMillis = nowMillis,
                phaseEndsAtMillis = nowMillis + durationSeconds * 1000L,
                pausedRemainingSeconds = 0
            )
        )
    }

    private fun persist(snapshot: SessionRuntimeSnapshot?) {
        _uiState.value = snapshot
        _activeSessionConfig.value = snapshot?.sessionConfig
        store.setSessionRuntimeSnapshot(snapshot)
    }
}
