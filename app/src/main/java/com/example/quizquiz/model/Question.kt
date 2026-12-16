package com.example.quizquiz.model

data class Question(
    val text: String,
    val answers: List<String>,
    val correctAnswers: List<String>
)
