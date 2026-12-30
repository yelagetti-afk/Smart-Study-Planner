package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyGoalEntity
import com.example.data.DateHelper
import com.example.data.ExamEntity
import com.example.data.HomeworkEntity
import com.example.data.MotivationCatalog
import com.example.ui.StudyUiState
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IrisPurple
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue

@Composable
fun DashboardScreen(
    state: StudyUiState,
    onToggleGoal: (DailyGoalEntity) -> Unit,
    onToggleHomework: (HomeworkEntity) -> Unit,
    onOpenPlanTab: (Int) -> Unit,
    onOpenFocus: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val quote = remember { MotivationCatalog.quoteOfTheDay() }
    val todayGoals = state.todayGoals
    val completedToday = state.todayCompletedGoals
    val pendingHw = state.pendingHomework
    val upcomingExams = state.upcomingExams
    val dailyProgress = if (todayGoals.isNotEmpty()) {
        completedToday.toFloat() / todayGoals.size.toFloat()
    } else if (state.profile.dailyTargetMinutes > 0) {
        (state.todayFocusMinutes.toFloat() / state.profile.dailyTargetMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val studentName = state.profile.name.ifBlank { "Student" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hi, $studentName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append("Class ${state.profile.classGrade}")
                            if (state.profile.schoolName.isNotBlank()) {
                                append(" • ${state.profile.schoolName}")
                            } else {
                                append(" • Ready to learn")
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Streak pill + profile button
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = AmberWarn,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.profile.streakDays}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onOpenProfile)
                            .testTag("dashboard_profile_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Student Profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner Card with generated editorial art + animated progress ring
        item {
            HeroStudyCard(
                progress = dailyProgress,
                todayFocusMinutes = state.todayFocusMinutes,
                dailyTargetMinutes = state.profile.dailyTargetMinutes,
                completedCount = completedToday,
                totalCount = todayGoals.size,
                onStartFocus = onOpenFocus,
            )
        }

        // 2x2 Summary KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = "Today's Tasks",
                        value = "${todayGoals.size}",
                        subtitle = "${todayGoals.size - completedToday} left",
                        icon = Icons.Rounded.Flag,
                        accentColor = RoyalBlue,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenPlanTab(1) }
                            .testTag("kpi_today_tasks"),
                    )
                    KpiStatCard(
                        title = "Completed",
                        value = "$completedToday",
                        subtitle = "${state.todayFocusMinutes}m focused",
                        icon = Icons.Rounded.CheckCircle,
                        accentColor = EmeraldSuccess,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenProgress() }
                            .testTag("kpi_completed"),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = "Pending HW",
                        value = "${pendingHw.size}",
                        subtitle = if (pendingHw.isEmpty()) "All clear!" else "Due soon",
                        icon = Icons.Rounded.Assignment,
                        accentColor = IrisPurple,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenPlanTab(2) }
                            .testTag("kpi_pending_hw"),
                    )
                    KpiStatCard(
                        title = "Upcoming Exams",
                        value = "${upcomingExams.size}",
                        subtitle = upcomingExams.firstOrNull()?.let {
                            val d = DateHelper.daysUntil(it.examDateMillis)
                            if (d == 0L) "Today!" else "Next in ${d}d"
                        } ?: "None added",
                        icon = Icons.Rounded.Event,
                        accentColor = AmberWarn,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenExams() }
                            .testTag("kpi_upcoming_exams"),
                    )
                }
            }
        }

        // Quick Actions Horizontal Strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    QuickActionPill("Timetable", Icons.Rounded.CalendarMonth, RoyalBlue) { onOpenPlanTab(0) }
                }
                item {
                    QuickActionPill("Pomodoro", Icons.Rounded.Timer, IrisPurple, onOpenFocus)
                }
                item {
                    QuickActionPill("Notes", Icons.Rounded.EditNote, SkyBlue, onOpenNotes)
                }
                item {
                    QuickActionPill("Progress", Icons.Rounded.BarChart, EmeraldSuccess, onOpenProgress)
                }
                item {
                    QuickActionPill("Reminders", Icons.Rounded.NotificationsActive, AmberWarn, onOpenReminders)
                }
            }
        }

        // Daily Motivation Quote Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY MOTIVATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${quote.quote}\"",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "— ${quote.author}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Today's Tasks Section
        item {
            SectionHeader(
                title = "Today's Tasks",
                actionLabel = "View All",
                onAction = { onOpenPlanTab(1) },
            )
        }

        if (todayGoals.isEmpty()) {
            item {
                EmptyStudyState(
                    title = "Plan your study goals for today",
                    subtitle = "Add a quick chapter target or practice task to keep momentum going.",
                    actionLabel = "Add Daily Goal",
                    onAction = { onOpenPlanTab(1) },
                )
            }
        } else {
            items(todayGoals.take(4), key = { "dash_goal_${it.id}" }) { goal ->
                DashboardGoalRow(goal = goal, onToggle = { onToggleGoal(goal) })
            }
        }

        // Pending Homework Preview
        if (pendingHw.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Pending Homework",
                    actionLabel = "Manage",
                    onAction = { onOpenPlanTab(2) },
                )
            }
            items(pendingHw.take(3), key = { "dash_hw_${it.id}" }) { hw ->
                DashboardHomeworkRow(hw = hw, onToggle = { onToggleHomework(hw) })
            }
        }

        // Upcoming Exams Preview
        if (upcomingExams.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Upcoming Exams",
                    actionLabel = "Prepare",
                    onAction = onOpenExams,
                )
            }
            items(upcomingExams.take(3), key = { "dash_exam_${it.id}" }) { exam ->
                DashboardExamRow(exam = exam, onClick = onOpenExams)
            }
        }
    }
}

@Composable
private fun HeroStudyCard(
    progress: Float,
    todayFocusMinutes: Int,
    dailyTargetMinutes: Int,
    completedCount: Int,
    totalCount: Int,
    onStartFocus: () -> Unit,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "hero_progress",
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dashboard_hero)
    } else null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onStartFocus)
            .testTag("hero_study_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
            AsyncImage(
                model = R.drawable.img_dashboard_hero,
                contentDescription = stringResource(R.string.cd_app_hero),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Soft white-to-transparent scrim so left-side dark text has crisp contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.96f),
                                0.56f to Color.White.copy(alpha = 0.88f),
                                1.0f to Color.White.copy(alpha = 0.12f),
                            ),
                        ),
                    ),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalBlue.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "TODAY'S PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${(animatedProgress * 100).toInt()}% Complete",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF0F172A),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (totalCount > 0) {
                            "$completedCount of $totalCount tasks • ${todayFocusMinutes}m/${dailyTargetMinutes}m"
                        } else {
                            "${todayFocusMinutes}m of ${dailyTargetMinutes}m daily goal"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalBlue,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Start Focus",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Circular Progress Ring badge
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.86f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(62.dp)) {
                        val stroke = 7.dp.toPx()
                        val pad = stroke / 2f
                        drawArc(
                            color = Color(0xFFE2E8F0),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(RoyalBlue, IrisPurple, RoyalBlue)),
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F172A),
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun DashboardGoalRow(goal: DailyGoalEntity, onToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (goal.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (goal.isCompleted) "Mark incomplete" else "Mark complete",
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${goal.subjectName} • ${goal.targetMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DashboardHomeworkRow(hw: HomeworkEntity, onToggle: () -> Unit) {
    val daysLeft = DateHelper.daysUntil(hw.dueDateMillis)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hw.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${hw.subjectName} • Due ${DateHelper.formatShortDate(hw.dueDateMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (daysLeft <= 1L) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = when {
                        daysLeft < 0L -> "Overdue"
                        daysLeft == 0L -> "Today"
                        daysLeft == 1L -> "Tomorrow"
                        else -> "${daysLeft}d"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (daysLeft <= 1L) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun DashboardExamRow(exam: ExamEntity, onClick: () -> Unit) {
    val days = DateHelper.daysUntil(exam.examDateMillis).coerceAtLeast(0L)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    .width(6.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(exam.colorHex)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${exam.subjectName} — ${exam.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${DateHelper.formatFullDate(exam.examDateMillis)} • ${exam.preparedPercent}% ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (days <= 3L) Color(0xFFFEF3C7) else EmeraldSoft,
            ) {
                Text(
                    text = if (days == 0L) "Today" else "${days}d left",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (days <= 3L) Color(0xFFB45309) else Color(0xFF047857),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
