package com.xiloapps.sweetfocus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiloapps.sweetfocus.data.repository.InMemoryStudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudySessionViewModel(
    private val repository: InMemoryStudySessionRepository = InMemoryStudySessionRepository.getInstance()
) : ViewModel() {

    private val _sessions = MutableStateFlow<List<StudySession>>(emptyList())
    val sessions: StateFlow<List<StudySession>> = _sessions.asStateFlow()

    init {
        loadSessions()
    }

    private fun loadSessions() {
        _sessions.value = repository.getSessions()
    }

    fun saveSession(session: StudySession) {
        viewModelScope.launch {
            repository.saveSession(session)
            loadSessions()
        }
    }
}
