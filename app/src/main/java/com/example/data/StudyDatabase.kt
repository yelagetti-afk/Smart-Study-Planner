package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        SubjectEntity::class,
        TimetableSlotEntity::class,
        DailyGoalEntity::class,
        ExamEntity::class,
        HomeworkEntity::class,
        RevisionTaskEntity::class,
        NoteEntity::class,
        StudySessionEntity::class,
        ReminderEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getInstance(context: Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "smart_study_planner.db",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
