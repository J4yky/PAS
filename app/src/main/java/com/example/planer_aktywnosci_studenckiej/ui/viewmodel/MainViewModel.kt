package com.example.planer_aktywnosci_studenckiej.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.planer_aktywnosci_studenckiej.data.ReminderReceiver
import com.example.planer_aktywnosci_studenckiej.data.model.ActivityType
import com.example.planer_aktywnosci_studenckiej.data.model.StudentActivity
import com.example.planer_aktywnosci_studenckiej.data.model.Subject
import com.example.planer_aktywnosci_studenckiej.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.example.planer_aktywnosci_studenckiej.ui.screens.getNextOccurrence
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.content.Context
import androidx.core.content.edit
import com.example.planer_aktywnosci_studenckiej.data.model.SubjectType

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FirebaseRepository()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    private val _daysToSemesterEnd = MutableStateFlow<Long?>(null)
    val daysToSemesterEnd: StateFlow<Long?> = _daysToSemesterEnd

    val subjects: StateFlow<List<Subject>> = repository.getSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priorityActivities: StateFlow<List<StudentActivity>> = repository.getAllActivities()
        .map { activities ->
            val now = System.currentTimeMillis()
            val oneWeekFromNow = now + (7 * 24 * 60 * 60 * 1000)

            activities.filter { activity ->
                val isInRange = activity.deadlineTimestamp in now..oneWeekFromNow
                val shouldShow = if (activity.type == ActivityType.CONSULTATION) {
                    activity.isCompleted
                } else {
                    !activity.isCompleted
                }
                isInRange && shouldShow
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivities: StateFlow<List<StudentActivity>> = repository.getAllActivities()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        val prefs = getApplication<Application>().getSharedPreferences("settings", Context.MODE_PRIVATE)
        _isDarkMode.value = prefs.getBoolean("dark_mode", false)

        viewModelScope.launch {
            allActivities.collect { activities ->
                refreshConsultations(activities)
            }
        }
        val savedEnd = prefs.getLong("semester_end", 0L)
        if (savedEnd != 0L) {
            calculateDays(savedEnd)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        val prefs = getApplication<Application>().getSharedPreferences("settings", Context.MODE_PRIVATE)
        prefs.edit { putBoolean("dark_mode", enabled) }
        _isDarkMode.value = enabled
    }

    fun addSubject(name: String, color: Int, type: SubjectType) {
        viewModelScope.launch {
            repository.addSubject(Subject(name = name, color = color, type = type))
        }
    }

    fun addActivity(activity: StudentActivity) {
        viewModelScope.launch {
            repository.addActivity(activity)
            scheduleNotification(activity)
        }
    }

    fun getActivitiesForSubject(subjectId: String): Flow<List<StudentActivity>> {
        return repository.getActivitiesForSubject(subjectId)
    }

    fun toggleActivityStatus(activity: StudentActivity) {
        viewModelScope.launch {
            if (!activity.isCompleted && activity.type == ActivityType.CONSULTATION) {
                val targetCal = java.util.Calendar.getInstance().apply {
                    timeInMillis = activity.deadlineTimestamp
                }

                val nextDate = getNextOccurrence(
                    targetCal.get(java.util.Calendar.DAY_OF_WEEK),
                    targetCal.get(java.util.Calendar.HOUR_OF_DAY),
                    targetCal.get(java.util.Calendar.MINUTE)
                )

                val updatedActivity = activity.copy(
                    deadlineTimestamp = nextDate,
                    isCompleted = true
                )
                repository.updateActivity(updatedActivity)
            } else {
                repository.toggleActivityCompletion(activity)
            }
        }
    }

    fun deleteActivity(activity: StudentActivity) {
        viewModelScope.launch { repository.deleteActivity(activity) }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            repository.deleteSubjectWithActivities(subjectId)
        }
    }

    fun updateSubjectColor(subjectId: String, newColor: Int) {
        viewModelScope.launch {
            repository.updateSubjectColor(subjectId, newColor)
        }
    }

    fun updateSemesterEnd(timestamp: Long) {
        val prefs = getApplication<Application>().getSharedPreferences("settings", Context.MODE_PRIVATE)
        prefs.edit { putLong("semester_end", timestamp) }
        calculateDays(timestamp)
    }

    private fun calculateDays(endTimestamp: Long) {
        val now = System.currentTimeMillis()
        val diff = endTimestamp - now
        val days = diff / (24 * 60 * 60 * 1000)
        _daysToSemesterEnd.value = if (days > 0) days else 0
    }

    private fun refreshConsultations(activities: List<StudentActivity>) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            activities.forEach { activity ->
                if (activity.type == ActivityType.CONSULTATION &&
                    activity.isCompleted &&
                    activity.deadlineTimestamp < now) {

                    val calendar = java.util.Calendar.getInstance().apply {
                        timeInMillis = activity.deadlineTimestamp
                    }

                    val nextDate = getNextOccurrence(
                        calendar.get(java.util.Calendar.DAY_OF_WEEK),
                        calendar.get(java.util.Calendar.HOUR_OF_DAY),
                        calendar.get(java.util.Calendar.MINUTE)
                    )

                    repository.updateActivity(activity.copy(
                        deadlineTimestamp = nextDate,
                        isCompleted = false
                    ))
                }
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleNotification(activity: StudentActivity) {
        if (!activity.hasReminder) {
            println("DEBUG: Activity has no reminder flag")
            return
        }

        val context = getApplication<Application>().applicationContext
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager

        val reminderMillis = when (activity.reminderUnit) {
            "min" -> activity.reminderValue * 60 * 1000L
            "h" -> activity.reminderValue * 60 * 60 * 1000L
            "dni" -> activity.reminderValue * 24 * 60 * 60 * 1000L
            else -> 0L
        }

        val triggerTime = activity.deadlineTimestamp - reminderMillis
        println("DEBUG: Current time: ${System.currentTimeMillis()}")
        println("DEBUG: Trigger time: $triggerTime")

        if (triggerTime <= System.currentTimeMillis()) return

        val intent = android.content.Intent(context, ReminderReceiver::class.java).apply {
            putExtra("title", activity.title)
            putExtra("activityId", activity.id)
        }

        val pendingIntent = android.app.PendingIntent.getBroadcast(
            context,
            activity.id.hashCode(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}