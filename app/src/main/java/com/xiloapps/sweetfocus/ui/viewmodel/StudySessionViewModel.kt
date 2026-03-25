package com.xiloapps.sweetfocus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.event.UiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudySessionViewModel(
    private val repository: StudySessionRepository
) : ViewModel() {

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents.asSharedFlow()
    private val _activeSessionConfig = MutableStateFlow<StudySessionConfig?>(null)
    val activeSessionConfig: StateFlow<StudySessionConfig?> = _activeSessionConfig

    val sessions: StateFlow<List<StudySession>> = repository.getSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val lastSessionConfig: StateFlow<StudySessionConfig?> = repository.getLastSession()
        .map { session ->
            session?.let {
                StudySessionConfig(
                    subject = it.subject,
                    mode = SessionMode.TIMER,
                    focusMinutes = it.focusMinutes,
                    breakMinutes = it.breakMinutes,
                    totalFocusSessions = it.totalFocusSessions
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val quickPresets: StateFlow<List<StudySessionConfig>> = sessions
        .map { sessionList ->
            sessionList
                .distinctBy { Triple(it.focusMinutes, it.breakMinutes, it.totalFocusSessions) }
                .take(4)
                .map {
                    StudySessionConfig(
                        subject = it.subject,
                        mode = SessionMode.TIMER,
                        focusMinutes = it.focusMinutes,
                        breakMinutes = it.breakMinutes,
                        totalFocusSessions = it.totalFocusSessions
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentStreak: StateFlow<Int> = repository.getDailyStreak()
        .map { it.currentStreak }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun saveSession(session: StudySession) {
        viewModelScope.launch {
            repository.saveSession(session)
            _uiEvents.emit(UiEvent.ShowSnackbar(messageRes = R.string.snackbar_session_saved))
        }
    }

    /**
     * Prepares to start a session with the given config.
     */
    fun startSession(config: StudySessionConfig, onNavigateToFocus: () -> Unit = {}) {
        _activeSessionConfig.value = config
        onNavigateToFocus()
    }

    fun clearActiveSession() {
        _activeSessionConfig.value = null
    }
}
