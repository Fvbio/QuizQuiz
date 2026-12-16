package com.example.quizquiz.data

import com.example.quizquiz.data.local.CachedQuestionDao
import com.example.quizquiz.data.local.CachedQuestionEntity
import com.example.quizquiz.data.remote.TriviaApi
import com.example.quizquiz.data.remote.TriviaQuestion
import com.example.quizquiz.data.remote.TriviaResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class QuizRepositoryTest {

    // API simulée

    private class FakeTriviaApi : TriviaApi {

        var response = TriviaResponse(
            responseCode = 0,
            results = listOf(
                TriviaQuestion(
                    type = "multiple",
                    difficulty = "easy",
                    category = "Geography",
                    question = "Capital of France?",
                    correctAnswer = "Paris",
                    incorrectAnswers = listOf(
                        "Rome", "Madrid", "London"
                    )
                )
            )
        )

        var error: Exception? = null

        var lastCategory: Int? = null
        var lastDifficulty = ""
        var lastType = ""
        var lastAmount = 0

        override suspend fun getQuestions(
            amount: Int,
            category: Int?,
            difficulty: String,
            type: String
        ): TriviaResponse {

            lastAmount = amount
            lastCategory = category
            lastDifficulty = difficulty
            lastType = type

            error?.let { throw it }

            return response
        }
    }

    // Cache simulé

    private class FakeCachedQuestionDao :
        CachedQuestionDao {

        val storedQuestions =
            mutableListOf<CachedQuestionEntity>()

        var insertError: Exception? = null

        override suspend fun insertQuestions(
            questions: List<CachedQuestionEntity>
        ) {

            insertError?.let { throw it }

            questions.forEach { question ->

                storedQuestions.removeAll {
                    it.category == question.category &&
                            it.difficulty == question.difficulty &&
                            it.quizType == question.quizType &&
                            it.questionText == question.questionText
                }

                storedQuestions.add(question)
            }
        }

        override suspend fun getQuestions(
            category: String,
            difficulty: String,
            quizType: String,
            amount: Int
        ): List<CachedQuestionEntity> {

            return storedQuestions.filter {
                it.category == category &&
                        it.difficulty == difficulty &&
                        it.quizType == quizType
            }.take(amount)
        }
    }

    private lateinit var api: FakeTriviaApi

    private lateinit var dao: FakeCachedQuestionDao

    private lateinit var repository: QuizRepository

    private val loggedErrors =
        mutableListOf<Exception>()

    @Before
    fun setup() {

        api = FakeTriviaApi()

        dao = FakeCachedQuestionDao()

        loggedErrors.clear()

        repository = QuizRepository(
            cachedQuestionDao = dao,
            api = api,
            htmlDecoder = {
                it.replace("&quot;", "\"")
                    .replace("&amp;", "&")
            },
            errorLogger = {
                loggedErrors.add(it)
            }
        )
    }

    private suspend fun load(
        category: String = "Géographie",
        difficulty: String = "Facile",
        amount: Int = 1,
        quizType: String = "QCM"
    ): QuizRepository.QuestionLoadResult {

        return repository.getQuestions(
            category = category,
            difficulty = difficulty,
            amount = amount,
            quizType = quizType
        )
    }

    // ========================================
    // CHARGEMENT EN LIGNE
    // ========================================

    @Test
    fun loadsQuestionsFromApi() = runTest {

        val result = load()

        assertEquals(1, result.questions.size)
        assertFalse(result.fromCache)
    }

    @Test
    fun questionContainsCorrectAnswer() = runTest {

        val question = load().questions.first()

        assertEquals(
            listOf("Paris"),
            question.correctAnswers
        )

        assertEquals(
            setOf("Paris", "Rome", "Madrid", "London"),
            question.answers.toSet()
        )
    }

    @Test
    fun onlineQuestionsAreCached() = runTest {

        load()

        assertEquals(1, dao.storedQuestions.size)

        assertEquals(
            "Capital of France?",
            dao.storedQuestions.first().questionText
        )
    }

    @Test
    fun htmlEntitiesAreDecoded() = runTest {

        api.response = api.response.copy(
            results = listOf(
                api.response.results.first().copy(
                    question = "&quot;Paris&quot; &amp; France"
                )
            )
        )

        assertEquals(
            "\"Paris\" & France",
            load().questions.first().text
        )
    }

    // ========================================
    // PARAMETRES DE L'API
    // ========================================

    @Test
    fun categoriesAreConvertedToApiIds() = runTest {

        val categories = mapOf(
            "Culture générale" to 9,
            "Histoire" to 23,
            "Géographie" to 22,
            "Sciences" to 17,
            "Cinéma" to 11
        )

        categories.forEach { (category, id) ->

            load(category = category)

            assertEquals(id, api.lastCategory)
        }
    }

    @Test
    fun randomCategoryUsesNullId() = runTest {

        load(category = "Aléatoire")

        assertNull(api.lastCategory)
    }

    @Test
    fun easyDifficultyIsConverted() = runTest {

        load(difficulty = "Facile")

        assertEquals("easy", api.lastDifficulty)
    }

    @Test
    fun mediumDifficultyIsConverted() = runTest {

        load(difficulty = "Moyen")

        assertEquals("medium", api.lastDifficulty)
    }

    @Test
    fun hardDifficultyIsConverted() = runTest {

        load(difficulty = "Difficile")

        assertEquals("hard", api.lastDifficulty)
    }

    @Test
    fun unknownDifficultyUsesEasy() = runTest {

        load(difficulty = "Inconnue")

        assertEquals("easy", api.lastDifficulty)
    }

    @Test
    fun requestedAmountIsSentToApi() = runTest {

        val question = api.response.results.first()

        api.response = api.response.copy(
            results = List(5) { question }
        )

        val result = load(amount = 5)

        assertEquals(5, api.lastAmount)
        assertEquals(5, result.questions.size)
    }

    // ========================================
    // TYPES DE QUIZ
    // ========================================

    @Test
    fun qcmUsesMultipleApiType() = runTest {

        load(quizType = "QCM")

        assertEquals("multiple", api.lastType)
    }

    @Test
    fun trueAnswerIsTranslated() = runTest {

        api.response = api.response.copy(
            results = listOf(
                api.response.results.first().copy(
                    type = "boolean",
                    correctAnswer = "True",
                    incorrectAnswers = listOf("False")
                )
            )
        )

        val question = load(
            quizType = "Vrai ou faux"
        ).questions.first()

        assertEquals("boolean", api.lastType)

        assertEquals(
            listOf("Vrai", "Faux"),
            question.answers
        )

        assertEquals(
            listOf("Vrai"),
            question.correctAnswers
        )
    }

    @Test
    fun falseAnswerIsTranslated() = runTest {

        api.response = api.response.copy(
            results = listOf(
                api.response.results.first().copy(
                    type = "boolean",
                    correctAnswer = "False",
                    incorrectAnswers = listOf("True")
                )
            )
        )

        val question = load(
            quizType = "Vrai ou faux"
        ).questions.first()

        assertEquals(
            listOf("Faux"),
            question.correctAnswers
        )
    }

    @Test
    fun multipleAnswersAreGenerated() = runTest {

        val question = load(
            quizType = "Réponses multiples"
        ).questions.first()

        assertEquals("multiple", api.lastType)

        assertEquals(
            setOf("Rome", "Madrid", "London"),
            question.correctAnswers.toSet()
        )

        assertTrue(
            question.text.startsWith(
                "Select all the incorrect answers"
            )
        )
    }

    @Test
    fun unknownQuizTypeUsesMultiple() = runTest {

        load(quizType = "Inconnu")

        assertEquals("multiple", api.lastType)
    }

    // ========================================
    // MODE HORS CONNEXION
    // ========================================

    @Test
    fun offlineModeUsesCachedQuestions() = runTest {

        load()

        api.error = IOException("No Internet")

        val result = load()

        assertTrue(result.fromCache)
        assertEquals(1, result.questions.size)

        assertEquals(
            listOf("Paris"),
            result.questions.first().correctAnswers
        )
    }

    @Test
    fun offlineModeWithoutCacheShowsError() = runTest {

        api.error = IOException("No Internet")

        try {

            load()

            fail("Une erreur était attendue")

        } catch (e: IllegalStateException) {

            assertTrue(
                e.message.orEmpty().contains(
                    "Connexion Internet indisponible"
                )
            )
        }
    }

    @Test
    fun insufficientCacheShowsError() = runTest {

        load()

        api.error = IOException("No Internet")

        try {

            load(amount = 5)

            fail("Une erreur était attendue")

        } catch (e: IllegalStateException) {

            assertTrue(
                e.message.orEmpty().contains(
                    "Seulement 1"
                )
            )
        }
    }

    @Test
    fun httpErrorUsesCache() = runTest {

        load()

        api.error = HttpException(
            Response.error<TriviaResponse>(
                500,
                "Server error".toResponseBody()
            )
        )

        val result = load()

        assertTrue(result.fromCache)
    }

    // ========================================
    // ERREURS DE L'API
    // ========================================

    @Test
    fun apiErrorCodesAreHandled() = runTest {

        val errors = mapOf(
            1 to "Pas assez de questions",
            2 to "paramètres",
            5 to "Attends quelques secondes",
            99 to "Erreur lors du chargement"
        )

        errors.forEach { (code, expectedMessage) ->

            api.response = TriviaResponse(
                responseCode = code,
                results = emptyList()
            )

            try {

                load()

                fail("Une erreur était attendue")

            } catch (e: IllegalStateException) {

                assertTrue(
                    e.message.orEmpty()
                        .contains(expectedMessage)
                )
            }
        }
    }

    @Test
    fun insufficientOnlineQuestionsShowsError() = runTest {

        try {

            load(amount = 5)

            fail("Une erreur était attendue")

        } catch (e: IllegalStateException) {

            assertTrue(
                e.message.orEmpty().contains(
                    "Pas assez de questions"
                )
            )
        }
    }

    @Test
    fun apiErrorCanUseCache() = runTest {

        load()

        api.response = TriviaResponse(
            responseCode = 5,
            results = emptyList()
        )

        assertTrue(load().fromCache)
    }

    @Test
    fun cacheSavingErrorDoesNotPreventQuiz() = runTest {

        dao.insertError =
            IllegalStateException("Cache error")

        val result = load()

        assertFalse(result.fromCache)
        assertEquals(1, result.questions.size)
        assertEquals(1, loggedErrors.size)
    }

    @Test
    fun cancellationIsNotConvertedToCacheResult() = runTest {

        load()

        api.error =
            CancellationException("Cancelled")

        try {

            load()

            fail("Une annulation était attendue")

        } catch (e: CancellationException) {

            assertEquals("Cancelled", e.message)
        }
    }
}
