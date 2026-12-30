package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class GardenCalendarRulesTest {
    @Test
    fun monthGridStartsOnMondayAndCalculatesWeeks() {
        val february2026 = YearMonth.of(2026, 2)
        assertEquals(6, GardenCalendarRules.leadingBlankCells(february2026))
        assertEquals(5, GardenCalendarRules.weekCount(february2026))
    }

    @Test
    fun monthsBeginningOnMondayHaveNoLeadingCells() {
        val june2026 = YearMonth.of(2026, 6)
        assertEquals(0, GardenCalendarRules.leadingBlankCells(june2026))
        assertEquals(5, GardenCalendarRules.weekCount(june2026))
    }

    @Test
    fun dueAndOverdueListsAreFilteredCorrectly() {
        val today = LocalDate.of(2026, 6, 15).toEpochDay()
        val overdue = GardenPlant(id = "old", name = "Old", nextWateringEpochDay = today - 2)
        val due = GardenPlant(id = "due", name = "Due", nextWateringEpochDay = today)
        val later = GardenPlant(id = "later", name = "Later", nextWateringEpochDay = today + 3)
        assertEquals(listOf(due), GardenCalendarRules.plantsDueOn(listOf(later, due, overdue), today))
        assertEquals(listOf(overdue), GardenCalendarRules.overduePlants(listOf(later, due, overdue), today))
    }

    @Test
    fun expectedHarvestCalendarFiltersAndSortsWithinDateRange() {
        val plants = listOf(GardenPlant(name = "Later", expectedHarvestEpochDay = 30), GardenPlant(name = "Tomato", expectedHarvestEpochDay = 20), GardenPlant(name = "Basil", expectedHarvestEpochDay = 20), GardenPlant(name = "Unscheduled"))
        assertEquals(listOf("Basil", "Tomato"), GardenCalendarRules.plantsExpectedHarvestOn(plants, 20).map { it.name })
        assertEquals(listOf("Basil", "Tomato", "Later"), GardenCalendarRules.upcomingHarvests(plants, 20, 30).map { it.name })
    }

    @Test
    fun duePlantsAreSortedByName() {
        val day = 21000L
        val plants = listOf(
            GardenPlant(name = "Tomato", nextWateringEpochDay = day),
            GardenPlant(name = "Basil", nextWateringEpochDay = day),
        )
        assertEquals("Basil", GardenCalendarRules.plantsDueOn(plants, day).first().name)
    }

    @Test
    fun agendaCombinesWateringHarvestCareTasksAndIrrigation() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val plants = listOf(GardenPlant(name = "Tomato", nextWateringEpochDay = start, wateringIntervalDays = 7, expectedHarvestEpochDay = start + 5))
        val reminders = listOf(GardenCareReminder(gardenId = "g", title = "Feed", dueEpochDay = start + 2))
        val tasks = listOf(DachaTask(gardenId = "g", title = "Repair fence", dueEpochDay = start + 3), DachaTask(gardenId = "g", title = "Done", dueEpochDay = start + 1, completed = true))
        val systems = listOf(IrrigationSystem(gardenId = "g", name = "Drip", scheduleDays = "MON,WED", startTime = "08:00"))
        val agenda = GardenCalendarRules.agenda(plants, reminders, tasks, systems, start, start + 7)
        assertTrue(agenda.any { it.kind == "WATERING" && it.epochDay == start })
        assertTrue(agenda.any { it.kind == "HARVEST" && it.epochDay == start + 5 })
        assertTrue(agenda.any { it.kind == "CARE" && it.title == "Feed" })
        assertTrue(agenda.any { it.kind == "TASK" && it.title == "Repair fence" })
        assertTrue(agenda.none { it.title == "Done" })
        assertTrue(agenda.any { it.kind == "IRRIGATION" && it.epochDay == start + 2 })
        assertEquals(agenda.sortedBy { it.epochDay }, agenda)
    }

    @Test
    fun agendaExpandsRepeatingCareRemindersAndSkipsDisabledOnes() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val reminders = listOf(
            GardenCareReminder(gardenId = "g", title = "Weekly", dueEpochDay = start - 7, repeatIntervalDays = 7),
            GardenCareReminder(gardenId = "g", title = "Disabled", dueEpochDay = start, enabled = false),
        )
        val agenda = GardenCalendarRules.agenda(emptyList(), reminders, emptyList(), emptyList(), start, start + 14)
        assertEquals(listOf(start, start + 7, start + 14), agenda.map { it.epochDay })
        assertTrue(agenda.all { it.title == "Weekly" })
    }

    @Test
    fun agendaFastForwardsOldRecurringSchedulesAndBuildsCategorySummary() {
        val start = LocalDate.of(2026, 12, 9).toEpochDay()
        val oldPlant = GardenPlant(name = "Old tomato", nextWateringEpochDay = start - 700, wateringIntervalDays = 7)
        val oldReminder = GardenCareReminder(gardenId = "g", title = "Monthly feed", dueEpochDay = start - 728, repeatIntervalDays = 7)
        val tasks = listOf(DachaTask(gardenId = "g", title = "Repair", dueEpochDay = start + 2))
        val agenda = GardenCalendarRules.agenda(listOf(oldPlant), listOf(oldReminder), tasks, emptyList(), start, start + 14)
        assertTrue(agenda.filter { it.kind == "WATERING" }.all { it.epochDay >= start })
        assertTrue(agenda.filter { it.kind == "CARE" }.all { it.epochDay >= start })
        assertEquals(3, agenda.count { it.kind == "WATERING" })
        assertEquals(3, agenda.count { it.kind == "CARE" })
        assertEquals(1, agenda.count { it.kind == "TASK" })
        val plantingDay = start + 4
        val withPlanting = agenda + GardenAgendaItem(plantingDay, "PLANTING", "tomato", "OUTDOOR_PLANTING")
        val summary = GardenCalendarRules.agendaSummary(withPlanting)
        assertEquals(withPlanting.size, summary.total)
        assertEquals(3, summary.watering)
        assertEquals(1, summary.tasks)
        assertEquals(0, summary.harvest)
        assertEquals(1, summary.planting)
        assertEquals(withPlanting.map { it.epochDay }.distinct().size, summary.activeDays)
        assertEquals(withPlanting.minOf { it.epochDay }, summary.nextEpochDay)
    }

    @Test
    fun agendaExpandsRecurringHouseholdTasksAndSkipsCompletedOrUnscheduledTasks() {
        val start = LocalDate.of(2026, 12, 9).toEpochDay()
        val tasks = listOf(
            DachaTask(gardenId = "g", title = "Weekly inspection", dueEpochDay = start - 7, recurrenceIntervalDays = 7),
            DachaTask(gardenId = "g", title = "One-time repair", dueEpochDay = start + 2),
            DachaTask(gardenId = "g", title = "Completed", dueEpochDay = start, recurrenceIntervalDays = 7, completed = true),
            DachaTask(gardenId = "g", title = "No date", recurrenceIntervalDays = 7),
        )
        val agenda = GardenCalendarRules.agenda(emptyList(), emptyList(), tasks, emptyList(), start, start + 14)
        val recurring = agenda.filter { it.title == "Weekly inspection" }
        assertEquals(listOf(start, start + 7, start + 14), recurring.map { it.epochDay })
        assertEquals(1, agenda.count { it.title == "One-time repair" })
        assertTrue(agenda.none { it.title == "Completed" || it.title == "No date" })
    }

    @Test
    fun fullSeasonAgendaExpandsWateringCareAndHouseholdRecurrenceAcross365Days() {
        val start = LocalDate.of(2026, 1, 1).toEpochDay()
        val end = start + 364
        val plants = listOf(
            GardenPlant(gardenId = "north", name = "Tomato", nextWateringEpochDay = start, wateringIntervalDays = 7),
        )
        val reminders = listOf(
            GardenCareReminder(gardenId = "north", title = "Monthly feed", dueEpochDay = start - 30, repeatIntervalDays = 30),
        )
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "Quarterly inspection", dueEpochDay = start + 10, recurrenceIntervalDays = 90),
        )
        val agenda = GardenCalendarRules.agendaForGarden(
            "north", plants, reminders, tasks, emptyList(), start, end,
        )
        assertEquals(53, agenda.count { it.kind == "WATERING" })
        assertEquals(13, agenda.count { it.kind == "CARE" })
        assertEquals(4, agenda.count { it.kind == "TASK" })
        assertTrue(agenda.all { it.epochDay in start..end })
        assertEquals(end, agenda.maxOf { it.epochDay })
    }

    @Test
    fun agendaRejectsRangesBeyondOneYearWithoutPartialResults() {
        val start = LocalDate.of(2026, 1, 1).toEpochDay()
        val plants = listOf(GardenPlant(gardenId = "north", name = "Tomato", nextWateringEpochDay = start))
        assertTrue(GardenCalendarRules.agendaForGarden(
            "north", plants, emptyList(), emptyList(), emptyList(), start, start + 366,
        ).isEmpty())
    }

    @Test
    fun gardenScopedAgendaExcludesRecordsFromOtherGardens() {
        val start = LocalDate.of(2026, 6, 15).toEpochDay()
        val plants = listOf(
            GardenPlant(gardenId = "north", name = "North tomato", nextWateringEpochDay = start),
            GardenPlant(gardenId = "south", name = "South tomato", nextWateringEpochDay = start),
        )
        val reminders = listOf(
            GardenCareReminder(gardenId = "north", title = "North feed", dueEpochDay = start),
            GardenCareReminder(gardenId = "south", title = "South feed", dueEpochDay = start),
        )
        val tasks = listOf(
            DachaTask(gardenId = "north", title = "North fence", dueEpochDay = start),
            DachaTask(gardenId = "south", title = "South fence", dueEpochDay = start),
        )
        val systems = listOf(
            IrrigationSystem(gardenId = "north", name = "North drip", scheduleDays = "MON"),
            IrrigationSystem(gardenId = "south", name = "South drip", scheduleDays = "MON"),
        )
        val agenda = GardenCalendarRules.agendaForGarden(
            " north ", plants, reminders, tasks, systems, start, start,
        )
        assertTrue(agenda.all { !it.title.startsWith("South") })
        assertTrue(agenda.any { it.title == "North tomato" })
        assertTrue(agenda.any { it.title == "North feed" })
        assertTrue(agenda.any { it.title == "North fence" })
        assertTrue(agenda.any { it.title == "North drip" })
        assertTrue(GardenCalendarRules.agendaForGarden(
            " ", plants, reminders, tasks, systems, start, start,
        ).isEmpty())
    }

    @Test
    fun gardenAgendaCanIncludeRegionalPlantingWindows() {
        val start = LocalDate.of(2026, 5, 14).toEpochDay()
        val agenda = GardenCalendarRules.agendaForGarden(
            gardenId = "north",
            plants = emptyList(),
            reminders = emptyList(),
            tasks = emptyList(),
            irrigationSystems = emptyList(),
            fromEpochDay = start,
            throughEpochDay = start + 30,
            plantingRegion = PlantingRegion.CENTRAL_RUSSIA,
            plantingCropIds = listOf("tomato", "tomatoes"),
            plantingPhases = listOf(PlantingPhase.OUTDOOR_PLANTING),
        )
        assertEquals(1, agenda.count { it.kind == "PLANTING" })
        assertEquals("tomato", agenda.single().title)
        assertEquals("OUTDOOR_PLANTING", agenda.single().detail)
        assertEquals(start, agenda.single().epochDay)
    }

    @Test
    fun gardenAgendaIncludesOfflineHarvestEstimateWithoutDuplicatingUserDate() {
        val start = LocalDate.of(2026, 4, 1).toEpochDay()
        val plant = GardenPlant(
            id = "tomato-estimate",
            gardenId = "north",
            name = "Tomato",
            plantedEpochDay = start,
        )
        val estimate = HarvestEstimateRules.estimate(plant, start)
        assertTrue("Tomato should have an offline maturity estimate", estimate != null)
        val expectedDay = estimate!!.expectedEpochDay
        val agenda = GardenCalendarRules.agendaForGarden(
            gardenId = "north",
            plants = listOf(plant),
            reminders = emptyList(),
            tasks = emptyList(),
            irrigationSystems = emptyList(),
            fromEpochDay = start,
            throughEpochDay = start + 365,
            languageTag = "en-IN",
        )
        val harvest = agenda.single { it.title == "Harvest estimate: Tomato" }
        assertEquals(expectedDay, harvest.epochDay)
        assertTrue(harvest.detail.contains("offline crop guide"))
        assertEquals(1, GardenCalendarRules.agendaSummary(agenda).harvest)

        val manuallyScheduled = plant.copy(expectedHarvestEpochDay = expectedDay)
        val manualAgenda = GardenCalendarRules.agendaForGarden(
            gardenId = "north",
            plants = listOf(manuallyScheduled),
            reminders = emptyList(),
            tasks = emptyList(),
            irrigationSystems = emptyList(),
            fromEpochDay = start,
            throughEpochDay = start + 365,
            languageTag = "ru-RU",
        )
        assertEquals(1, manualAgenda.count { it.kind == "HARVEST" })
        assertEquals("Tomato", manualAgenda.single { it.kind == "HARVEST" }.title)
    }

    @Test
    fun plantingAgendaRejectsInvalidOrUnboundedDateRanges() {
        assertTrue(GardenCalendarRules.plantingAgenda(
            listOf("tomato"), PlantingRegion.CENTRAL_RUSSIA,
            listOf(PlantingPhase.OUTDOOR_PLANTING), Long.MIN_VALUE, 0L,
        ).isEmpty())
    }

    @Test
    fun agendaSummaryHandlesEmptyAgenda() {
        val summary = GardenCalendarRules.agendaSummary(emptyList())
        assertEquals(0, summary.total)
        assertEquals(0, summary.activeDays)
        assertEquals(null, summary.nextEpochDay)
    }

    @Test
    fun agendaIgnoresInvalidEpochDaysAcrossAllRecordTypes() {
        val start = LocalDate.of(2026, 12, 9).toEpochDay()
        val plants = listOf(
            GardenPlant(name = "Valid", nextWateringEpochDay = start, expectedHarvestEpochDay = start + 2),
            GardenPlant(name = "Invalid watering", nextWateringEpochDay = Long.MAX_VALUE),
            GardenPlant(name = "Invalid harvest", nextWateringEpochDay = start, expectedHarvestEpochDay = Long.MIN_VALUE),
        )
        val reminders = listOf(
            GardenCareReminder(gardenId = "g", title = "Invalid reminder", dueEpochDay = Long.MAX_VALUE),
            GardenCareReminder(gardenId = "g", title = "Valid reminder", dueEpochDay = start),
        )
        val tasks = listOf(
            DachaTask(gardenId = "g", title = "Invalid task", dueEpochDay = Long.MIN_VALUE, recurrenceIntervalDays = 7),
            DachaTask(gardenId = "g", title = "Valid task", dueEpochDay = start + 1),
        )
        val agenda = GardenCalendarRules.agenda(plants, reminders, tasks, emptyList(), start, start + 7)
        assertTrue(agenda.none { it.kind == "HARVEST" && it.title == "Invalid harvest" })
        assertTrue(agenda.none { it.title == "Invalid reminder" || it.title == "Invalid task" })
        assertTrue(agenda.any { it.kind == "WATERING" && it.title == "Valid" })
        assertTrue(agenda.any { it.kind == "HARVEST" && it.title == "Valid" })
        assertTrue(agenda.any { it.kind == "CARE" && it.title == "Valid reminder" })
        assertTrue(agenda.any { it.kind == "TASK" && it.title == "Valid task" })
    }

    @Test
    fun agendaRejectsUnrepresentableRangeAndReversedRange() {
        assertTrue(GardenCalendarRules.agenda(emptyList(), emptyList(), emptyList(), emptyList(), Long.MIN_VALUE, 0).isEmpty())
        assertTrue(GardenCalendarRules.agenda(emptyList(), emptyList(), emptyList(), emptyList(), 10, 9).isEmpty())
    }

    @Test
    fun agendaRejectsExcessivelyLargeValidRangeToBoundExpansionWork() {
        val start = LocalDate.of(2026, 1, 1).toEpochDay()
        val end = LocalDate.of(2028, 1, 1).toEpochDay()
        val system = IrrigationSystem(gardenId = "g", name = "Daily", scheduleDays = "MON,TUE,WED,THU,FRI,SAT,SUN")
        assertTrue(GardenCalendarRules.agenda(emptyList(), emptyList(), emptyList(), listOf(system), start, end).isEmpty())
    }

    @Test
    fun overduePlantsIgnoreInvalidCurrentAndStoredDates() {
        val validToday = LocalDate.of(2026, 12, 9).toEpochDay()
        val plants = listOf(
            GardenPlant(name = "Old", nextWateringEpochDay = validToday - 1),
            GardenPlant(name = "Invalid", nextWateringEpochDay = Long.MIN_VALUE),
        )
        assertEquals(listOf("Old"), GardenCalendarRules.overduePlants(plants, validToday).map { it.name })
        assertTrue(GardenCalendarRules.overduePlants(plants, Long.MAX_VALUE).isEmpty())
    }

    @Test
    fun fertilizingAgendaPreservesReminderTypePlantAndPracticalNote() {
        val start = LocalDate.of(2026, 12, 12).toEpochDay()
        val reminder = GardenCareReminder(
            gardenId = "g",
            title = "Feed tomatoes",
            plantName = "Tomato",
            type = "FERTILIZE",
            dueEpochDay = start,
            note = "Use the label rate; check soil moisture first",
        )
        val event = GardenCalendarRules.agenda(
            emptyList(), listOf(reminder), emptyList(), emptyList(), start, start,
        ).single()
        assertEquals("CARE", event.kind)
        assertEquals("Feed tomatoes", event.title)
        assertEquals("FERTILIZE · Tomato · Use the label rate; check soil moisture first", event.detail)
    }

}
