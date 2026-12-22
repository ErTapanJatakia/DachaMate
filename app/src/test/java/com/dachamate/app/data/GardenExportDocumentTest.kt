package com.dachamate.app.data

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class GardenExportDocumentTest {
    @Test
    fun writesUtf8WithoutClosingCallerStream() {
        var closed = false
        val output = object : ByteArrayOutputStream() {
            override fun close() { closed = true; super.close() }
        }
        val report = "Дача Северная\nТомат — ₹125\n"
        GardenExportDocument.write(report, output)
        assertEquals(report, output.toByteArray().toString(Charsets.UTF_8))
        assertFalse(closed)
    }

    @Test
    fun stagedSnapshotCanBeWrittenAfterTheOriginalReportIsGone() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-export-stage").toFile()
        try {
            val staged = GardenExportDocument.stage(directory, "Дача\n урожай ₹500")
            val output = ByteArrayOutputStream()
            GardenExportDocument.write(staged, output)
            assertEquals("Дача\n урожай ₹500", output.toByteArray().toString(Charsets.UTF_8))
            assertTrue(staged.isFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun stagedSnapshotDoesNotCloseDestinationStream() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-export-stream").toFile()
        try {
            val staged = GardenExportDocument.stage(directory, "report")
            var closed = false
            val output = object : ByteArrayOutputStream() {
                override fun close() { closed = true; super.close() }
            }
            GardenExportDocument.write(staged, output)
            assertFalse(closed)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun stagingRejectsAFileWherePrivateDirectoryIsRequired() {
        val parent = java.nio.file.Files.createTempDirectory("dachamate-export-not-directory").toFile()
        try {
            val blocker = java.io.File(parent, "not-a-directory")
            blocker.writeText("file")
            assertThrows(IllegalArgumentException::class.java) {
                GardenExportDocument.stage(blocker, "report")
            }
        } finally {
            parent.deleteRecursively()
        }
    }

    @Test
    fun propagatesWriteFailure() {
        val output = object : OutputStream() {
            override fun write(b: Int) { throw IOException("Document unavailable") }
        }
        assertThrows(IOException::class.java) { GardenExportDocument.write("report", output) }
    }

    @Test
    fun emptyReportProducesEmptyDocument() {
        val output = ByteArrayOutputStream()
        GardenExportDocument.write("", output)
        assertEquals(0, output.size())
    }

    @Test
    fun suggestedFileNamePreservesRussianAndIndianLanguageCharacters() {
        assertEquals(
            "DachaMate-Дача-Северная.txt",
            GardenExportDocument.suggestedFileName("Дача Северная"),
        )
        assertEquals(
            "DachaMate-मेरी-बगिया.txt",
            GardenExportDocument.suggestedFileName("मेरी बगिया"),
        )
    }

    @Test
    fun suggestedFileNameRemovesPathSeparatorsAndUnsafeCharacters() {
        assertEquals(
            "DachaMate-North-garden-report.txt",
            GardenExportDocument.suggestedFileName("../North garden\\report:*?"),
        )
    }

    @Test
    fun blankOrFullyUnsafeGardenNameUsesNeutralFallback() {
        assertEquals("DachaMate-garden.txt", GardenExportDocument.suggestedFileName("   "))
        assertEquals("DachaMate-garden.txt", GardenExportDocument.suggestedFileName("///\\\\"))
    }

    @Test
    fun suggestedFileNameIsBoundedForVeryLongGardenNames() {
        val fileName = GardenExportDocument.suggestedFileName("A".repeat(200))
        assertEquals(48 + "DachaMate-".length + ".txt".length, fileName.length)
        assertEquals("DachaMate-AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA.txt", fileName)
    }
}
