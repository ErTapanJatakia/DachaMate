package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PlantPhotoRulesTest {
    @Test
    fun acceptsSafePrivateFileNames() {
        assertEquals("plant-123.img", PlantPhotoRules.normalizeFileName("plant-123.img"))
    }

    @Test
    fun rejectsPathTraversalAndUnsupportedCharacters() {
        assertEquals("", PlantPhotoRules.normalizeFileName("../secret.img"))
        assertEquals("", PlantPhotoRules.normalizeFileName("folder/photo.jpg"))
        assertEquals("", PlantPhotoRules.normalizeFileName(""))
    }

    @Test
    fun rejectsOverlongFileNames() {
        assertEquals("", PlantPhotoRules.normalizeFileName("x".repeat(121)))
    }
}
