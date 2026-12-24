package com.example.vocabdeck.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.WordEntity

@Composable
fun FlashcardScreen(
    words: List<WordEntity>,
    onSaveProgress: (WordEntity) -> Unit,
    onExit: () -> Unit
) {
    var index by remember(words) { mutableIntStateOf(0) }
    var revealed by remember(words) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onExit) { Text("Stop review") }

        if (words.isEmpty()) {
            Text("No cards are available for this review.")
            return@Column
        }

        val card = words[index.coerceAtMost(words.lastIndex)]
        Text("Card ${index + 1} of ${words.size}")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { revealed = !revealed }
                .padding(vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(card.word)
            if (revealed) {
                Text("Definition: ${card.definition}")
                Text("Example: ${card.example}")
            } else {
                Text("Tap the card to reveal the answer")
            }
        }

        if (revealed) {
            OutlinedButton(onClick = {
                val now = System.currentTimeMillis()
                onSaveProgress(
                    card.copy(
                        dueAtMillis = now + 10 * 60 * 1000L,
                        intervalDays = 0,
                        reviewCount = card.reviewCount + 1
                    )
                )
                index++
                revealed = false
            }) { Text("Again · review in 10 minutes") }

            Button(onClick = {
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
            }) { Text("Good") }
        } else {
            Button(onClick = { revealed = true }) { Text("Show answer") }
        }

        if (index >= words.size) {
            Text("Review session complete.")
            Button(onClick = onExit) { Text("Return to deck") }
        }
    }
}
