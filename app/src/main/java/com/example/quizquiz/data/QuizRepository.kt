package com.example.quizquiz.data

import android.text.Html
import android.util.Log
import com.example.quizquiz.data.local.CachedQuestionDao
import com.example.quizquiz.data.local.CachedQuestionEntity
import com.example.quizquiz.data.remote.RetrofitInstance
import com.example.quizquiz.data.remote.TriviaApi
import com.example.quizquiz.model.Question
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class QuizRepository(
    private val cachedQuestionDao: CachedQuestionDao,
    private val api: TriviaApi = RetrofitInstance.api,
    private val htmlDecoder: (String) -> String = {
        Html.fromHtml(
            it,
            Html.FROM_HTML_MODE_LEGACY
        ).toString()
    },
    private val errorLogger: (Exception) -> Unit = {
        Log.e(
            "QuizRepository",
            "Erreur de sauvegarde du cache",
            it
        )
    }
) {

    private val gson = Gson()

    private val stringListType =
        object : TypeToken<List<String>>() {}.type

    data class QuestionLoadResult(
        val questions: List<Question>,
        val fromCache: Boolean
    )

    suspend fun getQuestions(
        category: String,
        difficulty: String,
        amount: Int,
        quizType: String
    ): QuestionLoadResult {
        try {

            val questions = getOnlineQuestions(
                category,
                difficulty,
                amount,
                quizType
            )
            try {

                val entities = questions.map { question ->

                    CachedQuestionEntity(
                        category = category,
                        difficulty = difficulty,
                        quizType = quizType,
                        questionText = question.text,
                        answersJson =
                            gson.toJson(question.answers),
                        correctAnswersJson =
                            gson.toJson(question.correctAnswers)
                    )
                }

                cachedQuestionDao.insertQuestions(entities)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorLogger(e)
            }
            return QuestionLoadResult(
                questions = questions,
                fromCache = false
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {

            return getCachedQuestions(
                category,
                difficulty,
                amount,
                quizType,
                e
            )
        } catch (e: HttpException) {

            return getCachedQuestions(
                category,
                difficulty,
                amount,
                quizType,
                e
            )
        } catch (e: IllegalStateException) {

            return getCachedQuestions(
                category,
                difficulty,
                amount,
                quizType,
                e
            )
        }
    }

    private suspend fun getCachedQuestions(
        category: String,
        difficulty: String,
        amount: Int,
        quizType: String,
        originalError: Exception
    ): QuestionLoadResult {

        val cachedQuestions =
            cachedQuestionDao.getQuestions(
                category = category,
                difficulty = difficulty,
                quizType = quizType,
                amount = amount
            )

        if (cachedQuestions.size < amount) {

            if (originalError is IOException) {

                throw IllegalStateException(
                    "Connexion Internet indisponible. " +
                            "Seulement ${cachedQuestions.size} " +
                            "question(s) disponible(s) hors connexion. " +
                            "Modifie la configuration ou reconnecte-toi."
                )
            }

            throw originalError
        }

        val questions = cachedQuestions.map { entity ->

            Question(
                text = entity.questionText,
                answers = gson.fromJson<List<String>>(
                    entity.answersJson,
                    stringListType
                ).shuffled(),
                correctAnswers = gson.fromJson<List<String>>(
                    entity.correctAnswersJson,
                    stringListType
                )
            )
        }
        return QuestionLoadResult(
            questions = questions,
            fromCache = true
        )
    }

    private suspend fun getOnlineQuestions(
        category: String,
        difficulty: String,
        amount: Int,
        quizType: String
    ): List<Question> {

        val categoryId = when (category) {

            "Culture générale" -> 9
            "Histoire" -> 23
            "Géographie" -> 22
            "Sciences" -> 17
            "Cinéma" -> 11
            else -> null
        }

        val apiDifficulty = when (difficulty) {

            "Facile" -> "easy"
            "Moyen" -> "medium"
            "Difficile" -> "hard"
            else -> "easy"
        }

        val apiType = if (quizType == "Vrai ou faux") {
            "boolean"
        } else {
            "multiple"
        }

        val response = api.getQuestions(
            amount = amount,
            category = categoryId,
            difficulty = apiDifficulty,
            type = apiType
        )

        if (response.responseCode != 0) {

            val message = when (response.responseCode) {

                1 -> "Pas assez de questions disponibles. " +
                        "Modifie la configuration."

                2 -> "Les paramètres de la requête sont invalides."

                5 -> "Attends quelques secondes avant de réessayer."

                else -> "Erreur lors du chargement des questions."
            }

            throw IllegalStateException(message)
        }

        if (response.results.size < amount) {

            throw IllegalStateException(
                "Pas assez de questions disponibles."
            )
        }

        return response.results.map { item ->

            val questionText = htmlDecoder(item.question)

            val correctAnswer =
                htmlDecoder(item.correctAnswer)

            val incorrectAnswers =
                item.incorrectAnswers.map {
                    htmlDecoder(it)
                }

            val allAnswers =
                (incorrectAnswers + correctAnswer)
                    .shuffled()

            when (quizType) {

                "Réponses multiples" -> Question(
                    text =
                        "Select all the incorrect answers " +
                                "to the following question:\n\n" +
                                questionText,
                    answers = allAnswers,
                    correctAnswers = incorrectAnswers
                )

                "Vrai ou faux" -> Question(
                    text = questionText,
                    answers = listOf("Vrai", "Faux"),
                    correctAnswers = listOf(
                        if (
                            correctAnswer.equals(
                                "True",
                                ignoreCase = true
                            )
                        ) "Vrai" else "Faux"
                    )
                )

                else -> Question(
                    text = questionText,
                    answers = allAnswers,
                    correctAnswers = listOf(correctAnswer)
                )
            }
        }
    }
}
