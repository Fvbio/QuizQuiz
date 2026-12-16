package com.example.quizquiz.data.remote

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TriviaResponseTest {

    private val gson = Gson()

    private val json = """
        {
          "response_code": 0,
          "results": [
            {
              "type": "multiple",
              "difficulty": "easy",
              "category": "General Knowledge",
              "question": "What is the capital of France?",
              "correct_answer": "Paris",
              "incorrect_answers": [
                "London",
                "Rome",
                "Madrid"
              ]
            }
          ]
        }
    """.trimIndent()

    private fun parseResponse(): TriviaResponse {

        return gson.fromJson(
            json,
            TriviaResponse::class.java
        )
    }

    @Test
    fun completeApiResponseIsParsed() {
        val response = parseResponse()
        assertEquals(0, response.responseCode)
        assertEquals(1, response.results.size)
        val question = response.results.first()
        assertEquals("What is the capital of France?", question.question)
        assertEquals("Paris", question.correctAnswer)
        assertEquals(listOf("London", "Rome", "Madrid"), question.incorrectAnswers)
        assertEquals("easy", question.difficulty)
        assertEquals("General Knowledge", question.category)
        assertEquals("multiple", question.type)
    }

    @Test
    fun emptyApiResponseIsParsed() {

        val response = gson.fromJson(
            """{"response_code":1,"results":[]}""",
            TriviaResponse::class.java
        )

        assertEquals(1, response.responseCode)

        assertTrue(response.results.isEmpty())
    }

    @Test
    fun rateLimitResponseIsParsed() {

        val response = gson.fromJson(
            """{"response_code":5,"results":[]}""",
            TriviaResponse::class.java
        )

        assertEquals(5, response.responseCode)
    }
}
