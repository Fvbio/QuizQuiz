package com.example.quizquiz.data

import com.example.quizquiz.data.local.QuizResultDao
import com.example.quizquiz.data.local.QuizResultEntity
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ResultRepositoryTest {

    private class FakeQuizResultDao : QuizResultDao {

        private val storedResults =
            MutableStateFlow<List<QuizResultEntity>>(
                emptyList()
            )

        override suspend fun insertResult(
            result: QuizResultEntity
        ) {
            storedResults.value =
                (storedResults.value + result)
                    .sortedByDescending { it.date }
        }

        override fun getAllResults():
                Flow<List<QuizResultEntity>> {

            return storedResults
        }

        override suspend fun deleteAllResults() {

            storedResults.value = emptyList()
        }
    }

    private lateinit var dao: FakeQuizResultDao

    private lateinit var repository: ResultRepository

    @Before
    fun setup() {

        dao = FakeQuizResultDao()

        repository = ResultRepository(dao)
    }

    private fun createResult(
        category: String = "Histoire",
        score: Int = 8,
        date: Long = 1000L
    ): QuizResult {

        return QuizResult(
            category = category,
            difficulty = "Facile",
            quizType = "QCM",
            score = score,
            totalQuestions = 10,
            date = date
        )
    }

    @Test
    fun historyIsInitiallyEmpty() = runTest {

        assertTrue(
            repository.results.first().isEmpty()
        )
    }

    @Test
    fun saveOneResult() = runTest {

        repository.saveResult(createResult())

        assertEquals(
            1,
            repository.results.first().size
        )
    }

    @Test
    fun savedResultKeepsItsCategory() = runTest {

        repository.saveResult(
            createResult(category = "Sciences")
        )

        val result =
            repository.results.first().first()

        assertEquals("Sciences", result.category)
    }

    @Test
    fun savedResultKeepsItsScore() = runTest {

        repository.saveResult(
            createResult(score = 7)
        )

        val result =
            repository.results.first().first()

        assertEquals(7, result.score)
    }

    @Test
    fun savedResultKeepsItsDifficulty() = runTest {

        repository.saveResult(createResult())

        val result =
            repository.results.first().first()

        assertEquals("Facile", result.difficulty)
    }

    @Test
    fun savedResultKeepsItsQuizType() = runTest {

        repository.saveResult(createResult())

        val result =
            repository.results.first().first()

        assertEquals("QCM", result.quizType)
    }

    @Test
    fun savedResultKeepsItsTotalQuestions() = runTest {

        repository.saveResult(createResult())

        val result =
            repository.results.first().first()

        assertEquals(10, result.totalQuestions)
    }

    @Test
    fun savedResultKeepsItsDate() = runTest {

        repository.saveResult(
            createResult(date = 5000L)
        )

        val result =
            repository.results.first().first()

        assertEquals(5000L, result.date)
    }

    @Test
    fun savedResultCalculatesPercentage() = runTest {

        repository.saveResult(
            createResult(score = 8)
        )

        val result =
            repository.results.first().first()

        assertEquals(80, result.percentage)
    }

    @Test
    fun saveMultipleResults() = runTest {

        repository.saveResult(createResult())

        repository.saveResult(
            createResult(category = "Cinéma")
        )

        assertEquals(
            2,
            repository.results.first().size
        )
    }

    @Test
    fun deleteAllResults() = runTest {

        repository.saveResult(createResult())

        repository.deleteAllResults()

        assertTrue(
            repository.results.first().isEmpty()
        )
    }

    @Test
    fun deleteEmptyHistory() = runTest {

        repository.deleteAllResults()

        assertTrue(
            repository.results.first().isEmpty()
        )
    }
}
