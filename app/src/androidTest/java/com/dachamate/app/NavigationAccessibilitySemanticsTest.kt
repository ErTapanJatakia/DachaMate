package com.dachamate.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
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
        val context = composeRule.activity
        val homeLabel = context.getString(R.string.nav_home)
        val gardenLabel = context.getString(R.string.nav_garden)
        val calendarLabel = context.getString(R.string.nav_calendar)

        // Home is the app's initial destination (index 0).
        composeRule.onNodeWithText(homeLabel).assertIsSelected()

        composeRule.onNodeWithText(gardenLabel).performClick()
        composeRule.onNodeWithText(gardenLabel).assertIsSelected()
        composeRule.onNodeWithText(homeLabel).assertIsNotSelected()

        composeRule.onNodeWithText(calendarLabel).performClick()
        composeRule.onNodeWithText(calendarLabel).assertIsSelected()
        composeRule.onNodeWithText(gardenLabel).assertIsNotSelected()
    }
}
