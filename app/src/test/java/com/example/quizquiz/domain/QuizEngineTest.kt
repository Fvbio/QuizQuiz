package com.example.quizquiz.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEngineTest {

    // VERIFICATION DES REPONSES

    @Test
    fun correctSingleAnswer() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf("Paris"),
            correctAnswers = listOf("Paris")
        )

        assertTrue(result)
    }

    @Test
    fun incorrectSingleAnswer() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf("London"),
            correctAnswers = listOf("Paris")
        )

        assertFalse(result)
    }

    @Test
    fun correctMultipleAnswers() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf("Paris", "Rome"),
            correctAnswers = listOf("Paris", "Rome")
        )

        assertTrue(result)
    }

    @Test
    fun multipleAnswersInDifferentOrder() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf("Rome", "Paris"),
            correctAnswers = listOf("Paris", "Rome")
        )

        assertTrue(result)
    }

    @Test
    fun incompleteMultipleAnswers() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf("Paris"),
            correctAnswers = listOf("Paris", "Rome")
        )

        assertFalse(result)
    }

    @Test
    fun multipleAnswersWithExtraWrongAnswer() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = setOf(
                "Paris", "Rome", "London"
            ),
            correctAnswers = listOf("Paris", "Rome")
        )

        assertFalse(result)
    }

    @Test
    fun emptySelectedAnswers() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = emptySet(),
            correctAnswers = listOf("Paris")
        )

        assertFalse(result)
    }

    @Test
    fun emptySelectedAndCorrectAnswers() {

        val result = QuizEngine.isCorrectAnswer(
            selectedAnswers = emptySet(),
            correctAnswers = emptyList()
        )

        assertFalse(result)
    }

    // CALCUL DU POURCENTAGE

    @Test
    fun percentageWithPerfectScore() {

        assertEquals(
            100,
            QuizEngine.calculatePercentage(10, 10)
        )
    }

    @Test
    fun percentageWithZeroScore() {

        assertEquals(
            0,
            QuizEngine.calculatePercentage(0, 10)
        )
    }

    @Test
    fun percentageWithHalfScore() {

        assertEquals(
            50,
            QuizEngine.calculatePercentage(5, 10)
        )
    }

    @Test
    fun percentageWithEightCorrectAnswers() {

        assertEquals(
            80,
            QuizEngine.calculatePercentage(8, 10)
        )
    }

    @Test
    fun percentageWithNoQuestions() {

        assertEquals(
            0,
            QuizEngine.calculatePercentage(0, 0)
        )
    }

    @Test
    fun percentageWithNegativeScore() {

        assertEquals(
            0,
            QuizEngine.calculatePercentage(-2, 10)
        )
    }

    @Test
    fun percentageWithScoreAboveTotal() {

        assertEquals(
            100,
            QuizEngine.calculatePercentage(15, 10)
        )
    }

    @Test
    fun percentageWithDecimalResult() {

        assertEquals(
            66,
            QuizEngine.calculatePercentage(2, 3)
        )
    }

    // CALCUL DES MAUVAISES REPONSES

    @Test
    fun wrongAnswersWithPerfectScore() {

        assertEquals(
            0,
            QuizEngine.calculateWrongAnswers(10, 10)
        )
    }

    @Test
    fun wrongAnswersWithZeroScore() {

        assertEquals(
            10,
            QuizEngine.calculateWrongAnswers(0, 10)
        )
    }

    @Test
    fun wrongAnswersWithPartialScore() {

        assertEquals(
            3,
            QuizEngine.calculateWrongAnswers(7, 10)
        )
    }

    @Test
    fun wrongAnswersWithNoQuestions() {

        assertEquals(
            0,
            QuizEngine.calculateWrongAnswers(0, 0)
        )
    }

    @Test
    fun wrongAnswersWithNegativeScore() {

        assertEquals(
            10,
            QuizEngine.calculateWrongAnswers(-1, 10)
        )
    }

    @Test
    fun wrongAnswersWithScoreAboveTotal() {

        assertEquals(
            0,
            QuizEngine.calculateWrongAnswers(12, 10)
        )
    }

    // SELECTION DES REPONSES

    @Test
    fun selectSingleAnswer() {

        val result = QuizEngine.updateSelectedAnswers(
            selectedAnswers = emptySet(),
            answer = "Paris",
            multipleAnswers = false
        )

        assertEquals(setOf("Paris"), result)
    }

    @Test
    fun replaceSingleAnswer() {

        val result = QuizEngine.updateSelectedAnswers(
            selectedAnswers = setOf("London"),
            answer = "Paris",
            multipleAnswers = false
        )

        assertEquals(setOf("Paris"), result)
    }

    @Test
    fun addMultipleAnswer() {

        val result = QuizEngine.updateSelectedAnswers(
            selectedAnswers = setOf("Paris"),
            answer = "Rome",
            multipleAnswers = true
        )

        assertEquals(
            setOf("Paris", "Rome"),
            result
        )
    }

    @Test
    fun removeMultipleAnswer() {

        val result = QuizEngine.updateSelectedAnswers(
            selectedAnswers = setOf("Paris", "Rome"),
            answer = "Rome",
            multipleAnswers = true
        )

        assertEquals(setOf("Paris"), result)
    }

    @Test
    fun removeLastSelectedAnswer() {

        val result = QuizEngine.updateSelectedAnswers(
            selectedAnswers = setOf("Paris"),
            answer = "Paris",
            multipleAnswers = true
        )

        assertTrue(result.isEmpty())
    }

    // PROGRESSION DU QUIZ

    @Test
    fun lastQuestionIsDetected() {

        assertTrue(
            QuizEngine.isLastQuestion(9, 10)
        )
    }

    @Test
    fun firstQuestionIsNotLast() {

        assertFalse(
            QuizEngine.isLastQuestion(0, 10)
        )
    }

    @Test
    fun emptyQuizHasNoLastQuestion() {

        assertFalse(
            QuizEngine.isLastQuestion(0, 0)
        )
    }
}
