package com.example.quizquiz.domain

object QuizEngine {

    fun isCorrectAnswer(
        selectedAnswers: Set<String>,
        correctAnswers: List<String>
    ): Boolean {
        return selectedAnswers.isNotEmpty() &&
                selectedAnswers == correctAnswers.toSet()
    }

    fun calculatePercentage(
        score: Int,
        totalQuestions: Int
    ): Int {
        if (totalQuestions <= 0) return 0
        val validScore = score.coerceIn(0, totalQuestions)
        return (validScore.toLong() * 100 / totalQuestions).toInt()
    }

    fun calculateWrongAnswers(
        score: Int,
        totalQuestions: Int
    ): Int {
        if (totalQuestions <= 0) return 0
        return totalQuestions -
                score.coerceIn(0, totalQuestions)
    }

    fun updateSelectedAnswers(
        selectedAnswers: Set<String>,
        answer: String,
        multipleAnswers: Boolean
    ): Set<String> {
        return if (multipleAnswers) {

            if (answer in selectedAnswers) {
                selectedAnswers - answer
            } else {
                selectedAnswers + answer
            }

        } else {
            setOf(answer)
        }
    }

    fun isLastQuestion(
        currentQuestionIndex: Int,
        totalQuestions: Int
    ): Boolean {
        return totalQuestions > 0 &&
                currentQuestionIndex == totalQuestions - 1
    }

    fun getResultMessage(percentage: Int): String {
        return when {
            percentage >= 80 -> "Bravo !"
            percentage >= 50 -> "Bien joué !"
            else -> "Continue tes efforts !"
        }
    }

    fun calculateProgress(
        currentQuestionIndex: Int,
        totalQuestions: Int
    ): Float {
        if (totalQuestions <= 0) return 0f
        if (currentQuestionIndex < 0) return 0f
        if (currentQuestionIndex >= totalQuestions) {
            return 1f
        }
        return (currentQuestionIndex + 1)
            .toFloat() / totalQuestions
    }

    fun getNextButtonText(
        currentQuestionIndex: Int,
        totalQuestions: Int
    ): String {
        return if (
            isLastQuestion(
                currentQuestionIndex,
                totalQuestions
            )
        ) {
            "Terminer le quiz"
        } else {
            "Question suivante"
        }
    }

    fun getRetryButtonText(
        retrySeconds: Int
    ): String {
        return if (retrySeconds > 0) {
            "Réessayer dans $retrySeconds s"
        } else {
            "Réessayer"
        }
    }

    fun getLoadingMessage(
        isSaving: Boolean
    ): String {
        return if (isSaving) {
            "Enregistrement du résultat..."
        } else {
            "Chargement des questions..."
        }
    }
}
