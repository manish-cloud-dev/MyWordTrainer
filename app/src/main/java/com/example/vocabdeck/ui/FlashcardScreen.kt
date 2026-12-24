package com.example.vocabdeck.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.WordEntity

private val ReviewIndigo = Color(0xFF202B7A)
private val LearningRed = Color(0xFFC62828)
private val GotItGreen = Color(0xFF2E7D32)

@Composable
fun FlashcardScreen(
    words: List<WordEntity>,
    onSaveProgress: (WordEntity) -> Unit,
    onExit: () -> Unit
) {
    var index by remember(words) { mutableIntStateOf(0) }
    var revealed by remember(words) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Word Study", color = ReviewIndigo, style = MaterialTheme.typography.titleLarge)
            TextButtonStop(onExit)
        }

        if (words.isEmpty()) {
            Text("No cards are available for this review.")
            return@Column
        }

        val card = words[index.coerceAtMost(words.lastIndex)]
        Text("Card ${index + 1} / ${words.size}")
        LinearProgressIndicator(
            progress = (index + 1).toFloat() / words.size,
            modifier = Modifier.fillMaxWidth(),
            color = ReviewIndigo
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clickable { revealed = !revealed },
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (revealed) {
                    Text(
                        "Definition: ${card.definition}",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium
                    )
                    SpeakWordButton(card.definition, card.language)
                    Text(
                        "Example: ${card.example}",
                        modifier = Modifier.padding(top = 12.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(card.word, style = MaterialTheme.typography.headlineMedium)
                    SpeakWordButton(card.word, card.language)
                    Text(
                        "Tap card to flip",
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (revealed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = LearningRed),
                    onClick = {
                        onSaveProgress(
                            card.copy(
                                dueAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L,
                                intervalDays = 0,
                                reviewCount = card.reviewCount + 1
                            )
                        )
                        index++
                        revealed = false
                    }
                ) { Text("Still learning") }

                Button(
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GotItGreen),
                    onClick = {
                        val days = if (card.intervalDays < 1) 1
                        else (card.intervalDays * 2).coerceAtMost(365)
                        onSaveProgress(
                            card.copy(
                                dueAtMillis = System.currentTimeMillis() +
                                    days * 24 * 60 * 60 * 1000L,
                                intervalDays = days,
                                reviewCount = card.reviewCount + 1
                            )
                        )
                        index++
                        revealed = false
                    }
                ) { Text("Got it!") }
            }
        } else {
            Button(
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ReviewIndigo),
                onClick = { revealed = true }
            ) { Text("Flip card") }
        }
    }
}

@Composable
private fun TextButtonStop(onExit: () -> Unit) {
    OutlinedButton(onClick = onExit) {
        Text("Stop review")
    }
}
