package com.example.vocabdeck.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.vocabdeck.data.DeckEntity
import com.example.vocabdeck.data.VocabDatabase
import com.example.vocabdeck.data.WordEntity
import com.example.vocabdeck.importing.ImportFilePicker
import com.example.vocabdeck.importing.ImportParseResult
import com.example.vocabdeck.importing.ImportReviewScreen
import com.example.vocabdeck.importing.VocabTextParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun VocabDeckApp() {
    val context = LocalContext.current
    val dao = remember { VocabDatabase.getInstance(context).vocabDao() }
    val scope = rememberCoroutineScope()

    var route by remember { mutableStateOf("splash") }
    var selectedDeck by remember { mutableStateOf<DeckEntity?>(null) }
    var parsed by remember { mutableStateOf<ImportParseResult?>(null) }
    var studyWords by remember { mutableStateOf<List<WordEntity>>(emptyList()) }
    var importError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(900)
        route = "library"
    }

    MaterialTheme {
        Surface {
            when (route) {
                "splash" -> SplashScreen()

                "library" -> DeckLibraryScreen(
                    dao = dao,
                    onSelectDeck = {
                        selectedDeck = it
                        route = "words"
                    },
                    onImport = {
                        importError = null
                        route = "pick"
                    }
                )

                "pick" -> Column(Modifier.padding(20.dp)) {
                    Text("Choose a UTF-8 text file")
                    ImportFilePicker(
                        onTextLoaded = {
                            parsed = VocabTextParser.parse(it)
                            route = "review"
                        },
                        onFailure = { importError = it }
                    )
                    importError?.let {
                        Text("Could not import file: $it")
                    }
                    TextButton(onClick = { route = "library" }) {
                        Text("Cancel")
                    }
                }

                "review" -> {
                    val result = parsed
                    if (result == null) {
                        Text("No import data.")
                    } else {
                        ImportReviewScreen(result) { deckName, entries ->
                            scope.launch {
                                val id = dao.insertDeck(
                                    DeckEntity(name = deckName)
                                )
                                entries.forEach { entry ->
                                    dao.insertWord(
                                        WordEntity(
                                            deckId = id,
                                            word = entry.word,
                                            definition = entry.definition,
                                            example = entry.example,
                                            language = "English"
                                        )
                                    )
                                }
                                selectedDeck = DeckEntity(id, deckName)
                                route = "words"
                            }
                        }
                    }
                }

                "words" -> selectedDeck?.let { deck ->
                    WordListScreen(
                        deck = deck,
                        dao = dao,
                        onBack = { route = "library" },
                        onStartFlashcards = {
                            scope.launch {
                                studyWords =
                                    dao.observeWords(deck.id).first()
                                route = "flashcards"
                            }
                        },
                        onStartQuiz = {
                            scope.launch {
                                studyWords =
                                    dao.observeWords(deck.id).first()
                                route = "quiz"
                            }
                        }
                    )
                } ?: Text("Select a deck from the library.")

                "flashcards" -> FlashcardScreen(
                    words = studyWords,
                    onSaveProgress = { updated ->
                        scope.launch { dao.updateWord(updated) }
                    },
                    onExit = { route = "words" }
                )

                "quiz" -> FillBlankQuizScreen(studyWords) {
                    route = "words"
                }

                else -> Text("Unknown screen")
            }
        }
    }
}
