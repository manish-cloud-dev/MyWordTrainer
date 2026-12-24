package com.example.vocabdeck.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import com.example.vocabdeck.data.WordEntity
import com.example.vocabdeck.exporting.ExportDeckButton
import kotlinx.coroutines.launch

private val WordScreenIndigo = Color(0xFF303F8F)
private val WordScreenMuted = Color(0xFF62677A)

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
    var deleting by remember { mutableStateOf<WordEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var word by remember { mutableStateOf("") }
    var definition by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var languageMenu by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  My decks") }

        Text(
            deck.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${words.size} ${if (words.size == 1) "word" else "words"}",
            color = WordScreenMuted,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onStartFlashcards,
                modifier = Modifier.weight(1f)
            ) { Text("Flashcards") }
            OutlinedButton(
                onClick = onStartQuiz,
                modifier = Modifier.weight(1f)
            ) { Text("Quiz") }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = {
                editing = null
                word = ""
                definition = ""
                example = ""
                language = "English"
                showEditor = true
            }) { Text("+ Add word") }
            ExportDeckButton(deck, dao)
        }

        if (words.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "No words yet",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Add a word to start building this deck.",
                        color = WordScreenMuted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Spacer(Modifier.padding(top = 8.dp))
                    Button(onClick = {
                        editing = null
                        word = ""
                        definition = ""
                        example = ""
                        language = "English"
                        showEditor = true
                    }) { Text("Add your first word") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(words, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                item.word,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editing = item
                                        word = item.word
                                        definition = item.definition
                                        example = item.example
                                        language = item.language
                                        showEditor = true
                                    }
                            )
                            Text(
                                item.definition,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                "“${item.example}”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WordScreenMuted,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = {
                                    editing = item
                                    word = item.word
                                    definition = item.definition
                                    example = item.example
                                    language = item.language
                                    showEditor = true
                                }) { Text("Edit") }
                                TextButton(onClick = { deleting = item }) {
                                    Text("Delete")
                                }
                            }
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
                    OutlinedTextField(
                        word, { word = it },
                        label = { Text("Word") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        definition, { definition = it },
                        label = { Text("Definition") }
                    )
                    OutlinedTextField(
                        example, { example = it },
                        label = { Text("Example sentence") }
                    )
                    OutlinedButton(onClick = { languageMenu = true }) {
                        Text("Language · $language")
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
                        definition.isNotBlank() && example.isNotBlank(),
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
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancel") }
            }
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete “${item.word}”?") },
            text = { Text("This word will be removed from the deck.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteWord(item) }
                    deleting = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            }
        )
    }
}
