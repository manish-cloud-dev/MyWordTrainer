package com.example.vocabdeck.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import com.example.vocabdeck.data.WordEntity
import com.example.vocabdeck.exporting.ExportDeckButton
import kotlinx.coroutines.launch

@Composable
fun WordListScreen(
    deck: DeckEntity,
    dao: VocabDao,
    onBack: () -> Unit,
    onStartFlashcards: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val words by dao.observeWords(deck.id).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<WordEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var word by remember { mutableStateOf("") }
    var definition by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var languageMenu by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(deck.name, modifier = Modifier.padding(bottom = 8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onStartFlashcards) { Text("Flashcards") }
            Button(onClick = onStartQuiz) { Text("Quiz") }
            ExportDeckButton(deck, dao)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Button(onClick = {
                editing = null
                word = ""
                definition = ""
                example = ""
                language = "English"
                showEditor = true
            }) {
                Text("Add word")
            }
        }

        if (words.isEmpty()) {
            Text("No words in this deck yet.", Modifier.padding(top = 12.dp))
        } else {
            LazyColumn {
                items(words, key = { it.id }) { item ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                editing = item
                                word = item.word
                                definition = item.definition
                                example = item.example
                                language = item.language
                                showEditor = true
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(item.word)
                        Text("Definition: ${item.definition}")
                        Text("Example: ${item.example}")
                        Text("Language: ${item.language}")
                        TextButton(onClick = {
                            scope.launch { dao.deleteWord(item) }
                        }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editing == null) "Add word" else "Edit word") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(word, { word = it }, label = { Text("Word") })
                    OutlinedTextField(
                        definition,
                        { definition = it },
                        label = { Text("Definition") }
                    )
                    OutlinedTextField(
                        example,
                        { example = it },
                        label = { Text("Example") }
                    )
                    OutlinedButton(onClick = { languageMenu = true }) {
                        Text("Language: $language")
                    }
                    DropdownMenu(languageMenu, { languageMenu = false }) {
                        listOf("English", "Hindi", "Marathi").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    language = option
                                    languageMenu = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = word.isNotBlank() &&
                        definition.isNotBlank() &&
                        example.isNotBlank(),
                    onClick = {
                        val old = editing
                        scope.launch {
                            if (old == null) {
                                dao.insertWord(
                                    WordEntity(
                                        deckId = deck.id,
                                        word = word.trim(),
                                        definition = definition.trim(),
                                        example = example.trim(),
                                        language = language
                                    )
                                )
                            } else {
                                dao.updateWord(
                                    old.copy(
                                        word = word.trim(),
                                        definition = definition.trim(),
                                        example = example.trim(),
                                        language = language
                                    )
                                )
                            }
                        }
                        showEditor = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
