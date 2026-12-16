package com.example.quizquiz.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizquiz.domain.QuizConfiguration
import com.example.quizquiz.domain.QuizEngine
import com.example.quizquiz.viewmodel.QuizViewModel
import com.example.quizquiz.viewmodel.QuizViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    category: String,
    difficulty: String,
    questionCount: Int,
    quizType: String,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    quizViewModel: QuizViewModel = viewModel(
        factory = QuizViewModelFactory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val colors = MaterialTheme.colorScheme
    val multipleAnswers = QuizConfiguration.isMultipleAnswers(quizType)

    LaunchedEffect(Unit) {
        quizViewModel.initializeQuiz(
            category = category,
            difficulty = difficulty,
            questionCount = questionCount,
            quizType = quizType
        )
    }

    if (quizViewModel.isFinished) {
        ResultsScreen(
            score = quizViewModel.score,
            totalQuestions = quizViewModel.totalQuestions,
            category = category,
            difficulty = difficulty,
            quizType = quizType,
            onRestartClick = {
                quizViewModel.restartQuiz()
            },
            onHomeClick = onHomeClick,
            saveError = quizViewModel.saveError
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Quiz Quiz") },
                    navigationIcon = {
                        TextButton(onClick = onBackClick) {
                            Text("←", fontSize = 26.sp)
                        }
                    }
                )
            }
        ) { innerPadding ->

            when {
                quizViewModel.isLoading || quizViewModel.isSaving -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = QuizEngine.getLoadingMessage(
                                quizViewModel.isSaving
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Patiente quelques instants.")
                    }
                }

                quizViewModel.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Une erreur est survenue",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = quizViewModel.errorMessage
                                ?: "Erreur inconnue",
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                quizViewModel.loadQuestions(
                                    category,
                                    difficulty,
                                    questionCount,
                                    quizType
                                )
                            },
                            enabled = quizViewModel.retrySeconds == 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                QuizEngine.getRetryButtonText(
                                    quizViewModel.retrySeconds
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text("Modifier la configuration")
                        }
                    }
                }

                else -> {
                    val question = quizViewModel.currentQuestion

                    if (question != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (quizViewModel.isFromCache) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = "Questions sauvegardées",
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(
                                            modifier = Modifier.height(4.dp)
                                        )

                                        Text(
                                            text = "Tu joues avec les questions enregistrées sur ton téléphone.",
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "$category • $difficulty",
                                color = colors.primary,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Type : $quizType",
                                fontSize = 14.sp
                            )

                            Text(
                                text = "Question ${quizViewModel.currentQuestionIndex + 1} / ${quizViewModel.totalQuestions}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )

                            LinearProgressIndicator(
                                progress = {
                                    QuizEngine.calculateProgress(
                                        quizViewModel.currentQuestionIndex,
                                        quizViewModel.totalQuestions
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.primary,
                                trackColor = colors.primaryContainer
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = question.text,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            question.answers.forEach { answer ->

                                val isSelected =
                                    answer in quizViewModel.selectedAnswers

                                OutlinedCard(
                                    onClick = {
                                        quizViewModel.selectAnswer(
                                            answer = answer,
                                            multipleAnswers = multipleAnswers
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.outlinedCardColors(
                                        containerColor = if (isSelected) {
                                            colors.primaryContainer
                                        } else {
                                            colors.surface
                                        },
                                        contentColor = if (isSelected) {
                                            colors.onPrimaryContainer
                                        } else {
                                            colors.onSurface
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (multipleAnswers) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = null
                                            )
                                        } else {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = null
                                            )
                                        }

                                        Spacer(
                                            modifier = Modifier.width(12.dp)
                                        )

                                        Text(
                                            text = answer,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    quizViewModel.nextQuestion()
                                },
                                enabled = quizViewModel.selectedAnswers.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    QuizEngine.getNextButtonText(
                                        quizViewModel.currentQuestionIndex,
                                        quizViewModel.totalQuestions
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
