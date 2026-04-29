package com.xiloapps.sweetfocus.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.xiloapps.sweetfocus.data.local.dao.DailyStreakDao
import com.xiloapps.sweetfocus.data.local.dao.StudySessionDao
import com.xiloapps.sweetfocus.data.local.entity.DailyStreakEntity
import com.xiloapps.sweetfocus.data.local.entity.StudySessionEntity

@Database(
    entities = [StudySessionEntity::class, DailyStreakEntity::class],
    version = 3,
    exportSchema = false
)
abstract class SweetFocusDatabase : RoomDatabase() {
    abstract fun studySessionDao(): StudySessionDao
    abstract fun dailyStreakDao(): DailyStreakDao

    companion object {
        @Volatile
        private var INSTANCE: SweetFocusDatabase? = null

        fun getDatabase(context: Context): SweetFocusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SweetFocusDatabase::class.java,
                    "sweet_focus_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
