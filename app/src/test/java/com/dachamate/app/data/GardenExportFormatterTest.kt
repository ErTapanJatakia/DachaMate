package com.dachamate.app.data

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GardenExportFormatterTest {
    @Test
    fun exportsAllMajorGardenAndDachaSections() {
        val text = GardenExportFormatter.build(
            gardenName = "North garden",
            plants = listOf(GardenPlant(name = "Tomato", plantedEpochDay = LocalDate.of(2026, 5, 1).toEpochDay(), expectedHarvestEpochDay = LocalDate.of(2026, 8, 15).toEpochDay())),
            zones = listOf(GardenZone(gardenId = "garden-default", name = "North bed")),
            careEvents = listOf(GardenCareEvent(gardenId = "garden-default", plantName = "Tomato", type = "WATERED")),
            seeds = listOf(SeedBatch(gardenId = "garden-default", plantName = "Tomato")),
            soilProfiles = listOf(SoilProfile(gardenId = "garden-default", zoneName = "North bed")),
            harvestRecords = listOf(HarvestRecord(gardenId = "garden-default", plantName = "Tomato", quantity = 1.0, unit = "kg", zoneName = "North bed", bedName = "North bed")),
            propertyRecords = listOf(DachaPropertyRecord(gardenId = "garden-default", name = "Shed")),
            householdAssets = listOf(HouseholdAsset(gardenId = "garden-default", name = "Mower")),
            utilityReadings = listOf(UtilityReading(gardenId = "garden-default", meterType = "WATER", reading = 12.0, unit = "m3")),
            visits = listOf(DachaVisit(gardenId = "garden-default", activities = "Weeding")),
            tasks = listOf(DachaTask(gardenId = "garden-default", title = "Repair gate")),
            expenses = listOf(GardenExpense(gardenId = "garden-default", description = "Seeds", amount = 50.0)),
            rotationRecords = listOf(CropRotationRecord(gardenId = "garden-default", zoneId = "z1", zoneName = "North bed", cropName = "Tomato", cropFamily = "SOLANACEAE", year = 2026)),
            waterSupplies = listOf(WaterSupplyRecord(gardenId = "garden-default", name = "Rain tank", sourceType = "RAINWATER", capacityLitres = 1000.0, currentLitres = 750.0)),
            greenhouses = listOf(GreenhouseRecord(gardenId = "garden-default", name = "Glasshouse", coveringType = "GLASS")),
            climateReadings = listOf(GreenhouseClimateReading(gardenId = "garden-default", greenhouseId = "gh-1", temperatureCelsius = 22.0, humidityPercent = 70)),
            irrigationSystems = listOf(IrrigationSystem(gardenId = "garden-default", name = "Drip line", method = "DRIP")),
            irrigationRuns = listOf(IrrigationRun(gardenId = "garden-default", systemId = "ir-1", durationMinutes = 15, estimatedLitres = 20.0)),
            completedSeasonalTaskIds = setOf("spring-soil"),
            purchases = listOf(GardenPurchase(gardenId = "garden-default", name = "Compost", plantName = "Tomato", quantity = 10.0, remainingQuantity = 6.0, unit = "kg", totalCost = 250.0, currency = "INR", supplier = "Local nursery")),
            stockMovements = listOf(GardenStockMovement(gardenId = "garden-default", purchaseId = "p1", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", cropName = "Tomato", unitCost = 25.0, currency = "INR", notes = "Bed feeding")),
            infrastructureOverlays = listOf(GardenInfrastructureOverlay(gardenId = "garden-default", zoneId = "z1", type = "PATH", label = "North path", positionX = 2, positionY = 3)),
            propertyInspections = listOf(PropertyInspection(gardenId = "garden-default", propertyId = "shed-1", inspectedEpochDay = LocalDate.of(2026, 6, 1).toEpochDay(), condition = "FAIR", defects = "Loose roof panel")),
        )
        listOf(
            "North garden", "GARDEN ZONES", "PLANTS", "expectedHarvest=2026-08-15", "CARE JOURNAL", "SEED BANK", "PURCHASE AND SUPPLY STOCK", "Compost", "North bed", "crop=Tomato",
            "SOIL PROFILES", "HARVEST AND PRODUCE", "bed=North bed", "PROPERTY REGISTER", "HOUSEHOLD INVENTORY",
            "UTILITY READINGS", "WATER SUPPLY", "Rain tank", "GREENHOUSES", "Glasshouse", "GREENHOUSE CLIMATE LOG", "IRRIGATION SYSTEMS", "Drip line", "IRRIGATION RUN LOG", "DACHA VISITS", "HOUSEHOLD TASKS", "EXPENSES", "CROP ROTATION",
            "spring-soil", "STOCK MOVEMENT HISTORY", "CONSUMPTION", "Bed feeding", "Consumed stock value by crop", "GARDEN INFRASTRUCTURE OVERLAYS", "North path", "PROPERTY INSPECTION HISTORY", "Loose roof panel",
        ).forEach { assertTrue("Missing export section/value: $it", text.contains(it)) }
    }
    @Test
    fun exportIncludesEquipmentLifecycleMetadataAndMaintenanceCosts() {
        val purchaseDay = LocalDate.of(2024, 3, 10).toEpochDay()
        val warrantyDay = LocalDate.of(2027, 3, 10).toEpochDay()
        val export = GardenExportFormatter.build(
            gardenName = "Workshop garden",
            plants = emptyList(), zones = emptyList(), careEvents = emptyList(), seeds = emptyList(),
            soilProfiles = emptyList(), harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = listOf(HouseholdAsset(
                id = "mower-1", gardenId = "g1", name = "Lawn mower", category = "EQUIPMENT",
                manufacturer = "North Tools", model = "NT-42", serialNumber = "SN-0042",
                purchaseEpochDay = purchaseDay, purchaseCost = 12500.0, assetCurrency = "INR",
                expectedUsefulLifeYears = 8, warrantyExpiryEpochDay = warrantyDay, maintenanceIntervalDays = 90,
            )),
            utilityReadings = emptyList(), visits = emptyList(),
            tasks = listOf(DachaTask(
                id = "service-1", gardenId = "g1", title = "Annual mower service",
                linkedAssetId = "mower-1", partsCost = 850.0, labourCost = 600.0, maintenanceCurrency = "INR",
            )),
            expenses = emptyList(), rotationRecords = emptyList(), completedSeasonalTaskIds = emptySet(),
        )

        listOf(
            "HOUSEHOLD INVENTORY", "Lawn mower", "manufacturer=North Tools", "model=NT-42",
            "serialNumber=SN-0042", "purchased=2024-03-10", "purchaseCost=12500.0 INR",
            "usefulLifeYears=8", "warrantyExpiry=2027-03-10", "maintenanceIntervalDays=90",
            "Annual mower service", "linkedAssetId=mower-1", "partsCost=850.0",
            "labourCost=600.0", "maintenanceCurrency=INR",
        ).forEach { assertTrue("Missing equipment export field: $it", export.contains(it)) }
    }

    @Test
    fun exportIncludesRecordedHarvestSalesAndCurrency() {
        val export = GardenExportFormatter.build(
            gardenName = "North Garden",
            plants = emptyList(), zones = emptyList(), careEvents = emptyList(), seeds = emptyList(),
            soilProfiles = emptyList(), harvestRecords = emptyList(),
            harvestSales = listOf(HarvestSale(
                gardenId = "g", harvestRecordId = "h1", cropName = "Tomato",
                quantity = 2.5, unit = "kg", amount = 125.0, currency = "INR",
            )),
            propertyRecords = emptyList(), householdAssets = emptyList(), utilityReadings = emptyList(),
            visits = emptyList(), tasks = emptyList(), expenses = emptyList(), rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
        )
        assertTrue(export.contains("RECORDED PRODUCE SALES"))
        assertTrue(export.contains("Tomato"))
        assertTrue(export.contains("125.0 INR"))
    }

}
