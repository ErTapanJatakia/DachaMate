package com.dachamate.app.data

import java.time.LocalDate
import java.time.YearMonth

data class CostYieldSummary(
    val totalCost: Double,
    val totalHarvest: Double,
    val harvestUnit: String,
    val currency: String,
    val costPerUnit: Double,
)

data class MaintenanceCostYieldSummary(
    val currency: String,
    val completedServiceCount: Int,
    val partsCost: Double,
    val labourCost: Double,
    val totalMaintenanceCost: Double,
    val totalHarvest: Double,
    val harvestUnit: String,
    val costPerHarvestUnit: Double,
)

data class CropCostYieldSummary(
    val crop: String,
    val totalCost: Double,
    val totalHarvest: Double,
    val harvestUnit: String,
    val currency: String,
    val costPerUnit: Double,
)

data class CropOperationalCostSummary(
    val crop: String,
    val directExpenseCost: Double,
    val stockConsumedCost: Double,
    val totalCost: Double,
    val totalHarvest: Double,
    val harvestUnit: String,
    val currency: String,
    val costPerUnit: Double,
)

data class PlantOperationalCostSummary(
    val plantId: String,
    val plantName: String,
    val bedName: String,
    val crop: String,
    val allocatedDirectExpenseCost: Double,
    val allocatedStockConsumedCost: Double,
    val allocatedTotalCost: Double,
    val harvestQuantity: Double,
    val harvestUnit: String,
    val currency: String,
    val costPerHarvestUnit: Double,
    /** Share of the crop's total same-unit harvest represented by this explicitly linked plant. */
    val allocationSharePercent: Double,
)

data class ZoneYieldSummary(
    val zoneName: String,
    val crop: String,
    val unit: String,
    val quantity: Double,
)

data class BedYieldSummary(val bedName: String, val crop: String, val unit: String, val quantity: Double)
data class PlantYieldSummary(val plantId: String, val plantName: String, val bedName: String, val unit: String, val quantity: Double, val harvestRecords: Int)

data class MonthlyHarvestSummary(val yearMonth: YearMonth, val crop: String, val unit: String, val quantity: Double)

data class ProduceInventorySummary(
    val crop: String,
    val unit: String,
    val harvested: Double,
    val remaining: Double,
    val used: Double,
)

data class PreservationMethodSummary(
    val method: String,
    val unit: String,
    val quantity: Double,
    val records: Int,
)

/** Production-cost basis for preserved stock; this is not a market-price estimate. */
data class PreservationValuationSummary(
    val method: String,
    val crop: String,
    val unit: String,
    val quantity: Double,
    val batches: Int,
    val estimatedCostBasis: Double?,
    val currency: String?,
)

data class ResourceMetricChange(
    val previous: Double,
    val current: Double,
    val changePercent: Double?,
)

data class ResourcePeriodComparison(
    val previousYear: Int,
    val currentYear: Int,
    val irrigationLitres: ResourceMetricChange,
    val consumedStockByCurrency: Map<String, ResourceMetricChange>,
    val preservedByMethodAndUnit: Map<Pair<String, String>, ResourceMetricChange>,
    val seedLotsAcquired: ResourceMetricChange = ResourceMetricChange(0.0, 0.0, null),
    val seedQuantityAcquired: ResourceMetricChange = ResourceMetricChange(0.0, 0.0, null),
)

data class BedSeasonalHarvestComparison(val bedName: String, val crop: String, val unit: String, val previousYearQuantity: Double, val currentYearQuantity: Double, val changePercent: Double?)
data class SeasonalHarvestYearTotal(val year: Int, val crop: String, val unit: String, val quantity: Double)

data class StockConsumptionCropSummary(
    val crop: String,
    val currency: String,
    val consumedValue: Double,
    val movementCount: Int,
)

data class CropRevenueSummary(
    val crop: String, val soldQuantity: Double, val unit: String, val revenue: Double,
    val currency: String, val estimatedCost: Double?, val grossProfit: Double?,
    /** Average realised selling price for each sold unit; only meaningful within this crop/unit/currency. */
    val averageSellingPricePerUnit: Double? = null,
    /** Gross margin as a percentage of revenue; null when compatible cost data is unavailable. */
    val grossMarginPercent: Double? = null,
    /** Minimum realised selling price per unit needed to cover the allocated operational cost. */
    val breakEvenPricePerUnit: Double? = null,
    /** Realised average price minus break-even price; negative means the crop is sold below cost. */
    val priceAboveBreakEvenPerUnit: Double? = null,
    /** Garden-wide overhead allocated to this crop by its share of same-currency sales revenue. */
    val sharedOverheadAllocated: Double? = null,
)

/** Adjacent-calendar-year comparison. Amounts are comparable only within the same crop, unit and currency. */
data class CropProfitabilityYearComparison(
    val crop: String,
    val unit: String,
    val currency: String,
    val previousYearRevenue: Double,
    val currentYearRevenue: Double,
    val revenueChangePercent: Double?,
    val previousYearGrossProfit: Double?,
    val currentYearGrossProfit: Double?,
    val grossProfitChange: Double?,
    val previousYearGrossMarginPercent: Double?,
    val currentYearGrossMarginPercent: Double?,
)
data class GardenDashboardSnapshot(
    val plantCount: Int,
    val zoneCount: Int,
    val harvestRecordCount: Int,
    val cropCount: Int,
    val completedTasks: Int,
    val totalTasks: Int,
    val harvestedByCropAndUnit: Map<Pair<String, String>, Double>,
    val expensesByCurrency: Map<String, Double>,
    val revenueByCurrency: Map<String, Double>,
    val irrigationLitres: Double,
) {
    val taskCompletionPercent: Int
        get() = if (totalTasks <= 0) 0 else (completedTasks * 100 / totalTasks).coerceIn(0, 100)

    /** Net position is reported only within the same currency; currencies are never converted or combined. */
    val netByCurrency: Map<String, Double>
        get() = (expensesByCurrency.keys + revenueByCurrency.keys).toSortedSet().associateWith { currency ->
            (revenueByCurrency[currency] ?: 0.0) - (expensesByCurrency[currency] ?: 0.0)
        }
}


data class StockConsumptionByItemSummary(
    val itemName: String,
    val unit: String,
    val currency: String,
    val consumedQuantity: Double,
    val consumedValue: Double,
    val movementCount: Int,
)

data class ResourceUsageSnapshot(
    val seedLots: Int, val seedsSown: Int, val seedsGerminated: Int,
    val irrigationRuns: Int, val irrigationLitres: Double,
    val consumedStockByCurrency: Map<String, Double>,
    val preservationBatches: Int,
    val preservedByMethodAndUnit: Map<Pair<String, String>, Double>,
    val seedLotsAcquired: Int = 0,
    val seedQuantityAcquired: Int = 0,
    val waterHarvestIntensity: WaterHarvestIntensitySummary? = null,
)

data class WaterHarvestIntensitySummary(
    val harvestUnit: String,
    val harvestedQuantity: Double,
    val irrigationLitres: Double,
    val litresPerHarvestUnit: Double,
)

data class SeedUsageSummary(
    val crop: String,
    val batches: Int,
    val seedCount: Int,
    val sownCount: Int,
    val germinatedCount: Int,
) {
    val germinationPercent: Int
        get() = if (sownCount <= 0) 0 else (germinatedCount * 100 / sownCount).coerceIn(0, 100)


}

object GardenAnalyticsRules {
    /** A compact, currency-safe snapshot for the garden analytics landing section. */
    fun dashboardSnapshot(
        plantCount: Int,
        zoneCount: Int,
        harvest: List<HarvestRecord>,
        completedTasks: Int,
        totalTasks: Int,
        irrigationLitres: Double,
        expenses: List<GardenExpense>,
        sales: List<HarvestSale>,
    ): GardenDashboardSnapshot {
        val validHarvest = harvest.map(HarvestRecordRules::normalize).filter { it.quantity > 0.0 && it.plantName.isNotBlank() }
        val harvestById = validHarvest.associateBy { it.id }
        val validSales = sales.map(HarvestSaleRules::normalize).filter { sale ->
            val source = harvestById[sale.harvestRecordId]
            sale.quantity > 0.0 && sale.amount > 0.0 && source != null &&
                source.gardenId == sale.gardenId &&
                source.plantName.equals(sale.cropName, ignoreCase = true) && source.unit == sale.unit
        }
        return GardenDashboardSnapshot(
            plantCount = plantCount.coerceAtLeast(0),
            zoneCount = zoneCount.coerceAtLeast(0),
            harvestRecordCount = validHarvest.size,
            cropCount = validHarvest.map { it.plantName.trim().lowercase() }.distinct().size,
            completedTasks = completedTasks.coerceIn(0, totalTasks.coerceAtLeast(0)),
            totalTasks = totalTasks.coerceAtLeast(0),
            harvestedByCropAndUnit = validHarvest.groupBy { it.plantName to it.unit }
                .mapValues { (_, rows) -> rows.sumOf { it.quantity } },
            expensesByCurrency = expensesByCurrency(expenses),
            revenueByCurrency = validSales.groupBy { it.currency }.toSortedMap()
                .mapValues { (_, rows) -> rows.sumOf { it.amount } },
            irrigationLitres = irrigationLitres.takeIf { it.isFinite() && it > 0.0 } ?: 0.0,
        )
    }

    /** Invalid dates and non-positive quantities are excluded rather than crashing or skewing totals. */
    fun harvestByYear(records: List<HarvestRecord>): Map<Int, Map<String, Double>> =
        records.mapNotNull { record ->
            // Validate the persisted/raw date before normalization: normalization may repair
            // malformed input for newly edited records, but analytics must not count it.
            if (!HarvestRecordRules.isValidEpochDay(record.harvestedEpochDay)) return@mapNotNull null
            val normalized = HarvestRecordRules.normalize(record)
            if (normalized.quantity <= 0.0 || normalized.plantName.isBlank()) return@mapNotNull null
            val year = runCatching { LocalDate.ofEpochDay(normalized.harvestedEpochDay).year }.getOrNull()
                ?: return@mapNotNull null
            year to normalized
        }.groupBy { it.first }
            .toSortedMap()
            .mapValues { (_, yearRecords) ->
                yearRecords.map { it.second }.groupBy { it.unit }
                    .mapValues { (_, unitRecords) -> unitRecords.sumOf { it.quantity } }
            }

    fun harvestByCrop(records: List<HarvestRecord>): Map<String, Map<String, Double>> =
        records.map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 && it.plantName.isNotBlank() }
            .groupBy { it.plantName }
            .toSortedMap()
            .mapValues { (_, cropRecords) ->
                cropRecords.groupBy { it.unit }.mapValues { (_, unitRecords) -> unitRecords.sumOf { it.quantity } }
            }

    fun harvestByZone(records: List<HarvestRecord>): List<ZoneYieldSummary> =
        records.map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 }
            .groupBy { Triple(it.zoneName.ifBlank { "Unassigned" }, it.plantName, it.unit) }
            .map { (key, items) -> ZoneYieldSummary(key.first, key.second, key.third, items.sumOf { it.quantity }) }
            .sortedWith(compareBy<ZoneYieldSummary> { it.zoneName.lowercase() }.thenBy { it.crop.lowercase() }.thenBy { it.unit })

    /** Bed-level totals. Legacy harvest records are retained as Unassigned. */
    fun harvestByBed(records: List<HarvestRecord>): List<BedYieldSummary> =
        records.map(HarvestRecordRules::normalize).filter { it.quantity > 0.0 }
            .groupBy { Triple(it.bedName.ifBlank { "Unassigned" }, it.plantName, it.unit) }
            .map { (key, items) -> BedYieldSummary(key.first, key.second, key.third, items.sumOf { it.quantity }) }
            .sortedWith(compareBy<BedYieldSummary> { it.bedName.lowercase() }.thenBy { it.crop.lowercase() }.thenBy { it.unit })

    /**
     * Per-plant yield uses only harvest records explicitly linked to a tracked plant ID
     * in the same garden. Unlinked legacy records are intentionally excluded rather than
     * guessed from crop names; different units remain separate.
     */
    fun harvestPerPlant(records: List<HarvestRecord>, plants: List<GardenPlant>, gardenId: String): List<PlantYieldSummary> {
        val selectedGardenId = gardenId.trim()
        if (selectedGardenId.isBlank()) return emptyList()
        val plantsById = plants.map(GardenPlant::normalized)
            .filter { it.gardenId.trim() == selectedGardenId }
            .associateBy { it.id.trim() }
        return records.map(HarvestRecordRules::normalize)
            .filter { it.gardenId.trim() == selectedGardenId && it.quantity > 0.0 && it.plantId.isNotBlank() }
            .mapNotNull { record ->
                val recordGardenId = record.gardenId.trim()
                val plant = plantsById[record.plantId.trim()]
                    ?.takeIf { it.gardenId.trim() == recordGardenId } ?: return@mapNotNull null
                Triple(plant, record.unit, record)
            }
            .groupBy { Triple(it.first.id, it.first.bed, it.second) }
            .map { (key, entries) ->
                val plant = entries.first().first
                PlantYieldSummary(
                    plantId = plant.id,
                    plantName = plant.name,
                    bedName = key.second.ifBlank { "Unassigned" },
                    unit = key.third,
                    quantity = entries.sumOf { it.third.quantity },
                    harvestRecords = entries.size,
                )
            }
            .sortedWith(compareByDescending<PlantYieldSummary> { it.quantity }
                .thenBy { it.plantName.lowercase() }.thenBy { it.unit })
    }

    /** Monthly harvest calendar; never combines quantities across crops or units. */
    fun harvestByMonth(records: List<HarvestRecord>): List<MonthlyHarvestSummary> =
        records.mapNotNull { record ->
            val normalized = HarvestRecordRules.normalize(record)
            if (normalized.quantity <= 0.0) return@mapNotNull null
            val date = runCatching { LocalDate.ofEpochDay(normalized.harvestedEpochDay) }.getOrNull() ?: return@mapNotNull null
            Triple(YearMonth.from(date), normalized.plantName, normalized.unit) to normalized.quantity
        }.groupBy { it.first }
            .map { (key, entries) -> MonthlyHarvestSummary(key.first, key.second, key.third, entries.sumOf { it.second }) }
            .sortedWith(compareByDescending<MonthlyHarvestSummary> { it.yearMonth }.thenBy { it.crop.lowercase() }.thenBy { it.unit })

    fun cropCostPerHarvestUnit(expenses: List<GardenExpense>, harvest: List<HarvestRecord>): List<CropCostYieldSummary> {
        val cropExpenses = expenses.map(GardenExpenseRules::normalize)
            .filter { it.amount > 0.0 && it.cropName.isNotBlank() }
            .groupBy { it.cropName.trim().lowercase() }
        val cropHarvest = harvest.map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 }
            .groupBy { it.plantName.trim().lowercase() }
        return cropExpenses.keys.intersect(cropHarvest.keys).sorted().mapNotNull { key ->
            val costs = cropExpenses[key].orEmpty()
            val yields = cropHarvest[key].orEmpty()
            val currencies = costs.map { it.currency }.distinct()
            val units = yields.map { it.unit }.distinct()
            if (currencies.size != 1 || units.size != 1) return@mapNotNull null
            val totalCost = costs.sumOf { it.amount }
            val totalHarvest = yields.sumOf { it.quantity }
            val costPerUnit = totalCost / totalHarvest
            if (!totalCost.isFinite() || !totalHarvest.isFinite() || !costPerUnit.isFinite() ||
                totalCost <= 0.0 || totalHarvest <= 0.0 || costPerUnit <= 0.0
            ) return@mapNotNull null
            CropCostYieldSummary(
                crop = yields.first().plantName,
                totalCost = totalCost,
                totalHarvest = totalHarvest,
                harvestUnit = units.single(),
                currency = currencies.single(),
                costPerUnit = costPerUnit,
            )
        }
    }

    /**
     * Combines explicitly crop-attributed direct expenses with the value of stock
     * actually consumed by that crop. When a purchase is represented in the movement
     * ledger, its linked acquisition expense is excluded to prevent double counting.
     * Results are withheld when currencies or harvest units are incompatible.
     */
    fun cropOperationalCostPerHarvestUnit(
        expenses: List<GardenExpense>,
        movements: List<GardenStockMovement>,
        harvest: List<HarvestRecord>,
        gardenId: String? = null,
    ): List<CropOperationalCostSummary> {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) return emptyList()
        val scopedExpenses = expenses.filter { scope == null || it.gardenId.trim() == scope }
        val scopedMovements = movements.filter { scope == null || it.gardenId.trim() == scope }
        val scopedHarvest = harvest.filter { scope == null || it.gardenId.trim() == scope }
        // Reject out-of-contract raw values for the affected crop before normalization
        // can clamp them into plausible-looking financial figures.
        val invalidExpenseCrops = scopedExpenses.asSequence()
            .filter { it.cropName.isNotBlank() && (!it.amount.isFinite() || it.amount < 0.0 || it.amount > 1_000_000_000.0) }
            .map { it.cropName.trim().lowercase() }.toSet()
        val invalidMovementCrops = scopedMovements.asSequence()
            .filter {
                it.movementType.trim().equals("CONSUMPTION", ignoreCase = true) &&
                    it.cropName.isNotBlank() && it.quantityChange < 0.0 &&
                    (!it.quantityChange.isFinite() || -it.quantityChange > 1_000_000_000.0 ||
                        !it.unitCost.isFinite() || it.unitCost < 0.0 || it.unitCost > 1_000_000_000.0)
            }
            .map { it.cropName.trim().lowercase() }.toSet()
        val cropExpenses = scopedExpenses.map(GardenExpenseRules::normalize)
            .filter { it.amount > 0.0 && it.cropName.isNotBlank() }
            .groupBy { it.cropName.trim().lowercase() }
        val cropMovements = scopedMovements.mapNotNull(GardenStockMovementRules::normalize)
            .filter { it.movementType == "CONSUMPTION" && it.quantityChange < 0.0 && it.cropName.isNotBlank() && it.unitCost > 0.0 }
            .groupBy { it.cropName.trim().lowercase() }
        val cropHarvest = scopedHarvest.map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 }
            .groupBy { it.plantName.trim().lowercase() }

        return (cropExpenses.keys + cropMovements.keys).intersect(cropHarvest.keys).sorted().mapNotNull { key ->
            if (key in invalidExpenseCrops || key in invalidMovementCrops) return@mapNotNull null
            val yields = cropHarvest[key].orEmpty()
            val units = yields.map { it.unit }.distinct()
            if (units.size != 1) return@mapNotNull null

            val consumed = cropMovements[key].orEmpty()
            val consumedPurchaseIds = consumed.map { it.purchaseId }.filter { it.isNotBlank() }.toSet()
            val direct = cropExpenses[key].orEmpty().filter { it.purchaseId.isBlank() || it.purchaseId !in consumedPurchaseIds }
            val currencies = (direct.map { it.currency } + consumed.map { it.currency }).distinct()
            if (currencies.size != 1) return@mapNotNull null

            val directCost = direct.sumOf { it.amount }
            val stockCost = consumed.sumOf { -it.quantityChange * it.unitCost }
            val totalCost = directCost + stockCost
            val totalHarvest = yields.sumOf { it.quantity }
            val costPerUnit = totalCost / totalHarvest
            // Individually valid records can still overflow when aggregated or multiplied.
            // Withhold the estimate rather than persisting NaN/Infinity into downstream margins.
            if (!directCost.isFinite() || !stockCost.isFinite() || !totalCost.isFinite() ||
                !totalHarvest.isFinite() || !costPerUnit.isFinite() ||
                directCost < 0.0 || stockCost < 0.0 || totalCost <= 0.0 ||
                totalHarvest <= 0.0 || costPerUnit < 0.0
            ) return@mapNotNull null

            CropOperationalCostSummary(
                crop = yields.first().plantName,
                directExpenseCost = directCost,
                stockConsumedCost = stockCost,
                totalCost = totalCost,
                totalHarvest = totalHarvest,
                harvestUnit = units.single(),
                currency = currencies.single(),
                costPerUnit = totalCost / totalHarvest,
            )
        }
    }

    /**
     * Allocates each crop's recorded operational cost to explicitly linked plants in
     * proportion to their share of that crop's same-unit harvest. Unlinked harvest retains
     * its share of the crop total and is not silently reassigned to tracked plants.
     * Mixed currencies or incompatible units are withheld by the crop-level cost rule.
     */
    fun plantOperationalCostPerHarvestUnit(
        expenses: List<GardenExpense>,
        movements: List<GardenStockMovement>,
        harvest: List<HarvestRecord>,
        plants: List<GardenPlant>,
        gardenId: String,
    ): List<PlantOperationalCostSummary> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyList()
        val plantsById = plants.map(GardenPlant::normalized)
            .filter { it.gardenId.trim() == scope && it.id.isNotBlank() }
            .associateBy { it.id.trim() }
        if (plantsById.isEmpty()) return emptyList()

        val cropCosts = cropOperationalCostPerHarvestUnit(
            expenses = expenses,
            movements = movements,
            harvest = harvest,
            gardenId = scope,
        ).associateBy { it.crop.trim().lowercase() to it.harvestUnit }

        val linkedRows = harvest.map(HarvestRecordRules::normalize)
            .filter {
                it.gardenId.trim() == scope && it.plantId.isNotBlank() &&
                    it.plantName.isNotBlank() && it.quantity > 0.0
            }
            .mapNotNull { record ->
                val plant = plantsById[record.plantId.trim()]
                    ?.takeIf { it.gardenId.trim() == record.gardenId.trim() }
                    ?: return@mapNotNull null
                Triple(plant, record, record.plantName.trim())
            }
        val plantGroups = linkedRows.groupBy {
            Triple(it.first.id, it.third.lowercase(), it.second.unit)
        }

        return plantGroups.mapNotNull { (key, rows) ->
            val plant = rows.first().first
            val cropRecord = rows.first().third
            val cropCost = cropCosts[cropRecord.lowercase() to key.third] ?: return@mapNotNull null
            val plantHarvest = rows.sumOf { it.second.quantity }
            val totalCropHarvest = cropCost.totalHarvest
            if (!plantHarvest.isFinite() || !totalCropHarvest.isFinite() ||
                plantHarvest <= 0.0 || totalCropHarvest <= 0.0 || plantHarvest > totalCropHarvest
            ) return@mapNotNull null
            val share = plantHarvest / totalCropHarvest
            val direct = cropCost.directExpenseCost * share
            val stock = cropCost.stockConsumedCost * share
            val total = direct + stock
            val perUnit = total / plantHarvest
            val sharePercent = share * 100.0
            if (!share.isFinite() || share !in 0.0..1.0 || !direct.isFinite() ||
                !stock.isFinite() || !total.isFinite() || !perUnit.isFinite() ||
                !sharePercent.isFinite() || direct < 0.0 || stock < 0.0 || total < 0.0 || perUnit < 0.0
            ) return@mapNotNull null
            PlantOperationalCostSummary(
                plantId = plant.id,
                plantName = plant.name,
                bedName = plant.bed.ifBlank { "Unassigned" },
                crop = cropCost.crop,
                allocatedDirectExpenseCost = direct,
                allocatedStockConsumedCost = stock,
                allocatedTotalCost = total,
                harvestQuantity = plantHarvest,
                harvestUnit = key.third,
                currency = cropCost.currency,
                costPerHarvestUnit = perUnit,
                allocationSharePercent = sharePercent,
            )
        }.sortedWith(compareBy<PlantOperationalCostSummary> { it.plantName.lowercase() }
            .thenBy { it.crop.lowercase() }.thenBy { it.harvestUnit })
    }

    /**
     * Values inventory issued to crops at the purchase's unit cost. This is an
     * operational consumption valuation, not a new cash expense; purchase expenses
     * remain recorded at acquisition and must not be added a second time.
     */
    fun stockConsumptionByItem(
        movements: List<GardenStockMovement>,
        year: Int,
        gardenId: String,
    ): List<StockConsumptionByItemSummary> {
        val scope = gardenId.trim()
        if (scope.isBlank() || year !in 1..9999) return emptyList()
        val start = runCatching { LocalDate.of(year, 1, 1).toEpochDay() }.getOrNull() ?: return emptyList()
        val end = runCatching { LocalDate.of(year + 1, 1, 1).toEpochDay() }.getOrNull()
            ?: LocalDate.MAX.toEpochDay()
        return movements.asSequence().mapNotNull(GardenStockMovementRules::normalize)
            .filter {
                it.gardenId == scope && it.movementType == "CONSUMPTION" &&
                    it.quantityChange < 0.0 && it.occurredEpochDay in start until end
            }
            .groupBy { Triple(it.itemName.trim().lowercase(), it.unit, it.currency) }
            .map { (_, entries) ->
                val first = entries.first()
                StockConsumptionByItemSummary(
                    itemName = first.itemName,
                    unit = first.unit,
                    currency = first.currency,
                    consumedQuantity = entries.sumOf { -it.quantityChange },
                    consumedValue = entries.sumOf { -it.quantityChange * it.unitCost },
                    movementCount = entries.size,
                )
            }
            .sortedWith(compareByDescending<StockConsumptionByItemSummary> { it.consumedValue }
                .thenBy { it.itemName.lowercase() }.thenBy { it.unit }.thenBy { it.currency })
    }

    fun stockConsumptionByCrop(
        movements: List<GardenStockMovement>, gardenId: String? = null,
    ): List<StockConsumptionCropSummary> =
        GardenStockMovementRules.consumptionByCrop(movements, gardenId).map {
            StockConsumptionCropSummary(it.crop, it.currency, it.consumedValue, it.movementCount)
        }

    /** Remaining and used produce, grouped without mixing crops or units. */
    fun produceInventory(records: List<HarvestRecord>): List<ProduceInventorySummary> =
        records.map(HarvestRecordRules::normalize)
            .filter { it.plantName.isNotBlank() && it.quantity > 0.0 }
            .groupBy { it.plantName to it.unit }
            .map { (key, items) ->
                val harvested = items.sumOf { it.quantity }
                val remaining = items.sumOf { it.remainingQuantity }.coerceIn(0.0, harvested)
                ProduceInventorySummary(key.first, key.second, harvested, remaining, (harvested - remaining).coerceAtLeast(0.0))
            }
            .sortedWith(compareBy<ProduceInventorySummary> { it.crop.lowercase() }.thenBy { it.unit })

    /** Summarise records with an explicit storage method; quantities remain unit-safe. */
    fun preservationByMethod(records: List<HarvestRecord>): List<PreservationMethodSummary> =
        records.map(HarvestRecordRules::normalize)
            .filter { it.storageMethod.isNotBlank() && it.quantity > 0.0 }
            .groupBy { it.storageMethod.trim() to it.unit }
            .map { (key, items) ->
                PreservationMethodSummary(key.first, key.second, items.sumOf { it.quantity }, items.size)
            }
            .sortedWith(compareBy<PreservationMethodSummary> { it.method.lowercase() }.thenBy { it.unit })

    fun expensesByCategory(records: List<GardenExpense>): Map<String, Double> =
        records.groupBy { it.category.ifBlank { "OTHER" } }.toSortedMap()
            .mapValues { (_, items) -> items.sumOf { GardenExpenseRules.normalize(it).amount } }

    fun expensesByCurrency(records: List<GardenExpense>): Map<String, Double> =
        records.map(GardenExpenseRules::normalize)
            .groupBy { it.currency }
            .toSortedMap()
            .mapValues { (_, items) -> items.sumOf { it.amount } }

    fun fertilizerSpend(records: List<GardenExpense>): Map<String, Double> =
        records.map(GardenExpenseRules::normalize)
            .filter { it.category.uppercase() in setOf("FERTILIZER", "FERTILISER", "FEEDING") }
            .groupBy { it.currency }
            .toSortedMap()
            .mapValues { (_, items) -> items.sumOf { it.amount } }

    fun resourceUsageSnapshot(
        seeds: List<SeedBatch>, irrigationRuns: List<IrrigationRun>,
        movements: List<GardenStockMovement>, preservation: List<PreservationBatch>, year: Int,
        gardenId: String? = null, harvest: List<HarvestRecord> = emptyList(),
    ): ResourceUsageSnapshot {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) {
            return ResourceUsageSnapshot(0, 0, 0, 0, 0.0, emptyMap(), 0, emptyMap())
        }
        // Keep every resource stream inside the same selected garden. Without an explicit
        // scope, retain the historical all-gardens aggregate for existing callers.
        val scopedSeeds = seeds.filter { scope == null || it.gardenId.trim() == scope }
        val scopedRuns = irrigationRuns.filter { scope == null || it.gardenId.trim() == scope }
        val scopedMovements = movements.filter { scope == null || it.gardenId.trim() == scope }
        val scopedPreservation = preservation.filter { scope == null || it.gardenId.trim() == scope }
        val normalizedSeeds = scopedSeeds.map(SeedBatchRules::normalize)
        val normalizedRuns = scopedRuns.mapNotNull(IrrigationRules::normalizeRun)
            .filter { runCatching { LocalDate.ofEpochDay(it.recordedEpochDay).year == year }.getOrDefault(false) }
        // Intensity is only defensible for one explicitly selected garden, one calendar year,
        // one compatible harvest unit and at least one recorded irrigation run.
        val waterHarvestIntensity = if (scope != null) {
            val yearHarvest = harvest.asSequence()
                .filter { it.gardenId.trim() == scope && HarvestRecordRules.isValidEpochDay(it.harvestedEpochDay) }
                .map(HarvestRecordRules::normalize)
                .filter { it.quantity > 0.0 && runCatching { LocalDate.ofEpochDay(it.harvestedEpochDay).year == year }.getOrDefault(false) }
                .toList()
            val units = yearHarvest.map { it.unit.trim().lowercase() }.distinct()
            val harvestedQuantity = yearHarvest.sumOf { it.quantity }
            val irrigationLitres = normalizedRuns.sumOf { it.estimatedLitres }
            if (units.size == 1 && yearHarvest.isNotEmpty() && normalizedRuns.isNotEmpty() &&
                harvestedQuantity.isFinite() && harvestedQuantity > 0.0 && irrigationLitres.isFinite()
            ) {
                val litresPerUnit = irrigationLitres / harvestedQuantity
                litresPerUnit.takeIf { it.isFinite() }?.let {
                    WaterHarvestIntensitySummary(
                        harvestUnit = yearHarvest.first().unit,
                        harvestedQuantity = harvestedQuantity,
                        irrigationLitres = irrigationLitres,
                        litresPerHarvestUnit = it,
                    )
                }
            } else null
        } else null
        val yearMovements = scopedMovements.filter {
            runCatching { LocalDate.ofEpochDay(it.occurredEpochDay).year == year }.getOrDefault(false)
        }
        val stockByCurrency = GardenStockMovementRules.consumptionByCrop(yearMovements)
            .groupBy { it.currency }.toSortedMap()
            .mapValues { (_, rows) -> rows.sumOf { it.consumedValue } }
        val normalizedPreservation = scopedPreservation.map(PreservationBatchRules::normalize)
            .filter { batch ->
                batch.quantity > 0.0 &&
                    runCatching { LocalDate.ofEpochDay(batch.preservedEpochDay).year == year }.getOrDefault(false)
            }
        return ResourceUsageSnapshot(
            seedLots = normalizedSeeds.size,
            seedsSown = normalizedSeeds.sumOf { it.sownCount },
            seedsGerminated = normalizedSeeds.sumOf { it.germinatedCount },
            irrigationRuns = normalizedRuns.size,
            irrigationLitres = normalizedRuns.sumOf { it.estimatedLitres },
            consumedStockByCurrency = stockByCurrency,
            preservationBatches = normalizedPreservation.size,
            preservedByMethodAndUnit = PreservationBatchRules.totalsByMethod(normalizedPreservation),
            // Legacy seed lots have no reliable acquisition date and are excluded from annual trends.
            seedLotsAcquired = normalizedSeeds.count { batch ->
                batch.acquiredEpochDay?.let { day -> runCatching { LocalDate.ofEpochDay(day).year == year }.getOrDefault(false) } == true
            },
            seedQuantityAcquired = normalizedSeeds.filter { batch ->
                batch.acquiredEpochDay?.let { day -> runCatching { LocalDate.ofEpochDay(day).year == year }.getOrDefault(false) } == true
            }.sumOf { it.quantity },
            waterHarvestIntensity = waterHarvestIntensity,
        )
    }

    /**
     * Values preserved batches using their linked crop's operational cost per harvest unit.
     * Purchase acquisition costs are not added again; operational-cost rules already exclude
     * linked purchase expenses when the corresponding stock has been consumed.
     */
    fun preservationValuation(
        batches: List<PreservationBatch>,
        operationalCosts: List<CropOperationalCostSummary>,
        gardenId: String,
    ): List<PreservationValuationSummary> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyList()
        val costs = operationalCosts.mapNotNull { cost ->
            val crop = cost.crop.trim().lowercase()
            if (crop.isBlank() || cost.harvestUnit.isBlank() || cost.currency.isBlank() ||
                !cost.costPerUnit.isFinite() || cost.costPerUnit < 0.0
            ) null else crop to cost
        }.toMap()
        return batches.map(PreservationBatchRules::normalize)
            .filter { it.gardenId == scope && it.cropName.isNotBlank() && it.method.isNotBlank() && it.quantity > 0.0 }
            .groupBy { Triple(it.method, it.cropName, it.unit) }
            .map { (key, rows) ->
                val cost = costs[key.second.trim().lowercase()]
                    ?.takeIf { it.harvestUnit.equals(key.third, ignoreCase = true) }
                val quantity = rows.sumOf { it.quantity }
                val basis = cost?.let { quantity * it.costPerUnit }?.takeIf { it.isFinite() }
                PreservationValuationSummary(
                    method = key.first,
                    crop = key.second,
                    unit = key.third,
                    quantity = quantity,
                    batches = rows.size,
                    estimatedCostBasis = basis,
                    currency = cost?.currency?.takeIf { basis != null },
                )
            }
            .sortedWith(compareBy<PreservationValuationSummary> { it.method.lowercase() }.thenBy { it.crop.lowercase() }.thenBy { it.unit })
    }

    /** Compare two garden-scoped annual snapshots without combining currencies or physical units. */
    fun compareResourceUsage(
        previousYear: Int,
        previous: ResourceUsageSnapshot,
        currentYear: Int,
        current: ResourceUsageSnapshot,
    ): ResourcePeriodComparison {
        fun change(before: Double, after: Double): ResourceMetricChange {
            val safeBefore = before.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            val safeAfter = after.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            val percent = if (safeBefore > 0.0) ((safeAfter - safeBefore) / safeBefore) * 100.0 else null
            return ResourceMetricChange(safeBefore, safeAfter, percent?.takeIf { it.isFinite() })
        }
        val currencies = (previous.consumedStockByCurrency.keys + current.consumedStockByCurrency.keys).toSortedSet()
        val methods = (previous.preservedByMethodAndUnit.keys + current.preservedByMethodAndUnit.keys)
            .sortedWith(compareBy<Pair<String, String>> { it.first.lowercase() }.thenBy { it.second })
        return ResourcePeriodComparison(
            previousYear = previousYear,
            currentYear = currentYear,
            irrigationLitres = change(previous.irrigationLitres, current.irrigationLitres),
            seedLotsAcquired = change(previous.seedLotsAcquired.toDouble(), current.seedLotsAcquired.toDouble()),
            seedQuantityAcquired = change(previous.seedQuantityAcquired.toDouble(), current.seedQuantityAcquired.toDouble()),
            consumedStockByCurrency = currencies.associateWith { currency ->
                change(previous.consumedStockByCurrency[currency] ?: 0.0, current.consumedStockByCurrency[currency] ?: 0.0)
            },
            preservedByMethodAndUnit = methods.associateWith { key ->
                change(previous.preservedByMethodAndUnit[key] ?: 0.0, current.preservedByMethodAndUnit[key] ?: 0.0)
            },
        )
    }

    fun seedUsageByCrop(batches: List<SeedBatch>): List<SeedUsageSummary> =
        batches.map(SeedBatchRules::normalize)
            .filter { it.plantName.isNotBlank() }
            .groupBy { it.plantName }
            .toSortedMap()
            .map { (crop, items) ->
                SeedUsageSummary(
                    crop = crop,
                    batches = items.size,
                    seedCount = items.sumOf { it.quantity },
                    sownCount = items.sumOf { it.sownCount },
                    germinatedCount = items.sumOf { it.germinatedCount },
                )
            }

    fun irrigationWaterByMonth(runs: List<IrrigationRun>, year: Int): Map<YearMonth, Double> =
        runs.mapNotNull(IrrigationRules::normalizeRun)
            .filter { runCatching { LocalDate.ofEpochDay(it.recordedEpochDay).year == year }.getOrDefault(false) }
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.recordedEpochDay)) }
            .toSortedMap()
            .mapValues { (_, entries) -> entries.sumOf { it.estimatedLitres } }

    /**
     * Returns a defensible garden-level cost per harvest unit only when all included
     * expenses use one currency and all harvest records use one compatible unit.
     * This is an allocation indicator, not crop-specific profitability.
     */
    fun costPerHarvestUnit(
        expenses: List<GardenExpense>, harvest: List<HarvestRecord>, gardenId: String? = null,
    ): CostYieldSummary? {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) return null
        val normalizedExpenses = expenses.filter { scope == null || it.gardenId.trim() == scope }
            .map(GardenExpenseRules::normalize).filter { it.amount > 0.0 }
        val normalizedHarvest = harvest.filter { scope == null || it.gardenId.trim() == scope }
            .map(HarvestRecordRules::normalize).filter { it.quantity > 0.0 }
        val currencies = normalizedExpenses.map { it.currency }.distinct()
        val units = normalizedHarvest.map { it.unit }.distinct()
        if (normalizedExpenses.isEmpty() || normalizedHarvest.isEmpty() || currencies.size != 1 || units.size != 1) return null
        val cost = normalizedExpenses.sumOf { it.amount }
        val quantity = normalizedHarvest.sumOf { it.quantity }
        if (quantity <= 0.0) return null
        return CostYieldSummary(cost, quantity, units.single(), currencies.single(), cost / quantity)
    }

    /**
     * Reports completed property/equipment service costs against garden harvest only when
     * all harvest records use one unit. Each currency is reported independently; planned
     * maintenance is excluded and this indicator remains separate from crop expenses.
     */
    fun maintenanceCostPerHarvestUnit(
        tasks: List<DachaTask>,
        harvest: List<HarvestRecord>,
        gardenId: String,
    ): List<MaintenanceCostYieldSummary> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return emptyList()
        val normalizedHarvest = harvest.map(HarvestRecordRules::normalize)
            .filter { it.gardenId.trim() == scope && it.quantity > 0.0 && it.quantity.isFinite() && it.unit.isNotBlank() }
        val units = normalizedHarvest.map { it.unit.trim() }.distinct()
        if (normalizedHarvest.isEmpty() || units.size != 1) return emptyList()
        val totalHarvest = normalizedHarvest.sumOf { it.quantity }
        if (!totalHarvest.isFinite() || totalHarvest <= 0.0) return emptyList()

        val completedMaintenance = tasks.map(DachaTaskRules::normalize)
            .filter {
                it.gardenId.trim() == scope && it.completed &&
                    (it.linkedAssetId.isNotBlank() || it.category in setOf("PROPERTY", "EQUIPMENT")) &&
                    (it.partsCost > 0.0 || it.labourCost > 0.0)
            }
        return completedMaintenance.groupBy { it.maintenanceCurrency }.mapNotNull { (currency, records) ->
            val parts = records.sumOf { it.partsCost }
            val labour = records.sumOf { it.labourCost }
            val total = parts + labour
            val perUnit = total / totalHarvest
            if (!parts.isFinite() || !labour.isFinite() || !total.isFinite() ||
                !perUnit.isFinite() || parts < 0.0 || labour < 0.0 || total <= 0.0 || perUnit < 0.0
            ) return@mapNotNull null
            MaintenanceCostYieldSummary(
                currency = currency,
                completedServiceCount = records.size,
                partsCost = parts,
                labourCost = labour,
                totalMaintenanceCost = total,
                totalHarvest = totalHarvest,
                harvestUnit = units.single(),
                costPerHarvestUnit = perUnit,
            )
        }.sortedBy { it.currency }
    }

    data class SeasonalHarvestComparison(
        val crop: String,
        val unit: String,
        val previousYearQuantity: Double,
        val currentYearQuantity: Double,
        val changePercent: Double?,
    )

    /** Compare the same calendar season in adjacent years without mixing harvest units. */
    fun compareSeasonalHarvest(records: List<HarvestRecord>, currentYear: Int, season: String): List<SeasonalHarvestComparison> {
        if (currentYear !in 2..9999 || season !in setOf("SPRING", "SUMMER", "AUTUMN", "WINTER")) return emptyList()
        fun totals(year: Int) = seasonalHarvest(records, year, season)
            .map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 && it.plantName.isNotBlank() && it.unit.isNotBlank() }
            .groupBy { it.plantName.trim() to it.unit.trim() }
            .mapValues { (_, items) -> items.sumOf { it.quantity } }
        val previous = totals(currentYear - 1)
        val current = totals(currentYear)
        return (previous.keys + current.keys).distinct()
            .sortedWith(compareBy<Pair<String, String>> { it.first }.thenBy { it.second })
            .map { key ->
                val before = previous[key] ?: 0.0
                val now = current[key] ?: 0.0
                SeasonalHarvestComparison(
                    crop = key.first,
                    unit = key.second,
                    previousYearQuantity = before,
                    currentYearQuantity = now,
                    changePercent = if (before > 0.0) ((now - before) / before) * 100.0 else null,
                )
            }
    }

    fun compareSeasonalHarvestByBed(records: List<HarvestRecord>, currentYear: Int, season: String): List<BedSeasonalHarvestComparison> {
        if (currentYear !in 2..9999 || season !in setOf("SPRING", "SUMMER", "AUTUMN", "WINTER")) return emptyList()
        fun totals(year: Int) = seasonalHarvest(records, year, season).map(HarvestRecordRules::normalize)
            .filter { it.quantity > 0.0 && it.plantName.isNotBlank() && it.unit.isNotBlank() }
            .groupBy { Triple(it.bedName.ifBlank { "Unassigned" }, it.plantName.trim(), it.unit.trim()) }
            .mapValues { (_, items) -> items.sumOf { it.quantity } }
        val previous = totals(currentYear - 1)
        val current = totals(currentYear)
        return (previous.keys + current.keys).distinct()
            .sortedWith(compareBy<Triple<String, String, String>> { it.first.lowercase() }.thenBy { it.second.lowercase() }.thenBy { it.third })
            .map { key ->
                val before = previous[key] ?: 0.0
                val now = current[key] ?: 0.0
                BedSeasonalHarvestComparison(key.first, key.second, key.third, before, now, if (before > 0.0) ((now - before) / before) * 100.0 else null)
            }
    }

    /** Multi-year seasonal trend; quantities remain separated by crop and unit. */
    fun seasonalHarvestTrend(records: List<HarvestRecord>, startYear: Int, endYear: Int, season: String): List<SeasonalHarvestYearTotal> {
        if (startYear !in 1..9999 || endYear !in startYear..9999 || endYear - startYear > 24) return emptyList()
        if (season !in setOf("SPRING", "SUMMER", "AUTUMN", "WINTER")) return emptyList()
        val totals = mutableMapOf<Triple<Int, String, String>, Double>()
        val cropUnits = linkedSetOf<Pair<String, String>>()
        (startYear..endYear).forEach { year ->
            seasonalHarvest(records, year, season)
                .map(HarvestRecordRules::normalize)
                .filter { it.quantity > 0.0 && it.quantity.isFinite() && it.plantName.isNotBlank() && it.unit.isNotBlank() }
                .groupBy { it.plantName.trim() to it.unit.trim() }
                .forEach { (key, items) ->
                    cropUnits += key
                    totals[Triple(year, key.first, key.second)] = items.sumOf { it.quantity }
                }
        }
        return (startYear..endYear).flatMap { year ->
            cropUnits.map { (crop, unit) ->
                SeasonalHarvestYearTotal(year, crop, unit, totals[Triple(year, crop, unit)] ?: 0.0)
            }
        }.sortedWith(compareBy<SeasonalHarvestYearTotal> { it.year }.thenBy { it.crop.lowercase() }.thenBy { it.unit })
    }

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
    fun cropRevenueAndProfit(
        sales: List<HarvestSale>,
        harvest: List<HarvestRecord>,
        operationalCosts: List<CropOperationalCostSummary>,
        gardenId: String? = null,
        sharedExpenses: List<GardenExpense> = emptyList(),
    ): List<CropRevenueSummary> {
        val scope = gardenId?.trim()
        if (gardenId != null && scope.isNullOrBlank()) return emptyList()
        val scopedHarvest = harvest.filter { scope == null || it.gardenId.trim() == scope }
            .map(HarvestRecordRules::normalize)
        val harvestById = scopedHarvest.associateBy { it.id }
        val invalidSaleCrops = sales.asSequence()
            .filter { scope == null || it.gardenId.trim() == scope }
            .filter {
                it.cropName.isNotBlank() &&
                    (!it.quantity.isFinite() || it.quantity <= 0.0 || it.quantity > 1_000_000.0 ||
                        !it.amount.isFinite() || it.amount <= 0.0 || it.amount > 1_000_000_000.0)
            }
            .map { it.cropName.trim().lowercase() }.toSet()
        val grouped = sales.filter { scope == null || it.gardenId.trim() == scope }
            .map(HarvestSaleRules::normalize)
            .filter { sale ->
                val source = harvestById[sale.harvestRecordId]
                sale.quantity > 0.0 && sale.amount > 0.0 && sale.cropName.isNotBlank() &&
                    source != null && source.gardenId == sale.gardenId &&
                    source.plantName.equals(sale.cropName, ignoreCase = true) && source.unit == sale.unit
            }
            .groupBy { it.cropName.trim().lowercase() }
        val costs = operationalCosts
            .filter { scope == null || it.crop.isNotBlank() }
            .associateBy { it.crop.trim().lowercase() }
        // Garden-wide expenses have no crop assignment and no linked stock purchase.
        // Allocate them by each crop's share of revenue, independently per currency.
        val sharedOverheadByCurrency = sharedExpenses
            .filter { scope != null && it.gardenId.trim() == scope }
            .map(GardenExpenseRules::normalize)
            .filter { it.amount > 0.0 && it.cropName.isBlank() && it.purchaseId.isBlank() }
            .groupBy { it.currency }
            .mapValues { (_, rows) -> rows.sumOf { it.amount } }
        val revenueByCurrency = grouped.values.flatten()
            .groupBy { it.currency }
            .mapValues { (_, rows) -> rows.sumOf { it.amount } }
        return grouped.keys.sorted().mapNotNull { key ->
            if (key in invalidSaleCrops) return@mapNotNull null
            val records = grouped[key].orEmpty()
            val units = records.map { it.unit }.distinct()
            val currencies = records.map { it.currency }.distinct()
            if (units.size != 1 || currencies.size != 1) return@mapNotNull null
            val sold = records.sumOf { it.quantity }
            val revenue = records.sumOf { it.amount }
            // Aggregates can overflow even when every persisted row is individually finite.
            // Do not publish misleading profitability metrics from an unrepresentable total.
            if (!sold.isFinite() || !revenue.isFinite() || sold <= 0.0 || revenue <= 0.0) return@mapNotNull null
            val cost = costs[key]?.takeIf {
                it.harvestUnit == units.single() && it.currency == currencies.single() &&
                    it.costPerUnit.isFinite() && it.costPerUnit >= 0.0
            }
            val directAllocatedCost = cost?.let { it.costPerUnit * sold }
                ?.takeIf { it.isFinite() && it >= 0.0 }
            val overheadTotal = sharedOverheadByCurrency[currencies.single()] ?: 0.0
            val currencyRevenue = revenueByCurrency[currencies.single()] ?: 0.0
            val overheadAllocation = if (overheadTotal.isFinite() && currencyRevenue.isFinite() &&
                overheadTotal > 0.0 && currencyRevenue > 0.0
            ) {
                (overheadTotal * (revenue / currencyRevenue)).takeIf { it.isFinite() && it >= 0.0 }
            } else if (overheadTotal == 0.0 && currencyRevenue.isFinite()) {
                0.0
            } else {
                null
            }
            val allocatedCost = if (directAllocatedCost != null && overheadAllocation != null) {
                (directAllocatedCost + overheadAllocation).takeIf { it.isFinite() && it >= 0.0 }
            } else {
                null
            }
            val grossProfit = allocatedCost?.let { revenue - it }?.takeIf { it.isFinite() }
            val averagePrice = (revenue / sold).takeIf { it.isFinite() && it >= 0.0 }
            val grossMargin = grossProfit?.let { (it / revenue) * 100.0 }?.takeIf { it.isFinite() }
            CropRevenueSummary(
                crop = records.first().cropName,
                soldQuantity = sold,
                unit = units.single(),
                revenue = revenue,
                currency = currencies.single(),
                estimatedCost = allocatedCost,
                grossProfit = grossProfit,
                averageSellingPricePerUnit = averagePrice,
                grossMarginPercent = grossMargin,
                breakEvenPricePerUnit = allocatedCost?.let { it / sold }?.takeIf { it.isFinite() && it >= 0.0 },
                priceAboveBreakEvenPerUnit = allocatedCost?.let { (revenue / sold) - (it / sold) }?.takeIf { it.isFinite() },
                sharedOverheadAllocated = overheadAllocation,
            )
        }
    }


    /**
     * Compare crop revenue and available gross-profit evidence across adjacent calendar years.
     * Each year is recalculated from events inside that year; currencies and harvest units are never mixed.
     * Missing compatible cost data remains null rather than being treated as zero profit.
     */
    fun compareCropProfitabilityByYear(
        sales: List<HarvestSale>,
        harvest: List<HarvestRecord>,
        expenses: List<GardenExpense>,
        movements: List<GardenStockMovement>,
        gardenId: String,
        currentYear: Int,
    ): List<CropProfitabilityYearComparison> {
        val scope = gardenId.trim()
        if (scope.isBlank() || currentYear !in 2..9999) return emptyList()
        fun period(year: Int): List<CropRevenueSummary> {
            val start = LocalDate.of(year, 1, 1).toEpochDay()
            val end = LocalDate.of(year, 12, 31).toEpochDay()
            return cropRevenueAndProfitForPeriod(
                sales = sales,
                harvest = harvest,
                expenses = expenses,
                movements = movements,
                gardenId = scope,
                startEpochDay = start,
                endEpochDay = end,
            )
        }
        val previous = period(currentYear - 1).associateBy {
            Triple(it.crop.trim().lowercase(), it.unit.trim(), it.currency.trim().uppercase())
        }
        val current = period(currentYear).associateBy {
            Triple(it.crop.trim().lowercase(), it.unit.trim(), it.currency.trim().uppercase())
        }
        return (previous.keys + current.keys).sortedWith(
            compareBy<Triple<String, String, String>> { it.first }.thenBy { it.second }.thenBy { it.third },
        ).mapNotNull { key ->
            val before = previous[key]
            val now = current[key]
            val exemplar = now ?: before ?: return@mapNotNull null
            val beforeRevenue = before?.revenue ?: 0.0
            val nowRevenue = now?.revenue ?: 0.0
            val beforeProfit = before?.grossProfit
            val nowProfit = now?.grossProfit
            CropProfitabilityYearComparison(
                crop = exemplar.crop,
                unit = exemplar.unit,
                currency = exemplar.currency,
                previousYearRevenue = beforeRevenue,
                currentYearRevenue = nowRevenue,
                revenueChangePercent = if (beforeRevenue > 0.0) ((nowRevenue - beforeRevenue) / beforeRevenue) * 100.0 else null,
                previousYearGrossProfit = beforeProfit,
                currentYearGrossProfit = nowProfit,
                grossProfitChange = if (beforeProfit != null && nowProfit != null) nowProfit - beforeProfit else null,
                previousYearGrossMarginPercent = before?.grossMarginPercent,
                currentYearGrossMarginPercent = now?.grossMarginPercent,
            )
        }
    }

    /**
     * Computes crop profitability for an inclusive date window. Sales are selected by sale date;
     * operational inputs are selected by their own event dates. Source harvest records remain
     * available for validating sale links even when the harvest itself predates the window.
     * Costs and yields are recalculated from records inside the same window, so lifetime cost
     * summaries cannot leak into a seasonal or custom-period report.
     */
    fun cropRevenueAndProfitForPeriod(
        sales: List<HarvestSale>,
        harvest: List<HarvestRecord>,
        expenses: List<GardenExpense>,
        movements: List<GardenStockMovement>,
        gardenId: String,
        startEpochDay: Long,
        endEpochDay: Long,
    ): List<CropRevenueSummary> {
        val scope = gardenId.trim()
        if (scope.isBlank() || startEpochDay > endEpochDay) return emptyList()
        if (runCatching { LocalDate.ofEpochDay(startEpochDay) }.isFailure ||
            runCatching { LocalDate.ofEpochDay(endEpochDay) }.isFailure
        ) return emptyList()

        fun inWindow(day: Long): Boolean =
            runCatching { LocalDate.ofEpochDay(day) }.isSuccess && day in startEpochDay..endEpochDay

        val scopedHarvest = harvest.filter { it.gardenId.trim() == scope }
        val periodHarvest = scopedHarvest.filter { inWindow(it.harvestedEpochDay) }
        val periodExpenses = expenses.filter { it.gardenId.trim() == scope && inWindow(it.spentEpochDay) }
        val periodMovements = movements.filter { it.gardenId.trim() == scope && inWindow(it.occurredEpochDay) }
        val periodSales = sales.filter { it.gardenId.trim() == scope && inWindow(it.soldEpochDay) }
        if (periodSales.isEmpty()) return emptyList()

        val periodCosts = cropOperationalCostPerHarvestUnit(
            expenses = periodExpenses,
            movements = periodMovements,
            harvest = periodHarvest,
            gardenId = scope,
        )
        return cropRevenueAndProfit(
            sales = periodSales,
            harvest = scopedHarvest,
            operationalCosts = periodCosts,
            gardenId = scope,
            sharedExpenses = periodExpenses,
        )
    }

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
        GardenAnalyticsRules.expensesByCurrency(seasonalExpenses).forEach { (currency, amount) ->
            appendLine("- $currency: $amount")
        }
        appendLine()
        appendLine("TASKS")
        appendLine("Completed: ${GardenAnalyticsRules.completedTaskCount(tasks)} / ${tasks.size}")
        appendLine()
        appendLine("CARE JOURNAL ENTRIES")
        careEvents.filter { GardenAnalyticsRules.isInSeason(it.epochDay, year, season) }
            .forEach { appendLine("- ${LocalDate.ofEpochDay(it.epochDay)} | ${it.plantName} | ${it.type} | ${it.note}") }
    }
}
