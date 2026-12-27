package com.mojdesoh.memora.data

object ImportParser {

    data class ParsedRow(
        val word: String,
        val translation: String,
        val sampleSentence: String? = null
    )

    data class ParseResult(
        val rows: List<ParsedRow>,
        val skippedLines: Int
    )

    fun parse(text: String): ParseResult {
        val rows = mutableListOf<ParsedRow>()
        var skipped = 0

        text.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            val parsed = splitLine(line)
            if (parsed != null) {
                rows.add(parsed)
            } else {
                skipped++
            }
        }

        return ParseResult(rows, skipped)
    }

    private fun splitLine(line: String): ParsedRow? {
        val delimiter = when {
            line.contains('\t') -> "\t"
            line.contains("::") -> "::"
            line.contains(',') -> ","
            line.contains(" - ") -> " - "
            else -> null
        } ?: return null

        // limit = 3 so a sample sentence containing the same delimiter (e.g. extra commas
        // in a comma-delimited file) stays intact instead of being split further.
        val parts = line.split(delimiter, limit = 3).map { it.trim().trim('"') }
        if (parts.size < 2) return null

        val word = parts[0]
        val translation = parts[1]
        val sampleSentence = parts.getOrNull(2)?.takeIf { it.isNotEmpty() }

        return if (word.isNotEmpty() && translation.isNotEmpty()) {
            ParsedRow(word, translation, sampleSentence)
        } else {
            null
        }
    }
}
