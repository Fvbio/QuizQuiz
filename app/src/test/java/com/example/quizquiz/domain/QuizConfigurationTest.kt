package com.example.quizquiz.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizConfigurationTest {

    @Test
    fun categoriesAreCorrect() {
        assertEquals(
            listOf(
                "Culture générale",
                "Histoire",
                "Géographie",
                "Sciences",
                "Cinéma"
            ),
            QuizConfiguration.categories
        )
    }

    @Test
    fun difficultiesAreCorrect() {
        assertEquals(
            listOf("Facile", "Moyen", "Difficile"),
            QuizConfiguration.difficulties
        )
    }

    @Test
    fun questionCountsAreCorrect() {
        assertEquals(
            listOf(5, 10, 15),
            QuizConfiguration.questionCounts
        )
    }

    @Test
    fun quizTypesAreCorrect() {
        assertEquals(
            listOf("QCM", "Vrai ou faux", "Réponses multiples"),
            QuizConfiguration.quizTypes
        )
    }

    @Test
    fun defaultConfigurationIsCorrect() {
        assertEquals("Aléatoire", QuizConfiguration.DEFAULT_CATEGORY)
        assertEquals("Facile", QuizConfiguration.DEFAULT_DIFFICULTY)
        assertEquals(10, QuizConfiguration.DEFAULT_QUESTION_COUNT)
        assertEquals("QCM", QuizConfiguration.DEFAULT_QUIZ_TYPE)
    }

    @Test
    fun allCategoriesAreValid() {
        QuizConfiguration.categories.forEach {
            assertTrue(QuizConfiguration.isValidCategory(it))
        }
    }

    @Test
    fun randomCategoryIsValid() {
        assertTrue(
            QuizConfiguration.isValidCategory("Aléatoire")
        )
    }

    @Test
    fun unknownCategoryIsInvalid() {
        assertFalse(
            QuizConfiguration.isValidCategory("Inconnu")
        )
    }

    @Test
    fun allDifficultiesAreValid() {
        QuizConfiguration.difficulties.forEach {
            assertTrue(QuizConfiguration.isValidDifficulty(it))
        }
    }

    @Test
    fun unknownDifficultyIsInvalid() {
        assertFalse(
            QuizConfiguration.isValidDifficulty("Expert")
        )
    }

    @Test
    fun allQuestionCountsAreValid() {
        QuizConfiguration.questionCounts.forEach {
            assertTrue(QuizConfiguration.isValidQuestionCount(it))
        }
    }

    @Test
    fun invalidQuestionCountsAreRejected() {
        assertFalse(QuizConfiguration.isValidQuestionCount(0))
        assertFalse(QuizConfiguration.isValidQuestionCount(7))
        assertFalse(QuizConfiguration.isValidQuestionCount(-5))
    }

    @Test
    fun allQuizTypesAreValid() {
        QuizConfiguration.quizTypes.forEach {
            assertTrue(QuizConfiguration.isValidQuizType(it))
        }
    }

    @Test
    fun unknownQuizTypeIsInvalid() {
        assertFalse(
            QuizConfiguration.isValidQuizType("Inconnu")
        )
    }

    @Test
    fun multipleAnswersAreRecognized() {
        assertTrue(
            QuizConfiguration.isMultipleAnswers("Réponses multiples")
        )
    }

    @Test
    fun singleAnswerTypesAreRecognized() {
        assertFalse(
            QuizConfiguration.isMultipleAnswers("QCM")
        )

        assertFalse(
            QuizConfiguration.isMultipleAnswers("Vrai ou faux")
        )
    }

    @Test
    fun completeConfigurationIsValid() {
        assertTrue(
            QuizConfiguration.isValidConfiguration(
                "Histoire", "Facile", 10, "QCM"
            )
        )
    }

    @Test
    fun randomConfigurationIsValid() {
        assertTrue(
            QuizConfiguration.isValidConfiguration(
                "Aléatoire", "Moyen", 5, "Vrai ou faux"
            )
        )
    }

    @Test
    fun configurationRejectsInvalidCategory() {
        assertFalse(
            QuizConfiguration.isValidConfiguration(
                "Inconnu", "Facile", 10, "QCM"
            )
        )
    }

    @Test
    fun configurationRejectsInvalidDifficulty() {
        assertFalse(
            QuizConfiguration.isValidConfiguration(
                "Histoire", "Expert", 10, "QCM"
            )
        )
    }

    @Test
    fun configurationRejectsInvalidCount() {
        assertFalse(
            QuizConfiguration.isValidConfiguration(
                "Histoire", "Facile", 0, "QCM"
            )
        )
    }

    @Test
    fun configurationRejectsInvalidType() {
        assertFalse(
            QuizConfiguration.isValidConfiguration(
                "Histoire", "Facile", 10, "Inconnu"
            )
        )
    }
}
