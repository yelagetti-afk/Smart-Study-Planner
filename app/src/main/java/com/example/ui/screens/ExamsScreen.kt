package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateHelper
import com.example.data.ExamEntity
import com.example.data.RevisionTaskEntity
import com.example.data.SubjectEntity
import com.example.ui.AiBannerState
import com.example.ui.StudyUiState
import com.example.ui.components.AiOfflineNoticeBanner
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.components.SubjectChipPicker
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IrisPurple
import com.example.ui.theme.RoyalBlue
import java.util.Calendar

@Composable
fun ExamsScreen(
    state: StudyUiState,
    aiBanner: AiBannerState,
    onAddExam: (String, String, Long, String, String, Long, Boolean) -> Unit,
    onDeleteExam: (ExamEntity) -> Unit,
    onRegenerateRevision: (ExamEntity) -> Unit,
    onSuggestQuestions: (ExamEntity) -> Unit,
    onToggleRevision: (RevisionTaskEntity) -> Unit,
    onDeleteRevision: (RevisionTaskEntity) -> Unit,
    onDismissAiBanner: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddExamDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Exams & Revision",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Button(
                onClick = { showAddExamDialog = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("add_exam_btn"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Exam")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedPillTabs(
            tabs = listOf("Exams (${state.exams.size})", "Revision Plan (${state.revisionTasks.size})"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
        )
        Spacer(modifier = Modifier.height(12.dp))
        AiOfflineNoticeBanner(aiState = aiBanner, onDismiss = onDismissAiBanner)

        if (selectedTab == 0) {
            ExamsList(
                exams = state.exams,
                onAddClick = { showAddExamDialog = true },
                onDelete = onDeleteExam,
                onRegenerate = onRegenerateRevision,
                onSuggestQuestions = onSuggestQuestions,
            )
        } else {
            RevisionPlanList(
                tasks = state.revisionTasks,
                hasExams = state.exams.isNotEmpty(),
                onAddExamClick = { showAddExamDialog = true },
                onToggle = onToggleRevision,
                onDelete = onDeleteRevision,
            )
        }
    }

    if (showAddExamDialog) {
        AddExamDialog(
            subjects = state.subjects,
            onDismiss = { showAddExamDialog = false },
            onSave = { title, subject, date, chapters, questions, color, reminder ->
                onAddExam(title, subject, date, chapters, questions, color, reminder)
                showAddExamDialog = false
            },
        )
    }
}

@Composable
private fun ExamsList(
    exams: List<ExamEntity>,
    onAddClick: () -> Unit,
    onDelete: (ExamEntity) -> Unit,
    onRegenerate: (ExamEntity) -> Unit,
    onSuggestQuestions: (ExamEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (exams.isEmpty()) {
            item {
                EmptyStudyState(
                    title = "No exams added yet",
                    subtitle = "Add your upcoming tests with chapters and we'll automatically organize your revision schedule.",
                    actionLabel = "Add First Exam",
                    onAction = onAddClick,
                )
            }
        } else {
            items(exams, key = { it.id }) { exam ->
                val days = DateHelper.daysUntil(exam.examDateMillis)
                val accent = Color(exam.colorHex)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${exam.subjectName} • ${exam.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = DateHelper.formatFullDate(exam.examDateMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (days <= 3L) AmberSoft else EmeraldSoft,
                            ) {
                                Text(
                                    text = when {
                                        days < 0L -> "Passed"
                                        days == 0L -> "Today!"
                                        else -> "${days}d left"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (days <= 3L) Color(0xFFB45309) else Color(0xFF047857),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            IconButton(onClick = { onDelete(exam) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete exam",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Revision Progress", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${exam.preparedPercent}%", style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (exam.preparedPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = accent,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        )

                        if (exam.chapters.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Chapters", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = exam.chapters,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (exam.importantQuestions.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Important Questions", style = MaterialTheme.typography.labelLarge, color = IrisPurple)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = exam.importantQuestions,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onRegenerate(exam) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Re-Plan", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onSuggestQuestions(exam) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = IrisPurple, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sample Qs", maxLines = 1, color = IrisPurple)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionPlanList(
    tasks: List<RevisionTaskEntity>,
    hasExams: Boolean,
    onAddExamClick: () -> Unit,
    onToggle: (RevisionTaskEntity) -> Unit,
    onDelete: (RevisionTaskEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (tasks.isEmpty()) {
            item {
                EmptyStudyState(
                    title = if (hasExams) "No revision tasks left" else "Auto-organize your revision",
                    subtitle = "Add an exam with chapter names and Smart Study Planner will schedule First Pass, Practice, and Quick Recap tasks automatically.",
                    actionLabel = "Add Exam",
                    onAction = onAddExamClick,
                )
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                val stageColor = when (task.stage) {
                    "First Pass" -> RoyalBlue
                    "Practice" -> IrisPurple
                    else -> EmeraldSuccess
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(task) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onToggle(task) }) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle revision task",
                                tint = if (task.isCompleted) EmeraldSuccess else stageColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.chapterTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${task.subjectName} • ${DateHelper.formatShortDate(task.scheduledDateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = stageColor.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = task.stage,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = stageColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDelete(task) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete revision task",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddExamDialog(
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String, String, Long, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "Mathematics") }
    var selectedColor by remember { mutableLongStateOf(subjects.firstOrNull()?.colorHex ?: 0xFF7C3AED) }
    var examDateMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 7 * 86_400_000L) }
    var chapters by remember { mutableStateOf("") }
    var importantQuestions by remember { mutableStateOf("") }
    var reminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exam") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Exam Name (e.g., Mid-Term Test)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exam_title_input"),
                )
                SubjectChipPicker(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = {
                        selectedSubject = it.name
                        selectedColor = it.colorHex
                    },
                )
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = examDateMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                cal.set(y, m, d, 9, 0, 0)
                                examDateMillis = cal.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Date: ${DateHelper.formatFullDate(examDateMillis)}")
                }
                OutlinedTextField(
                    value = chapters,
                    onValueChange = { chapters = it },
                    label = { Text("Chapters (comma or new line)") },
                    placeholder = { Text("Ch 1 Linear Equations, Ch 2 Triangles") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
                OutlinedTextField(
                    value = importantQuestions,
                    onValueChange = { importantQuestions = it },
                    label = { Text("Important Questions (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Exam reminder (1 day before)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, selectedSubject, examDateMillis, chapters, importantQuestions, selectedColor, reminder) },
                enabled = title.isNotBlank(),
            ) {
                Text("Save & Plan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
