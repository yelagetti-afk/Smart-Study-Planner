package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reminders.ReminderNotifier
import com.example.ui.StudyViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.MoreDestination
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.MotivationScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.theme.SmartStudyPlannerTheme

private enum class RootTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    PLAN(R.string.nav_plan, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_plan"),
    FOCUS(R.string.nav_focus, Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_focus"),
    EXAMS(R.string.nav_exams, Icons.Rounded.EventNote, Icons.Outlined.EventNote, "nav_exams"),
    MORE(R.string.nav_more, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_more"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotifier.ensureChannel(this)
        setContent {
            val studyViewModel: StudyViewModel = viewModel()
            val darkTheme by studyViewModel.darkTheme.collectAsStateWithLifecycle()
            SmartStudyPlannerTheme(darkTheme = darkTheme) {
                SmartStudyApp(viewModel = studyViewModel, darkTheme = darkTheme)
            }
        }
    }
}

@Composable
fun SmartStudyApp(
    viewModel: StudyViewModel,
    darkTheme: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pomodoro by viewModel.pomodoro.collectAsStateWithLifecycle()
    val aiBanner by viewModel.aiBanner.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(RootTab.HOME) }
    var planSubTab by remember { mutableIntStateOf(0) }
    var moreDest by remember { mutableStateOf(MoreDestination.HUB) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    // Handle system back cleanly across tabs & sub-screens
    BackHandler(enabled = currentTab != RootTab.HOME || moreDest != MoreDestination.HUB) {
        if (currentTab == RootTab.MORE && moreDest != MoreDestination.HUB) {
            moreDest = MoreDestination.HUB
        } else {
            currentTab = RootTab.HOME
        }
    }

    fun openMore(dest: MoreDestination) {
        moreDest = dest
        currentTab = RootTab.MORE
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        RootTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    if (tab == RootTab.MORE) moreDest = MoreDestination.HUB
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        RootTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    if (tab == RootTab.MORE) moreDest = MoreDestination.HUB
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        Crossfade(targetState = currentTab, label = "root_tab_crossfade") { tab ->
                            when (tab) {
                                RootTab.HOME -> DashboardScreen(
                                    state = state,
                                    onToggleGoal = viewModel::toggleGoalCompleted,
                                    onToggleHomework = viewModel::toggleHomework,
                                    onOpenPlanTab = { subIdx ->
                                        planSubTab = subIdx
                                        currentTab = RootTab.PLAN
                                    },
                                    onOpenFocus = { currentTab = RootTab.FOCUS },
                                    onOpenExams = { currentTab = RootTab.EXAMS },
                                    onOpenNotes = { openMore(MoreDestination.NOTES) },
                                    onOpenProgress = { openMore(MoreDestination.PROGRESS) },
                                    onOpenReminders = { openMore(MoreDestination.REMINDERS) },
                                    onOpenProfile = { openMore(MoreDestination.PROFILE) },
                                )
                                RootTab.PLAN -> PlanScreen(
                                    state = state,
                                    aiBanner = aiBanner,
                                    selectedTab = planSubTab,
                                    onSelectTab = { planSubTab = it },
                                    onAddTimetableSlot = viewModel::addTimetableSlot,
                                    onDeleteTimetableSlot = viewModel::deleteTimetableSlot,
                                    onGenerateSampleTimetable = viewModel::generateSampleAiTimetable,
                                    onDismissAiBanner = viewModel::clearAiBanner,
                                    onAddGoal = viewModel::addGoal,
                                    onToggleGoal = viewModel::toggleGoalCompleted,
                                    onDeleteGoal = viewModel::deleteGoal,
                                    onAddHomework = viewModel::addHomework,
                                    onToggleHomework = viewModel::toggleHomework,
                                    onDeleteHomework = viewModel::deleteHomework,
                                )
                                RootTab.FOCUS -> FocusScreen(
                                    state = state,
                                    pomodoro = pomodoro,
                                    onSelectMode = viewModel::selectPomodoroMode,
                                    onSelectSubject = viewModel::selectPomodoroSubject,
                                    onToggleTimer = viewModel::togglePomodoroTimer,
                                    onResetTimer = viewModel::resetPomodoroTimer,
                                    onCompleteEarly = viewModel::completePomodoroEarly,
                                    onLogQuickMinutes = viewModel::logManualStudyMinutes,
                                )
                                RootTab.EXAMS -> ExamsScreen(
                                    state = state,
                                    aiBanner = aiBanner,
                                    onAddExam = viewModel::addExam,
                                    onDeleteExam = viewModel::deleteExam,
                                    onRegenerateRevision = viewModel::regenerateRevisionPlan,
                                    onSuggestQuestions = viewModel::suggestImportantQuestions,
                                    onToggleRevision = viewModel::toggleRevisionTask,
                                    onDeleteRevision = viewModel::deleteRevisionTask,
                                    onDismissAiBanner = viewModel::clearAiBanner,
                                )
                                RootTab.MORE -> {
                                    Crossfade(targetState = moreDest, label = "more_crossfade") { dest ->
                                        when (dest) {
                                            MoreDestination.HUB -> MoreHubScreen(
                                                state = state,
                                                onNavigate = { moreDest = it },
                                            )
                                            MoreDestination.NOTES -> NotesScreen(
                                                state = state,
                                                onBack = { moreDest = MoreDestination.HUB },
                                                onSaveNote = viewModel::saveNote,
                                                onDeleteNote = viewModel::deleteNote,
                                            )
                                            MoreDestination.PROGRESS -> ProgressScreen(
                                                state = state,
                                                onBack = { moreDest = MoreDestination.HUB },
                                            )
                                            MoreDestination.SUBJECTS -> SubjectsScreen(
                                                state = state,
                                                onBack = { moreDest = MoreDestination.HUB },
                                                onAddSubject = viewModel::addSubject,
                                                onDeleteSubject = viewModel::deleteSubject,
                                            )
                                            MoreDestination.REMINDERS -> RemindersScreen(
                                                state = state,
                                                onBack = { moreDest = MoreDestination.HUB },
                                                onAddReminder = viewModel::addReminder,
                                                onToggleReminder = viewModel::toggleReminder,
                                                onDeleteReminder = viewModel::deleteReminder,
                                                onTestNotification = viewModel::sendTestNotification,
                                            )
                                            MoreDestination.MOTIVATION -> MotivationScreen(
                                                state = state,
                                                onBack = { moreDest = MoreDestination.HUB },
                                            )
                                            MoreDestination.PROFILE -> ProfileScreen(
                                                state = state,
                                                darkTheme = darkTheme,
                                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                                onBack = { moreDest = MoreDestination.HUB },
                                                onSaveProfile = viewModel::saveProfile,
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
    }
}
