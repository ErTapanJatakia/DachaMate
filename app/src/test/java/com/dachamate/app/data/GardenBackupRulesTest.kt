package com.dachamate.app.data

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
    fun photoNamesCannotEscapePrivateStorageOrReferenceTemporaryFiles() {
        assertTrue(GardenBackupRules.isSafePhotoFileName("plant-123.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName("../outside.img"))
        assertFalse(GardenBackupRules.isSafePhotoFileName(".."))
        assertFalse(GardenBackupRules.isSafePhotoFileName("restore.img.restore-tmp"))
    }
}
