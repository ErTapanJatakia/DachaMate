package com.dachamate.app.data

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
