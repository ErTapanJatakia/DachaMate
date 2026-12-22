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

    @Test
    fun backupRestoreRoundTripRestoresReferencedPrivatePhotoBytes() {
        val gardenPreferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val photoDirectory = java.io.File(context.filesDir, "plant-photos")
        assertTrue("Photo directory must be creatable", photoDirectory.exists() || photoDirectory.mkdirs())
        val photo = java.io.File(photoDirectory, "instrumentation-roundtrip.img")
        val hadOriginalPhoto = photo.exists()
        val originalPhoto = if (hadOriginalPhoto) photo.readBytes() else null
        val originalPlantsJson = gardenPreferences.getString("plants_json", null)
        val backupPhoto = "backup-photo-bytes".toByteArray(Charsets.UTF_8)
        try {
            photo.writeBytes(backupPhoto)
            val plantReference = """[{"photoFileName":"instrumentation-roundtrip.img"}]"""
            assertTrue(
                "Plant reference must be written",
                gardenPreferences.edit().putString("plants_json", plantReference).commit(),
            )

            val backup = GardenBackupStore.createBackup(context)
            photo.writeText("mutated-photo")

            GardenBackupStore.restoreBackup(context, backup)

            assertEquals("Restore must recover the exact photo bytes", backupPhoto.toList(), photo.readBytes().toList())
        } finally {
            if (hadOriginalPhoto && originalPhoto != null) {
                photo.writeBytes(originalPhoto)
            } else {
                photo.delete()
            }
            val editor = gardenPreferences.edit()
            if (originalPlantsJson == null) editor.remove("plants_json") else editor.putString("plants_json", originalPlantsJson)
            editor.commit()
        }
    }
    @Test
    fun backupExcludesInterruptedPhotoRollbackFilesButKeepsRealPhotos() {
        val directory = java.io.File(context.filesDir, "plant-photos")
        assertTrue("Photo directory must be creatable", directory.exists() || directory.mkdirs())
        val suffix = System.currentTimeMillis().toString()
        val realPhotoName = "instrumentation-real-$suffix.img"
        val rollbackName = "instrumentation-stale-$suffix.img.restore-backup-tmp"
        val realPhoto = java.io.File(directory, realPhotoName)
        val rollbackFile = java.io.File(directory, rollbackName)
        try {
            realPhoto.writeText("real-photo")
            rollbackFile.writeText("interrupted-rollback-copy")

            val root = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))
            val names = root.getJSONArray("plantPhotos")
            val archivedNames = (0 until names.length()).map { names.getJSONObject(it).getString("name") }

            assertTrue("A regular private photo must remain in the backup", realPhotoName in archivedNames)
            assertTrue("A rollback temporary file must never enter the backup", rollbackName !in archivedNames)
        } finally {
            realPhoto.delete()
            rollbackFile.delete()
        }
    }


    @Test
    fun photoReplacementOnAndroidRuntimeRestoresOriginalBytesWhenPreferenceCommitFails() {
        val directory = java.io.File(context.cacheDir, "backup-photo-rollback-${System.currentTimeMillis()}")
        assertTrue("Test directory must be creatable", directory.mkdirs())
        val photo = java.io.File(directory, "existing-photo.img")
        val originalBytes = "original-private-photo".toByteArray(Charsets.UTF_8)
        try {
            photo.writeBytes(originalBytes)
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("existing-photo.img" to "replacement-photo".toByteArray(Charsets.UTF_8)),
                ) {
                    throw IllegalStateException("simulated preference commit failure")
                }
                throw AssertionError("Expected the simulated preference failure")
            } catch (expected: IllegalStateException) {
                assertEquals("simulated preference commit failure", expected.message)
            }

            assertEquals("Android runtime rollback must preserve the original bytes", originalBytes.toList(), photo.readBytes().toList())
            assertTrue("Rollback staging file must be removed", !java.io.File(directory, "existing-photo.img.restore-backup-tmp").exists())
            assertTrue("Restore staging file must be removed", !java.io.File(directory, "existing-photo.img.restore-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun legacySchemasOneThroughSevenRestoreAgainstRealPreferenceStores() {
        val originalBackup = GardenBackupStore.createBackup(context)
        try {
            val originalRoot = JSONObject(String(originalBackup, Charsets.UTF_8))
            (1..7).forEach { schemaVersion ->
                val legacyRoot = JSONObject(originalRoot.toString())
                    .put("schemaVersion", schemaVersion)
                val preferences = legacyRoot.getJSONObject("preferences")
                val requiredStores = GardenBackupRules.requiredStores(schemaVersion)
                GardenBackupRules.currentPreferenceStores
                    .filterNot { it in requiredStores }
                    .forEach { preferences.remove(it) }

                val restoredCount = GardenBackupStore.restoreBackup(
                    context,
                    legacyRoot.toString().toByteArray(Charsets.UTF_8),
                )
                assertTrue(
                    "Schema $schemaVersion must restore its required stores",
                    restoredCount >= requiredStores.size,
                )

                if (schemaVersion < 3) {
                    assertTrue(
                        "Schema $schemaVersion must initialise the newer water-supply store as empty",
                        context.getSharedPreferences(WaterSupplyStore.PREFERENCES_NAME, Context.MODE_PRIVATE).all.isEmpty(),
                    )
                }
                if (schemaVersion < 4) {
                    assertTrue(
                        "Schema $schemaVersion must initialise the newer greenhouse store as empty",
                        context.getSharedPreferences(GreenhouseStore.PREFERENCES_NAME, Context.MODE_PRIVATE).all.isEmpty(),
                    )
                }
                if (schemaVersion < 5) {
                    assertTrue(
                        "Schema $schemaVersion must initialise the newer irrigation store as empty",
                        context.getSharedPreferences(IrrigationStore.PREFERENCES_NAME, Context.MODE_PRIVATE).all.isEmpty(),
                    )
                }
                if (schemaVersion < 6) {
                    assertTrue(
                        "Schema $schemaVersion must initialise the newer preservation store as empty",
                        context.getSharedPreferences(PreservationBatchStore.PREFERENCES_NAME, Context.MODE_PRIVATE).all.isEmpty(),
                    )
                }
                if (schemaVersion < 7) {
                    assertTrue(
                        "Schema $schemaVersion must initialise the newer household-profile store as empty",
                        context.getSharedPreferences(HouseholdMemberStore.PREFERENCES_NAME, Context.MODE_PRIVATE).all.isEmpty(),
                    )
                }
            }
        } finally {
            // Restore the exact pre-test state, including photo references and private photo bytes.
            GardenBackupStore.restoreBackup(context, originalBackup)
        }
    }

}
