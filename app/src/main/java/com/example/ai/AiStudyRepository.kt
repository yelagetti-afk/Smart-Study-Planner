package com.example.ai

import com.example.data.TimetableSlotEntity
import com.example.ui.theme.SubjectColors
import kotlinx.coroutines.delay

data class AiSuggestedSlot(
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val topic: String,
    val colorHex: Long,
) {
    fun toEntity() = TimetableSlotEntity(
        dayOfWeek = dayOfWeek,
        startTime = startTime,
        endTime = endTime,
        subjectName = subjectName,
        topic = topic,
        colorHex = colorHex,
        reminderEnabled = true,
    )
}

data class AiTimetableResult(
    val slots: List<AiSuggestedSlot>,
    val note: String,
    val isSampleOffline: Boolean = true,
)

data class AiTextResult(
    val content: String,
    val isSampleOffline: Boolean = true,
)

/**
 * Abstraction for all AI Study Planner assistant calls.
 * When Firebase AI Logic is enabled, swap in a Gemini-backed implementation.
 */
interface AiStudyRepository {
    suspend fun suggestSmartTimetable(
        classGrade: Int,
        subjects: List<String>,
        dailyTargetMinutes: Int,
    ): AiTimetableResult

    suspend fun suggestImportantQuestions(
        classGrade: Int,
        subject: String,
        chapters: String,
    ): AiTextResult
}

/**
 * Placeholder offline sample implementation used while Firebase AI Logic is not enabled.
 * All UI surfaces displaying this output clearly label it as a sample offline suggestion.
 */
class OfflineSampleAiRepository : AiStudyRepository {
    override suspend fun suggestSmartTimetable(
        classGrade: Int,
        subjects: List<String>,
        dailyTargetMinutes: Int,
    ): AiTimetableResult {
        delay(450)
        val safeSubjects = if (subjects.isEmpty()) {
            listOf("Mathematics", "Science", "English", "History", "Geography")
        } else {
            subjects
        }
        val slotDuration = if (dailyTargetMinutes >= 150) 45 else 35
        val slots = listOf(
            AiSuggestedSlot(
                dayOfWeek = 0,
                startTime = "16:30",
                endTime = if (slotDuration == 45) "17:15" else "17:05",
                subjectName = safeSubjects[0 % safeSubjects.size],
                topic = "Concept practice & solved examples (Class $classGrade)",
                colorHex = SubjectColors[0],
            ),
            AiSuggestedSlot(
                dayOfWeek = 0,
                startTime = "17:30",
                endTime = if (slotDuration == 45) "18:15" else "18:05",
                subjectName = safeSubjects[1 % safeSubjects.size],
                topic = "Chapter reading & key notes summary",
                colorHex = SubjectColors[1],
            ),
            AiSuggestedSlot(
                dayOfWeek = 0,
                startTime = "19:30",
                endTime = "20:05",
                subjectName = safeSubjects[2 % safeSubjects.size],
                topic = "Quick revision & homework wrap-up",
                colorHex = SubjectColors[2],
            ),
        )
        return AiTimetableResult(
            slots = slots,
            note = "Sample balanced schedule created offline for Class $classGrade. Enable Firebase AI Logic for personalized Gemini study plans.",
            isSampleOffline = true,
        )
    }

    override suspend fun suggestImportantQuestions(
        classGrade: Int,
        subject: String,
        chapters: String,
    ): AiTextResult {
        delay(350)
        val firstChapter = chapters.split("\n", ",")
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() } ?: "Main Chapter"
        val sample = buildString {
            appendLine("[Sample Offline Prompt — Class $classGrade $subject]")
            appendLine("1. Explain the core principle of \"$firstChapter\" in your own words with one clear example.")
            appendLine("2. Compare two key terms or formulas from \"$firstChapter\" and show where each is used.")
            appendLine("3. Solve one textbook-style application problem from \"$firstChapter\" step by step.")
            appendLine("4. Write 3 short revision points you would check 10 minutes before the exam.")
        }
        return AiTextResult(content = sample.trim(), isSampleOffline = true)
    }
}
