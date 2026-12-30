package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateHelper {
    private val dateKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val shortDateFormat = SimpleDateFormat("dd MMM", Locale.US)
    private val fullDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)

    fun todayKey(): String = dateKeyFormat.format(Date())

    fun dateKeyFor(millis: Long): String = dateKeyFormat.format(Date(millis))

    fun formatShortDate(millis: Long): String = shortDateFormat.format(Date(millis))

    fun formatFullDate(millis: Long): String = fullDateFormat.format(Date(millis))

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

    fun daysUntil(targetMillis: Long): Long {
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val target = Calendar.getInstance().apply {
            timeInMillis = targetMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(target - now)
    }

    fun dayOfWeekLabel(day: Int): String = when (day) {
        0 -> "Daily"
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Day"
    }

    fun dayOfWeekFull(day: Int): String = when (day) {
        0 -> "Every Day"
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Daily"
    }

    fun currentDayOfWeekIso(): Int {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun lastNDaysKeys(days: Int): List<Pair<String, String>> {
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        val list = mutableListOf<Pair<String, String>>()
        repeat(days) {
            val d = cal.time
            list.add(dateKeyFormat.format(d) to labelFmt.format(d))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }

    fun lastNWeeksKeys(): List<Pair<String, Set<String>>> {
        val cal = Calendar.getInstance()
        val weeks = mutableListOf<Pair<String, Set<String>>>()
        for (w in 3 downTo 0) {
            val endCal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -w * 7)
            }
            val keys = mutableSetOf<String>()
            for (d in 0 until 7) {
                val c = endCal.clone() as Calendar
                c.add(Calendar.DAY_OF_YEAR, -d)
                keys.add(dateKeyFormat.format(c.time))
            }
            val label = if (w == 0) "This wk" else "W-${w}"
            weeks.add(label to keys)
        }
        return weeks
    }
}

class StudyRepository(private val dao: StudyDao) {

    val profile: Flow<StudentProfileEntity?> = dao.observeProfile()
    val subjects: Flow<List<SubjectEntity>> = dao.observeSubjects()
    val timetable: Flow<List<TimetableSlotEntity>> = dao.observeTimetable()
    val goals: Flow<List<DailyGoalEntity>> = dao.observeGoals()
    val exams: Flow<List<ExamEntity>> = dao.observeExams()
    val homework: Flow<List<HomeworkEntity>> = dao.observeHomework()
    val revisionTasks: Flow<List<RevisionTaskEntity>> = dao.observeRevisionTasks()
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val studySessions: Flow<List<StudySessionEntity>> = dao.observeStudySessions()
    val reminders: Flow<List<ReminderEntity>> = dao.observeReminders()

    suspend fun ensureDefaultSubjects() {
        if (dao.countSubjects() == 0) {
            val defaults = listOf(
                SubjectEntity(name = "Mathematics", colorHex = 0xFF2563EB, iconKey = "math", targetHoursPerWeek = 6),
                SubjectEntity(name = "Science", colorHex = 0xFF7C3AED, iconKey = "science", targetHoursPerWeek = 5),
                SubjectEntity(name = "English", colorHex = 0xFF0EA5E9, iconKey = "english", targetHoursPerWeek = 4),
                SubjectEntity(name = "History", colorHex = 0xFF6366F1, iconKey = "history", targetHoursPerWeek = 3),
                SubjectEntity(name = "Geography", colorHex = 0xFF0D9488, iconKey = "geography", targetHoursPerWeek = 3),
            )
            defaults.forEach { dao.insertSubject(it) }
        }
    }

    suspend fun saveProfile(profile: StudentProfileEntity) = dao.upsertProfile(profile)

    suspend fun addSubject(subject: SubjectEntity) = dao.insertSubject(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = dao.deleteSubject(subject)

    suspend fun saveTimetableSlot(slot: TimetableSlotEntity): Long = dao.insertTimetableSlot(slot)
    suspend fun updateTimetableSlot(slot: TimetableSlotEntity) = dao.updateTimetableSlot(slot)
    suspend fun deleteTimetableSlot(slot: TimetableSlotEntity) = dao.deleteTimetableSlot(slot)

    suspend fun addGoal(goal: DailyGoalEntity): Long = dao.insertGoal(goal)
    suspend fun updateGoal(goal: DailyGoalEntity) = dao.updateGoal(goal)
    suspend fun deleteGoal(goal: DailyGoalEntity) = dao.deleteGoal(goal)

    suspend fun saveExamAndAutoPlan(exam: ExamEntity): Long {
        val examId = dao.insertExam(exam)
        autoGenerateRevisionTasks(exam.copy(id = examId))
        return examId
    }

    suspend fun updateExam(exam: ExamEntity) {
        dao.updateExam(exam)
    }

    suspend fun deleteExam(exam: ExamEntity) {
        dao.deleteRevisionTasksForExam(exam.id)
        dao.deleteExam(exam)
    }

    suspend fun autoGenerateRevisionTasks(exam: ExamEntity) {
        dao.deleteRevisionTasksForExam(exam.id)
        val rawChapters = exam.chapters
            .split("\n", ",")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val chapters = if (rawChapters.isEmpty()) {
            listOf("Core Concepts", "Key Formulas & Definitions", "Sample Paper Practice")
        } else {
            rawChapters
        }

        val nowMillis = System.currentTimeMillis()
        val daysLeft = DateHelper.daysUntil(exam.examDateMillis).coerceAtLeast(1L)
        val tasks = mutableListOf<RevisionTaskEntity>()

        // Distribute chapters across available days before exam date
        val totalSlots = (chapters.size * 2).coerceAtLeast(chapters.size)
        val stages = listOf("First Pass", "Practice", "Quick Recap")

        chapters.forEachIndexed { index, chapter ->
            val offsetDays = if (daysLeft <= 1L) {
                0L
            } else {
                ((index.toLong() * (daysLeft - 1L)) / chapters.size.coerceAtLeast(1)).coerceIn(0L, daysLeft - 1L)
            }
            val firstPassMillis = nowMillis + TimeUnit.DAYS.toMillis(offsetDays)
            tasks.add(
                RevisionTaskEntity(
                    examId = exam.id,
                    examTitle = exam.title,
                    subjectName = exam.subjectName,
                    chapterTitle = chapter,
                    scheduledDateMillis = firstPassMillis,
                    stage = stages[0],
                )
            )
            if (daysLeft >= 2L && index < 6 && totalSlots > 0) {
                val recapDay = (daysLeft - 1L).coerceAtLeast(offsetDays)
                val recapMillis = nowMillis + TimeUnit.DAYS.toMillis(recapDay)
                tasks.add(
                    RevisionTaskEntity(
                        examId = exam.id,
                        examTitle = exam.title,
                        subjectName = exam.subjectName,
                        chapterTitle = chapter,
                        scheduledDateMillis = recapMillis,
                        stage = if (daysLeft >= 4L && index % 2 == 0) stages[1] else stages[2],
                    )
                )
            }
        }
        dao.insertRevisionTasks(tasks)
    }

    suspend fun updateRevisionTask(task: RevisionTaskEntity) = dao.updateRevisionTask(task)
    suspend fun deleteRevisionTask(task: RevisionTaskEntity) = dao.deleteRevisionTask(task)

    suspend fun addHomework(hw: HomeworkEntity): Long = dao.insertHomework(hw)
    suspend fun updateHomework(hw: HomeworkEntity) = dao.updateHomework(hw)
    suspend fun deleteHomework(hw: HomeworkEntity) = dao.deleteHomework(hw)

    suspend fun saveNote(note: NoteEntity): Long = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = dao.deleteNote(note)

    suspend fun logStudySession(subjectName: String, durationMinutes: Int, type: String = "FOCUS") {
        val today = DateHelper.todayKey()
        dao.insertStudySession(
            StudySessionEntity(
                subjectName = subjectName,
                durationMinutes = durationMinutes,
                sessionType = type,
                dateKey = today,
            )
        )
    }

    suspend fun addReminder(reminder: ReminderEntity): Long = dao.insertReminder(reminder)
    suspend fun updateReminder(reminder: ReminderEntity) = dao.updateReminder(reminder)
    suspend fun deleteReminder(reminder: ReminderEntity) = dao.deleteReminder(reminder)
}
