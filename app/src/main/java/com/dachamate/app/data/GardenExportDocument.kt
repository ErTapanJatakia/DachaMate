package com.dachamate.app.data

import java.io.OutputStream

/** Writes the report without closing the caller-owned document stream. */
object GardenExportDocument {
    fun suggestedFileName(gardenName: String): String {
        val slug = gardenName.trim()
            .map { character ->
                when {
                    character.isLetterOrDigit() -> character
                    character == '-' || character == '_' -> character
                    character.isWhitespace() -> '-'
                    else -> '-'
                }
            }
            .joinToString("")
            .replace(Regex("-{2,}"), "-")
            .trim('-', '.', '_')
            .take(48)
            .trimEnd('-', '.', '_')

        return if (slug.isBlank()) "DachaMate-garden.txt" else "DachaMate-$slug.txt"
    }

    fun write(report: String, output: OutputStream) {
        output.write(report.toByteArray(Charsets.UTF_8))
    }
}
