package com.dachamate.app.data

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GardenExportDocumentInstrumentationTest {
    @Test
    fun stagedExportSurvivesCacheEviction() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.noBackupFilesDir, "pending-garden-exports-test")
        directory.deleteRecursively()
        val cacheProbe = File(context.cacheDir, "garden-export-cache-eviction-probe")
        try {
            val staged = GardenExportDocument.stage(directory, "private export snapshot")
            cacheProbe.writeText("cache-only")
            assertTrue(staged.isFile)
            assertTrue(cacheProbe.isFile)

            // Simulate the OS clearing a cache entry while the document provider is open.
            assertTrue(cacheProbe.delete())

            assertFalse(cacheProbe.exists())
            assertTrue("Private staged export must survive cache eviction", staged.isFile)
            assertTrue(GardenExportDocument.isStagedFile(directory, staged))
        } finally {
            directory.deleteRecursively()
            cacheProbe.delete()
        }
    }
}
