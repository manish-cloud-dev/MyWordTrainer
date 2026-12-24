I’m developing an Android vocabulary app.

Project requirements:
- Kotlin, Jetpack Compose, Room/SQLite, Android 16 (compileSdk/targetSdk 36), JDK 17+
- Gradle wrapper 8.11.1
- Must build with `./gradlew assembleDebug`; APK output: `app/build/outputs/apk/debug/app-debug.apk`
- Package: `com.example.vocabdeck`
- Root Composable: `VocabDeckApp()` in `com.example.vocabdeck.ui`
- Offline-first Room storage for decks, words, and review schedules
- First launch must have an empty library; do not bundle default vocabulary
- Decks: create, rename, delete, select
- Words: add, edit, delete
- Import/export UTF-8 `.txt` lists using `N. word`, `Definition: ...`, `Example: ...`
- Preserve Unicode and show malformed blocks with original source lines for review; do not silently discard them
- Support English, Hindi, and Marathi, including Latin and Devanagari
- TTS requested locales: English `en-US`, Hindi `hi-IN`, Marathi `mr-IN`; label the requested locale and explain when a voice is unavailable
- Flashcards: flip to reveal; “Still learning” schedules 10 minutes; “Got it!” uses an increasing interval; show progress
- Quiz: fill-in-the-blank questions based on example sentences
- Study sessions must have stop/exit controls, not start/restart controls
- Include the existing vector logo `app/src/main/res/drawable/ic_vocab_logo.xml` and Compose splash screen

Existing architecture:
- Room entities: `DeckEntity`, `WordEntity`; words cascade-delete with their deck
- DAO: `VocabDao`; database singleton: `VocabDatabase`
- Parser: `VocabTextParser`; preserve source lines for malformed blocks
- Screens include `DeckLibraryScreen`, `WordListScreen`, `FlashcardScreen`, `FillBlankQuizScreen`, `ImportReviewScreen`, and `SpeakWordButton`
- English entries intentionally request `en-US`, not `en-IN`

Current status and design:
- Core data, import, and basic UI are implemented
- Library and study screens have been visually updated; project still needs build verification
- The latest `DeckLibraryScreen.kt` replacement adds `statusBarsPadding()`, uses the existing logo, and expands the empty-library state. Build it and fix any compile errors before continuing.
- Flashcard screenshot concerns: low-contrast review buttons and TTS speaking Devanagari definitions with an English voice when entries are labeled English. Verify the entry’s selected language; improve button contrast if needed.
- A previous compile error in `FlashcardScreen.kt` was fixed by removing `import androidx.compose.foundation.layout.weight`; keep `.weight(...)` calls inside their Row/Column scopes.

When helping:
- Give accurate, actionable fixes based on the actual project code. Ask for the relevant file before writing a complete replacement if its signatures or dependencies are unknown.
- Keep each reply to 1–2 small files, each code block under 200 lines, and total code under 300 lines.
- After code changes, suggest running `./gradlew assembleDebug`; diagnose the first relevant error if it fails.
