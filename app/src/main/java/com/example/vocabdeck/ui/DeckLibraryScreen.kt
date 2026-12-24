package com.example.vocabdeck.ui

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
import kotlinx.coroutines.launch

@Composable
fun DeckLibraryScreen(
    dao: VocabDao,
    onSelectDeck: (DeckEntity) -> Unit,
    onImport: () -> Unit
) {
    val decks by dao.observeDecks().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<DeckEntity?>(null) }
    var name by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<DeckEntity?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Vocabulary decks")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                name = ""
                showCreate = true
            }) { Text("Create deck") }
            OutlinedButton(onClick = onImport) { Text("Import list") }
        }

        if (decks.isEmpty()) {
            Text(
                text = "No decks yet. Create a deck or import a list to get started.",
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn {
                items(decks, key = { it.id }) { deck ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(onClick = { onSelectDeck(deck) }) {
                            Text(deck.name)
                        }
                        TextButton(onClick = {
                            editing = deck
                            name = deck.name
                        }) { Text("Rename") }
                        TextButton(onClick = { deleting = deck }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    val target = editing
    if (showCreate || target != null) {
        AlertDialog(
            onDismissRequest = { showCreate = false; editing = null },
            title = { Text(if (target == null) "Create deck" else "Rename deck") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Deck name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        val cleanName = name.trim()
                        scope.launch {
                            if (target == null) {
                                dao.insertDeck(DeckEntity(name = cleanName))
                            } else {
                                dao.updateDeck(target.copy(name = cleanName))
                            }
                        }
                        showCreate = false
                        editing = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreate = false
                    editing = null
                }) { Text("Cancel") }
            }
        )
    }

    deleting?.let { deck ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${deck.name}?") },
            text = { Text("Its words and review progress will also be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteDeck(deck) }
                    deleting = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
