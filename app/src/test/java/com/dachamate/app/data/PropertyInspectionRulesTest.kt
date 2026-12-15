package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PropertyInspectionRulesTest {
    @Test
    fun normalizesGardenScopeAndInspectionFields() {
        val value = PropertyInspectionRules.normalize(
            PropertyInspection(
                id = "",
                gardenId = " garden-1 ",
                propertyId = " shed-1 ",
                condition = "critical",
                defects = "  Roof leak  ",
                recommendedAction = "  Repair flashing  ",
            ),
        )
        assertTrue(value.id.isNotBlank())
        assertEquals("garden-1", value.gardenId)
        assertEquals("shed-1", value.propertyId)
        assertEquals("CRITICAL", value.condition)
        assertEquals("Roof leak", value.defects)
        assertEquals("Repair flashing", value.recommendedAction)
    }

    @Test
    fun upsertRejectsInvalidInspectionAndUpdatesByStableGardenScopedId() {
        val original = PropertyInspection(
            id = "inspection-1", gardenId = "garden-1", propertyId = "shed-1",
            inspectedEpochDay = 100, condition = "FAIR", defects = "Loose hinge",
        )
        assertEquals(
            listOf(original),
            PropertyInspectionRules.upsert(listOf(original), original.copy(defects = " ", inspectedEpochDay = Long.MAX_VALUE)),
        )
        val updated = PropertyInspectionRules.upsert(
            listOf(original),
            original.copy(defects = "Repaired hinge", condition = "GOOD"),
        )
        assertEquals(1, updated.size)
        assertEquals("Repaired hinge", updated.single().defects)
        assertEquals("GOOD", updated.single().condition)
    }

    @Test
    fun removalAndLatestRollupRemainGardenAndPropertyScoped() {
        val older = PropertyInspection(id = "old", gardenId = "garden-1", propertyId = "shed-1", inspectedEpochDay = 10)
        val newer = older.copy(id = "new", inspectedEpochDay = 20, condition = "POOR")
        val otherGarden = newer.copy(gardenId = "garden-2", propertyId = "shed-2")
        val entries = listOf(older, newer, otherGarden)
        assertEquals(newer, PropertyInspectionRules.latestByProperty(entries, "garden-1")["shed-1"])
        assertEquals(
            listOf(otherGarden),
            PropertyInspectionRules.remove(entries, "garden-1", "shed-1", "new").filter { it.id != "old" },
        )
        assertEquals(entries, PropertyInspectionRules.remove(entries, "garden-3", "shed-1", "new"))
    }
}
