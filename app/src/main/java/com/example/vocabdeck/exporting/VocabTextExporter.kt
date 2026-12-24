package com.example.vocabdeck.exporting

import com.example.vocabdeck.data.WordEntity

object VocabTextExporter {
    fun format(words: List<WordEntity>): String =
        words.mapIndexed { index, entry ->
            "${index + 1}. ${entry.word}\n" +
                "   Definition: ${entry.definition}\n" +
                "   Example: ${entry.example}"
        }.joinToString("\n\n")
}
