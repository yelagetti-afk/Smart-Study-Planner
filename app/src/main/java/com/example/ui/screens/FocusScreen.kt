package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.PomodoroMode
import com.example.ui.PomodoroState
import com.example.ui.StudyUiState
import com.example.ui.components.SegmentedPillTabs
import com.example.ui.components.SubjectChipPicker
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IrisPurple
import com.example.ui.theme.RoyalBlue
import java.util.Locale

@Composable
fun FocusScreen(
    state: StudyUiState,
    pomodoro: PomodoroState,
    onSelectMode: (PomodoroMode) -> Unit,
    onSelectSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCompleteEarly: () -> Unit,
    onLogQuickMinutes: (String, Int) -> Unit,
) {
    val progress = if (pomodoro.totalSeconds > 0) {
        pomodoro.remainingSeconds.toFloat() / pomodoro.totalSeconds.toFloat()
    } else 1f
    val animatedSweep by animateFloatAsState(
        targetValue = progress * 360f,
        animationSpec = tween(durationMillis = 350),
        label = "pomodoro_sweep",
    )
    val minutes = pomodoro.remainingSeconds / 60
    val seconds = pomodoro.remainingSeconds % 60
    val timeText = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Pomodoro Timer",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "25 min focused study • 5 min refreshing break",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SegmentedPillTabs(
                tabs = listOf("Focus 25m", "Break 5m", "Long 15m"),
                selectedIndex = pomodoro.mode.ordinal,
                onSelect = { idx -> onSelectMode(PomodoroMode.entries[idx]) },
            )
        }

        // Circular Timer Dial Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        val ringBrush = if (pomodoro.mode == PomodoroMode.FOCUS) {
                            Brush.sweepGradient(listOf(RoyalBlue, IrisPurple, RoyalBlue))
                        } else {
                            Brush.sweepGradient(listOf(EmeraldSuccess, Color(0xFF0EA5E9), EmeraldSuccess))
                        }
                        Canvas(modifier = Modifier.size(216.dp)) {
                            val stroke = 16.dp.toPx()
                            val pad = stroke / 2f
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            drawArc(
                                brush = ringBrush,
                                startAngle = -90f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (pomodoro.mode == PomodoroMode.FOCUS) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color(0xFFD1FAE5)
                                },
                            ) {
                                Text(
                                    text = pomodoro.mode.label.uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pomodoro.mode == PomodoroMode.FOCUS) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color(0xFF047857)
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (pomodoro.mode == PomodoroMode.FOCUS) pomodoro.selectedSubject else "Relax & recharge",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Primary Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        FilledTonalIconButton(
                            onClick = onResetTimer,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("timer_reset_btn"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer")
                        }

                        Button(
                            onClick = onToggleTimer,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (pomodoro.mode == PomodoroMode.FOCUS) RoyalBlue else EmeraldSuccess,
                            ),
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("timer_toggle_btn"),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(
                                imageVector = if (pomodoro.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (pomodoro.isRunning) "Pause timer" else "Start timer",
                                modifier = Modifier.size(34.dp),
                                tint = Color.White,
                            )
                        }

                        FilledTonalIconButton(
                            onClick = onCompleteEarly,
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("timer_finish_btn"),
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Finish and log session")
                        }
                    }
                }
            }
        }

        // Subject selector
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Studying Subject",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SubjectChipPicker(
                    subjects = state.subjects,
                    selectedSubject = pomodoro.selectedSubject,
                    onSelect = { onSelectSubject(it.name) },
                )
            }
        }

        // Session Stats Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Today's Sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${pomodoro.completedFocusSessionsToday}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = RoyalBlue,
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Focused Today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${state.todayFocusMinutes}m",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IrisPurple,
                        )
                    }
                }
            }
        }

        // Quick Log Offline Study Time
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Studied Offline?", style = MaterialTheme.typography.titleSmall)
                            Text("Quickly add completed time to your charts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { mins ->
                            OutlinedButton(
                                onClick = { onLogQuickMinutes(pomodoro.selectedSubject, mins) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Text("${mins}m")
                            }
                        }
                    }
                }
            }
        }
    }
}
