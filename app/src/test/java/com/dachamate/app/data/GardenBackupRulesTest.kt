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
        assertFalse(GardenBackupRules.isSupportedBackup("other-format", 1, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", 3, "com.dachamate.app"))
        assertFalse(GardenBackupRules.isSupportedBackup("dachamate-backup", 1, "another.package"))
    }

    @Test
    fun schemaOneBackupsRemainRestorableWithoutTheNewCareReminderStore() {
        val legacyStores = GardenBackupRules.requiredStores(1)
        assertEquals(16, legacyStores.size)
        assertFalse("dachamate_care_reminders" in legacyStores)
        assertTrue(GardenBackupRules.missingRequiredStores(1, legacyStores).isEmpty())
        assertTrue("dachamate_care_reminders" in GardenBackupRules.missingRequiredStores(2, legacyStores))
        assertTrue(GardenBackupRules.missingRequiredStores(2, GardenBackupRules.requiredStores(2)).isEmpty())
    }

    @Test
    fun photoNamesCannotEscapePrivateStorageOrReferenceTemporaryFiles() {
        assertTrue(GardenBackupRules.isSafePhotoFileName("plant-123.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName("../outside.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName(".."))
        assertFalse(GardenBackupRules.isSafePhotoFileName("restore.img.restore-tmp"))
    }
}
