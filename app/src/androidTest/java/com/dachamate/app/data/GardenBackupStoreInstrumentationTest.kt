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
    fun backupRestoreRoundTripRestoresReferencedAssetPhotoBytes() {
        val assetPreferences = context.getSharedPreferences("dachamate_household_assets", Context.MODE_PRIVATE)
        val photoDirectory = java.io.File(context.filesDir, "plant-photos")
        assertTrue("Photo directory must be creatable", photoDirectory.exists() || photoDirectory.mkdirs())
        val photo = java.io.File(photoDirectory, "asset-instrumentation-roundtrip.img")
        val hadOriginalPhoto = photo.exists()
        val originalPhoto = if (hadOriginalPhoto) photo.readBytes() else null
        val originalAssetsJson = assetPreferences.getString("assets", null)
        val backupPhoto = "asset-photo-bytes".toByteArray(Charsets.UTF_8)
        try {
            photo.writeBytes(backupPhoto)
            val assetReference = """[{"id":"asset-probe","gardenId":"g","name":"Mower","barcode":"123456","photoFileName":"asset-instrumentation-roundtrip.img"}]"""
            assertTrue(
                "Asset reference must be written",
                assetPreferences.edit().putString("assets", assetReference).commit(),
            )

            val backup = GardenBackupStore.createBackup(context)
            photo.writeText("mutated-asset-photo")

            GardenBackupStore.restoreBackup(context, backup)

            assertEquals("Restore must recover the exact asset photo bytes", backupPhoto.toList(), photo.readBytes().toList())
            val restored = assetPreferences.getString("assets", null).orEmpty()
            assertTrue("Barcode metadata must survive backup", restored.contains("\"barcode\":\"123456\""))
            assertTrue("Asset photo reference must survive backup", restored.contains("asset-instrumentation-roundtrip.img"))
        } finally {
            if (hadOriginalPhoto && originalPhoto != null) {
                photo.writeBytes(originalPhoto)
            } else {
                photo.delete()
            }
            val editor = assetPreferences.edit()
            if (originalAssetsJson == null) editor.remove("assets") else editor.putString("assets", originalAssetsJson)
            editor.commit()
        }
    }

    @Test
    fun missingReferencedAssetPhotoIsRejectedBeforeExistingPreferencesAreChanged() {
        val assetPreferences = context.getSharedPreferences("dachamate_household_assets", Context.MODE_PRIVATE)
        val key = "assets"
        val originalValue = assetPreferences.getString(key, null)
        try {
            val root = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))
            val assetStore = root.getJSONObject("preferences").getJSONObject("dachamate_household_assets")
            assetStore.put(
                key,
                JSONObject()
                    .put("type", "string")
                    .put("value", """[{"id":"asset-missing","gardenId":"g","name":"Mower","photoFileName":"missing-asset-photo.img"}]"""),
            )
            root.put("plantPhotos", org.json.JSONArray())

            try {
                GardenBackupStore.restoreBackup(context, root.toString().toByteArray(Charsets.UTF_8))
                throw AssertionError("Backup with a missing asset photo must be rejected")
            } catch (expected: IllegalArgumentException) {
                // Asset photo references are validated before preference or photo mutation.
            }
            assertEquals("Invalid backup must not mutate asset preferences", originalValue, assetPreferences.getString(key, null))
        } finally {
            val editor = assetPreferences.edit()
            if (originalValue == null) editor.remove(key) else editor.putString(key, originalValue)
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
                    afterReplace = {
                        throw IllegalStateException("simulated preference commit failure")
                    },
                )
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


    @Test
    fun malformedBackupPayloadsAreRejectedBeforeExistingPreferencesChange() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_malformed_backup_probe"
        val originalValue = "must-survive-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())
            val baseline = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))

            val unknownStore = JSONObject(baseline.toString())
                .getJSONObject("preferences")
                .put("unrelated_android_store", JSONObject())

            val duplicatePhoto = JSONObject(baseline.toString())
            duplicatePhoto.put(
                "plantPhotos",
                org.json.JSONArray()
                    .put(JSONObject().put("name", "duplicate.img").put("data", ""))
                    .put(JSONObject().put("name", "duplicate.img").put("data", "")),
            )

            val unsafePhotoName = JSONObject(baseline.toString())
                .put(
                    "plantPhotos",
                    org.json.JSONArray().put(JSONObject().put("name", "../outside.img").put("data", "")),
                )

            val unsupportedPreferenceType = JSONObject(baseline.toString())
            unsupportedPreferenceType.getJSONObject("preferences")
                .getJSONObject("dachamate_garden")
                .put("instrumentation_invalid_type", JSONObject().put("type", "object").put("value", JSONObject()))

            listOf(
                "unknown preference store" to unknownStore,
                "duplicate photo name" to duplicatePhoto,
                "unsafe photo path" to unsafePhotoName,
                "unsupported preference type" to unsupportedPreferenceType,
            ).forEach { (description, invalidRoot) ->
                try {
                    GardenBackupStore.restoreBackup(context, invalidRoot.toString().toByteArray(Charsets.UTF_8))
                    throw AssertionError("Backup with $description must be rejected")
                } catch (expected: IllegalArgumentException) {
                    // Structural validation must finish before existing stores are mutated.
                }
                assertEquals(
                    "Rejected $description must not mutate existing data",
                    originalValue,
                    preferences.getString(key, null),
                )
            }
        } finally {
            preferences.edit().remove(key).commit()
        }
    }

    @Test
    fun oversizedBackupStreamIsRejectedBeforeRestore() {
        val input = object : java.io.InputStream() {
            private var remaining = 30 * 1024 * 1024 + 1

            override fun read(): Int {
                if (remaining == 0) return -1
                remaining--
                return 0
            }

            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                if (remaining == 0) return -1
                val count = minOf(length, remaining)
                java.util.Arrays.fill(buffer, offset, offset + count, 0.toByte())
                remaining -= count
                return count
            }
        }
        try {
            GardenBackupStore.restoreBackup(context, input)
            throw AssertionError("An oversized backup stream must be rejected")
        } catch (expected: IllegalArgumentException) {
            assertEquals("Backup exceeds the 30 MB limit", expected.message)
        }
    }


    @Test
    fun backupCreationRejectsPlantRecordsWithMissingPrivatePhotoFiles() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val originalPlantsJson = preferences.getString("plants_json", null)
        val referencedPhotoName = "instrumentation-missing-photo-${System.currentTimeMillis()}.img"
        try {
            val plants = org.json.JSONArray()
                .put(JSONObject().put("photoFileName", referencedPhotoName))
            assertTrue(
                "Missing-photo probe must be committed",
                preferences.edit().putString("plants_json", plants.toString()).commit(),
            )

            try {
                GardenBackupStore.createBackup(context)
                throw AssertionError("Backup creation must reject a missing referenced private photo")
            } catch (expected: IllegalArgumentException) {
                assertEquals(
                    "One or more plant photos are missing from private storage; backup was not created",
                    expected.message,
                )
            }

            assertEquals(
                "Backup refusal must not mutate the plant records",
                plants.toString(),
                preferences.getString("plants_json", null),
            )
        } finally {
            val editor = preferences.edit()
            if (originalPlantsJson == null) editor.remove("plants_json") else editor.putString("plants_json", originalPlantsJson)
            assertTrue("Original plant records must be restored", editor.commit())
        }
    }


    @Test
    fun malformedJsonIsRejectedBeforeExistingPreferencesAreChanged() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_malformed_json_probe"
        val originalValue = "must-survive-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())
            try {
                GardenBackupStore.restoreBackup(context, "{not-valid-json".toByteArray(Charsets.UTF_8))
                throw AssertionError("Malformed JSON must be rejected")
            } catch (expected: RuntimeException) {
                // JSON parsing must fail before any application preference store is mutated.
            }
            assertEquals(
                "Malformed JSON must not mutate existing data",
                originalValue,
                preferences.getString(key, null),
            )
        } finally {
            assertTrue("Probe value must be removed", preferences.edit().remove(key).commit())
        }
    }

    @Test
    fun incompleteRequiredStoreSetIsRejectedBeforeExistingPreferencesAreChanged() {
        val preferences = context.getSharedPreferences("dachamate_garden", Context.MODE_PRIVATE)
        val key = "instrumentation_incomplete_store_probe"
        val originalValue = "must-survive-" + System.currentTimeMillis()
        try {
            assertTrue("Probe value must be written", preferences.edit().putString(key, originalValue).commit())
            val root = JSONObject(String(GardenBackupStore.createBackup(context), Charsets.UTF_8))
            root.getJSONObject("preferences").remove("dachamate_finance")

            try {
                GardenBackupStore.restoreBackup(context, root.toString().toByteArray(Charsets.UTF_8))
                throw AssertionError("A backup missing a schema-required store must be rejected")
            } catch (expected: IllegalArgumentException) {
                assertTrue(
                    "Failure must identify an incomplete backup",
                    expected.message.orEmpty().contains("incomplete"),
                )
            }

            assertEquals(
                "Incomplete backup must not mutate existing data",
                originalValue,
                preferences.getString(key, null),
            )
        } finally {
            assertTrue("Probe value must be removed", preferences.edit().remove(key).commit())
        }
    }


    @Test
    fun failedPhotoInstallRestoresOriginalWhenBackupRenameSucceeds() {
        val directory = java.io.File(context.cacheDir, "backup-photo-install-failure-${System.currentTimeMillis()}")
        assertTrue("Test directory must be creatable", directory.mkdirs())
        val photo = java.io.File(directory, "existing-photo.img")
        val originalBytes = "original-private-photo".toByteArray(Charsets.UTF_8)
        try {
            photo.writeBytes(originalBytes)
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("existing-photo.img" to "replacement-photo".toByteArray(Charsets.UTF_8)),
                    renameFile = { source, destination ->
                        if (source.name.endsWith(".restore-tmp") && destination.canonicalFile == photo.canonicalFile) {
                            false
                        } else {
                            source.renameTo(destination)
                        }
                    },
                )
                throw AssertionError("Expected photo installation failure")
            } catch (expected: IllegalStateException) {
                assertEquals("Unable to restore a plant photo", expected.message)
                assertTrue("Successful rollback must not add suppressed failures", expected.suppressed.isEmpty())
            }
            assertEquals("Original photo bytes must survive failed installation", originalBytes.toList(), photo.readBytes().toList())
            assertTrue("Rollback copy must be removed after recovery", !java.io.File(directory, "existing-photo.img.restore-backup-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun laterPhotoInstallFailureRollsBackEarlierCommittedPhoto() {
        val directory = java.io.File(context.cacheDir, "backup-photo-multi-rollback-${System.currentTimeMillis()}")
        assertTrue("Test directory must be creatable", directory.mkdirs())
        val first = java.io.File(directory, "first-photo.img")
        val second = java.io.File(directory, "second-photo.img")
        val firstBytes = "first-original".toByteArray(Charsets.UTF_8)
        val secondBytes = "second-original".toByteArray(Charsets.UTF_8)
        try {
            first.writeBytes(firstBytes)
            second.writeBytes(secondBytes)
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf(
                        "first-photo.img" to "first-replacement".toByteArray(Charsets.UTF_8),
                        "second-photo.img" to "second-replacement".toByteArray(Charsets.UTF_8),
                    ),
                    renameFile = { source, destination ->
                        if (source.name == "second-photo.img.restore-tmp" && destination.canonicalFile == second.canonicalFile) {
                            false
                        } else {
                            source.renameTo(destination)
                        }
                    },
                )
                throw AssertionError("Expected the second photo installation to fail")
            } catch (expected: IllegalStateException) {
                assertEquals("Unable to restore a plant photo", expected.message)
                assertTrue("Successful rollback must not add suppressed failures", expected.suppressed.isEmpty())
            }
            assertEquals("The first photo must be restored after a later failure", firstBytes.toList(), first.readBytes().toList())
            assertEquals("The failing second photo must retain its original bytes", secondBytes.toList(), second.readBytes().toList())
            assertTrue("First rollback staging file must be removed", !java.io.File(directory, "first-photo.img.restore-backup-tmp").exists())
            assertTrue("Second rollback staging file must be removed", !java.io.File(directory, "second-photo.img.restore-backup-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedOriginalPhotoRecoveryIsReportedAndRollbackCopyIsPreserved() {
        val directory = java.io.File(context.cacheDir, "backup-photo-recovery-failure-${System.currentTimeMillis()}")
        assertTrue("Test directory must be creatable", directory.mkdirs())
        val photo = java.io.File(directory, "existing-photo.img")
        val backup = java.io.File(directory, "existing-photo.img.restore-backup-tmp")
        val originalBytes = "original-private-photo".toByteArray(Charsets.UTF_8)
        try {
            photo.writeBytes(originalBytes)
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("existing-photo.img" to "replacement-photo".toByteArray(Charsets.UTF_8)),
                    renameFile = { source, destination ->
                        if (
                            (source.name.endsWith(".restore-tmp") && destination.canonicalFile == photo.canonicalFile) ||
                            source.canonicalFile == backup.canonicalFile
                        ) {
                            false
                        } else {
                            source.renameTo(destination)
                        }
                    },
                )
                throw AssertionError("Expected photo installation and recovery failure")
            } catch (expected: IllegalStateException) {
                assertEquals("Unable to restore a plant photo", expected.message)
                assertEquals("Recovery failure must be attached to the primary failure", 1, expected.suppressed.size)
                assertTrue(expected.suppressed.single().message.orEmpty().contains("Unable to recover the original plant photo"))
            }
            assertTrue("Failed recovery must preserve the original rollback copy for manual recovery", backup.isFile)
            assertEquals("Rollback copy must retain the original bytes", originalBytes.toList(), backup.readBytes().toList())
        } finally {
            if (!photo.exists() && backup.exists()) backup.renameTo(photo)
            directory.deleteRecursively()
        }
    }

}
