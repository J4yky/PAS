package com.example.planer_aktywnosci_studenckiej.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: MainViewModel) {

    val allActivities by viewModel.allActivities.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    val filteredActivities = allActivities.filter { activity ->
        activity.type != com.example.planer_aktywnosci_studenckiej.data.model.ActivityType.CONSULTATION || activity.isCompleted
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Harmonogram") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (filteredActivities.isEmpty()) {
                Text(
                    "Brak zaplanowanych zadań",
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn {
                    val sortedActivities = filteredActivities.sortedBy { it.deadlineTimestamp }

                    items(sortedActivities) { activity ->
                        val subject = subjects.find { it.id == activity.subjectId }

                        ListItem(
                            leadingContent = {
                                Surface(
                                    modifier = Modifier.size(12.dp),
                                    color = androidx.compose.ui.graphics.Color(subject?.color ?: 0xFF888888.toInt()),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                ) {}
                            },
                            headlineContent = { Text(activity.title) },
                            supportingContent = {
                                val subjectLabel = if (subject?.id == "CONSULTATIONS_ID") "" else "${subject?.name ?: "Nieznany"} • "
                                Text(
                                    text = "$subjectLabel${formatTimestamp(activity.deadlineTimestamp, activity.isAllDay)}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            trailingContent = {
                                if (activity.isCompleted) Text("✅")
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}