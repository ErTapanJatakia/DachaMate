package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate

data class SeasonalTask(
    val id: String,
    val season: String,
    val category: String,
    val titleRu: String,
    val titleEn: String,
    val detailRu: String,
    val detailEn: String,
)

object SeasonalChecklistBase {
    private val items = listOf(
        SeasonalTask("spring-soil", "SPRING", "GARDEN", "Подготовить почву", "Prepare the soil", "Разрыхлите грядки и внесите зрелый компост по потребности.", "Loosen beds and add mature compost where needed."),
        SeasonalTask("spring-seeds", "SPRING", "GARDEN", "Проверить семена", "Check seed stock", "Проверьте сроки годности и спланируйте посевы.", "Check expiry dates and plan sowings."),
        SeasonalTask("spring-tools", "SPRING", "PROPERTY", "Проверить инструменты", "Inspect tools", "Очистите, заточите и проверьте садовый инвентарь.", "Clean, sharpen and inspect garden tools."),
        SeasonalTask("spring-safety", "SPRING", "PROPERTY", "Проверить средства безопасности", "Inspect safety equipment", "Проверьте аптечку, огнетушитель и наружное освещение.", "Check the first-aid kit, fire extinguisher and outdoor lighting."),
        SeasonalTask("spring-machinery", "SPRING", "PROPERTY", "Подготовить садовую технику", "Service garden machinery", "Осмотрите косилку и другую технику перед началом сезона.", "Inspect the mower and other machinery before the season starts."),
        SeasonalTask("spring-irrigation", "SPRING", "PROPERTY", "Проверить полив", "Inspect irrigation", "Проверьте шланги, соединения, бочки и краны на протечки.", "Check hoses, fittings, water butts and taps for leaks."),
        SeasonalTask("spring-pruning", "SPRING", "GARDEN", "Осмотреть деревья и кустарники", "Inspect trees and shrubs", "Удалите сломанные ветви и проверьте состояние многолетников.", "Remove broken branches and inspect perennial plants."),
        SeasonalTask("summer-water", "SUMMER", "GARDEN", "Проверить режим полива", "Review watering routine", "Поливайте глубоко по необходимости и проверяйте влажность почвы.", "Water deeply when needed and check soil moisture."),
        SeasonalTask("summer-weed", "SUMMER", "GARDEN", "Удалить сорняки", "Remove weeds", "Регулярно пропалывайте и мульчируйте открытые участки.", "Weed regularly and mulch exposed soil."),
        SeasonalTask("summer-pests", "SUMMER", "GARDEN", "Осмотреть растения на вредителей", "Inspect for pests", "Проверяйте нижнюю сторону листьев и молодые побеги.", "Inspect leaf undersides and young shoots."),
        SeasonalTask("summer-harvest", "SUMMER", "GARDEN", "Собирать урожай регулярно", "Harvest regularly", "Записывайте количество и состояние собранных плодов.", "Record harvested quantities and produce condition."),
        SeasonalTask("summer-property", "SUMMER", "PROPERTY", "Проверить строения и ограждения", "Inspect structures and fencing", "Проверьте крепления, калитки, дорожки и места хранения.", "Check fixings, gates, paths and storage areas."),
        SeasonalTask("autumn-harvest", "AUTUMN", "GARDEN", "Завершить сбор урожая", "Complete the harvest", "Соберите зрелые плоды и отметьте оставшиеся культуры.", "Harvest mature produce and note remaining crops."),
        SeasonalTask("autumn-clean", "AUTUMN", "GARDEN", "Убрать растительные остатки", "Clear plant debris", "Удалите больные остатки; здоровые материалы компостируйте.", "Remove diseased debris; compost healthy material."),
        SeasonalTask("autumn-soil", "AUTUMN", "GARDEN", "Подготовить грядки к зиме", "Prepare beds for winter", "Добавьте мульчу или компост в соответствии с состоянием почвы.", "Add mulch or compost according to soil condition."),
        SeasonalTask("autumn-water", "AUTUMN", "PROPERTY", "Слить воду из уязвимых линий", "Drain vulnerable water lines", "Подготовьте шланги и наружные линии к заморозкам.", "Prepare hoses and exposed lines for freezing weather."),
        SeasonalTask("autumn-storage", "AUTUMN", "PROPERTY", "Подготовить хранилище", "Prepare storage", "Очистите и просушите инструменты, контейнеры и место хранения урожая.", "Clean and dry tools, containers and produce storage."),
        SeasonalTask("autumn-equipment", "AUTUMN", "PROPERTY", "Обслужить садовую технику", "Service garden machinery", "Очистите технику, проверьте расходные материалы и уберите её на хранение.", "Clean machinery, check consumables and prepare it for storage."),
        SeasonalTask("autumn-safety", "AUTUMN", "PROPERTY", "Подготовить дом к отсутствию", "Secure the property for winter", "Проверьте замки, окна, датчики дыма и доступные электрические соединения.", "Check locks, windows, smoke alarms and accessible electrical connections."),
        SeasonalTask("winter-plan", "WINTER", "GARDEN", "Спланировать следующий сезон", "Plan the next season", "Просмотрите записи и составьте план севооборота.", "Review records and prepare a crop rotation plan."),
        SeasonalTask("winter-seeds", "WINTER", "GARDEN", "Составить список семян", "Prepare a seed list", "Определите, какие сорта нужно докупить или заменить.", "Decide which varieties need replenishing or replacing."),
        SeasonalTask("winter-inspect", "WINTER", "PROPERTY", "Проверить крышу и водостоки", "Inspect roof and gutters", "Осмотрите доступные участки после сильного ветра и снегопада.", "Inspect accessible areas after strong winds or snowfall."),
        SeasonalTask("winter-tools", "WINTER", "PROPERTY", "Обслужить инвентарь", "Service equipment", "Очистите, высушите и уберите инструменты на хранение.", "Clean, dry and store tools properly."),
        SeasonalTask("winter-notes", "WINTER", "GARDEN", "Подвести итоги сезона", "Review the season", "Запишите удачные сорта, проблемы и идеи на следующий год.", "Record successful varieties, problems and ideas for next year."),
    )

    val seasons = listOf("SPRING", "SUMMER", "AUTUMN", "WINTER")

    fun tasks(season: String): List<SeasonalTask> = items.filter { it.season == season }

    fun currentSeason(date: LocalDate = LocalDate.now()): String = when (date.monthValue) {
        in 3..5 -> "SPRING"
        in 6..8 -> "SUMMER"
        in 9..11 -> "AUTUMN"
        else -> "WINTER"
    }
}

object SeasonalChecklistStore {
    private const val PREFS_NAME = "dachamate_seasonal_checklists"
    private fun safeGardenId(gardenId: String) = gardenId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
    internal fun key(gardenId: String, year: Int) = "completed_${safeGardenId(gardenId)}_$year"
    private fun legacyKey(gardenId: String) = "completed_${safeGardenId(gardenId)}"

    fun loadCompleted(context: Context, gardenId: String, year: Int = LocalDate.now().year): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var raw = prefs.getString(key(gardenId, year), null)
        if (raw == null && year == LocalDate.now().year) {
            raw = prefs.getString(legacyKey(gardenId), null)
            if (raw != null) prefs.edit().putString(key(gardenId, year), raw).remove(legacyKey(gardenId)).apply()
        }
        raw ?: return emptySet()
        return runCatching {
            val json = JSONArray(raw)
            buildSet { for (index in 0 until json.length()) add(json.optString(index)) }
        }.getOrDefault(emptySet())
    }

    fun setCompleted(context: Context, gardenId: String, taskId: String, completed: Boolean, year: Int = LocalDate.now().year): Set<String> {
        val updated = loadCompleted(context, gardenId, year).toMutableSet().apply {
            if (completed) add(taskId) else remove(taskId)
        }
        val json = JSONArray()
        updated.sorted().forEach(json::put)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(key(gardenId, year), json.toString()).apply()
        return updated
    }
}
