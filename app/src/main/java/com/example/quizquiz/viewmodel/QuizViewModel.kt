package com.example.quizquiz.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizquiz.data.QuizRepository
import com.example.quizquiz.data.ResultRepository
import com.example.quizquiz.data.local.QuizDatabase
import com.example.quizquiz.domain.QuizEngine
import com.example.quizquiz.model.Question
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class QuizViewModel(
    private val loadQuizQuestions:
    suspend (String, String, Int, String) ->
    QuizRepository.QuestionLoadResult,

    private val persistResult:
    suspend (QuizResult) -> Unit,

    private val errorLogger: (Exception) -> Unit = {}
) : ViewModel() {

    constructor(application: Application) : this(
        loadQuizQuestions = QuizRepository(
            QuizDatabase.getDatabase(application)
                .cachedQuestionDao()
        )::getQuestions,

        persistResult = ResultRepository(
            QuizDatabase.getDatabase(application)
                .quizResultDao()
        )::saveResult,

        errorLogger = {
            Log.e(
                "QuizViewModel",
                "Erreur de sauvegarde",
                it
            )
        }
    )

    private var questions by mutableStateOf<List<Question>>(
        emptyList()
    )

    private var hasStarted = false
    private var requestInProgress = false

    private var currentCategory = ""
    private var currentDifficulty = ""
    private var currentQuizType = ""

    var isLoading by mutableStateOf(true)
        private set

    var isFromCache by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var retrySeconds by mutableIntStateOf(0)
        private set

    var currentQuestionIndex by mutableIntStateOf(0)
        private set

    var score by mutableIntStateOf(0)
        private set

    var selectedAnswers by mutableStateOf<Set<String>>(
        emptySet()
    )
        private set

    var isFinished by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var saveError by mutableStateOf<String?>(null)
        private set

    val totalQuestions: Int
        get() = questions.size

    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    val wrongAnswers: Int
        get() = QuizEngine.calculateWrongAnswers(
            score,
            totalQuestions
        )

    val percentage: Int
        get() = QuizEngine.calculatePercentage(
            score,
            totalQuestions
        )

    fun initializeQuiz(
        category: String,
        difficulty: String,
        questionCount: Int,
        quizType: String
    ) {

        if (hasStarted) return

        hasStarted = true

        loadQuestions(
            category,
            difficulty,
            questionCount,
            quizType
        )
    }

    fun loadQuestions(
        category: String,
        difficulty: String,
        questionCount: Int,
        quizType: String
    ) {

        if (
            retrySeconds > 0 ||
            requestInProgress ||
            isSaving
        ) return

        requestInProgress = true

        currentCategory = category
        currentDifficulty = difficulty
        currentQuizType = quizType

        isLoading = true
        errorMessage = null
        isFromCache = false

        questions = emptyList()
        currentQuestionIndex = 0
        score = 0
        selectedAnswers = emptySet()
        isFinished = false
        saveError = null

        viewModelScope.launch {
            try {

                val result = loadQuizQuestions(
                    category,
                    difficulty,
                    questionCount,
                    quizType
                )

                if (result.questions.isEmpty()) {

                    errorMessage =
                        "Aucune question disponible."
                } else {

                    questions = result.questions
                    isFromCache = result.fromCache
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {

                errorMessage =
                    "Impossible de se connecter. Vérifie ta connexion Internet."
            } catch (e: HttpException) {

                errorMessage =
                    "Erreur du serveur (${e.code()}). Réessaie plus tard."
            } catch (e: Exception) {

                errorMessage = e.message
                    ?: "Une erreur est survenue."
            } finally {

                isLoading = false
                requestInProgress = false
            }

            if (errorMessage != null) {

                for (seconds in 5 downTo 1) {

                    retrySeconds = seconds

                    delay(1000)
                }

                retrySeconds = 0
            }
        }
    }

    fun selectAnswer(
        answer: String,
        multipleAnswers: Boolean
    ) {

        if (
            isFinished ||
            isLoading ||
            isSaving
        ) return

        val question = currentQuestion ?: return

        if (answer !in question.answers) return

        selectedAnswers = QuizEngine.updateSelectedAnswers(
            selectedAnswers = selectedAnswers,
            answer = answer,
            multipleAnswers = multipleAnswers
        )
    }

    private fun saveQuizResult() {

        isSaving = true

        val result = QuizResult(
            category = currentCategory,
            difficulty = currentDifficulty,
            quizType = currentQuizType,
            score = score,
            totalQuestions = totalQuestions
        )

        viewModelScope.launch {
            try {

                persistResult(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                saveError =
                    "Le résultat n'a pas pu être enregistré."
                errorLogger(e)
            } finally {

                isSaving = false
            }

            isFinished = true
        }
    }

    fun nextQuestion() {

        if (
            selectedAnswers.isEmpty() ||
            isFinished ||
            isSaving ||
            isLoading
        ) return

        val question = currentQuestion ?: return

        if (
            QuizEngine.isCorrectAnswer(
                selectedAnswers = selectedAnswers,
                correctAnswers = question.correctAnswers
            )
        ) {
            score++
        }

        if (
            QuizEngine.isLastQuestion(
                currentQuestionIndex,
                totalQuestions
            )
        ) {

            saveQuizResult()
        } else {

            currentQuestionIndex++
            selectedAnswers = emptySet()
        }
    }

    fun restartQuiz() {

        if (
            isLoading ||
            isSaving ||
            questions.isEmpty()
        ) return

        questions = questions.shuffled()
        currentQuestionIndex = 0
        score = 0
        selectedAnswers = emptySet()
        isFinished = false
        saveError = null
    }
}
