package com.dachamate.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs in a dedicated 320dp-wide emulator batch with Android system font scale set to 200%.
 * This checks destination reachability and visible navigation labels at a constrained viewport.
 * It is focused runtime evidence, not a substitute for rendered full-screen reflow review.
 */
@RunWith(AndroidJUnit4::class)
class NarrowViewportLargeTextReflowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun dismissLaunchOverlay() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun allSixDestinationsRemainReachableWithVisibleLabelsAtNarrowViewportAndLargeText() {
        val configuration = composeRule.activity.resources.configuration
        assertTrue(
            "The reflow batch must run at a compact viewport no wider than 320dp (was ${configuration.screenWidthDp}dp)",
            configuration.screenWidthDp <= 320,
        )
        assertTrue(
            "The reflow batch must run at 200% system font scale (was ${configuration.fontScale})",
            configuration.fontScale >= 1.95f,
        )

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val labels = listOf(
            R.string.nav_home,
            R.string.nav_garden,
            R.string.nav_calendar,
            R.string.nav_journal,
            R.string.nav_library,
            R.string.nav_settings,
        )

        labels.forEachIndexed { index, resource ->
            val expectedLabel = context.getString(resource)
            val item = composeRule.onNodeWithTag("bottom_navigation_$index")
            item.assertIsDisplayed()
            item.assertHasClickAction()
            assertTrue(
                "Navigation item $index must retain its visible localized label at 200% text scale",
                item.fetchSemanticsNode().config[SemanticsProperties.Text]
                    .any { it.text == expectedLabel },
            )
            item.performClick()
            composeRule.waitForIdle()
            item.assertIsSelected()
            item.assertIsDisplayed()
        }
    }
}
