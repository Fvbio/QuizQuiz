package com.example.quizquiz.model

import org.junit.Assert.assertEquals
import org.junit.Test

class QuestionTest {
    @Test
    fun questionStoresTextAndAnswers() {
        val question = Question("Capitale de la France ?", listOf("Paris", "Rome"), listOf("Paris"))
        assertEquals("Capitale de la France ?", question.text)
        assertEquals(listOf("Paris", "Rome"), question.answers)
        assertEquals(listOf("Paris"), question.correctAnswers)
    }

    @Test
    fun questionSupportsTrueOrFalse() {
        val question = Question("La Terre tourne autour du Soleil.", listOf("Vrai", "Faux"), listOf("Vrai"))
        assertEquals(listOf("Vrai", "Faux"), question.answers)
        assertEquals(listOf("Vrai"), question.correctAnswers)
    }

    @Test
    fun questionSupportsMultipleCorrectAnswers() {
        val question = Question("Villes en France ?", listOf("Paris", "Lyon", "Rome"), listOf("Paris", "Lyon"))
        assertEquals(listOf("Paris", "Lyon"), question.correctAnswers)
    }
}
