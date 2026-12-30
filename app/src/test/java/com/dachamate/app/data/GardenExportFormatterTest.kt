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
            householdAssets = listOf(HouseholdAsset(gardenId = "garden-default", name = "Mower", barcode = "1234567890", photoFileName = "asset-mower.img")),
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
            "SOIL PROFILES", "HARVEST AND PRODUCE", "bed=North bed", "PROPERTY REGISTER", "HOUSEHOLD INVENTORY", "barcode=1234567890", "photoFile=asset-mower.img",
            "UTILITY READINGS", "WATER SUPPLY", "Rain tank", "GREENHOUSES", "Glasshouse", "GREENHOUSE CLIMATE LOG", "IRRIGATION SYSTEMS", "Drip line", "IRRIGATION RUN LOG", "DACHA VISITS", "HOUSEHOLD TASKS", "EXPENSES", "CROP ROTATION",
            "spring-soil", "STOCK MOVEMENT HISTORY", "CONSUMPTION", "Bed feeding", "Consumed stock value by crop", "GARDEN INFRASTRUCTURE OVERLAYS", "North path", "PROPERTY INSPECTION HISTORY", "Loose roof panel",
        ).forEach { assertTrue("Missing export section/value: $it", text.contains(it)) }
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


    @Test
    fun datedExportSectionsAreChronologicalRegardlessOfInputOrder() {
        val export = GardenExportFormatter.build(
            gardenName = "North Garden",
            plants = emptyList(), zones = emptyList(),
            careEvents = listOf(
                GardenCareEvent(gardenId = "g", plantName = "Tomato", type = "WATERED", epochDay = LocalDate.of(2026, 6, 3).toEpochDay(), note = "later"),
                GardenCareEvent(gardenId = "g", plantName = "Tomato", type = "FED", epochDay = LocalDate.of(2026, 6, 1).toEpochDay(), note = "earlier"),
            ),
            seeds = emptyList(), soilProfiles = emptyList(), harvestRecords = emptyList(),
            harvestSales = listOf(
                HarvestSale(gardenId = "g", harvestRecordId = "h", cropName = "Tomato", quantity = 1.0, unit = "kg", amount = 10.0, currency = "INR", soldEpochDay = LocalDate.of(2026, 6, 3).toEpochDay(), notes = "later-sale"),
                HarvestSale(gardenId = "g", harvestRecordId = "h", cropName = "Tomato", quantity = 1.0, unit = "kg", amount = 8.0, currency = "INR", soldEpochDay = LocalDate.of(2026, 6, 1).toEpochDay(), notes = "earlier-sale"),
            ),
            propertyRecords = emptyList(), householdAssets = emptyList(), utilityReadings = emptyList(),
            visits = emptyList(), tasks = emptyList(), expenses = emptyList(), rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
        )
        assertTrue(export.indexOf("earlier") < export.indexOf("later"))
        assertTrue(export.indexOf("earlier-sale") < export.indexOf("later-sale"))
    }


    @Test
    fun allDatedOperationalSectionsAreChronologicalRegardlessOfInputOrder() {
        val export = GardenExportFormatter.build(
            gardenName = "Chronology",
            plants = emptyList(),
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = listOf(
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 20.0, unit = "L", recordedEpochDay = 20, notes = "later-meter"),
                UtilityReading(gardenId = "g", meterType = "WATER", reading = 10.0, unit = "L", recordedEpochDay = 10, notes = "earlier-meter"),
            ),
            visits = listOf(
                DachaVisit(gardenId = "g", visitEpochDay = 20, activities = "later-visit"),
                DachaVisit(gardenId = "g", visitEpochDay = 10, activities = "earlier-visit"),
            ),
            tasks = listOf(
                DachaTask(gardenId = "g", title = "Later task", dueEpochDay = 20),
                DachaTask(gardenId = "g", title = "Earlier task", dueEpochDay = 10),
            ),
            expenses = listOf(
                GardenExpense(gardenId = "g", description = "later-expense", amount = 20.0, spentEpochDay = 20),
                GardenExpense(gardenId = "g", description = "earlier-expense", amount = 10.0, spentEpochDay = 10),
            ),
            rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
        )
        assertTrue(export.indexOf("earlier-meter") < export.indexOf("later-meter"))
        assertTrue(export.indexOf("earlier-visit") < export.indexOf("later-visit"))
        assertTrue(export.indexOf("Earlier task") < export.indexOf("Later task"))
        assertTrue(export.indexOf("earlier-expense") < export.indexOf("later-expense"))
    }

    @Test
    fun preservesRussianGardenAndPlantTextThroughUtf8ExportEncoding() {
        val export = GardenExportFormatter.build(
            gardenName = "Дача Северная",
            plants = listOf(
                GardenPlant(
                    name = "Томат",
                    variety = "Чёрный принц",
                    plantedEpochDay = LocalDate.of(2026, 5, 1).toEpochDay(),
                ),
            ),
            zones = emptyList(),
            careEvents = listOf(
                GardenCareEvent(
                    gardenId = "g",
                    plantName = "Томат",
                    type = "WATERED",
                    epochDay = LocalDate.of(2026, 6, 2).toEpochDay(),
                    note = "Полив после посадки",
                ),
            ),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
        )
        val encoded = export.toByteArray(Charsets.UTF_8)
        val decoded = encoded.toString(Charsets.UTF_8)
        assertTrue(decoded.contains("Дача Северная"))
        assertTrue(decoded.contains("Томат"))
        assertTrue(decoded.contains("Чёрный принц"))
        assertTrue(decoded.contains("Полив после посадки"))
        assertTrue(decoded.contains("Format: UTF-8 plain text"))
    }


    @Test
    fun exportsDatedPreservationBatchesInChronologicalOrderWithCompleteDetails() {
        val export = GardenExportFormatter.build(
            gardenName = "Preservation garden",
            plants = emptyList(),
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
            preservationBatches = listOf(
                PreservationBatch(
                    id = "later",
                    gardenId = "g1",
                    harvestRecordId = "harvest-2",
                    cropName = "Cucumber",
                    method = "Pickling",
                    quantity = 4.0,
                    unit = "jars",
                    preservedEpochDay = LocalDate.of(2026, 8, 12).toEpochDay(),
                    notes = "Later batch",
                ),
                PreservationBatch(
                    id = "earlier",
                    gardenId = "g1",
                    harvestRecordId = "harvest-1",
                    cropName = "Tomato",
                    method = "Canning",
                    quantity = 6.0,
                    unit = "jars",
                    preservedEpochDay = LocalDate.of(2026, 8, 3).toEpochDay(),
                    notes = "Earlier batch",
                ),
            ),
        )
        assertTrue(export.contains("DATED PRESERVATION BATCHES"))
        assertTrue(export.contains("harvestRecordId=harvest-1"))
        assertTrue(export.contains("harvestRecordId=harvest-2"))
        assertTrue(export.contains("6.0 jars"))
        assertTrue(export.contains("4.0 jars"))
        assertTrue(export.contains("Earlier batch"))
        assertTrue(export.indexOf("Earlier batch") < export.indexOf("Later batch"))
    }


    @Test
    fun stockMovementHistoryIsChronologicalRegardlessOfInputOrder() {
        val export = GardenExportFormatter.build(
            gardenName = "Stock chronology",
            plants = emptyList(),
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
            stockMovements = listOf(
                GardenStockMovement(gardenId = "g", purchaseId = "p", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -2.0, unit = "kg", occurredEpochDay = 20, notes = "later movement"),
                GardenStockMovement(gardenId = "g", purchaseId = "p", itemName = "Compost", movementType = "CONSUMPTION", quantityChange = -1.0, unit = "kg", occurredEpochDay = 10, notes = "earlier movement"),
            ),
        )
        assertTrue(export.indexOf("earlier movement") < export.indexOf("later movement"))
    }


    @Test
    fun exportsHouseholdProfilesInfrastructureOverlaysAndPropertyInspectionHistory() {
        val export = GardenExportFormatter.build(
            gardenName = "Complete records",
            plants = emptyList(),
            zones = emptyList(),
            careEvents = emptyList(),
            seeds = emptyList(),
            soilProfiles = emptyList(),
            harvestRecords = emptyList(),
            propertyRecords = emptyList(),
            householdAssets = emptyList(),
            utilityReadings = emptyList(),
            visits = emptyList(),
            tasks = emptyList(),
            householdMembers = listOf(
                HouseholdMember(
                    gardenId = "g1",
                    name = "Alex",
                    relationship = "Owner",
                    notes = "Primary gardener",
                    active = true,
                ),
            ),
            expenses = emptyList(),
            rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
            infrastructureOverlays = listOf(
                GardenInfrastructureOverlay(
                    gardenId = "g1",
                    zoneId = "zone-north",
                    type = "PATH",
                    label = "North path",
                    positionX = 3,
                    positionY = 7,
                ),
            ),
            propertyInspections = listOf(
                PropertyInspection(
                    gardenId = "g1",
                    propertyId = "shed-1",
                    inspectedEpochDay = LocalDate.of(2026, 9, 12).toEpochDay(),
                    condition = "FAIR",
                    defects = "Roof leak",
                    recommendedAction = "Repair flashing",
                    followUpTaskId = "task-roof",
                ),
            ),
        )

        assertTrue(export.contains("GARDEN INFRASTRUCTURE OVERLAYS"))
        assertTrue(export.contains("North path | type=PATH | zone=zone-north | position=3,7"))
        assertTrue(export.contains("PROPERTY INSPECTION HISTORY"))
        assertTrue(export.contains("propertyId=shed-1"))
        assertTrue(export.contains("condition=FAIR"))
        assertTrue(export.contains("defects=Roof leak"))
        assertTrue(export.contains("action=Repair flashing"))
        assertTrue(export.contains("followUpTaskId=task-roof"))
        assertTrue(export.contains("HOUSEHOLD PROFILES"))
        assertTrue(export.contains("Alex | relationship=Owner | active=true | notes=Primary gardener"))
    }


    @Test
    fun exportIncludesLocalPurchaseOrderStatusAndRestockLines() {
        val export = GardenExportFormatter.build(
            gardenName = "North Garden",
            plants = emptyList(), zones = emptyList(), careEvents = emptyList(), seeds = emptyList(),
            soilProfiles = emptyList(), harvestRecords = emptyList(),
            propertyRecords = emptyList(), householdAssets = emptyList(), utilityReadings = emptyList(),
            visits = emptyList(), tasks = emptyList(), expenses = emptyList(), rotationRecords = emptyList(),
            completedSeasonalTaskIds = emptySet(),
            purchaseOrders = listOf(
                GardenPurchaseOrder(
                    gardenId = "north",
                    createdEpochDay = LocalDate.of(2026, 12, 30).toEpochDay(),
                    supplier = "Local nursery",
                    status = "DRAFT",
                    notes = "Spring supplies",
                    lines = listOf(
                        GardenPurchaseOrderLine(
                            itemName = "Compost",
                            category = "SOIL",
                            quantity = 8.0,
                            unit = "kg",
                            currentQuantity = 2.0,
                            minimumQuantity = 10.0,
                            affectedLots = 2,
                            expiredLots = 1,
                        ),
                    ),
                ),
            ),
        )
        assertTrue(export.contains("PURCHASE ORDERS"))
        assertTrue(export.contains("status=DRAFT"))
        assertTrue(export.contains("supplier=Local nursery"))
        assertTrue(export.contains("Compost"))
        assertTrue(export.contains("quantity=8.0 kg"))
    }

}
