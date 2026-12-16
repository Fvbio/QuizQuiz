package com.example.quizquiz

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class NavigationLocalTest {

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
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun randomQuizOpensConfiguration() {
        composeRule.onNodeWithText("Quiz aléatoire")
            .performClick()

        composeRule.onNodeWithText("Facile")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Vrai ou faux")
            .performScrollTo()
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
