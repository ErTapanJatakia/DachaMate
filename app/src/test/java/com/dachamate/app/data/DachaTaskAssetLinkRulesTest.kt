package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DachaTaskAssetLinkRulesTest {
    @Test
    fun normalizesLinkedAssetIdAndKeepsItOnRecurringTaskCopies() {
        val task = DachaTask(
            id = "service-1",
            gardenId = "garden-1",
            title = "Service mower",
            dueEpochDay = 100,
            recurrenceIntervalDays = 30,
            linkedAssetId = "  mower-1  ",
        )
        val normalized = DachaTaskRules.normalize(task)
        assertEquals("mower-1", normalized.linkedAssetId)
        val next = DachaTaskRules.nextOccurrence(normalized.copy(completed = true, completedEpochDay = 100), 100)
        assertTrue(next != null)
        assertEquals("mower-1", next!!.linkedAssetId)
    }

    @Test
    fun maintenanceHistoryIsScopedAndSortedNewestFirst() {
        val older = DachaTask(
            id = "older", gardenId = "garden-1", title = "Oil change",
            dueEpochDay = 10, completed = true, completedEpochDay = 11, linkedAssetId = "mower-1",
        )
        val newer = older.copy(id = "newer", title = "Blade inspection", completedEpochDay = 20)
        val otherAsset = newer.copy(id = "other-asset", linkedAssetId = "shed-1")
        val otherGarden = newer.copy(id = "other-garden", gardenId = "garden-2")
        assertEquals(
            listOf(newer, older),
            DachaTaskRules.maintenanceHistory(listOf(older, newer, otherAsset, otherGarden), "garden-1", "mower-1"),
        )
        assertEquals(emptyList<DachaTask>(), DachaTaskRules.maintenanceHistory(listOf(older), " ", "mower-1"))
    }
}
