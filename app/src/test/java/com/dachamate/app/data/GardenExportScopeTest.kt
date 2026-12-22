package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class GardenExportScopeTest {
    private data class ScopedRecord(val id: String, val gardenId: String)

    @Test
    fun filtersOnlyTheSelectedGardenAndPreservesRecordOrder() {
        val records = listOf(
            ScopedRecord("north-1", "north"),
            ScopedRecord("south-1", "south"),
            ScopedRecord("north-2", "north"),
            ScopedRecord("south-2", "south"),
        )

        val selected = GardenExportScope.forGarden(records, "north") { it.gardenId }

        assertEquals(listOf("north-1", "north-2"), selected.map { it.id })
        assertEquals(4, records.size)
    }

    @Test
    fun returnsEmptyWhenNoRecordsBelongToTheSelectedGarden() {
        val records = listOf(
            ScopedRecord("north-1", "north"),
            ScopedRecord("south-1", "south"),
        )

        val selected = GardenExportScope.forGarden(records, "west") { it.gardenId }

        assertEquals(emptyList<ScopedRecord>(), selected)
    }

    @Test
    fun doesNotTreatPartialOrCaseDifferentGardenIdsAsMatches() {
        val records = listOf(
            ScopedRecord("north", "north"),
            ScopedRecord("north-east", "north-east"),
            ScopedRecord("upper", "North"),
        )

        val selected = GardenExportScope.forGarden(records, "north") { it.gardenId }

        assertEquals(listOf("north"), selected.map { it.id })
    }
}
