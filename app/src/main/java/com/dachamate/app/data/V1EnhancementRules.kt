package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** Dated, zone-linked soil amendment entry; stored alongside the existing soil preference store. */
data class SoilAmendment(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val soilProfileId: String,
    val zoneId: String = "",
    val material: String,
    val quantity: Double? = null,
    val unit: String = "",
    val appliedEpochDay: Long = LocalDate.now().toEpochDay(),
    val notes: String = "",
)

object SoilAmendmentRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(value: SoilAmendment): SoilAmendment = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.trim().ifBlank { "garden-default" },
        soilProfileId = value.soilProfileId.trim().take(80),
        zoneId = value.zoneId.trim().take(80),
        material = value.material.trim().take(80),
        quantity = value.quantity?.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000.0),
        unit = value.unit.trim().take(20),
        appliedEpochDay = value.appliedEpochDay,
        notes = value.notes.trim().take(500),
    )

    fun history(entries: List<SoilAmendment>, gardenId: String, profileId: String): List<SoilAmendment> =
        entries.map(::normalize).filter { it.gardenId == gardenId && it.soilProfileId == profileId && it.material.isNotBlank() && isValidEpochDay(it.appliedEpochDay) }
            .sortedWith(compareByDescending<SoilAmendment> { it.appliedEpochDay }.thenBy { it.material.lowercase() })
}

object SoilAmendmentStore {
    private const val PREFS = "dachamate_soil_profiles"
    private const val KEY = "soil_amendments"

    fun load(context: Context): List<SoilAmendment> = readJson(context, PREFS, KEY) { item ->
        SoilAmendmentRules.normalize(
            SoilAmendment(
                id = item.optString("id"), gardenId = item.optString("gardenId"),
                soilProfileId = item.optString("soilProfileId"), zoneId = item.optString("zoneId"),
                material = item.optString("material"),
                quantity = item.optDouble("quantity", Double.NaN).takeIf { it.isFinite() },
                unit = item.optString("unit"), appliedEpochDay = item.optLong("appliedEpochDay", 0L),
                notes = item.optString("notes"),
            ),
        )
    }.filter { it.material.isNotBlank() && it.soilProfileId.isNotBlank() && SoilAmendmentRules.isValidEpochDay(it.appliedEpochDay) }

    fun save(context: Context, entries: List<SoilAmendment>) {
        writeJson(context, PREFS, KEY, entries.filter { SoilAmendmentRules.isValidEpochDay(it.appliedEpochDay) }.map(SoilAmendmentRules::normalize).filter { it.material.isNotBlank() && it.soilProfileId.isNotBlank() }) { value ->
            JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                .put("soilProfileId", value.soilProfileId).put("zoneId", value.zoneId)
                .put("material", value.material).put("quantity", value.quantity ?: JSONObject.NULL)
                .put("unit", value.unit).put("appliedEpochDay", value.appliedEpochDay).put("notes", value.notes)
        }
    }
}

/** Dated condition survey for a property-register record. */
data class PropertyInspection(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val propertyId: String,
    val inspectedEpochDay: Long = LocalDate.now().toEpochDay(),
    val condition: String = "GOOD",
    val defects: String = "",
    val recommendedAction: String = "",
    val followUpTaskId: String = "",
    /** Optional next inspection date; absent on legacy records. */
    val nextReviewEpochDay: Long? = null,
)

object PropertyInspectionRules {
    private val conditions = setOf("EXCELLENT", "GOOD", "FAIR", "POOR", "CRITICAL")

    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    fun normalize(value: PropertyInspection): PropertyInspection = value.copy(
        id = value.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = value.gardenId.trim().ifBlank { "garden-default" },
        propertyId = value.propertyId.trim().take(80),
        inspectedEpochDay = value.inspectedEpochDay,
        condition = value.condition.trim().uppercase().takeIf { it in conditions } ?: "GOOD",
        defects = value.defects.trim().take(700),
        recommendedAction = value.recommendedAction.trim().take(700),
        followUpTaskId = value.followUpTaskId.trim().take(80),
        nextReviewEpochDay = value.nextReviewEpochDay?.takeIf(::isValidEpochDay),
    )

    fun history(entries: List<PropertyInspection>, gardenId: String, propertyId: String): List<PropertyInspection> =
        entries.map(::normalize).filter { it.gardenId == gardenId.trim() && it.propertyId == propertyId.trim() && isValidEpochDay(it.inspectedEpochDay) }
            .sortedWith(compareByDescending<PropertyInspection> { it.inspectedEpochDay }.thenByDescending { it.id })

    /** Insert/update a dated inspection while preserving stable identity and garden boundaries. */
    fun upsert(entries: List<PropertyInspection>, value: PropertyInspection): List<PropertyInspection> {
        val normalized = normalize(value)
        if (normalized.propertyId.isBlank() || !isValidEpochDay(normalized.inspectedEpochDay)) return entries
        val index = entries.indexOfFirst {
            it.id == normalized.id && it.gardenId.trim() == normalized.gardenId
        }
        return if (index < 0) entries + normalized
        else entries.mapIndexed { position, current -> if (position == index) normalized else current }
    }

    /** Remove only one inspection belonging to the requested garden and property. */
    fun remove(
        entries: List<PropertyInspection>,
        gardenId: String,
        propertyId: String,
        inspectionId: String,
    ): List<PropertyInspection> {
        val scope = gardenId.trim()
        val property = propertyId.trim()
        val id = inspectionId.trim()
        if (scope.isBlank() || property.isBlank() || id.isBlank()) return entries
        return entries.filterNot {
            it.gardenId.trim() == scope && it.propertyId.trim() == property && it.id == id
        }
    }

    fun scheduledReviews(entries: List<PropertyInspection>, gardenId: String, todayEpochDay: Long): List<PropertyInspection> {
        val scope = gardenId.trim()
        if (scope.isBlank() || !isValidEpochDay(todayEpochDay)) return emptyList()
        return entries.map(::normalize)
            .filter { it.gardenId == scope && it.nextReviewEpochDay != null && it.nextReviewEpochDay <= todayEpochDay }
            .sortedWith(compareBy<PropertyInspection> { it.nextReviewEpochDay }.thenBy { it.propertyId })
    }

    /** Latest valid inspection per property for a selected garden. */
    fun latestByProperty(entries: List<PropertyInspection>, gardenId: String): Map<String, PropertyInspection> =
        entries.map(::normalize)
            .filter { it.gardenId == gardenId.trim() && it.propertyId.isNotBlank() && isValidEpochDay(it.inspectedEpochDay) }
            .groupBy { it.propertyId }
            .mapValues { (_, inspections) -> inspections.maxBy { it.inspectedEpochDay } }
}

object PropertyInspectionStore {
    private const val PREFS = "dachamate_property"
    private const val KEY = "inspections"

    fun load(context: Context): List<PropertyInspection> = readJson(context, PREFS, KEY) { item ->
        PropertyInspectionRules.normalize(
            PropertyInspection(
                id = item.optString("id"), gardenId = item.optString("gardenId"),
                propertyId = item.optString("propertyId"), inspectedEpochDay = item.optLong("inspectedEpochDay", 0L),
                condition = item.optString("condition"), defects = item.optString("defects"),
                recommendedAction = item.optString("recommendedAction"), followUpTaskId = item.optString("followUpTaskId"),
                nextReviewEpochDay = item.optLong("nextReviewEpochDay", Long.MIN_VALUE)
                    .takeIf { it != Long.MIN_VALUE && PropertyInspectionRules.isValidEpochDay(it) },
            ),
        )
    }.filter { it.propertyId.isNotBlank() && PropertyInspectionRules.isValidEpochDay(it.inspectedEpochDay) }

    fun save(context: Context, entries: List<PropertyInspection>) {
        writeJson(context, PREFS, KEY, entries.filter { PropertyInspectionRules.isValidEpochDay(it.inspectedEpochDay) }.map(PropertyInspectionRules::normalize).filter { it.propertyId.isNotBlank() }) { value ->
            JSONObject().put("id", value.id).put("gardenId", value.gardenId)
                .put("propertyId", value.propertyId).put("inspectedEpochDay", value.inspectedEpochDay)
                .put("condition", value.condition).put("defects", value.defects)
                .put("recommendedAction", value.recommendedAction).put("followUpTaskId", value.followUpTaskId)
                .put("nextReviewEpochDay", value.nextReviewEpochDay ?: JSONObject.NULL)
        }
    }
}

/** Optional reorder point, keyed by purchase ID and held in the already-backed-up finance preferences. */
data class StockThreshold(
    val purchaseId: String,
    val gardenId: String,
    val minimumQuantity: Double,
)

data class LowStockAlert(
    val purchase: GardenPurchase,
    val minimumQuantity: Double,
    /** Quantity needed to restore the item to its configured minimum threshold. */
    val suggestedRestockQuantity: Double,
)

object LowStockRules {
    fun normalize(value: StockThreshold): StockThreshold? =
        value.copy(
            purchaseId = value.purchaseId.trim().take(80),
            gardenId = value.gardenId.ifBlank { "garden-default" },
            minimumQuantity = value.minimumQuantity.takeIf { it.isFinite() && it > 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        ).takeIf { it.purchaseId.isNotBlank() && it.minimumQuantity > 0.0 }

    fun alerts(purchases: List<GardenPurchase>, thresholds: List<StockThreshold>, gardenId: String): List<LowStockAlert> {
        val byId = thresholds.mapNotNull(::normalize).filter { it.gardenId == gardenId }.associateBy { it.purchaseId }
        return purchases.map(GardenPurchaseRules::normalize)
            .filter { it.gardenId == gardenId }
            .mapNotNull { purchase ->
                val threshold = byId[purchase.id]?.minimumQuantity
                if (threshold != null && purchase.remainingQuantity <= threshold) {
                    val needed = (threshold - purchase.remainingQuantity).coerceAtLeast(0.0)
                    LowStockAlert(purchase, threshold, needed.takeIf { it.isFinite() } ?: 0.0)
                } else null
            }
            .sortedBy { it.purchase.remainingQuantity / it.minimumQuantity }
    }
}

object StockThresholdStore {
    private const val PREFS = "dachamate_finance"
    private const val KEY = "stock_thresholds"

    fun load(context: Context): List<StockThreshold> = readJson(context, PREFS, KEY) { item ->
        LowStockRules.normalize(
            StockThreshold(item.optString("purchaseId"), item.optString("gardenId"), item.optDouble("minimumQuantity", 0.0)),
        ) ?: StockThreshold("", "", 0.0)
    }.filter { it.purchaseId.isNotBlank() }

    fun save(context: Context, values: List<StockThreshold>) {
        writeJson(context, PREFS, KEY, values.mapNotNull(LowStockRules::normalize)) { value ->
            JSONObject().put("purchaseId", value.purchaseId).put("gardenId", value.gardenId)
                .put("minimumQuantity", value.minimumQuantity)
        }
    }
}

data class HarvestEstimate(
    val plantId: String,
    val plantName: String,
    val expectedEpochDay: Long,
    val daysUntil: Long,
    val status: String,
    /** USER_ENTERED takes precedence over the offline crop-maturity reference. */
    val source: String,
)

/** Conservative offline maturity references. They are indicative, not forecasts or guarantees. */
object HarvestEstimateRules {
    private val maturityDays = mapOf(
        "tomato" to 85L, "cucumber" to 60L, "carrot" to 75L, "potato" to 100L,
        "lettuce" to 50L, "radish" to 30L, "beetroot" to 65L, "strawberry" to 120L,
        "basil" to 60L, "dill" to 45L, "onion" to 110L, "cabbage" to 100L,
        "pepper" to 100L, "eggplant" to 100L, "zucchini" to 55L, "pumpkin" to 110L,
        "garlic" to 240L, "peas" to 65L, "spinach" to 45L, "parsley" to 90L,
        "turnip" to 55L, "parsnip" to 120L, "celery" to 120L, "leek" to 120L,
        "broccoli" to 90L, "cauliflower" to 100L, "raspberry" to 365L, "blackcurrant" to 365L,
        "corn" to 85L, "blackberry" to 365L, "blueberry" to 365L, "gooseberry" to 150L,
        "watermelon" to 90L, "melon" to 90L, "beans" to 65L,
        "kale" to 60L, "arugula" to 40L, "chard" to 55L,
    )

    fun estimate(plant: GardenPlant, todayEpochDay: Long): HarvestEstimate? {
        if (plant.lifecycleStage.equals("HARVESTED", ignoreCase = true) || plant.plantedEpochDay < 0L) return null
        val explicitDate = plant.expectedHarvestEpochDay
        if (explicitDate != null && explicitDate < 0L) return null
        val cropId = PlantingCalendarPlanner.normalizeCropId(plant.name)
        val inferredDays = maturityDays[cropId]
        val inferredDate = inferredDays?.let { days ->
            runCatching { Math.addExact(plant.plantedEpochDay, days) }.getOrNull()
        }
        val expected = explicitDate ?: inferredDate ?: return null
        if (expected < plant.plantedEpochDay) return null
        val safeToday = todayEpochDay.coerceAtLeast(0L)
        val days = expected - safeToday
        val status = when {
            days < 0L -> "OVERDUE"
            days <= 7L -> "READY_WINDOW"
            else -> "UPCOMING"
        }
        return HarvestEstimate(
            plantId = plant.id,
            plantName = plant.name.trim().take(80),
            expectedEpochDay = expected,
            daysUntil = days,
            status = status,
            source = if (explicitDate != null) "USER_ENTERED" else "CROP_REFERENCE",
        )
    }

    fun forGarden(plants: List<GardenPlant>, gardenId: String, todayEpochDay: Long): List<HarvestEstimate> {
        val selectedGarden = gardenId.trim()
        if (selectedGarden.isBlank()) return emptyList()
        return plants.filter { it.gardenId.trim() == selectedGarden }
            .mapNotNull { estimate(it, todayEpochDay) }
            .sortedWith(compareBy<HarvestEstimate> { it.expectedEpochDay }.thenBy { it.plantName.lowercase() }.thenBy { it.plantId })
    }
}

/** Category and inclusive date filters for the completed-task register. */
object TaskHistoryFilterRules {
    fun filter(
        tasks: List<DachaTask>,
        gardenId: String,
        category: String? = null,
        fromEpochDay: Long? = null,
        throughEpochDay: Long? = null,
    ): List<DachaTask> {
        if (gardenId.isBlank()) return emptyList()
        if (fromEpochDay != null && !DachaTaskRules.isValidEpochDay(fromEpochDay)) return emptyList()
        if (throughEpochDay != null && !DachaTaskRules.isValidEpochDay(throughEpochDay)) return emptyList()
        if (fromEpochDay != null && throughEpochDay != null && fromEpochDay > throughEpochDay) return emptyList()
        val normalizedCategory = category?.trim()?.takeIf { it.isNotBlank() }
        return tasks.asSequence()
            .map(DachaTaskRules::normalize)
            .filter { task ->
                task.gardenId == gardenId.trim() && task.completed &&
                    (normalizedCategory == null || task.category.equals(normalizedCategory, ignoreCase = true)) &&
                    task.completedEpochDay != null &&
                    (fromEpochDay == null || task.completedEpochDay >= fromEpochDay) &&
                    (throughEpochDay == null || task.completedEpochDay <= throughEpochDay)
            }
            .sortedWith(
                compareByDescending<DachaTask> { it.completedEpochDay ?: Long.MIN_VALUE }
                    .thenByDescending { it.dueEpochDay ?: Long.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
            .take(100)
            .toList()
    }
}

/** Additional specialist reference notes, bundled locally and searchable in both languages. */
data class OfflineKnowledgeNote(
    val id: String,
    val topic: String,
    val titleRu: String,
    val titleEn: String,
    val bodyRu: String,
    val bodyEn: String,
    val keywords: List<String>,
)

object OfflineKnowledgeExpansion {
    private val notes = listOf(
        OfflineKnowledgeNote("nitrogen-deficiency", "NUTRIENT", "Недостаток азота", "Nitrogen deficiency", "Старые листья равномерно бледнеют, рост замедляется. Проверьте влажность и состояние корней; вносите азот только по инструкции и избегайте перекорма.", "Older leaves may turn uniformly pale and growth can slow. Check moisture and roots first; apply nitrogen only according to the product label and avoid overfeeding.", listOf("yellow leaves", "pale", "nitrogen", "азот", "желтые листья")),
        OfflineKnowledgeNote("iron-deficiency", "NUTRIENT", "Недостаток железа", "Iron deficiency", "Молодые листья желтеют между зелёными жилками. Часто причина связана с высоким pH или повреждением корней; проверьте условия, прежде чем добавлять микроэлементы.", "Young leaves may yellow between green veins. High pH or root stress can contribute; check growing conditions before adding micronutrients.", listOf("chlorosis", "iron", "железо", "хлороз")),
        OfflineKnowledgeNote("blossom-end-rot", "DISORDER", "Вершинная гниль плодов", "Blossom-end rot", "Тёмное вдавленное пятно на конце плода часто связано с нестабильным поступлением кальция из-за колебаний влажности. Поддерживайте равномерный полив; не считайте это автоматически дефицитом кальция в почве.", "A dark sunken patch at the blossom end is often linked to uneven calcium delivery during moisture swings. Keep watering consistent; do not assume the soil itself lacks calcium.", listOf("tomato", "calcium", "blossom rot", "вершинная гниль")),
        OfflineKnowledgeNote("powdery-mildew", "DISEASE", "Мучнистая роса", "Powdery mildew", "Белый мучнистый налёт часто появляется при плохой циркуляции воздуха. Удаляйте сильно поражённые части, избегайте загущения и используйте только разрешённые средства по этикетке.", "White powdery growth is commonly encouraged by poor airflow. Remove badly affected material, reduce crowding and use only locally permitted products according to their labels.", listOf("fungus", "white coating", "мучнистая роса")),
        OfflineKnowledgeNote("aphids", "PEST", "Тля", "Aphids", "Колонии мелких насекомых часто находятся на молодых побегах и нижней стороне листьев. Осмотрите растения, смойте небольшие колонии водой и поддерживайте полезных насекомых.", "Clusters of small insects often gather on soft shoots and leaf undersides. Inspect plants, wash off small colonies with water and conserve beneficial insects.", listOf("insects", "sticky leaves", "тля")),
        OfflineKnowledgeNote("slugs", "PEST", "Слизни", "Slugs", "Неровные отверстия и слизистые следы указывают на возможное присутствие слизней. Убирайте укрытия и растительные остатки, осматривайте грядки вечером.", "Irregular holes and slime trails can indicate slugs. Remove hiding places and excess debris, then inspect beds in the evening.", listOf("holes", "slime", "слизни")),
        OfflineKnowledgeNote("transplant-shock", "GROWING", "Стресс после пересадки", "Transplant shock", "После пересадки временное увядание возможно. Притените растение на короткий период, поддерживайте умеренную влажность и не вносите концентрированные удобрения до восстановления.", "Temporary wilting can follow transplanting. Provide brief shade, maintain moderate moisture and avoid concentrated fertiliser until the plant recovers.", listOf("transplant", "wilting", "пересадка")),
        OfflineKnowledgeNote("germination-failure", "SEEDS", "Плохая всхожесть", "Poor germination", "Проверьте возраст семян, глубину посева, температуру и равномерность влажности. Не заливайте субстрат: недостаток кислорода также мешает прорастанию.", "Check seed age, sowing depth, temperature and even moisture. Avoid waterlogging: a lack of oxygen can also prevent germination.", listOf("seed", "sprouting", "семена", "всходы")),
        OfflineKnowledgeNote("watering-stress", "WATER", "Стресс от полива", "Watering stress", "Увядание может быть вызвано как засухой, так и переувлажнением. Проверьте влажность на глубине корней и дренаж, прежде чем увеличивать полив.", "Wilting can result from both drought and waterlogging. Check moisture at root depth and drainage before increasing watering.", listOf("wilting", "overwatering", "underwatering", "полив")),
        OfflineKnowledgeNote("soil-compaction", "SOIL", "Уплотнение почвы", "Soil compaction", "Плотная почва ограничивает воздух и проникновение воды. Не работайте по мокрой земле; добавляйте органику и избегайте хождения по грядкам.", "Compacted soil restricts air and water movement. Avoid working wet soil, add suitable organic matter and keep foot traffic off beds.", listOf("compaction", "drainage", "уплотнение")),
        OfflineKnowledgeNote("seedling-leggy", "SEEDLINGS", "Вытянутая рассада", "Leggy seedlings", "Тонкие вытянутые стебли часто означают недостаток света и избыток тепла. Улучшите освещение, обеспечьте умеренную температуру и расстояние между растениями.", "Thin, stretched stems commonly indicate insufficient light and excessive warmth. Improve lighting, moderate temperature and spacing.", listOf("seedlings", "light", "рассада")),
        OfflineKnowledgeNote("mulching", "SOIL", "Мульчирование", "Mulching", "Мульча помогает уменьшить испарение и сорняки. Не прижимайте влажную мульчу к стеблям и учитывайте материал, сезон и влажность участка.", "Mulch can reduce evaporation and weeds. Keep wet mulch away from stems and consider material, season and site moisture.", listOf("mulch", "moisture", "мульча")),
        OfflineKnowledgeNote("early-blight", "DISEASE", "Ранняя гниль", "Early blight", "На старых листьях могут появляться коричневые пятна с концентрическими кольцами. Удаляйте поражённые листья, не мочите листву при поливе и соблюдайте севооборот; похожие симптомы могут иметь другие причины.", "Older leaves may develop brown spots with concentric rings. Remove affected leaves, water at soil level and rotate crops; other problems can look similar.", listOf("alternaria", "tomato leaf spots", "концентрические пятна", "альтернариоз")),
        OfflineKnowledgeNote("damping-off", "SEEDLINGS", "Чёрная ножка рассады", "Damping-off", "Сеянцы могут темнеть и перетягиваться у поверхности субстрата, затем падать. Используйте чистые ёмкости и субстрат, обеспечьте вентиляцию и не переувлажняйте посевы.", "Seedlings may darken and collapse at the soil line. Use clean containers and mix, provide airflow and avoid persistently wet growing media.", listOf("seedling collapse", "fungal", "чёрная ножка", "полегание")),
        OfflineKnowledgeNote("pollination", "GROWING", "Опыление плодовых культур", "Pollination and fruit set", "Слабое образование плодов может быть связано с отсутствием опылителей, холодом или жарой во время цветения. Сохраняйте цветущие растения для опылителей и избегайте обработок по цветкам.", "Poor fruit set can relate to low pollinator activity or temperature stress during flowering. Keep pollinator-friendly blooms and avoid spraying open flowers.", listOf("fruit set", "pollinators", "опыление", "завязь")),
        OfflineKnowledgeNote("frost-injury", "CLIMATE", "Повреждение заморозком", "Frost injury", "После заморозка листья могут стать водянистыми, потемнеть или увянуть. Не спешите удалять все повреждённые части: дождитесь оценки нового роста и защищайте чувствительные растения при следующих похолоданиях.", "After frost, leaves may look water-soaked, dark or wilted. Wait to assess new growth before pruning heavily, and protect sensitive plants during later cold snaps.", listOf("cold damage", "freeze", "frost", "заморозок", "подмерзание")),
        OfflineKnowledgeNote("potassium-deficiency", "NUTRIENT", "Недостаток калия", "Potassium deficiency", "На старых листьях могут появляться краевые пожелтения и подсыхание, но похожие признаки вызывают засуха и засоление. Проверьте полив и результаты анализа почвы до внесения калийных удобрений.", "Older leaves may show marginal yellowing or scorching, but drought and salinity can look similar. Check watering and soil-test results before applying potassium.", listOf("potash", "leaf edge burn", "калий", "краевой ожог")),
        OfflineKnowledgeNote("leaf-miner", "PEST", "Листовые минёры", "Leaf miners", "Светлые извилистые ходы внутри листовой пластинки могут указывать на личинок минёров. Удаляйте сильно поражённые листья, проверяйте нижнюю сторону и сохраняйте полезных насекомых.", "Pale winding trails within leaves can indicate leaf-miner larvae. Remove heavily affected leaves, inspect undersides and protect beneficial insects.", listOf("mines", "leaf tunnels", "минёр", "ходы на листьях")),
        OfflineKnowledgeNote("botrytis", "DISEASE", "Серая гниль", "Gray mould", "Серый пушистый налёт часто развивается на отмирающих тканях при высокой влажности и слабом воздухообмене. Удаляйте поражённые остатки, улучшайте вентиляцию и избегайте длительного увлажнения листьев.", "Grey fuzzy growth often develops on dying tissue in humid, poorly ventilated conditions. Remove affected debris, improve airflow and avoid prolonged leaf wetness.", listOf("botrytis", "grey mould", "gray mold", "серая гниль")),

        OfflineKnowledgeNote("magnesium-deficiency", "NUTRIENT", "Недостаток магния", "Magnesium deficiency", "Пожелтение между жилками на старых листьях может указывать на недостаток магния, но похожие симптомы вызывают другие нарушения. Проверьте pH, полив и анализ почвы до внесения добавок.", "Interveinal yellowing on older leaves can indicate magnesium deficiency, but other disorders can look similar. Check pH, watering and soil-test results before applying supplements.", listOf("interveinal chlorosis", "magnesium", "магний", "межжилковый хлороз")),
        OfflineKnowledgeNote("phosphorus-deficiency", "NUTRIENT", "Недостаток фосфора", "Phosphorus deficiency", "Замедленный рост и необычная тёмная окраска листьев могут быть связаны с недостатком фосфора, но холодная почва также ограничивает его усвоение. Проверьте температуру и pH почвы перед подкормкой.", "Slow growth and unusually dark foliage can be associated with phosphorus deficiency, but cold soil can also limit uptake. Check soil temperature and pH before feeding.", listOf("phosphorus", "purple leaves", "фосфор", "фиолетовые листья")),
        OfflineKnowledgeNote("sunscald", "DISORDER", "Солнечный ожог", "Sunscald", "Бледные, затем сухие бумажистые участки на открытых плодах или листьях могут возникать после резкого воздействия солнца. Сохраняйте здоровую листовую массу и приучайте рассаду к солнцу постепенно.", "Pale areas that become dry and papery on exposed fruit or leaves can follow sudden intense sun exposure. Retain healthy foliage and acclimatise seedlings gradually.", listOf("sunburn", "sunscald", "scorched fruit", "солнечный ожог")),
        OfflineKnowledgeNote("root-rot-risk", "DISEASE", "Риск корневой гнили", "Root rot risk", "Пожелтение и увядание при постоянно мокрой почве могут указывать на повреждение корней или гниль. Проверьте дренаж и влажность на глубине; не добавляйте воду автоматически.", "Yellowing and wilting in persistently wet soil can indicate root damage or rot. Check drainage and moisture at root depth; do not automatically add more water.", listOf("root rot", "waterlogged", "корневая гниль", "переувлажнение")),
        OfflineKnowledgeNote("seedling-hardening", "SEEDLINGS", "Закаливание рассады", "Hardening off seedlings", "Перед высадкой постепенно приучайте рассаду к солнцу, ветру и наружной температуре в течение нескольких дней. Начинайте с коротких периодов в защищённом месте и избегайте заморозков.", "Before transplanting, gradually expose seedlings to outdoor light, wind and temperatures over several days. Start with short sheltered periods and avoid frost.", listOf("hardening", "acclimatise", "acclimate", "закаливание")),
        OfflineKnowledgeNote("cabbage-white-caterpillars", "PEST", "Гусеницы белянки на капусте", "Cabbage white caterpillars", "Осматривайте капустные листья, особенно нижнюю сторону, на яйца и гусениц. Небольшое количество можно собрать вручную; защитные сетки помогают предотвратить откладку яиц, если установлены до появления вредителя.", "Inspect brassica leaves, especially undersides, for eggs and caterpillars. Small numbers can be hand-picked; insect-proof mesh can help prevent egg laying when fitted before pests arrive.", listOf("cabbage worm", "white butterfly", "гусеницы капусты", "белянка")),
        OfflineKnowledgeNote("weed-suppression", "SOIL", "Сдерживание сорняков", "Weed suppression", "Удаляйте сорняки до образования семян и рыхлите неглубоко, чтобы не повреждать корни культур. Мульча помогает уменьшить новые всходы; сначала убедитесь, что почва прогрета и материал не содержит семян сорняков.", "Remove weeds before they set seed and cultivate shallowly to avoid crop roots. Mulch can suppress new seedlings; first ensure soil is warm and the material is free of weed seeds.", listOf("weeds", "weed control", "сорняки", "прополка")),
        OfflineKnowledgeNote("soil-ph-testing", "SOIL", "Проверка кислотности почвы", "Soil pH testing", "Проверяйте pH по инструкции набора или лаборатории и берите несколько проб из одной зоны. Потребности культур различаются; не вносите известь или подкислители по одному случайному измерению.", "Test pH using the kit or laboratory instructions and collect several samples from one zone. Crop preferences vary; do not apply lime or acidifiers based on one casual reading.", listOf("soil acidity", "alkaline soil", "pH test", "кислотность", "известкование")),
        OfflineKnowledgeNote("compost-maturity", "SOIL", "Зрелость компоста", "Compost maturity", "Зрелый компост обычно имеет однородную рыхлую структуру и землистый запах; исходные материалы почти не различимы. Не используйте горячий или резко пахнущий незрелый компост рядом с корнями; соблюдайте местные правила безопасного компостирования.", "Mature compost is generally crumbly and earthy, with most original materials no longer recognisable. Keep hot or foul-smelling unfinished compost away from roots and follow local safe-composting guidance.", listOf("unfinished compost", "compost smell", "зрелый компост", "компостирование")),
        OfflineKnowledgeNote("seed-saving-basics", "SEEDS", "Основы сбора семян", "Seed-saving basics", "Собирайте семена со здоровых растений, соответствующих желаемому сорту. Семена гибридов могут не повторять свойства родительского растения; полностью высушивайте материал и подписывайте сорт и год сбора.", "Save seed from healthy plants that match the desired variety. Hybrid offspring may not retain the parent traits; dry seed thoroughly and label the variety and collection year.", listOf("save seeds", "open pollinated", "hybrid seed", "сбор семян", "семена гибридов")),
        OfflineKnowledgeNote("soil-texture-check", "SOIL", "Проверка механического состава почвы", "Soil texture check", "Смочите небольшую пробу и оцените, как она ощущается и формуется: песчаная почва рассыпается, глинистая липкая и пластичная, суглинок занимает промежуточное положение. Это ориентировочная проверка, а не замена лабораторного анализа.", "Moisten a small sample and assess how it feels and forms: sandy soil is gritty and falls apart, clay is sticky and plastic, while loam is intermediate. This is a field indication, not a substitute for laboratory analysis.", listOf("soil type", "sandy soil", "clay soil", "суглинок", "глинистая почва")),
        OfflineKnowledgeNote("compost-application", "SOIL", "Внесение зрелого компоста", "Applying mature compost", "Распределяйте зрелый компост равномерно и смешивайте с верхним слоем почвы там, где это подходит культуре. Не засыпайте основания стеблей и не используйте свежий навоз как универсальную замену компосту; учитывайте зрелость и местные рекомендации.", "Spread mature compost evenly and incorporate it into the topsoil where suitable for the crop. Keep it away from stem bases and do not treat fresh manure as a universal compost substitute; consider maturity and local guidance.", listOf("compost use", "soil organic matter", "внесение компоста", "органика")),
        OfflineKnowledgeNote("fertilizer-leaf-burn", "NUTRIENT", "Ожог от удобрений", "Fertiliser burn", "Подсыхание краёв листьев после подкормки может быть связано с высокой концентрацией солей, но похожие признаки вызывают жара и засуха. Не увеличивайте дозу; проверьте инструкцию, влажность почвы и историю внесения удобрений.", "Leaf-edge scorch after feeding can be associated with excess soluble salts, though heat and drought can look similar. Do not increase the dose; check the label, soil moisture and recent application history.", listOf("fertilizer burn", "fertiliser burn", "salt injury", "ожог удобрением", "засоление")),
    )

    fun all(): List<OfflineKnowledgeNote> = notes

    /** Stable topic chips for the library; the list is derived from bundled content. */
    fun topics(): List<String> = notes.map { it.topic }.distinct().sorted()

    /**
     * Searches both locales and supports an optional topic filter.
     * A blank query returns all notes in the selected topic; unknown topics return no results.
     */
    fun search(query: String, topic: String? = null): List<OfflineKnowledgeNote> {
        val term = query.trim()
        val normalizedTopic = topic?.trim()?.uppercase()?.takeIf { it.isNotBlank() && it != "ALL" }
        if (normalizedTopic != null && normalizedTopic !in topics()) return emptyList()
        return notes.filter { note ->
            (normalizedTopic == null || note.topic == normalizedTopic) &&
                (term.isBlank() || listOf(note.id, note.topic, note.titleRu, note.titleEn, note.bodyRu, note.bodyEn)
                    .plus(note.keywords).any { it.contains(term, ignoreCase = true) })
        }
    }
}

private fun <T> readJson(context: Context, prefs: String, key: String, decode: (JSONObject) -> T): List<T> {
    val raw = context.getSharedPreferences(prefs, Context.MODE_PRIVATE).getString(key, null) ?: return emptyList()
    return runCatching {
        val json = JSONArray(raw)
        buildList { for (index in 0 until json.length()) add(decode(json.getJSONObject(index))) }
    }.getOrDefault(emptyList())
}

private fun <T> writeJson(context: Context, prefs: String, key: String, values: List<T>, encode: (T) -> JSONObject) {
    val json = JSONArray()
    values.forEach { json.put(encode(it)) }
    context.getSharedPreferences(prefs, Context.MODE_PRIVATE).edit().putString(key, json.toString()).apply()
}
