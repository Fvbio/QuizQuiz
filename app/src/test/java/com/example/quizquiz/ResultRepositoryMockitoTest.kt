package com.example.quizquiz

import com.example.quizquiz.data.ResultRepository
import com.example.quizquiz.data.local.QuizResultDao
import com.example.quizquiz.data.local.QuizResultEntity
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito.*

class ResultRepositoryMockitoTest {
    @Test
    fun saveResultDelegatesToDao() = runTest {
        val dao = mock(QuizResultDao::class.java)
        `when`(dao.getAllResults()).thenReturn(flowOf(emptyList<QuizResultEntity>()))
        val repository = ResultRepository(dao)
        val result = QuizResult("Histoire", "Facile", "QCM", 4, 5, 1000L)
        repository.saveResult(result)
        verify(dao).insertResult(QuizResultEntity(category = "Histoire", difficulty = "Facile", quizType = "QCM", score = 4, totalQuestions = 5, date = 1000L))
    }

    @Test
    fun deleteResultsDelegatesToDao() = runTest {
        val dao = mock(QuizResultDao::class.java)
        `when`(dao.getAllResults()).thenReturn(flowOf(emptyList<QuizResultEntity>()))
        ResultRepository(dao).deleteAllResults()
        verify(dao).deleteAllResults()
    }
}
