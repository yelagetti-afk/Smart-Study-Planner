package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.DailyGoalEntity
import com.example.data.DateHelper
import com.example.data.HomeworkEntity
import com.example.data.SubjectEntity
import com.example.data.TimetableSlotEntity
import com.example.ui.AiBannerState
import com.example.ui.StudyUiState
import com.example.ui.components.AiOfflineNoticeBanner
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.components.SubjectChipPicker
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseAlert
import java.util.Calendar
import java.util.Locale

@Composable
fun PlanScreen(
    state: StudyUiState,
    aiBanner: AiBannerState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAddTimetableSlot: (Int, String, String, String, String, Long, Boolean) -> Unit,
    onDeleteTimetableSlot: (TimetableSlotEntity) -> Unit,
    onGenerateSampleTimetable: () -> Unit,
    onDismissAiBanner: () -> Unit,
    onAddGoal: (String, String, Int, Int) -> Unit,
    onToggleGoal: (DailyGoalEntity) -> Unit,
    onDeleteGoal: (DailyGoalEntity) -> Unit,
    onAddHomework: (String, String, String, Long, Boolean) -> Unit,
    onToggleHomework: (HomeworkEntity) -> Unit,
    onDeleteHomework: (HomeworkEntity) -> Unit,
) {
    var showSlotDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showHomeworkDialog by remember { mutableStateOf(false) }
    var selectedDayFilter by remember { mutableIntStateOf(-1) } // -1 = All Week, 0..7 specific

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
                text = "Study Plan",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Button(
                onClick = {
                    when (selectedTab) {
                        0 -> showSlotDialog = true
                        1 -> showGoalDialog = true
                        else -> showHomeworkDialog = true
                    }
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("plan_add_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    when (selectedTab) {
                        0 -> "Add Slot"
                        1 -> "Add Goal"
                        else -> "Add HW"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SegmentedPillTabs(
            tabs = listOf("Timetable", "Goals", "Homework"),
            selectedIndex = selectedTab,
            onSelect = onSelectTab,
        )
        Spacer(modifier = Modifier.height(12.dp))
        AiOfflineNoticeBanner(aiState = aiBanner, onDismiss = onDismissAiBanner)

        when (selectedTab) {
            0 -> TimetableSection(
                slots = state.timetable,
                selectedDay = selectedDayFilter,
                onSelectDay = { selectedDayFilter = it },
                onGenerateSample = onGenerateSampleTimetable,
                onAddClick = { showSlotDialog = true },
                onDelete = onDeleteTimetableSlot,
            )
            1 -> GoalsSection(
                goals = state.goals,
                onAddClick = { showGoalDialog = true },
                onToggle = onToggleGoal,
                onDelete = onDeleteGoal,
            )
            else -> HomeworkSection(
                homework = state.homework,
                onAddClick = { showHomeworkDialog = true },
                onToggle = onToggleHomework,
                onDelete = onDeleteHomework,
            )
        }
    }

    if (showSlotDialog) {
        AddTimetableSlotDialog(
            subjects = state.subjects,
            onDismiss = { showSlotDialog = false },
            onSave = { day, start, end, subject, topic, color, reminder ->
                onAddTimetableSlot(day, start, end, subject, topic, color, reminder)
                showSlotDialog = false
            },
        )
    }

    if (showGoalDialog) {
        AddGoalDialog(
            subjects = state.subjects,
            onDismiss = { showGoalDialog = false },
            onSave = { title, subject, mins, priority ->
                onAddGoal(title, subject, mins, priority)
                showGoalDialog = false
            },
        )
    }

    if (showHomeworkDialog) {
        AddHomeworkDialog(
            subjects = state.subjects,
            onDismiss = { showHomeworkDialog = false },
            onSave = { title, subject, desc, due, reminder ->
                onAddHomework(title, subject, desc, due, reminder)
                showHomeworkDialog = false
            },
        )
    }
}

@Composable
private fun TimetableSection(
    slots: List<TimetableSlotEntity>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onGenerateSample: () -> Unit,
    onAddClick: () -> Unit,
    onDelete: (TimetableSlotEntity) -> Unit,
) {
    val filtered = remember(slots, selectedDay) {
        if (selectedDay == -1) slots
        else slots.filter { it.dayOfWeek == selectedDay || it.dayOfWeek == 0 }
    }
    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(-1 to "All", 0 to "Daily", 1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
                items(options) { (code, label) ->
                    FilterChip(
                        selected = selectedDay == code,
                        onClick = { onSelectDay(code) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onGenerateSample,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_sample_timetable_btn"),
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Auto-Fill Sample Schedule (Offline AI Preview)",
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStudyState(
                    title = "No timetable slots yet",
                    subtitle = "Create customizable daily or weekly study slots to build a steady routine.",
                    actionLabel = "Add First Slot",
                    onAction = onAddClick,
                )
            }
        } else {
            items(filtered, key = { it.id }) { slot ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(slot.colorHex)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = slot.subjectName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(slot.colorHex).copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = DateHelper.dayOfWeekLabel(slot.dayOfWeek),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(slot.colorHex),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (slot.topic.isNotBlank()) {
                                Text(
                                    text = slot.topic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${slot.startTime} – ${slot.endTime}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (slot.reminderEnabled) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        contentDescription = "Reminder enabled",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDelete(slot) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete timetable slot",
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
private fun GoalsSection(
    goals: List<DailyGoalEntity>,
    onAddClick: () -> Unit,
    onToggle: (DailyGoalEntity) -> Unit,
    onDelete: (DailyGoalEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (goals.isEmpty()) {
            item {
                EmptyStudyState(
                    title = "Set today's study targets",
                    subtitle = "Break big chapters into achievable daily goals and tick them off as you finish.",
                    actionLabel = "Add Study Goal",
                    onAction = onAddClick,
                )
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val pColor = when (goal.priority) {
                    3 -> RoseAlert
                    2 -> AmberWarn
                    else -> EmeraldSuccess
                }
                val pLabel = when (goal.priority) {
                    3 -> "High"
                    2 -> "Medium"
                    else -> "Low"
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(goal) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onToggle(goal) }) {
                            Icon(
                                imageVector = if (goal.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle completion",
                                tint = if (goal.isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = if (goal.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${goal.subjectName} • ${goal.targetMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = pColor.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = pLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDelete(goal) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete goal",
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
private fun HomeworkSection(
    homework: List<HomeworkEntity>,
    onAddClick: () -> Unit,
    onToggle: (HomeworkEntity) -> Unit,
    onDelete: (HomeworkEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (homework.isEmpty()) {
            item {
                EmptyStudyState(
                    title = "No homework tracked yet",
                    subtitle = "Add assignments with deadlines and get gentle reminders before they're due.",
                    actionLabel = "Add Homework",
                    onAction = onAddClick,
                )
            }
        } else {
            items(homework, key = { it.id }) { hw ->
                val days = DateHelper.daysUntil(hw.dueDateMillis)
                val statusColor = when {
                    hw.isCompleted -> EmeraldSuccess
                    days < 0L -> RoseAlert
                    days <= 1L -> AmberWarn
                    else -> MaterialTheme.colorScheme.primary
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(hw) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onToggle(hw) }) {
                            Icon(
                                imageVector = if (hw.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle homework done",
                                tint = if (hw.isCompleted) EmeraldSuccess else statusColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hw.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (hw.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (hw.description.isNotBlank()) {
                                Text(
                                    text = hw.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${hw.subjectName} • Due ${DateHelper.formatShortDate(hw.dueDateMillis)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = statusColor,
                                )
                            }
                        }
                        IconButton(onClick = { onDelete(hw) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete homework",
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
private fun AddTimetableSlotDialog(
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, Long, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var day by remember { mutableIntStateOf(0) }
    var startTime by remember { mutableStateOf("16:00") }
    var endTime by remember { mutableStateOf("17:00") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "Mathematics") }
    var selectedColor by remember { mutableLongStateOf(subjects.firstOrNull()?.colorHex ?: 0xFF2563EB) }
    var topic by remember { mutableStateOf("") }
    var reminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Timetable Slot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Subject", style = MaterialTheme.typography.labelLarge)
                SubjectChipPicker(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = {
                        selectedSubject = it.name
                        selectedColor = it.colorHex
                    },
                )
                Text("Repeat", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((0..7).toList()) { d ->
                        FilterChip(
                            selected = day == d,
                            onClick = { day = d },
                            label = { Text(DateHelper.dayOfWeekLabel(d)) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                startTime = String.format(Locale.US, "%02d:%02d", h, m)
                            }, 16, 0, true).show()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Start: $startTime")
                    }
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, h, m ->
                                endTime = String.format(Locale.US, "%02d:%02d", h, m)
                            }, 17, 0, true).show()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("End: $endTime")
                    }
                }
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Chapter / Topic (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Set reminder notification", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(day, startTime, endTime, selectedSubject, topic, selectedColor, reminder) }) {
                Text("Save Slot")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun AddGoalDialog(
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "Mathematics") }
    var minsText by remember { mutableStateOf("30") }
    var priority by remember { mutableIntStateOf(2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Daily Study Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Title (e.g., Solve 10 Algebra sums)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_title_input"),
                )
                SubjectChipPicker(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it.name },
                )
                OutlinedTextField(
                    value = minsText,
                    onValueChange = { minsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target minutes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "Low", 2 to "Medium", 3 to "High").forEach { (p, label) ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, selectedSubject, minsText.toIntOrNull() ?: 30, priority) },
                enabled = title.isNotBlank(),
            ) {
                Text("Add Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun AddHomeworkDialog(
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "Mathematics") }
    var dueMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 86_400_000L) }
    var reminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Homework") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Homework Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("hw_title_input"),
                )
                SubjectChipPicker(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it.name },
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Details / Pages (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                cal.set(y, m, d, 18, 0, 0)
                                dueMillis = cal.timeInMillis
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
                    Text("Due Date: ${DateHelper.formatFullDate(dueMillis)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Remind before deadline", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, selectedSubject, desc, dueMillis, reminder) },
                enabled = title.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
