package com.example.planer_aktywnosci_studenckiej.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.text.input.KeyboardType
import com.example.planer_aktywnosci_studenckiej.data.model.ActivityType
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel, onSubjectClick: (String) -> Unit) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Moje Przedmioty", "Konsultacje")

    val priorityTasks by viewModel.priorityActivities.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val allActivities by viewModel.allActivities.collectAsState()

    val showDialog = remember { mutableStateOf(false) }
    val showConsultationDialog = remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            "Planer aktywności studenckiej",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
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
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (selectedTabIndex == 0) showDialog.value = true
                else showConsultationDialog.value = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (selectedTabIndex) {
                0 -> {
                    SubjectsTabContent(
                        priorityTasks = priorityTasks,
                        subjects = subjects,
                        onSubjectClick = onSubjectClick,
                        onColorClick = { showColorPicker = it },
                        onDeleteSubject = { viewModel.deleteSubject(it) }
                    )
                }
                1 -> {
                    ConsultationsTabContent(
                        activities = allActivities,
                        viewModel = viewModel,
                        onToggleStatus = { viewModel.toggleActivityStatus(it) }
                    )
                }
            }
        }
        if (showColorPicker != null) {
            ColorPickerDialog(
                onDismiss = { showColorPicker = null },
                onColorSelected = { color ->
                    viewModel.updateSubjectColor(showColorPicker!!, color)
                    showColorPicker = null
                }
            )
        }

        if (showDialog.value) {
            AddSubjectDialog(
                onDismiss = { showDialog.value = false },
                onConfirm = { name ->
                    viewModel.addSubject(name, 0xFF4CAF50.toInt())
                    showDialog.value = false
                }
            )
        }

        if (showConsultationDialog.value) {
            AddConsultationDialog(
                onDismiss = { showConsultationDialog.value = false },
                onConfirm = { title, date ->
                    val newConsultation = StudentActivity(
                        subjectId = "CONSULTATIONS_ID",
                        title = title,
                        deadlineTimestamp = date,
                        type = ActivityType.CONSULTATION,
                        isCompleted = false,
                        isAllDay = false
                    )
                    viewModel.addActivity(newConsultation)
                    showConsultationDialog.value = false
                }
            )
        }
    }
}

@Composable
fun SubjectsTabContent(
    priorityTasks: List<StudentActivity>,
    subjects: List<com.example.planer_aktywnosci_studenckiej.data.model.Subject>,
    onSubjectClick: (String) -> Unit,
    onColorClick: (String) -> Unit,
    onDeleteSubject: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Priorytety (najbliższe 7 dni)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (priorityTasks.isEmpty()) {
            item { Text("Brak pilnych zadań.", style = MaterialTheme.typography.bodyMedium) }
        } else {
            items(priorityTasks) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = task.title, fontWeight = FontWeight.Bold)
                        Text(text = "Termin: ${formatTimestamp(task.deadlineTimestamp, task.isAllDay)}")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Moje Przedmioty", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(subjects.filter { it.id != "CONSULTATIONS_ID" }){ subject ->
            ListItem(
                modifier = Modifier.clickable { onSubjectClick(subject.id) },
                headlineContent = { Text(subject.name) },
                supportingContent = { Text("Kliknij, aby zobaczyć szczegóły") },
                leadingContent = {
                    Surface(
                        modifier = Modifier.size(24.dp).clickable { onColorClick(subject.id) },
                        color = androidx.compose.ui.graphics.Color(subject.color),
                        shape = androidx.compose.foundation.shape.CircleShape
                    ) {}
                },
                trailingContent = {
                    IconButton(onClick = { onDeleteSubject(subject.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun ConsultationsTabContent(
    activities: List<StudentActivity>,
    viewModel: MainViewModel,
    onToggleStatus: (StudentActivity) -> Unit
) {
    val consultations = activities.filter { it.type == ActivityType.CONSULTATION }

    if (consultations.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Brak zaplanowanych konsultacji.")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(consultations) { consultation ->
                ListItem(
                    headlineContent = { Text(consultation.title) },
                    supportingContent = {
                        Text("Stały termin: ${formatWeeklyTerm(consultation.deadlineTimestamp)}")
                    },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { viewModel.deleteActivity(consultation) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error)
                            }
                            TextButton(onClick = { onToggleStatus(consultation) }) {
                                Text(if (consultation.isCompleted) "Wypisz się" else "Zapisz się")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun ColorPickerDialog(onDismiss: () -> Unit, onColorSelected: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Wybierz kolor") },
        text = {
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                val colors = listOf(0xFFE91E63, 0xFF2196F3, 0xFF4CAF50, 0xFFFFC107, 0xFF9C27B0)
                colors.forEach { colorLong ->
                    Surface(
                        modifier = Modifier.size(40.dp).clickable { onColorSelected(colorLong.toInt()) },
                        color = androidx.compose.ui.graphics.Color(colorLong),
                        shape = androidx.compose.foundation.shape.CircleShape
                    ) {}
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun AddSubjectDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var subjectName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy przedmiot") },
        text = {
            OutlinedTextField(
                value = subjectName,
                onValueChange = { subjectName = it },
                label = { Text("Nazwa (np. Analiza Matematyczna)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { if (subjectName.isNotBlank()) onConfirm(subjectName) }) {
                Text("Dodaj")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj") }
        }
    )
}


@SuppressLint("DefaultLocale")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddConsultationDialog(onDismiss: () -> Unit, onConfirm: (String, Long) -> Unit) {
    var title by remember { mutableStateOf("") }
    var selectedDay by remember { mutableIntStateOf(Calendar.MONDAY) }

    val timePickerState = rememberTimePickerState(is24Hour = true)
    var showTimePicker by remember { mutableStateOf(false) }

    val daysOfWeek = listOf(
        "Pon" to Calendar.MONDAY, "Wt" to Calendar.TUESDAY,
        "Śr" to Calendar.WEDNESDAY, "Czw" to Calendar.THURSDAY,
        "Pt" to Calendar.FRIDAY
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Stały termin konsultacji") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Prowadzący / Pokój") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Wybierz dzień tygodnia:", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    daysOfWeek.forEach { (label, value) ->
                        FilterChip(
                            selected = selectedDay == value,
                            onClick = { selectedDay = value },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Godzina: ${String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)}")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val timestamp = getNextOccurrence(
                        selectedDay,
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    onConfirm(title, timestamp)
                }
            }) { Text("Zapisz") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )

    if (showTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Anuluj") }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }
}

