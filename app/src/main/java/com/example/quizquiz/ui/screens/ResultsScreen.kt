package com.example.quizquiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizquiz.domain.QuizEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    score: Int,
    totalQuestions: Int,
    category: String,
    difficulty: String,
    quizType: String,
    onRestartClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    saveError: String? = null
) {

    val colors = MaterialTheme.colorScheme

    val percentage = QuizEngine.calculatePercentage(
        score,
        totalQuestions
    )

    val wrongAnswers = QuizEngine.calculateWrongAnswers(
        score,
        totalQuestions
    )

    val message = QuizEngine.getResultMessage(
        percentage
    )

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("Résultats du quiz")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = message,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = colors.onBackground
            )

            Text(
                text = "Quiz terminé !",
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Cercle de progression

            Box(
                modifier = Modifier.size(170.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    progress = {
                        percentage / 100f
                    },
                    modifier = Modifier.fillMaxSize(),
                    color = colors.primary,
                    trackColor = colors.primaryContainer,
                    strokeWidth = 12.dp
                )

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "$percentage%",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )

                    Text(
                        text = "$score / $totalQuestions",
                        fontSize = 18.sp,
                        color = colors.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bonnes et mauvaises réponses

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            colors.primaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "$score",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer
                        )

                        Text(
                            text = "Bonnes réponses",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = colors.onPrimaryContainer
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            colors.errorContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "$wrongAnswers",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onErrorContainer
                        )

                        Text(
                            text = "Mauvaises réponses",
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = colors.onErrorContainer
                        )
                    }
                }
            }

            // Informations du quiz

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Détails du quiz",
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    HorizontalDivider()

                    Text(
                        text = "Catégorie : $category",
                        color = colors.onSurface
                    )

                    Text(
                        text = "Difficulté : $difficulty",
                        color = colors.onSurface
                    )

                    Text(
                        text = "Type : $quizType",
                        color = colors.onSurface
                    )
                }
            }

            // Erreur de sauvegarde

            if (saveError != null) {

                Text(
                    text = saveError,
                    color = colors.error,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            // Bouton Rejouer

            Button(
                onClick = onRestartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "Rejouer",
                    fontSize = 16.sp
                )
            }

            // Bouton Retour à l'accueil

            OutlinedButton(
                onClick = onHomeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "Retour à l'accueil",
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
