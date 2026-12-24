package com.example.vocabdeck.ui

import android.speech.tts.TextToSpeech
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun SpeakWordButton(word: String, language: String) {
    val context = LocalContext.current
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    DisposableEffect(context) {
        val tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (status != TextToSpeech.SUCCESS) {
                message = "Text-to-speech could not be initialized on this device."
            }
        }
        engine = tts

        onDispose {
            tts.stop()
            tts.shutdown()
            engine = null
            ready = false
        }
    }

    TextButton(onClick = {
        val tts = engine
        if (!ready || tts == null) {
            message = "Text-to-speech is not ready. You can continue without audio."
        } else {
            val locale = when (language) {
                "Hindi" -> Locale.forLanguageTag("hi-IN")
                "Marathi" -> Locale.forLanguageTag("mr-IN")
                else -> Locale.forLanguageTag("en-US")
            }
            val availability = tts.isLanguageAvailable(locale)
            if (availability < TextToSpeech.LANG_AVAILABLE) {
                message = "A $language voice is unavailable. You can continue without audio."
            } else {
                tts.language = locale
                tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "vocab-word")
            }
        }
    }) {
        Text("Speak")
    }

    message?.let { explanation ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Audio unavailable") },
            text = { Text(explanation) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text("Continue") }
            }
        )
    }
}
