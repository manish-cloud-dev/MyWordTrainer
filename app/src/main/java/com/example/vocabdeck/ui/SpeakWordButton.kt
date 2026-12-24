package com.example.vocabdeck.ui

import android.speech.tts.TextToSpeech
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun SpeakWordButton(textToSpeak: String, language: String) {
    val context = LocalContext.current
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val (locale, voiceLabel) = when (language) {
        "Hindi" -> Locale.forLanguageTag("hi-IN") to "Hindi · India"
        "Marathi" -> Locale.forLanguageTag("mr-IN") to "Marathi · India"
        else -> Locale.forLanguageTag("en-US") to "English · US"
    }

    DisposableEffect(context) {
        val tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (!ready) {
                message = "Text-to-speech could not be initialized."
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
            val availability = tts.isLanguageAvailable(locale)
            if (availability < TextToSpeech.LANG_COUNTRY_AVAILABLE) {
                message =
                    "The requested $voiceLabel voice is unavailable. " +
                    "Install a compatible voice in your device's text-to-speech settings."
            } else {
                val result = tts.setLanguage(locale)
                if (result < TextToSpeech.LANG_AVAILABLE) {
                    message =
                        "The requested $voiceLabel voice is unavailable. " +
                        "Install a compatible voice in your device's text-to-speech settings."
                } else {
                    tts.speak(
                        textToSpeak,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "vocab-text"
                    )
                }
            }
        }
    }) {
        Text("Speak · $voiceLabel")
    }

    message?.let { explanation ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Audio unavailable") },
            text = { Text(explanation) },
            confirmButton = {
                TextButton(onClick = { message = null }) {
                    Text("Continue")
                }
            }
        )
    }
}
