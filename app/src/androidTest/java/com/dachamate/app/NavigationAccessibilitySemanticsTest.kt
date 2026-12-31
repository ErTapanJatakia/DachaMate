package com.dachamate.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.onRoot
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.Role
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import com.dachamate.app.data.GardenPlant
import com.dachamate.app.data.GardenZone
import com.dachamate.app.ui.PlantPlacementDialog
import com.dachamate.app.ui.DachaPropertyDialog
import androidx.compose.material3.MaterialTheme
import org.junit.Rule
import org.junit.Before
import org.junit.After
import android.os.ParcelFileDescriptor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class NavigationAccessibilitySemanticsTest {

    @Before
    fun dismissLaunchOverlayBeforeScreenAssertions() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
    }

    @After
    fun clearAccessibilityPreferencesBetweenActivityTests() {
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences("dachamate_accessibility", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationItemsExposeVisibleLocalisedLabels() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val navigationLabels = listOf(
            R.string.nav_home,
            R.string.nav_garden,
            R.string.nav_calendar,
            R.string.nav_journal,
            R.string.nav_library,
            R.string.nav_settings,
        )

        navigationLabels.forEachIndexed { index, labelResource ->
            val navigationItem = composeRule.onNodeWithTag("bottom_navigation_$index")
            navigationItem.assertIsDisplayed()
            assertTrue(
                "Navigation item $index must expose its visible localised label",
                navigationItem.fetchSemanticsNode().config[SemanticsProperties.Text]
                    .any { it.text == context.getString(labelResource) },
            )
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
    fun bottomNavigationItemsCanBeFocusedAndActivatedUsingKeyboard() {
        fun tab(index: Int) = composeRule.onNodeWithTag("bottom_navigation_$index")

        val first = tab(0)
        first.performSemanticsAction(SemanticsActions.RequestFocus)
        first.assertIsFocused()
        first.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        first.assertIsSelected()

        val garden = tab(1)
        garden.performSemanticsAction(SemanticsActions.RequestFocus)
        garden.assertIsFocused()
        garden.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        garden.assertIsSelected()
        first.assertIsNotSelected()

        val settings = tab(5)
        settings.performSemanticsAction(SemanticsActions.RequestFocus)
        settings.assertIsFocused()
        settings.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        settings.assertIsSelected()
        garden.assertIsNotSelected()
    }

    @Test
    fun settingsExposePersistentTextScaleSliderFromFiftyToTwoHundredPercent() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        val slider = composeRule.onNodeWithTag("accessibility_text_scale_slider")
        slider.performScrollTo()
        slider.assertIsDisplayed()
        val initialRange = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertTrue("Text scale minimum must be 50%", initialRange.range.start == 50f)
        assertTrue("Text scale maximum must be 200%", initialRange.range.endInclusive == 200f)
        assertTrue("Text scale must start at 100%", initialRange.current == 100f)
        assertTrue("Text scale must expose 5% increments from 50% through 200%", initialRange.steps == 29)

        // Exercise the semantic adjustable action used by assistive technologies,
        // rather than changing the slider only through pointer gestures.
        slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            assertTrue("The text-size slider must accept an adjustable value", setProgress(150f))
        }
        composeRule.waitForIdle()
        val adjustedRange = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertTrue("The slider must expose its updated 150% value", adjustedRange.current == 150f)

        slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            assertTrue("The text-size slider must accept its 50% lower boundary", setProgress(50f))
        }
        composeRule.waitForIdle()
        assertTrue(
            "The text-size slider must expose 50%",
            slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 50f,
        )
        slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            assertTrue("The text-size slider must accept its 200% upper boundary", setProgress(200f))
        }
        composeRule.waitForIdle()
        assertTrue(
            "The text-size slider must expose 200%",
            slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 200f,
        )
        composeRule.onNodeWithText(
            InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.accessibility_text_size_value, 200),
        ).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("accessibility_text_scale_reset").performScrollTo().assertIsDisplayed().performClick()
        val resetRange = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertTrue("Reset must return the slider to 100%", resetRange.current == 100f)
        composeRule.onNodeWithText(
            InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.accessibility_text_size_value, 100),
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun visibleInteractiveControlsExposeAnAccessibleNameAcrossMainTabs() {
        fun assertVisibleActionsAreNamed(tabIndex: Int) {
            val interactiveNodes = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
            val unnamedNodes = interactiveNodes.filter { node ->
                val hasText = node.config.contains(SemanticsProperties.Text) &&
                    node.config[SemanticsProperties.Text].any { it.text.isNotBlank() }
                val hasDescription = node.config.contains(SemanticsProperties.ContentDescription) &&
                    node.config[SemanticsProperties.ContentDescription].any { it.isNotBlank() }
                !hasText && !hasDescription
            }
            assertTrue(
                "Main tab $tabIndex contains ${unnamedNodes.size} interactive control(s) without a text label or content description",
                unnamedNodes.isEmpty(),
            )
        }

        repeat(6) { index ->
            composeRule.onNodeWithTag("bottom_navigation_$index").performClick()
            composeRule.waitForIdle()
            assertVisibleActionsAreNamed(index)
        }
    }

    @Test
    fun accessibilityTextScalePersistsAcrossActivityRecreation() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        val slider = composeRule.onNodeWithTag("accessibility_text_scale_slider")
        slider.performScrollTo()
        slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
            assertTrue("The text-size slider must accept 150%", setProgress(150f))
        }
        composeRule.waitForIdle()
        assertTrue(
            "The selected 150% text scale must be visible before recreation",
            slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 150f,
        )

        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        val restoredSlider = composeRule.onNodeWithTag("accessibility_text_scale_slider")
        restoredSlider.performScrollTo().assertIsDisplayed()
        assertTrue(
            "The 150% accessibility text scale must survive activity recreation",
            restoredSlider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 150f,
        )
    }

    @Test
    fun wateringCalendarAnnouncesDayAndKeepsMonthControlsAccessible() {
        val context = composeRule.activity
        val locale = context.resources.configuration.locales[0]
        composeRule.onNodeWithTag("bottom_navigation_2").performClick()

        composeRule.onNodeWithContentDescription(context.getString(R.string.calendar_previous_month))
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.calendar_next_month))
            .assertIsDisplayed()

        val mondayLabel = LocalDate.of(2024, 1, 1).format(DateTimeFormatter.ofPattern("EEEE", locale))
        composeRule.onNodeWithContentDescription(mondayLabel).assertIsDisplayed()

        val todayLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.calendar_day_accessibility, todayLabel),
        ).assertIsDisplayed().assertIsSelected()

        composeRule.onNodeWithContentDescription(context.getString(R.string.calendar_previous_month))
            .performClick()
        val previousMonthDay = LocalDate.now().minusMonths(1).withDayOfMonth(1)
            .format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.calendar_day_accessibility, previousMonthDay),
        ).assertIsDisplayed().assertIsSelected()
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


@RunWith(AndroidJUnit4::class)
class GardenPlannerAccessibilitySemanticsTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun occupiedPlannerCellExposesAnActionableNamedButtonTarget() {
        val zone = GardenZone(id = "zone-1", gardenId = "garden-1", name = "Vegetable bed")
        val plant = GardenPlant(
            id = "plant-1",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = "zone-1",
            positionX = 1,
            positionY = 1,
        )
        var selectedPlant: GardenPlant? = null

        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = listOf(plant),
                    onPosition = { selectedPlant = it },
                )
            }
        }

        val plantCell = composeRule.onNodeWithText("Tomato")
        plantCell.assertHasClickAction()
        val bounds = plantCell.fetchSemanticsNode().boundsInRoot
        val widthDp = with(composeRule.density) { bounds.width.toDp() }
        val heightDp = with(composeRule.density) { bounds.height.toDp() }
        assertTrue("Planner cell width must be at least 24dp; was $widthDp", widthDp >= 24.dp)
        assertTrue("Planner cell height must be at least 48dp; was $heightDp", heightDp >= 48.dp)

        plantCell.performClick()
        org.junit.Assert.assertEquals(plant, selectedPlant)
    }
}


@RunWith(AndroidJUnit4::class)
class NotificationPreferenceRowAccessibilityTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun preferenceLabelAndToggleActionAreExposedTogether() {
        var checked = false
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.NotificationPreferenceRow(
                    label = "Daily watering reminders",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }

        val preference = composeRule.onNodeWithText("Daily watering reminders")
        preference.assertHasClickAction()
        preference.performClick()
        org.junit.Assert.assertTrue("The labelled preference should toggle on activation", checked)
    }
}


@RunWith(AndroidJUnit4::class)
class GardenPlannerPlacementDialogTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun placementDialogAcceptsTenByTenGridCoordinates() {
        val plant = GardenPlant(
            id = "plant-edge",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = "zone-1",
            positionX = 1,
            positionY = 1,
        )
        val zone = GardenZone(id = "zone-1", gardenId = "garden-1", name = "North bed")
        var saved: Triple<String, Int, Int>? = null

        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                PlantPlacementDialog(
                    plant = plant,
                    zones = listOf(zone),
                    onDismiss = {},
                    onSave = { zoneId, x, y -> saved = Triple(zoneId, x, y) },
                )
            }
        }

        composeRule.onNodeWithTag("garden_placement_x").performTextClearance()
        composeRule.onNodeWithTag("garden_placement_x").performTextInput("10")
        composeRule.onNodeWithTag("garden_placement_y").performTextClearance()
        composeRule.onNodeWithTag("garden_placement_y").performTextInput("10")
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.save)).performClick()

        org.junit.Assert.assertEquals(Triple("zone-1", 10, 10), saved)
    }
}


@RunWith(AndroidJUnit4::class)
class CareReminderTypeAccessibilityTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun everyReminderTypeExposesRadioRoleAndExactlyOneSelectedOption() {
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.CareReminderDialog(
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                )
            }
        }

        val optionKeys = listOf("FERTILIZE", "PRUNE", "PEST_CHECK", "HARVEST_CHECK", "CUSTOM")
        val optionTags = optionKeys.map { "care_reminder_type_$it" }
        org.junit.Assert.assertEquals(
            "All five reminder options must be exposed",
            optionTags.size,
            composeRule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
                .fetchSemanticsNodes().size,
        )

        fun assertSingleSelection(expectedIndex: Int) {
            val nodes = optionTags.map { tag ->
                composeRule.onNodeWithTag(tag).fetchSemanticsNode()
            }
            nodes.forEachIndexed { index, node ->
                org.junit.Assert.assertEquals(
                    "Reminder option $index must expose the RadioButton role",
                    Role.RadioButton,
                    node.config[SemanticsProperties.Role],
                )
                org.junit.Assert.assertEquals(
                    "Exactly the active reminder option must be selected",
                    index == expectedIndex,
                    node.config[SemanticsProperties.Selected],
                )
            }
        }

        assertSingleSelection(expectedIndex = 0)
        optionTags.indices.drop(1).forEach { selectedIndex ->
            composeRule.onNodeWithTag(optionTags[selectedIndex]).performScrollTo().performClick()
            composeRule.waitForIdle()
            assertSingleSelection(expectedIndex = selectedIndex)
        }
    }
}



@RunWith(AndroidJUnit4::class)
class MaintenanceRecurrencePickerAccessibilityTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun maintenanceRecurrencePickerOffersSupportedIntervalsAndSavesSelection() {
        var savedRepeatDays: Int? = null
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.DachaTaskDialog(
                    onDismiss = {},
                    householdMembers = emptyList(),
                    onSave = { _, _, _, _, _, _, _, repeatDays, _, _, _, _ -> savedRepeatDays = repeatDays },
                )
            }
        }

        val repeatInterval = composeRule.onNodeWithTag("maintenance_repeat_interval")
        repeatInterval.performScrollTo()
        repeatInterval.assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        val thirtyDays = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.dacha_task_repeat_days, 30)
        composeRule.onNodeWithText(thirtyDays).assertExists().performClick()

        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.dacha_task_title))
            .performTextInput("Service mower")
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.dacha_task_due_input))
            .performTextInput("2026-12-20")
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.save)).performClick()

        org.junit.Assert.assertEquals(30, savedRepeatDays)
    }
}


@RunWith(AndroidJUnit4::class)
class PropertyRegisterPickerTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun propertyTypeAndConditionPickersSaveStructuredValues() {
        var saved: List<String>? = null
        composeRule.setContent {
            MaterialTheme {
                DachaPropertyDialog(
                    onDismiss = {},
                    onSave = { name, type, location, condition, notes ->
                        saved = listOf(name, type, location, condition, notes)
                    },
                )
            }
        }

        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.dacha_name))
            .performTextInput("North boundary fence")
        composeRule.onNodeWithTag("property_type_picker").assertIsDisplayed().performClick()
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.property_type_fence))
            .performClick()
        composeRule.onNodeWithTag("property_condition_picker").assertIsDisplayed().performClick()
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.property_condition_critical))
            .performClick()
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.save)).performClick()

        org.junit.Assert.assertEquals(
            listOf("North boundary fence", "FENCE", "", "CRITICAL", ""),
            saved,
        )
    }
}


@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class GardenInfrastructureOverlayAccessibilityTest {
    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun addOverlayDialogCanBeOpenedAndCancelledUsingKeyboard() {
        val zone = GardenZone(id = "keyboard-add-overlay-zone", gardenId = "garden-1", name = "North garden")
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), onPosition = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val addLabel = context.getString(R.string.garden_overlay_add)
        val addAction = composeRule.onNodeWithTag("garden_overlay_add_action")
        addAction.performSemanticsAction(SemanticsActions.RequestFocus)
        addAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.onNodeWithTag("garden_overlay_label_input").assertIsDisplayed()

        val cancel = composeRule.onNode(hasText(context.getString(R.string.cancel)) and hasClickAction())
        cancel.performSemanticsAction(SemanticsActions.RequestFocus)
        cancel.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        addAction.assertIsFocused()
    }

    @Test
    fun overlayRemovalAndConfirmationCanBeActivatedUsingKeyboard() {
        val zone = GardenZone(id = "keyboard-remove-overlay-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "keyboard-remove-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        val removed = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {}, onRemoveOverlay = { removed += it },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val removeLabel = context.getString(R.string.garden_overlay_remove_accessibility, overlay.label)
        val removeAction = composeRule.onNodeWithContentDescription(removeLabel)
        removeAction.performSemanticsAction(SemanticsActions.RequestFocus)
        removeAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_title)).assertIsDisplayed()
        org.junit.Assert.assertTrue(removed.isEmpty())

        val confirm = composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_confirm))
        confirm.performSemanticsAction(SemanticsActions.RequestFocus)
        confirm.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(listOf(overlay.id), removed)
        removeAction.assertIsFocused()
    }

    @Test
    fun overlayEditDialogCanBeOpenedAndCancelledUsingKeyboard() {
        val zone = GardenZone(id = "keyboard-edit-overlay-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "keyboard-edit-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val editLabel = context.getString(R.string.garden_overlay_edit_accessibility, overlay.label)
        val editAction = composeRule.onNodeWithContentDescription(editLabel)
        editAction.performSemanticsAction(SemanticsActions.RequestFocus)
        editAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.onNodeWithTag("garden_overlay_label_input").assertIsDisplayed()

        val cancel = composeRule.onNodeWithText(context.getString(R.string.cancel))
        // AlertDialog actions live in a popup, not inside the vertically scrollable dialog body.
        cancel.performSemanticsAction(SemanticsActions.RequestFocus)
        cancel.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        editAction.assertIsFocused()
    }

    @Test
    fun plantPlacementDialogExposesSelectedZoneAndLabelledCoordinates() {
        val first = GardenZone(id = "placement-zone-1", gardenId = "garden-1", name = "North bed")
        val second = GardenZone(id = "placement-zone-2", gardenId = "garden-1", name = "South bed")
        val plant = GardenPlant(
            id = "placement-plant",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = first.id,
            positionX = 3,
            positionY = 5,
        )
        var saved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                PlantPlacementDialog(
                    plant = plant,
                    zones = listOf(first, second),
                    onDismiss = {},
                    onSave = { zoneId, x, y -> saved = listOf(zoneId, x, y) },
                )
            }
        }
        composeRule.onNodeWithTag("garden_placement_zone_${first.id}").assertIsSelected()
        composeRule.onNodeWithTag("garden_placement_zone_${second.id}").assertIsNotSelected()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithText(context.getString(R.string.garden_position_x)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.garden_position_y)).assertIsDisplayed()
        composeRule.onNodeWithTag("garden_placement_x").assertIsDisplayed()
        composeRule.onNodeWithTag("garden_placement_y").assertIsDisplayed()
        composeRule.onNodeWithText(second.name).performClick()
        composeRule.onNodeWithText(context.getString(R.string.save)).performClick()
        org.junit.Assert.assertEquals(listOf(second.id, 3, 5), saved)
    }

    @Test
    fun overlayEditorExposesSelectedTypeAndLabelledCoordinateInputs() {
        val zone = GardenZone(id = "overlay-dialog-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "overlay-dialog-1",
            gardenId = "garden-1",
            zoneId = zone.id,
            type = "WATER",
            label = "Water point",
            positionX = 4,
            positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = emptyList(),
                    overlays = listOf(overlay),
                    onPosition = {},
                )
            }
        }
        composeRule.onNodeWithTag("garden_overlay_edit_${overlay.id}").performClick()
        composeRule.onNodeWithTag("garden_overlay_type_water").assertIsSelected()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_label)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.garden_position_x)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.garden_position_y)).assertIsDisplayed()
        composeRule.onNodeWithTag("garden_overlay_x").assertIsDisplayed()
        composeRule.onNodeWithTag("garden_overlay_y").assertIsDisplayed()
    }

    @Test
    fun removingInfrastructureOverlayRequiresExplicitConfirmation() {
        val zone = GardenZone(id = "remove-overlay-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "remove-overlay-1",
            gardenId = "garden-1",
            zoneId = zone.id,
            type = "WATER",
            label = "Water point",
            positionX = 4,
            positionY = 6,
        )
        val removed = mutableListOf<String>()
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = emptyList(),
                    overlays = listOf(overlay),
                    onPosition = {},
                    onRemoveOverlay = { removed += it },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val removeLabel = context.getString(R.string.garden_overlay_remove_accessibility, overlay.label)
        composeRule.onNodeWithContentDescription(removeLabel).performClick()
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_message, overlay.label)).assertIsDisplayed()
        org.junit.Assert.assertTrue(removed.isEmpty())

        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_title)).assertDoesNotExist()
        org.junit.Assert.assertTrue(removed.isEmpty())

        composeRule.onNodeWithContentDescription(removeLabel).performClick()
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_confirm)).performClick()
        org.junit.Assert.assertEquals(listOf(overlay.id), removed)
    }

    @Test
    fun addingOverlayRestoresFocusToAddActionAfterCancellation() {
        val zone = GardenZone(id = "focus-add-cancel-zone", gardenId = "garden-1", name = "North garden")
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), onPosition = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val addLabel = context.getString(R.string.garden_overlay_add)
        val addAction = composeRule.onNodeWithText(addLabel)
        addAction.performSemanticsAction(SemanticsActions.RequestFocus)
        addAction.performClick()
        composeRule.onNodeWithTag("garden_overlay_label_input").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        composeRule.waitForIdle()
        addAction.assertIsFocused()
    }

    @Test
    fun addingOverlayRestoresFocusToAddActionAfterSaving() {
        val zone = GardenZone(id = "focus-add-save-zone", gardenId = "garden-1", name = "North garden")
        var saved: com.dachamate.app.data.GardenInfrastructureOverlay? = null
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), onPosition = {},
                    onAddOverlay = { saved = it },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val addLabel = context.getString(R.string.garden_overlay_add)
        val addAction = composeRule.onNodeWithText(addLabel)
        addAction.performSemanticsAction(SemanticsActions.RequestFocus)
        addAction.performClick()
        composeRule.onNodeWithTag("garden_overlay_label_input").performTextInput("Rain barrel")
        composeRule.onNodeWithText(context.getString(R.string.save)).performClick()
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals("Rain barrel", saved?.label)
        composeRule.onNodeWithText(addLabel).assertIsFocused()
    }

    @Test
    fun removingOverlayRestoresFocusToRemoveActionAfterConfirmation() {
        val zone = GardenZone(id = "focus-remove-confirm-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "focus-remove-confirm-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {}, onRemoveOverlay = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val removeLabel = context.getString(R.string.garden_overlay_remove_accessibility, overlay.label)
        val removeAction = composeRule.onNodeWithContentDescription(removeLabel)
        removeAction.performSemanticsAction(SemanticsActions.RequestFocus)
        removeAction.performClick()
        composeRule.onNodeWithText(context.getString(R.string.garden_overlay_remove_confirm)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(removeLabel).assertIsFocused()
    }

    @Test
    fun editingOverlayRestoresFocusToEditActionAfterCancellation() {
        val zone = GardenZone(id = "focus-edit-cancel-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "focus-edit-cancel-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {}, onAddOverlay = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val editLabel = context.getString(R.string.garden_overlay_edit_accessibility, overlay.label)
        val editAction = composeRule.onNodeWithContentDescription(editLabel)
        editAction.performSemanticsAction(SemanticsActions.RequestFocus)
        editAction.performClick()
        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(editLabel).assertIsFocused()
    }

    @Test
    fun removingOverlayRestoresFocusToRemoveActionAfterCancellation() {
        val zone = GardenZone(id = "focus-remove-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "focus-remove-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {}, onRemoveOverlay = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val removeLabel = context.getString(R.string.garden_overlay_remove_accessibility, overlay.label)
        val removeAction = composeRule.onNodeWithContentDescription(removeLabel)
        removeAction.performSemanticsAction(SemanticsActions.RequestFocus)
        removeAction.performClick()
        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(removeLabel).assertIsFocused()
    }

    @Test
    fun editingOverlayRestoresFocusToEditActionAfterSaving() {
        val zone = GardenZone(id = "focus-edit-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "focus-edit-overlay", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(overlay),
                    onPosition = {}, onAddOverlay = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val editLabel = context.getString(R.string.garden_overlay_edit_accessibility, overlay.label)
        val editAction = composeRule.onNodeWithContentDescription(editLabel)
        editAction.performSemanticsAction(SemanticsActions.RequestFocus)
        editAction.performClick()
        composeRule.onNodeWithText(context.getString(R.string.save)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(editLabel).assertIsFocused()
    }

    @Test
    fun infrastructureMarkersRemainVisibleAndHaveReadableCellContext() {
        val zone = GardenZone(id = "overlay-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "overlay-1",
            gardenId = "garden-1",
            zoneId = "overlay-zone",
            type = "WATER",
            label = "Water point",
            positionX = 4,
            positionY = 6,
        )
        composeRule.setContent {
            androidx.compose.material3.MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = emptyList(),
                    overlays = listOf(overlay),
                    onPosition = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithText("Water point · " + context.getString(R.string.garden_overlay_water)).assertIsDisplayed()
        composeRule.onNodeWithTag("garden_planner_grid_overlay-zone").assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.garden_overlay_edit_accessibility, "Water point"),
        ).assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.garden_overlay_remove_accessibility, "Water point"),
        ).assertIsDisplayed().assertHasClickAction()
    }
}


@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class GardenPlannerDragAndOverlayEditTest {
    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun dragMovesPlantAcrossZonesAndCells() {
        val source = GardenZone(id = "zone-source", gardenId = "garden-1", name = "North bed")
        val target = GardenZone(id = "zone-target", gardenId = "garden-1", name = "South bed")
        val plant = GardenPlant(
            id = "drag-plant", name = "Tomato", gardenId = "garden-1",
            zoneId = source.id, positionX = 1, positionY = 1,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(source, target),
                        plants = listOf(plant),
                        onPosition = {},
                        onMove = { moving, zoneId, x, y -> moved = listOf(moving.id, zoneId, x, y) },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val sourceBounds = composeRule.onNodeWithTag("garden_planner_grid_${source.id}")
            .fetchSemanticsNode().boundsInRoot
        val targetBounds = composeRule.onNodeWithTag("garden_planner_grid_${target.id}")
            .fetchSemanticsNode().boundsInRoot
        val density = composeRule.density.density
        composeRule.onRoot().performTouchInput {
            down(androidx.compose.ui.geometry.Offset(sourceBounds.left + 18f * density, sourceBounds.top + 24f * density))
            // Long-press disambiguates an intentional plant move from the parent vertical scroll.
            advanceEventTime(600)
            moveTo(androidx.compose.ui.geometry.Offset(targetBounds.left + 54f * density, targetBounds.top + 72f * density), delayMillis = 150)
            up()
        }
        composeRule.waitForIdle()
        org.junit.Assert.assertEquals(listOf("drag-plant", target.id, 2, 2), moved)
    }

    @Test
    fun occupiedGardenGridCellCanReceiveKeyboardFocusAndActivatePlantPlacement() {
        val zone = GardenZone(id = "keyboard-grid-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "keyboard-grid-plant", name = "Tomato", gardenId = "garden-1",
            zoneId = zone.id, positionX = 3, positionY = 2,
        )
        var positioned: String? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone), plants = listOf(plant), onPosition = { positioned = it.id },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cellLabel = context.getString(R.string.garden_grid_cell_position, 2, 3) + ": " + plant.name
        val cell = composeRule.onNodeWithContentDescription(cellLabel)
        cell.assertHasClickAction()
        cell.performScrollTo()
        cell.performSemanticsAction(SemanticsActions.RequestFocus)
        cell.assertIsFocused()
        cell.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        org.junit.Assert.assertEquals(plant.id, positioned)
    }

    @Test
    fun selectedPlantDestinationCellCanReceiveKeyboardFocusAndMovePlant() {
        val zone = GardenZone(id = "keyboard-move-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "keyboard-move-plant", name = "Pepper", gardenId = "garden-1",
            zoneId = zone.id, positionX = 1, positionY = 1,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone), plants = listOf(plant), onPosition = {},
                        onMove = { moving, zoneId, x, y -> moved = listOf(moving.id, zoneId, x, y) },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.garden_move_plant_accessibility, plant.name),
        ).performClick()
        val destinationLabel = context.getString(R.string.garden_grid_cell_position, 4, 5) +
            ". " + context.getString(R.string.garden_move_target_action)
        val destination = composeRule.onNodeWithContentDescription(destinationLabel)
        destination.assertHasClickAction()
        destination.performScrollTo()
        destination.performSemanticsAction(SemanticsActions.RequestFocus)
        destination.assertIsFocused()
        destination.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        org.junit.Assert.assertEquals(listOf(plant.id, zone.id, 5, 4), moved)
    }

    @Test
    fun moveActionAndCancellationCanBeActivatedUsingKeyboard() {
        val zone = GardenZone(id = "keyboard-cancel-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "keyboard-cancel-plant", name = "Cucumber", gardenId = "garden-1",
            zoneId = zone.id, positionX = 1, positionY = 1,
        )
        var moved = false
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone), plants = listOf(plant), onPosition = {},
                        onMove = { _, _, _, _ -> moved = true },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        val moveAction = composeRule.onNodeWithContentDescription(moveLabel)
        moveAction.performScrollTo()
        moveAction.performSemanticsAction(SemanticsActions.RequestFocus)
        moveAction.assertIsFocused()
        moveAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        moveAction.assertIsSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertExists()

        val cancel = composeRule.onNodeWithText(context.getString(R.string.cancel))
        cancel.performSemanticsAction(SemanticsActions.RequestFocus)
        cancel.assertIsFocused()
        cancel.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        org.junit.Assert.assertFalse(moved)
        moveAction.assertIsNotSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertDoesNotExist()
    }

    @Test
    fun selectedPlantCanBeMovedAcrossZonesUsingKeyboard() {
        val source = GardenZone(id = "keyboard-cross-source", gardenId = "garden-1", name = "North bed")
        val target = GardenZone(id = "keyboard-cross-target", gardenId = "garden-1", name = "South bed")
        val plant = GardenPlant(
            id = "keyboard-cross-plant", name = "Pepper", gardenId = "garden-1",
            zoneId = source.id, positionX = 1, positionY = 1,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(source, target), plants = listOf(plant), onPosition = {},
                        onMove = { moving, zoneId, x, y -> moved = listOf(moving.id, zoneId, x, y) },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        val moveAction = composeRule.onNodeWithContentDescription(moveLabel)
        moveAction.performScrollTo()
        moveAction.performSemanticsAction(SemanticsActions.RequestFocus)
        moveAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        moveAction.assertIsSelected()

        val destinationLabel = context.getString(R.string.garden_grid_cell_position, 2, 3) +
            ". " + context.getString(R.string.garden_move_target_action)
        val destination = composeRule.onAllNodesWithContentDescription(destinationLabel).get(1)
        destination.performScrollTo()
        destination.performSemanticsAction(SemanticsActions.RequestFocus)
        destination.assertIsFocused()
        destination.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        org.junit.Assert.assertEquals(listOf(plant.id, target.id, 3, 2), moved)
        moveAction.assertIsNotSelected()
    }

    @Test
    fun unassignedPlantCanBePlacedUsingKeyboard() {
        val zone = GardenZone(id = "keyboard-unassigned-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "keyboard-unassigned-plant", name = "Basil", gardenId = "garden-1",
            zoneId = "", positionX = 0, positionY = 0,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone), plants = listOf(plant), onPosition = {},
                        onMove = { moving, zoneId, x, y -> moved = listOf(moving.id, zoneId, x, y) },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        val moveAction = composeRule.onNodeWithContentDescription(moveLabel)
        moveAction.performScrollTo()
        moveAction.performSemanticsAction(SemanticsActions.RequestFocus)
        moveAction.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        moveAction.assertIsSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertExists()

        val destinationLabel = context.getString(R.string.garden_grid_cell_position, 4, 5) +
            ". " + context.getString(R.string.garden_move_target_action)
        val destination = composeRule.onNodeWithContentDescription(destinationLabel)
        destination.performScrollTo()
        destination.performSemanticsAction(SemanticsActions.RequestFocus)
        destination.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        org.junit.Assert.assertEquals(listOf(plant.id, zone.id, 5, 4), moved)
        moveAction.assertIsNotSelected()
    }

    @Test
    fun plantCanBeMovedUsingAccessibleControlsWithoutDragging() {
        val zone = GardenZone(id = "tap-move-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "tap-move-plant",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = zone.id,
            positionX = 1,
            positionY = 1,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone),
                        plants = listOf(plant),
                        onPosition = {},
                        onMove = { moving, zoneId, x, y ->
                            moved = listOf(moving.id, zoneId, x, y)
                        },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.garden_move_plant_accessibility, plant.name),
        ).performClick()
        composeRule.onNodeWithContentDescription(
            context.getString(R.string.garden_grid_cell_position, 2, 3) +
                ". " + context.getString(R.string.garden_move_target_action),
        ).performClick()
        org.junit.Assert.assertEquals(listOf(plant.id, zone.id, 3, 2), moved)
    }

    @Test
    fun selectedPlantCanBeMovedAcrossZonesUsingAccessibleCellActions() {
        val source = GardenZone(id = "accessible-source-zone", gardenId = "garden-1", name = "North bed")
        val target = GardenZone(id = "accessible-target-zone", gardenId = "garden-1", name = "South bed")
        val plant = GardenPlant(
            id = "accessible-cross-zone-plant",
            name = "Pepper",
            gardenId = "garden-1",
            zoneId = source.id,
            positionX = 1,
            positionY = 1,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(source, target),
                        plants = listOf(plant),
                        onPosition = {},
                        onMove = { moving, zoneId, x, y ->
                            moved = listOf(moving.id, zoneId, x, y)
                        },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        composeRule.onNodeWithContentDescription(moveLabel).performClick().assertIsSelected()
        // The destination zone is below the source grid in this scroll container.
        // Bring the exact zone-specific cell into the viewport before injecting the click,
        // so the gesture cannot land on a clipped/off-screen coordinate.
        composeRule.onNodeWithTag("garden_planner_cell_${target.id}_3_2")
            .assertExists()
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        org.junit.Assert.assertEquals(listOf(plant.id, target.id, 3, 2), moved)
    }

    @Test
    fun selectedPlantMoveIsClearedWhenPlantIsRemovedFromGardenState() {
        val zone = GardenZone(id = "stale-selection-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "stale-selection-plant",
            name = "Cucumber",
            gardenId = "garden-1",
            zoneId = zone.id,
            positionX = 1,
            positionY = 1,
        )
        val currentPlants = androidx.compose.runtime.mutableStateOf(listOf(plant))
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone),
                        plants = currentPlants.value,
                        onPosition = {},
                        onMove = { _, _, _, _ -> },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        composeRule.onNodeWithContentDescription(moveLabel).performClick().assertIsSelected()
        currentPlants.value = emptyList()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertDoesNotExist()
    }

    @Test
    fun selectedPlantMoveUsesLatestPlantRecordAfterGardenRefresh() {
        val zone = GardenZone(id = "refreshed-selection-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "refreshed-selection-plant",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = zone.id,
            positionX = 1,
            positionY = 1,
        )
        val currentPlants = androidx.compose.runtime.mutableStateOf(listOf(plant))
        var movedPlantName: String? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone),
                        plants = currentPlants.value,
                        onPosition = {},
                        onMove = { moving, _, _, _ -> movedPlantName = moving.name },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        composeRule.onNodeWithContentDescription(moveLabel).performClick()
        currentPlants.value = listOf(plant.copy(name = "Cherry tomato"))
        composeRule.waitForIdle()
        val targetLabel = context.getString(R.string.garden_grid_cell_position, 2, 3) +
            ". " + context.getString(R.string.garden_move_target_action)
        composeRule.onNodeWithContentDescription(targetLabel).performClick()
        org.junit.Assert.assertEquals("Cherry tomato", movedPlantName)
    }

    @Test
    fun unassignedPlantCanBePlacedIntoZoneUsingAccessibleMoveControlsAndCancelled() {
        val zone = GardenZone(id = "unassigned-target-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "unassigned-move-plant",
            name = "Basil",
            gardenId = "garden-1",
            zoneId = "",
            positionX = 0,
            positionY = 0,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                ) {
                    com.dachamate.app.ui.GardenPlanner(
                        zones = listOf(zone),
                        plants = listOf(plant),
                        onPosition = {},
                        onMove = { moving, zoneId, x, y ->
                            moved = listOf(moving.id, zoneId, x, y)
                        },
                    )
                }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        composeRule.onNodeWithContentDescription(moveLabel).performClick()
        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()
        org.junit.Assert.assertNull(moved)
        composeRule.onNodeWithContentDescription(moveLabel).assertIsNotSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertDoesNotExist()

        composeRule.onNodeWithContentDescription(moveLabel).performClick().assertIsSelected()
        val targetLabel = context.getString(R.string.garden_grid_cell_position, 4, 5) +
            ". " + context.getString(R.string.garden_move_target_action)
        composeRule.onNodeWithContentDescription(targetLabel).performClick()
        org.junit.Assert.assertEquals(listOf(plant.id, zone.id, 5, 4), moved)
    }

    @Test
    fun escapeCancelsSelectedPlantKeyboardMoveWithoutChangingItsPosition() {
        val zone = GardenZone(id = "escape-cancel-zone", gardenId = "garden-1", name = "North bed")
        val plant = GardenPlant(
            id = "escape-cancel-plant",
            name = "Basil",
            gardenId = "garden-1",
            zoneId = zone.id,
            positionX = 1,
            positionY = 1,
        )
        var moved = false
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = listOf(plant),
                    onPosition = {},
                    onMove = { _, _, _, _ -> moved = true },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveLabel = context.getString(R.string.garden_move_plant_accessibility, plant.name)
        val moveAction = composeRule.onNodeWithContentDescription(moveLabel)
        moveAction.performClick().assertIsSelected()

        val targetLabel = context.getString(R.string.garden_grid_cell_position, 2, 3) +
            ". " + context.getString(R.string.garden_move_target_action)
        val targetCell = composeRule.onNodeWithContentDescription(targetLabel)
        targetCell.performSemanticsAction(SemanticsActions.RequestFocus)
        targetCell.performKeyInput { keyDown(Key.Escape); keyUp(Key.Escape) }
        composeRule.waitForIdle()

        moveAction.assertIsNotSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name))
            .assertDoesNotExist()
        org.junit.Assert.assertFalse("Escape must cancel selection without moving the plant", moved)
    }

    @Test
    fun editingOverlayPreservesItsStableIdAndUpdatesItsPosition() {
        val zone = GardenZone(id = "overlay-edit-zone", gardenId = "garden-1", name = "North garden")
        val existing = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "stable-overlay-id", gardenId = "garden-1", zoneId = zone.id,
            type = "WATER", label = "Water point", positionX = 4, positionY = 6,
        )
        var saved: com.dachamate.app.data.GardenInfrastructureOverlay? = null
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone), plants = emptyList(), overlays = listOf(existing),
                    onPosition = {}, onAddOverlay = { saved = it },
                )
            }
        }
        composeRule.onNodeWithTag("garden_overlay_edit_${existing.id}").performClick()
        composeRule.onNodeWithTag("garden_overlay_label_input").performTextClearance()
        composeRule.onNodeWithTag("garden_overlay_label_input").performTextInput("Garden tap")
        composeRule.onNodeWithText(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.save)).performClick()
        org.junit.Assert.assertEquals("stable-overlay-id", saved?.id)
        org.junit.Assert.assertEquals("Garden tap", saved?.label)
        org.junit.Assert.assertEquals("WATER", saved?.type)
        org.junit.Assert.assertEquals(4, saved?.positionX)
        org.junit.Assert.assertEquals(6, saved?.positionY)
    }


}

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SettingsNotificationKeyboardAccessibilityTest {

    @Before
    fun dismissLaunchOverlayBeforeScreenAssertions() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allNotificationCategoriesCanBeFocusedAndToggledUsingEnter() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()
        val context = composeRule.activity
        val categories = listOf(
            R.string.notification_category_watering,
            R.string.notification_category_fertilizing,
            R.string.notification_category_pruning,
            R.string.notification_category_pests,
            R.string.notification_category_harvest,
            R.string.notification_category_custom,
        )

        categories.forEach { labelResource ->
            val label = context.getString(labelResource)
            val preference = composeRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Checkbox) and hasText(label))
            preference.performScrollTo()
            preference.assertIsDisplayed()
            preference.performSemanticsAction(SemanticsActions.RequestFocus)
            composeRule.waitForIdle()
            preference.assertIsFocused()
            val initialState = preference.fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]

            preference.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
            composeRule.waitForIdle()
            val activatedState = composeRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Checkbox) and hasText(label)).fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]
            assertTrue(
                "Notification category '$label' must toggle through Enter",
                activatedState != initialState,
            )

            val focusedPreference = composeRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Checkbox) and hasText(label))
            focusedPreference.performSemanticsAction(SemanticsActions.RequestFocus)
            composeRule.waitForIdle()
            focusedPreference.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
            composeRule.waitForIdle()
            val restoredState = composeRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Checkbox) and hasText(label)).fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]
            assertTrue(
                "Notification category '$label' must restore its original state through Enter",
                restoredState == initialState,
            )
        }
    }
}


@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SettingsKeyboardAndLegalDialogAccessibilityTest {

    @Before
    fun dismissLaunchOverlayBeforeScreenAssertions() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
    }

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun openSettings() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun languageChoicesCanBeFocusedAndActivatedUsingEnter() {
        openSettings()
        val context = composeRule.activity
        val russian = composeRule.onNodeWithText(context.getString(R.string.language_ru))
        russian.performScrollTo()
        russian.performSemanticsAction(SemanticsActions.RequestFocus)
        russian.assertIsFocused()
        russian.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitUntil(5_000) {
            composeRule.activity.resources.configuration.locales[0].language == "ru"
        }

        val english = composeRule.onNodeWithText(context.getString(R.string.language_en))
        english.performScrollTo()
        english.performSemanticsAction(SemanticsActions.RequestFocus)
        english.assertIsFocused()
        english.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitUntil(5_000) {
            composeRule.activity.resources.configuration.locales[0].language == "en"
        }
    }

    @Test
    fun textSizeSliderSupportsKeyboardAdjustmentAndResetActivation() {
        openSettings()
        val slider = composeRule.onNodeWithTag("accessibility_text_scale_slider")
        slider.assertIsDisplayed()
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(100f) }
        slider.performSemanticsAction(SemanticsActions.RequestFocus)
        slider.assertIsFocused()
        slider.performKeyInput { keyDown(Key.DirectionRight); keyUp(Key.DirectionRight) }
        composeRule.waitForIdle()

        val adjusted = slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertTrue(
            "The text-size slider must respond to a right-arrow key with one 5% step",
            adjusted.current == 105f,
        )
        assertTrue(
            "The slider must announce its adjusted percentage through state description",
            slider.fetchSemanticsNode().config[SemanticsProperties.StateDescription]
                .contains("105"),
        )

        val reset = composeRule.onNodeWithTag("accessibility_text_scale_reset")
        reset.performScrollTo()
        reset.performSemanticsAction(SemanticsActions.RequestFocus)
        reset.assertIsFocused()
        reset.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        assertTrue(
            "Keyboard activation of reset must restore 100%",
            slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 100f,
        )
    }

    @Test
    fun privacyPolicyDialogCanBeOpenedClosedAndFocusReturnsToLauncherUsingKeyboard() {
        openSettings()
        val context = composeRule.activity
        val launcher = composeRule.onNodeWithTag("privacy_statement_launcher")
        launcher.performScrollTo()
        launcher.performSemanticsAction(SemanticsActions.RequestFocus)
        launcher.assertIsFocused()
        launcher.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("privacy_statement_dialog").assertIsDisplayed()
        val dismiss = composeRule.onNodeWithTag("legal_statement_dismiss")
        dismiss.performSemanticsAction(SemanticsActions.RequestFocus)
        dismiss.assertIsFocused()
        dismiss.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("privacy_statement_dialog").assertDoesNotExist()
        launcher.assertIsDisplayed()
        launcher.assertIsFocused()
    }

    @Test
    fun accessibilityStatementDialogCanBeOpenedClosedAndFocusReturnsToLauncherUsingKeyboard() {
        openSettings()
        val context = composeRule.activity
        val launcher = composeRule.onNodeWithTag("accessibility_statement_launcher")
        launcher.performScrollTo()
        launcher.performSemanticsAction(SemanticsActions.RequestFocus)
        launcher.assertIsFocused()
        launcher.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("accessibility_statement_dialog").assertIsDisplayed()
        val dismiss = composeRule.onNodeWithTag("legal_statement_dismiss")
        dismiss.performSemanticsAction(SemanticsActions.RequestFocus)
        dismiss.assertIsFocused()
        dismiss.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("accessibility_statement_dialog").assertDoesNotExist()
        launcher.assertIsDisplayed()
        launcher.assertIsFocused()
    }
}


@RunWith(AndroidJUnit4::class)
class SettingsLargeTextReflowAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun enableLargeSystemTextForReflowTests() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
        setSystemFontScale(2.0f)
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
    }

    @After
    fun restoreDefaultSystemTextScaleAndDisplaySize() {
        executeShellCommand("wm size reset")
        executeShellCommand("wm density reset")
        setSystemFontScale(1.0f)
    }

    private fun setSystemFontScale(scale: Float) {
        executeShellCommand("settings put system font_scale $scale")
    }

    private fun executeShellCommand(command: String) {
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
    }

    @Test
    fun settingsSectionsAndPrimaryActionsRemainReachableAtTwoHundredPercentSystemTextScale() {
        // This class applies 200% system text scale only to these focused reflow checks.
        // The rest of the instrumentation suite runs at the device's normal scale.
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()

        val context = composeRule.activity
        val settingsContent = listOf(
            R.string.accessibility_text_size_title,
            R.string.language_title,
            R.string.enable_watering_reminders,
            R.string.notification_categories_title,
            R.string.notification_category_watering,
            R.string.notification_category_fertilizing,
            R.string.notification_category_pruning,
            R.string.notification_category_pests,
            R.string.notification_category_harvest,
            R.string.notification_category_custom,
            R.string.about_title,
            R.string.privacy_policy_title,
            R.string.accessibility_statement_title,
            R.string.export_garden,
            R.string.backup_title,
            R.string.backup_create,
        )

        settingsContent.forEach { resourceId ->
            val label = context.getString(resourceId)
            val node = composeRule.onNodeWithText(label)
            node.performScrollTo()
            node.assertIsDisplayed()
        }
    }

    @Test
    fun textScaleSliderAndResetRemainUsableAtTwoHundredPercentSystemTextScale() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()

        val context = composeRule.activity
        composeRule.onNodeWithText(context.getString(R.string.accessibility_text_size_title))
            .performScrollTo()
            .assertIsDisplayed()
        val slider = composeRule.onNodeWithTag("accessibility_text_scale_slider")
        slider.performScrollTo()
        slider.assertIsDisplayed()
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(125f) }
        composeRule.waitForIdle()
        assertTrue(
            "The large-text Settings slider must expose its current percentage",
            slider.fetchSemanticsNode().config[SemanticsProperties.StateDescription].contains("125"),
        )

        val reset = composeRule.onNodeWithTag("accessibility_text_scale_reset")
        reset.performScrollTo()
        reset.assertIsDisplayed()
        reset.performClick()
        composeRule.waitForIdle()
        assertTrue(
            "The large-text Settings reset action must restore the default percentage",
            slider.fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current == 100f,
        )
    }

    @Test
    fun notificationCheckboxesRemainOperableAfterLargeTextScrollNavigation() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()
        val context = composeRule.activity
        val label = context.getString(R.string.notification_category_harvest)
        val preference = composeRule.onNodeWithText(label)
        preference.performScrollTo()
        preference.assertIsDisplayed()
        val before = preference.fetchSemanticsNode().config[SemanticsProperties.ToggleableState]
        preference.performClick()
        composeRule.waitForIdle()
        val after = composeRule.onNodeWithText(label).fetchSemanticsNode()
            .config[SemanticsProperties.ToggleableState]
        assertTrue("The Harvest notification option must remain operable at 200% system text scale", before != after)
    }
    @Test
    fun primaryDestinationsDoNotHorizontallyOverflowAtTwoHundredPercentSystemTextScale() {
        // WCAG reflow's narrow-screen equivalent is approximated at a 320dp logical viewport.
        // Combine this with the 200% system font scale configured in @Before. This remains a
        // focused native regression check, not a complete WCAG 1.4.10 conformance assessment.
        executeShellCommand("wm size 320x720")
        executeShellCommand("wm density 160")
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()

        // Exercise each primary destination and keep all actionable targets inside the viewport.
        val viewport = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("The logical viewport should be approximately 320dp wide", viewport.width in 318f..322f)
        assertTrue("The app viewport must have a measurable width", viewport.width > 0f)

        repeat(6) { index ->
            val tab = composeRule.onNodeWithTag("bottom_navigation_$index")
            tab.assertIsDisplayed()
            tab.performClick()
            composeRule.waitForIdle()
            tab.assertIsSelected()

            val visibleNodes = composeRule.onAllNodes(hasClickAction(), useUnmergedTree = true)
                .fetchSemanticsNodes()
            assertTrue("Destination $index should expose actionable semantics nodes", visibleNodes.isNotEmpty())
            visibleNodes.forEach { node ->
                val bounds = node.boundsInRoot
                assertTrue(
                    "Actionable target extends beyond the left viewport edge on destination $index: $bounds",
                    bounds.left >= viewport.left - 1f,
                )
                assertTrue(
                    "Actionable target extends beyond the right viewport edge on destination $index: $bounds",
                    bounds.right <= viewport.right + 1f,
                )
            }

            val navBounds = tab.fetchSemanticsNode().boundsInRoot
            val widthDp = with(composeRule.density) { navBounds.width.toDp() }
            val heightDp = with(composeRule.density) { navBounds.height.toDp() }
            assertTrue("Navigation target $index must remain at least 48dp wide at 200% text scale", widthDp >= 48.dp)
            assertTrue("Navigation target $index must remain at least 48dp high at 200% text scale", heightDp >= 48.dp)
        }
    }

}


@RunWith(AndroidJUnit4::class)
class GardenOverlayActionAccessibilityTest {
    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun overlayActionsHaveDistinctNamesAndAccessibleTouchTargets() {
        val zone = GardenZone(id = "overlay-a11y-zone", gardenId = "garden-1", name = "North garden")
        val overlay = com.dachamate.app.data.GardenInfrastructureOverlay(
            id = "overlay-a11y",
            gardenId = "garden-1",
            zoneId = zone.id,
            type = "WATER",
            label = "Water point",
            positionX = 4,
            positionY = 6,
        )
        var removedId: String? = null
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = emptyList(),
                    overlays = listOf(overlay),
                    onPosition = {},
                    onRemoveOverlay = { removedId = it },
                )
            }
        }

        val editAction = composeRule.onNodeWithTag("garden_overlay_edit_${overlay.id}")
        editAction.assertIsDisplayed()
            .assertContentDescriptionEquals(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.garden_overlay_edit_accessibility, "Water point"))
            .assertHasClickAction()
        val editBounds = editAction.fetchSemanticsNode().boundsInRoot
        val editWidth = with(composeRule.density) { editBounds.width.toDp() }
        val editHeight = with(composeRule.density) { editBounds.height.toDp() }
        assertTrue("Overlay Edit target width must be at least 48dp; was $editWidth", editWidth >= 48.dp)
        assertTrue("Overlay Edit target height must be at least 48dp; was $editHeight", editHeight >= 48.dp)

        val removeAction = composeRule.onNodeWithTag("garden_overlay_remove_${overlay.id}")
        removeAction.assertIsDisplayed()
            .assertContentDescriptionEquals(InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.garden_overlay_remove_accessibility, "Water point"))
            .assertHasClickAction()
        val removeBounds = removeAction.fetchSemanticsNode().boundsInRoot
        val removeWidth = with(composeRule.density) { removeBounds.width.toDp() }
        val removeHeight = with(composeRule.density) { removeBounds.height.toDp() }
        assertTrue("Overlay Remove target width must be at least 48dp; was $removeWidth", removeWidth >= 48.dp)
        assertTrue("Overlay Remove target height must be at least 48dp; was $removeHeight", removeHeight >= 48.dp)

        removeAction.performClick()
        val confirmLabel = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.garden_overlay_remove_confirm)
        composeRule.onNodeWithText(confirmLabel).performClick()
        org.junit.Assert.assertEquals("Removal must remain confirmation-gated", overlay.id, removedId)
    }
}


@RunWith(AndroidJUnit4::class)
class GardenPlannerMoveActionAccessibilityTest {
    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun positionedPlantHasExplicitAccessibleMoveAction() {
        val zone = GardenZone(id = "zone-move", gardenId = "garden-1", name = "Vegetable bed")
        val plant = GardenPlant(
            id = "plant-move",
            name = "Tomato",
            gardenId = "garden-1",
            zoneId = zone.id,
            positionX = 3,
            positionY = 4,
        )
        var moved: List<Any>? = null
        composeRule.setContent {
            MaterialTheme {
                com.dachamate.app.ui.GardenPlanner(
                    zones = listOf(zone),
                    plants = listOf(plant),
                    onPosition = {},
                    onMove = { moving, zoneId, x, y -> moved = listOf(moving.id, zoneId, x, y) },
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val moveAction = composeRule.onNodeWithTag("garden_move_plant_${plant.id}")
        moveAction.assertIsDisplayed().assertHasClickAction()
        moveAction.performClick().assertIsSelected()
        composeRule.onNodeWithText(context.getString(R.string.garden_move_target_hint, plant.name)).assertExists()
        val destinationLabel = context.getString(R.string.garden_grid_cell_position, 4, 5) +
            ". " + context.getString(R.string.garden_move_target_action)
        composeRule.onNodeWithContentDescription(destinationLabel).performClick()
        org.junit.Assert.assertEquals(listOf(plant.id, zone.id, 5, 4), moved)
    }
}

@RunWith(AndroidJUnit4::class)
class SettingsNotificationPreferenceAccessibilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun dismissLaunchOverlayBeforeScreenAssertions() {
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("launch_overlay").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("launch_overlay").performClick()
            composeRule.waitForIdle()
        }
    }

    @Test
    fun notificationCategoryPreferencesExposeAccessibleCheckboxesAndToggleReliably() {
        composeRule.onNodeWithTag("bottom_navigation_5").performClick()
        composeRule.waitForIdle()
        val context = composeRule.activity
        val categories = listOf(
            R.string.notification_category_watering,
            R.string.notification_category_fertilizing,
            R.string.notification_category_pruning,
            R.string.notification_category_pests,
            R.string.notification_category_harvest,
            R.string.notification_category_custom,
        )

        categories.forEach { labelResource ->
            val label = context.getString(labelResource)
            val preference = composeRule.onNodeWithText(label)
            preference.performScrollTo()
            preference.assertIsDisplayed()
            preference.assertHasClickAction()
            val initialState = preference.fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]
            assertTrue(
                "Notification category '$label' must expose checkbox semantics",
                preference.fetchSemanticsNode().config[SemanticsProperties.Role] == Role.Checkbox,
            )

            preference.performClick()
            composeRule.waitForIdle()
            val updatedState = composeRule.onNodeWithText(label).fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]
            assertTrue(
                "Notification category '$label' must change state when activated",
                updatedState != initialState,
            )

            composeRule.onNodeWithText(label).performClick()
            composeRule.waitForIdle()
            val restoredState = composeRule.onNodeWithText(label).fetchSemanticsNode().config[
                SemanticsProperties.ToggleableState
            ]
            assertTrue(
                "Notification category '$label' must be reversible",
                restoredState == initialState,
            )
        }
    }
}

