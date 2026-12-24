package com.example.vocabdeck.importing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ImportReviewScreen(
    result: ImportParseResult,
    onImportSelected: (List<ParsedEntry>) -> Unit
) {
    val selected = remember(result) {
        mutableStateListOf<Boolean>().apply {
            repeat(result.entries.size) { add(true) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Import review", style = MaterialTheme.typography.headlineSmall)
        Text("${result.entries.size} valid entries · ${result.errors.size} errors")

        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(result.entries) { index, entry ->
                Row {
                    Checkbox(
                        checked = selected[index],
                        onCheckedChange = { selected[index] = it }
                    )
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text("${entry.number}. ${entry.word}")
                        Text("Definition: ${entry.definition}")
                        Text("Example: ${entry.example}")
                    }
                }
            }

            itemsIndexed(result.errors) { index, error ->
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        "Error ${index + 1}" +
                            (error.entryNumber?.let { " (entry $it)" } ?: ""),
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(error.message)
                    Text(error.source, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Button(
            enabled = selected.any { it },
            onClick = {
                onImportSelected(
                    result.entries.filterIndexed { index, _ -> selected[index] }
                )
            }
        ) {
            Text("Import selected valid entries")
        }
    }
}
