Goal
- Develop an Android vocabulary app.

Requirements
- Language: Kotlin, Jetpack Compose, Room/SQLite, Android 16 (compileSdk/targetSdk 36), JDK 17+.
- Build: Must build with `./gradlew assembleDebug` producing `app/build/outputs/apk/debug/app-debug.apk`.
- Gradle: Wrapper version 8.11.1.
- Persistence: Offline-first; store decks, words, and review scheduling locally in Room.
- Data: Empty library on first run; no bundled or default vocabulary.
- Deck Management: Create, rename, delete, and select decks.
- Word Management: Add, edit, and delete entries.
- Import/Export: Import UTF-8 .txt lists (Format: "N. word", "Definition: ...", "Example: ..."); export numbered text files. Preserve Unicode and show malformed entries for review without discarding them.
- Language Support: English, Hindi, and Marathi; support Latin and Devanagari text.
- TTS: Speak the word and its definition (when flipped) using the entry's language. Request `en-US` for English, `hi-IN` for Hindi, and `mr-IN` for Marathi. Explicitly label requested locales and explain if a voice is unavailable.
- Study Features: Flashcards with spaced-repetition scheduling and fill-in-the-blank quizzes based on example sentences.
- UI: Include a logo and splash screen; use stop/exit controls for study sessions (no start/restart controls).
- Delivery: 1–2 small files per reply, code blocks < 200 lines, total code per reply < 300 lines.

Key information
- Package: `com.example.vocabdeck`.
- Root Composable: `VocabDeckApp()` in `com.example.vocabdeck.ui`.
- Room Entities: `DeckEntity` and `WordEntity` (with `onDelete = ForeignKey.CASCADE` from decks to words).
- DAO: `VocabDao` handles observation and CRUD for decks and words.
- Database: `VocabDatabase` (singleton).
- Parser: `VocabTextParser` preserves original source lines for malformed blocks.
- UI Components:
    - Logo: Vector asset at `app/src/main/res/drawable/ic_vocab_logo.xml`.
    - Splash Screen: Compose-based `SplashScreen` with a short delay before navigation.
    - Library: `DeckLibraryScreen` with empty-library hint and blank-name prevention.
    - Word List: `WordListScreen` with language selection and blank-field prevention.
    - Flashcards: `FlashcardScreen` with flip-to-reveal, "Still learning" (10 min) and "Got it!" (exponential interval) scheduling, and progress indicator.
    - Quiz: `FillBlankQuizScreen` uses example sentences to create blanks.
    - TTS: `SpeakWordButton` requests specific locales and handles availability errors.

Decisions
- English entries request `en-US` instead of `en-IN`.
- Visual style updated for `FlashcardScreen` and `DeckLibraryScreen` based on user-provided reference images (e.g., Indigo theme, Card layouts, LinearProgressIndicator).

Status
- Core logic for data, import, and basic UI is implemented.
- Visual styles for study and library screens have been updated.
- Project has not been build-verified.

Where we left off
- Review the existing `ImportReviewScreen.kt` to confirm malformed entries are displayed clearly and valid entries can be imported after review. This has not been answered.
