package com.example.planer_aktywnosci_studenckiej.data.model

data class Consultation(
    val id: String = "",
    val lecturer: String = "",
    val dateTime: Long = 0,
    val roomOrLink: String = "",
    val isAddedToCalendar: Boolean = false
)