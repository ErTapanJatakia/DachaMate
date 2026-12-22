package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonalChecklistRulesTest {
    private val tasks = listOf(
        SeasonalTask("spring-soil", "SPRING", "GARDEN", "Почва", "Soil", "Детали", "Details"),
        SeasonalTask("spring-tools", "SPRING", "PROPERTY", "Инструменты", "Tools", "Детали", "Details"),
        SeasonalTask("summer-water", "SUMMER", "GARDEN", "Полив", "Water", "Детали", "Details"),
        SeasonalTask("autumn-roof", "AUTUMN", "PROPERTY", "Крыша", "Roof", "Детали", "Details"),
    )

    @Test
    fun seasonalProgressCountsOnlyTasksForRequestedSeason() {
        val result = SeasonalChecklistRules.progress(
            season = "SPRING",
            tasks = tasks,
            completedTaskIds = setOf("spring-soil", "summer-water", "stale-id"),
        )

        assertEquals(2, result.totalTasks)
        assertEquals(1, result.completedTasks)
        assertEquals(1, result.outstandingTasks)
        assertEquals(50, result.completionPercent)
        assertEquals(mapOf("GARDEN" to 1), result.completedByCategory)
        assertEquals(mapOf("PROPERTY" to 1), result.outstandingByCategory)
        assertEquals("spring-tools", result.nextOutstandingTask?.id)
        assertFalse(result.isComplete)
    }

    @Test
    fun annualProgressUsesStableSeasonOrderAndWeightedTaskTotals() {
        val progress = SeasonalChecklistRules.annualProgress(
            tasks,
            setOf("spring-soil", "spring-tools", "summer-water"),
        )

        assertEquals(listOf("SPRING", "SUMMER", "AUTUMN", "WINTER"), progress.map { it.season })
        assertEquals(100, progress[0].completionPercent)
        assertTrue(progress[0].isComplete)
        assertEquals(75, SeasonalChecklistRules.annualCompletionPercent(progress))
    }

    @Test
    fun outstandingTasksCanBeFilteredBySeasonWithoutMutatingInput() {
        val completed = setOf("spring-soil")
        val result = SeasonalChecklistRules.outstandingTasks(tasks, completed, "SPRING")

        assertEquals(listOf("spring-tools"), result.map { it.id })
        assertEquals(4, tasks.size)
        assertEquals(listOf("spring-tools", "summer-water", "autumn-roof"),
            SeasonalChecklistRules.outstandingTasks(tasks, completed).map { it.id })
    }

    @Test
    fun duplicateTaskIdsDoNotInflateProgressAndEmptySeasonsAreSafe() {
        val duplicated = tasks + tasks.first()
        val spring = SeasonalChecklistRules.progress("SPRING", duplicated, setOf("spring-soil", "spring-tools"))
        val winter = SeasonalChecklistRules.progress("WINTER", tasks, emptySet())

        assertEquals(2, spring.totalTasks)
        assertEquals(100, spring.completionPercent)
        assertTrue(spring.isComplete)
        assertEquals(0, winter.totalTasks)
        assertEquals(0, winter.completionPercent)
        assertFalse(winter.isComplete)
        assertNull(winter.nextOutstandingTask)
    }

    @Test
    fun annualCompletionIsWeightedByActualChecklistSize() {
        val uneven = listOf(
            SeasonalChecklistProgress("SPRING", 9, 9, 0, 100, emptyMap(), emptyMap(), null),
            SeasonalChecklistProgress("SUMMER", 1, 0, 1, 0, emptyMap(), emptyMap(), null),
        )

        assertEquals(90, SeasonalChecklistRules.annualCompletionPercent(uneven))
    }
}
