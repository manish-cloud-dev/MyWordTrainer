ux ui guidelines


UI/UX GUIDELINES FOR FUTURE CHANGES

- Aim for a polished, calm, readable vocabulary-learning app. Prefer clear hierarchy, consistent spacing, rounded cards, restrained colors, and obvious primary actions over decorative effects.
- Reuse the existing app logo and shared theme colors. Keep text/background contrast strong, touch targets comfortable, and layouts usable on small screens and with larger font settings.
- Keep the library empty on first launch. Make empty states helpful, with a short explanation and a clear next action.
- Make each screen’s main task obvious:
  - Deck library: create/import decks; show deck names clearly; keep rename/delete secondary and confirm destructive actions.
  - Word list: make words and definitions easy to scan; make add/edit/delete clear; confirm deletion.
  - Flashcards and quizzes: emphasize the current question/card, show progress, and provide Stop/Exit controls during sessions. Do not show start/restart controls inside an active session.
  - Import review: retain malformed blocks and their original source lines for user review; never silently discard them.
- Support English, Hindi, and Marathi, including Latin and Devanagari text. Do not assume all definitions use the same script as the headword.
- TTS must request English `en-US`, Hindi `hi-IN`, and Marathi `mr-IN`. Show the requested locale clearly and explain when a suitable voice is unavailable. Use each entry’s selected language rather than a separate UI selection that can mismatch the entry.
- Preserve all existing behavior, data relationships, DAO calls, navigation callbacks, and project requirements unless I explicitly ask to change them.
- Before writing a complete replacement, inspect the supplied file and its existing signatures. If a required dependency or API is unknown, ask for the relevant file instead of guessing.
- Keep each response to 1–2 small files. Keep each code block under 200 lines and total code under 300 lines.
- After code changes, tell me to run `./gradlew assembleDebug`. If it fails, diagnose the first relevant build error before suggesting further changes.
