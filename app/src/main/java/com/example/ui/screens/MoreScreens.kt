package com.example.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateHelper
import com.example.data.MotivationCatalog
import com.example.data.NoteEntity
import com.example.data.ReminderEntity
import com.example.data.SubjectEntity
import com.example.reminders.ReminderNotifier
import com.example.ui.StudyUiState
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.components.SubjectChipPicker
import com.example.ui.components.subjectIconFor
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IrisPurple
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SubjectColors
import java.util.Calendar

enum class MoreDestination(val title: String) {
    HUB("Study Tools"),
    NOTES("Notes"),
    PROGRESS("Progress Charts"),
    SUBJECTS("Subjects"),
    REMINDERS("Smart Reminders"),
    MOTIVATION("Quotes & Badges"),
    PROFILE("Student Profile"),
}

@Composable
fun MoreHubScreen(
    state: StudyUiState,
    onNavigate: (MoreDestination) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "More Tools",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Notes, charts, subjects, reminders & student profile",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            MoreMenuCard("Notes Section", "${state.notes.size} saved subject-wise notes", Icons.Rounded.EditNote, RoyalBlue) {
                onNavigate(MoreDestination.NOTES)
            }
        }
        item {
            MoreMenuCard("Progress Tracker", "Daily, weekly & monthly study charts", Icons.Rounded.BarChart, IrisPurple) {
                onNavigate(MoreDestination.PROGRESS)
            }
        }
        item {
            MoreMenuCard("Subjects", "${state.subjects.size} active subjects (Class ${state.profile.classGrade})", Icons.Rounded.Book, SkyBlue) {
                onNavigate(MoreDestination.SUBJECTS)
            }
        }
        item {
            MoreMenuCard("Smart Reminders", "${state.reminders.count { it.isEnabled }} active notifications", Icons.Rounded.NotificationsActive, AmberWarn) {
                onNavigate(MoreDestination.REMINDERS)
            }
        }
        item {
            val unlocked = state.achievements.count { it.unlocked }
            MoreMenuCard("Motivation & Badges", "$unlocked/${state.achievements.size} achievements unlocked", Icons.Rounded.EmojiEvents, EmeraldSuccess) {
                onNavigate(MoreDestination.MOTIVATION)
            }
        }
        item {
            MoreMenuCard(
                "Student Profile",
                state.profile.name.ifBlank { "Set name, Class 1–12 & school" },
                Icons.Rounded.Person,
                RoyalBlue,
            ) {
                onNavigate(MoreDestination.PROFILE)
            }
        }
    }
}

@Composable
private fun MoreMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("more_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    action: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        action?.invoke()
    }
}

// 10. NOTES SECTION
@Composable
fun NotesScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onSaveNote: (Long?, String, String, String, Long) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
) {
    BackHandler(onBack = onBack)
    var searchQuery by remember { mutableStateOf("") }
    var subjectFilter by remember { mutableStateOf("All") }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.notes, searchQuery, subjectFilter) {
        state.notes.filter { note ->
            (subjectFilter == "All" || note.subjectName == subjectFilter) &&
                (searchQuery.isBlank() || note.title.contains(searchQuery, true) || note.content.contains(searchQuery, true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(
            title = "Subject Notes",
            onBack = onBack,
            action = {
                Button(
                    onClick = {
                        editingNote = null
                        showNoteDialog = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            },
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search notes...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = subjectFilter == "All",
                    onClick = { subjectFilter = "All" },
                    label = { Text("All") },
                )
            }
            items(state.subjects, key = { it.id }) { s ->
                FilterChip(
                    selected = subjectFilter == s.name,
                    onClick = { subjectFilter = s.name },
                    label = { Text(s.name) },
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStudyState(
                        title = "Your smart notebook is ready",
                        subtitle = "Write formulas, summaries, and class highlights organized by subject.",
                        actionLabel = "Write First Note",
                        onAction = {
                            editingNote = null
                            showNoteDialog = true
                        },
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingNote = note
                                showNoteDialog = true
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(note.colorHex).copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        note.subjectName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(note.colorHex),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    DateHelper.formatShortDate(note.updatedAtMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                IconButton(onClick = { onDeleteNote(note) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(note.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            subjects = state.subjects,
            existing = editingNote,
            onDismiss = { showNoteDialog = false },
            onSave = { id, subj, title, content, color ->
                onSaveNote(id, subj, title, content, color)
                showNoteDialog = false
            },
        )
    }
}

@Composable
private fun NoteEditorDialog(
    subjects: List<SubjectEntity>,
    existing: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, Long) -> Unit,
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var selectedSubject by remember { mutableStateOf(existing?.subjectName ?: subjects.firstOrNull()?.name ?: "Mathematics") }
    var selectedColor by remember { mutableLongStateOf(existing?.colorHex ?: subjects.firstOrNull()?.colorHex ?: 0xFF2563EB) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Note" else "Edit Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SubjectChipPicker(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = {
                        selectedSubject = it.name
                        selectedColor = it.colorHex
                    },
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Notes / Formulas / Summary") },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    maxLines = 8,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(existing?.id, selectedSubject, title, content, selectedColor) },
                enabled = title.isNotBlank() || content.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// 8. PROGRESS TRACKER (Daily, Weekly & Monthly attractive charts)
@Composable
fun ProgressScreen(
    state: StudyUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var periodIndex by remember { mutableIntStateOf(0) } // 0=Daily, 1=Weekly, 2=Monthly

    val focusSessions = remember(state.studySessions) {
        state.studySessions.filter { it.sessionType == "FOCUS" }
    }
    val chartData: List<Pair<String, Int>> = remember(focusSessions, periodIndex) {
        when (periodIndex) {
            0 -> { // Today by subject (top 5)
                val todayMap = focusSessions
                    .filter { it.dateKey == DateHelper.todayKey() }
                    .groupBy { it.subjectName }
                    .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
                if (todayMap.isEmpty()) listOf("Today" to 0)
                else todayMap.entries.take(6).map { it.key.take(6) to it.value }
            }
            1 -> { // Last 7 days
                DateHelper.lastNDaysKeys(7).map { (key, label) ->
                    label to focusSessions.filter { it.dateKey == key }.sumOf { it.durationMinutes }
                }
            }
            else -> { // Last 4 weeks
                DateHelper.lastNWeeksKeys().map { (label, keySet) ->
                    label to focusSessions.filter { it.dateKey in keySet }.sumOf { it.durationMinutes }
                }
            }
        }
    }

    val totalBySubject = remember(focusSessions) {
        focusSessions.groupBy { it.subjectName }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
            .entries.sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(title = "Progress Tracker", onBack = onBack)
        SegmentedPillTabs(
            tabs = listOf("Daily", "Weekly", "Monthly"),
            selectedIndex = periodIndex,
            onSelect = { periodIndex = it },
        )
        Spacer(modifier = Modifier.height(14.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Summary Totals
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProgressMetricBox("Today", "${state.todayFocusMinutes}m", RoyalBlue, Modifier.weight(1f))
                    ProgressMetricBox("All Time", "${state.totalFocusMinutes}m", IrisPurple, Modifier.weight(1f))
                    ProgressMetricBox("Goals Done", "${state.goals.count { it.isCompleted }}", EmeraldSuccess, Modifier.weight(1f))
                }
            }

            // Attractive Gradient Bar Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = when (periodIndex) {
                                0 -> "Today's Study Minutes by Subject"
                                1 -> "Last 7 Days Study Minutes"
                                else -> "Last 4 Weeks Study Minutes"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        val maxVal = (chartData.maxOfOrNull { it.second } ?: 0).coerceAtLeast(30)
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                        ) {
                            val count = chartData.size.coerceAtLeast(1)
                            val gap = 16.dp.toPx()
                            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(18f)
                            chartData.forEachIndexed { idx, (_, value) ->
                                val left = idx * (barWidth + gap)
                                // Track
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(left, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(18f, 18f),
                                )
                                val barH = (value.toFloat() / maxVal.toFloat()) * size.height
                                if (barH > 0f) {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(listOf(RoyalBlue, IrisPurple)),
                                        topLeft = Offset(left, size.height - barH),
                                        size = Size(barWidth, barH),
                                        cornerRadius = CornerRadius(18f, 18f),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            chartData.forEach { (label, mins) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("${mins}m", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Subject Breakdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Subject Breakdown", style = MaterialTheme.typography.titleMedium)
                        if (totalBySubject.isEmpty()) {
                            Text(
                                "Complete a Pomodoro session or mark a goal done to see your subject chart here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            val totalAll = state.totalFocusMinutes.coerceAtLeast(1)
                            totalBySubject.forEachIndexed { idx, (subject, mins) ->
                                val pct = mins.toFloat() / totalAll.toFloat()
                                val barColor = Color(SubjectColors[idx % SubjectColors.size])
                                Column {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(subject, style = MaterialTheme.typography.titleSmall)
                                        Text("${mins}m (${(pct * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = barColor)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                                        color = barColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMetricBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

// 4. SUBJECT MANAGEMENT
@Composable
fun SubjectsScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onAddSubject: (String, Long, String, Int) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
) {
    BackHandler(onBack = onBack)
    var showAdd by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(
            title = "Subjects",
            onBack = onBack,
            action = {
                Button(
                    onClick = { showAdd = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.subjects, key = { it.id }) { subject ->
                val c = Color(subject.colorHex)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(subjectIconFor(subject.iconKey, subject.name), contentDescription = null, tint = c)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(subject.name, style = MaterialTheme.typography.titleMedium)
                            Text("${subject.targetHoursPerWeek} hrs / week target", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteSubject(subject) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove subject")
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var hrs by remember { mutableStateOf("4") }
        var selectedColor by remember { mutableLongStateOf(SubjectColors[0]) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Subject") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Subject Name") },
                        placeholder = { Text("e.g., Computer Science, Hindi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = hrs,
                        onValueChange = { hrs = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Weekly target hours") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SubjectColors) { colorHex ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                                    .clickable { selectedColor = colorHex },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selectedColor == colorHex) {
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSubject(name, selectedColor, name.lowercase(), hrs.toIntOrNull() ?: 4)
                        showAdd = false
                    },
                    enabled = name.isNotBlank(),
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

// 9. SMART REMINDERS
@Composable
fun RemindersScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onAddReminder: (String, String, String, Long) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onTestNotification: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(ReminderNotifier.hasNotificationPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    var showAdd by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(
            title = "Smart Reminders",
            onBack = onBack,
            action = {
                Button(
                    onClick = { showAdd = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Enable notifications for study alerts", style = MaterialTheme.typography.titleSmall)
                            Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text("Allow Notifications")
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = {
                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Test Reminder Notification")
                }
            }
            if (state.reminders.isEmpty()) {
                item {
                    EmptyStudyState(
                        title = "No custom reminders yet",
                        subtitle = "Reminders created from timetable slots, homework, and exams also show up here.",
                        actionLabel = "Add Reminder",
                        onAction = { showAdd = true },
                    )
                }
            } else {
                items(state.reminders, key = { it.id }) { reminder ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reminder.title, style = MaterialTheme.typography.titleSmall)
                                Text(reminder.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${reminder.type} • ${DateHelper.formatShortDate(reminder.triggerAtMillis)} ${DateHelper.formatTime(reminder.triggerAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalBlue,
                                )
                            }
                            Switch(checked = reminder.isEnabled, onCheckedChange = { onToggleReminder(reminder) })
                            IconButton(onClick = { onDeleteReminder(reminder) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("STUDY") }
        var triggerMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 3_600_000L) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Schedule Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Message") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("STUDY", "HOMEWORK", "EXAM").forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
                                DatePickerDialog(context, { _, y, m, d ->
                                    cal.set(y, m, d)
                                    triggerMillis = cal.timeInMillis
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text(DateHelper.formatShortDate(triggerMillis)) }
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
                                TimePickerDialog(context, { _, h, min ->
                                    cal.set(Calendar.HOUR_OF_DAY, h)
                                    cal.set(Calendar.MINUTE, min)
                                    triggerMillis = cal.timeInMillis
                                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text(DateHelper.formatTime(triggerMillis)) }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddReminder(title, msg, type, triggerMillis)
                        showAdd = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text("Schedule") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

// 12. MOTIVATIONAL SECTION
@Composable
fun MotivationScreen(
    state: StudyUiState,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val quote = remember { MotivationCatalog.quoteOfTheDay() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(title = "Quotes & Badges", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlue),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(RoyalBlue, IrisPurple)))
                            .padding(22.dp),
                    ) {
                        Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"${quote.quote}\"",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "— ${quote.author}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }
            }
            item {
                Text("Study Achievements", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            }
            items(state.achievements, key = { it.id }) { badge ->
                val icon = when (badge.iconKey) {
                    "flag" -> Icons.Rounded.Flag
                    "star" -> Icons.Rounded.Star
                    "timer" -> Icons.Rounded.Timer
                    "bolt" -> Icons.Rounded.Bolt
                    "task" -> Icons.Rounded.TaskAlt
                    "note" -> Icons.Rounded.EditNote
                    "trophy" -> Icons.Rounded.EmojiEvents
                    else -> Icons.Rounded.LocalFireDepartment
                }
                val accent = if (badge.unlocked) IrisPurple else MaterialTheme.colorScheme.onSurfaceVariant
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (badge.unlocked) IrisPurple.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (badge.unlocked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = null, tint = accent)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.title, style = MaterialTheme.typography.titleSmall)
                            Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { badge.progress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                                color = if (badge.unlocked) EmeraldSuccess else RoyalBlue,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (badge.unlocked) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD1FAE5)) {
                                Text("Earned", style = MaterialTheme.typography.labelSmall, color = Color(0xFF047857), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 1. STUDENT PROFILE
@Composable
fun ProfileScreen(
    state: StudyUiState,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onBack: () -> Unit,
    onSaveProfile: (String, Int, String, Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    var name by remember(state.profile.name) { mutableStateOf(state.profile.name) }
    var classGrade by remember(state.profile.classGrade) { mutableIntStateOf(state.profile.classGrade.coerceIn(1, 12)) }
    var schoolName by remember(state.profile.schoolName) { mutableStateOf(state.profile.schoolName) }
    var dailyTarget by remember(state.profile.dailyTargetMinutes) { mutableStateOf(state.profile.dailyTargetMinutes.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        SubScreenTopBar(title = "Student Profile", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Student Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                        )
                        OutlinedTextField(
                            value = schoolName,
                            onValueChange = { schoolName = it },
                            label = { Text("School Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Select Class (1 to 12)", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items((1..12).toList()) { grade ->
                                FilterChip(
                                    selected = classGrade == grade,
                                    onClick = { classGrade = grade },
                                    label = { Text("Class $grade") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalBlue,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = dailyTarget,
                            onValueChange = { dailyTarget = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Daily Study Target (minutes)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = { onSaveProfile(name, classGrade, schoolName, dailyTarget.toIntOrNull() ?: 120) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_profile_btn"),
                        ) {
                            Text("Save Student Profile")
                        }
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = IrisPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                            Text("Switch between bright white & midnight blue", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = darkTheme, onCheckedChange = { onToggleDarkTheme() })
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = IrisPurple)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "All your study data is safely saved on this device using local storage. AI helper buttons currently show offline sample suggestions because Firebase setup was skipped; connect Firebase AI Logic to unlock live Gemini AI responses.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }
    }
}
