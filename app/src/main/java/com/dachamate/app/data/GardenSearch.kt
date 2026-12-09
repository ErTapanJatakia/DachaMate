package com.dachamate.app.data

import java.time.LocalDate

data class GardenSearchResult(
    val id: String,
    val category: String,
    val title: String,
    val detail: String,
)

object GardenSearchRules {
    fun search(
        query: String,
        gardenId: String,
        plants: List<GardenPlant>,
        zones: List<GardenZone>,
        careEvents: List<GardenCareEvent>,
        seeds: List<SeedBatch>,
        soilProfiles: List<SoilProfile>,
        harvestRecords: List<HarvestRecord>,
        propertyRecords: List<DachaPropertyRecord>,
        householdAssets: List<HouseholdAsset>,
        utilityReadings: List<UtilityReading>,
        visits: List<DachaVisit>,
        tasks: List<DachaTask>,
        expenses: List<GardenExpense>,
        rotationRecords: List<CropRotationRecord>,
        careReminders: List<GardenCareReminder>,
        waterSupplies: List<WaterSupplyRecord>,
        greenhouses: List<GreenhouseRecord>,
        climateReadings: List<GreenhouseClimateReading>,
        irrigationSystems: List<IrrigationSystem>,
        irrigationRuns: List<IrrigationRun>,
        purchases: List<GardenPurchase> = emptyList(),
    ): List<GardenSearchResult> {
        val term = query.trim()
        if (term.isBlank()) return emptyList()
        val results = mutableListOf<GardenSearchResult>()

        fun add(id: String, category: String, title: String, detail: String, vararg searchable: String) {
            if (searchable.any { it.contains(term, ignoreCase = true) }) {
                results += GardenSearchResult(id, category, title, detail)
            }
        }

        plants.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "PLANT", it.name, listOf(it.variety, it.bed, it.lifecycleStage).filter { it.isNotBlank() }.joinToString(" · "),
                it.name, it.variety, it.bed, it.lifecycleStage)
        }
        zones.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "ZONE", it.name, it.type, it.name, it.type)
        }
        careEvents.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "CARE", it.plantName, listOf(it.type, it.note).filter { it.isNotBlank() }.joinToString(" · "),
                it.plantName, it.type, it.note)
        }
        seeds.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "SEED", it.plantName, listOf(it.variety, it.supplier).filter { it.isNotBlank() }.joinToString(" · "),
                it.plantName, it.variety, it.supplier)
        }
        soilProfiles.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "SOIL", it.zoneName, listOf(it.texture, it.notes).filter { it.isNotBlank() }.joinToString(" · "),
                it.zoneName, it.texture, it.organicMatter, it.notes)
        }
        harvestRecords.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "HARVEST", it.plantName, "${it.quantity} ${it.unit} · ${it.storageMethod}",
                it.plantName, it.storageMethod, it.notes)
        }
        propertyRecords.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "PROPERTY", it.name, listOf(it.type, it.location, it.condition).filter { it.isNotBlank() }.joinToString(" · "),
                it.name, it.type, it.location, it.condition, it.notes)
        }
        householdAssets.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "INVENTORY", it.name, listOf(it.category, it.room, it.condition).filter { it.isNotBlank() }.joinToString(" · "),
                it.name, it.category, it.room, it.condition, it.notes)
        }
        utilityReadings.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "UTILITY", it.meterType, "${it.reading} ${it.unit} · ${date(it.recordedEpochDay)}",
                it.meterType, it.unit, it.notes, it.reading.toString())
        }
        visits.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "VISIT", date(it.visitEpochDay), listOf(it.activities, it.notes).filter { it.isNotBlank() }.joinToString(" · "),
                it.activities, it.notes, date(it.visitEpochDay))
        }
        tasks.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "TASK", it.title, listOf(it.category, it.assignedTo, if (it.completed) "completed" else "open").filter { it.isNotBlank() }.joinToString(" · "),
                it.title, it.category, it.assignedTo, it.notes, if (it.completed) "completed" else "open")
        }
        expenses.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "EXPENSE", it.description, "${it.amount} ${it.currency} · ${it.category}",
                it.description, it.category, it.notes, it.amount.toString(), it.cropName)
        }
        purchases.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "PURCHASE", it.name, "${it.remainingQuantity}/${it.quantity} ${it.unit} · ${it.totalCost} ${it.currency} · ${it.supplier}",
                it.name, it.category, it.plantName, it.supplier, it.notes, it.currency)
        }
        rotationRecords.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "ROTATION", it.cropName, "${it.zoneName} · ${it.cropFamily} · ${it.year}",
                it.cropName, it.zoneName, it.cropFamily, it.year.toString())
        }
        careReminders.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "REMINDER", it.title, listOf(it.plantName, it.type, date(it.dueEpochDay)).filter { it.isNotBlank() }.joinToString(" · "),
                it.title, it.plantName, it.type, it.note, date(it.dueEpochDay))
        }
        waterSupplies.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "WATER", it.name, "${it.sourceType} · ${it.currentLitres}/${it.capacityLitres} L",
                it.name, it.sourceType, it.location, it.notes, it.currentLitres.toString(), it.capacityLitres.toString())
        }
        greenhouses.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "GREENHOUSE", it.name, listOf(it.coveringType, it.zoneName, it.heating, it.ventilation).filter { it.isNotBlank() }.joinToString(" · "),
                it.name, it.coveringType, it.zoneName, it.heating, it.ventilation, it.notes)
        }
        climateReadings.filter { it.gardenId == gardenId }.forEach {
            val greenhouseName = greenhouses.firstOrNull { house -> house.id == it.greenhouseId }?.name.orEmpty()
            add(it.id, "CLIMATE", greenhouseName.ifBlank { date(it.recordedEpochDay) },
                "${it.temperatureCelsius} °C · ${it.humidityPercent}%",
                greenhouseName, it.temperatureCelsius.toString(), it.humidityPercent.toString(), it.notes, date(it.recordedEpochDay))
        }
        irrigationSystems.filter { it.gardenId == gardenId }.forEach {
            add(it.id, "IRRIGATION", it.name, listOf(it.method, it.zoneName, it.waterSourceName, it.scheduleDays, it.startTime).filter { it.isNotBlank() }.joinToString(" · "),
                it.name, it.method, it.zoneName, it.waterSourceName, it.scheduleDays, it.startTime, it.notes)
        }
        irrigationRuns.filter { it.gardenId == gardenId }.forEach {
            val systemName = irrigationSystems.firstOrNull { system -> system.id == it.systemId }?.name.orEmpty()
            add(it.id, "IRRIGATION_RUN", systemName.ifBlank { date(it.recordedEpochDay) },
                "${it.durationMinutes} min · ${it.estimatedLitres} L",
                systemName, it.durationMinutes.toString(), it.estimatedLitres.toString(), it.notes, date(it.recordedEpochDay))
        }

        return results.sortedWith(compareBy<GardenSearchResult>({ it.category }, { it.title.lowercase() })).take(50)
    }

    private fun date(epochDay: Long): String =
        runCatching { LocalDate.ofEpochDay(epochDay).toString() }.getOrDefault(epochDay.toString())
}
