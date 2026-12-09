package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DachaTasksFinanceRulesTest {
    @Test
    fun taskCompletionRecordsAndClearsCompletionDate() {
        val task = DachaTask(gardenId = "garden-default", title = "Repair fence")
        val day = LocalDate.of(2026, 12, 9).toEpochDay()
        val completed = DachaTaskRules.setCompleted(task, true, day)
        assertTrue(completed.completed)
        assertEquals(day, completed.completedEpochDay)
        val reopened = DachaTaskRules.setCompleted(completed, false, day + 1)
        assertEquals(false, reopened.completed)
        assertEquals(null, reopened.completedEpochDay)
    }

    @Test
    fun taskPriorityAndFieldsAreNormalized() {
        val task = DachaTaskRules.normalize(DachaTask(gardenId = "", title = "  Fix gate ", priority = "urgent", notes = "N".repeat(1200)))
        assertEquals("garden-default", task.gardenId)
        assertEquals("Fix gate", task.title)
        assertEquals("NORMAL", task.priority)
        assertEquals(1000, task.notes.length)
    }

    @Test
    fun maintenanceTaskDueWindowsExcludeCompletedAndOverdueItems() {
        val today = LocalDate.of(2026, 12, 9).toEpochDay()
        val tasks = listOf(
            DachaTask(gardenId = "g", title = "Overdue mower service", category = "EQUIPMENT", dueEpochDay = today - 1),
            DachaTask(gardenId = "g", title = "Due today", category = "EQUIPMENT", dueEpochDay = today),
            DachaTask(gardenId = "g", title = "Due soon", category = "PROPERTY", dueEpochDay = today + 7),
            DachaTask(gardenId = "g", title = "Completed", category = "EQUIPMENT", dueEpochDay = today + 1, completed = true),
            DachaTask(gardenId = "g", title = "Later", category = "PROPERTY", dueEpochDay = today + 8),
        )
        assertEquals(listOf("Overdue mower service"), DachaTaskRules.overdueTasks(tasks, today).map { it.title })
        assertEquals(listOf("Due today", "Due soon"), DachaTaskRules.dueWithinTasks(tasks, today).map { it.title })
        assertTrue(DachaTaskRules.isOverdue(tasks[0], today))
        assertEquals(false, DachaTaskRules.isOverdue(tasks[3], today))
    }

    @Test
    fun expenseTotalsAreCalculatedAndInvalidAmountsAreRejected() {
        val expenses = listOf(
            GardenExpense(gardenId = "g", description = "Seeds", amount = 120.0),
            GardenExpense(gardenId = "g", description = "Soil", amount = 80.0),
        )
        assertEquals(200.0, GardenExpenseRules.total(expenses), 0.001)
        assertEquals(0.0, GardenExpenseRules.normalize(GardenExpense(gardenId = "g", description = "Bad", amount = -10.0)).amount, 0.001)
    }

    @Test
    fun expenseCurrencyAndDescriptionAreNormalized() {
        val expense = GardenExpenseRules.normalize(GardenExpense(gardenId = "", description = "  Seeds  ", amount = 10.0, currency = "inr"))
        assertEquals("garden-default", expense.gardenId)
        assertEquals("Seeds", expense.description)
        assertEquals("INR", expense.currency)
    }
}
