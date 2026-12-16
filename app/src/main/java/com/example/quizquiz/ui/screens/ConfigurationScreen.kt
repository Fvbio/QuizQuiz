package com.example.quizquiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizquiz.domain.QuizConfiguration


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigurationScreen(
    category: String,
    onBackClick: () -> Unit = {},
    onStartClick: (String, Int, String) -> Unit = { _, _, _ -> }
) {

    val green = MaterialTheme.colorScheme.primary

    var difficulty by rememberSaveable {
        mutableStateOf(
            QuizConfiguration.DEFAULT_DIFFICULTY
        )
    }

    var questionCount by rememberSaveable {
        mutableStateOf(
            QuizConfiguration.DEFAULT_QUESTION_COUNT
        )
    }

    var quizType by rememberSaveable {
        mutableStateOf(
            QuizConfiguration.DEFAULT_QUIZ_TYPE
        )
    }

    val difficulties = QuizConfiguration.difficulties

    val questionCounts = QuizConfiguration.questionCounts

    val quizTypes = QuizConfiguration.quizTypes

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuration") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("←", fontSize = 26.sp)
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = category,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Text("Configure ton quiz")

            HorizontalDivider()

            Text(
                text = "Difficulté",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                difficulties.forEach { item ->

                    FilterChip(
                        selected = difficulty == item,
                        onClick = { difficulty = item },
                        label = { Text(item) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = green,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Text(
                text = "Nombre de questions",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                questionCounts.forEach { count ->

                    FilterChip(
                        selected = questionCount == count,
                        onClick = { questionCount = count },
                        label = { Text("$count") },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = green,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Text(
                text = "Type de quiz",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            quizTypes.forEach { type ->

                OutlinedCard(
                    onClick = { quizType = type },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = quizType == type,
                            onClick = { quizType = type },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = green
                            )
                        )

                        Text(type, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onStartClick(
                        difficulty,
                        questionCount,
                        quizType
                    )
                },
                enabled = QuizConfiguration.isValidConfiguration(
                    category = category,
                    difficulty = difficulty,
                    questionCount = questionCount,
                    quizType = quizType
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = green,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Commencer le quiz",
                    fontSize = 16.sp
                )
            }
        }
    }
}
