package com.example.planer_aktywnosci_studenckiej.data.model

data class Subject(
    val id: String = "",
    val name: String = "",
    val color: Int = 0xFF000000.toInt(),
    val type: SubjectType = SubjectType.LECTURE
)