package com.example.quizquiz.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class QuizViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when (modelClass) {

            QuizViewModel::class.java ->
                QuizViewModel(application) as T

            HistoryViewModel::class.java ->
                HistoryViewModel(application) as T

            else -> throw IllegalArgumentException(
                "ViewModel inconnu : ${modelClass.name}"
            )
        }
    }
}
