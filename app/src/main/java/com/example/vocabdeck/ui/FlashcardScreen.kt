package com.example.vocabdeck.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.WordEntity

private val ReviewIndigo = Color(0xFF202B7A)
private val LearningRed = Color(0xFFB3261E)
private val GotItGreen = Color(0xFF246B45)
private val ReviewMuted = Color(0xFF62677A)

@Composable
fun FlashcardScreen(
    words: List<WordEntity>,
    onSaveProgress: (WordEntity) -> Unit,
    onExit: () -> Unit
) {
    val voiceOptions = listOf("English", "Hindi", "Marathi")
    var index by remember(words) { mutableIntStateOf(0) }
    var revealed by remember(words) { mutableStateOf(false) }
    var selectedVoice by remember(words) {
        mutableStateOf(words.firstOrNull()?.language?.takeIf { it in voiceOptions } ?: "English")
    }
    var voiceMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Flashcards", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = ReviewIndigo)
                Text("Study at your own pace", color = ReviewMuted)
            }
            OutlinedButton(onClick = onExit) { Text("Stop") }
        }

        if (words.isEmpty()) {
            SessionMessage("No cards available",
                "There are no words to review in this session.", onExit)
            return@Column
        }
        if (index >= words.size) {
            SessionMessage("Session complete",
                "You reviewed all ${words.size} cards.", onExit)
            return@Column
        }

        val card = words[index]
        Text("Card ${index + 1} of ${words.size}",
            style = MaterialTheme.typography.labelLarge, color = ReviewMuted)
        LinearProgressIndicator(
            progress = { (index + 1).toFloat() / words.size },
            modifier = Modifier.fillMaxWidth(),
            color = ReviewIndigo,
            trackColor = Color(0xFFE5E6EF)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Read aloud in:", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(8.dp))
            Box {
                TextButton(onClick = { voiceMenuExpanded = true }) {
                    Text("$selectedVoice ▾")
                }
                DropdownMenu(
                    expanded = voiceMenuExpanded,
                    onDismissRequest = { voiceMenuExpanded = false }
                ) {
                    voiceOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedVoice = option
                                voiceMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().heightIn(min = 250.dp)
                .clickable { revealed = !revealed },
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(if (revealed) "DEFINITION" else "WORD",
                    style = MaterialTheme.typography.labelMedium, color = ReviewMuted)
                Spacer(Modifier.height(12.dp))
                Text(
                    if (revealed) card.definition else card.word,
                    style = if (revealed) MaterialTheme.typography.titleLarge
                    else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text("Language: ${card.language}",
                    style = MaterialTheme.typography.bodySmall, color = ReviewMuted)

                if (revealed) {
                    SpeakWordButton(card.definition, selectedVoice)
                    Text("Example: ${card.example}",
                        modifier = Modifier.padding(top = 12.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium)
                } else {
                    SpeakWordButton(card.word, selectedVoice)
                    Text("Tap the card to reveal the definition",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodySmall, color = ReviewMuted)
                }
            }
        }

        if (revealed) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LearningRed),
                    onClick = {
                        onSaveProgress(card.copy(
                            dueAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L,
                            intervalDays = 0, reviewCount = card.reviewCount + 1
                        ))
                        index++
                        revealed = false
                    }
                ) { Text("Still learning") }

                Button(
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GotItGreen),
                    onClick = {
                        val days = if (card.intervalDays < 1) 1
                            else (card.intervalDays * 2).coerceAtMost(365)
                        onSaveProgress(card.copy(
                            dueAtMillis = System.currentTimeMillis() +
                                days * 24 * 60 * 60 * 1000L,
                            intervalDays = days, reviewCount = card.reviewCount + 1
                        ))
                        index++
                        revealed = false
                    }
                ) { Text("Got it!") }
            }
        } else {
            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ReviewIndigo),
                onClick = { revealed = true }
            ) { Text("Reveal answer") }
        }
    }
}

@Composable
private fun SessionMessage(title: String, message: String, onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(message, textAlign = TextAlign.Center, color = ReviewMuted)
        Button(onClick = onExit) { Text("Exit session") }
    }
}
