package com.example.vocabdeck.importing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ImportReviewScreen(
    result: ImportParseResult,
    onImportSelected: (String, List<ParsedEntry>) -> Unit
) {
    val selected = remember(result) {
        mutableStateListOf<Boolean>().apply {
            repeat(result.entries.size) { add(true) }
        }
    }
    var deckName by remember(result) {
        mutableStateOf("")
    }

    val selectedCount = selected.count { it }
    val errorLabel = if (result.errors.size == 1) "error" else "errors"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Import review",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            "${result.entries.size} valid entries · " +
                "${result.errors.size} $errorLabel"
        )

        OutlinedTextField(
            value = deckName,
            onValueChange = { deckName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Deck name") },
            placeholder = { Text("For example, My vocabulary") },
            singleLine = true
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(result.entries) { index, entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = selected[index],
                        onCheckedChange = { selected[index] = it }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            "${entry.number}. ${entry.word}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("Definition: ${entry.definition}")
                        Text("Example: ${entry.example}")
                    }
                }
            }

            itemsIndexed(result.errors) { index, error ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Error ${index + 1}" +
                            (error.entryNumber?.let { " (entry $it)" } ?: ""),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(error.message)
                    Text(
                        error.source,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Button(
            enabled = deckName.isNotBlank() && selectedCount > 0,
            onClick = {
                val entriesToImport = result.entries.filterIndexed { index, _ ->
                    selected[index]
                }
                onImportSelected(deckName.trim(), entriesToImport)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Import $selectedCount selected entries")
        }
    }
}
