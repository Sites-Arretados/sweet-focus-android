package com.xiloapps.sweetfocus.data.sessionimmersion

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface SessionImmersionController {
    val uiState: StateFlow<SessionImmersionUiState>

    fun setAutoAdvancePhases(enabled: Boolean)
    fun setTransitionSoundEnabled(enabled: Boolean)
    fun setVibrationEnabled(enabled: Boolean)
    fun setAmbientEnabled(enabled: Boolean)
    fun setAmbientSoundPreset(preset: AmbientSoundPreset)
    fun setAmbientVolume(volume: Int)
    fun startAmbient()
    fun stopAmbient()
    fun playTransitionFeedback()
    fun playCompletionFeedback()
    fun release()
}

class SessionImmersionCoordinator(
    private val store: SessionImmersionStore,
    private val ambientAudioPlayer: SessionAmbientAudioPlayer,
    private val feedbackPlayer: SessionTransitionFeedbackPlayer
) : SessionImmersionController {
    private val _uiState = MutableStateFlow(store.getSessionImmersionState())
    override val uiState: StateFlow<SessionImmersionUiState> = _uiState.asStateFlow()

    override fun setAutoAdvancePhases(enabled: Boolean) {
        persistAndRefresh(currentState().copy(autoAdvancePhases = enabled))
    }

    override fun setTransitionSoundEnabled(enabled: Boolean) {
        persistAndRefresh(currentState().copy(transitionSoundEnabled = enabled))
    }

    override fun setVibrationEnabled(enabled: Boolean) {
        persistAndRefresh(currentState().copy(vibrationEnabled = enabled))
    }

    override fun setAmbientEnabled(enabled: Boolean) {
        persistAndRefresh(currentState().copy(ambientEnabled = enabled))
        if (!enabled) {
            stopAmbient()
        }
    }

    override fun setAmbientSoundPreset(preset: AmbientSoundPreset) {
        persistAndRefresh(currentState().copy(ambientSoundPreset = preset))
    }

    override fun setAmbientVolume(volume: Int) {
        persistAndRefresh(currentState().copy(ambientVolume = volume.coerceIn(0, 100)))
    }

    override fun startAmbient() {
        val state = currentState()
        if (!state.ambientEnabled) {
            stopAmbient()
            return
        }
        ambientAudioPlayer.play(state.ambientSoundPreset, state.ambientVolume)
    }

    override fun stopAmbient() {
        ambientAudioPlayer.stop()
    }

    override fun playTransitionFeedback() {
        val state = currentState()
        feedbackPlayer.playTransitionCue(
            soundEnabled = state.transitionSoundEnabled,
            vibrationEnabled = state.vibrationEnabled
        )
    }

    override fun playCompletionFeedback() {
        val state = currentState()
        feedbackPlayer.playCompletionCue(
            soundEnabled = state.transitionSoundEnabled,
            vibrationEnabled = state.vibrationEnabled
        )
    }

    override fun release() {
        ambientAudioPlayer.release()
        feedbackPlayer.release()
    }

    private fun persistAndRefresh(state: SessionImmersionUiState) {
        val normalizedState = state.copy(ambientVolume = state.ambientVolume.coerceIn(0, 100))
        store.setSessionImmersionState(normalizedState)
        _uiState.value = normalizedState
    }

    private fun currentState(): SessionImmersionUiState = _uiState.value
}
