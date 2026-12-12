package com.dachamate.app.data

/** Short, conservative care prompts for the six lifecycle stages already stored by V1. */
data class PlantStageGuidance(
    val stage: String,
    val titleRu: String,
    val titleEn: String,
    val detailRu: String,
    val detailEn: String,
)

object PlantStageGuidanceRules {
    private val guidance = listOf(
        PlantStageGuidance(
            "SEEDLING", "Уход за рассадой", "Seedling care",
            "Проверьте освещение, умеренную влажность субстрата и отсутствие вытягивания. Не подкармливайте слабые всходы без необходимости.",
            "Check light, moderate substrate moisture and signs of legginess. Avoid feeding weak seedlings unless there is a clear need.",
        ),
        PlantStageGuidance(
            "GROWING", "Активный рост", "Active growth",
            "Осмотрите новый прирост, поддерживайте равномерную влажность и удаляйте сорняки. Подкормку сверяйте с рекомендациями для культуры.",
            "Inspect new growth, maintain even moisture and remove competing weeds. Match any feeding to the crop-specific guidance.",
        ),
        PlantStageGuidance(
            "FLOWERING", "Период цветения", "Flowering stage",
            "Проверяйте состояние цветков и стабильность влажности. Избегайте резких изменений ухода и чрезмерного азотного питания.",
            "Check flower condition and consistent moisture. Avoid abrupt care changes and excessive nitrogen feeding.",
        ),
        PlantStageGuidance(
            "FRUITING", "Плодоношение", "Fruiting stage",
            "Поддерживайте равномерную влажность, проверяйте нагрузку плодами и регулярно осматривайте растения на признаки повреждений.",
            "Maintain even moisture, review fruit load and inspect plants regularly for signs of damage.",
        ),
        PlantStageGuidance(
            "HARVEST_READY", "Готовность к сбору", "Harvest readiness",
            "Проверьте зрелость по признакам конкретной культуры, собирайте аккуратно и фиксируйте фактический урожай. Расчётная дата не гарантирует зрелость.",
            "Check maturity using crop-specific signs, harvest carefully and record the actual yield. An estimated date does not guarantee maturity.",
        ),
        PlantStageGuidance(
            "DORMANT", "Период покоя", "Dormant stage",
            "Сократите вмешательство, проверяйте защиту от неблагоприятных условий и не стимулируйте новый рост подкормками без сезонных оснований.",
            "Reduce intervention, check protection from adverse conditions and avoid stimulating new growth with feeding outside the appropriate season.",
        ),
    ).associateBy { it.stage }

    fun forStage(stage: String): PlantStageGuidance? {
        val canonicalStage = stage.trim().uppercase().replace(' ', '_')
        return guidance[canonicalStage]
    }
}
