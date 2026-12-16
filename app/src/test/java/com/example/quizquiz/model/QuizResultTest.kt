package com.example.quizquiz.model

import org.junit.Assert.assertEquals
import org.junit.Test

class QuizResultTest {

    private fun createResult(
        score: Int = 8,
        totalQuestions: Int = 10
    ): QuizResult {

        return QuizResult(
            category = "Culture générale",
            difficulty = "Facile",
            quizType = "QCM",
            score = score,
            totalQuestions = totalQuestions,
            date = 1700000000000L
        )
    }

    @Test
    fun resultStoresQuizDetails() {
        val result = createResult()
        assertEquals("Culture générale", result.category)
        assertEquals("Facile", result.difficulty)
        assertEquals("QCM", result.quizType)
        assertEquals(8, result.score)
        assertEquals(10, result.totalQuestions)
        assertEquals(1700000000000L, result.date)
    }

    @Test
    fun resultCalculatesPercentage() {

        val result = createResult(
            score = 8,
            totalQuestions = 10
        )

        assertEquals(80, result.percentage)
    }

    @Test
    fun resultWithPerfectScore() {

        val result = createResult(
            score = 15,
            totalQuestions = 15
        )

        assertEquals(100, result.percentage)
    }

    @Test
    fun resultWithZeroScore() {

        val result = createResult(
            score = 0,
            totalQuestions = 5
        )

        assertEquals(0, result.percentage)
    }

    @Test
    fun resultWithNoQuestions() {

        val result = createResult(
            score = 0,
            totalQuestions = 0
        )

        assertEquals(0, result.percentage)
    }
}
