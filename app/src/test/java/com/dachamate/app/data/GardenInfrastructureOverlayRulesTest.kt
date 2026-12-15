package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenInfrastructureOverlayValidationRegressionTest {
    @Test
    fun normalizeBoundsCoordinatesAndSanitizesOverlayMetadata() {
        val normalized = GardenInfrastructureOverlayRules.normalize(
            GardenInfrastructureOverlay(
                id = "  overlay-1  ",
                gardenId = "  garden-a  ",
                zoneId = "  zone-a  ",
                type = " fence ",
                label = "  North boundary  ",
                positionX = 99,
                positionY = 0,
            ),
        )

        assertEquals("overlay-1", normalized.id)
        assertEquals("garden-a", normalized.gardenId)
        assertEquals("zone-a", normalized.zoneId)
        assertEquals("FENCE", normalized.type)
        assertEquals("North boundary", normalized.label)
        assertEquals(10, normalized.positionX)
        assertEquals(1, normalized.positionY)
    }

    @Test
    fun upsertReplacesOnlyMatchingOverlayWithinTheSameGarden() {
        val existing = listOf(
            GardenInfrastructureOverlay(id = "shared-id", gardenId = "garden-a", zoneId = "zone-a", label = "Old path", positionX = 1, positionY = 1),
            GardenInfrastructureOverlay(id = "shared-id", gardenId = "garden-b", zoneId = "zone-b", label = "Other garden", positionX = 2, positionY = 2),
        )
        val updated = GardenInfrastructureOverlayRules.upsert(
            existing,
            GardenInfrastructureOverlay(id = "shared-id", gardenId = "garden-a", zoneId = "zone-a", type = "PATH", label = "New path", positionX = 3, positionY = 4),
        )

        assertEquals(2, updated.size)
        assertEquals("New path", updated.single { it.gardenId == "garden-a" }.label)
        assertEquals("Other garden", updated.single { it.gardenId == "garden-b" }.label)
    }

    @Test
    fun rejectsBlankOverlayAndKeepsExistingEntries() {
        val existing = listOf(GardenInfrastructureOverlay(id = "keep", gardenId = "garden-a", zoneId = "zone-a", label = "Fence", positionX = 1, positionY = 1))
        val result = GardenInfrastructureOverlayRules.upsert(
            existing,
            GardenInfrastructureOverlay(id = "invalid", gardenId = "garden-a", zoneId = " ", label = " ", positionX = 1, positionY = 1),
        )
        assertEquals(existing, result)
    }

    @Test
    fun removeIsGardenScoped() {
        val existing = listOf(
            GardenInfrastructureOverlay(id = "same", gardenId = "garden-a", zoneId = "zone-a", label = "Fence", positionX = 1, positionY = 1),
            GardenInfrastructureOverlay(id = "same", gardenId = "garden-b", zoneId = "zone-b", label = "Shed", positionX = 2, positionY = 2),
        )
        val result = GardenInfrastructureOverlayRules.remove(existing, "garden-a", "same")
        assertEquals(1, result.size)
        assertEquals("garden-b", result.single().gardenId)
    }

    @Test
    fun forZoneFiltersGardenAndZoneAndSortsByGridPosition() {
        val entries = listOf(
            GardenInfrastructureOverlay(id = "b", gardenId = "garden-a", zoneId = "zone-a", label = "Fence", positionX = 2, positionY = 1),
            GardenInfrastructureOverlay(id = "a", gardenId = "garden-a", zoneId = "zone-a", label = "Path", positionX = 1, positionY = 1),
            GardenInfrastructureOverlay(id = "c", gardenId = "garden-b", zoneId = "zone-a", label = "Other garden", positionX = 1, positionY = 1),
            GardenInfrastructureOverlay(id = "d", gardenId = "garden-a", zoneId = "zone-b", label = "Other zone", positionX = 1, positionY = 1),
        )
        val result = GardenInfrastructureOverlayRules.forZone(entries, "garden-a", "zone-a")
        assertEquals(listOf("Path", "Fence"), result.map { it.label })
        assertTrue(result.all { it.gardenId == "garden-a" && it.zoneId == "zone-a" })
    }
}
