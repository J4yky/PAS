package com.example.planer_aktywnosci_studenckiej.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        text = { content() }
    )
}

fun formatTimestamp(timestamp: Long, isAllDay: Boolean): String {
    val date = Date(timestamp)
    val pattern = if (isAllDay) "dd MMM yyyy" else "dd MMM yyyy, HH:mm"
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(date)
}

fun getNextOccurrence(dayOfWeek: Int, hour: Int, minute: Int): Long {
    val calendar = Calendar.getInstance()
    val now = calendar.timeInMillis

    calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek)
    calendar.set(Calendar.HOUR_OF_DAY, hour)
    calendar.set(Calendar.MINUTE, minute)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    if (calendar.timeInMillis <= now) {
        calendar.add(Calendar.WEEK_OF_YEAR, 1)
    }

    return calendar.timeInMillis
}

fun formatWeeklyTerm(timestamp: Long): String {
    val date = Date(timestamp)
    val sdf = SimpleDateFormat("EEEE, HH:mm", Locale("pl", "PL"))
    return sdf.format(date)
}