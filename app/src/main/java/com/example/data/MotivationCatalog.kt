package com.example.data

import java.util.Calendar

data class MotivationQuote(
    val quote: String,
    val author: String,
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progress: Float,
    val iconKey: String,
)

object MotivationCatalog {
    val quotes = listOf(
        MotivationQuote("Small daily steps build big exam confidence.", "Study Coach"),
        MotivationQuote("Success is the sum of small efforts, repeated day in and day out.", "Robert Collier"),
        MotivationQuote("Focus on progress, not perfection. One chapter at a time!", "Smart Study"),
        MotivationQuote("The secret of getting ahead is getting started.", "Mark Twain"),
        MotivationQuote("Understanding beats memorizing every single time.", "Study Coach"),
        MotivationQuote("You don't have to be great to start, you just have to start.", "Zig Ziglar"),
        MotivationQuote("Mistakes are proof that you are practicing and growing.", "Growth Mindset"),
        MotivationQuote("A 25-minute focused session beats 2 hours of distracted reading.", "Pomodoro Principle"),
        MotivationQuote("Believe in your preparation. Calm minds remember more.", "Exam Mindset"),
        MotivationQuote("Every problem you solve today makes tomorrow's test easier.", "Smart Study"),
        MotivationQuote("Dream big, plan smart, study consistently.", "Daily Spark"),
        MotivationQuote("Discipline is choosing between what you want now and what you want most.", "Abraham Lincoln"),
    )

    fun quoteOfTheDay(): MotivationQuote {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return quotes[dayOfYear % quotes.size]
    }

    fun computeAchievements(
        goalsCompleted: Int,
        homeworkCompleted: Int,
        focusMinutesTotal: Int,
        notesCount: Int,
        examsCount: Int,
        revisionDone: Int,
        streakDays: Int,
    ): List<AchievementBadge> = listOf(
        AchievementBadge(
            id = "first_goal",
            title = "Goal Getter",
            subtitle = "Complete 1 daily study goal",
            unlocked = goalsCompleted >= 1,
            progress = (goalsCompleted / 1f).coerceIn(0f, 1f),
            iconKey = "flag",
        ),
        AchievementBadge(
            id = "five_goals",
            title = "Consistency Star",
            subtitle = "Complete 5 daily goals ($goalsCompleted/5)",
            unlocked = goalsCompleted >= 5,
            progress = (goalsCompleted / 5f).coerceIn(0f, 1f),
            iconKey = "star",
        ),
        AchievementBadge(
            id = "pomodoro_starter",
            title = "Deep Focus",
            subtitle = "Log 25 mins of focused study ($focusMinutesTotal/25)",
            unlocked = focusMinutesTotal >= 25,
            progress = (focusMinutesTotal / 25f).coerceIn(0f, 1f),
            iconKey = "timer",
        ),
        AchievementBadge(
            id = "pomodoro_pro",
            title = "Focus Champion",
            subtitle = "Complete 120 mins of study ($focusMinutesTotal/120)",
            unlocked = focusMinutesTotal >= 120,
            progress = (focusMinutesTotal / 120f).coerceIn(0f, 1f),
            iconKey = "bolt",
        ),
        AchievementBadge(
            id = "hw_hero",
            title = "Homework Hero",
            subtitle = "Finish 3 homework tasks ($homeworkCompleted/3)",
            unlocked = homeworkCompleted >= 3,
            progress = (homeworkCompleted / 3f).coerceIn(0f, 1f),
            iconKey = "task",
        ),
        AchievementBadge(
            id = "note_taker",
            title = "Smart Note Maker",
            subtitle = "Save 3 subject-wise notes ($notesCount/3)",
            unlocked = notesCount >= 3,
            progress = (notesCount / 3f).coerceIn(0f, 1f),
            iconKey = "note",
        ),
        AchievementBadge(
            id = "exam_ready",
            title = "Exam Strategist",
            subtitle = "Add an exam & finish 2 revisions ($revisionDone/2)",
            unlocked = examsCount >= 1 && revisionDone >= 2,
            progress = if (examsCount == 0) 0f else (revisionDone / 2f).coerceIn(0f, 1f),
            iconKey = "trophy",
        ),
        AchievementBadge(
            id = "streak_3",
            title = "3-Day Streak",
            subtitle = "Study 3 days in a row ($streakDays/3)",
            unlocked = streakDays >= 3,
            progress = (streakDays / 3f).coerceIn(0f, 1f),
            iconKey = "flame",
        ),
    )
}
