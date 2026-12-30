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
            listOf(
                "tomato", "tomatoes", "томат", "томаты", "помидор", "помидоры",
                "cucumber", "огурец", "огурцы", "basil", "базилик",
                "pepper", "peppers", "перец", "перцы", "eggplant", "баклажан", "баклажаны",
                "courgette", "zucchini", "кабачок", "кабачки", "pumpkin", "тыква", "тыквы",
                "bean", "beans", "фасоль", "corn", "maize", "кукуруза",
                "watermelon", "арбуз", "melon", "дыня",
            ),
            5.0,
            "Теплолюбивая культура: проверьте укрытие и отопление, повторно измерьте температуру; порог зависит от сорта и стадии.",
            "Warm-season crop: check covers and heating, then recheck the temperature; the threshold varies by cultivar and growth stage.",
        ),
        PlantColdProfile(
            listOf(
                "lettuce", "салат", "spinach", "шпинат", "pea", "peas", "горох",
                "cabbage", "капуста", "radish", "редис", "редиска", "carrot", "морковь",
                "beet", "beetroot", "свёкла", "свекла", "onion", "лук",
                "turnip", "репа", "parsnip", "пастернак", "celery", "сельдерей",
                "leek", "порей", "лук-порей", "broccoli", "брокколи",
                "cauliflower", "цветная", "dill", "укроп", "parsley", "петрушка",
                "garlic", "чеснок", "kale", "кале", "кейл",
                "arugula", "руккола", "chard", "мангольд",
            ),
            -2.0,
            "Прохладостойкая культура: проверьте состояние листьев и укрытие; молодые всходы и отдельные сорта могут быть чувствительнее.",
            "Cool-season crop: check foliage and covers; young seedlings and some cultivars may be more sensitive.",
        ),
        PlantColdProfile(
            listOf(
                "strawberry", "клубника", "земляника",
                "potato", "potatoes", "картофель",
                "blackberry", "ежевика", "blueberry", "голубика",
            ),
            0.0,
            "Почки, цветки или надземные побеги могут пострадать около точки замерзания; учитывайте сорт и стадию развития.",
            "Buds, flowers or above-ground shoots may be damaged near freezing; account for cultivar and growth stage.",
        ),
        PlantColdProfile(
            listOf(
                "raspberry", "малина",
                "blackcurrant", "black", "чёрная", "черная",
                "gooseberry", "крыжовник",
                "redcurrant", "red", "красная", "красной",
                "sea", "buckthorn", "облепиха",
                "rhubarb", "ревень", "asparagus", "спаржа",
            ),
            -2.0,
            "Взрослое укоренившееся растение обычно холодостойко, но цветки и молодой прирост уязвимы к возвратному заморозку.",
            "Established plants are generally cold-hardy, but flowers and young growth remain vulnerable to late frost.",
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
