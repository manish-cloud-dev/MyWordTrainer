package com.example.vocabdeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EmptyLibraryScreen(
                        onImport = { /* Connected in a later installment. */ },
                        onCreateDeck = { /* Connected in a later installment. */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryScreen(
    onImport: () -> Unit,
    onCreateDeck: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Your vocabulary library is empty")
        Text(
            "Import your own list or create a deck to get started.",
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )
        Button(onClick = onImport) {
            Text("Import a .txt list")
        }
        Button(
            onClick = onCreateDeck,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Create a deck")
        }
    }
}
