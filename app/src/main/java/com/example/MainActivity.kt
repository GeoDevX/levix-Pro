package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SurveyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SurveyViewModel = viewModel()
            val isDark by viewModel.isDarkTheme.collectAsState()

            MyApplicationTheme(darkTheme = isDark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "intro"
                    ) {
                        // 1. Splash Custom Animated Intro
                        composable("intro") {
                            IntroScreen(
                                onFinished = {
                                    navController.navigate("home") {
                                        popUpTo("intro") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Primary Navigation Home Screen Workspace
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToProject = {
                                    navController.navigate("ledger")
                                },
                                onNavigateToProjects = {
                                    navController.navigate("projects_pool")
                                },
                                onNavigateToTrash = {
                                    navController.navigate("trash")
                                },
                                onNavigateToSettings = {
                                    navController.navigate("settings")
                                },
                                onNavigateToHelp = {
                                    navController.navigate("help")
                                },
                                onNavigateToExtras = {
                                    navController.navigate("extras")
                                }
                            )
                        }

                        // 3. Central Surveying Ledger Card Sheet Workspace
                        composable("ledger") {
                            ProjectLedgerScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 4. Projects pool explorer screen
                        composable("projects_pool") {
                            ProjectsPoolScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToProject = {
                                    navController.navigate("ledger")
                                }
                            )
                        }

                        // 5. Deleted state trash folder
                        composable("trash") {
                            TrashBinScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 6. Settings workspace
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 7. Expert Help screen showing developer channels
                        composable("help") {
                            HelpSupportScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 8. Specialized extras hub featuring Calculator, Converter & Formula Handbook
                        composable("extras") {
                            ExtrasHubScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
