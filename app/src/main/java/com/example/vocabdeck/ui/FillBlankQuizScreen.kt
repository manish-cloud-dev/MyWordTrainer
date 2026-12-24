package com.example.vocabdeck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
fun FillBlankQuizScreen(words: List<WordEntity>, onExit: () -> Unit) {
    val questions = remember(words) {
        words.filter { it.word.isNotBlank() && it.example.contains(it.word, true) }
    }
    var index by remember(questions) { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var correct by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onExit) { Text("Stop quiz") }

        if (questions.isEmpty()) {
            Text("No entries have an example sentence containing the vocabulary word.")
            return@Column
        }
        if (index >= questions.size) {
            Text("Quiz complete.")
            Button(onClick = onExit) { Text("Return to deck") }
            return@Column
        }

        val item = questions[index]
        val blankSentence = item.example.replaceFirst(
            Regex(Regex.escape(item.word), RegexOption.IGNORE_CASE),
            "_____"
        )

        Text("Question ${index + 1} of ${questions.size}")
        Text(blankSentence)
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it; checked = false },
            label = { Text("Type the missing word") },
            enabled = !checked
        )

        if (checked) {
            Text(if (correct) "Correct" else "Not quite. Answer: ${item.word}")
            Button(onClick = {
                index++
                answer = ""
                checked = false
            }) { Text("Next") }
        } else {
            Button(
                enabled = answer.isNotBlank(),
                onClick = {
                    correct = answer.trim().equals(item.word.trim(), ignoreCase = true)
                    checked = true
                }
            ) { Text("Check answer") }
        }
    }
}
