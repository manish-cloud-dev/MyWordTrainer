package com.example.vocabdeck.importing

data class ParsedEntry(
    val number: Int,
    val word: String,
    val definition: String,
    val example: String
)

data class ImportError(
    val entryNumber: Int?,
    val message: String,
    val source: String
)

data class ImportParseResult(
    val entries: List<ParsedEntry>,
    val errors: List<ImportError>
)

object VocabTextParser {
    private val header = Regex("""^\s*(\d+)\.\s+(.+?)\s*$""")
    private val definitionLabel = Regex("""^\s*(?:Definition|परिभाषा):\s*(.*)$""")
    private val exampleLabel = Regex("""^\s*(?:Example|उदाहरण):\s*(.*)$""")


    fun parse(text: String): ImportParseResult {
        val entries = mutableListOf<ParsedEntry>()
        val errors = mutableListOf<ImportError>()
        val blocks = mutableListOf<Pair<Int?, MutableList<String>>>()
        var currentNumber: Int? = null
        var currentLines = mutableListOf<String>()

        fun saveBlock() {
            if (currentLines.isNotEmpty()) {
                blocks += currentNumber to currentLines
            }
        }

        text.lineSequence().forEach { line ->
            val match = header.matchEntire(line)
            if (match != null) {
                saveBlock()
                currentNumber = match.groupValues[1].toIntOrNull()
                currentLines = mutableListOf(line)
            } else {
                if (currentLines.isEmpty()) currentNumber = null
                currentLines += line
            }
        }
        saveBlock()

        for ((number, lines) in blocks) {
            val first = lines.firstOrNull().orEmpty()
            val headerMatch = header.matchEntire(first)
            if (headerMatch == null) {
                if (lines.any { it.isNotBlank() }) {
                    errors += ImportError(number, "Text appears outside an entry.", lines.joinToString("\n"))
                }
                continue
            }

            val word = headerMatch.groupValues[2].trim()
            var definition: String? = null
            var example: String? = null
            var malformed: String? = null

            for (line in lines.drop(1)) {
                if (line.isBlank()) continue
                val def = definitionLabel.matchEntire(line)
                val ex = exampleLabel.matchEntire(line)

                when {
                    def != null && definition == null -> definition = def.groupValues[1].trim()
                    def != null -> malformed = "Duplicate Definition: line."
                    ex != null && example == null -> example = ex.groupValues[1].trim()
                    ex != null -> malformed = "Duplicate Example: line."
                    else -> malformed = "Unexpected line; expected Definition: or Example:."
                }
            }

            when {
                word.isBlank() -> malformed = "Entry word is empty."
                definition == null -> malformed = "Missing Definition: line."
                example == null -> malformed = "Missing Example: line."
                definition.isNullOrBlank() -> malformed = "Definition is empty."
                example.isNullOrBlank() -> malformed = "Example is empty."
            }

            if (malformed != null) {
                errors += ImportError(number, malformed, lines.joinToString("\n"))
            } else {
                entries += ParsedEntry(
                    number = number ?: 0,
                    word = word,
                    definition = definition!!,
                    example = example!!
                )
            }
        }

        if (blocks.isEmpty() && text.isNotBlank()) {
            errors += ImportError(null, "No numbered entries were found.", text)
        }
        return ImportParseResult(entries, errors)
    }
}
