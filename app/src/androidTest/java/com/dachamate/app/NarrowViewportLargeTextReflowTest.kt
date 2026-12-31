package com.dachamate.app

import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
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

        val viewport = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("The compact viewport should be approximately 320dp wide", viewport.width in 318f..322f)
        val screenshotDirectory = File(context.getExternalFilesDir(null), "a11y-reflow")
        screenshotDirectory.deleteRecursively()
        assertTrue("Screenshot evidence directory must be created", screenshotDirectory.mkdirs())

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


            val screenshot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            val file = File(screenshotDirectory, "destination_$index.png")
            FileOutputStream(file).use { output ->
                assertTrue("Screenshot must be encoded for destination $index", screenshot.compress(Bitmap.CompressFormat.PNG, 100, output))
            }
            screenshot.recycle()
            assertTrue("Screenshot evidence must exist for destination $index", file.exists() && file.length() > 0L)

            val navBounds = item.fetchSemanticsNode().boundsInRoot
            val navWidthDp = with(composeRule.density) { navBounds.width.toDp() }
            val navHeightDp = with(composeRule.density) { navBounds.height.toDp() }
            assertTrue("Navigation target $index must be at least 48dp wide; was ${navWidthDp.value}dp", navWidthDp >= 48.dp)
            assertTrue("Navigation target $index must be at least 48dp high; was ${navHeightDp.value}dp", navHeightDp >= 48.dp)

            val visibleActions = composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true)
                .fetchSemanticsNodes()
                .filter { node ->
                    val bounds = node.boundsInRoot
                    bounds.width > 0f && bounds.height > 0f &&
                        bounds.bottom > viewport.top && bounds.top < viewport.bottom
                }
            assertTrue("Destination $index must expose actionable controls", visibleActions.isNotEmpty())
            visibleActions.forEach { node ->
                val bounds = node.boundsInRoot
                assertTrue(
                    "Actionable control extends beyond the left viewport edge on destination $index: $bounds",
                    bounds.left >= viewport.left - 1f,
                )
                assertTrue(
                    "Actionable control extends beyond the right viewport edge on destination $index: $bounds",
                    bounds.right <= viewport.right + 1f,
                )
            }

        }
    }
}
