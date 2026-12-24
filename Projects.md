Continue my Android vocabulary app project from the code already provided in this conversation. Use Kotlin, Jetpack Compose, Room/SQLite, Android 16 (compileSdk/targetSdk 36), and JDK 17+. The project should build with ./gradlew assembleDebug and produce app/build/outputs/apk/debug/app-debug.apk.

Important response rules:
- Provide only 1–2 small files per reply, then stop and say: “Reply ‘Next’ for the remaining files.”
- Keep each code block under 200 lines and total code per reply under 300 lines.
- When replacing a file, say clearly which existing file to replace.
- Don’t claim the project has been built or tested unless it actually has.
- Continue from the files and decisions already shared here; avoid duplicating files unnecessarily.

App requirements:
- Offline-first; store decks, words, and review scheduling locally in Room.
- No bundled, default, or generated vocabulary. The first-run library must be empty.
- Users can create, rename, delete, and select decks; import UTF-8 .txt lists; add/edit/delete entries; and export numbered text files.
- Import entries use “N. word”, “Definition: …”, and “Example: …”. Preserve Unicode and show malformed entries without silently discarding them. Let users import valid entries after reviewing errors.
- Each entry has an English, Hindi, or Marathi language setting. Support Latin and Devanagari text. TTS should speak the word and, when a flashcard is flipped, its definition, using the entry’s selected language. Explain when a voice is unavailable.
- Include flashcards, spaced-repetition scheduling, and fill-in-the-blank quizzes based on example sentences.
- Include a suitable logo and splash screen.
- The user clarified that start/restart controls are not needed; keep stop/exit controls for study sessions.

Current implementation already supplied in this conversation includes root Gradle files, app Gradle setup, manifest/theme, Room entities/DAO/database, text parser and import review, deck and word screens, export, TTS, flashcard and quiz screens, and initial app navigation. Imported entries currently default to English and can be edited afterward. The Gradle wrapper properties were provided, but the wrapper script/JAR still need generation with `gradle wrapper --gradle-version 8.11.1` if absent. The project has not been build-verified.

First inspect for compile/runtime issues and finish the splash/logo and remaining requirements incrementally.
