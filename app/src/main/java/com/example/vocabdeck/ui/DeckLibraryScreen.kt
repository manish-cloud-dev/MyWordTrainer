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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.R
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import kotlinx.coroutines.launch

private val LibraryIndigo = Color(0xFF303F8F)
private val LibraryBackground = Color(0xFFF7F7FC)
private val LibraryMuted = Color(0xFF62677A)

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
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_vocab_logo),
                    contentDescription = "Vocabulary app logo",
                    modifier = Modifier.padding(8.dp).size(40.dp)
                )
            }
            Column {
                Text(
                    "Word Study",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = LibraryIndigo
                )
                Text(
                    "Build your vocabulary, one session at a time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LibraryMuted
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "My decks",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (decks.isEmpty()) "Create a deck or import a list to get started."
            else "Choose a deck to open and study.",
            style = MaterialTheme.typography.bodyMedium,
            color = LibraryMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    name = ""
                    showCreate = true
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LibraryIndigo)
            ) {
                Text("Create deck")
            }
            OutlinedButton(
                onClick = onImport,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Import list")
            }
        }

        Spacer(Modifier.height(20.dp))

        if (decks.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = LibraryBackground)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_vocab_logo),
                        contentDescription = null,
                        modifier = Modifier.size(88.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Start your first deck",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Keep new words together and review them whenever you have a few minutes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LibraryMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            name = ""
                            showCreate = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LibraryIndigo)
                    ) {
                        Text("Create your first deck")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(decks, key = { it.id }) { deck ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                deck.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onSelectDeck(deck) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LibraryIndigo
                                )
                            ) {
                                Text("Open deck")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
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
        }
    }

    val target = editing
    if (showCreate || target != null) {
        AlertDialog(
            onDismissRequest = {
                showCreate = false
                editing = null
            },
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
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            }
        )
    }
}
