package com.xiloapps.sweetfocus.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.xiloapps.sweetfocus.data.local.database.SweetFocusDatabase
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudySessionDaoTest {

    private lateinit var database: SweetFocusDatabase
    private lateinit var dao: StudySessionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context, SweetFocusDatabase::class.java
        ).build()
        dao = database.studySessionDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndGetAllSessions() = runTest {
        val session = StudySessionEntity("1", "Math", 25, 5, 1, 1000L)
        dao.insertSession(session)
        
        val sessions = dao.getAllSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(session, sessions[0])
    }

    @Test
    fun getAllSessions_orderedByDateDesc() = runTest {
        val session1 = StudySessionEntity("1", "Math", 25, 5, 1, 1000L)
        val session2 = StudySessionEntity("2", "Science", 30, 5, 1, 2000L)
        
        dao.insertSession(session1)
        dao.insertSession(session2)
        
        val sessions = dao.getAllSessions().first()
        assertEquals(2, sessions.size)
        assertEquals("2", sessions[0].id) // Most recent first
        assertEquals("1", sessions[1].id)
    }
}
