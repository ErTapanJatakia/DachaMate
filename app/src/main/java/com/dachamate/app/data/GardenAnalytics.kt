package com.dachamate.app.data

import java.time.LocalDate

object GardenAnalyticsRules {
    fun harvestByYear(records: List<HarvestRecord>): Map<Int, Map<String, Double>> =
        records.groupBy { LocalDate.ofEpochDay(it.harvestedEpochDay).year }
            .toSortedMap()
            .mapValues { (_, yearRecords) ->
                yearRecords.groupBy { it.unit }.mapValues { (_, unitRecords) -> unitRecords.sumOf { it.quantity } }
            }

    fun harvestByCrop(records: List<HarvestRecord>): Map<String, Map<String, Double>> =
        records.groupBy { it.plantName }.toSortedMap()
            .mapValues { (_, cropRecords) ->
                cropRecords.groupBy { it.unit }.mapValues { (_, unitRecords) -> unitRecords.sumOf { it.quantity } }
            }

    fun expensesByCategory(records: List<GardenExpense>): Map<String, Double> =
        records.groupBy { it.category.ifBlank { "OTHER" } }.toSortedMap()
            .mapValues { (_, items) -> items.sumOf { it.amount } }

    fun completedTaskCount(tasks: List<DachaTask>): Int = tasks.count { it.completed }

    fun isInSeason(epochDay: Long, year: Int, season: String): Boolean {
        val date = runCatching { LocalDate.ofEpochDay(epochDay) }.getOrNull() ?: return false
        return date.year == year && when (season) {
            "SPRING" -> date.monthValue in 3..5
            "SUMMER" -> date.monthValue in 6..8
            "AUTUMN" -> date.monthValue in 9..11
            "WINTER" -> date.monthValue == 12 || date.monthValue in 1..2
            else -> false
        }
    }

    fun seasonalHarvest(records: List<HarvestRecord>, year: Int, season: String): List<HarvestRecord> =
        records.filter { isInSeason(it.harvestedEpochDay, year, season) }
}

object GardenAnalyticsFormatter {
    fun seasonalReport(
        gardenName: String,
        year: Int,
        season: String,
        harvest: List<HarvestRecord>,
        expenses: List<GardenExpense>,
        tasks: List<DachaTask>,
        careEvents: List<GardenCareEvent>,
    ): String = buildString {
        val seasonalHarvest = GardenAnalyticsRules.seasonalHarvest(harvest, year, season)
        val seasonalExpenses = expenses.filter { GardenAnalyticsRules.isInSeason(it.spentEpochDay, year, season) }
        appendLine("DachaMate — Seasonal report")
        appendLine("Garden: $gardenName")
        appendLine("Period: $season $year")
        appendLine()
        appendLine("HARVEST")
        if (seasonalHarvest.isEmpty()) appendLine("No harvest records for this period.")
        GardenAnalyticsRules.harvestByCrop(seasonalHarvest).forEach { (crop, units) ->
            units.forEach { (unit, quantity) -> appendLine("- $crop: $quantity $unit") }
        }
        appendLine()
        appendLine("EXPENSES")
        GardenAnalyticsRules.expensesByCategory(seasonalExpenses).forEach { (category, amount) ->
            appendLine("- $category: $amount INR")
        }
        appendLine("Total: ${GardenExpenseRules.total(seasonalExpenses)} INR")
        appendLine()
        appendLine("TASKS")
        appendLine("Completed: ${GardenAnalyticsRules.completedTaskCount(tasks)} / ${tasks.size}")
        appendLine()
        appendLine("CARE JOURNAL ENTRIES")
        careEvents.filter { GardenAnalyticsRules.isInSeason(it.epochDay, year, season) }
            .forEach { appendLine("- ${LocalDate.ofEpochDay(it.epochDay)} | ${it.plantName} | ${it.type} | ${it.note}") }
    }
}
