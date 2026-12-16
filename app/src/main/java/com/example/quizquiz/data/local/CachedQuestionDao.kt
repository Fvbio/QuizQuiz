package com.example.quizquiz.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedQuestionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(
        questions: List<CachedQuestionEntity>
    )

    @Query(
        """
        SELECT * FROM cached_questions
        WHERE category = :category
        AND difficulty = :difficulty
        AND quizType = :quizType
        ORDER BY RANDOM()
        LIMIT :amount
        """
    )
    suspend fun getQuestions(
        category: String,
        difficulty: String,
        quizType: String,
        amount: Int
    ): List<CachedQuestionEntity>
}
