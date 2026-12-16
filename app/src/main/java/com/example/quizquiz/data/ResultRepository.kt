package com.example.quizquiz.data

import com.example.quizquiz.data.local.QuizResultDao
import com.example.quizquiz.data.local.QuizResultEntity
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ResultRepository(
    private val dao: QuizResultDao
) {

    val results: Flow<List<QuizResult>> =
        dao.getAllResults().map { entities ->

            entities.map { entity ->

                QuizResult(
                    category = entity.category,
                    difficulty = entity.difficulty,
                    quizType = entity.quizType,
                    score = entity.score,
                    totalQuestions = entity.totalQuestions,
                    date = entity.date
                )
            }
        }

    suspend fun saveResult(result: QuizResult) {

        val entity = QuizResultEntity(
            category = result.category,
            difficulty = result.difficulty,
            quizType = result.quizType,
            score = result.score,
            totalQuestions = result.totalQuestions,
            date = result.date
        )

        dao.insertResult(entity)
    }

    suspend fun deleteAllResults() {

        dao.deleteAllResults()
    }
}
