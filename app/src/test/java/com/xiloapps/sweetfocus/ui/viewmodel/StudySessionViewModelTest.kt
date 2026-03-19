package com.xiloapps.sweetfocus.ui.viewmodel

import com.xiloapps.sweetfocus.data.repository.InMemoryStudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    private lateinit var repository: InMemoryStudySessionRepository
    private lateinit var viewModel: StudySessionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = InMemoryStudySessionRepository()
        viewModel = StudySessionViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_isEmpty() = runTest {
        assertEquals(0, viewModel.sessions.value.size)
    }

    @Test
    fun saveSession_updatesState() = runTest {
        val session = StudySession("1", "Math", 25, 5, 1000L)
        viewModel.saveSession(session)
        
        advanceUntilIdle()
        
        assertEquals(1, viewModel.sessions.value.size)
        assertEquals(session, viewModel.sessions.value[0])
    }

    @Test
    fun multipleSaves_updatesStateCorrectly() = runTest {
        viewModel.saveSession(StudySession("1", "Math", 25, 5, 1000L))
        viewModel.saveSession(StudySession("2", "Science", 30, 5, 2000L))
        
        advanceUntilIdle()
        
        assertEquals(2, viewModel.sessions.value.size)
        assertEquals("Science", viewModel.sessions.value[1].subject)
    }
}
