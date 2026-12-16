package com.example.quizquiz.domain

import com.example.quizquiz.model.QuizResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object HistoryEngine {

    fun calculateAverage(results: List<QuizResult>): Int {
        if (results.isEmpty()) {
            return 0
        }

        return results.map { it.percentage }
            .average()
            .toInt()
    }

    fun sortResults(results: List<QuizResult>): List<QuizResult> {
        return results.sortedByDescending { it.date }
    }

    fun formatDate(
        timestamp: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {

        val dateFormat = SimpleDateFormat(
            "dd/MM/yyyy • HH:mm",
            Locale.FRANCE
        )

        dateFormat.timeZone = timeZone

        return dateFormat.format(Date(timestamp))
    }
}
