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
        assets: Collection<HouseholdAsset> = emptyList(),
    ): List<AssetMaintenanceForecast> {
        val garden = gardenId.trim()
        if (garden.isBlank() || !DachaTaskRules.isValidEpochDay(todayEpochDay) || warningWindowDays < 0L) {
            return emptyList()
        }
        val scoped = tasks.asSequence()
            .map(DachaTaskRules::normalize)
            .filter { it.gardenId == garden && it.linkedAssetId.isNotBlank() }
            .groupBy { it.linkedAssetId }
        val normalizedAssets = assets.asSequence().map(DachaRecordRules::asset)
            .filter { it.gardenId == garden }.associateBy { it.id }
        val ids = (assetIds.asSequence().map(String::trim).filter(String::isNotBlank).toSet() + scoped.keys + normalizedAssets.keys).sorted()
        return ids.map { assetId ->
            val asset = normalizedAssets[assetId]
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
                .maxOrNull() ?: asset?.maintenanceIntervalDays?.takeIf { it > 0 }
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
