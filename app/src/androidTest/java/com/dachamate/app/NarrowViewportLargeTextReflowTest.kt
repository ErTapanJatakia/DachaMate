package com.dachamate.app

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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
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
    fun allSixDestinationsRemainReachableWithAccessibleLabelsAtNarrowViewportAndLargeText() {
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

        // A compact 320dp viewport must never retain a width-consuming navigation rail.
        // Assert both the navigation pattern and the content width, not just item reachability.
        assertTrue(
            "A compact 320dp viewport must not display the persistent navigation rail",
            composeRule.onAllNodesWithTag("navigation_rail").fetchSemanticsNodes().isEmpty(),
        )
        composeRule.onNodeWithTag("bottom_navigation_bar").assertIsDisplayed()
        val mainContentBounds = composeRule.onNodeWithTag("app_main_content")
            .fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Main content must receive the full compact viewport width without a persistent rail: $mainContentBounds; viewport=$viewport",
            mainContentBounds.width >= viewport.width - 2f,
        )
        labels.forEachIndexed { index, resource ->
            val expectedLabel = context.getString(resource)
            val item = composeRule.onNodeWithTag("bottom_navigation_$index")
            item.assertIsDisplayed()
            item.assertHasClickAction()
            assertTrue(
                "Navigation item $index must expose its complete localized accessible name",
                item.fetchSemanticsNode().config[SemanticsProperties.ContentDescription] == listOf(expectedLabel),
            )
            val itemBounds = item.fetchSemanticsNode().boundsInRoot
            assertTrue("Navigation item $index must fit fully inside the viewport", itemBounds.left >= viewport.left - 1f && itemBounds.right <= viewport.right + 1f)
            item.performClick()
            composeRule.waitForIdle()
            item.assertIsSelected()
            item.assertIsDisplayed()
            val selectedTitle = composeRule.onNodeWithTag("selected_destination_title")
            selectedTitle.assertIsDisplayed()
            assertTrue(
                "The selected destination name must remain fully visible in the flexible header",
                selectedTitle.fetchSemanticsNode().config[SemanticsProperties.Text].any { it.text == expectedLabel },
            )
            val titleBounds = selectedTitle.fetchSemanticsNode().boundsInRoot
            assertTrue(
                "The selected destination name must fit inside the available header width",
                titleBounds.left >= viewport.left - 1f && titleBounds.right <= viewport.right + 1f,
            )

            if (index == 1) {
                val gardenActions = composeRule.onNodeWithTag("garden_view_mode_row")
                gardenActions.assertIsDisplayed()
                val addZone = composeRule.onNodeWithText(context.getString(R.string.garden_add_zone))
                // FlowRow may place the action on a later line; vertical scrolling is expected,
                // while horizontal scrolling must not be required to expose the full control.
                addZone.performScrollTo()
                composeRule.waitForIdle()
                addZone.assertIsDisplayed()
                addZone.assertHasClickAction()
                val rowBounds = gardenActions.fetchSemanticsNode().boundsInRoot
                val actionBounds = addZone.fetchSemanticsNode().boundsInRoot
                assertTrue(
                    "The Add zone action must be fully reachable inside the wrapping garden action row",
                    actionBounds.left >= rowBounds.left - 1f &&
                        actionBounds.right <= rowBounds.right + 1f &&
                        actionBounds.width > 0f,
                )
                // Verify every action in the Garden mode row, not only its trailing button.
                assertActionableControlsFitWithinRow("garden_view_mode_row", minimumCount = 3)
            }

            if (index == 2) {
                val calendarFilters = composeRule.onNodeWithTag("calendar_horizon_filters")
                // The planning horizon follows the calendar heading and may be below the
                // initial 320dp / 200% viewport. Vertical scrolling is acceptable; the
                // filter row itself must wrap within the available width.
                calendarFilters.performScrollTo()
                composeRule.waitForIdle()
                calendarFilters.assertIsDisplayed()
                val calendarBounds = calendarFilters.fetchSemanticsNode().boundsInRoot
                assertTrue(
                    "Calendar planning-horizon filters must remain within the narrow viewport",
                    calendarBounds.left >= viewport.left - 1f &&
                        calendarBounds.right <= viewport.right + 1f &&
                        calendarBounds.width > 0f,
                )
                // Validate the four interactive horizon choices by their semantics and
                // geometry rather than hard-coded display strings: the activity may apply
                // an app-specific locale that differs from the instrumentation context.
                val horizonOptions = composeRule.onAllNodes(
                    hasClickAction(),
                    useUnmergedTree = true,
                ).fetchSemanticsNodes().filter { node ->
                    val bounds = node.boundsInRoot
                    bounds.width > 0f && bounds.height > 0f &&
                        bounds.left >= calendarBounds.left - 1f &&
                        bounds.right <= calendarBounds.right + 1f &&
                        bounds.bottom > calendarBounds.top &&
                        bounds.top < calendarBounds.bottom
                }
                assertTrue(
                    "All four planning-horizon options must remain actionable within the filter row (found ${horizonOptions.size})",
                    horizonOptions.size == 4,
                )
                horizonOptions.forEach { option ->
                    val bounds = option.boundsInRoot
                    assertTrue(
                        "A planning-horizon option must fit within its filter row",
                        bounds.left >= calendarBounds.left - 1f &&
                            bounds.right <= calendarBounds.right + 1f &&
                            bounds.width > 0f,
                    )
                }
            }

            if (index == 4) {
                val libraryCategories = composeRule.onNodeWithTag("library_category_filters")
                // The category row can sit below the initial viewport at 200% text scale.
                // Scroll vertically to it before checking the row and its children.
                libraryCategories.performScrollTo()
                composeRule.waitForIdle()
                libraryCategories.assertIsDisplayed()
                val libraryBounds = libraryCategories.fetchSemanticsNode().boundsInRoot
                assertTrue(
                    "Library category filters must remain within the narrow viewport",
                    libraryBounds.left >= viewport.left - 1f &&
                        libraryBounds.right <= viewport.right + 1f,
                )
                // App locale can differ from the instrumentation context locale.
                // Validate all library category controls semantically and geometrically.
                val libraryCategoryKeys = listOf(
                    "GUIDE", "SEEDS", "PROTECTION", "SEASONAL", "SOIL", "HARVEST",
                    "DACHA", "ROTATION", "GREENHOUSE", "IRRIGATION", "ANALYTICS",
                )
                libraryCategoryKeys.forEach { key ->
                    val option = composeRule.onNodeWithTag("library_category_$key")
                    option.assertIsDisplayed()
                    option.assertHasClickAction()
                    val bounds = option.fetchSemanticsNode().boundsInRoot
                    assertTrue(
                        "Library category $key must remain wholly inside the wrapping filter row: $bounds; row=$libraryBounds",
                        bounds.width > 0f && bounds.height > 0f &&
                            bounds.left >= libraryBounds.left - 1f &&
                            bounds.right <= libraryBounds.right + 1f &&
                            bounds.top >= libraryBounds.top - 1f &&
                            bounds.bottom <= libraryBounds.bottom + 1f,
                    )
                }
                val regionFilters = composeRule.onNodeWithTag("planting_region_filters")
                // The region selector follows the guide search field and may be below the
                // initial viewport at 200% text scale. Bring it into view vertically; the
                // FlowRow must not require horizontal scrolling to expose its controls.
                regionFilters.performScrollTo()
                composeRule.waitForIdle()
                regionFilters.assertIsDisplayed()
                val regionBounds = regionFilters.fetchSemanticsNode().boundsInRoot
                assertTrue(
                    "Planting-region filters must remain within the narrow viewport",
                    regionBounds.left >= viewport.left - 1f &&
                        regionBounds.right <= viewport.right + 1f,
                )

                // Open the Dacha knowledge section and verify all eight section filters wrap
                // within the available width instead of requiring horizontal scrolling.
                val dachaCategory = composeRule.onNodeWithTag("library_category_DACHA")
                dachaCategory.performScrollTo()
                dachaCategory.performClick()
                composeRule.waitForIdle()
                assertActionableControlsFitWithinRow("dacha_section_filters", minimumCount = 8)
            }

            if (index == 5) {
                val settingsTitle = context.getString(R.string.settings_title)
                composeRule.waitUntil(5_000) {
                    composeRule.onAllNodesWithText(settingsTitle).fetchSemanticsNodes().isNotEmpty()
                }
                val visibleSettingsTitle = composeRule.onAllNodesWithText(settingsTitle)
                    .fetchSemanticsNodes()
                    .any { node ->
                        val bounds = node.boundsInRoot
                        bounds.width > 0f && bounds.height > 0f &&
                            bounds.top >= viewport.top && bounds.bottom <= viewport.bottom
                    }
                assertTrue(
                    "The Settings heading must be visibly rendered within the viewport",
                    visibleSettingsTitle,
                )
                val themeModeRow = composeRule.onNodeWithTag("settings_theme_mode_row")
                themeModeRow.performScrollTo()
                composeRule.waitForIdle()
                themeModeRow.assertIsDisplayed()
                val themeModeBounds = themeModeRow.fetchSemanticsNode().boundsInRoot
                assertTrue(
                    "Theme mode choices must remain within the narrow viewport",
                    themeModeBounds.left >= viewport.left - 1f && themeModeBounds.right <= viewport.right + 1f,
                )
                listOf("settings_theme_mode_system", "settings_theme_mode_light", "settings_theme_mode_dark").forEach { tag ->
                    val choice = composeRule.onNodeWithTag(tag)
                    choice.assertIsDisplayed()
                    choice.assertHasClickAction()
                    val bounds = choice.fetchSemanticsNode().boundsInRoot
                    assertTrue(
                        "Theme mode choice $tag must be fully visible without horizontal scrolling",
                        bounds.width > 0f && bounds.height > 0f &&
                            bounds.left >= themeModeBounds.left - 1f && bounds.right <= themeModeBounds.right + 1f &&
                            bounds.top >= themeModeBounds.top - 1f && bounds.bottom <= themeModeBounds.bottom + 1f,
                    )
                }
            }

            // Reset the shared vertical content scroll before capturing each destination.
            // Earlier destination-specific assertions may scroll to controls lower on the
            // page (for example Add zone or Library filters); screenshots should consistently
            // document the initial top-of-screen layout rather than inherit that test scroll.
            composeRule.onNodeWithTag("garden_selector_row").performScrollTo()
            composeRule.waitForIdle()

            // Drain the shell command output pipe so the screenshot process has completed
            // before the test advances and the artifact collector can package the images.
            val screenshotCommand = InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand("screencap -p /sdcard/Download/dachamate-a11y-reflow/destination_$index.png")
            android.os.ParcelFileDescriptor.AutoCloseInputStream(screenshotCommand).use { stream ->
                val buffer = ByteArray(4096)
                while (stream.read(buffer) != -1) {
                    // Read to EOF to wait for screencap completion.
                }
            }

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
                        bounds.bottom > viewport.top && bounds.top < viewport.bottom &&
                        bounds.right > viewport.left && bounds.left < viewport.right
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

        // The global garden selector is a wrapping row shared by every destination.
        // Verify its trailing Manage action wraps and remains fully reachable at the compact width.
        composeRule.onNodeWithTag("bottom_navigation_0").performClick()
        composeRule.waitForIdle()
        val gardenSelector = composeRule.onNodeWithTag("garden_selector_row")
        // Returning from Settings can retain the shared vertical scroll position.
        // Bring the selector into view vertically before checking its wrapped action.
        gardenSelector.performScrollTo()
        composeRule.waitForIdle()
        gardenSelector.assertIsDisplayed()
        val manageGardens = composeRule.onNodeWithText(context.getString(R.string.manage_gardens))
        // Bring its trailing action into the vertical viewport; no horizontal scrolling is needed.
        manageGardens.performScrollTo()
        composeRule.waitForIdle()
        manageGardens.assertIsDisplayed()
        manageGardens.assertHasClickAction()
        val selectorBounds = gardenSelector.fetchSemanticsNode().boundsInRoot
        val manageBounds = manageGardens.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "The Manage gardens action must be fully reachable inside the wrapping global selector",
            manageBounds.left >= selectorBounds.left - 1f &&
                manageBounds.right <= selectorBounds.right + 1f &&
                manageBounds.width > 0f,
        )
        assertActionableControlsFitWithinRow("garden_selector_row", minimumCount = 2)
    }


    @Test
    fun addPlantDialogLowerFieldsRemainReachableAtNarrowViewportAndLargeText() {
        val configuration = composeRule.activity.resources.configuration
        assertTrue(
            "The dialog reflow test must run at a compact viewport no wider than 320dp (was ${configuration.screenWidthDp}dp)",
            configuration.screenWidthDp <= 320,
        )
        assertTrue(
            "The dialog reflow test must run at 200% system font scale (was ${configuration.fontScale})",
            configuration.fontScale >= 1.95f,
        )

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithText(context.getString(R.string.add_plant))
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        val finalPositionField = composeRule.onNodeWithTag("add_plant_position_y")
        finalPositionField.performScrollTo()
        composeRule.waitForIdle()
        finalPositionField.assertIsDisplayed()

        // A Compose dialog owns a separate semantics root. Measure against the dialog's
        // constrained scroll viewport rather than the activity root.
        val viewport = composeRule.onNodeWithTag("add_plant_dialog_content")
            .fetchSemanticsNode().boundsInRoot
        val fieldBounds = finalPositionField.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "The final Add Plant field must be wholly visible after vertical scrolling: $fieldBounds; viewport=$viewport",
            fieldBounds.width > 0f &&
                fieldBounds.height > 0f &&
                fieldBounds.left >= viewport.left - 1f &&
                fieldBounds.right <= viewport.right + 1f &&
                fieldBounds.top >= viewport.top - 1f &&
                fieldBounds.bottom <= viewport.bottom + 1f,
        )

        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        composeRule.waitForIdle()
    }

    /**
     * Checks the geometry of every clickable semantic node intersecting a tagged wrapping row.
     * Intersecting nodes are included deliberately so a partially clipped control fails rather
     * than disappearing from the candidate set. This is focused 320dp / 200% runtime evidence.
     */
    private fun assertActionableControlsFitWithinRow(tag: String, minimumCount: Int) {
        val row = composeRule.onNodeWithTag(tag)
        row.performScrollTo()
        composeRule.waitForIdle()
        row.assertIsDisplayed()
        val rowBounds = row.fetchSemanticsNode().boundsInRoot
        val intersectingActions = composeRule.onAllNodes(
            hasClickAction(),
            useUnmergedTree = true,
        ).fetchSemanticsNodes().filter { node ->
            val bounds = node.boundsInRoot
            bounds.width > 0f && bounds.height > 0f &&
                bounds.right > rowBounds.left && bounds.left < rowBounds.right &&
                bounds.bottom > rowBounds.top && bounds.top < rowBounds.bottom
        }
        assertTrue(
            "Expected at least $minimumCount actionable controls in $tag; found ${intersectingActions.size}",
            intersectingActions.size >= minimumCount,
        )
        intersectingActions.forEach { node ->
            val bounds = node.boundsInRoot
            assertTrue(
                "Clickable control is clipped horizontally in $tag: $bounds; row=$rowBounds",
                bounds.left >= rowBounds.left - 1f && bounds.right <= rowBounds.right + 1f,
            )
            assertTrue(
                "Clickable control is clipped vertically in $tag: $bounds; row=$rowBounds",
                bounds.top >= rowBounds.top - 1f && bounds.bottom <= rowBounds.bottom + 1f,
            )
        }
    }
}
