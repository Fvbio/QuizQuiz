package com.example.quizquiz.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class QuizPresentationTest {

    @Test
    fun excellentScoreMessage() {
        assertEquals(
            "Bravo !",
            QuizEngine.getResultMessage(100)
        )
    }

    @Test
    fun eightyPercentMessage() {
        assertEquals(
            "Bravo !",
            QuizEngine.getResultMessage(80)
        )
    }

    @Test
    fun goodScoreMessage() {
        assertEquals(
            "Bien joué !",
            QuizEngine.getResultMessage(79)
        )
    }

    @Test
    fun fiftyPercentMessage() {
        assertEquals(
            "Bien joué !",
            QuizEngine.getResultMessage(50)
        )
    }

    @Test
    fun lowScoreMessage() {
        assertEquals(
            "Continue tes efforts !",
            QuizEngine.getResultMessage(49)
        )
    }

    @Test
    fun firstQuestionProgress() {
        assertEquals(
            0.1f,
            QuizEngine.calculateProgress(0, 10),
            0.001f
        )
    }

    @Test
    fun middleQuestionProgress() {
        assertEquals(
            0.5f,
            QuizEngine.calculateProgress(4, 10),
            0.001f
        )
    }

    @Test
    fun lastQuestionProgress() {
        assertEquals(
            1f,
            QuizEngine.calculateProgress(9, 10),
            0.001f
        )
    }

    @Test
    fun emptyQuizProgress() {
        assertEquals(
            0f,
            QuizEngine.calculateProgress(0, 0),
            0.001f
        )
    }

    @Test
    fun negativeIndexProgress() {
        assertEquals(
            0f,
            QuizEngine.calculateProgress(-1, 10),
            0.001f
        )
    }

    @Test
    fun excessiveIndexProgress() {
        assertEquals(
            1f,
            QuizEngine.calculateProgress(15, 10),
            0.001f
        )
    }

    @Test
    fun nextQuestionButton() {
        assertEquals(
            "Question suivante",
            QuizEngine.getNextButtonText(0, 5)
        )
    }

    @Test
    fun finishQuizButton() {
        assertEquals(
            "Terminer le quiz",
            QuizEngine.getNextButtonText(4, 5)
        )
    }

    @Test
    fun retryCountdownText() {
        assertEquals(
            "Réessayer dans 5 s",
            QuizEngine.getRetryButtonText(5)
        )
    }

    @Test
    fun retryWithoutCountdown() {
        assertEquals(
            "Réessayer",
            QuizEngine.getRetryButtonText(0)
        )
    }

    @Test
    fun loadingQuestionsMessage() {
        assertEquals(
            "Chargement des questions...",
            QuizEngine.getLoadingMessage(false)
        )
    }

    @Test
    fun savingResultMessage() {
        assertEquals(
            "Enregistrement du résultat...",
            QuizEngine.getLoadingMessage(true)
        )
    }
}
