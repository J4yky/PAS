package com.example.planer_aktywnosci_studenckiej.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.graphics.Color
import com.example.planer_aktywnosci_studenckiej.data.model.ActivityType
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import java.util.Calendar
import com.example.planer_aktywnosci_studenckiej.data.model.SubjectType
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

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
                onConfirm = { name, color, type ->
                    viewModel.addSubject(name, color, type)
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
    val sortedPriorityTasks = priorityTasks.sortedBy { it.deadlineTimestamp }
    var sortOrder by remember { mutableStateOf("nazwa") }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredAndSortedSubjects = subjects
        .filter { it.id != "CONSULTATIONS_ID" }
        .let { list ->
            when (sortOrder) {
                "nazwa" -> list.sortedBy { it.name.lowercase() }
                "typ" -> list.sortedBy { it.type.displayName }
                else -> list
            }
        }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(
                "Priorytety (najbliższe 7 dni)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (priorityTasks.isEmpty()) {
            item { Text("Brak pilnych zadań.", style = MaterialTheme.typography.bodyMedium) }
        } else {
            items(sortedPriorityTasks) { task ->
                val subject = subjects.find { it.id == task.subjectId }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        Color(subject?.color ?: 0xFF888888.toInt())
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = subject?.name ?: "Nieznany przedmiot",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(subject?.color ?: 0xFF888888.toInt()),
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        com.example.planer_aktywnosci_studenckiej.ui.components.ActivityTag(
                            type = task.type,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Termin: ${
                                    formatTimestampWithDay(
                                        task.deadlineTimestamp,
                                        task.isAllDay
                                    )
                                }",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Moje Przedmioty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sortuj"
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Alfabetycznie (A-Z)") },
                                onClick = { sortOrder = "nazwa"; showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Po typie zajęć") },
                                onClick = { sortOrder = "typ"; showSortMenu = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(filteredAndSortedSubjects) { subject ->
                ListItem(
                    modifier = Modifier.clickable { onSubjectClick(subject.id) },
                    headlineContent = {
                        Text(subject.name, fontWeight = FontWeight.Bold)
                    },
                    supportingContent = {
                        Column {
                            Surface(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = Color(subject.color).copy(alpha = 0.1f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = subject.type.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = Color(subject.color),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text("Kliknij, aby zarządzać zadaniami")
                        }
                    },
                    leadingContent = {
                        Surface(
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onColorClick(subject.id) }
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape
                                ),
                            color = Color(subject.color),
                            shape = CircleShape
                        ) {}
                    },
                    trailingContent = {
                        IconButton(onClick = { onDeleteSubject(subject.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Usuń",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                            )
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
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Usuń",
                                    tint = MaterialTheme.colorScheme.error
                                )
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
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                val colors = listOf(
                    0xFFE57373, // Jasny Czerwony
                    0xFFF06292, // Różowy
                    0xFFBA68C8, // Fioletowy
                    0xFF9575CD, // Głęboki Fiolet
                    0xFF7986CB, // Indygo
                    0xFF64B5F6, // Niebieski
                    0xFF4FC3F7, // Jasny Niebieski
                    0xFF4DB6AC, // Morski
                    0xFF81C784, // Zielony
                    0xFFDCE775, // Limonkowy
                    0xFFFFF176, // Żółty
                    0xFFFFB74D, // Pomarańczowy
                    0xFFA1887F
                )
                colors.forEach { colorLong ->
                    Surface(
                        modifier = Modifier.size(40.dp)
                            .clickable { onColorSelected(colorLong.toInt()) },
                        color = Color(colorLong),
                        shape = CircleShape
                    ) {}
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, SubjectType) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableIntStateOf(0xFF64B5F6.toInt()) }
    var selectedType by remember { mutableStateOf(SubjectType.LECTURE) }

    val subjectColors = listOf(
        0xFFE57373.toInt(), 0xFFF06292.toInt(), 0xFFBA68C8.toInt(), 0xFF9575CD.toInt(),
        0xFF7986CB.toInt(), 0xFF64B5F6.toInt(), 0xFF4DB6AC.toInt(), 0xFF81C784.toInt(),
        0xFFFFF176.toInt(), 0xFFFFB74D.toInt(), 0xFFA1887F.toInt()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy przedmiot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Nazwa (np. Analiza Matematyczna)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Typ zajęć:", style = MaterialTheme.typography.labelMedium)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.displayName) }
                        )
                    }
                }

                Text("Kolor:", style = MaterialTheme.typography.labelMedium)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    subjectColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(color), CircleShape)
                                .border(
                                    width = if (selectedColor == color) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subjectName.isNotBlank()) onConfirm(
                        subjectName,
                        selectedColor,
                        selectedType
                    )
                },
                enabled = subjectName.isNotBlank()
            ) { Text("Dodaj") }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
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
                    Text(
                        "Godzina: ${
                            String.format(
                                "%02d:%02d",
                                timePickerState.hour,
                                timePickerState.minute
                            )
                        }"
                    )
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

fun formatTimestampWithDay(timestamp: Long, isAllDay: Boolean): String {
    val locale = java.util.Locale("pl")
    val pattern = if (isAllDay) "EEEE, d MMMM yyyy" else "EEEE, d MMMM yyyy, HH:mm"
    return java.text.SimpleDateFormat(pattern, locale).format(java.util.Date(timestamp))
}

