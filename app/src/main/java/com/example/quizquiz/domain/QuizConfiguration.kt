package com.example.quizquiz.domain

object QuizConfiguration {

    val categories = listOf(
        "Culture générale",
        "Histoire",
        "Géographie",
        "Sciences",
        "Cinéma"
    )

    val difficulties = listOf(
        "Facile",
        "Moyen",
        "Difficile"
    )

    val questionCounts = listOf(
        5, 10, 15
    )

    val quizTypes = listOf(
        "QCM",
        "Vrai ou faux",
        "Réponses multiples"
    )
    const val DEFAULT_CATEGORY = "Aléatoire"
    const val DEFAULT_DIFFICULTY = "Facile"
    const val DEFAULT_QUESTION_COUNT = 10
    const val DEFAULT_QUIZ_TYPE = "QCM"

    fun isValidCategory(category: String): Boolean {
        return category in categories ||
                category == DEFAULT_CATEGORY
    }

    fun isValidDifficulty(difficulty: String): Boolean {
        return difficulty in difficulties
    }

    fun isValidQuestionCount(count: Int): Boolean {
        return count in questionCounts
    }

    fun isValidQuizType(quizType: String): Boolean {
        return quizType in quizTypes
    }

    fun isMultipleAnswers(quizType: String): Boolean {
        return quizType == "Réponses multiples"
    }

    fun isValidConfiguration(
        category: String,
        difficulty: String,
        questionCount: Int,
        quizType: String
    ): Boolean {

        return isValidCategory(category) &&
                isValidDifficulty(difficulty) &&
                isValidQuestionCount(questionCount) &&
                isValidQuizType(quizType)
    }
}
