package com.dachamate.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationAccessibilitySemanticsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationItemsExposeVisibleLocalisedLabels() {
        val context = composeRule.activity
        val navigationLabels = listOf(
            R.string.nav_home,
            R.string.nav_garden,
            R.string.nav_calendar,
            R.string.nav_journal,
            R.string.nav_library,
            R.string.nav_settings,
        )

        navigationLabels.forEach { labelResource ->
            composeRule.onNodeWithText(context.getString(labelResource))
                .assertIsDisplayed()
        }
    }

    @Test
    fun bottomNavigationSupportsSemanticActivationAndSelectedState() {
        // Stable test tags identify the actual navigation items, independently of screen content.
        fun tab(index: Int) = composeRule.onNodeWithTag("bottom_navigation_$index")

        // Home is the app's initial destination (index 0).
        tab(0).assertIsSelected()

        tab(1).performClick()
        tab(1).assertIsSelected()
        tab(0).assertIsNotSelected()

        tab(2).performClick()
        tab(2).assertIsSelected()
        tab(1).assertIsNotSelected()
    }
    @Test
    fun bottomNavigationTargetsMeetFortyEightDpMinimum() {
        val density = composeRule.density
        repeat(6) { index ->
            val bounds = composeRule.onNodeWithTag("bottom_navigation_$index")
                .fetchSemanticsNode()
                .boundsInRoot
            val widthDp = with(density) { bounds.width.toDp() }
            val heightDp = with(density) { bounds.height.toDp() }
            assertTrue("Navigation target $index width must be at least 48dp; was $widthDp", widthDp >= 48.dp)
            assertTrue("Navigation target $index height must be at least 48dp; was $heightDp", heightDp >= 48.dp)
        }
    }

}
