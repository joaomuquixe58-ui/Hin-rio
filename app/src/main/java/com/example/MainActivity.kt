package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.HymnViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HymnViewModel = viewModel()
            
            // Collect theme configuration and map null state to system theme default
            val darkThemePref by viewModel.darkTheme.collectAsState()
            val systemInDark = isSystemInDarkTheme()
            val useDarkTheme = when (darkThemePref) {
                null -> systemInDark
                else -> darkThemePref!!
            }

            MyApplicationTheme(darkTheme = useDarkTheme) {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }

                // LaunchedEffect to collect and display toast feedback messages in high-fidelity Snackbars
                LaunchedEffect(key1 = true) {
                    viewModel.message.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // 1. Splash Screen
                        composable("splash") {
                            SplashScreen(
                                onNavigateToMain = {
                                    navController.navigate("main") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Main Screen
                        composable("main") {
                            MainScreen(
                                viewModel = viewModel,
                                onNavigateToAdd = { navController.navigate("add") },
                                onNavigateToEdit = { id -> navController.navigate("edit/$id") },
                                onNavigateToView = { id -> navController.navigate("view/$id") },
                                onNavigateToFavorites = { navController.navigate("favorites") },
                                onNavigateToSettings = { navController.navigate("settings") },
                                onNavigateToSearch = { navController.navigate("search") }
                            )
                        }

                        // 3. Add Screen
                        composable("add") {
                            AddEditScreen(
                                viewModel = viewModel,
                                hymnId = null,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 4. Edit Screen
                        composable(
                            route = "edit/{hymnId}",
                            arguments = listOf(navArgument("hymnId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val hymnId = backStackEntry.arguments?.getInt("hymnId")
                            AddEditScreen(
                                viewModel = viewModel,
                                hymnId = hymnId,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 5. Viewing Screen
                        composable(
                            route = "view/{hymnId}",
                            arguments = listOf(navArgument("hymnId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val hymnId = backStackEntry.arguments?.getInt("hymnId") ?: 0
                            ViewScreen(
                                viewModel = viewModel,
                                hymnId = hymnId,
                                onBack = { navController.popBackStack() },
                                onEdit = { id -> navController.navigate("edit/$id") }
                            )
                        }

                        // 6. Search Screen
                        composable("search") {
                            SearchScreen(
                                viewModel = viewModel,
                                onNavigateToView = { id -> navController.navigate("view/$id") },
                                onNavigateToEdit = { id -> navController.navigate("edit/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 7. Favorites Screen
                        composable("favorites") {
                            FavoritesScreen(
                                viewModel = viewModel,
                                onNavigateToView = { id -> navController.navigate("view/$id") },
                                onNavigateToEdit = { id -> navController.navigate("edit/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 8. Settings Screen
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
