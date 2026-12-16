package com.example.quizquiz.data.local

import androidx.room.Entity

@Entity(
    tableName = "cached_questions",
    primaryKeys = [
        "category",
        "difficulty",
        "quizType",
        "questionText"
    ]
)
data class CachedQuestionEntity(

    val category: String,

    val difficulty: String,

    val quizType: String,

    val questionText: String,

    val answersJson: String,

    val correctAnswersJson: String
)
