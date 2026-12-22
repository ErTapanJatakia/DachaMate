package com.dachamate.app.data

import java.io.OutputStream

/** Writes the report without closing the caller-owned document stream. */
object GardenExportDocument {
    fun write(report: String, output: OutputStream) {
        output.write(report.toByteArray(Charsets.UTF_8))
    }
}
