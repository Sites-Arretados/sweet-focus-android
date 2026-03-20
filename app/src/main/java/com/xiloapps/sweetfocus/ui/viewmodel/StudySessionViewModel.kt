package com.xiloapps.sweetfocus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudySessionViewModel(
    private val repository: StudySessionRepository
) : ViewModel() {

    val sessions: StateFlow<List<StudySession>> = repository.getSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveSession(session: StudySession) {
        viewModelScope.launch {
            repository.saveSession(session)
        }
    }
}
