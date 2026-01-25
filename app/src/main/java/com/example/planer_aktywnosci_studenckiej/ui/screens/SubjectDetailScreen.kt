package com.example.planer_aktywnosci_studenckiej.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel
import java.util.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(subjectId: String, viewModel: MainViewModel) {
    val activities by viewModel.getActivitiesForSubject(subjectId).collectAsState(initial = emptyList())

    var title by remember { mutableStateOf("") }
    var isAllDay by remember { mutableStateOf(false) }

    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedHour by remember { mutableIntStateOf(12) }
    var selectedMinute by remember { mutableIntStateOf(0) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var hasReminder by remember { mutableStateOf(false) }
    var reminderValue by remember { mutableStateOf("10") }
    var reminderUnit by remember { mutableStateOf("min") }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    val timePickerState = rememberTimePickerState(initialHour = selectedHour, initialMinute = selectedMinute, is24Hour = true)

    var selectedActivityType by remember { mutableStateOf(com.example.planer_aktywnosci_studenckiej.data.model.ActivityType.OTHER) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Zadania dla przedmiotu") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Nazwa zadania (np. Kolokwium)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Typ zadania:",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.example.planer_aktywnosci_studenckiej.data.model.ActivityType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedActivityType == type,
                        onClick = { selectedActivityType = type },
                        label = { Text(type.displayName) }
                    )
                }
            }

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Data: ${formatTimestamp(selectedDateMillis, true)}")
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Checkbox(checked = isAllDay, onCheckedChange = { isAllDay = it })
                Text("Cały dzień")

                if (!isAllDay) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showTimePicker = true }) {
                        Icon(Icons.Default.AccessTime, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(String.format("%02d:%02d", selectedHour, selectedMinute))
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable { hasReminder = !hasReminder }
            ) {
                Checkbox(checked = hasReminder, onCheckedChange = { hasReminder = it })
                Text("Przypomnienie", style = MaterialTheme.typography.bodyMedium)
            }

            if (hasReminder) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = reminderValue,
                        onValueChange = { if (it.all { char -> char.isDigit() }) reminderValue = it },
                        label = { Text("Ile") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        singleLine = true
                    )

                    val units = listOf("min", "h", "dni")
                    Row(
                        modifier = Modifier.weight(2.5f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        units.forEach { unit ->
                            FilterChip(
                                selected = reminderUnit == unit,
                                onClick = { reminderUnit = unit },
                                label = { Text(unit) }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val finalCalendar = Calendar.getInstance().apply {
                            timeInMillis = selectedDateMillis
                            if (isAllDay) {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                            } else {
                                set(Calendar.HOUR_OF_DAY, selectedHour)
                                set(Calendar.MINUTE, selectedMinute)
                            }
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }

                        val rValue = reminderValue.toIntOrNull() ?: 10
                        val newTask = StudentActivity(
                            subjectId = subjectId,
                            title = title,
                            type = selectedActivityType,
                            deadlineTimestamp = finalCalendar.timeInMillis,
                            isAllDay = isAllDay,
                            isCompleted = false,
                            hasReminder = hasReminder,
                            reminderValue = rValue,
                            reminderUnit = reminderUnit
                        )
                        viewModel.addActivity(newTask)
                        title = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Dodaj zadanie")
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn {
                items(activities) { activity ->
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activity.title,
                                    style = if (activity.isCompleted)
                                        MaterialTheme.typography.bodyLarge.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    else MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                com.example.planer_aktywnosci_studenckiej.ui.components.ActivityTag(type = activity.type)
                            }
                        },
                        supportingContent = {
                            Text("Termin: ${formatTimestamp(activity.deadlineTimestamp, activity.isAllDay)}")
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = activity.isCompleted,
                                    onCheckedChange = { viewModel.toggleActivityStatus(activity) }
                                )
                                IconButton(onClick = { viewModel.deleteActivity(activity) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                    showDatePicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Anuluj") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}