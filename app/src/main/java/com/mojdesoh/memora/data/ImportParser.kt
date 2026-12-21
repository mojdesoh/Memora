package com.mojdesoh.memora.data

object ImportParser {

    data class ParseResult(
        val pairs: List<Pair<String, String>>,
        val skippedLines: Int
    )

    fun parse(text: String): ParseResult {
        val pairs = mutableListOf<Pair<String, String>>()
        var skipped = 0

        text.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            val parsed = splitLine(line)
            if (parsed != null) {
                pairs.add(parsed)
            } else {
                skipped++
            }
        }

        return ParseResult(pairs, skipped)
    }

    private fun splitLine(line: String): Pair<String, String>? {
        val delimiter = when {
            line.contains('\t') -> "\t"
            line.contains("::") -> "::"
            line.contains(',') -> ","
            line.contains(" - ") -> " - "
            else -> null
        } ?: return null

        val index = line.indexOf(delimiter)
        val word = line.substring(0, index).trim().trim('"')
        val translation = line.substring(index + delimiter.length).trim().trim('"')

        return if (word.isNotEmpty() && translation.isNotEmpty()) word to translation else null
    }
}
