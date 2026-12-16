package com.example.quizquiz

import androidx.room.Room
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.test.platform.app.InstrumentationRegistry
import com.example.quizquiz.data.local.CachedQuestionEntity
import com.example.quizquiz.data.local.QuizDatabase
import com.example.quizquiz.data.local.QuizResultEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuizDatabaseLocalTest {

    private lateinit var database: QuizDatabase

    @Before
    fun setup() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            QuizDatabase::class.java
        ).build()
    }

    @After
    fun cleanup() {
        database.close()
    }

    @Test
    fun resultCanBeSaved() = runBlocking {
        val dao = database.quizResultDao()

        val result = QuizResultEntity(
            category = "Histoire",
            difficulty = "Facile",
            quizType = "QCM",
            score = 8,
            totalQuestions = 10
        )

        dao.insertResult(result)

        val results = dao.getAllResults().first()

        assertEquals(1, results.size)
        assertEquals("Histoire", results.first().category)
        assertEquals(8, results.first().score)
        assertEquals(10, results.first().totalQuestions)
    }

    @Test
    fun resultsCanBeDeleted() = runBlocking {
        val dao = database.quizResultDao()

        dao.insertResult(
            QuizResultEntity(
                category = "Sciences",
                difficulty = "Facile",
                quizType = "QCM",
                score = 5,
                totalQuestions = 5
            )
        )

        dao.deleteAllResults()

        val results = dao.getAllResults().first()

        assertTrue(results.isEmpty())
    }

    @Test
    fun questionsCanBeCached() = runBlocking {
        val dao = database.cachedQuestionDao()

        val question = CachedQuestionEntity(
            category = "Géographie",
            difficulty = "Facile",
            quizType = "QCM",
            questionText = "Quelle est la capitale de la France ?",
            answersJson = "[\"Paris\",\"Rome\",\"Madrid\"]",
            correctAnswersJson = "[\"Paris\"]"
        )

        dao.insertQuestions(listOf(question))

        val questions = dao.getQuestions(
            category = "Géographie",
            difficulty = "Facile",
            quizType = "QCM",
            amount = 1
        )

        assertEquals(1, questions.size)

        assertEquals(
            question.questionText,
            questions.first().questionText
        )
    }
}
