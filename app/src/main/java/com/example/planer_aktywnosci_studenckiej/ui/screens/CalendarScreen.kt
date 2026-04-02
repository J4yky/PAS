package com.example.planer_aktywnosci_studenckiej.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import com.example.planer_aktywnosci_studenckiej.data.model.Subject
import com.example.planer_aktywnosci_studenckiej.ui.components.ActivityTag
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel
import com.example.planer_aktywnosci_studenckiej.ui.components.CustomCalendarGrid
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: MainViewModel) {

    val allActivities by viewModel.allActivities.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Harmonogram", "Kalendarz")

    val filteredActivities = allActivities.filter { activity ->
        activity.type != com.example.planer_aktywnosci_studenckiej.data.model.ActivityType.CONSULTATION || activity.isCompleted
    }

    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(title = { Text("Twoje Terminy") })
                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (selectedTabIndex) {
                0 -> ScheduleListContent(filteredActivities, subjects, viewModel)
                1 -> CalendarViewContent(filteredActivities, subjects)
            }

        }
    }
}

@Composable
fun ScheduleListContent(
    activities: List<StudentActivity>,
    subjects: List<Subject>,
    viewModel: MainViewModel
) {
    if (activities.isEmpty()) {
        Text(
            "Brak zaplanowanych zadań",
            modifier = Modifier.padding(16.dp)
        )
    } else {
        LazyColumn {
            val sortedActivities =
                activities.sortedBy { it.deadlineTimestamp }

            items(sortedActivities) { activity ->
                val subject = subjects.find { it.id == activity.subjectId }

                ListItem(
                    modifier = Modifier.padding(vertical = 4.dp),
                    leadingContent = {
                        Surface(
                            modifier = Modifier.size(16.dp),
                            color = Color(
                                subject?.color ?: 0xFF888888.toInt()
                            ),
                            shape = CircleShape,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {}
                    },
                    headlineContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activity.title,
                                modifier = Modifier.weight(1f, fill = false),
                                style = if (activity.isCompleted)
                                    MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                else MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ActivityTag(
                                type = activity.type
                            )
                        }
                    },
                    supportingContent = {
                        Column {
                            if (subject != null && subject.id != "CONSULTATIONS_ID") {
                                Text(
                                    text = subject.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(
                                        subject.color
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Termin: ${
                                    formatTimestamp(
                                        activity.deadlineTimestamp,
                                        activity.isAllDay
                                    )
                                }",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = activity.isCompleted,
                                onCheckedChange = {
                                    viewModel.toggleActivityStatus(
                                        activity
                                    )
                                }
                            )
                            IconButton(onClick = { viewModel.deleteActivity(activity) }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                    contentDescription = "Usuń",
                                    tint = MaterialTheme.colorScheme.error.copy(
                                        alpha = 0.6f
                                    )
                                )
                            }
                        }
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Composable
fun CalendarViewContent(
    activities: List<StudentActivity>,
    subjects: List<Subject>
) {
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }

    Column(modifier = Modifier.fillMaxSize()) {
        CustomCalendarGrid(
            activities = activities,
            subjects = subjects,
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it }
        )

        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.surfaceVariant)

        Text(
            text = "Zadania na ${formatDate(selectedDate.timeInMillis)}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )

        val dailyActivities = activities.filter {
            isSameDay(it.deadlineTimestamp, selectedDate.timeInMillis)
        }

        if (dailyActivities.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Brak zadań na ten dzień",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(dailyActivities) { activity ->
                    val subject = subjects.find { it.id == activity.subjectId }
                    ScheduleItem(activity, subject)
                }
            }
        }
    }
}

fun isSameDay(millis1: Long, millis2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

fun formatDate(millis: Long): String {
    val sdf = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("pl"))
    return sdf.format(java.util.Date(millis))
}

@Composable
fun ScheduleItem(activity: StudentActivity, subject: Subject?) {
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(activity.title, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(8.dp))
                ActivityTag(type = activity.type)
            }
        },
        supportingContent = {
            if (subject != null) {
                Text(subject.name, color = Color(subject.color), fontWeight = FontWeight.Bold)
            }
        },
        leadingContent = {
            Surface(modifier = Modifier.size(12.dp), color = Color(subject?.color ?: 0xFF888888.toInt()), shape = CircleShape) {}
        }
    )
}