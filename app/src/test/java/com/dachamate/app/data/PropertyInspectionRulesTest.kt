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
    @Test
    fun scheduledInspectionsAreGardenScopedAndDueAtInclusiveBoundary() {
        val today = 20_000L
        val due = PropertyInspection(id = "due", gardenId = "garden-1", propertyId = "shed-1",
            inspectedEpochDay = today - 30, nextReviewEpochDay = today)
        val overdue = due.copy(id = "overdue", propertyId = "fence-1", nextReviewEpochDay = today - 1)
        val upcoming = due.copy(id = "upcoming", propertyId = "well-1", nextReviewEpochDay = today + 1)
        val otherGarden = due.copy(id = "other", gardenId = "garden-2")
        val results = PropertyInspectionRules.scheduledReviews(listOf(due, overdue, upcoming, otherGarden), "garden-1", today)
        assertEquals(listOf("overdue", "due"), results.map { it.id })
        assertTrue(PropertyInspectionRules.scheduledReviews(listOf(due), " ", today).isEmpty())
        assertTrue(PropertyInspectionRules.scheduledReviews(listOf(due), "garden-1", Long.MAX_VALUE).isEmpty())
    }

    @Test
    fun invalidNextInspectionDateIsDiscardedDuringNormalization() {
        val value = PropertyInspectionRules.normalize(
            PropertyInspection(gardenId = "g", propertyId = "shed", nextReviewEpochDay = Long.MAX_VALUE),
        )
        assertEquals(null, value.nextReviewEpochDay)
    }
}
