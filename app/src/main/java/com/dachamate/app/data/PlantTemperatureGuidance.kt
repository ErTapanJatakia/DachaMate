package com.dachamate.app.data

/**
 * Indicative crop temperature bands for planning only.
 * These are not hard survival limits or local weather forecasts; cultivar, acclimation,
 * humidity, soil moisture and duration of exposure materially affect plant response.
 */
data class PlantTemperatureGuidance(
    val plantId: String,
    val germinationMinC: Int,
    val germinationMaxC: Int,
    val growingMinC: Int,
    val growingMaxC: Int,
    val frostNoteRu: String,
    val frostNoteEn: String,
    val heatNoteRu: String,
    val heatNoteEn: String,
) {
    init {
        require(plantId.isNotBlank())
        require(germinationMinC in -5..40 && germinationMaxC in germinationMinC..45)
        require(growingMinC in -10..40 && growingMaxC in growingMinC..45)
        require(frostNoteRu.isNotBlank() && frostNoteEn.isNotBlank())
        require(heatNoteRu.isNotBlank() && heatNoteEn.isNotBlank())
    }

    fun describe(languageTag: String): String {
        val germination = "$germinationMinC–$germinationMaxC °C"
        val growing = "$growingMinC–$growingMaxC °C"
        return if (languageTag == "ru-RU") {
            "Прорастание: $germination. Рост: $growing. $frostNoteRu $heatNoteRu"
        } else {
            "Germination: $germination. Growing: $growing. $frostNoteEn $heatNoteEn"
        }
    }
}

/** Offline temperature guidance for every crop in PlantKnowledgeBase. */
object PlantTemperatureKnowledgeBase {
    private val profiles = listOf(
        PlantTemperatureGuidance("tomato", 20, 30, 18, 27, "Чувствителен к заморозкам; высаживайте после их угрозы.", "Frost-sensitive; transplant after frost risk has passed.", "При жаре выше 30 °C цветение и завязывание плодов могут ухудшаться; обеспечьте вентиляцию и стабильный полив.", "Above 30 °C, flowering and fruit set may suffer; provide ventilation and steady watering."),
        PlantTemperatureGuidance("cucumber", 20, 30, 18, 28, "Не переносит заморозки; дождитесь устойчивого тепла.", "Cannot tolerate frost; wait for reliably warm conditions.", "При сильной жаре следите за влажностью и перегревом корней.", "During strong heat, monitor moisture and root-zone overheating."),
        PlantTemperatureGuidance("carrot", 10, 25, 15, 22, "Прохладостойкая культура; молодые всходы переносят лёгкое похолодание лучше, чем жару.", "A cool-season crop; young seedlings generally handle light chill better than heat.", "В жару поддерживайте равномерную влажность, чтобы снизить риск грубых корнеплодов.", "In hot weather maintain even moisture to reduce the risk of coarse roots."),
        PlantTemperatureGuidance("potato", 15, 25, 15, 20, "Листва повреждается заморозком; окучивание не заменяет защиту от сильного холода.", "Foliage is frost-sensitive; earthing up is not a substitute for protection from hard frost.", "Высокая температура почвы ухудшает клубнеобразование; мульчируйте и избегайте перегрева.", "High soil temperatures impair tuber formation; mulch and avoid overheating."),
        PlantTemperatureGuidance("lettuce", 5, 20, 10, 20, "Предпочитает прохладу; молодые растения переносят лёгкий заморозок, но защита зависит от сорта.", "Prefers cool conditions; young plants may tolerate light frost, depending on cultivar.", "Жара ускоряет стрелкование; используйте полутень и своевременный сбор.", "Heat accelerates bolting; use partial shade and harvest promptly."),
        PlantTemperatureGuidance("radish", 5, 25, 10, 20, "Прохладостойкий корнеплод; при сильном морозе защищайте всходы.", "A cool-tolerant root crop; protect seedlings during hard frost.", "Жара и пересыхание усиливают горечь и ухудшают качество корнеплодов.", "Heat and drying can increase pungency and reduce root quality."),
        PlantTemperatureGuidance("beetroot", 10, 25, 15, 24, "Всходы переносят прохладу, но длительный холод может вызвать стрелкование.", "Seedlings tolerate cool weather, but prolonged chill can trigger bolting.", "В жару поддерживайте влажность почвы и избегайте пересыхания.", "In hot weather maintain soil moisture and avoid drying out."),
        PlantTemperatureGuidance("strawberry", 15, 25, 15, 25, "Цветки уязвимы к весенним заморозкам; укрывайте посадки при угрозе холода.", "Flowers are vulnerable to spring frost; cover plants when frost threatens.", "При жаре используйте мульчу и равномерный полив; перегрев ухудшает качество ягод.", "In heat use mulch and even watering; overheating reduces berry quality."),
        PlantTemperatureGuidance("basil", 20, 30, 20, 30, "Очень чувствителен к холоду и заморозкам; высаживайте только в тёплую почву.", "Very sensitive to cold and frost; plant only in warm soil.", "При сильной жаре не допускайте пересыхания корней и увядания.", "During intense heat prevent root-zone drying and wilting."),
        PlantTemperatureGuidance("dill", 10, 25, 15, 22, "Прохладостойкий однолетник; молодые всходы обычно переносят лёгкое похолодание.", "A cool-tolerant annual; young seedlings generally tolerate light chill.", "В жару быстрее образует цветоносы; сейте повторными партиями.", "In heat it bolts sooner; use succession sowing."),
        PlantTemperatureGuidance("onion", 10, 25, 13, 24, "Укоренившиеся растения достаточно холодостойки; молодые посадки защищайте при сильном морозе.", "Established plants are fairly cold-hardy; protect young plantings in hard frost.", "В жару особенно важны равномерный полив и отсутствие конкуренции сорняков.", "In heat, even watering and weed control are especially important."),
        PlantTemperatureGuidance("cabbage", 10, 25, 15, 20, "Предпочитает прохладу; устойчивость к морозу зависит от вида и стадии развития.", "Prefers cool conditions; frost tolerance varies by type and growth stage.", "Жара может ухудшать формирование кочана; обеспечьте влагу и проветривание.", "Heat can impair head formation; maintain moisture and airflow."),
        PlantTemperatureGuidance("pepper", 20, 30, 20, 30, "Теплолюбив; повреждается холодом и не переносит заморозки.", "Warm-season crop; cold-sensitive and unable to tolerate frost.", "При температуре выше 32 °C завязывание плодов может снижаться; обеспечьте проветривание.", "Fruit set may decline above 32 °C; provide ventilation."),
        PlantTemperatureGuidance("eggplant", 24, 30, 22, 30, "Очень теплолюбив; высаживайте после прогрева почвы и окончания заморозков.", "Requires warmth; transplant after soil warms and frost risk has passed.", "При экстремальной жаре защищайте корневую зону мульчей и поддерживайте полив.", "During extreme heat mulch the root zone and maintain watering."),
        PlantTemperatureGuidance("zucchini", 20, 30, 18, 27, "Чувствителен к заморозкам; прямой посев проводите в прогретую почву.", "Frost-sensitive; direct sow into warm soil.", "В жару поддерживайте стабильную влажность, особенно во время цветения и плодоношения.", "Maintain steady moisture in heat, especially during flowering and fruiting."),
        PlantTemperatureGuidance("pumpkin", 20, 30, 18, 27, "Не переносит заморозки; высаживайте после устойчивого потепления.", "Cannot tolerate frost; plant after reliably warm weather arrives.", "Сильная жара повышает потребность в воде; мульчируйте почву.", "Strong heat increases water demand; mulch the soil."),
        PlantTemperatureGuidance("garlic", 5, 15, 10, 20, "Зимостойкость зависит от сорта и укоренения; избегайте переувлажнения в холодный период.", "Hardiness depends on cultivar and establishment; avoid waterlogging during cold periods.", "В жару прекратите избыточный полив по мере созревания луковиц.", "In hot weather avoid excess watering as bulbs mature."),
        PlantTemperatureGuidance("peas", 5, 24, 10, 20, "Прохладостойкая культура; молодые растения выдерживают лёгкие заморозки.", "A cool-season crop; young plants tolerate light frost.", "Жара сокращает цветение и налив стручков; сейте в прохладный сезон.", "Heat shortens flowering and pod filling; grow in the cool season."),
        PlantTemperatureGuidance("spinach", 5, 20, 7, 18, "Хорошо приспособлен к прохладе; сильный мороз может повредить листья.", "Well adapted to cool weather; hard frost can damage leaves.", "Жара быстро вызывает стрелкование; выбирайте прохладные сроки и полутень.", "Heat quickly triggers bolting; choose cool sowing windows and partial shade."),
        PlantTemperatureGuidance("parsley", 10, 25, 10, 22, "Укоренившаяся петрушка переносит прохладу; молодые всходы развиваются медленно.", "Established parsley tolerates cool weather; seedlings develop slowly.", "В жару обеспечьте полутень и равномерную влажность.", "Provide partial shade and even moisture in hot weather."),
        PlantTemperatureGuidance("beans", 16, 30, 18, 27, "Теплолюбивы; холодная почва вызывает плохое прорастание и загнивание семян.", "Warm-season crop; cold soil causes poor germination and seed rot.", "При сильной жаре цветение и завязывание бобов могут снижаться.", "Flowering and pod set may decline during intense heat."),
        PlantTemperatureGuidance("corn", 18, 30, 18, 30, "Сейте только в прогретую почву; всходы чувствительны к заморозкам.", "Sow only in warm soil; seedlings are frost-sensitive.", "В жару особенно важен полив во время выметывания и налива зерна.", "Water is especially important during tasselling and grain fill in hot weather."),
        PlantTemperatureGuidance("turnip", 5, 25, 10, 20, "Прохладостойкая культура; молодые растения выдерживают лёгкое похолодание.", "A cool-tolerant crop; young plants handle light chill.", "Жара и пересыхание ухудшают вкус и текстуру корнеплодов.", "Heat and drying reduce root flavour and texture."),
        PlantTemperatureGuidance("parsnip", 10, 25, 10, 22, "Прохладостойкий корнеплод; всходы развиваются медленно и нуждаются в стабильных условиях.", "A cool-tolerant root crop; seedlings emerge slowly and need stable conditions.", "В жару поддерживайте равномерную влажность почвы.", "Maintain even soil moisture during hot weather."),
        PlantTemperatureGuidance("celery", 15, 24, 15, 22, "Молодые растения чувствительны к продолжительному холоду, который может вызвать стрелкование.", "Young plants are sensitive to prolonged chill, which can trigger bolting.", "Не допускайте пересыхания; жара усиливает стресс и снижает качество черешков.", "Avoid drying out; heat increases stress and reduces stalk quality."),
        PlantTemperatureGuidance("leek", 10, 25, 12, 22, "Достаточно холодостоек после укоренения; молодую рассаду защищайте от сильного мороза.", "Fairly cold-hardy once established; protect young transplants from hard frost.", "В жару поддерживайте равномерную влажность и мульчирование.", "Maintain even moisture and mulch during hot weather."),
        PlantTemperatureGuidance("broccoli", 10, 25, 15, 22, "Предпочитает прохладу; заморозки могут повредить молодые соцветия.", "Prefers cool conditions; frost can damage young heads.", "Жара ускоряет рыхление соцветий и стрелкование; планируйте прохладный сезон.", "Heat can loosen heads and trigger bolting; plan for a cool season."),
        PlantTemperatureGuidance("cauliflower", 10, 25, 15, 22, "Чувствительна к резким перепадам температуры; защищайте формирующиеся головки.", "Sensitive to abrupt temperature swings; protect developing curds.", "Жара может нарушать формирование головок; поддерживайте стабильную влажность.", "Heat can disrupt curd formation; maintain stable moisture."),
        PlantTemperatureGuidance("raspberry", 10, 20, 15, 24, "Зимостойкость зависит от сорта и типа побегов; защищайте цветки от возвратных заморозков.", "Winter hardiness depends on cultivar and cane type; protect flowers from late frost.", "При жаре используйте мульчу и регулярный полив, особенно во время налива ягод.", "Use mulch and regular watering in heat, especially while berries fill."),
        PlantTemperatureGuidance("blackcurrant", 10, 20, 15, 24, "Куст обычно зимостоек, но цветки могут повреждаться возвратными заморозками.", "The shrub is generally winter-hardy, but flowers can be damaged by late frost.", "В жару поддерживайте влагу в корневой зоне и мульчируйте.", "Maintain root-zone moisture and mulch during hot weather."),
        PlantTemperatureGuidance("blackberry", 10, 20, 18, 26, "Зимостойкость сильно зависит от сорта; защищайте побеги и цветки при поздних заморозках.", "Hardiness varies widely by cultivar; protect canes and flowers during late frost.", "Высокая жара может ухудшать качество ягод; поддерживайте равномерный полив.", "High heat can reduce berry quality; maintain even watering."),
        PlantTemperatureGuidance("blueberry", 15, 25, 15, 24, "Почки и цветки могут повреждаться заморозками; устойчивость зависит от сорта.", "Buds and flowers can be frost-damaged; tolerance depends on cultivar.", "В жару особенно важны мульча, прохладная корневая зона и стабильная влажность.", "Mulch, a cool root zone and steady moisture are especially important in heat."),
        PlantTemperatureGuidance("gooseberry", 10, 20, 15, 24, "Куст зимостоек, но раннее цветение может попасть под возвратный заморозок.", "The shrub is winter-hardy, but early flowers can meet late frost.", "В жару обеспечьте полив и проветривание кроны.", "Provide watering and good canopy airflow in hot weather."),
        PlantTemperatureGuidance("redcurrant", 10, 20, 15, 24, "Куст переносит холод, но цветки и завязи уязвимы к возвратным заморозкам.", "The shrub tolerates cold, but flowers and fruitlets are vulnerable to late frost.", "В жару мульчируйте и не допускайте пересыхания корневой зоны.", "Mulch and prevent root-zone drying in hot weather."),
        PlantTemperatureGuidance("sea-buckthorn", 10, 20, 15, 25, "Взрослые растения обычно морозостойки; молодые посадки защищайте до укоренения.", "Mature plants are generally frost-hardy; protect young plants until established.", "В жару поливайте молодые растения; взрослые укоренившиеся кусты обычно устойчивее к засухе.", "Water young plants in heat; established shrubs are generally more drought-tolerant."),
        PlantTemperatureGuidance("rhubarb", 5, 20, 10, 22, "Многолетник зимостоек; молодые листья могут повреждаться сильным заморозком.", "A hardy perennial; young leaves can be damaged by hard frost.", "В жару поддерживайте влажность почвы и мульчируйте корневую зону.", "Maintain soil moisture and mulch the root zone in hot weather."),
        PlantTemperatureGuidance("asparagus", 15, 25, 15, 25, "Зимостойкий многолетник в период покоя; молодые побеги уязвимы к заморозкам.", "A hardy dormant perennial; emerging spears are vulnerable to frost.", "В жару поддерживайте влагу после сбора, чтобы сохранить рост папоротника.", "Maintain moisture after harvest in hot weather to sustain fern growth."),
        PlantTemperatureGuidance("kale", 5, 20, 10, 22, "Хорошо переносит прохладу; лёгкий мороз может улучшать вкус листьев.", "Tolerates cool weather well; light frost can improve leaf flavour.", "Сильная жара ухудшает качество листьев; выбирайте полутень и прохладные сроки.", "Strong heat reduces leaf quality; use partial shade and cool-season timing."),
        PlantTemperatureGuidance("arugula", 5, 20, 10, 20, "Прохладостойкая зелень; всходы выдерживают лёгкое похолодание.", "A cool-season green; seedlings tolerate light chill.", "Жара быстро вызывает стрелкование и усиливает остроту листьев.", "Heat quickly triggers bolting and increases leaf pungency."),
        PlantTemperatureGuidance("chard", 10, 25, 15, 24, "Переносит прохладу, но сильный мороз повреждает листья.", "Tolerates cool weather, but hard frost damages leaves.", "В жару поливайте регулярно и используйте мульчу.", "Water regularly and use mulch in hot weather."),
        PlantTemperatureGuidance("watermelon", 25, 35, 22, 30, "Очень теплолюбив; не переносит холодную почву и заморозки.", "Requires warmth; cannot tolerate cold soil or frost.", "Жара повышает потребность в воде; при экстремальной жаре защищайте молодые растения.", "Heat increases water demand; protect young plants during extreme heat."),
        PlantTemperatureGuidance("melon", 25, 35, 22, 30, "Очень теплолюбив; высаживайте после устойчивого прогрева почвы.", "Requires warmth; transplant after soil has warmed reliably.", "При сильной жаре поддерживайте равномерный полив и защищайте плоды от ожогов.", "Maintain even watering and protect fruit from sunscald during intense heat."),
    )

    private val byId = profiles.associateBy { it.plantId }

    fun all(): List<PlantTemperatureGuidance> = profiles.toList()

    fun find(plantId: String): PlantTemperatureGuidance? =
        byId[plantId.trim().lowercase()]
}
