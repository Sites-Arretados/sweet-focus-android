package com.xiloapps.sweetfocus.data.sessionruntime

import androidx.annotation.VisibleForTesting
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig

enum class SessionPhase {
    FOCUS,
    BREAK
}

enum class AdvanceTarget {
    BREAK,
    FOCUS
}

data class SessionRuntimeSnapshot(
    val subject: String,
    val mode: SessionMode,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val totalFocusSessions: Int,
    val secondsPerMinute: Int = DEFAULT_SECONDS_PER_MINUTE,
    val phase: SessionPhase = SessionPhase.FOCUS,
    val currentSession: Int = 1,
    val isRunning: Boolean = false,
    val isStarted: Boolean = false,
    val showAdvancePrompt: Boolean = false,
    val pendingAdvanceTarget: AdvanceTarget? = null,
    val phaseStartedAtMillis: Long = 0L,
    val phaseEndsAtMillis: Long = 0L,
    val stopwatchStartedAtMillis: Long = 0L,
    val pausedRemainingSeconds: Int = 0,
    val pausedElapsedSeconds: Int = 0
) {
    val sessionConfig: StudySessionConfig?
        get() = StudySessionConfig.createOrNull(
            subject = subject,
            mode = mode,
            focusMinutes = focusMinutes,
            breakMinutes = breakMinutes,
            totalFocusSessions = totalFocusSessions
        )

    val isStopwatch: Boolean
        get() = mode == SessionMode.STOPWATCH

    fun currentPhaseDurationSeconds(): Int {
        return when (phase) {
            SessionPhase.FOCUS -> focusMinutes.coerceAtLeast(0) * secondsPerMinute.coerceAtLeast(1)
            SessionPhase.BREAK -> breakMinutes.coerceAtLeast(0) * secondsPerMinute.coerceAtLeast(1)
        }
    }

    fun remainingSeconds(nowMillis: Long): Int {
        if (isStopwatch) {
            return pausedElapsedSeconds.takeIf { !isRunning && isStarted } ?: 0
        }

        if (!isStarted) {
            if (showAdvancePrompt) {
                return 0
            }
            return currentPhaseDurationSeconds()
        }

        if (isRunning) {
            val remainingMillis = phaseEndsAtMillis - nowMillis
            return ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L).toInt()
        }

        return pausedRemainingSeconds.takeIf { it > 0 } ?: currentPhaseDurationSeconds()
    }

    fun elapsedSeconds(nowMillis: Long): Int {
        if (!isStopwatch) {
            val duration = currentPhaseDurationSeconds()
            return (duration - remainingSeconds(nowMillis)).coerceAtLeast(0)
        }

        if (!isStarted) {
            return 0
        }

        if (isRunning) {
            val elapsedMillis = nowMillis - stopwatchStartedAtMillis
            return (elapsedMillis / 1000L).coerceAtLeast(0L).toInt()
        }

        return pausedElapsedSeconds
    }

    fun progress(nowMillis: Long): Float {
        if (isStopwatch) {
            return if (elapsedSeconds(nowMillis) > 0) 1f else 0f
        }

        val duration = currentPhaseDurationSeconds().coerceAtLeast(1)
        val remaining = remainingSeconds(nowMillis).coerceIn(0, duration)
        return (duration - remaining).toFloat() / duration.toFloat()
    }

    fun hasProgress(nowMillis: Long): Boolean {
        return if (isStopwatch) {
            elapsedSeconds(nowMillis) > 0
        } else {
            remainingSeconds(nowMillis) < currentPhaseDurationSeconds()
        }
    }

    @VisibleForTesting
    fun copyForPausedState(
        pausedRemainingSeconds: Int,
        pausedElapsedSeconds: Int,
        isRunning: Boolean = false
    ): SessionRuntimeSnapshot {
        return copy(
            isRunning = isRunning,
            pausedRemainingSeconds = pausedRemainingSeconds.coerceAtLeast(0),
            pausedElapsedSeconds = pausedElapsedSeconds.coerceAtLeast(0)
        )
    }

    companion object {
        const val DEFAULT_SECONDS_PER_MINUTE = 60

        fun fromSessionConfig(
            config: StudySessionConfig,
            secondsPerMinute: Int = DEFAULT_SECONDS_PER_MINUTE
        ): SessionRuntimeSnapshot {
            return SessionRuntimeSnapshot(
                subject = config.subject,
                mode = config.mode,
                focusMinutes = config.focusMinutes,
                breakMinutes = config.breakMinutes,
                totalFocusSessions = config.totalFocusSessions,
                secondsPerMinute = secondsPerMinute.coerceAtLeast(1)
            )
        }
    }
}
