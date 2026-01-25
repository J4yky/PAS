package com.example.planer_aktywnosci_studenckiej.data.model

import com.google.firebase.firestore.PropertyName

data class StudentActivity(
    val id: String = "",
    val subjectId: String = "",
    val title: String = "",
    val type: ActivityType = ActivityType.OTHER,
    val deadlineTimestamp: Long = 0,
    val reminderTimestamp: Long = 0,

    @get:PropertyName("completed")
    @set:PropertyName("completed")
    var isCompleted: Boolean = false,
    val isAllDay: Boolean = false,

    val hasReminder: Boolean = false,
    val reminderValue: Int = 0,
    val reminderUnit: String = "min"
)