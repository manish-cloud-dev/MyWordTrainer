package com.example.vocabdeck.ui

import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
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

private const val GOOGLE_TTS_ENGINE = "com.google.android.tts"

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
        var disposed = false

        val tts = TextToSpeech(
            context,
            { status ->
                if (!disposed) {
                    ready = status == TextToSpeech.SUCCESS
                    if (!ready) {
                        message =
                            "Google Speech Services could not be initialized. " +
                            "Check that it is installed and enabled."
                    }
                }
            },
            GOOGLE_TTS_ENGINE
        )

        engine = tts

        onDispose {
            disposed = true
            tts.stop()
            tts.shutdown()
            engine = null
            ready = false
        }
    }

    TextButton(
        onClick = {
            val tts = engine

            if (!ready || tts == null) {
                message = "Google Speech Services is not ready."
                return@TextButton
            }

            val offlineVoice = findOfflineVoice(tts, locale)

            if (offlineVoice == null) {
                message =
                    "No offline $voiceLabel voice is installed in Google Speech Services. " +
                    "Download that language's voice in your device's text-to-speech settings."
                return@TextButton
            }

            tts.voice = offlineVoice
            tts.speak(
                textToSpeak,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "vocab-text"
            )
        }
    ) {
        Text("Speak · $voiceLabel")
    }

    message?.let { explanation ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Offline voice unavailable") },
            text = { Text(explanation) },
            confirmButton = {
                TextButton(onClick = { message = null }) {
                    Text("OK")
                }
            }
        )
    }
}

private fun findOfflineVoice(
    tts: TextToSpeech,
    requestedLocale: Locale
): Voice? {
    val voices = tts.voices ?: return null

    val offlineMatches = voices.filter { voice ->
        voice.locale.language == requestedLocale.language &&
            !voice.isNetworkConnectionRequired
    }

    return offlineMatches.firstOrNull { voice ->
        voice.locale.country == requestedLocale.country
    } ?: offlineMatches.firstOrNull()
}
