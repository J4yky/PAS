package com.example.planer_aktywnosci_studenckiej.data.model

enum class ActivityType(val displayName: String) {
    TEST("Kolokwium"),
    PROJECT("Projekt"),
    REPORT("Sprawozdanie"),
    EXAM("Egzamin"),
    CONSULTATION("Konsultacje"),
    OTHER("Inne")
}

enum class SubjectType(val displayName: String) {
    LECTURE("Wykład"),
    EXERCISE("Ćwiczenia"),
    LABORATORY("Laboratorium"),
    SEMINAR("Seminarium"),
    PROJECT("Projekt")
}