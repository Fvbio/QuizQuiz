package com.example.quizquiz.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizquiz.data.ResultRepository
import com.example.quizquiz.data.local.QuizDatabase
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    resultsFlow: Flow<List<QuizResult>>
) : ViewModel() {

    constructor(application: Application) : this(
        ResultRepository(
            QuizDatabase.getDatabase(application)
                .quizResultDao()
        ).results
    )

    val results: StateFlow<List<QuizResult>> =
        resultsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
