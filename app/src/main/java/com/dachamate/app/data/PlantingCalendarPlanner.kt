package com.dachamate.app.data

import java.time.LocalDate
import java.time.YearMonth

enum class PlantingPhase { INDOOR_SOWING, OUTDOOR_PLANTING }

enum class PlantingTiming { IN_WINDOW, UPCOMING }

/** A date-aware, offline planting opportunity derived from the existing regional month windows. */
data class PlantingOpportunity(
    val cropId: String,
    val region: PlantingRegion,
    val phase: PlantingPhase,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val timing: PlantingTiming,
    val daysUntilStart: Long,
)

object PlantingCalendarPlanner {
    private val aliases = mapOf(
        "tomatoes" to "tomato", "pomidor" to "tomato", "помидор" to "tomato", "томаты" to "tomato",
        "cucumbers" to "cucumber", "огурец" to "cucumber", "огурцы" to "cucumber",
        "courgette" to "zucchini", "кабачок" to "zucchini", "кабачки" to "zucchini",
        "sweetcorn" to "corn", "sweet corn" to "corn", "кукуруза" to "corn",
        "bean" to "beans", "beans" to "beans", "фасоль" to "beans",
        "watermelons" to "watermelon", "арбуз" to "watermelon", "арбузы" to "watermelon",
        "melons" to "melon", "дыня" to "melon", "дыни" to "melon",
        "blackberries" to "blackberry", "ежевика" to "blackberry",
        "blueberries" to "blueberry", "черника" to "blueberry", "голубика" to "blueberry",
        "gooseberries" to "gooseberry", "крыжовник" to "gooseberry",
        "kale" to "kale", "кейл" to "kale", "листовая капуста" to "kale",
        "arugula" to "arugula", "руккола" to "arugula",
        "chard" to "chard", "мангольд" to "chard",
        "black currant" to "blackcurrant", "black-current" to "blackcurrant",
        "peas" to "peas", "горох" to "peas", "carrots" to "carrot", "морковь" to "carrot",
        "potatoes" to "potato", "картофель" to "potato", "редис" to "radish",
        "свекла" to "beetroot", "свёкла" to "beetroot", "капуста" to "cabbage",
        "лук" to "onion", "чеснок" to "garlic", "шпинат" to "spinach",
        "томат" to "tomato", "томаты" to "tomato", "помидоры" to "tomato",
        "перец" to "pepper", "баклажан" to "eggplant", "баклажаны" to "eggplant",
        "тыква" to "pumpkin", "тыквы" to "pumpkin", "петрушка" to "parsley",
        "укроп" to "dill", "салат" to "lettuce", "клубника" to "strawberry",
        "земляника" to "strawberry", "малина" to "raspberry",
        "черная смородина" to "blackcurrant", "чёрная смородина" to "blackcurrant",
        "брокколи" to "broccoli", "цветная капуста" to "cauliflower", "пастернак" to "parsnip",
        "сельдерей" to "celery", "порей" to "leek", "репа" to "turnip",
        "sweetcorn" to "corn", "tomatoes" to "tomato", "cucumbers" to "cucumber",
        "carrots" to "carrot", "potatoes" to "potato", "eggplants" to "eggplant",
        "peppers" to "pepper", "pumpkins" to "pumpkin", "courgettes" to "zucchini",
        "aubergine" to "eggplant", "aubergines" to "eggplant",
        "bell pepper" to "pepper", "bell peppers" to "pepper", "sweet pepper" to "pepper",
        "spring onion" to "onion", "spring onions" to "onion", "scallion" to "onion", "scallions" to "onion",
        "green onion" to "onion", "green onions" to "onion",
        "картошка" to "potato", "картошку" to "potato", "морковка" to "carrot", "морковку" to "carrot",
        "перцы" to "pepper", "болгарский перец" to "pepper", "баклажаны" to "eggplant",
        "лук-порей" to "leek", "редька" to "radish", "редиска" to "radish", "бобы" to "beans",
        "red currant" to "redcurrant", "redcurrants" to "redcurrant",
        "красная смородина" to "redcurrant", "красной смородины" to "redcurrant",
        "sea buckthorn" to "sea-buckthorn", "sea-buckthorn" to "sea-buckthorn", "облепиха" to "sea-buckthorn",
        "rhubarb" to "rhubarb", "ревень" to "rhubarb",
        "asparagus" to "asparagus", "спаржа" to "asparagus",
    )

    fun normalizeCropId(value: String): String {
        val key = value.trim().lowercase().replace('_', ' ').replace(Regex("\\s+"), " ")
        return aliases[key] ?: key.replace(" ", "")
    }

    /**
     * Returns the current window, if active, otherwise the next occurrence within 12 months.
     * Month-only source guidance intentionally produces broad dates, not a frost forecast.
     */
    fun nextOpportunity(
        cropId: String,
        region: PlantingRegion,
        phase: PlantingPhase,
        today: LocalDate,
    ): PlantingOpportunity? {
        return runCatching {
            val normalized = normalizeCropId(cropId)
            val window = PlantingCalendarRules.windowFor(normalized, region) ?: return null
            val (startMonth, endMonth) = when (phase) {
                PlantingPhase.INDOOR_SOWING -> window.sowingStartMonth to window.sowingEndMonth
                PlantingPhase.OUTDOOR_PLANTING -> window.outdoorStartMonth to window.outdoorEndMonth
            }
            val currentMonth = today.monthValue
            val wrapsYear = startMonth > endMonth
            val inWindow = if (wrapsYear) currentMonth >= startMonth || currentMonth <= endMonth
                else currentMonth in startMonth..endMonth
            val startYear = when {
                inWindow && currentMonth >= startMonth -> today.year
                inWindow -> today.year - 1
                currentMonth < startMonth -> today.year
                else -> today.year + 1
            }
            val start = LocalDate.of(startYear, startMonth, 1)
            val endYear = if (endMonth < startMonth) startYear + 1 else startYear
            val end = YearMonth.of(endYear, endMonth).atEndOfMonth()
            val timing = if (inWindow) PlantingTiming.IN_WINDOW else PlantingTiming.UPCOMING
            val days = if (inWindow) 0L else (start.toEpochDay() - today.toEpochDay()).coerceAtLeast(0L)
            if (!inWindow && days > 366L) return null
            PlantingOpportunity(normalized, region, phase, start, end, timing, days)
        }.getOrNull()
    }

    fun opportunities(
        cropIds: Collection<String>,
        region: PlantingRegion,
        phase: PlantingPhase,
        today: LocalDate,
    ): List<PlantingOpportunity> = cropIds.mapNotNull { nextOpportunity(it, region, phase, today) }
        .distinctBy { it.cropId }
        .sortedWith(compareBy<PlantingOpportunity> { it.daysUntilStart }.thenBy { it.cropId })
}
