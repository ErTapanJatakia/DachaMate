package com.dachamate.app

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Automated system-bar safe-area check. CI runs this class at phone portrait,
 * phone landscape, tablet portrait and tablet landscape logical display sizes.
 * This is emulator evidence and does not replace final physical-device acceptance.
 */
@RunWith(AndroidJUnit4::class)
class SystemBarInsetsMatrixTest {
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
    fun appContentAndNavigationStayInsideSystemBarSafeArea() {
        composeRule.waitForIdle()
        val activity = composeRule.activity
        val decor = activity.window.decorView
        val insets = ViewCompat.getRootWindowInsets(decor)
            ?: throw AssertionError("Root window insets were unavailable after Activity launch")
        val density = activity.resources.displayMetrics.density
        val safeTop = insets.getInsets(
            WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout(),
        ).top / density
        val safeBottom = insets.getInsets(
            WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout(),
        ).bottom / density

        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val content = composeRule.onNodeWithTag("app_main_content")
        content.assertIsDisplayed()
        val contentBounds = content.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Main content overlaps status-bar/cutout safe area: content=$contentBounds safeTop=$safeTop",
            contentBounds.top >= root.top + safeTop - 1f,
        )
        assertTrue(
            "Main content overlaps navigation-bar/cutout safe area: content=$contentBounds safeBottom=$safeBottom root=$root",
            contentBounds.bottom <= root.bottom - safeBottom + 1f,
        )

        val selectedNavigation = composeRule.onNodeWithTag("bottom_navigation_0")
        selectedNavigation.assertIsDisplayed()
        val navigationBounds = selectedNavigation.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Selected navigation control overlaps bottom system-bar safe area: $navigationBounds",
            navigationBounds.bottom <= root.bottom - safeBottom + 1f,
        )

        val topAnchor = composeRule.onNodeWithTag("top_safe_anchor")
        topAnchor.assertIsDisplayed()
        val topBounds = topAnchor.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Top application anchor overlaps status-bar/cutout safe area: $topBounds safeTop=$safeTop",
            topBounds.top >= root.top + safeTop - 1f,
        )

        val configuration = activity.resources.configuration
        val widthDp = configuration.screenWidthDp
        val heightDp = configuration.screenHeightDp
        val profile = InstrumentationRegistry.getArguments().getString("profile")
            ?: throw AssertionError("The system-bar matrix profile argument was not supplied")
        val expected = when (profile) {
            "phone-portrait" -> Triple(Configuration.ORIENTATION_PORTRAIT, 320..400, 700..900)
            "phone-landscape" -> Triple(Configuration.ORIENTATION_LANDSCAPE, 600..700, 300..420)
            "tablet-portrait" -> Triple(Configuration.ORIENTATION_PORTRAIT, 700..900, 1100..1400)
            "tablet-landscape" -> Triple(Configuration.ORIENTATION_LANDSCAPE, 1100..1400, 700..900)
            else -> throw AssertionError("Unknown system-bar matrix profile: $profile")
        }
        assertTrue(
            "Profile $profile expected orientation ${expected.first}, got ${configuration.orientation} " +
                "at ${widthDp}x${heightDp}dp",
            configuration.orientation == expected.first,
        )
        assertTrue(
            "Profile $profile expected width ${expected.second}, got ${widthDp}x${heightDp}dp",
            widthDp in expected.second,
        )
        assertTrue(
            "Profile $profile expected height ${expected.third}, got ${widthDp}x${heightDp}dp",
            heightDp in expected.third,
        )
    }
}
