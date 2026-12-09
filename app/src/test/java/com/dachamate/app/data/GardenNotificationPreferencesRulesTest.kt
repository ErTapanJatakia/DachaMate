package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenNotificationPreferencesRulesTest {
    @Test
    fun existingInstallDefaultsKeepEveryNotificationCategoryEnabled() {
        val preferences = GardenNotificationPreferences()
        assertTrue(preferences.watering)
        assertTrue(preferences.isEnabled("FERTILIZE"))
        assertTrue(preferences.isEnabled("PRUNE"))
        assertTrue(preferences.isEnabled("PEST_CHECK"))
        assertTrue(preferences.isEnabled("HARVEST_CHECK"))
        assertTrue(preferences.isEnabled("CUSTOM"))
    }

    @Test
    fun categoryUpdateChangesOnlyTheSelectedCategory() {
        val original = GardenNotificationPreferences()
        val updated = GardenNotificationPreferencesRules.update(original, "PEST_CHECK", false)
        assertFalse(updated.pestChecks)
        assertTrue(updated.watering)
        assertTrue(updated.fertilizing)
        assertTrue(updated.pruning)
        assertTrue(updated.harvestChecks)
        assertTrue(updated.customCare)
        assertEquals(original, GardenNotificationPreferencesRules.update(updated, "UNKNOWN", true))
    }

    @Test
    fun categoryLookupIsCaseInsensitiveAndUnknownTypesUseCustomPreference() {
        val preferences = GardenNotificationPreferences(customCare = false, watering = false)
        assertFalse(preferences.isEnabled("watering"))
        assertFalse(preferences.isEnabled("SOMETHING_NEW"))
    }
}
