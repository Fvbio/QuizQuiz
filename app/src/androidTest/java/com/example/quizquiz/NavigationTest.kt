package com.example.quizquiz

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenIsDisplayed() {
        composeRule.onNodeWithText("Quiz Quiz")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Choisir un thème")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Quiz aléatoire")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Historique")
            .assertIsDisplayed()
    }

    @Test
    fun categoriesAreDisplayed() {
        composeRule.onNodeWithText("Choisir un thème")
            .performClick()

        composeRule.onNodeWithText("Culture générale")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Histoire")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Géographie")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Sciences")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Cinéma")
            .assertIsDisplayed()
    }

    @Test
    fun categoryOpensConfiguration() {
        composeRule.onNodeWithText("Choisir un thème")
            .performClick()

        composeRule.onNodeWithText("Histoire")
            .performClick()

        composeRule.onNodeWithText("Facile")
            .assertIsDisplayed()

        composeRule.onNodeWithText("QCM")
            .assertIsDisplayed()
    }

    @Test
    fun randomQuizOpensConfiguration() {
        composeRule.onNodeWithText("Quiz aléatoire")
            .performClick()

        composeRule.onNodeWithText("Facile")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Vrai ou faux")
            .assertIsDisplayed()
    }

    @Test
    fun backButtonReturnsToHome() {
        composeRule.onNodeWithText("Choisir un thème")
            .performClick()

        composeRule.onNodeWithText("←")
            .performClick()

        composeRule.onNodeWithText("Quiz Quiz")
            .assertIsDisplayed()
    }

    @Test
    fun historyCanBeOpened() {
        composeRule.onNodeWithText("Historique")
            .performClick()

        composeRule.onNodeWithText("Historique")
            .assertIsDisplayed()
    }
}
