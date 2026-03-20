package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudySessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: StudySessionViewModel
    private lateinit var repository: StudySessionRepository
    private lateinit var fakeDao: FakeStudySessionDao

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeStudySessionDao()
        repository = StudySessionRepository(fakeDao)
        viewModel = StudySessionViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveSession_updatesState() = runTest {
        val session = StudySession("1", "Math", 25, 5, 1000L)
        viewModel.saveSession(session)
        
        advanceUntilIdle()
        
        assertEquals(1, viewModel.sessions.value.size)
        assertEquals("Math", viewModel.sessions.value[0].subject)
    }
}

class FakeStudySessionDao : StudySessionDao {
    private val sessions = MutableStateFlow<List<StudySessionEntity>>(emptyList())

    override suspend fun insertSession(session: StudySessionEntity) {
        val current = sessions.value.toMutableList()
        current.add(0, session)
        sessions.value = current
    }

    override fun getAllSessions(): Flow<List<StudySessionEntity>> = sessions
}
