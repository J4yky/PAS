package com.example.planer_aktywnosci_studenckiej.data.model

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class ActivityType(val displayName: String) {
    TEST("Kolokwium"),
    PROJECT("Projekt"),
    REPORT("Sprawozdanie"),
    EXAM("Egzamin"),
    CONSULTATION("Konsultacje"),
    OTHER("Inne")
}