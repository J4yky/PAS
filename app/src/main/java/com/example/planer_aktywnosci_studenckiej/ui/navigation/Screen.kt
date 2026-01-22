package com.example.planer_aktywnosci_studenckiej.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object SubjectDetail : Screen("subject_detail/{subjectId}") {
        fun createRoute(subjectId: String) = "subject_detail/$subjectId"
    }
    object Calendar : Screen("calendar")

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Calendar
    )
}