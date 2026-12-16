package com.example.quizquiz.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.quizquiz.data.QuizRepository
import com.example.quizquiz.model.Question
import com.example.quizquiz.model.QuizResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var viewModel: QuizViewModel

    private val savedResults =
        mutableListOf<QuizResult>()

    private val loggedErrors =
        mutableListOf<Exception>()

    private var loadError: Exception? = null
    private var saveException: Exception? = null

    private var fromCache = false
    private var loadCount = 0

    private var loadDelay = 0L
    private var saveDelay = 0L

    private val firstQuestion = Question(
        text = "Capital of France?",
        answers = listOf("Paris", "Rome", "Madrid"),
        correctAnswers = listOf("Paris")
    )

    private val secondQuestion = Question(
        text = "2 + 2?",
        answers = listOf("3", "4", "5"),
        correctAnswers = listOf("4")
    )

    private var questions = listOf(
        firstQuestion,
        secondQuestion
    )

    @Before
    fun setup() {

        Dispatchers.setMain(dispatcher)

        viewModel = QuizViewModel(

            loadQuizQuestions = { _, _, _, _ ->

                loadCount++

                delay(loadDelay)

                loadError?.let { throw it }

                QuizRepository.QuestionLoadResult(
                    questions = questions,
                    fromCache = fromCache
                )
            },

            persistResult = { result ->

                delay(saveDelay)

                saveException?.let { throw it }

                savedResults.add(result)
            },

            errorLogger = {
                loggedErrors.add(it)
            }
        )
    }

    @After
    fun cleanup() {

        viewModel.viewModelScope.cancel()

        Dispatchers.resetMain()
    }

    private fun startQuiz() {

        viewModel.initializeQuiz(
            category = "Géographie",
            difficulty = "Facile",
            questionCount = questions.size,
            quizType = "QCM"
        )
    }

    private fun reloadQuiz() {

        viewModel.loadQuestions(
            category = "Géographie",
            difficulty = "Facile",
            questionCount = questions.size,
            quizType = "QCM"
        )
    }

    private fun answerCorrectly() {

        viewModel.currentQuestion
            ?.correctAnswers
            ?.forEach { answer ->

                viewModel.selectAnswer(
                    answer,
                    multipleAnswers = true
                )
            }

        viewModel.nextQuestion()
    }

    // ========================================
    // INITIALISATION ET CHARGEMENT
    // ========================================

    @Test
    fun initialStateIsCorrect() = runTest(dispatcher) {

        assertTrue(viewModel.isLoading)
        assertFalse(viewModel.isFinished)
        assertEquals(0, viewModel.score)
        assertEquals(0, viewModel.totalQuestions)
        assertNull(viewModel.currentQuestion)
    }

    @Test
    fun quizLoadsQuestions() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        assertFalse(viewModel.isLoading)
        assertEquals(2, viewModel.totalQuestions)
        assertEquals(firstQuestion, viewModel.currentQuestion)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun loadingStateIsVisible() = runTest(dispatcher) {

        loadDelay = 1000

        startQuiz()

        runCurrent()

        assertTrue(viewModel.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading)
    }

    @Test
    fun initializationOnlyRunsOnce() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        startQuiz()

        advanceUntilIdle()

        assertEquals(1, loadCount)
    }

    @Test
    fun duplicateRequestsAreIgnored() = runTest(dispatcher) {

        loadDelay = 1000

        startQuiz()

        reloadQuiz()

        advanceUntilIdle()

        assertEquals(1, loadCount)
    }

    @Test
    fun cachedQuestionsAreIdentified() = runTest(dispatcher) {

        fromCache = true

        startQuiz()

        advanceUntilIdle()

        assertTrue(viewModel.isFromCache)
    }

    @Test
    fun emptyQuestionsShowError() = runTest(dispatcher) {

        questions = emptyList()

        startQuiz()

        advanceUntilIdle()

        assertEquals(
            "Aucune question disponible.",
            viewModel.errorMessage
        )

        assertFalse(viewModel.isLoading)
    }

    // ========================================
    // GESTION DES ERREURS
    // ========================================

    @Test
    fun networkErrorIsHandled() = runTest(dispatcher) {

        loadError = IOException("No Internet")

        startQuiz()

        advanceUntilIdle()

        assertTrue(
            viewModel.errorMessage.orEmpty()
                .contains("Impossible de se connecter")
        )
    }

    @Test
    fun serverErrorIsHandled() = runTest(dispatcher) {

        loadError = HttpException(
            Response.error<String>(
                500,
                "Server error".toResponseBody()
            )
        )

        startQuiz()

        advanceUntilIdle()

        assertTrue(
            viewModel.errorMessage.orEmpty()
                .contains("500")
        )
    }

    @Test
    fun genericErrorIsHandled() = runTest(dispatcher) {

        loadError = IllegalStateException("Test error")

        startQuiz()

        advanceUntilIdle()

        assertEquals(
            "Test error",
            viewModel.errorMessage
        )
    }

    @Test
    fun errorWithoutMessageUsesDefault() = runTest(dispatcher) {

        loadError = Exception()

        startQuiz()

        advanceUntilIdle()

        assertEquals(
            "Une erreur est survenue.",
            viewModel.errorMessage
        )
    }

    @Test
    fun retryCountdownWorks() = runTest(dispatcher) {

        loadError = IOException()

        startQuiz()

        runCurrent()

        assertEquals(5, viewModel.retrySeconds)

        advanceTimeBy(1000)

        runCurrent()

        assertEquals(4, viewModel.retrySeconds)

        advanceUntilIdle()

        assertEquals(0, viewModel.retrySeconds)
    }

    @Test
    fun retryIsBlockedDuringCountdown() = runTest(dispatcher) {

        loadError = IOException()

        startQuiz()

        runCurrent()

        reloadQuiz()

        advanceUntilIdle()

        assertEquals(1, loadCount)
    }

    @Test
    fun retryCanLoadQuestionsAfterError() = runTest(dispatcher) {

        loadError = IOException()

        startQuiz()

        advanceUntilIdle()

        loadError = null

        reloadQuiz()

        advanceUntilIdle()

        assertNull(viewModel.errorMessage)
        assertEquals(2, viewModel.totalQuestions)
        assertEquals(2, loadCount)
    }

    // ========================================
    // SELECTION DES REPONSES
    // ========================================

    @Test
    fun singleAnswerCanBeSelected() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Paris", false)

        assertEquals(
            setOf("Paris"),
            viewModel.selectedAnswers
        )
    }

    @Test
    fun singleAnswerReplacesPreviousAnswer() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Paris", false)
        viewModel.selectAnswer("Rome", false)

        assertEquals(
            setOf("Rome"),
            viewModel.selectedAnswers
        )
    }

    @Test
    fun multipleAnswersCanBeSelected() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Paris", true)
        viewModel.selectAnswer("Rome", true)

        assertEquals(
            setOf("Paris", "Rome"),
            viewModel.selectedAnswers
        )
    }

    @Test
    fun multipleAnswerCanBeDeselected() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Paris", true)
        viewModel.selectAnswer("Paris", true)

        assertTrue(viewModel.selectedAnswers.isEmpty())
    }

    @Test
    fun selectionIsBlockedDuringLoading() = runTest(dispatcher) {

        viewModel.selectAnswer("Paris", false)

        assertTrue(viewModel.selectedAnswers.isEmpty())
    }

    @Test
    fun invalidAnswerIsIgnored() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Invalid answer", false)

        assertTrue(viewModel.selectedAnswers.isEmpty())
    }

    // ========================================
    // SCORE ET PROGRESSION
    // ========================================

    @Test
    fun nextQuestionRequiresAnAnswer() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.nextQuestion()

        assertEquals(0, viewModel.currentQuestionIndex)
        assertEquals(0, viewModel.score)
    }

    @Test
    fun correctAnswerIncreasesScore() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        assertEquals(1, viewModel.score)
    }

    @Test
    fun wrongAnswerDoesNotIncreaseScore() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("Rome", false)

        viewModel.nextQuestion()

        assertEquals(0, viewModel.score)
    }

    @Test
    fun nextQuestionUpdatesIndex() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        assertEquals(1, viewModel.currentQuestionIndex)

        assertEquals(
            secondQuestion,
            viewModel.currentQuestion
        )
    }

    @Test
    fun nextQuestionClearsSelection() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        assertTrue(viewModel.selectedAnswers.isEmpty())
    }

    @Test
    fun percentageIsCalculated() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        assertEquals(50, viewModel.percentage)
    }

    @Test
    fun wrongAnswersAreCalculated() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        viewModel.selectAnswer("3", false)

        viewModel.nextQuestion()

        advanceUntilIdle()

        assertEquals(1, viewModel.wrongAnswers)
    }

    @Test
    fun multipleCorrectAnswersIncreaseScore() = runTest(dispatcher) {

        questions = listOf(
            Question(
                text = "Select two answers",
                answers = listOf("A", "B", "C"),
                correctAnswers = listOf("A", "B")
            )
        )

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()

        advanceUntilIdle()

        assertEquals(1, viewModel.score)
        assertTrue(viewModel.isFinished)
    }

    @Test
    fun incompleteMultipleAnswerIsIncorrect() = runTest(dispatcher) {

        questions = listOf(
            Question(
                text = "Select two answers",
                answers = listOf("A", "B", "C"),
                correctAnswers = listOf("A", "B")
            )
        )

        startQuiz()

        advanceUntilIdle()

        viewModel.selectAnswer("A", true)

        viewModel.nextQuestion()

        advanceUntilIdle()

        assertEquals(0, viewModel.score)
    }

    // ========================================
    // FIN DU QUIZ ET SAUVEGARDE
    // ========================================

    @Test
    fun quizFinishesAfterLastQuestion() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        assertTrue(viewModel.isFinished)
        assertEquals(2, viewModel.score)
        assertEquals(100, viewModel.percentage)
    }

    @Test
    fun resultIsSaved() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        assertEquals(1, savedResults.size)

        val result = savedResults.first()

        assertEquals("Géographie", result.category)
        assertEquals("Facile", result.difficulty)
        assertEquals("QCM", result.quizType)
        assertEquals(2, result.score)
        assertEquals(2, result.totalQuestions)
    }

    @Test
    fun savingStateIsVisible() = runTest(dispatcher) {

        saveDelay = 1000

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        runCurrent()

        assertTrue(viewModel.isSaving)
        assertFalse(viewModel.isFinished)

        advanceUntilIdle()

        assertFalse(viewModel.isSaving)
        assertTrue(viewModel.isFinished)
    }

    @Test
    fun savingErrorDoesNotPreventResults() = runTest(dispatcher) {

        saveException = IllegalStateException("Database error")

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        assertTrue(viewModel.isFinished)
        assertFalse(viewModel.isSaving)

        assertEquals(
            "Le résultat n'a pas pu être enregistré.",
            viewModel.saveError
        )

        assertEquals(1, loggedErrors.size)
        assertTrue(savedResults.isEmpty())
    }

    @Test
    fun resultCannotBeSavedTwice() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        viewModel.nextQuestion()

        advanceUntilIdle()

        viewModel.nextQuestion()

        assertEquals(1, savedResults.size)
    }

    @Test
    fun selectionIsBlockedAfterQuiz() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        val previousSelection =
            viewModel.selectedAnswers

        viewModel.selectAnswer("3", false)

        assertEquals(
            previousSelection,
            viewModel.selectedAnswers
        )
    }

    // ========================================
    // REDÉMARRAGE
    // ========================================

    @Test
    fun restartResetsQuiz() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        viewModel.restartQuiz()

        assertEquals(0, viewModel.score)
        assertEquals(0, viewModel.currentQuestionIndex)
        assertFalse(viewModel.isFinished)
        assertTrue(viewModel.selectedAnswers.isEmpty())
        assertEquals(2, viewModel.totalQuestions)
        assertNull(viewModel.saveError)
    }

    @Test
    fun restartDoesNotCallApiAgain() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        viewModel.restartQuiz()

        advanceUntilIdle()

        assertEquals(1, loadCount)
    }

    @Test
    fun restartedQuizCanBePlayedAgain() = runTest(dispatcher) {

        startQuiz()

        advanceUntilIdle()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        viewModel.restartQuiz()

        answerCorrectly()
        answerCorrectly()

        advanceUntilIdle()

        assertTrue(viewModel.isFinished)
        assertEquals(2, viewModel.score)
        assertEquals(2, savedResults.size)
    }
}
