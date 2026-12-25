package com.dachamate.app.data

import java.io.File
import java.io.OutputStream

/** Prepares a private snapshot and writes UTF-8 without closing caller-owned streams. */
object GardenExportDocument {
    fun suggestedFileName(gardenName: String): String {
        val slug = gardenName.trim()
            .map { character ->
                when {
                    character.isLetterOrDigit() ||
                        Character.getType(character) == Character.NON_SPACING_MARK.toInt() ||
                        Character.getType(character) == Character.COMBINING_SPACING_MARK.toInt() ||
                        Character.getType(character) == Character.ENCLOSING_MARK.toInt() -> character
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

    fun stage(directory: File, report: String): File {
        require(directory.exists() || directory.mkdirs()) { "Unable to prepare private export storage" }
        require(directory.isDirectory) { "Private export storage is not a directory" }
        val staged = File.createTempFile("dachamate-export-", ".txt", directory)
        return try {
            staged.writeBytes(report.toByteArray(Charsets.UTF_8))
            staged
        } catch (failure: Exception) {
            staged.delete()
            throw failure
        }
    }

    /** Accept only a staged export that remains inside the dedicated private directory. */
    fun isStagedFile(directory: File, candidate: File): Boolean =
        runCatching {
            val canonicalDirectory = directory.canonicalFile
            val canonicalCandidate = candidate.canonicalFile
            canonicalCandidate.parentFile == canonicalDirectory &&
                canonicalCandidate.name.startsWith("dachamate-export-") &&
                canonicalCandidate.name.endsWith(".txt") &&
                canonicalCandidate.isFile
        }.getOrDefault(false)

    /** Remove abandoned private exports only after a conservative retention period. */
    fun pruneStale(directory: File, nowEpochMillis: Long = System.currentTimeMillis(), retentionMillis: Long = 7L * 24L * 60L * 60L * 1000L) {
        if (!directory.isDirectory) return
        val cutoff = nowEpochMillis - retentionMillis
        directory.listFiles()?.forEach { file ->
            if (
                file.isFile &&
                file.name.startsWith("dachamate-export-") &&
                file.name.endsWith(".txt") &&
                file.lastModified() < cutoff
            ) {
                file.delete()
            }
        }
    }

    fun write(report: String, output: OutputStream) {
        output.write(report.toByteArray(Charsets.UTF_8))
    }

    /** Streams a staged snapshot and leaves the destination stream owned by its caller. */
    fun write(stagedReport: File, output: OutputStream) {
        require(stagedReport.isFile) { "Staged garden export is unavailable" }
        stagedReport.inputStream().use { input -> input.copyTo(output) }
    }
}
