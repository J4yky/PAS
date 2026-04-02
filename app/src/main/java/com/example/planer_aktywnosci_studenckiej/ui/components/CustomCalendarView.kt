package com.example.planer_aktywnosci_studenckiej.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import com.example.planer_aktywnosci_studenckiej.data.model.Subject
import com.example.planer_aktywnosci_studenckiej.ui.screens.isSameDay
import java.util.*
import androidx.compose.foundation.border

@Composable
fun CustomCalendarGrid(
    activities: List<StudentActivity>,
    subjects: List<Subject>,
    selectedDate: Calendar,
    onDateSelected: (Calendar) -> Unit
) {
    var displayMonth by remember { mutableStateOf(selectedDate.clone() as Calendar) }

    val daysInMonth = displayMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthYearLabel = java.text.SimpleDateFormat("MMMM yyyy", Locale("pl")).format(displayMonth.time)

    val firstDayOfMonth = (displayMonth.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val dayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK)
    val offset = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - 2

    Column(modifier = Modifier.padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                displayMonth = (displayMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            }) { Icon(Icons.Default.ChevronLeft, "Poprzedni") }

            Text(text = monthYearLabel.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold)

            IconButton(onClick = {
                displayMonth = (displayMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            }) { Icon(Icons.Default.ChevronRight, "Następny") }
        }

        val weekDays = listOf("Pn", "Wt", "Śr", "Czw", "Pt", "Sb", "Nd")
        Row(modifier = Modifier.fillMaxWidth()) {
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val totalCells = daysInMonth + offset
        val rows = (totalCells + 6) / 7

        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNum = cellIndex - offset + 1

                    Box(modifier = Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.TopCenter) {
                        if (dayNum in 1..daysInMonth) {
                            val cellDate = (displayMonth.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dayNum) }
                            val isSelected = isSameDay(cellDate.timeInMillis, selectedDate.timeInMillis)

                            val today = Calendar.getInstance()
                            val isToday = isSameDay(cellDate.timeInMillis, today.timeInMillis)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { onDateSelected(cellDate) }
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        CircleShape
                                    )
                                    .then(
                                        if (isToday) {
                                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        } else Modifier
                                    )
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                val dailySubjects = activities
                                    .filter { isSameDay(it.deadlineTimestamp, cellDate.timeInMillis) }
                                    .mapNotNull { act -> subjects.find { it.id == act.subjectId } }
                                    .distinctBy { it.id }

                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    dailySubjects.take(3).forEach { sub ->
                                        Box(
                                            modifier = Modifier.size(6.dp).background(Color(sub.color), CircleShape)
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