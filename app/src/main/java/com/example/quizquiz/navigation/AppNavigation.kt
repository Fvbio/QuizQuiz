package com.example.quizquiz.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quizquiz.ui.screens.CategoriesScreen
import com.example.quizquiz.ui.screens.ConfigurationScreen
import com.example.quizquiz.ui.screens.HistoryScreen
import com.example.quizquiz.ui.screens.HomeScreen
import com.example.quizquiz.ui.screens.QuizScreen
import com.example.quizquiz.viewmodel.HistoryViewModel
import com.example.quizquiz.viewmodel.QuizViewModelFactory

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {

            HomeScreen(
                onCategoriesClick = {
                    navController.navigate("categories")
                },
                onRandomQuizClick = {
                    navController.navigate(
                        "configuration/Aléatoire"
                    )
                },
                onHistoryClick = {
                    navController.navigate("history")
                }
            )
        }

        composable("categories") {

            CategoriesScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCategoryClick = { category ->

                    navController.navigate(
                        "configuration/${Uri.encode(category)}"
                    )
                }
            )
        }

        composable("configuration/{category}") { backStackEntry ->

            val category = backStackEntry.arguments
                ?.getString("category") ?: "Aléatoire"

            ConfigurationScreen(
                category = category,
                onBackClick = {
                    navController.popBackStack()
                },
                onStartClick = { difficulty, count, type ->

                    navController.navigate(
                        "quiz/${Uri.encode(category)}/${Uri.encode(difficulty)}/$count/${
                            Uri.encode(
                                type
                            )
                        }"
                    )
                }
            )
        }

        composable(
            route = "quiz/{category}/{difficulty}/{count}/{type}",
            arguments = listOf(
                navArgument("count") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val category = backStackEntry.arguments
                ?.getString("category") ?: "Aléatoire"

            val difficulty = backStackEntry.arguments
                ?.getString("difficulty") ?: "Facile"

            val count = backStackEntry.arguments
                ?.getInt("count") ?: 5

            val type = backStackEntry.arguments
                ?.getString("type") ?: "QCM"

            QuizScreen(
                category = category,
                difficulty = difficulty,
                questionCount = count,
                quizType = type,
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navController.popBackStack(
                        "home",
                        inclusive = false
                    )
                }
            )
        }

        composable("history") {

            val historyViewModel: HistoryViewModel = viewModel(
                factory = QuizViewModelFactory(
                    androidx.compose.ui.platform.LocalContext.current
                        .applicationContext as android.app.Application
                )
            )

            val results by historyViewModel.results
                .collectAsState()

            HistoryScreen(
                results = results,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
