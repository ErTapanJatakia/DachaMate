package com.dachamate.app

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaunchOverlayAccessibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchOverlayExposesNamedTapTargetAndCanBeDismissedImmediately() {
        val overlay = composeRule.onNodeWithTag("launch_overlay")
        overlay.assertIsDisplayed().assertHasClickAction()

        val role = overlay.fetchSemanticsNode().config[SemanticsProperties.Role]
        assertEquals(Role.Button, role)

        // The five-second timer is a convenience, never a gate: one activation continues immediately.
        overlay.performClick()
        assertTrue(composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("bottom_navigation_0").assertIsDisplayed()
    }
    @Test
    fun launchOverlayAutomaticallyContinuesAfterFiveSeconds() {
        composeRule.onNodeWithTag("launch_overlay").assertIsDisplayed()

        // The overlay countdown uses kotlinx.coroutines.delay, which is driven by
        // the Compose test frame clock in instrumentation. Advance that clock rather
        // than waiting on wall time (waitUntil alone does not advance Compose time).
        composeRule.mainClock.advanceTimeBy(5_500)
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("bottom_navigation_0").assertIsDisplayed()
    }

}
