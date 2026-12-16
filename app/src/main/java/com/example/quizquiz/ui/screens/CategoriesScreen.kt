package com.example.quizquiz.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.quizquiz.domain.QuizConfiguration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBackClick: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {}
) {

    val green = MaterialTheme.colorScheme.primary

    val emojis = listOf(
        "📚",
        "🏛️",
        "🌍",
        "🔬",
        "🎬"
    )

    val categories = emojis.zip(
        QuizConfiguration.categories
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thèmes") },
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
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Choisis ton thème",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            categories.forEach { (emoji, name) ->

                OutlinedCard(
                    onClick = { onCategoryClick(name) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(emoji, fontSize = 28.sp)

                        Spacer(
                            modifier = Modifier.width(16.dp)
                        )

                        Text(
                            text = name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Text(
                            text = "›",
                            fontSize = 26.sp,
                            color = green
                        )
                    }
                }
            }
        }
    }
}
