package com.xiloapps.sweetfocus.data.sessionimmersion

import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    private val feedbackPlayer: SessionTransitionFeedbackPlayer,
    private val analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled()
) : SessionImmersionController {
    private val _uiState = MutableStateFlow(store.getSessionImmersionState())
    override val uiState: StateFlow<SessionImmersionUiState> = _uiState.asStateFlow()
    private var isAmbientPlaying = false
    private var playingPreset: AmbientSoundPreset? = null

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
            isAmbientPlaying = false
            stopAmbient()
        } else if (currentState().ambientEnabled) {
            startAmbient()
        }
    }

    override fun setAmbientSoundPreset(preset: AmbientSoundPreset) {
        persistAndRefresh(currentState().copy(ambientSoundPreset = preset))
        if (currentState().ambientEnabled) {
            if (isAmbientPlaying) {
                startAmbient()
            }
            analytics.trackAmbientChanged("session_immersion", preset, currentState().ambientVolume)
        }
    }

    override fun setAmbientVolume(volume: Int) {
        val normalizedVolume = volume.coerceIn(0, 100)
        persistAndRefresh(currentState().copy(ambientVolume = normalizedVolume))
        if (currentState().ambientEnabled) {
            if (isAmbientPlaying) {
                ambientAudioPlayer.setVolume(normalizedVolume)
            }
            analytics.trackAmbientChanged(
                sourceScreen = "session_immersion",
                preset = currentState().ambientSoundPreset,
                volume = normalizedVolume
            )
        }
    }

    override fun startAmbient() {
        val state = currentState()
        if (!state.ambientEnabled) {
            stopAmbient()
            return
        }
        if (isAmbientPlaying && playingPreset == state.ambientSoundPreset) {
            ambientAudioPlayer.setVolume(state.ambientVolume)
            return
        }
        if (!isAmbientPlaying) {
            analytics.trackAmbientStarted(
                sourceScreen = "session_immersion",
                preset = state.ambientSoundPreset,
                volume = state.ambientVolume
            )
        }
        ambientAudioPlayer.play(state.ambientSoundPreset, state.ambientVolume)
        isAmbientPlaying = true
        playingPreset = state.ambientSoundPreset
    }

    override fun stopAmbient() {
        ambientAudioPlayer.stop()
        isAmbientPlaying = false
        playingPreset = null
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
