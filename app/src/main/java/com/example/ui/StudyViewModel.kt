package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStudyRepository
import com.example.ai.OfflineSampleAiRepository
import com.example.data.AchievementBadge
import com.example.data.DailyGoalEntity
import com.example.data.DateHelper
import com.example.data.ExamEntity
import com.example.data.HomeworkEntity
import com.example.data.MotivationCatalog
import com.example.data.NoteEntity
import com.example.data.ReminderEntity
import com.example.data.RevisionTaskEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudyDatabase
import com.example.data.StudyRepository
import com.example.data.StudySessionEntity
import com.example.data.SubjectEntity
import com.example.data.TimetableSlotEntity
import com.example.reminders.ReminderNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PomodoroMode(val label: String, val durationMinutes: Int) {
    FOCUS("Study Focus", 25),
    SHORT_BREAK("Short Break", 5),
    LONG_BREAK("Long Break", 15),
}

data class PomodoroState(
    val mode: PomodoroMode = PomodoroMode.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val selectedSubject: String = "Mathematics",
    val completedFocusSessionsToday: Int = 0,
)

data class AiBannerState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val isSampleOffline: Boolean = true,
)

data class StudyUiState(
    val profile: StudentProfileEntity = StudentProfileEntity(),
    val subjects: List<SubjectEntity> = emptyList(),
    val timetable: List<TimetableSlotEntity> = emptyList(),
    val goals: List<DailyGoalEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val homework: List<HomeworkEntity> = emptyList(),
    val revisionTasks: List<RevisionTaskEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val achievements: List<AchievementBadge> = emptyList(),
    val isLoaded: Boolean = false,
) {
    val todayKey: String get() = DateHelper.todayKey()
    val todayGoals: List<DailyGoalEntity> get() = goals.filter { it.dateKey == todayKey }
    val todayCompletedGoals: Int get() = todayGoals.count { it.isCompleted }
    val pendingHomework: List<HomeworkEntity> get() = homework.filter { !it.isCompleted }
    val upcomingExams: List<ExamEntity> get() = exams.filter { DateHelper.daysUntil(it.examDateMillis) >= 0 }
    val todayFocusMinutes: Int get() = studySessions
        .filter { it.dateKey == todayKey && it.sessionType == "FOCUS" }
        .sumOf { it.durationMinutes }
    val totalFocusMinutes: Int get() = studySessions
        .filter { it.sessionType == "FOCUS" }
        .sumOf { it.durationMinutes }
}

class StudyViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val database = StudyDatabase.getInstance(application)
    private val repository = StudyRepository(database.studyDao())
    private val aiRepository: AiStudyRepository = OfflineSampleAiRepository()

    private val _pomodoro = MutableStateFlow(PomodoroState())
    val pomodoro: StateFlow<PomodoroState> = _pomodoro.asStateFlow()

    private val _aiBanner = MutableStateFlow(AiBannerState())
    val aiBanner: StateFlow<AiBannerState> = _aiBanner.asStateFlow()

    private val _darkTheme = MutableStateFlow(false)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var timerJob: Job? = null

    private val coreFlow = combine(
        repository.profile,
        repository.subjects,
        repository.timetable,
        repository.goals,
        repository.exams,
    ) { profile, subjects, timetable, goals, exams ->
        CoreBundle(profile, subjects, timetable, goals, exams)
    }

    private val secondaryFlow = combine(
        repository.homework,
        repository.revisionTasks,
        repository.notes,
        repository.studySessions,
        repository.reminders,
    ) { homework, revisionTasks, notes, sessions, reminders ->
        SecondaryBundle(homework, revisionTasks, notes, sessions, reminders)
    }

    val uiState: StateFlow<StudyUiState> = combine(coreFlow, secondaryFlow) { core, sec ->
        val p = core.profile ?: StudentProfileEntity()
        val totalFocus = sec.sessions.filter { it.sessionType == "FOCUS" }.sumOf { it.durationMinutes }
        val badges = MotivationCatalog.computeAchievements(
            goalsCompleted = core.goals.count { it.isCompleted },
            homeworkCompleted = sec.homework.count { it.isCompleted },
            focusMinutesTotal = totalFocus,
            notesCount = sec.notes.size,
            examsCount = core.exams.size,
            revisionDone = sec.revisionTasks.count { it.isCompleted },
            streakDays = p.streakDays,
        )
        StudyUiState(
            profile = p,
            subjects = core.subjects,
            timetable = core.timetable,
            goals = core.goals,
            exams = core.exams,
            homework = sec.homework,
            revisionTasks = sec.revisionTasks,
            notes = sec.notes,
            studySessions = sec.sessions,
            reminders = sec.reminders,
            achievements = badges,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudyUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultSubjects()
        }
        viewModelScope.launch {
            uiState.collect { state ->
                val todaySessions = state.studySessions.count {
                    it.dateKey == state.todayKey && it.sessionType == "FOCUS"
                }
                _pomodoro.update { current ->
                    val subj = if (state.subjects.isNotEmpty() && state.subjects.none { it.name == current.selectedSubject }) {
                        state.subjects.first().name
                    } else {
                        current.selectedSubject
                    }
                    current.copy(
                        selectedSubject = subj,
                        completedFocusSessionsToday = todaySessions,
                    )
                }
            }
        }
    }

    fun toggleDarkTheme() {
        _darkTheme.value = !_darkTheme.value
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearAiBanner() {
        _aiBanner.value = AiBannerState()
    }

    private fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // Profile
    fun saveProfile(name: String, classGrade: Int, schoolName: String, dailyTargetMinutes: Int) {
        viewModelScope.launch {
            val current = uiState.value.profile
            repository.saveProfile(
                current.copy(
                    id = 1,
                    name = name.trim(),
                    classGrade = classGrade.coerceIn(1, 12),
                    schoolName = schoolName.trim(),
                    dailyTargetMinutes = dailyTargetMinutes.coerceIn(15, 600),
                    onboardingCompleted = true,
                )
            )
            showMessage("Student profile saved")
        }
    }

    // Subjects
    fun addSubject(name: String, colorHex: Long, iconKey: String, targetHours: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSubject(
                SubjectEntity(
                    name = name.trim(),
                    colorHex = colorHex,
                    iconKey = iconKey,
                    targetHoursPerWeek = targetHours.coerceIn(1, 40),
                )
            )
            showMessage("Added $name")
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            showMessage("Removed ${subject.name}")
        }
    }

    // Timetable
    fun addTimetableSlot(
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        subjectName: String,
        topic: String,
        colorHex: Long,
        reminderEnabled: Boolean,
    ) {
        viewModelScope.launch {
            val id = repository.saveTimetableSlot(
                TimetableSlotEntity(
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    subjectName = subjectName,
                    topic = topic.trim(),
                    colorHex = colorHex,
                    reminderEnabled = reminderEnabled,
                )
            )
            if (reminderEnabled) {
                val trigger = System.currentTimeMillis() + 30 * 60_000L
                val rId = repository.addReminder(
                    ReminderEntity(
                        title = "Study Time: $subjectName",
                        message = if (topic.isBlank()) "$startTime - $endTime session" else "$topic ($startTime - $endTime)",
                        type = "STUDY",
                        triggerAtMillis = trigger,
                        isEnabled = true,
                    )
                )
                ReminderNotifier.scheduleReminder(
                    getApplication(),
                    rId + id,
                    "Study Time: $subjectName",
                    if (topic.isBlank()) "Scheduled at $startTime" else "$topic at $startTime",
                    trigger,
                )
            }
            showMessage("Timetable slot saved")
        }
    }

    fun deleteTimetableSlot(slot: TimetableSlotEntity) {
        viewModelScope.launch {
            repository.deleteTimetableSlot(slot)
            showMessage("Slot removed")
        }
    }

    fun generateSampleAiTimetable() {
        viewModelScope.launch {
            _aiBanner.value = AiBannerState(isLoading = true)
            val state = uiState.value
            val result = aiRepository.suggestSmartTimetable(
                classGrade = state.profile.classGrade,
                subjects = state.subjects.map { it.name },
                dailyTargetMinutes = state.profile.dailyTargetMinutes,
            )
            result.slots.forEach { slot ->
                repository.saveTimetableSlot(slot.toEntity())
            }
            _aiBanner.value = AiBannerState(
                isLoading = false,
                message = result.note,
                isSampleOffline = result.isSampleOffline,
            )
            showMessage("Added 3 sample timetable slots")
        }
    }

    // Daily Goals
    fun addGoal(title: String, subjectName: String, targetMinutes: Int, priority: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addGoal(
                DailyGoalEntity(
                    title = title.trim(),
                    subjectName = subjectName,
                    targetMinutes = targetMinutes.coerceIn(5, 360),
                    dateKey = DateHelper.todayKey(),
                    priority = priority,
                )
            )
            showMessage("Daily goal added")
        }
    }

    fun toggleGoalCompleted(goal: DailyGoalEntity) {
        viewModelScope.launch {
            val nowDone = !goal.isCompleted
            repository.updateGoal(goal.copy(isCompleted = nowDone))
            if (nowDone) {
                bumpStreakIfNeeded()
                repository.logStudySession(goal.subjectName, goal.targetMinutes.coerceAtLeast(10), "FOCUS")
            }
        }
    }

    fun deleteGoal(goal: DailyGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // Exams & Auto Revision Planner
    fun addExam(
        title: String,
        subjectName: String,
        examDateMillis: Long,
        chapters: String,
        importantQuestions: String,
        colorHex: Long,
        reminderEnabled: Boolean,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val examId = repository.saveExamAndAutoPlan(
                ExamEntity(
                    title = title.trim(),
                    subjectName = subjectName,
                    examDateMillis = examDateMillis,
                    chapters = chapters.trim(),
                    importantQuestions = importantQuestions.trim(),
                    colorHex = colorHex,
                    reminderEnabled = reminderEnabled,
                )
            )
            if (reminderEnabled) {
                val reminderTime = (examDateMillis - 86_400_000L).coerceAtLeast(System.currentTimeMillis() + 60_000L)
                val rId = repository.addReminder(
                    ReminderEntity(
                        title = "Upcoming Exam: $subjectName",
                        message = "$title on ${DateHelper.formatShortDate(examDateMillis)}",
                        type = "EXAM",
                        triggerAtMillis = reminderTime,
                        isEnabled = true,
                    )
                )
                ReminderNotifier.scheduleReminder(
                    getApplication(),
                    rId + examId,
                    "Upcoming Exam: $subjectName",
                    "$title on ${DateHelper.formatShortDate(examDateMillis)}",
                    reminderTime,
                )
            }
            showMessage("Exam saved & revision plan created")
        }
    }

    fun updateExam(exam: ExamEntity) {
        viewModelScope.launch {
            repository.updateExam(exam)
        }
    }

    fun regenerateRevisionPlan(exam: ExamEntity) {
        viewModelScope.launch {
            repository.autoGenerateRevisionTasks(exam)
            showMessage("Revision tasks organized for ${exam.subjectName}")
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            repository.deleteExam(exam)
            showMessage("Exam deleted")
        }
    }

    fun suggestImportantQuestions(exam: ExamEntity) {
        viewModelScope.launch {
            _aiBanner.value = AiBannerState(isLoading = true)
            val result = aiRepository.suggestImportantQuestions(
                classGrade = uiState.value.profile.classGrade,
                subject = exam.subjectName,
                chapters = exam.chapters,
            )
            val updated = buildString {
                if (exam.importantQuestions.isNotBlank()) {
                    appendLine(exam.importantQuestions.trim())
                    appendLine()
                }
                append(result.content)
            }
            repository.updateExam(exam.copy(importantQuestions = updated))
            _aiBanner.value = AiBannerState(
                isLoading = false,
                message = "Added sample practice questions (offline mode). Connect Firebase AI Logic for live Gemini questions.",
                isSampleOffline = result.isSampleOffline,
            )
        }
    }

    // Revision Tasks
    fun toggleRevisionTask(task: RevisionTaskEntity) {
        viewModelScope.launch {
            val nowDone = !task.isCompleted
            repository.updateRevisionTask(task.copy(isCompleted = nowDone))
            if (nowDone) {
                bumpStreakIfNeeded()
                val exam = uiState.value.exams.firstOrNull { it.id == task.examId }
                if (exam != null) {
                    val all = uiState.value.revisionTasks.filter { it.examId == exam.id }
                    val doneCount = all.count { if (it.id == task.id) nowDone else it.isCompleted }
                    val pct = if (all.isEmpty()) 0 else (doneCount * 100) / all.size
                    repository.updateExam(exam.copy(preparedPercent = pct))
                }
            }
        }
    }

    fun deleteRevisionTask(task: RevisionTaskEntity) {
        viewModelScope.launch {
            repository.deleteRevisionTask(task)
        }
    }

    // Homework
    fun addHomework(
        title: String,
        subjectName: String,
        description: String,
        dueDateMillis: Long,
        reminderEnabled: Boolean,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val id = repository.addHomework(
                HomeworkEntity(
                    title = title.trim(),
                    subjectName = subjectName,
                    description = description.trim(),
                    dueDateMillis = dueDateMillis,
                    reminderEnabled = reminderEnabled,
                )
            )
            if (reminderEnabled) {
                val reminderTime = (dueDateMillis - 4 * 3_600_000L).coerceAtLeast(System.currentTimeMillis() + 60_000L)
                val rId = repository.addReminder(
                    ReminderEntity(
                        title = "Homework Due: $subjectName",
                        message = "$title (Due ${DateHelper.formatShortDate(dueDateMillis)})",
                        type = "HOMEWORK",
                        triggerAtMillis = reminderTime,
                        isEnabled = true,
                    )
                )
                ReminderNotifier.scheduleReminder(
                    getApplication(),
                    rId + id,
                    "Homework Due: $subjectName",
                    "$title due soon",
                    reminderTime,
                )
            }
            showMessage("Homework added")
        }
    }

    fun toggleHomework(hw: HomeworkEntity) {
        viewModelScope.launch {
            val nowDone = !hw.isCompleted
            repository.updateHomework(hw.copy(isCompleted = nowDone))
            if (nowDone) {
                bumpStreakIfNeeded()
                showMessage("Great job finishing ${hw.title}!")
            }
        }
    }

    fun deleteHomework(hw: HomeworkEntity) {
        viewModelScope.launch {
            repository.deleteHomework(hw)
        }
    }

    // Notes
    fun saveNote(existingId: Long?, subjectName: String, title: String, content: String, colorHex: Long) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            val note = NoteEntity(
                id = existingId ?: 0L,
                subjectName = subjectName,
                title = title.trim().ifBlank { "$subjectName Note" },
                content = content.trim(),
                updatedAtMillis = System.currentTimeMillis(),
                colorHex = colorHex,
            )
            if (existingId != null && existingId > 0L) {
                repository.updateNote(note)
                showMessage("Note updated")
            } else {
                repository.saveNote(note)
                showMessage("Note saved")
            }
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            showMessage("Note deleted")
        }
    }

    // Manual Study Log (for offline study progress)
    fun logManualStudyMinutes(subjectName: String, minutes: Int) {
        viewModelScope.launch {
            repository.logStudySession(subjectName, minutes.coerceIn(5, 300), "FOCUS")
            bumpStreakIfNeeded()
            showMessage("Logged $minutes min for $subjectName")
        }
    }

    // Reminders
    fun addReminder(title: String, message: String, type: String, triggerAtMillis: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val id = repository.addReminder(
                ReminderEntity(
                    title = title.trim(),
                    message = message.trim().ifBlank { "Scheduled study reminder" },
                    type = type,
                    triggerAtMillis = triggerAtMillis,
                    isEnabled = true,
                )
            )
            ReminderNotifier.scheduleReminder(getApplication(), id, title.trim(), message.trim(), triggerAtMillis)
            showMessage("Reminder scheduled")
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val enabled = !reminder.isEnabled
            repository.updateReminder(reminder.copy(isEnabled = enabled))
            if (enabled) {
                ReminderNotifier.scheduleReminder(
                    getApplication(),
                    reminder.id,
                    reminder.title,
                    reminder.message,
                    reminder.triggerAtMillis,
                )
            } else {
                ReminderNotifier.cancelReminder(getApplication(), reminder.id)
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            ReminderNotifier.cancelReminder(getApplication(), reminder.id)
            repository.deleteReminder(reminder)
        }
    }

    fun sendTestNotification() {
        ReminderNotifier.showNotification(
            getApplication(),
            9999,
            "Smart Study Planner",
            "Reminders are working! Time to ace your next study session.",
        )
        showMessage("Test reminder notification sent")
    }

    // Pomodoro Timer
    fun selectPomodoroMode(mode: PomodoroMode) {
        timerJob?.cancel()
        val secs = mode.durationMinutes * 60
        _pomodoro.update {
            it.copy(mode = mode, totalSeconds = secs, remainingSeconds = secs, isRunning = false)
        }
    }

    fun selectPomodoroSubject(subjectName: String) {
        _pomodoro.update { it.copy(selectedSubject = subjectName) }
    }

    fun togglePomodoroTimer() {
        val current = _pomodoro.value
        if (current.isRunning) {
            timerJob?.cancel()
            _pomodoro.update { it.copy(isRunning = false) }
        } else {
            _pomodoro.update { it.copy(isRunning = true) }
            timerJob = viewModelScope.launch {
                while (_pomodoro.value.remainingSeconds > 0 && _pomodoro.value.isRunning) {
                    delay(1000L)
                    _pomodoro.update { state ->
                        if (!state.isRunning) state
                        else state.copy(remainingSeconds = (state.remainingSeconds - 1).coerceAtLeast(0))
                    }
                }
                if (_pomodoro.value.remainingSeconds == 0 && _pomodoro.value.isRunning) {
                    onPomodoroFinished()
                }
            }
        }
    }

    fun resetPomodoroTimer() {
        timerJob?.cancel()
        _pomodoro.update {
            it.copy(remainingSeconds = it.totalSeconds, isRunning = false)
        }
    }

    fun completePomodoroEarly() {
        timerJob?.cancel()
        val state = _pomodoro.value
        val elapsedMins = ((state.totalSeconds - state.remainingSeconds) / 60).coerceAtLeast(1)
        if (state.mode == PomodoroMode.FOCUS) {
            viewModelScope.launch {
                repository.logStudySession(state.selectedSubject, elapsedMins, "FOCUS")
                bumpStreakIfNeeded()
                showMessage("Saved $elapsedMins min focus session!")
            }
        }
        _pomodoro.update {
            it.copy(remainingSeconds = it.totalSeconds, isRunning = false)
        }
    }

    private suspend fun onPomodoroFinished() {
        val finished = _pomodoro.value
        vibrateBriefly()
        if (finished.mode == PomodoroMode.FOCUS) {
            repository.logStudySession(finished.selectedSubject, finished.mode.durationMinutes, "FOCUS")
            bumpStreakIfNeeded()
            ReminderNotifier.showNotification(
                getApplication(),
                2001,
                "Focus Session Complete!",
                "Awesome work on ${finished.selectedSubject}! Enjoy a 5-minute break.",
            )
            selectPomodoroMode(PomodoroMode.SHORT_BREAK)
            showMessage("25-min focus saved! Take a 5-min break.")
        } else {
            ReminderNotifier.showNotification(
                getApplication(),
                2002,
                "Break Finished",
                "Ready for your next 25-minute focus sprint?",
            )
            selectPomodoroMode(PomodoroMode.FOCUS)
            showMessage("Break over! Ready to study.")
        }
    }

    private suspend fun bumpStreakIfNeeded() {
        val p = uiState.value.profile
        val today = DateHelper.todayKey()
        if (p.lastStudyDateKey != today) {
            val newStreak = if (p.lastStudyDateKey.isBlank()) 1 else p.streakDays + 1
            repository.saveProfile(p.copy(id = 1, streakDays = newStreak, lastStudyDateKey = today))
        }
    }

    private fun vibrateBriefly() {
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(300)
            }
        } catch (_: Exception) {
            // Safe ignore if device has no vibrator
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

private data class CoreBundle(
    val profile: StudentProfileEntity?,
    val subjects: List<SubjectEntity>,
    val timetable: List<TimetableSlotEntity>,
    val goals: List<DailyGoalEntity>,
    val exams: List<ExamEntity>,
)

private data class SecondaryBundle(
    val homework: List<HomeworkEntity>,
    val revisionTasks: List<RevisionTaskEntity>,
    val notes: List<NoteEntity>,
    val sessions: List<StudySessionEntity>,
    val reminders: List<ReminderEntity>,
)
