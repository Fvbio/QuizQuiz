package com.example.quizquiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizquiz.domain.HistoryEngine
import com.example.quizquiz.model.QuizResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    results: List<QuizResult>,
    onBackClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val average = HistoryEngine.calculateAverage(results)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historique") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("←", fontSize = 26.sp)
                    }
                }
            )
        }
    ) { innerPadding ->

        if (results.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Aucune partie jouée",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Tes résultats apparaîtront ici.")

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = onBackClick) {
                    Text("Retour à l'accueil")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Mes parties",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )

                    Text("Retrouve tes précédents résultats")
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${results.size}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Parties jouées",
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$average %",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Score moyen",
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                items(HistoryEngine.sortResults(results)) { result ->
                    HistoryItem(result = result)
                }
            }
        }
    }
}

@Composable
fun HistoryItem(result: QuizResult) {

    val colors = MaterialTheme.colorScheme
    val formattedDate = HistoryEngine.formatDate(result.date)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = result.category,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${result.score}/${result.totalQuestions}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
            }

            Text(
                text = formattedDate,
                fontSize = 13.sp,
                color = colors.onSurfaceVariant
            )

            HorizontalDivider()

            Text("Difficulté : ${result.difficulty}")

            Text("Type : ${result.quizType}")

            LinearProgressIndicator(
                progress = {
                    result.percentage / 100f
                },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.primaryContainer
            )

            Text(
                text = "${result.percentage} % de réussite",
                color = colors.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
