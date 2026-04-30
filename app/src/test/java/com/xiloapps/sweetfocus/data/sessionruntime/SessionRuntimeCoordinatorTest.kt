package com.xiloapps.sweetfocus.data.sessionruntime

import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRuntimeCoordinatorTest {

    private class FakeSessionRuntimeStore : SessionRuntimeStore {
        var snapshot: SessionRuntimeSnapshot? = null

        override fun getSessionRuntimeSnapshot(): SessionRuntimeSnapshot? = snapshot

        override fun setSessionRuntimeSnapshot(snapshot: SessionRuntimeSnapshot?) {
            this.snapshot = snapshot
        }
    }

    @Test
    fun coordinator_persistsAndRestoresActiveSessionRuntime() {
        val store = FakeSessionRuntimeStore()
        val config = StudySessionConfig(
            subject = "Physics",
            mode = SessionMode.TIMER,
            focusMinutes = 1,
            breakMinutes = 1,
            totalFocusSessions = 2
        )

        val coordinator = SessionRuntimeCoordinator(store)
        coordinator.activateSession(config, secondsPerMinute = 1)
        coordinator.toggleRunning(nowMillis = 1_000L)

        val restored = SessionRuntimeCoordinator(store)
        val restoredState = restored.uiState.value

        assertNotNull(restoredState)
        assertEquals(config, restored.activeSessionConfig.value)
        assertTrue(restoredState?.isRunning == true)
        assertTrue(restoredState?.isStarted == true)
        assertEquals(1_000L, restoredState?.phaseStartedAtMillis)
        assertEquals(2_000L, restoredState?.phaseEndsAtMillis)
    }

    @Test
    fun coordinator_pausesAndResumesUsingStoredTimestamps() {
        val store = FakeSessionRuntimeStore()
        val config = StudySessionConfig(
            subject = "Math",
            mode = SessionMode.STOPWATCH,
            focusMinutes = 1,
            breakMinutes = 1,
            totalFocusSessions = 1
        )

        val coordinator = SessionRuntimeCoordinator(store)
        coordinator.activateSession(config, secondsPerMinute = 1)
        coordinator.toggleRunning(nowMillis = 5_000L)
        coordinator.toggleRunning(nowMillis = 8_000L)

        val pausedState = coordinator.uiState.value
        assertNotNull(pausedState)
        assertFalse(pausedState?.isRunning == true)
        assertEquals(3, pausedState?.pausedElapsedSeconds)

        coordinator.toggleRunning(nowMillis = 10_000L)
        val resumedState = coordinator.uiState.value
        assertTrue(resumedState?.isRunning == true)
        assertEquals(10_000L - 3_000L, resumedState?.stopwatchStartedAtMillis)
    }
}
