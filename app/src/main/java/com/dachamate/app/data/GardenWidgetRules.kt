package com.dachamate.app.data

data class GardenWidgetSummary(
    val gardenName: String,
    val wateringDueCount: Int,
    val careDueCount: Int,
    val nextWateringPlant: String?,
    val nextWateringEpochDay: Long?,
)

object GardenWidgetRules {
    fun build(
        gardenName: String,
        gardenId: String,
        plants: List<GardenPlant>,
        reminders: List<GardenCareReminder>,
        todayEpochDay: Long,
    ): GardenWidgetSummary {
        val gardenPlants = plants.filter { it.gardenId == gardenId }
            .sortedWith(compareBy<GardenPlant> { it.nextWateringEpochDay }.thenBy { it.name.lowercase() })
        val next = gardenPlants.firstOrNull()
        return GardenWidgetSummary(
            gardenName = gardenName,
            wateringDueCount = gardenPlants.count { it.nextWateringEpochDay <= todayEpochDay },
            careDueCount = GardenCareReminderRules.dueToday(reminders, gardenId, todayEpochDay).size,
            nextWateringPlant = next?.name,
            nextWateringEpochDay = next?.nextWateringEpochDay,
        )
    }
}
