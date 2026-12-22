package com.dachamate.app.data

/**
 * Read-only lifecycle projection for equipment/property maintenance.
 *
 * It derives dates only from recorded completion dates, configured recurrence intervals,
 * and explicitly scheduled open tasks. It never invents an interval for assets without
 * a recorded schedule.
 */
data class AssetMaintenanceForecast(
    val assetId: String,
    val lastServiceEpochDay: Long?,
    val nextDueEpochDay: Long?,
    val completedServiceCount: Int,
    val openTaskCount: Int,
    val overdueByDays: Long,
    val partsCostTotal: Double?,
    val labourCostTotal: Double?,
    val maintenanceCostTotal: Double?,
    val currency: String,
    val status: String,
)

object AssetMaintenanceForecastRules {
    const val OVERDUE = "OVERDUE"
    const val DUE_SOON = "DUE_SOON"
    const val SCHEDULED = "SCHEDULED"
    const val NO_SCHEDULE = "NO_SCHEDULE"

    fun summarize(
        tasks: List<DachaTask>,
        gardenId: String,
        assetIds: Collection<String>,
        todayEpochDay: Long,
        warningWindowDays: Long = 30L,
    ): List<AssetMaintenanceForecast> {
        val garden = gardenId.trim()
        if (garden.isBlank() || !DachaTaskRules.isValidEpochDay(todayEpochDay) || warningWindowDays < 0L) {
            return emptyList()
        }
        val scoped = tasks.asSequence()
            .map(DachaTaskRules::normalize)
            .filter { it.gardenId == garden && it.linkedAssetId.isNotBlank() }
            .groupBy { it.linkedAssetId }
        val ids = (assetIds.asSequence().map(String::trim).filter(String::isNotBlank).toSet() + scoped.keys).sorted()
        return ids.map { assetId ->
            val records = scoped[assetId].orEmpty()
            val completed = records.filter { it.completed }
            val lastService = completed.mapNotNull { task ->
                (task.completedEpochDay ?: task.dueEpochDay)
                    ?.takeIf(DachaTaskRules::isValidEpochDay)
            }.maxOrNull()
            val recurrence = completed.asSequence()
                .filter { (it.completedEpochDay ?: it.dueEpochDay) == lastService }
                .map { it.recurrenceIntervalDays }
                .filter { it > 0 }
                .maxOrNull()
            val recurrenceDue = if (lastService != null && recurrence != null) {
                runCatching { Math.addExact(lastService, recurrence.toLong()) }
                    .getOrNull()?.takeIf(DachaTaskRules::isValidEpochDay)
            } else null
            val explicitlyScheduled = records.asSequence()
                .filterNot { it.completed }
                .mapNotNull { it.dueEpochDay?.takeIf(DachaTaskRules::isValidEpochDay) }
                .minOrNull()
            val nextDue = listOfNotNull(recurrenceDue, explicitlyScheduled).minOrNull()
            val overdueDays = nextDue?.let { due -> if (due < todayEpochDay) todayEpochDay - due else 0L } ?: 0L
            val status = when {
                nextDue == null -> NO_SCHEDULE
                nextDue < todayEpochDay -> OVERDUE
                nextDue <= runCatching { Math.addExact(todayEpochDay, warningWindowDays) }.getOrDefault(Long.MAX_VALUE) -> DUE_SOON
                else -> SCHEDULED
            }
            AssetMaintenanceForecast(
                assetId = assetId,
                lastServiceEpochDay = lastService,
                nextDueEpochDay = nextDue,
                completedServiceCount = completed.size,
                openTaskCount = records.count { !it.completed },
                overdueByDays = overdueDays,
                partsCostTotal = records.map { it.maintenanceCurrency }.distinct().singleOrNull()?.let { records.sumOf { row -> row.partsCost } },
                labourCostTotal = records.map { it.maintenanceCurrency }.distinct().singleOrNull()?.let { records.sumOf { row -> row.labourCost } },
                maintenanceCostTotal = records.map { it.maintenanceCurrency }.distinct().singleOrNull()?.let { records.sumOf { row -> row.partsCost + row.labourCost } },
                currency = records.map { it.maintenanceCurrency }.distinct().singleOrNull() ?: if (records.isEmpty()) "INR" else "MIXED",
                status = status,
            )
        }
    }
}

/** A proposed maintenance task derived from an explicitly recorded asset interval. */
data class AssetMaintenanceTaskSuggestion(
    val assetId: String,
    val assetName: String,
    val gardenId: String,
    val dueEpochDay: Long,
    val intervalDays: Int,
    val basedOnEpochDay: Long,
    val basis: String,
    val overdue: Boolean,
)

/**
 * Creates suggestions only; callers must ask the user before persisting them.
 * A recorded last-service date takes precedence over purchase date. Assets without
 * either date are deliberately omitted, and an existing open task suppresses duplicates.
 */
object AssetMaintenanceSuggestionRules {
    const val BASIS_LAST_SERVICE = "LAST_SERVICE"
    const val BASIS_PURCHASE_DATE = "PURCHASE_DATE"

    fun suggest(
        assets: List<HouseholdAsset>,
        tasks: List<DachaTask>,
        gardenId: String,
        todayEpochDay: Long,
    ): List<AssetMaintenanceTaskSuggestion> {
        val garden = gardenId.trim()
        if (garden.isBlank() || !DachaTaskRules.isValidEpochDay(todayEpochDay)) return emptyList()
        val scopedTasks = tasks.map(DachaTaskRules::normalize)
            .filter { it.gardenId == garden && it.linkedAssetId.isNotBlank() }
        val openAssetIds = scopedTasks.filterNot { it.completed }
            .map { it.linkedAssetId }.toSet()
        val latestServiceByAsset = scopedTasks.filter { it.completed }
            .mapNotNull { task ->
                val day = (task.completedEpochDay ?: task.dueEpochDay)
                    ?.takeIf(DachaTaskRules::isValidEpochDay) ?: return@mapNotNull null
                task.linkedAssetId to day
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, days) -> days.maxOrNull()!! }

        return assets.asSequence()
            .map(DachaRecordRules::asset)
            .filter { it.gardenId == garden && it.name.isNotBlank() }
            .filter { it.maintenanceIntervalDays in 1..36500 && it.id !in openAssetIds }
            .mapNotNull { asset ->
                val lastService = latestServiceByAsset[asset.id]
                val purchaseDate = asset.purchaseEpochDay?.takeIf(DachaRecordRules::isValidEpochDay)
                val basisDate = lastService ?: purchaseDate ?: return@mapNotNull null
                val due = runCatching {
                    Math.addExact(basisDate, asset.maintenanceIntervalDays.toLong())
                }.getOrNull()?.takeIf(DachaTaskRules::isValidEpochDay) ?: return@mapNotNull null
                AssetMaintenanceTaskSuggestion(
                    assetId = asset.id,
                    assetName = asset.name,
                    gardenId = garden,
                    dueEpochDay = due,
                    intervalDays = asset.maintenanceIntervalDays,
                    basedOnEpochDay = basisDate,
                    basis = if (lastService != null) BASIS_LAST_SERVICE else BASIS_PURCHASE_DATE,
                    overdue = due < todayEpochDay,
                )
            }
            .sortedWith(compareBy<AssetMaintenanceTaskSuggestion> { it.dueEpochDay }.thenBy { it.assetName.lowercase() })
            .toList()
    }
}
