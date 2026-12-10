package com.dachamate.app.data

import java.time.LocalDate

/** Derived from recorded greenhouse readings only; this is not a weather forecast. */
data class FrostProtectionAlert(
    val plantName: String,
    val greenhouseName: String,
    val temperatureCelsius: Double,
    val minimumSafeCelsius: Double,
    val severity: String,
    val actionRu: String,
    val actionEn: String,
    val readingEpochDay: Long,
    val readingAgeDays: Long,
)

private data class PlantColdProfile(
    val aliases: List<String>, val minimumSafeCelsius: Double,
    val actionRu: String, val actionEn: String,
)

object GardenClimateRules {
    private val profiles = listOf(
        PlantColdProfile(
            listOf("tomato", "tomatoes", "томат", "томаты", "помидор", "помидоры", "cucumber", "огурец", "огурцы", "basil", "базилик", "pepper", "peppers", "перец", "перцы", "eggplant", "баклажан", "баклажаны", "bean", "beans", "фасоль", "courgette", "zucchini", "кабачок", "кабачки", "pumpkin", "тыква", "тыквы"),
            5.0,
            "Проверьте отопление и укрытие; избегайте резкого охлаждения и повторно измерьте температуру.",
            "Check heating and covers, avoid sudden chilling, and take another temperature reading.",
        ),
        PlantColdProfile(
            listOf("lettuce", "салат", "spinach", "шпинат", "pea", "горох", "cabbage", "капуста", "radish", "редис", "carrot", "морковь", "beet", "свёкла", "свекла", "onion", "лук"),
            -2.0,
            "Проверьте укрытие и состояние растений; при дальнейшем похолодании используйте защитный материал.",
            "Check plant condition and covers; use protective fleece if temperatures continue to fall.",
        ),
    )

    private fun profileFor(plant: GardenPlant): PlantColdProfile? {
        val searchableTokens = Regex("[^\\p{L}\\p{N}]+")
            .split("${plant.name} ${plant.variety}".lowercase())
            .filter { it.isNotBlank() }
            .toSet()
        return profiles.firstOrNull { profile -> profile.aliases.any { it in searchableTokens } }
    }

    fun frostAlerts(
        plants: List<GardenPlant>,
        greenhouses: List<GreenhouseRecord>,
        readings: List<GreenhouseClimateReading>,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        maxReadingAgeDays: Long = 2L,
    ): List<FrostProtectionAlert> {
        if (!runCatching { LocalDate.ofEpochDay(todayEpochDay) }.isSuccess) return emptyList()
        val safeToday = todayEpochDay
        val ageWindow = maxReadingAgeDays.coerceIn(0L, 365L)
        val oldestAcceptedDay = safeToday - ageWindow
        val housesByZone = greenhouses.map(GreenhouseRules::normalizeGreenhouse)
            .filter { it.gardenId.isNotBlank() && it.zoneId.isNotBlank() && it.name.isNotBlank() }
            .groupBy { it.gardenId to it.zoneId }
        val validReadings = readings.mapNotNull(GreenhouseRules::normalizeReading)
            .filter { it.recordedEpochDay in oldestAcceptedDay..safeToday }
        return plants.flatMap { plant ->
            val profile = profileFor(plant) ?: return@flatMap emptyList()
            if (plant.zoneId.isBlank()) return@flatMap emptyList()
            val houses = housesByZone[plant.gardenId to plant.zoneId].orEmpty()
            houses.mapNotNull { house ->
                val latest = GreenhouseRules.latestReadings(validReadings, house.id)
                    .firstOrNull { it.gardenId == plant.gardenId } ?: return@mapNotNull null
                if (latest.temperatureCelsius > profile.minimumSafeCelsius) return@mapNotNull null
                FrostProtectionAlert(
                    plantName = plant.name, greenhouseName = house.name,
                    temperatureCelsius = latest.temperatureCelsius,
                    minimumSafeCelsius = profile.minimumSafeCelsius,
                    severity = if (latest.temperatureCelsius <= 0.0) "CRITICAL" else "WARNING",
                    actionRu = profile.actionRu, actionEn = profile.actionEn,
                    readingEpochDay = latest.recordedEpochDay,
                    readingAgeDays = safeToday - latest.recordedEpochDay,
                )
            }
        }.sortedWith(compareBy<FrostProtectionAlert> { if (it.severity == "CRITICAL") 0 else 1 }
            .thenBy { it.temperatureCelsius }.thenBy { it.greenhouseName }.thenBy { it.plantName })
    }
}
