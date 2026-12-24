package com.example.vocabdeck.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.R
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import kotlinx.coroutines.launch

private val LibraryIndigo = Color(0xFF202B7A)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_vocab_logo),
                contentDescription = "Vocabulary app logo",
                modifier = Modifier.size(36.dp)
            )
            Text(
                "Word Study",
                color = LibraryIndigo,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            "Select a study deck",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Button(
            onClick = onImport,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = LibraryIndigo)
        ) {
            Text("Import a vocabulary list")
        }

        OutlinedButton(
            onClick = {
                name = ""
                showCreate = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            Text("Create a deck")
        }

        if (decks.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0EFF8)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_vocab_logo),
                        contentDescription = null,
                        modifier = Modifier.size(76.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Your library is empty",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Create a deck or import a vocabulary list to get started.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(decks, key = { it.id }) { deck ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Button(
                                onClick = { onSelectDeck(deck) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LibraryIndigo
                                )
                            ) {
                                Text(deck.name)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(onClick = {
                                    editing = deck
                                    name = deck.name
                                }) {
                                    Text("Rename")
                                }
                                TextButton(onClick = { deleting = deck }) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val target = editing
    if (showCreate || target != null) {
        AlertDialog(
            onDismissRequest = {
                showCreate = false
                editing = null
            },
            title = {
                Text(if (target == null) "Create deck" else "Rename deck")
            },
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
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreate = false
                    editing = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    deleting?.let { deck ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${deck.name}?") },
            text = {
                Text("Its words and review progress will also be deleted.")
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteDeck(deck) }
                    deleting = null
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
