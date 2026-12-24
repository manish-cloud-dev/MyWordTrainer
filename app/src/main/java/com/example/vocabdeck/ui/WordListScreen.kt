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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import com.example.vocabdeck.data.WordEntity
import kotlinx.coroutines.launch

@Composable
fun WordListScreen(
    deck: DeckEntity,
    dao: VocabDao,
    onBack: () -> Unit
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(deck.name)
        }
        Button(onClick = {
            editing = null
            word = ""; definition = ""; example = ""; language = "English"
            showEditor = true
        }) { Text("Add word") }

        LazyColumn {
            items(words, key = { it.id }) { item ->
                Column(Modifier.fillMaxWidth().clickable {
                    editing = item
                    word = item.word
                    definition = item.definition
                    example = item.example
                    language = item.language
                    showEditor = true
                }.padding(vertical = 10.dp)) {
                    Text(item.word)
                    Text("Definition: ${item.definition}")
                    Text("Example: ${item.example}")
                    Text("Language: ${item.language}")
                    TextButton(onClick = { scope.launch { dao.deleteWord(item) } }) {
                        Text("Delete")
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
                    OutlinedTextField(definition, { definition = it }, label = { Text("Definition") })
                    OutlinedTextField(example, { example = it }, label = { Text("Example") })
                    OutlinedButton(onClick = { languageMenu = true }) {
                        Text("Language: $language")
                    }
                    DropdownMenu(
                        expanded = languageMenu,
                        onDismissRequest = { languageMenu = false }
                    ) {
                        listOf("English", "Hindi", "Marathi").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = { language = option; languageMenu = false }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val old = editing
                    if (word.isNotBlank() && definition.isNotBlank() && example.isNotBlank()) {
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
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancel") }
            }
        )
    }
}
