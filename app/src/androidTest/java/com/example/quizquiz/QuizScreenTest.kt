package com.example.quizquiz

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.quizquiz.data.QuizRepository
import com.example.quizquiz.model.Question
import com.example.quizquiz.ui.screens.QuizScreen
import com.example.quizquiz.ui.theme.QuizQuizTheme
import com.example.quizquiz.viewmodel.QuizViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuizScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun showQuiz(
        quizType: String,
        question: Question
    ) {
        val viewModel = QuizViewModel(
            loadQuizQuestions = { _, _, _, _ ->
                QuizRepository.QuestionLoadResult(
                    questions = listOf(question),
                    fromCache = false
                )
            },
            persistResult = {}
        )

        composeRule.setContent {
            QuizQuizTheme {
                QuizScreen(
                    category = "Culture générale",
                    difficulty = "Facile",
                    questionCount = 1,
                    quizType = quizType,
                    onBackClick = {},
                    onHomeClick = {},
                    quizViewModel = viewModel
                )
            }
        }
    }

    @Test
    fun qcmQuestionIsDisplayed() {
        showQuiz(
            quizType = "QCM",
            question = Question(
                text = "Quelle est la capitale de la France ?",
                answers = listOf("Paris", "Rome", "Madrid"),
                correctAnswers = listOf("Paris")
            )
        )

        composeRule.onNodeWithText(
            "Quelle est la capitale de la France ?"
        ).assertIsDisplayed()

        composeRule.onNodeWithText("Paris")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Rome")
            .assertIsDisplayed()
    }

    @Test
    fun correctAnswerFinishesQuiz() {
        showQuiz(
            quizType = "QCM",
            question = Question(
                text = "Combien font 2 + 2 ?",
                answers = listOf("3", "4", "5"),
                correctAnswers = listOf("4")
            )
        )

        composeRule.onNodeWithText("4")
            .performClick()

        composeRule.onNodeWithText("Terminer le quiz")
            .performClick()

        composeRule.onNodeWithText("100%")
            .assertIsDisplayed()
    }

    @Test
    fun wrongAnswerFinishesQuiz() {
        showQuiz(
            quizType = "QCM",
            question = Question(
                text = "Combien font 2 + 2 ?",
                answers = listOf("3", "4", "5"),
                correctAnswers = listOf("4")
            )
        )

        composeRule.onNodeWithText("3")
            .performClick()

        composeRule.onNodeWithText("Terminer le quiz")
            .performClick()

        composeRule.onNodeWithText("0%")
            .assertIsDisplayed()
    }

    @Test
    fun trueFalseQuizWorks() {
        showQuiz(
            quizType = "Vrai ou faux",
            question = Question(
                text = "Paris est en France.",
                answers = listOf("Vrai", "Faux"),
                correctAnswers = listOf("Vrai")
            )
        )

        composeRule.onNodeWithText("Vrai")
            .performClick()

        composeRule.onNodeWithText("Terminer le quiz")
            .performClick()

        composeRule.onNodeWithText("100%")
            .assertIsDisplayed()
    }

    @Test
    fun multipleAnswersQuizWorks() {
        showQuiz(
            quizType = "Réponses multiples",
            question = Question(
                text = "Quels sont les nombres pairs ?",
                answers = listOf("2", "3", "4"),
                correctAnswers = listOf("2", "4")
            )
        )

        composeRule.onNodeWithText("2")
            .performClick()

        composeRule.onNodeWithText("4")
            .performClick()

        composeRule.onNodeWithText("Terminer le quiz")
            .performClick()

        composeRule.onNodeWithText("100%")
            .assertIsDisplayed()
    }

    @Test
    fun quizCanBeRestarted() {
        showQuiz(
            quizType = "QCM",
            question = Question(
                text = "Combien font 2 + 2 ?",
                answers = listOf("3", "4", "5"),
                correctAnswers = listOf("4")
            )
        )

        composeRule.onNodeWithText("4")
            .performClick()

        composeRule.onNodeWithText("Terminer le quiz")
            .performClick()

        composeRule.onNodeWithText("Rejouer")
            .performClick()

        composeRule.onNodeWithText("Combien font 2 + 2 ?")
            .assertIsDisplayed()
    }
}
