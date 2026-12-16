package com.example.quizquiz.model

import com.example.quizquiz.domain.QuizEngine

data class QuizResult(
    val category: String,
    val difficulty: String,
    val quizType: String,
    val score: Int,
    val totalQuestions: Int,
    val date: Long = System.currentTimeMillis()
) {

    val percentage: Int
        get() = QuizEngine.calculatePercentage(
            score,
            totalQuestions
        )
}
