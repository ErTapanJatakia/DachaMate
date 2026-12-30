package com.dachamate.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.CropOperationalCostSummary
import com.dachamate.app.data.DachaTask
import com.dachamate.app.data.GardenAnalyticsFormatter
import com.dachamate.app.data.GardenAnalyticsRules
import com.dachamate.app.data.GardenCareEvent
import com.dachamate.app.data.GardenClimateRules
import com.dachamate.app.data.GardenExpense
import com.dachamate.app.data.GardenPlant
import com.dachamate.app.data.GardenProfile
import com.dachamate.app.data.GardenStockMovement
import com.dachamate.app.data.GardenZone
import com.dachamate.app.data.GreenhouseClimateReading
import com.dachamate.app.data.GreenhouseRecord
import com.dachamate.app.data.HarvestRecord
import com.dachamate.app.data.HarvestSale
import com.dachamate.app.data.IrrigationRules
import com.dachamate.app.data.IrrigationRun
import com.dachamate.app.data.LanguageStore
import com.dachamate.app.data.PreservationBatch
import com.dachamate.app.data.PreservationBatchRules
import com.dachamate.app.data.SeasonalChecklistBase
import com.dachamate.app.data.SeedBatch
import com.dachamate.app.ui.components.DachaMetricTile
import com.dachamate.app.ui.components.DachaSectionHeader
import com.dachamate.app.ui.components.DachaSettingsGroupCard
import java.time.LocalDate

@Composable
internal fun DachaAnalyticsSection(
    context: Context,
    selectedGardenId: String,
    languageTag: String,
    gardens: List<GardenProfile>,
    gardenPlants: List<GardenPlant>,
    gardenZones: List<GardenZone>,
    harvestRecords: List<HarvestRecord>,
    harvestSales: List<HarvestSale>,
    gardenExpenses: List<GardenExpense>,
    dachaTasks: List<DachaTask>,
    careEvents: List<GardenCareEvent>,
    irrigationRuns: List<IrrigationRun>,
    greenhouses: List<GreenhouseRecord>,
    greenhouseReadings: List<GreenhouseClimateReading>,
    seedBatches: List<SeedBatch>,
    stockMovements: List<GardenStockMovement>,
    preservationBatches: List<PreservationBatch>,
    onShareReport: (String) -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val gardenHarvest = harvestRecords.filter { it.gardenId == selectedGardenId }
    val gardenExpensesForReport = gardenExpenses.filter { it.gardenId == selectedGardenId }
    val gardenTasksForReport = dachaTasks.filter { it.gardenId == selectedGardenId }
    val gardenEventsForReport = careEvents.filter { it.gardenId == selectedGardenId }
    val dashboardSnapshot = GardenAnalyticsRules.dashboardSnapshot(
        plantCount = gardenPlants.size,
        zoneCount = gardenZones.size,
        harvest = gardenHarvest,
        completedTasks = GardenAnalyticsRules.completedTaskCount(gardenTasksForReport),
        totalTasks = gardenTasksForReport.size,
        irrigationLitres = IrrigationRules.totalWaterUsed(irrigationRuns.filter { it.gardenId == selectedGardenId }),
        expenses = gardenExpensesForReport,
        sales = harvestSales.filter { it.gardenId == selectedGardenId },
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DachaSectionHeader(
            title = stringResource(R.string.analytics_title),
            subtitle = stringResource(R.string.analytics_subtitle),
            icon = Icons.Filled.BarChart,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DachaMetricTile(
                label = stringResource(R.string.stat_plants),
                value = dashboardSnapshot.plantCount.toString(),
                icon = Icons.Filled.LocalFlorist,
                modifier = Modifier.weight(1f),
            )
            DachaMetricTile(
                label = stringResource(R.string.stat_beds),
                value = dashboardSnapshot.zoneCount.toString(),
                icon = Icons.Filled.GridView,
                modifier = Modifier.weight(1f),
            )
            DachaMetricTile(
                label = "${dashboardSnapshot.taskCompletionPercent}%",
                value = "${dashboardSnapshot.completedTasks}/${dashboardSnapshot.totalTasks}",
                icon = Icons.Filled.CheckCircle,
                modifier = Modifier.weight(1f),
            )
        }

        DachaSettingsGroupCard(
            title = stringResource(R.string.analytics_dashboard_title),
            icon = Icons.Filled.BarChart,
        ) {
            Text(
                stringResource(
                    R.string.analytics_overview,
                    gardenPlants.size,
                    gardenZones.size,
                    GardenAnalyticsRules.completedTaskCount(gardenTasksForReport),
                    gardenTasksForReport.size,
                ),
                color = primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(
                    R.string.analytics_dashboard_counts,
                    dashboardSnapshot.plantCount,
                    dashboardSnapshot.zoneCount,
                    dashboardSnapshot.harvestRecordCount,
                    dashboardSnapshot.cropCount,
                ),
                color = muted,
            )
            Text(
                stringResource(R.string.analytics_dashboard_tasks, dashboardSnapshot.completedTasks, dashboardSnapshot.totalTasks),
                color = muted,
            )
            Text(
                stringResource(R.string.analytics_dashboard_task_rate, dashboardSnapshot.taskCompletionPercent),
                color = muted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = primary)
                Text(
                    stringResource(R.string.analytics_dashboard_water, "%.1f".format(dashboardSnapshot.irrigationLitres)),
                    color = muted,
                )
            }
            dashboardSnapshot.expensesByCurrency.forEach { (currency, amount) ->
                Text(stringResource(R.string.analytics_dashboard_expenses, currency, "%.2f".format(amount)), color = muted)
            }
            dashboardSnapshot.revenueByCurrency.forEach { (currency, amount) ->
                Text(stringResource(R.string.analytics_dashboard_revenue, currency, "%.2f".format(amount)), color = muted)
            }
            dashboardSnapshot.netByCurrency.forEach { (currency, amount) ->
                Text(stringResource(R.string.analytics_dashboard_net, currency, "%.2f".format(amount)), color = muted)
            }
            val recentHarvestYears = GardenAnalyticsRules.harvestByYear(gardenHarvest).entries.toList().takeLast(3)
            if (recentHarvestYears.isNotEmpty()) {
                Text(stringResource(R.string.analytics_dashboard_yearly_title), fontWeight = FontWeight.SemiBold, color = primary)
                recentHarvestYears.forEach { (year, totals) ->
                    Text(
                        stringResource(
                            R.string.analytics_dashboard_yearly,
                            year,
                            totals.entries.joinToString { "${it.key}: ${"%.1f".format(it.value)}" },
                        ),
                        color = muted,
                    )
                }
            }
        }

        val climateAlerts = GardenClimateRules.frostAlerts(
            gardenPlants,
            greenhouses.filter { it.gardenId == selectedGardenId },
            greenhouseReadings.filter { it.gardenId == selectedGardenId },
        )
        if (climateAlerts.isNotEmpty()) {
            DachaSettingsGroupCard(
                title = stringResource(R.string.climate_frost_title),
                icon = Icons.Filled.Warning,
            ) {
                climateAlerts.forEach { alert ->
                    Text(
                        stringResource(
                            R.string.climate_frost_alert,
                            alert.plantName,
                            alert.greenhouseName,
                            "%.1f".format(alert.temperatureCelsius),
                            "%.1f".format(alert.minimumSafeCelsius),
                        ),
                        color = if (alert.severity == "CRITICAL") MaterialTheme.colorScheme.error else muted,
                        fontWeight = if (alert.severity == "CRITICAL") FontWeight.SemiBold else FontWeight.Normal,
                    )
                    Text(
                        if (LanguageStore.getLanguageTag(context) == "en-IN") alert.actionEn else alert.actionRu,
                        color = muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        stringResource(R.string.climate_frost_reading_age, alert.readingAgeDays),
                        color = muted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        stringResource(R.string.climate_frost_reading_date, LocalDate.ofEpochDay(alert.readingEpochDay).toString()),
                        color = muted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        DachaSettingsGroupCard(
            title = stringResource(R.string.analytics_yield),
            icon = Icons.Filled.Agriculture,
        ) {
            GardenAnalyticsRules.harvestByCrop(gardenHarvest).forEach { (crop, totals) ->
                totals.forEach { (unit, quantity) -> Text("$crop: $quantity $unit", color = muted) }
            }
            Text(stringResource(R.string.analytics_yield_by_zone), fontWeight = FontWeight.SemiBold, color = primary)
            GardenAnalyticsRules.harvestByZone(gardenHarvest).forEach { summary ->
                Text(
                    stringResource(R.string.analytics_zone_yield_line, summary.zoneName, summary.crop, "%.2f".format(summary.quantity), summary.unit),
                    color = muted,
                )
            }
            Text(stringResource(R.string.analytics_yield_by_bed), fontWeight = FontWeight.SemiBold, color = primary)
            GardenAnalyticsRules.harvestByBed(gardenHarvest).forEach { summary ->
                Text(
                    stringResource(R.string.analytics_bed_yield_line, summary.bedName, summary.crop, "%.2f".format(summary.quantity), summary.unit),
                    color = muted,
                )
            }
            val perPlantYield = GardenAnalyticsRules.harvestPerPlant(gardenHarvest, gardenPlants, selectedGardenId)
            if (perPlantYield.isNotEmpty()) {
                Text(
                    if (LanguageStore.getLanguageTag(context) == "en-IN") "Yield per tracked plant" else "Урожайность по учтённым растениям",
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                )
                perPlantYield.forEach { summary ->
                    Text(
                        if (LanguageStore.getLanguageTag(context) == "en-IN") {
                            "${summary.plantName} · ${summary.bedName}: ${"%.2f".format(summary.quantity)} ${summary.unit} (${summary.harvestRecords} records)"
                        } else {
                            "${summary.plantName} · ${summary.bedName}: ${"%.2f".format(summary.quantity)} ${summary.unit} (записей: ${summary.harvestRecords})"
                        },
                        color = muted,
                    )
                }
            }
            val plantCostSummaries = GardenAnalyticsRules.plantOperationalCostPerHarvestUnit(
                gardenExpensesForReport,
                stockMovements,
                gardenHarvest,
                gardenPlants,
                selectedGardenId,
            )
            if (plantCostSummaries.isNotEmpty()) {
                Text(
                    if (languageTag == "en-IN") "Estimated operational cost per tracked plant"
                    else "Расчётные операционные расходы по учтённым растениям",
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                )
                plantCostSummaries.forEach { summary ->
                    Text(
                        if (languageTag == "en-IN") {
                            "${summary.plantName} · ${summary.bedName}: ${summary.currency} ${"%.2f".format(summary.allocatedTotalCost)} " +
                                "for ${"%.2f".format(summary.harvestQuantity)} ${summary.harvestUnit} " +
                                "(${"%.2f".format(summary.costPerHarvestUnit)}/${summary.harvestUnit}; " +
                                "${"%.1f".format(summary.allocationSharePercent)}% of crop yield)"
                        } else {
                            "${summary.plantName} · ${summary.bedName}: ${summary.currency} ${"%.2f".format(summary.allocatedTotalCost)} " +
                                "на урожай ${"%.2f".format(summary.harvestQuantity)} ${summary.harvestUnit} " +
                                "(${"%.2f".format(summary.costPerHarvestUnit)}/${summary.harvestUnit}; " +
                                "${"%.1f".format(summary.allocationSharePercent)}% урожая культуры)"
                        },
                        color = muted,
                    )
                }
                Text(
                    if (languageTag == "en-IN") {
                        "Allocation follows each crop's same-unit harvest share. Harvest without an explicit tracked-plant link keeps its share unallocated; incompatible units or currencies are withheld."
                    } else {
                        "Распределение пропорционально доле урожая культуры в одной единице измерения. Доля урожая без явной связи с учтённым растением не распределяется; несовместимые единицы или валюты исключаются."
                    },
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(stringResource(R.string.analytics_year_comparison), fontWeight = FontWeight.SemiBold, color = primary)
            GardenAnalyticsRules.harvestByYear(gardenHarvest).forEach { (year, totals) ->
                totals.forEach { (unit, quantity) -> Text("$year: $quantity $unit", color = muted) }
            }
            Text(stringResource(R.string.analytics_season_comparison), fontWeight = FontWeight.SemiBold, color = primary)
            val seasonComparison = GardenAnalyticsRules.compareSeasonalHarvest(
                gardenHarvest,
                LocalDate.now().year,
                SeasonalChecklistBase.currentSeason(),
            )
            if (seasonComparison.isEmpty()) {
                Text(stringResource(R.string.analytics_season_comparison_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                seasonComparison.forEach { comparison ->
                    val change = comparison.changePercent?.let { "%+.1f%%".format(it) }
                        ?: stringResource(R.string.analytics_new_harvest)
                    Text(
                        stringResource(
                            R.string.analytics_season_comparison_line,
                            comparison.crop,
                            comparison.currentYearQuantity,
                            comparison.previousYearQuantity,
                            comparison.unit,
                            change,
                        ),
                        color = muted,
                    )
                }
            }
            Text(stringResource(R.string.analytics_multi_year_trend), fontWeight = FontWeight.SemiBold, color = primary)
            val trendEndYear = LocalDate.now().year
            val trendStartYear = (trendEndYear - 4).coerceAtLeast(1)
            val seasonalTrend = GardenAnalyticsRules.seasonalHarvestTrend(
                gardenHarvest,
                trendStartYear,
                trendEndYear,
                SeasonalChecklistBase.currentSeason(),
            )
            if (seasonalTrend.isEmpty()) {
                Text(stringResource(R.string.analytics_multi_year_trend_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                seasonalTrend.forEach { total ->
                    Text(
                        stringResource(R.string.analytics_multi_year_trend_line, total.year, total.crop, total.quantity, total.unit),
                        color = muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Text(stringResource(R.string.plant_harvest_season_by_bed), fontWeight = FontWeight.SemiBold, color = primary)
            GardenAnalyticsRules.compareSeasonalHarvestByBed(
                gardenHarvest,
                LocalDate.now().year,
                SeasonalChecklistBase.currentSeason(),
            ).forEach { comparison ->
                val change = comparison.changePercent?.let { "%+.1f%%".format(it) } ?: stringResource(R.string.analytics_new_harvest)
                Text(
                    stringResource(
                        R.string.plant_harvest_season_line,
                        comparison.bedName,
                        comparison.crop,
                        comparison.unit,
                        comparison.currentYearQuantity,
                        comparison.previousYearQuantity,
                        comparison.unit,
                        change,
                    ),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        DachaSettingsGroupCard(
            title = stringResource(R.string.analytics_resources),
            icon = Icons.Filled.Inventory2,
        ) {
            Text(stringResource(R.string.analytics_expenses), fontWeight = FontWeight.SemiBold, color = primary)
            GardenAnalyticsRules.expensesByCurrency(gardenExpensesForReport).forEach { (currency, amount) ->
                Text("$currency: ${"%.2f".format(amount)}", color = muted)
            }
            ResourceUsageAnalyticsSection(
                seedBatches = seedBatches,
                harvestRecords = harvestRecords,
                selectedGardenId = selectedGardenId,
                irrigationRuns = irrigationRuns,
                stockMovements = stockMovements,
                preservationBatches = preservationBatches,
                languageTag = languageTag,
            )
            Text(stringResource(R.string.analytics_preservation_batches), fontWeight = FontWeight.SemiBold, color = primary)
            val preservationTotals = PreservationBatchRules.totalsByMethod(preservationBatches.filter { it.gardenId == selectedGardenId })
            if (preservationTotals.isEmpty()) {
                Text(stringResource(R.string.analytics_preservation_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                preservationTotals.forEach { (methodAndUnit, quantity) ->
                    Text(
                        stringResource(R.string.analytics_preservation_total, methodAndUnit.first, "%.2f".format(quantity), methodAndUnit.second),
                        color = muted,
                    )
                }
            }
        }

        DachaSettingsGroupCard(
            title = stringResource(R.string.analytics_crop_economics),
            icon = Icons.Filled.Payments,
        ) {
            val cropOperationalCosts = GardenAnalyticsRules.cropOperationalCostPerHarvestUnit(
                gardenExpensesForReport,
                stockMovements.filter { it.gardenId == selectedGardenId },
                gardenHarvest,
                gardenId = selectedGardenId,
            )
            Text(stringResource(R.string.analytics_preservation_valuation_title), fontWeight = FontWeight.SemiBold, color = primary)
            val preservationValuations = GardenAnalyticsRules.preservationValuation(
                preservationBatches.filter { it.gardenId == selectedGardenId },
                cropOperationalCosts,
                selectedGardenId,
            )
            if (preservationValuations.isEmpty()) {
                Text(stringResource(R.string.analytics_preservation_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                preservationValuations.forEach { valuation ->
                    val basis = valuation.estimatedCostBasis
                    if (basis != null && valuation.currency != null) {
                        Text(
                            stringResource(
                                R.string.analytics_preservation_valuation_line,
                                valuation.method,
                                valuation.crop,
                                "%.2f".format(valuation.quantity),
                                valuation.unit,
                                "%.2f".format(basis),
                                valuation.currency,
                            ),
                            color = muted,
                        )
                    } else {
                        Text(
                            stringResource(R.string.analytics_preservation_valuation_unavailable, valuation.method, valuation.crop),
                            color = muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            val cropEconomics = GardenAnalyticsRules.cropCostPerHarvestUnit(gardenExpensesForReport, gardenHarvest)
            if (cropEconomics.isEmpty()) {
                Text(stringResource(R.string.analytics_crop_economics_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                cropEconomics.forEach { summary ->
                    Text(
                        stringResource(
                            R.string.analytics_crop_cost_line,
                            summary.crop,
                            summary.currency,
                            "%.2f".format(summary.costPerUnit),
                            summary.harvestUnit,
                        ),
                        color = muted,
                    )
                }
            }
            CropProfitabilitySalesSection(
                gardenId = selectedGardenId,
                gardenSales = harvestSales.filter { it.gardenId == selectedGardenId },
                gardenHarvest = gardenHarvest,
                gardenExpenses = gardenExpensesForReport,
                stockMovements = stockMovements,
                cropOperationalCosts = cropOperationalCosts,
            )
            Text(stringResource(R.string.analytics_stock_consumption), fontWeight = FontWeight.SemiBold, color = primary)
            val stockConsumption = GardenAnalyticsRules.stockConsumptionByCrop(stockMovements, gardenId = selectedGardenId)
            if (stockConsumption.isEmpty()) {
                Text(stringResource(R.string.analytics_stock_consumption_empty), color = muted, style = MaterialTheme.typography.bodySmall)
            } else {
                stockConsumption.forEach { summary ->
                    Text(
                        stringResource(
                            R.string.analytics_stock_consumption_line,
                            summary.crop,
                            summary.currency,
                            "%.2f".format(summary.consumedValue),
                            summary.movementCount,
                        ),
                        color = muted,
                    )
                }
                Text(stringResource(R.string.analytics_stock_consumption_note), color = muted, style = MaterialTheme.typography.bodySmall)
            }
            Text(stringResource(R.string.analytics_unit_economics), fontWeight = FontWeight.SemiBold, color = primary)
            Text(
                if (languageTag == "en-IN") "Completed maintenance cost versus harvest"
                else "Расходы на выполненное обслуживание относительно урожая",
                fontWeight = FontWeight.SemiBold,
                color = primary,
            )
            val maintenanceYield = GardenAnalyticsRules.maintenanceCostPerHarvestUnit(
                dachaTasks, gardenHarvest, selectedGardenId,
            )
            if (maintenanceYield.isEmpty()) {
                Text(
                    if (languageTag == "en-IN") {
                        "Add completed property/equipment tasks with parts or labour costs and harvest records in one unit to calculate this indicator."
                    } else {
                        "Для расчёта добавьте выполненные задачи по имуществу/оборудованию с расходами на детали или работу и записи урожая в одной единице измерения."
                    },
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                maintenanceYield.forEach { summary ->
                    Text(
                        if (languageTag == "en-IN") {
                            "${summary.currency}: parts ${"%.2f".format(summary.partsCost)} + labour ${"%.2f".format(summary.labourCost)} = " +
                                "${"%.2f".format(summary.totalMaintenanceCost)} across ${summary.completedServiceCount} completed services; " +
                                "${"%.2f".format(summary.costPerHarvestUnit)} per ${summary.harvestUnit} of ${"%.2f".format(summary.totalHarvest)} harvested"
                        } else {
                            "${summary.currency}: детали ${"%.2f".format(summary.partsCost)} + работа ${"%.2f".format(summary.labourCost)} = " +
                                "${"%.2f".format(summary.totalMaintenanceCost)} за ${summary.completedServiceCount} выполненных работ; " +
                                "${"%.2f".format(summary.costPerHarvestUnit)} на ${summary.harvestUnit} из ${"%.2f".format(summary.totalHarvest)} урожая"
                        },
                        color = muted,
                    )
                }
                Text(
                    if (languageTag == "en-IN") {
                        "Completed maintenance only; planned tasks are excluded. This is a separate garden-level indicator, not added to crop costs, to avoid double-counting expenses."
                    } else {
                        "Учитывается только выполненное обслуживание; запланированные задачи исключены. Это отдельный показатель по даче, не добавляемый к расходам на культуры, чтобы избежать двойного учёта."
                    },
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            val costYield = GardenAnalyticsRules.costPerHarvestUnit(gardenExpensesForReport, gardenHarvest, gardenId = selectedGardenId)
            if (costYield != null) {
                Text(
                    stringResource(R.string.analytics_cost_per_unit, costYield.currency, "%.2f".format(costYield.costPerUnit), costYield.harvestUnit),
                    color = muted,
                )
            } else {
                Text(stringResource(R.string.analytics_cost_unavailable), color = muted, style = MaterialTheme.typography.bodySmall)
            }
        }

        Button(
            onClick = {
                onShareReport(
                    GardenAnalyticsFormatter.seasonalReport(
                        gardenName = gardens.firstOrNull { it.id == selectedGardenId }?.name.orEmpty(),
                        year = LocalDate.now().year,
                        season = SeasonalChecklistBase.currentSeason(),
                        harvest = gardenHarvest,
                        expenses = gardenExpensesForReport,
                        tasks = gardenTasksForReport,
                        careEvents = gardenEventsForReport,
                    ),
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.analytics_export_report))
        }
    }
}

@Composable
private fun CropProfitabilitySalesSection(
    gardenId: String,
    gardenSales: List<HarvestSale>,
    gardenHarvest: List<HarvestRecord>,
    gardenExpenses: List<GardenExpense>,
    stockMovements: List<GardenStockMovement>,
    cropOperationalCosts: List<CropOperationalCostSummary>,
) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Text(stringResource(R.string.analytics_sales_profit_title), fontWeight = FontWeight.SemiBold, color = primary)
    val revenueSummaries = GardenAnalyticsRules.cropRevenueAndProfit(
        gardenSales,
        gardenHarvest,
        cropOperationalCosts,
        gardenId = gardenId,
        sharedExpenses = gardenExpenses,
    )
    if (revenueSummaries.isEmpty()) {
        Text(stringResource(R.string.analytics_sales_empty), color = muted, style = MaterialTheme.typography.bodySmall)
    } else {
        revenueSummaries.forEach { summary ->
            Text(
                stringResource(
                    R.string.analytics_sales_revenue_line,
                    summary.crop,
                    "%.2f".format(summary.soldQuantity),
                    summary.unit,
                    summary.currency,
                    "%.2f".format(summary.revenue),
                ),
                color = muted,
            )
            summary.averageSellingPricePerUnit?.let { average ->
                Text(
                    stringResource(R.string.analytics_sales_average_price, summary.currency, "%.2f".format(average), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.breakEvenPricePerUnit?.let { breakEven ->
                Text(
                    stringResource(R.string.analytics_sales_break_even_price, summary.currency, "%.2f".format(breakEven), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.sharedOverheadAllocated?.takeIf { it > 0.0 }?.let { overhead ->
                Text(
                    stringResource(R.string.analytics_sales_shared_overhead, summary.currency, "%.2f".format(overhead)),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.priceAboveBreakEvenPerUnit?.let { variance ->
                Text(
                    stringResource(R.string.analytics_sales_price_variance, summary.currency, "%+.2f".format(variance), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (summary.grossProfit != null) {
                Text(
                    stringResource(
                        R.string.analytics_sales_profit_line,
                        summary.currency,
                        "%.2f".format(summary.grossProfit),
                        "%.2f".format(summary.estimatedCost),
                    ),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
                summary.grossMarginPercent?.let { margin ->
                    Text(
                        stringResource(R.string.analytics_sales_gross_margin, "%.1f".format(margin)),
                        color = muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                Text(stringResource(R.string.analytics_sales_profit_unavailable), color = muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    val currentProfitabilityYear = LocalDate.now().year
    val recordedYears = (
        gardenSales.mapNotNull { runCatching { LocalDate.ofEpochDay(it.soldEpochDay).year }.getOrNull() } +
            gardenHarvest.mapNotNull { runCatching { LocalDate.ofEpochDay(it.harvestedEpochDay).year }.getOrNull() } +
            gardenExpenses.mapNotNull { runCatching { LocalDate.ofEpochDay(it.spentEpochDay).year }.getOrNull() } +
            stockMovements.filter { it.gardenId.trim() == gardenId.trim() }
                .mapNotNull { runCatching { LocalDate.ofEpochDay(it.occurredEpochDay).year }.getOrNull() }
        ).filter { it <= currentProfitabilityYear }
    val earliestProfitabilityYear = recordedYears.minOrNull() ?: currentProfitabilityYear
    val selectedProfitabilityYear = rememberSaveable(gardenId) {
        mutableIntStateOf(currentProfitabilityYear)
    }
    val profitabilityYear = selectedProfitabilityYear.intValue.coerceIn(
        earliestProfitabilityYear,
        currentProfitabilityYear,
    )
    val profitabilityStart = LocalDate.of(profitabilityYear, 1, 1)
    val profitabilityEnd = if (profitabilityYear == currentProfitabilityYear) {
        LocalDate.now()
    } else {
        LocalDate.of(profitabilityYear, 12, 31)
    }
    val periodProfitability = GardenAnalyticsRules.cropRevenueAndProfitForPeriod(
        sales = gardenSales,
        harvest = gardenHarvest,
        expenses = gardenExpenses,
        movements = stockMovements,
        gardenId = gardenId,
        startEpochDay = profitabilityStart.toEpochDay(),
        endEpochDay = profitabilityEnd.toEpochDay(),
    )
    Text(
        stringResource(R.string.analytics_sales_period_title, profitabilityYear),
        fontWeight = FontWeight.SemiBold,
        color = primary,
    )
    Text(
        stringResource(
            R.string.analytics_sales_period_scope,
            profitabilityStart.toString(),
            profitabilityEnd.toString(),
        ),
        color = muted,
        style = MaterialTheme.typography.bodySmall,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { selectedProfitabilityYear.intValue = (profitabilityYear - 1).coerceAtLeast(earliestProfitabilityYear) },
            enabled = profitabilityYear > earliestProfitabilityYear,
        ) {
            Text(stringResource(R.string.analytics_sales_period_previous))
        }
        Button(
            onClick = { selectedProfitabilityYear.intValue = (profitabilityYear + 1).coerceAtMost(currentProfitabilityYear) },
            enabled = profitabilityYear < currentProfitabilityYear,
        ) {
            Text(stringResource(R.string.analytics_sales_period_next))
        }
    }
    if (periodProfitability.isEmpty()) {
        Text(stringResource(R.string.analytics_sales_period_empty), color = muted, style = MaterialTheme.typography.bodySmall)
    } else {
        periodProfitability.forEach { summary ->
            Text(
                stringResource(
                    R.string.analytics_sales_revenue_line,
                    summary.crop,
                    "%.2f".format(summary.soldQuantity),
                    summary.unit,
                    summary.currency,
                    "%.2f".format(summary.revenue),
                ),
                color = muted,
            )
            summary.averageSellingPricePerUnit?.let { average ->
                Text(
                    stringResource(R.string.analytics_sales_average_price, summary.currency, "%.2f".format(average), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.breakEvenPricePerUnit?.let { breakEven ->
                Text(
                    stringResource(R.string.analytics_sales_break_even_price, summary.currency, "%.2f".format(breakEven), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.priceAboveBreakEvenPerUnit?.let { variance ->
                Text(
                    stringResource(R.string.analytics_sales_price_variance, summary.currency, "%+.2f".format(variance), summary.unit),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            summary.sharedOverheadAllocated?.takeIf { it > 0.0 }?.let { overhead ->
                Text(
                    stringResource(R.string.analytics_sales_shared_overhead, summary.currency, "%.2f".format(overhead)),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (summary.grossProfit != null) {
                Text(
                    stringResource(
                        R.string.analytics_sales_profit_line,
                        summary.currency,
                        "%.2f".format(summary.grossProfit),
                        "%.2f".format(summary.estimatedCost),
                    ),
                    color = muted,
                    style = MaterialTheme.typography.bodySmall,
                )
                summary.grossMarginPercent?.let { margin ->
                    Text(
                        stringResource(R.string.analytics_sales_gross_margin, "%.1f".format(margin)),
                        color = muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                Text(stringResource(R.string.analytics_sales_profit_unavailable), color = muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    val comparisonYear = LocalDate.now().year
    val yearComparisons = GardenAnalyticsRules.compareCropProfitabilityByYear(
        sales = gardenSales,
        harvest = gardenHarvest,
        expenses = gardenExpenses,
        movements = stockMovements,
        gardenId = gardenId,
        currentYear = comparisonYear,
    )
    Text(
        stringResource(R.string.analytics_sales_year_compare_title, comparisonYear - 1, comparisonYear),
        fontWeight = FontWeight.SemiBold,
        color = primary,
    )
    if (yearComparisons.isEmpty()) {
        Text(stringResource(R.string.analytics_sales_year_compare_empty), color = muted, style = MaterialTheme.typography.bodySmall)
    } else {
        yearComparisons.forEach { comparison ->
            Text(
                stringResource(
                    R.string.analytics_sales_year_compare_line,
                    comparison.crop,
                    comparison.currency,
                    comparison.unit,
                    "%.2f".format(comparison.previousYearRevenue),
                    "%.2f".format(comparison.currentYearRevenue),
                    comparison.revenueChangePercent?.let { "%+.1f%%".format(it) } ?: "—",
                    comparison.grossProfitChange?.let { "%+.2f".format(it) } ?: "—",
                    comparison.previousYearGrossMarginPercent?.let { "%.1f%%".format(it) } ?: "—",
                    comparison.currentYearGrossMarginPercent?.let { "%.1f%%".format(it) } ?: "—",
                ),
                color = muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(stringResource(R.string.analytics_sales_year_compare_note), color = muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ResourceUsageAnalyticsSection(
    seedBatches: List<SeedBatch>,
    harvestRecords: List<HarvestRecord>,
    selectedGardenId: String,
    irrigationRuns: List<IrrigationRun>,
    stockMovements: List<GardenStockMovement>,
    preservationBatches: List<PreservationBatch>,
    languageTag: String,
) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val gardenSeeds = seedBatches.filter { it.gardenId == selectedGardenId }
    val currentYear = LocalDate.now().year
    val gardenRuns = irrigationRuns.filter { it.gardenId == selectedGardenId }
    val gardenMovements = stockMovements.filter { it.gardenId == selectedGardenId }
    val gardenPreservation = preservationBatches.filter { it.gardenId == selectedGardenId }
    fun snapshotFor(year: Int) = GardenAnalyticsRules.resourceUsageSnapshot(
        seeds = gardenSeeds,
        gardenId = selectedGardenId,
        irrigationRuns = gardenRuns,
        movements = gardenMovements,
        preservation = gardenPreservation,
        year = year,
        harvest = harvestRecords,
    )
    val snapshot = snapshotFor(currentYear)
    val previousSnapshot = snapshotFor(currentYear - 1)
    val comparison = GardenAnalyticsRules.compareResourceUsage(
        currentYear - 1,
        previousSnapshot,
        currentYear,
        snapshot,
    )

    Text(stringResource(R.string.analytics_resource_overview), fontWeight = FontWeight.SemiBold, color = primary)
    Text(stringResource(R.string.analytics_resource_seed_totals, snapshot.seedLots, snapshot.seedsSown, snapshot.seedsGerminated), color = muted)
    Text(stringResource(R.string.analytics_resource_seed_acquisition_total, snapshot.seedLotsAcquired, snapshot.seedQuantityAcquired), color = muted)
    Text(stringResource(R.string.analytics_resource_water_total, snapshot.irrigationRuns, "%.1f".format(snapshot.irrigationLitres)), color = muted)
    snapshot.waterHarvestIntensity?.let { intensity ->
        Text(
            stringResource(
                R.string.analytics_resource_water_intensity,
                "%.2f".format(intensity.litresPerHarvestUnit),
                intensity.harvestUnit,
            ),
            color = muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            stringResource(R.string.analytics_resource_water_intensity_note),
            color = muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    GardenAnalyticsRules.stockConsumptionByItem(gardenMovements, currentYear, selectedGardenId).forEach { item ->
        val label = if (languageTag == "en-IN") "Item use" else "Расход запасов"
        Text(
            "$label · ${item.itemName}: ${"%.2f".format(item.consumedQuantity)} ${item.unit} · ${item.currency} ${"%.2f".format(item.consumedValue)}",
            color = muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    snapshot.consumedStockByCurrency.forEach { (currency, value) ->
        Text(stringResource(R.string.analytics_resource_stock_total, currency, "%.2f".format(value)), color = muted)
    }
    Text(stringResource(R.string.analytics_resource_preservation_count, snapshot.preservationBatches), color = muted)
    Text(stringResource(R.string.analytics_resource_comparison_title), fontWeight = FontWeight.SemiBold, color = primary)
    Text(
        stringResource(
            R.string.analytics_resource_change_line,
            stringResource(R.string.analytics_resource_compare_seed_lots),
            "%.0f".format(comparison.seedLotsAcquired.previous),
            "%.0f".format(comparison.seedLotsAcquired.current),
            comparison.seedLotsAcquired.changePercent?.let { "%+.1f%%".format(it) } ?: stringResource(R.string.analytics_resource_change_no_baseline),
        ),
        color = muted,
    )
    Text(
        stringResource(
            R.string.analytics_resource_change_line,
            stringResource(R.string.analytics_resource_compare_seed_quantity),
            "%.0f".format(comparison.seedQuantityAcquired.previous),
            "%.0f".format(comparison.seedQuantityAcquired.current),
            comparison.seedQuantityAcquired.changePercent?.let { "%+.1f%%".format(it) } ?: stringResource(R.string.analytics_resource_change_no_baseline),
        ),
        color = muted,
    )
    val irrigationChange = comparison.irrigationLitres.changePercent?.let { "%+.1f%%".format(it) }
        ?: stringResource(R.string.analytics_resource_change_no_baseline)
    Text(
        stringResource(
            R.string.analytics_resource_change_line,
            stringResource(R.string.analytics_resource_compare_irrigation),
            "%.1f".format(comparison.irrigationLitres.previous),
            "%.1f".format(comparison.irrigationLitres.current),
            irrigationChange,
        ),
        color = muted,
    )
    comparison.consumedStockByCurrency.forEach { (currency, change) ->
        val percent = change.changePercent?.let { "%+.1f%%".format(it) }
            ?: stringResource(R.string.analytics_resource_change_no_baseline)
        Text(
            stringResource(
                R.string.analytics_resource_change_line,
                stringResource(R.string.analytics_resource_compare_stock, currency),
                "%.2f".format(change.previous),
                "%.2f".format(change.current),
                percent,
            ),
            color = muted,
        )
    }
    comparison.preservedByMethodAndUnit.forEach { (methodAndUnit, change) ->
        val percent = change.changePercent?.let { "%+.1f%%".format(it) }
            ?: stringResource(R.string.analytics_resource_change_no_baseline)
        Text(
            stringResource(
                R.string.analytics_resource_change_line,
                stringResource(R.string.analytics_resource_compare_preserved, methodAndUnit.first, methodAndUnit.second),
                "%.2f".format(change.previous),
                "%.2f".format(change.current),
                percent,
            ),
            color = muted,
        )
    }
    GardenAnalyticsRules.seedUsageByCrop(gardenSeeds).forEach { summary ->
        Text(
            stringResource(R.string.analytics_seed_usage, summary.crop, summary.sownCount, summary.germinatedCount, summary.germinationPercent),
            color = muted,
        )
    }
    GardenAnalyticsRules.irrigationWaterByMonth(gardenRuns, currentYear).forEach { (month, litres) ->
        Text(stringResource(R.string.analytics_water_usage, month, "%.1f".format(litres)), color = muted)
    }
}
