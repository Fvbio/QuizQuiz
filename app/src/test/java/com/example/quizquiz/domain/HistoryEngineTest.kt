package com.example.quizquiz.domain

import com.example.quizquiz.model.QuizResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class HistoryEngineTest {

    private fun createResult(
        score: Int,
        totalQuestions: Int = 10,
        date: Long = 1000L
    ): QuizResult {
        return QuizResult(
            category = "Histoire",
            difficulty = "Facile",
            quizType = "QCM",
            score = score,
            totalQuestions = totalQuestions,
            date = date
        )
    }

    @Test
    fun emptyHistoryAverageIsZero() {
        assertEquals(
            0,
            HistoryEngine.calculateAverage(emptyList())
        )
    }

    @Test
    fun singleResultAverage() {
        val results = listOf(createResult(8))

        assertEquals(
            80,
            HistoryEngine.calculateAverage(results)
        )
    }

    @Test
    fun multipleResultsAverage() {
        val results = listOf(
            createResult(8),
            createResult(6),
            createResult(10)
        )

        assertEquals(
            80,
            HistoryEngine.calculateAverage(results)
        )
    }

    @Test
    fun zeroScoresAverage() {
        val results = listOf(
            createResult(0),
            createResult(0)
        )

        assertEquals(
            0,
            HistoryEngine.calculateAverage(results)
        )
    }

    @Test
    fun perfectScoresAverage() {
        val results = listOf(
            createResult(10),
            createResult(10)
        )

        assertEquals(
            100,
            HistoryEngine.calculateAverage(results)
        )
    }

    @Test
    fun differentQuestionCountsAverage() {
        val results = listOf(
            createResult(4, 5),
            createResult(6, 10)
        )

        assertEquals(
            70,
            HistoryEngine.calculateAverage(results)
        )
    }

    @Test
    fun emptyHistorySorting() {
        assertTrue(
            HistoryEngine.sortResults(emptyList()).isEmpty()
        )
    }

    @Test
    fun newestResultComesFirst() {
        val oldResult = createResult(5, date = 1000L)
        val newResult = createResult(8, date = 3000L)
        val middleResult = createResult(6, date = 2000L)

        val results = listOf(
            oldResult,
            newResult,
            middleResult
        )

        val sorted = HistoryEngine.sortResults(results)

        assertEquals(
            listOf(newResult, middleResult, oldResult),
            sorted
        )
    }

    @Test
    fun sortingPreservesResults() {
        val results = listOf(
            createResult(5, date = 1000L),
            createResult(8, date = 2000L)
        )

        val sorted = HistoryEngine.sortResults(results)

        assertEquals(results.size, sorted.size)
        assertEquals(results.toSet(), sorted.toSet())
    }

    @Test
    fun epochDateFormatting() {
        val date = HistoryEngine.formatDate(
            0L,
            TimeZone.getTimeZone("UTC")
        )

        assertEquals("01/01/1970 • 00:00", date)
    }

    @Test
    fun oneHourDateFormatting() {
        val date = HistoryEngine.formatDate(
            3600000L,
            TimeZone.getTimeZone("UTC")
        )

        assertEquals("01/01/1970 • 01:00", date)
    }

    @Test
    fun timeZoneIsApplied() {
        val date = HistoryEngine.formatDate(
            0L,
            TimeZone.getTimeZone("GMT+01:00")
        )

        assertEquals("01/01/1970 • 01:00", date)
    }
}
