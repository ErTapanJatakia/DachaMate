package com.dachamate.app.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Context-backed checks for the real SharedPreferences and private-file restore path.
 * These complement deterministic rule tests; they do not replace device acceptance.
 */
@RunWith(AndroidJUnit4::class)
class GardenBackupStoreInstrumentationTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun backupRestoreRoundTripRestoresRealPreferenceValues() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_backup_probe"
        val originalValue = "before-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())

            val backup = GardenBackupStore.createBackup(context)

            assertTrue("Probe mutation must be written", preferences.edit().putString(key, "mutated-after-backup").commit())
            assertEquals("mutated-after-backup", preferences.getString(key, null))

            val restoredCount = GardenBackupStore.restoreBackup(context, backup)

            assertTrue("Restore must report restored stores", restoredCount >= GardenBackupRules.requiredStores(7).size)
            assertEquals("Backup must restore the original value", originalValue, preferences.getString(key, null))
        } finally {
            preferences.edit().remove(key).commit()
        }
    }

    @Test
    fun unsupportedSchemaIsRejectedBeforeExistingPreferencesAreChanged() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_invalid_backup_probe"
        val originalValue = "must-survive-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())
            val root = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))
                .put("schemaVersion", 99)

            try {
                GardenBackupStore.restoreBackup(context, root.toString().toByteArray(Charsets.UTF_8))
                throw AssertionError("Unsupported backup schema must be rejected")
            } catch (expected: IllegalArgumentException) {
                // Validation must fail before any preference store is mutated.
            }

            assertEquals("Invalid backup must not mutate existing data", originalValue, preferences.getString(key, null))
        } finally {
            preferences.edit().remove(key).commit()
        }
    }

    @Test
    fun missingReferencedPhotoIsRejectedBeforeExistingPreferencesAreChanged() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_missing_photo_probe"
        val originalValue = "must-survive-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())
            val root = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))
            val gardenStore = root.getJSONObject("preferences").getJSONObject("dachamate_garden")
            gardenStore.put(
                "plants_json",
                JSONObject()
                    .put("type", "string")
                    .put("value", """[{"photoFileName":"missing-photo.img"}]"""),
            )
            root.put("plantPhotos", org.json.JSONArray())

            try {
                GardenBackupStore.restoreBackup(context, root.toString().toByteArray(Charsets.UTF_8))
                throw AssertionError("Backup with a missing referenced photo must be rejected")
            } catch (expected: IllegalArgumentException) {
                // Photo references are validated before preference or photo mutation.
            }

            assertEquals("Invalid backup must not mutate existing data", originalValue, preferences.getString(key, null))
        } finally {
            preferences.edit().remove(key).commit()
        }
    }
}
