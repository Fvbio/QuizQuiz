package com.example.quizquiz.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: HistoryViewModel

    private lateinit var fakeResults:
            MutableStateFlow<List<QuizResult>>

    @Before
    fun setup() {

        Dispatchers.setMain(dispatcher)

        fakeResults = MutableStateFlow(emptyList())

        viewModel = HistoryViewModel(fakeResults)
    }

    @After
    fun cleanup() {

        viewModel.viewModelScope.cancel()

        Dispatchers.resetMain()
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
    fun historyIsInitiallyEmpty() = runTest(dispatcher) {

        assertTrue(viewModel.results.value.isEmpty())
    }

    @Test
    fun historyLoadsSavedResult() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(createResult())

        runCurrent()

        assertEquals(1, viewModel.results.value.size)
    }

    @Test
    fun historyPreservesResultData() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(createResult())

        runCurrent()

        val result = viewModel.results.value.first()

        assertEquals("Histoire", result.category)
        assertEquals(8, result.score)
        assertEquals(80, result.percentage)
    }

    @Test
    fun historyLoadsMultipleResults() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(
            createResult("Histoire", 8),
            createResult("Sciences", 6),
            createResult("Cinéma", 10)
        )

        runCurrent()

        assertEquals(3, viewModel.results.value.size)
    }

    @Test
    fun historyUpdatesWhenNewResultIsAdded() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(createResult())

        runCurrent()

        assertEquals(1, viewModel.results.value.size)

        fakeResults.value = listOf(
            createResult(),
            createResult("Sciences", 6)
        )

        runCurrent()

        assertEquals(2, viewModel.results.value.size)
    }

    @Test
    fun historyUpdatesWhenResultsAreDeleted() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(createResult())

        runCurrent()

        assertEquals(1, viewModel.results.value.size)

        fakeResults.value = emptyList()

        runCurrent()

        assertTrue(viewModel.results.value.isEmpty())
    }

    @Test
    fun historyPreservesResultOrder() = runTest(dispatcher) {

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.results.collect {}
        }

        fakeResults.value = listOf(
            createResult(date = 3000L),
            createResult(date = 2000L),
            createResult(date = 1000L)
        )

        runCurrent()

        val results = viewModel.results.value

        assertEquals(3000L, results[0].date)
        assertEquals(2000L, results[1].date)
        assertEquals(1000L, results[2].date)
    }
}
