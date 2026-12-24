package com.example.vocabdeck.importing

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.nio.charset.StandardCharsets

@Composable
fun ImportFilePicker(
    onTextLoaded: (String) -> Unit,
    onFailure: (String) -> Unit
) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult

        try {
            val text = context.contentResolver.openInputStream(uri)
                ?.bufferedReader(StandardCharsets.UTF_8)
                ?.use { it.readText() }
                ?: throw IllegalStateException("Could not open the selected file.")
            onTextLoaded(text)
        } catch (error: Exception) {
            onFailure(error.localizedMessage ?: "Could not read the selected file.")
        }
    }

    Button(onClick = { picker.launch(arrayOf("text/plain", "text/*")) }) {
        Text("Import a .txt list")
    }
}
