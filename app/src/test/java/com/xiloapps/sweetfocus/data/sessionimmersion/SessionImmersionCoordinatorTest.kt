package com.xiloapps.sweetfocus.data.sessionimmersion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionImmersionCoordinatorTest {

    private class FakeSessionImmersionStore(
        initialState: SessionImmersionUiState = SessionImmersionUiState()
    ) : SessionImmersionStore {
        var state: SessionImmersionUiState = initialState

        override fun getSessionImmersionState(): SessionImmersionUiState = state

        override fun setSessionImmersionState(state: SessionImmersionUiState) {
            this.state = state
        }
    }

    private class FakeAmbientAudioPlayer : SessionAmbientAudioPlayer {
        var playCount = 0
        var stopCount = 0
        var releaseCount = 0
        var setVolumeCount = 0
        var lastPreset: AmbientSoundPreset? = null
        var lastVolume: Int? = null

        override fun play(preset: AmbientSoundPreset, volumePercent: Int) {
            playCount += 1
            lastPreset = preset
            lastVolume = volumePercent
        }

        override fun setVolume(volumePercent: Int) {
            setVolumeCount += 1
            lastVolume = volumePercent
        }

        override fun stop() {
            stopCount += 1
        }

        override fun release() {
            releaseCount += 1
        }
    }

    private class FakeFeedbackPlayer : SessionTransitionFeedbackPlayer {
        var transitionCount = 0
        var completionCount = 0
        var releaseCount = 0
        var lastTransitionSoundEnabled: Boolean? = null
        var lastTransitionVibrationEnabled: Boolean? = null
        var lastCompletionSoundEnabled: Boolean? = null
        var lastCompletionVibrationEnabled: Boolean? = null

        override fun playTransitionCue(soundEnabled: Boolean, vibrationEnabled: Boolean) {
            transitionCount += 1
            lastTransitionSoundEnabled = soundEnabled
            lastTransitionVibrationEnabled = vibrationEnabled
        }

        override fun playCompletionCue(soundEnabled: Boolean, vibrationEnabled: Boolean) {
            completionCount += 1
            lastCompletionSoundEnabled = soundEnabled
            lastCompletionVibrationEnabled = vibrationEnabled
        }

        override fun release() {
            releaseCount += 1
        }
    }

    @Test
    fun coordinator_persistsUpdatedPreferences() {
        val store = FakeSessionImmersionStore()
        val coordinator = SessionImmersionCoordinator(
            store = store,
            ambientAudioPlayer = FakeAmbientAudioPlayer(),
            feedbackPlayer = FakeFeedbackPlayer()
        )

        coordinator.setAutoAdvancePhases(true)
        coordinator.setTransitionSoundEnabled(false)
        coordinator.setVibrationEnabled(false)
        coordinator.setAmbientEnabled(true)
        coordinator.setAmbientSoundPreset(AmbientSoundPreset.FOREST)
        coordinator.setAmbientVolume(87)

        assertTrue(coordinator.uiState.value.autoAdvancePhases)
        assertFalse(coordinator.uiState.value.transitionSoundEnabled)
        assertFalse(coordinator.uiState.value.vibrationEnabled)
        assertTrue(coordinator.uiState.value.ambientEnabled)
        assertEquals(AmbientSoundPreset.FOREST, coordinator.uiState.value.ambientSoundPreset)
        assertEquals(87, coordinator.uiState.value.ambientVolume)
        assertEquals(coordinator.uiState.value, store.state)
    }

    @Test
    fun coordinator_startsAmbientPlaybackWithCurrentPreset() {
        val store = FakeSessionImmersionStore(
            SessionImmersionUiState(
                ambientEnabled = true,
                ambientSoundPreset = AmbientSoundPreset.RAIN,
                ambientVolume = 64
            )
        )
        val ambientPlayer = FakeAmbientAudioPlayer()
        val coordinator = SessionImmersionCoordinator(
            store = store,
            ambientAudioPlayer = ambientPlayer,
            feedbackPlayer = FakeFeedbackPlayer()
        )

        coordinator.startAmbient()
        coordinator.stopAmbient()

        assertEquals(1, ambientPlayer.playCount)
        assertEquals(AmbientSoundPreset.RAIN, ambientPlayer.lastPreset)
        assertEquals(64, ambientPlayer.lastVolume)
        assertEquals(1, ambientPlayer.stopCount)
    }

    @Test
    fun coordinator_updatesAmbientVolumeWithoutRestartingPlayback() {
        val store = FakeSessionImmersionStore(
            SessionImmersionUiState(
                ambientEnabled = true,
                ambientSoundPreset = AmbientSoundPreset.FOREST,
                ambientVolume = 50
            )
        )
        val ambientPlayer = FakeAmbientAudioPlayer()
        val coordinator = SessionImmersionCoordinator(
            store = store,
            ambientAudioPlayer = ambientPlayer,
            feedbackPlayer = FakeFeedbackPlayer()
        )

        coordinator.startAmbient()
        coordinator.setAmbientVolume(87)

        assertEquals(1, ambientPlayer.playCount)
        assertEquals(1, ambientPlayer.setVolumeCount)
        assertEquals(87, ambientPlayer.lastVolume)
    }

    @Test
    fun coordinator_playsFeedbackUsingCurrentFlags() {
        val store = FakeSessionImmersionStore(
            SessionImmersionUiState(
                transitionSoundEnabled = true,
                vibrationEnabled = false
            )
        )
        val feedbackPlayer = FakeFeedbackPlayer()
        val coordinator = SessionImmersionCoordinator(
            store = store,
            ambientAudioPlayer = FakeAmbientAudioPlayer(),
            feedbackPlayer = feedbackPlayer
        )

        coordinator.playTransitionFeedback()
        coordinator.playCompletionFeedback()

        assertEquals(1, feedbackPlayer.transitionCount)
        assertEquals(1, feedbackPlayer.completionCount)
        assertTrue(feedbackPlayer.lastTransitionSoundEnabled == true)
        assertTrue(feedbackPlayer.lastTransitionVibrationEnabled == false)
        assertTrue(feedbackPlayer.lastCompletionSoundEnabled == true)
        assertTrue(feedbackPlayer.lastCompletionVibrationEnabled == false)
    }
}
