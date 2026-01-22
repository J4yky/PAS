package com.example.planer_aktywnosci_studenckiej

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.planer_aktywnosci_studenckiej.ui.navigation.Screen
import com.example.planer_aktywnosci_studenckiej.ui.screens.HomeScreen
import com.example.planer_aktywnosci_studenckiej.ui.screens.CalendarScreen
import com.example.planer_aktywnosci_studenckiej.ui.screens.SubjectDetailScreen
import com.example.planer_aktywnosci_studenckiej.ui.screens.SplashScreen
import com.example.planer_aktywnosci_studenckiej.ui.viewmodel.MainViewModel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.planer_aktywnosci_studenckiej.ui.screens.SettingsDialog
import com.example.planer_aktywnosci_studenckiej.ui.theme.PlanerAktywnosciTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        setContent {
            val viewModel: MainViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            PlanerAktywnosciTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var showSettingsDialog by remember { mutableStateOf(false) }

                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        bottomBar = {
                            if (currentRoute == Screen.Home.route || currentRoute == Screen.Calendar.route) {
                                NavigationBar {
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                Icons.Default.Home,
                                                contentDescription = null
                                            )
                                        },
                                        label = { Text("Start") },
                                        selected = currentRoute == Screen.Home.route,
                                        onClick = {
                                            navController.navigate(Screen.Home.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                Icons.Default.DateRange,
                                                contentDescription = null
                                            )
                                        },
                                        label = { Text("Terminy") },
                                        selected = currentRoute == Screen.Calendar.route,
                                        onClick = {
                                            navController.navigate(Screen.Calendar.route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                Icons.Default.Settings,
                                                contentDescription = null
                                            )
                                        },
                                        label = { Text("Ustawienia") },
                                        selected = false,
                                        onClick = { showSettingsDialog = true }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Splash.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Splash.route) {
                                SplashScreen(onTimeout = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                })
                            }
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onSubjectClick = { subjectId ->
                                        navController.navigate(
                                            Screen.SubjectDetail.createRoute(
                                                subjectId
                                            )
                                        )
                                    }
                                )
                            }
                            composable(Screen.Calendar.route) {
                                CalendarScreen(viewModel = viewModel)
                            }
                            composable(
                                route = Screen.SubjectDetail.route,
                                arguments = listOf(navArgument("subjectId") {
                                    type = NavType.StringType
                                })
                            ) { backStackEntry ->
                                val subjectId =
                                    backStackEntry.arguments?.getString("subjectId") ?: ""
                                SubjectDetailScreen(subjectId = subjectId, viewModel = viewModel)
                            }
                        }
                        if (showSettingsDialog) {
                            SettingsDialog(
                                viewModel = viewModel,
                                onDismiss = { showSettingsDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}