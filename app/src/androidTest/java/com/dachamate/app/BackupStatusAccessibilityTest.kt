package com.dachamate.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.dachamate.app.ui.BackupStatusMessage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class BackupStatusAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun backupExportAndRestoreStatusUsesPoliteLiveRegionSemantics() {
        composeRule.setContent {
            MaterialTheme {
                BackupStatusMessage("Backup created successfully")
            }
        }

        val status = composeRule.onNodeWithTag("backup_status_message")
        status.assertIsDisplayed()
        assertEquals(
            "Backup/export/restore result must be announced politely without stealing focus",
            LiveRegionMode.Polite,
            status.fetchSemanticsNode().config[SemanticsProperties.LiveRegion],
        )
    }
}
