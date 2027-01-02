package com.dachamate.app

import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals
import com.dachamate.app.ui.CareReminderDialog

@RunWith(AndroidJUnit4::class)
class CareReminderOptionsReflowAccessibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun everyCareReminderOptionRemainsVisibleAndExposesRadioRole() {
        composeRule.activity.setContent {
            MaterialTheme {
                CareReminderDialog(onDismiss = {}, onSave = { _, _, _, _, _, _ -> })
            }
        }
        composeRule.waitForIdle()

        val dialogContent = composeRule.onNodeWithTag("care_reminder_dialog_content")
        listOf("FERTILIZE", "PRUNE", "PEST_CHECK", "HARVEST_CHECK", "CUSTOM").forEach { key ->
            val tag = "care_reminder_type_$key"
            dialogContent.performScrollToNode(hasTestTag(tag))
            composeRule.waitForIdle()
            val option = composeRule.onNodeWithTag(tag)
            option.assertIsDisplayed()
            assertEquals(
                "Care reminder option $key must retain its radio-button semantic role",
                Role.RadioButton,
                option.fetchSemanticsNode().config[SemanticsProperties.Role],
            )
        }
    }
}
