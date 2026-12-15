package com.dachamate.app.data

import java.time.LocalDate

object GardenExportFormatter {
    fun build(
        gardenName: String,
        plants: List<GardenPlant>,
        zones: List<GardenZone>,
        careEvents: List<GardenCareEvent>,
        seeds: List<SeedBatch>,
        soilProfiles: List<SoilProfile>,
        harvestRecords: List<HarvestRecord>,
        harvestSales: List<HarvestSale> = emptyList(),
        propertyRecords: List<DachaPropertyRecord>,
        householdAssets: List<HouseholdAsset>,
        utilityReadings: List<UtilityReading>,
        visits: List<DachaVisit>,
        tasks: List<DachaTask>,
        householdMembers: List<HouseholdMember> = emptyList(),
        expenses: List<GardenExpense>,
        rotationRecords: List<CropRotationRecord>,
        waterSupplies: List<WaterSupplyRecord> = emptyList(),
        greenhouses: List<GreenhouseRecord> = emptyList(),
        climateReadings: List<GreenhouseClimateReading> = emptyList(),
        irrigationSystems: List<IrrigationSystem> = emptyList(),
        irrigationRuns: List<IrrigationRun> = emptyList(),
        completedSeasonalTaskIds: Set<String>,
        purchases: List<GardenPurchase> = emptyList(),
        stockMovements: List<GardenStockMovement> = emptyList(),
        preservationBatches: List<PreservationBatch> = emptyList(),
        infrastructureOverlays: List<GardenInfrastructureOverlay> = emptyList(),
        propertyInspections: List<PropertyInspection> = emptyList(),
    ): String = buildString {
        appendLine("DachaMate — Complete garden and dacha export")
        appendLine("Garden: $gardenName")
        appendLine("Export date: ${LocalDate.now()}")
        appendLine("Format: UTF-8 plain text")
        appendLine()

        appendLine("GARDEN ZONES")
        zones.forEach { appendLine("- ${it.name} | ${it.type}") }
        appendLine()
        appendLine("GARDEN INFRASTRUCTURE OVERLAYS")
        infrastructureOverlays.forEach {
            appendLine("- ${it.label} | type=${it.type} | zone=${it.zoneId} | position=${it.positionX},${it.positionY}")
        }
        appendLine()

        appendLine("PLANTS")
        plants.forEach {
            appendLine("- ${it.name} | variety=${it.variety} | bed=${it.bed} | stage=${it.lifecycleStage} | planted=${date(it.plantedEpochDay)} | expectedHarvest=${it.expectedHarvestEpochDay?.let(::date) ?: "not set"} | wateringIntervalDays=${it.wateringIntervalDays} | timesWatered=${it.timesWatered} | zone=${it.zoneId} | position=${it.positionX},${it.positionY} | photo=${it.photoFileName}")
        }
        appendLine()

        appendLine("CARE JOURNAL")
        careEvents.sortedBy { it.epochDay }.forEach {
            appendLine("- ${date(it.epochDay)} | ${it.plantName} | ${it.type} | ${it.note}")
        }
        appendLine()

        appendLine("SEED BANK")
        seeds.forEach {
            appendLine("- ${it.plantName} | variety=${it.variety} | supplier=${it.supplier} | quantity=${it.quantity} | sown=${it.sownCount} | germinated=${it.germinatedCount} | expiry=${it.expiryEpochDay?.let(::date) ?: "not set"}")
        }
        appendLine()

        appendLine("SOIL PROFILES")
        soilProfiles.forEach {
            appendLine("- ${it.zoneName} | pH=${it.ph ?: "not tested"} | texture=${it.texture} | organicMatter=${it.organicMatter} | notes=${it.notes} | tested=${date(it.testedEpochDay)}")
        }
        appendLine()

        appendLine("HARVEST AND PRODUCE")
        harvestRecords.forEach {
            appendLine("- ${date(it.harvestedEpochDay)} | ${it.plantName} | zone=${it.zoneName.ifBlank { "unassigned" }} | bed=${it.bedName.ifBlank { "unassigned" }} | harvested=${it.quantity} ${it.unit} | remaining=${it.remainingQuantity} ${it.unit} | storage=${it.storageMethod} | notes=${it.notes}")
        }
        appendLine()

        appendLine("RECORDED PRODUCE SALES")
        harvestSales.sortedBy { it.soldEpochDay }.forEach {
            appendLine("- ${date(it.soldEpochDay)} | ${it.cropName} | sold=${it.quantity} ${it.unit} | revenue=${it.amount} ${it.currency} | harvestRecordId=${it.harvestRecordId} | notes=${it.notes}")
        }
        appendLine()

        appendLine("PROPERTY REGISTER")
        propertyRecords.forEach {
            appendLine("- ${it.name} | type=${it.type} | location=${it.location} | condition=${it.condition} | notes=${it.notes}")
        }
        appendLine()
        appendLine("PROPERTY INSPECTION HISTORY")
        propertyInspections.sortedBy { it.inspectedEpochDay }.forEach {
            appendLine("- ${date(it.inspectedEpochDay)} | propertyId=${it.propertyId} | condition=${it.condition} | defects=${it.defects} | action=${it.recommendedAction} | followUpTaskId=${it.followUpTaskId}")
        }
        appendLine()

        appendLine("HOUSEHOLD INVENTORY")
        householdAssets.forEach { asset ->
            val purchaseDate = asset.purchaseEpochDay?.let(::date) ?: "not recorded"
            val warrantyDate = asset.warrantyExpiryEpochDay?.let(::date) ?: "not recorded"
            val identity = listOf(
                asset.manufacturer.takeIf(String::isNotBlank)?.let { "manufacturer=$it" },
                asset.model.takeIf(String::isNotBlank)?.let { "model=$it" },
                asset.serialNumber.takeIf(String::isNotBlank)?.let { "serialNumber=$it" },
            ).filterNotNull().joinToString(" | ")
            appendLine(
                "- ${asset.name} | category=${asset.category} | room=${asset.room} | condition=${asset.condition}" +
                    " | $identity | purchased=$purchaseDate | purchaseCost=${asset.purchaseCost} ${asset.assetCurrency}" +
                    " | usefulLifeYears=${asset.expectedUsefulLifeYears.takeIf { it > 0 } ?: "not recorded"}" +
                    " | warrantyExpiry=$warrantyDate | maintenanceIntervalDays=${asset.maintenanceIntervalDays.takeIf { it > 0 } ?: "not configured"}" +
                    " | notes=${asset.notes}",
            )
        }
        appendLine()

        appendLine("UTILITY READINGS")
        utilityReadings.forEach {
            appendLine("- ${date(it.recordedEpochDay)} | ${it.meterType} | ${it.reading} ${it.unit} | ${it.notes}")
        }
        appendLine()

        appendLine("WATER SUPPLY")
        waterSupplies.forEach {
            appendLine("- ${it.name} | type=${it.sourceType} | available=${it.currentLitres} L | capacity=${it.capacityLitres} L | location=${it.location} | notes=${it.notes} | updated=${date(it.updatedEpochDay)}")
        }
        appendLine()

        appendLine("GREENHOUSES")
        greenhouses.forEach {
            appendLine("- ${it.name} | zone=${it.zoneName} | covering=${it.coveringType} | area=${it.areaSquareMetres} m² | ventilation=${it.ventilation} | heating=${it.heating} | notes=${it.notes}")
        }
        appendLine()

        appendLine("GREENHOUSE CLIMATE LOG")
        climateReadings.sortedBy { it.recordedEpochDay }.forEach {
            val house = greenhouses.firstOrNull { greenhouse -> greenhouse.id == it.greenhouseId }?.name.orEmpty()
            appendLine("- ${date(it.recordedEpochDay)} | ${house} | temperature=${it.temperatureCelsius} °C | humidity=${it.humidityPercent}% | notes=${it.notes}")
        }
        appendLine()

        appendLine("IRRIGATION SYSTEMS")
        irrigationSystems.forEach {
            appendLine("- ${it.name} | method=${it.method} | zone=${it.zoneName} | waterSource=${it.waterSourceName} | days=${it.scheduleDays} | start=${it.startTime} | duration=${it.durationMinutes} min | flow=${it.flowRateLitresPerMinute} L/min | enabled=${it.enabled} | notes=${it.notes}")
        }
        appendLine()

        appendLine("IRRIGATION RUN LOG")
        irrigationRuns.sortedBy { it.recordedEpochDay }.forEach {
            val systemName = irrigationSystems.firstOrNull { system -> system.id == it.systemId }?.name.orEmpty()
            appendLine("- ${date(it.recordedEpochDay)} | ${systemName} | duration=${it.durationMinutes} min | estimated=${it.estimatedLitres} L | notes=${it.notes}")
        }
        appendLine("Total estimated irrigation water: ${IrrigationRules.totalWaterUsed(irrigationRuns)} L")
        appendLine()

        appendLine("DACHA VISITS")
        visits.forEach {
            appendLine("- ${date(it.visitEpochDay)} | activities=${it.activities} | notes=${it.notes}")
        }
        appendLine()

        appendLine("HOUSEHOLD TASKS")
        tasks.forEach {
            appendLine("- ${it.title} | category=${it.category} | assignedTo=${it.assignedTo} | assigneeMemberId=${it.assigneeMemberId} | due=${it.dueEpochDay?.let(::date) ?: "not set"} | priority=${it.priority} | linkedAssetId=${it.linkedAssetId} | partsCost=${it.partsCost} | labourCost=${it.labourCost} | maintenanceCurrency=${it.maintenanceCurrency} | completed=${it.completed} | completedOn=${it.completedEpochDay?.let(::date) ?: "not completed"} | notes=${it.notes}")
        }
        appendLine()

        appendLine("HOUSEHOLD PROFILES")
        householdMembers.forEach { appendLine("- ${it.name} | relationship=${it.relationship} | active=${it.active} | notes=${it.notes}") }
        appendLine()

        appendLine("EXPENSES")
        expenses.forEach {
            appendLine("- ${date(it.spentEpochDay)} | ${it.description} | ${it.amount} ${it.currency} | category=${it.category} | crop=${it.cropName} | purchaseId=${it.purchaseId} | notes=${it.notes}")
        }
        appendLine("Total expenses by currency: ${GardenAnalyticsRules.expensesByCurrency(expenses)}")
        appendLine()

        appendLine("PURCHASE AND SUPPLY STOCK")
        purchases.forEach {
            appendLine("- ${it.name} | category=${it.category} | crop=${it.plantName} | stock=${it.remainingQuantity}/${it.quantity} ${it.unit} | cost=${it.totalCost} ${it.currency} | supplier=${it.supplier} | purchased=${date(it.purchasedEpochDay)} | expiry=${it.expiryEpochDay?.let(::date) ?: "not set"} | notes=${it.notes}")
        }
        appendLine()
        appendLine("STOCK MOVEMENT HISTORY")
        stockMovements.sortedByDescending { it.occurredEpochDay }.forEach {
            val sign = if (it.quantityChange > 0.0) "+" else ""
            appendLine("- ${date(it.occurredEpochDay)} | ${it.itemName} | ${it.movementType} | ${sign}${it.quantityChange} ${it.unit} | crop=${it.cropName} | unitCost=${it.unitCost} ${it.currency} | notes=${it.notes}")
        }
        appendLine("Consumed stock value by crop: ${GardenStockMovementRules.consumptionByCrop(stockMovements)}")
        appendLine()

        appendLine("DATED PRESERVATION BATCHES")
        preservationBatches.sortedBy { it.preservedEpochDay }.forEach {
            appendLine("- ${date(it.preservedEpochDay)} | ${it.cropName} | method=${it.method} | quantity=${it.quantity} ${it.unit} | harvestRecordId=${it.harvestRecordId} | notes=${it.notes}")
        }
        appendLine()

        appendLine("CROP ROTATION")
        rotationRecords.forEach {
            appendLine("- ${it.year} | ${it.zoneName} | ${it.cropName} | family=${it.cropFamily}")
        }
        appendLine()

        appendLine("COMPLETED SEASONAL CHECKLIST ITEMS")
        completedSeasonalTaskIds.sorted().forEach { appendLine("- $it") }
    }

    private fun date(epochDay: Long): String =
        runCatching { LocalDate.ofEpochDay(epochDay).toString() }.getOrDefault("invalid-date")
}
