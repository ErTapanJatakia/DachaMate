package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenBackupRulesTest {
    @Test
    fun acceptsOnlyTheSupportedDachaMateV1BackupIdentity() {
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 1, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 2, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 3, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 4, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 5, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("other-format", 1, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 6, "com.dachamate.app"))
        assertTrue(GardenBackupRules.isSupportedBackup("dachamate-backup", 7, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", 8, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", 1, "another.package"))
    }

    @Test
    fun schemaSevenBacksUpAllPreferencesThatHoldNewV1EnhancementRecords() {
        val stores = GardenBackupRules.requiredStores(7)
        assertTrue("dachamate_soil_profiles" in stores)
        assertTrue("dachamate_property" in stores)
        assertTrue("dachamate_finance" in stores)
        assertTrue(GardenBackupRules.missingRequiredStores(7, stores).isEmpty())
    }

    @Test
    fun schemaOneAndTwoBackupsRemainRestorableAfterWaterSupplyStoreWasAdded() {
        val schemaOne = GardenBackupRules.requiredStores(1)
        assertEquals(16, schemaOne.size)
        assertFalse("dachamate_care_reminders" in schemaOne)
        assertFalse(WaterSupplyStore.PREFERENCES_NAME in schemaOne)
        assertTrue(GardenBackupRules.missingRequiredStores(1, schemaOne).isEmpty())

        val schemaTwo = GardenBackupRules.requiredStores(2)
        assertEquals(17, schemaTwo.size)
        assertTrue("dachamate_care_reminders" in schemaTwo)
        assertFalse(WaterSupplyStore.PREFERENCES_NAME in schemaTwo)
        assertTrue(GardenBackupRules.missingRequiredStores(2, schemaTwo).isEmpty())

        val schemaThree = GardenBackupRules.requiredStores(3)
        assertEquals(18, schemaThree.size)
        assertTrue(WaterSupplyStore.PREFERENCES_NAME in schemaThree)
        assertFalse(GreenhouseStore.PREFERENCES_NAME in schemaThree)
        assertTrue(GardenBackupRules.missingRequiredStores(3, schemaThree).isEmpty())

        val schemaFour = GardenBackupRules.requiredStores(4)
        assertEquals(19, schemaFour.size)
        assertTrue(GreenhouseStore.PREFERENCES_NAME in schemaFour)
        assertFalse(IrrigationStore.PREFERENCES_NAME in schemaFour)
        assertTrue(GardenBackupRules.missingRequiredStores(4, schemaFour).isEmpty())

        val schemaFive = GardenBackupRules.requiredStores(5)
        assertEquals(20, schemaFive.size)
        assertTrue(IrrigationStore.PREFERENCES_NAME in schemaFive)
        assertTrue("dachamate_finance" in schemaFive) // Purchase inventory is stored in the existing finance store.
        assertFalse(PreservationBatchStore.PREFERENCES_NAME in schemaFive)
        assertTrue(GardenBackupRules.missingRequiredStores(5, schemaFive).isEmpty())

        val schemaSix = GardenBackupRules.requiredStores(6)
        assertEquals(21, schemaSix.size)
        assertTrue(PreservationBatchStore.PREFERENCES_NAME in schemaSix)
        assertTrue(GardenBackupRules.missingRequiredStores(6, schemaSix).isEmpty())

        val schemaSeven = GardenBackupRules.requiredStores(7)
        assertEquals(22, schemaSeven.size)
        assertTrue(HouseholdMemberStore.PREFERENCES_NAME in schemaSeven)
        assertFalse(HouseholdMemberStore.PREFERENCES_NAME in schemaSix)
        assertTrue(GardenBackupRules.missingRequiredStores(7, schemaSeven).isEmpty())
    }

    @Test
    fun backupPhotoReferenceValidationReportsMissingPhotosWithoutRejectingUnreferencedFiles() {
        assertEquals(
            setOf("missing-plant.img", "missing-seedling.img"),
            GardenBackupRules.missingReferencedPhotos(
                referenced = setOf("present.img", "missing-plant.img", "missing-seedling.img"),
                available = setOf("present.img", "unreferenced.img"),
            ),
        )
    }

    @Test
    fun backupPhotoReferenceValidationAcceptsEmptyAndCompleteReferences() {
        assertTrue(GardenBackupRules.missingReferencedPhotos(emptySet(), emptySet()).isEmpty())
        assertTrue(
            GardenBackupRules.missingReferencedPhotos(
                referenced = setOf("plant.img", "seedling.img"),
                available = setOf("plant.img", "seedling.img", "extra.img"),
            ).isEmpty(),
        )
    }

    @Test
    fun photoNamesCannotEscapePrivateStorageOrReferenceTemporaryFiles() {
        assertTrue(GardenBackupRules.isSafePhotoFileName("plant-123.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName("../outside.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName(".."))
        assertFalse(GardenBackupRules.isSafePhotoFileName("restore.img.restore-tmp"))
        assertFalse(GardenBackupRules.isSafePhotoFileName("restore.img.restore-backup-tmp"))
    }

    @Test
    fun reportsExactlyWhichRequiredStoresAreMissing() {
        val required = GardenBackupRules.requiredStores(7)
        val supplied = required - setOf("dachamate_garden", HouseholdMemberStore.PREFERENCES_NAME)
        assertEquals(
            setOf("dachamate_garden", HouseholdMemberStore.PREFERENCES_NAME),
            GardenBackupRules.missingRequiredStores(7, supplied),
        )
        assertTrue(GardenBackupRules.missingRequiredStores(7, required).isEmpty())
    }

    @Test
    fun rejectsUnknownBackupSchemasBeforeStoreValidation() {
        assertTrue(GardenBackupRules.requiredStores(0).isEmpty())
        assertTrue(GardenBackupRules.requiredStores(-1).isEmpty())
        assertTrue(GardenBackupRules.requiredStores(8).isEmpty())
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", 0, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", -1, "com.dachamate.app"))
    }

    @Test
    fun rejectsPhotoNamesThatCouldTargetDirectoriesOrTemporaryRestoreFiles() {
        listOf("", ".", "..", "../photo.jpg", "folder/photo.jpg", "photo.jpg.restore-tmp", "photo.jpg.restore-backup-tmp").forEach {
            assertFalse("Unsafe photo name accepted: $it", GardenBackupRules.isSafePhotoFileName(it))
        }
        assertTrue(GardenBackupRules.isSafePhotoFileName("photo_01.jpg"))
    }


    @Test
    fun restoreReplacesExistingPhotoWithBackupContents() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-photo-restore").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            existing.writeBytes("newer-local-photo".toByteArray())
            GardenBackupStore.replacePhotoFilesAtomically(
                directory,
                listOf("plant-1.img" to "photo-from-backup".toByteArray()),
            )
            assertEquals("photo-from-backup", existing.readText())
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
            assertFalse(java.io.File(directory, "plant-1.img.restore-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedPhotoReplacementRollsBackEarlierReplacements() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-photo-rollback").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            existing.writeBytes("original-photo".toByteArray())
            java.io.File(directory, "blocked.img").mkdir()
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf(
                        "plant-1.img" to "replacement-photo".toByteArray(),
                        "blocked.img" to "cannot-replace-directory".toByteArray(),
                    ),
                )
                throw AssertionError("Expected a directory destination to reject the restore")
            } catch (_: IllegalArgumentException) {
                // Expected: the earlier file must be restored to its original bytes.
            }
            assertEquals("original-photo", existing.readText())
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
            assertFalse(java.io.File(directory, "plant-1.img.restore-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun failedPreferenceCommitRollsBackReplacedPhotos() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-photo-preference-rollback").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            existing.writeBytes("original-photo".toByteArray())
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("plant-1.img" to "replacement-photo".toByteArray()),
                    afterReplace = {
                        throw IllegalStateException("simulated preference commit failure")
                    },
                )
                throw AssertionError("Expected the simulated preference failure")
            } catch (_: IllegalStateException) {
                // The old photo must remain intact when the data-store commit fails.
            }
            assertEquals("original-photo", existing.readText())
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
            assertFalse(java.io.File(directory, "plant-1.img.restore-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun preferenceCommitStillRunsWhenBackupContainsNoPhotos() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-empty-photo-restore").toFile()
        try {
            var committed = false
            GardenBackupStore.replacePhotoFilesAtomically(
                directory,
                emptyList(),
                afterReplace = { committed = true },
            )
            assertTrue(committed)
        } finally {
            directory.deleteRecursively()
        }
    }


    @Test
    fun preferenceRollbackAttemptsEveryStoreAndReportsFailedCommits() {
        val original = linkedMapOf(
            "store-a" to mapOf("value" to "before-a"),
            "store-b" to mapOf("value" to "before-b"),
            "store-c" to mapOf("value" to "before-c"),
        )
        val attempted = mutableListOf<String>()
        try {
            GardenBackupStore.rollbackPreferenceStores(original) { name, _ ->
                attempted += name
                name != "store-b"
            }
            throw AssertionError("Expected rollback failure to be reported")
        } catch (failure: IllegalStateException) {
            assertTrue(failure.message.orEmpty().contains("store-b"))
        }
        assertEquals(listOf("store-a", "store-b", "store-c"), attempted)
    }

    @Test
    fun preferenceRollbackSucceedsWhenEveryStoreCommitSucceeds() {
        val original = mapOf("store-a" to mapOf("value" to "before"))
        var restored = false
        GardenBackupStore.rollbackPreferenceStores(original) { name, values ->
            restored = name == "store-a" && values["value"] == "before"
            restored
        }
        assertTrue(restored)
    }


    @Test
    fun duplicatePhotoNamesAreRejectedBeforeAnyStagingWrites() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-duplicate-photo-staging").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            existing.writeText("original-photo")
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf(
                        "plant-1.img" to "first-replacement".toByteArray(),
                        "plant-1.img" to "second-replacement".toByteArray(),
                    ),
                )
                throw AssertionError("Expected duplicate photo names to be rejected")
            } catch (_: IllegalArgumentException) {
                // Duplicate names must be rejected before temporary files are written.
            }
            assertEquals("original-photo", existing.readText())
            assertFalse(java.io.File(directory, "plant-1.img.restore-tmp").exists())
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun oversizedPhotoPayloadIsRejectedWithoutReplacingExistingPhoto() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-oversized-photo-staging").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            existing.writeText("original-photo")
            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("plant-1.img" to ByteArray(10 * 1024 * 1024 + 1)),
                )
                throw AssertionError("Expected oversized photo payload to be rejected")
            } catch (_: IllegalArgumentException) {
                // The existing photo must remain untouched.
            }
            assertEquals("original-photo", existing.readText())
            assertFalse(java.io.File(directory, "plant-1.img.restore-tmp").exists())
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }


    @Test
    fun everySupportedSchemaRejectsAnEmptyPreferencePayloadAsIncomplete() {
        (1..7).forEach { schemaVersion ->
            val required = GardenBackupRules.requiredStores(schemaVersion)
            assertTrue("Schema $schemaVersion must declare required stores", required.isNotEmpty())
            assertEquals(
                "Schema $schemaVersion must report every required store as missing",
                required,
                GardenBackupRules.missingRequiredStores(schemaVersion, emptySet()),
            )
        }
    }

    @Test
    fun eachSchemaPreservesEarlierStoresAndIncludesItsIntroducedStore() {
        val introducedStore = mapOf(
            2 to "dachamate_care_reminders",
            3 to WaterSupplyStore.PREFERENCES_NAME,
            4 to GreenhouseStore.PREFERENCES_NAME,
            5 to IrrigationStore.PREFERENCES_NAME,
            6 to PreservationBatchStore.PREFERENCES_NAME,
            7 to HouseholdMemberStore.PREFERENCES_NAME,
        )
        (1..7).forEach { schemaVersion ->
            val required = GardenBackupRules.requiredStores(schemaVersion)
            val previous = if (schemaVersion == 1) emptySet() else GardenBackupRules.requiredStores(schemaVersion - 1)
            assertTrue(
                "Schema $schemaVersion must preserve every store required by its predecessor",
                required.containsAll(previous),
            )
            introducedStore[schemaVersion]?.let { store ->
                assertTrue(
                    "Schema $schemaVersion must include its newly introduced store $store",
                    store in required,
                )
            }
        }
    }
    @Test
    fun stalePhotoRestoreStagingFileIsRejectedWithoutBeingOverwritten() {
        val directory = java.nio.file.Files.createTempDirectory("dachamate-stale-photo-staging").toFile()
        try {
            val existing = java.io.File(directory, "plant-1.img")
            val staleTemporary = java.io.File(directory, "plant-1.img.restore-tmp")
            existing.writeText("original-photo")
            staleTemporary.writeText("recoverable-stale-staging-data")

            try {
                GardenBackupStore.replacePhotoFilesAtomically(
                    directory,
                    listOf("plant-1.img" to "new-photo".toByteArray()),
                )
                throw AssertionError("Expected stale staging file to block restore")
            } catch (failure: IllegalArgumentException) {
                assertTrue(
                    "Failure must explain that incomplete staging requires recovery",
                    failure.message.orEmpty().contains("incomplete staging file"),
                )
            }

            assertEquals("The existing photo must remain unchanged", "original-photo", existing.readText())
            assertEquals(
                "A stale staging file must be preserved for recovery, not truncated",
                "recoverable-stale-staging-data",
                staleTemporary.readText(),
            )
            assertFalse(java.io.File(directory, "plant-1.img.restore-backup-tmp").exists())
        } finally {
            directory.deleteRecursively()
        }
    }



    @Test
    fun backupPhotoCollectionRejectsNamesThatNormalizeToAnExistingEntry() {
        val existing = setOf("tomato-plant.jpg", "cucumber.jpg")
        assertFalse(GardenBackupRules.canAddPhotoName(existing, "tomato-plant.jpg"))
        assertTrue(GardenBackupRules.canAddPhotoName(existing, "pepper.jpg"))
    }

}
