package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val classGrade: Int = 8,
    val schoolName: String = "",
    val dailyTargetMinutes: Int = 120,
    val streakDays: Int = 0,
    val lastStudyDateKey: String = "",
    val onboardingCompleted: Boolean = false,
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: Long,
    val iconKey: String = "book",
    val targetHoursPerWeek: Int = 4,
)

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int, // 0 = Daily, 1 = Mon .. 7 = Sun
    val startTime: String, // "HH:mm"
    val endTime: String, // "HH:mm"
    val subjectName: String,
    val topic: String = "",
    val colorHex: Long = 0xFF2563EB,
    val reminderEnabled: Boolean = false,
)

@Entity(tableName = "daily_goals")
data class DailyGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectName: String,
    val targetMinutes: Int = 30,
    val dateKey: String, // yyyy-MM-dd
    val isCompleted: Boolean = false,
    val priority: Int = 2, // 1=Low, 2=Medium, 3=High
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectName: String,
    val examDateMillis: Long,
    val chapters: String = "",
    val importantQuestions: String = "",
    val colorHex: Long = 0xFF7C3AED,
    val preparedPercent: Int = 0,
    val reminderEnabled: Boolean = true,
)

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectName: String,
    val description: String = "",
    val dueDateMillis: Long,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
)

@Entity(tableName = "revision_tasks")
data class RevisionTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examId: Long,
    val examTitle: String,
    val subjectName: String,
    val chapterTitle: String,
    val scheduledDateMillis: Long,
    val stage: String, // "First Pass", "Practice", "Quick Recap"
    val isCompleted: Boolean = false,
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val title: String,
    val content: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val colorHex: Long = 0xFF2563EB,
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val durationMinutes: Int,
    val sessionType: String = "FOCUS", // "FOCUS" or "BREAK"
    val dateKey: String, // yyyy-MM-dd
    val completedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // "STUDY", "HOMEWORK", "EXAM"
    val triggerAtMillis: Long,
    val isEnabled: Boolean = true,
)
