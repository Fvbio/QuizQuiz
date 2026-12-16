package com.example.quizquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.quizquiz.navigation.AppNavigation
import com.example.quizquiz.ui.theme.QuizQuizTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            QuizQuizTheme {
                AppNavigation()
            }
        }
    }
}
