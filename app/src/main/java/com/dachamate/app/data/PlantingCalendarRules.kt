package com.dachamate.app.data

import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

enum class PlantingRegion { SOUTHERN_RUSSIA, CENTRAL_RUSSIA, NORTHWEST_RUSSIA, SIBERIA }

data class PlantingWindow(
    val cropId: String,
    val region: PlantingRegion,
    val method: String,
    val sowingStartMonth: Int,
    val sowingEndMonth: Int,
    val outdoorStartMonth: Int,
    val outdoorEndMonth: Int,
)

private data class BasePlantingWindow(
    val method: String,
    val sowingStart: Int,
    val sowingEnd: Int,
    val outdoorStart: Int,
    val outdoorEnd: Int,
    val warmSeason: Boolean = false,
)

/**
 * Broad planning windows for Russian macro-regions. They are starting points only:
 * local elevation, microclimate, variety and the actual frost forecast take precedence.
 */
object PlantingCalendarRules {
    val regions = PlantingRegion.values().toList()

    private val base = mapOf(
        "tomato" to BasePlantingWindow("INDOOR_START", 2, 3, 5, 6, true),
        "cucumber" to BasePlantingWindow("DIRECT_SOW", 5, 6, 5, 6, true),
        "carrot" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "potato" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "lettuce" to BasePlantingWindow("DIRECT_SOW", 3, 5, 3, 5),
        "radish" to BasePlantingWindow("DIRECT_SOW", 3, 5, 3, 5),
        "beetroot" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "strawberry" to BasePlantingWindow("INDOOR_START", 2, 3, 4, 5),
        "basil" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6, true),
        "dill" to BasePlantingWindow("DIRECT_SOW", 4, 6, 4, 6),
        "onion" to BasePlantingWindow("PLANT_SETS", 3, 4, 4, 5),
        "cabbage" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6),
        "pepper" to BasePlantingWindow("INDOOR_START", 2, 3, 5, 6, true),
        "eggplant" to BasePlantingWindow("INDOOR_START", 2, 3, 6, 6, true),
        "zucchini" to BasePlantingWindow("DIRECT_SOW", 5, 6, 5, 6, true),
        "pumpkin" to BasePlantingWindow("DIRECT_SOW", 5, 6, 5, 6, true),
        "garlic" to BasePlantingWindow("PLANT_SETS", 9, 10, 9, 10),
        "peas" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "spinach" to BasePlantingWindow("DIRECT_SOW", 3, 4, 3, 4),
        "parsley" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "beans" to BasePlantingWindow("DIRECT_SOW", 5, 6, 5, 6, true),
        "corn" to BasePlantingWindow("DIRECT_SOW", 5, 6, 5, 6, true),
        "turnip" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "parsnip" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "celery" to BasePlantingWindow("INDOOR_START", 2, 3, 5, 6, true),
        "leek" to BasePlantingWindow("INDOOR_START", 2, 3, 4, 5),
        "broccoli" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6),
        "cauliflower" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6),
        "raspberry" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "blackcurrant" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "blackberry" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "blueberry" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "gooseberry" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "redcurrant" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "sea-buckthorn" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "rhubarb" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "asparagus" to BasePlantingWindow("TRANSPLANT", 3, 4, 4, 5),
        "kale" to BasePlantingWindow("DIRECT_SOW", 3, 5, 3, 5),
        "arugula" to BasePlantingWindow("DIRECT_SOW", 3, 5, 3, 5),
        "chard" to BasePlantingWindow("DIRECT_SOW", 4, 5, 4, 5),
        "watermelon" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6, true),
        "melon" to BasePlantingWindow("INDOOR_START", 3, 4, 5, 6, true),
    )

    fun windowFor(cropId: String, region: PlantingRegion): PlantingWindow? {
        val source = base[cropId] ?: return null
        val shift = when (region) {
            PlantingRegion.SOUTHERN_RUSSIA -> -1
            PlantingRegion.CENTRAL_RUSSIA -> 0
            PlantingRegion.NORTHWEST_RUSSIA -> 1
            PlantingRegion.SIBERIA -> if (source.warmSeason) 2 else 1
        }
        fun month(value: Int) = (value + shift).coerceIn(1, 12)
        return PlantingWindow(
            cropId = cropId,
            region = region,
            method = source.method,
            sowingStartMonth = month(source.sowingStart),
            sowingEndMonth = month(source.sowingEnd),
            outdoorStartMonth = month(source.outdoorStart),
            outdoorEndMonth = month(source.outdoorEnd),
        )
    }

    fun regionLabel(region: PlantingRegion, languageTag: String): String {
        val english = languageTag == "en-IN"
        return when (region) {
            PlantingRegion.SOUTHERN_RUSSIA -> if (english) "Southern Russia" else "Юг России"
            PlantingRegion.CENTRAL_RUSSIA -> if (english) "Central Russia" else "Центральная Россия"
            PlantingRegion.NORTHWEST_RUSSIA -> if (english) "North-West Russia" else "Северо-Запад России"
            PlantingRegion.SIBERIA -> if (english) "Siberia" else "Сибирь"
        }
    }

    fun describe(window: PlantingWindow, languageTag: String): String {
        val locale = Locale.forLanguageTag(languageTag)
        fun month(number: Int) = Month.of(number).getDisplayName(TextStyle.SHORT, locale).replace(".", "")
        fun range(start: Int, end: Int) = if (start == end) month(start) else "${month(start)}–${month(end)}"
        val method = when (window.method) {
            "INDOOR_START" -> if (languageTag == "en-IN") "Start indoors" else "Посев на рассаду"
            "PLANT_SETS" -> if (languageTag == "en-IN") "Plant sets/cloves" else "Посадка севка/зубков"
            "TRANSPLANT" -> if (languageTag == "en-IN") "Transplant dormant stock" else "Высадка саженцев в покое"
            else -> if (languageTag == "en-IN") "Direct sow" else "Посев в грунт"
        }
        return if (languageTag == "en-IN") {
            "$method: ${range(window.sowingStartMonth, window.sowingEndMonth)}; outdoors: ${range(window.outdoorStartMonth, window.outdoorEndMonth)}"
        } else {
            "$method: ${range(window.sowingStartMonth, window.sowingEndMonth)}; в открытый грунт: ${range(window.outdoorStartMonth, window.outdoorEndMonth)}"
        }
    }
}
