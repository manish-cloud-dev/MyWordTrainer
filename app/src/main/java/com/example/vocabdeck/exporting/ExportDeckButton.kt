package com.example.vocabdeck.exporting

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.nio.charset.StandardCharsets

@Composable
fun ExportDeckButton(deck: DeckEntity, dao: VocabDao) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingText by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(pendingText.toByteArray(StandardCharsets.UTF_8))
                } ?: error("Could not open the destination file.")
            }
        }
    }

    Button(onClick = {
        scope.launch {
            pendingText = VocabTextExporter.format(dao.observeWords(deck.id).first())
            val safeName = deck.name.replace(
                Regex("""[^\p{L}\p{N}._ -]"""), "_"
            )
            launcher.launch("$safeName.txt")
        }
    }) {
        Text("Export .txt")
    }
}
