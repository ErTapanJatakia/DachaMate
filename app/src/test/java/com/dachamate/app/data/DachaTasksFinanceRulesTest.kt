package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DachaTasksFinanceRulesTest {
    @Test
    fun householdMemberUpsertEditsStableProfileAndPreventsDuplicateNamesPerGarden() {
        val north = HouseholdMember(id = "member-1", gardenId = "north", name = "Alex", relationship = "Family")
        val south = north.copy(gardenId = "south", name = "South Alex")
        val edited = HouseholdMemberRules.upsert(
            listOf(north, south),
            north.copy(name = "  Alexandra ", notes = " Updated "),
        )
        assertEquals(2, edited.size)
        assertEquals("member-1", edited.first { it.gardenId == "north" }.id)
        assertEquals("Alexandra", edited.first { it.gardenId == "north" }.name)
        assertEquals("Updated", edited.first { it.gardenId == "north" }.notes)
        val duplicate = HouseholdMemberRules.upsert(edited, HouseholdMember(id = "member-2", gardenId = "north", name = "alexandra"))
        assertEquals(2, duplicate.size)
        val otherGarden = HouseholdMemberRules.upsert(edited, HouseholdMember(id = "member-2", gardenId = "south", name = "Alexandra"))
        assertEquals(3, otherGarden.size)
    }

    @Test
    fun householdMemberActiveListIsGardenScopedAndAlphabetical() {
        val members = listOf(
            HouseholdMember(id = "b", gardenId = "north", name = "  Boris "),
            HouseholdMember(id = "a", gardenId = "north", name = " Alex "),
            HouseholdMember(id = "inactive", gardenId = "north", name = "Inactive", active = false),
            HouseholdMember(id = "south", gardenId = "south", name = "South"),
        )
        assertEquals(listOf("Alex", "Boris"), HouseholdMemberRules.activeForGarden(members, " north ").map { it.name })
    }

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
    fun completedHistoryIsGardenScopedNewestFirstAndBounded() {
        val today = LocalDate.of(2026, 12, 9).toEpochDay()
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Older", completed = true, completedEpochDay = today - 4),
            DachaTask(gardenId = "north", title = "Newest", completed = true, completedEpochDay = today),
            DachaTask(gardenId = "south", title = "Other garden", completed = true, completedEpochDay = today + 1),
            DachaTask(gardenId = "north", title = "Still open", completed = false, completedEpochDay = today + 2),
            DachaTask(gardenId = "north", title = "Legacy completion", completed = true),
        )
        assertEquals(listOf("Newest", "Older", "Legacy completion"),
            DachaTaskRules.completedHistory(tasks, "north").map { it.title })
        assertEquals(listOf("Newest"),
            DachaTaskRules.completedHistory(tasks, "north", limit = 1).map { it.title })
        assertEquals(emptyList<DachaTask>(), DachaTaskRules.completedHistory(tasks, "north", limit = 0))
    }

    @Test
    fun recurringIntervalsExposeSupportedValuesAndPreserveNextOccurrenceSchedule() {
        assertEquals(listOf(0, 7, 14, 30, 60, 90, 180, 365), DachaTaskRules.recurrenceIntervalsDays)
        val today = LocalDate.of(2026, 12, 9).toEpochDay()
        val task = DachaTask(gardenId = "g", title = "Inspect greenhouse", dueEpochDay = today, recurrenceIntervalDays = 30)
        val completed = DachaTaskRules.setCompleted(task, true, today)
        val next = DachaTaskRules.nextOccurrence(completed, today)!!
        assertEquals(today + 30, next.dueEpochDay)
        assertEquals(30, next.recurrenceIntervalDays)
        assertEquals(false, next.completed)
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
    fun recurringTaskCreatesIndependentNextOccurrenceAndPreservesCompletedHistory() {
        val today = LocalDate.of(2026, 12, 9).toEpochDay()
        val task = DachaTask(gardenId = "g", title = "Service mower", category = "EQUIPMENT",
            assignedTo = "Alex", dueEpochDay = today, recurrenceIntervalDays = 30)
        val completed = DachaTaskRules.setCompleted(task, true, today)
        val next = DachaTaskRules.nextOccurrence(completed, today)!!
        assertTrue(completed.completed)
        assertEquals(today, completed.completedEpochDay)
        assertEquals(today + 30, next.dueEpochDay)
        assertEquals(false, next.completed)
        assertEquals(null, next.completedEpochDay)
        assertEquals("Service mower", next.title)
        assertEquals("Alex", next.assignedTo)
        assertTrue(next.id != completed.id)
    }

    @Test
    fun recurringTaskUsesTodayForOverdueCompletionAndRejectsUnsupportedIntervals() {
        val today = LocalDate.of(2026, 12, 9).toEpochDay()
        val overdue = DachaTask(gardenId = "g", title = "Check roof", dueEpochDay = today - 20, recurrenceIntervalDays = 90)
        assertEquals(today + 90, DachaTaskRules.nextOccurrence(overdue, today)?.dueEpochDay)
        assertEquals(null, DachaTaskRules.nextOccurrence(overdue.copy(recurrenceIntervalDays = 45), today))
        assertEquals(0, DachaTaskRules.normalize(overdue.copy(recurrenceIntervalDays = 45)).recurrenceIntervalDays)
    }

    @Test
    fun householdProfilesNormalizeAndFilterByGardenAndActiveStatus() {
        val members = listOf(
            HouseholdMember(gardenId = "g1", name = " Alex ", relationship = "Parent"),
            HouseholdMember(gardenId = "g1", name = "Inactive", active = false),
            HouseholdMember(gardenId = "g2", name = "Other garden"),
        )
        val normalized = HouseholdMemberRules.normalize(members.first())
        assertEquals("Alex", normalized.name)
        assertEquals("g1", normalized.gardenId)
        assertEquals(listOf("Alex"), HouseholdMemberRules.activeForGarden(members, "g1").map { it.name })
        assertEquals(emptyList<HouseholdMember>(), HouseholdMemberRules.activeForGarden(members, "missing"))
    }

    @Test
    fun taskMemberAssignmentUsesStableIdAndRejectsInactiveOrCrossGardenMembers() {
        val alex = HouseholdMember(id = "member-alex", gardenId = "g1", name = "Alex")
        val inactive = HouseholdMember(id = "member-inactive", gardenId = "g1", name = "Inactive", active = false)
        val otherGarden = HouseholdMember(id = "member-other", gardenId = "g2", name = "Other")
        val task = DachaTask(gardenId = "g1", title = "Water beds", assignedTo = "Legacy name")
        val assigned = DachaTaskRules.assignMember(task, alex.id, listOf(alex, inactive, otherGarden))
        assertEquals("member-alex", assigned.assigneeMemberId)
        assertEquals("Alex", assigned.assignedTo)
        val rejected = DachaTaskRules.assignMember(assigned, inactive.id, listOf(alex, inactive, otherGarden))
        assertEquals("", rejected.assigneeMemberId)
        assertEquals("Alex", rejected.assignedTo)
        val crossGarden = DachaTaskRules.assignMember(task, otherGarden.id, listOf(alex, inactive, otherGarden))
        assertEquals("", crossGarden.assigneeMemberId)
        assertEquals("Legacy name", crossGarden.assignedTo)
    }

    @Test
    fun editingHouseholdProfileRefreshesAssignedTaskNamesWithinGarden() {
        val member = HouseholdMember(id = "member-1", gardenId = "north", name = "Alexandra")
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Water beds", assignedTo = "Alex", assigneeMemberId = "member-1"),
            DachaTask(gardenId = "south", title = "Repair gate", assignedTo = "Alex", assigneeMemberId = "member-1"),
            DachaTask(gardenId = "north", title = "Legacy task", assignedTo = "Grandpa"),
        )
        val refreshed = DachaTaskRules.refreshAssigneeNames(tasks, listOf(member), " north ")
        assertEquals("Alexandra", refreshed[0].assignedTo)
        assertEquals("Alex", refreshed[1].assignedTo)
        assertEquals("Grandpa", refreshed[2].assignedTo)
        assertEquals("member-1", refreshed[0].assigneeMemberId)
    }

    @Test
    fun legacyTaskAssigneeRemainsReadableWhenNoMemberIdExists() {
        val legacy = DachaTask(gardenId = "g1", title = "Repair fence", assignedTo = "Grandpa")
        val normalized = DachaTaskRules.normalize(legacy)
        assertEquals("Grandpa", normalized.assignedTo)
        assertEquals("", normalized.assigneeMemberId)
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
    @Test
    fun taskDatesAndGardenScopeAreNormalizedSafely() {
        val invalid = DachaTaskRules.normalize(DachaTask(
            gardenId = " north ", title = "Inspect", dueEpochDay = Long.MAX_VALUE, completedEpochDay = Long.MIN_VALUE,
        ))
        assertEquals("north", invalid.gardenId)
        assertEquals(null, invalid.dueEpochDay)
        assertEquals(null, invalid.completedEpochDay)
    }

    @Test
    fun recurringTasksRejectInvalidDatesAndOverflow() {
        val valid = LocalDate.of(2026, 12, 9).toEpochDay()
        val task = DachaTask(gardenId = "g", title = "Inspect", dueEpochDay = valid, recurrenceIntervalDays = 30)
        assertEquals(null, DachaTaskRules.nextOccurrence(task, Long.MAX_VALUE))
        assertEquals(null, DachaTaskRules.nextOccurrence(task.copy(dueEpochDay = Long.MAX_VALUE), valid))
        assertEquals(false, DachaTaskRules.isDueWithin(task.copy(dueEpochDay = valid + 1), valid, Long.MAX_VALUE))
        assertEquals(false, DachaTaskRules.isOverdue(task.copy(dueEpochDay = Long.MAX_VALUE), valid))
    }

    @Test
    fun completionAndDueWindowsRejectInvalidTodayValues() {
        val task = DachaTask(gardenId = "g", title = "Repair", dueEpochDay = 10)
        val completed = DachaTaskRules.setCompleted(task, true, Long.MAX_VALUE)
        assertEquals(false, completed.completed)
        assertEquals(null, completed.completedEpochDay)
        assertEquals(false, DachaTaskRules.isDueWithin(task, Long.MIN_VALUE))
    }

    @Test
    fun expenseDatesStayWithinSupportedCalendarRange() {
        val normalized = GardenExpenseRules.normalize(
            GardenExpense(gardenId = "g", description = "Seeds", amount = 10.0, spentEpochDay = Long.MAX_VALUE),
        )
        assertTrue(runCatching { LocalDate.ofEpochDay(normalized.spentEpochDay) }.isSuccess)
    }
    @Test
    fun householdMaintenanceDashboardSeparatesStatusesAndCountsByGarden() {
        val today = LocalDate.of(2026, 12, 14).toEpochDay()
        val tasks = listOf(
            DachaTask(gardenId = "g1", title = "Overdue boiler", category = "PROPERTY", dueEpochDay = today - 1, priority = "HIGH"),
            DachaTask(gardenId = "g1", title = "Today roof check", dueEpochDay = today),
            DachaTask(gardenId = "g1", title = "Upcoming septic service", dueEpochDay = today + 5),
            DachaTask(gardenId = "g1", title = "Scheduled fence paint", dueEpochDay = today + 20),
            DachaTask(gardenId = "g1", title = "No due date", dueEpochDay = null),
            DachaTask(gardenId = "g1", title = "Completed task", dueEpochDay = today, completed = true),
            DachaTask(gardenId = "g2", title = "Other garden overdue", dueEpochDay = today - 2),
        )
        val counts = DachaTaskRules.maintenanceCounts(tasks, "g1", today)
        assertEquals(1, counts["OVERDUE"])
        assertEquals(1, counts["TODAY"])
        assertEquals(1, counts["UPCOMING"])
        assertEquals(1, counts["SCHEDULED"])
        assertEquals(1, counts["UNSCHEDULED"])
        assertEquals(listOf("Overdue boiler"), DachaTaskRules.maintenanceTasks(tasks, "g1", today, "OVERDUE").map { it.title })
        assertEquals(listOf("Today roof check"), DachaTaskRules.maintenanceTasks(tasks, "g1", today, "TODAY").map { it.title })
        assertEquals(listOf("Upcoming septic service"), DachaTaskRules.maintenanceTasks(tasks, "g1", today, "UPCOMING").map { it.title })
        assertEquals(listOf("No due date"), DachaTaskRules.maintenanceTasks(tasks, "g1", today, "UNSCHEDULED").map { it.title })
        assertEquals(5, DachaTaskRules.maintenanceTasks(tasks, "g1", today).size)
    }

    @Test
    fun householdMaintenancePrioritizesHighPriorityThenEarliestDueDate() {
        val today = LocalDate.of(2026, 12, 14).toEpochDay()
        val tasks = listOf(
            DachaTask(gardenId = "g", title = "Normal urgent", dueEpochDay = today - 2),
            DachaTask(gardenId = "g", title = "High later", dueEpochDay = today + 4, priority = "HIGH"),
            DachaTask(gardenId = "g", title = "High sooner", dueEpochDay = today + 1, priority = "HIGH"),
        )
        assertEquals(
            listOf("High sooner", "High later", "Normal urgent"),
            DachaTaskRules.maintenanceTasks(tasks, "g", today).map { it.title },
        )
    }

    @Test
    fun maintenanceStatusTreatsInvalidDatesAsUnscheduledAndKeepsCompletedSeparate() {
        val today = LocalDate.of(2026, 12, 14).toEpochDay()
        assertEquals("UNSCHEDULED", DachaTaskRules.maintenanceStatus(
            DachaTask(gardenId = "g", title = "Invalid", dueEpochDay = Long.MAX_VALUE), today,
        ))
        assertEquals("COMPLETED", DachaTaskRules.maintenanceStatus(
            DachaTask(gardenId = "g", title = "Done", completed = true, dueEpochDay = today - 1), today,
        ))
    }

    @Test
    fun completionHistoryPreservesValidPreEpochCompletionDates() {
        val task = DachaTask(gardenId = "north", title = "Historic pruning", completed = true, completedEpochDay = -1L)
        val completed = DachaTaskRules.setCompleted(task, true, -2L)
        assertTrue(completed.completed)
        assertEquals(-2L, completed.completedEpochDay)
        assertEquals(-2L, DachaTaskRules.completedHistory(listOf(completed), "north").single().completedEpochDay)
    }

    @Test
    fun maintenanceTaskUpsertPreservesStableIdAndIsGardenScoped() {
        val north = DachaTask(id = "task-1", gardenId = "north", title = "Old title")
        val south = north.copy(gardenId = "south", title = "South task")
        val updated = DachaTaskRules.upsert(listOf(north, south), north.copy(title = "Updated title", priority = "HIGH"))
        assertEquals(2, updated.size)
        assertEquals("Updated title", updated.first { it.gardenId == "north" }.title)
        assertEquals("HIGH", updated.first { it.gardenId == "north" }.priority)
        assertEquals("South task", updated.first { it.gardenId == "south" }.title)
        assertEquals("task-1", updated.first { it.gardenId == "north" }.id)
    }

    @Test
    fun maintenanceTaskRemovalCannotDeleteAcrossGardensOrWithBlankScope() {
        val north = DachaTask(id = "shared", gardenId = "north", title = "North service")
        val south = north.copy(gardenId = "south", title = "South service")
        assertEquals(2, DachaTaskRules.remove(listOf(north, south), " ", "shared").size)
        val remaining = DachaTaskRules.remove(listOf(north, south), "north", "shared")
        assertEquals(1, remaining.size)
        assertEquals("south", remaining.single().gardenId)
    }
    @Test
    fun recurringMaintenanceCreatesNextGardenScopedOccurrenceAndPreservesAssignment() {
        val today = LocalDate.of(2026, 12, 15).toEpochDay()
        val original = DachaTask(
            id = "boiler-service", gardenId = "north", title = "Annual boiler service",
            category = "EQUIPMENT", assignedTo = "Alex", assigneeMemberId = "member-1",
            dueEpochDay = today - 2, priority = "HIGH", completed = true,
            completedEpochDay = today, notes = "Keep service receipt",
            recurrenceIntervalDays = 365,
        )
        val next = DachaTaskRules.nextOccurrence(original, today)!!
        assertNotEquals(original.id, next.id)
        assertEquals(original.gardenId, next.gardenId)
        assertEquals(original.title, next.title)
        assertEquals(original.category, next.category)
        assertEquals(original.assignedTo, next.assignedTo)
        assertEquals(original.assigneeMemberId, next.assigneeMemberId)
        assertEquals(original.priority, next.priority)
        assertEquals(original.notes, next.notes)
        assertEquals(today + 365, next.dueEpochDay)
        assertEquals(false, next.completed)
        assertEquals(null, next.completedEpochDay)
    }

    @Test
    fun maintenanceCostFieldsAreBoundedAndCurrencyIsNormalized() {
        val task = DachaTaskRules.normalize(DachaTask(
            gardenId = "north", title = "Repair", partsCost = 12.5, labourCost = 8.0,
            maintenanceCurrency = " inr ",
        ))
        assertEquals(12.5, task.partsCost, 0.001)
        assertEquals(8.0, task.labourCost, 0.001)
        assertEquals("INR", task.maintenanceCurrency)

        val malformed = DachaTaskRules.normalize(task.copy(
            partsCost = Double.NaN, labourCost = -5.0, maintenanceCurrency = "US",
        ))
        assertEquals(0.0, malformed.partsCost, 0.0)
        assertEquals(0.0, malformed.labourCost, 0.0)
        assertEquals("INR", malformed.maintenanceCurrency)
    }
    @Test
    fun removingProfilePreservesTaskAttributionAndOtherGardenAssignments() {
        val member = HouseholdMember(id = "member-7", gardenId = "north", name = "Alex")
        val linkedOpen = DachaTask(id = "open-1", gardenId = "north", title = "Repair gate", assignedTo = "Alex", assigneeMemberId = "member-7")
        val linkedHistory = linkedOpen.copy(id = "done-1", title = "Paint fence", completed = true, assignedTo = "Alexandra")
        val otherGarden = linkedOpen.copy(id = "south-1", gardenId = "south")
        val legacyNameOnly = linkedOpen.copy(id = "legacy", assigneeMemberId = "")
        val unrelatedProfile = member.copy(id = "south-member", gardenId = "south", name = "Sam")

        val (remaining, updatedTasks) = DachaTaskRules.removeProfile(
            listOf(member, unrelatedProfile), listOf(linkedOpen, linkedHistory, otherGarden, legacyNameOnly),
            " north ", " member-7 ",
        )

        assertEquals(listOf(unrelatedProfile), remaining)
        assertEquals("", updatedTasks.first { it.id == "open-1" }.assigneeMemberId)
        assertEquals("Alex", updatedTasks.first { it.id == "open-1" }.assignedTo)
        assertEquals("", updatedTasks.first { it.id == "done-1" }.assigneeMemberId)
        assertEquals("Alexandra", updatedTasks.first { it.id == "done-1" }.assignedTo)
        assertEquals("member-7", updatedTasks.first { it.id == "south-1" }.assigneeMemberId)
        assertEquals("", updatedTasks.first { it.id == "legacy" }.assigneeMemberId)
    }

    @Test
    fun removingUnknownOrUnscopedProfileDoesNotMutateRecords() {
        val member = HouseholdMember(id = "member-1", gardenId = "north", name = "Alex")
        val task = DachaTask(gardenId = "north", title = "Check pump", assignedTo = "Alex", assigneeMemberId = "member-1")
        assertEquals(listOf(member) to listOf(task), DachaTaskRules.removeProfile(listOf(member), listOf(task), "south", "member-1"))
        assertEquals(listOf(member) to listOf(task), DachaTaskRules.removeProfile(listOf(member), listOf(task), " ", "member-1"))
        assertEquals(listOf(member) to listOf(task), DachaTaskRules.removeProfile(listOf(member), listOf(task), "north", "missing"))
    }

    @Test
    fun householdWorkloadIsGardenScopedAndSeparatesOpenOverdueTodayAndCompleted() {
        val today = java.time.LocalDate.of(2026, 12, 15).toEpochDay()
        val member = HouseholdMember(id = "member-1", gardenId = "north", name = "Alex")
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Late", assigneeMemberId = "member-1", dueEpochDay = today - 1),
            DachaTask(gardenId = "north", title = "Today", assigneeMemberId = "member-1", dueEpochDay = today),
            DachaTask(gardenId = "north", title = "Done", assigneeMemberId = "member-1", completed = true, completedEpochDay = today),
            DachaTask(gardenId = "south", title = "Other garden", assigneeMemberId = "member-1", dueEpochDay = today - 1),
            DachaTask(gardenId = "north", title = "Legacy name only", assignedTo = "Alex", dueEpochDay = today),
        )
        val workload = HouseholdMemberRules.workload(member, tasks, today)
        assertEquals(2, workload.open)
        assertEquals(1, workload.overdue)
        assertEquals(1, workload.dueToday)
        assertEquals(1, workload.completed)
    }

    @Test
    fun unassignedOpenTaskCountExcludesLegacyNamesCompletedAndOtherGardens() {
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Unassigned"),
            DachaTask(gardenId = "north", title = "Legacy name", assignedTo = "Alex"),
            DachaTask(gardenId = "north", title = "Completed", completed = true),
            DachaTask(gardenId = "south", title = "Other garden"),
        )
        assertEquals(1, HouseholdMemberRules.unassignedOpenTaskCount(tasks, " north "))
        assertEquals(0, HouseholdMemberRules.unassignedOpenTaskCount(tasks, " "))
    }

    @Test
    fun householdWorkloadIgnoresMissingDueDatesAndRejectsInvalidReferenceDate() {
        val today = LocalDate.of(2026, 12, 24).toEpochDay()
        val member = HouseholdMember(id = "member-1", gardenId = "north", name = "Alex")
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "No due date", assigneeMemberId = "member-1"),
            DachaTask(gardenId = "north", title = "Invalid due date", assigneeMemberId = "member-1", dueEpochDay = Long.MAX_VALUE),
            DachaTask(gardenId = "north", title = "Completed overdue", assigneeMemberId = "member-1", completed = true, dueEpochDay = today - 1),
        )
        val workload = HouseholdMemberRules.workload(member, tasks, today)
        assertEquals(2, workload.open)
        assertEquals(0, workload.overdue)
        assertEquals(0, workload.dueToday)
        assertEquals(1, workload.completed)
        assertEquals(HouseholdMemberWorkload(), HouseholdMemberRules.workload(member, tasks, Long.MAX_VALUE))
    }

}

