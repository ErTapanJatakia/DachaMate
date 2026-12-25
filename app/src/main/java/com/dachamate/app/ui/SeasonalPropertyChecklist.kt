package com.dachamate.app.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.ui.theme.LocalDachaMateColors
import org.json.JSONArray

internal data class SeasonalPropertyCheck(
    val id: String,
    val season: String,
    val category: String,
    val titleEn: String,
    val titleRu: String,
    val detailEn: String,
    val detailRu: String,
)

internal object SeasonalPropertyChecklist {
    val seasons = listOf("SPRING", "SUMMER", "AUTUMN", "WINTER")

    val checks = listOf(
        SeasonalPropertyCheck("spring_roof_gutters", "SPRING", "STRUCTURES", "Inspect roof, gutters and downpipes", "Осмотреть крышу, желоба и водостоки", "Look for winter damage, leaks, loose fittings and blocked drainage.", "Проверьте повреждения после зимы, протечки, крепления и засоры."),
        SeasonalPropertyCheck("spring_water_system", "SPRING", "UTILITIES", "Restart and inspect water systems", "Запустить и проверить водоснабжение", "Check pipes, taps, pumps, tanks and visible leaks before regular use.", "Проверьте трубы, краны, насосы, баки и возможные протечки перед использованием."),
        SeasonalPropertyCheck("spring_electrical", "SPRING", "SAFETY", "Inspect visible electrical fittings", "Проверить видимые электрические элементы", "Look for damaged covers, exposed wiring or moisture; use a qualified electrician for repairs.", "Проверьте корпуса, оголённые провода и следы влаги; ремонт поручайте электрику."),
        SeasonalPropertyCheck("spring_fire", "SPRING", "SAFETY", "Review fire safety equipment", "Проверить противопожарное оснащение", "Check extinguisher condition, smoke alarms and clear access to exits.", "Проверьте огнетушители, дымовые извещатели и свободный доступ к выходам."),
        SeasonalPropertyCheck("spring_machinery", "SPRING", "EQUIPMENT", "Service seasonal machinery", "Обслужить сезонную технику", "Inspect guards, cables, fluids, tyres and manufacturer service intervals before use.", "Перед работой проверьте защитные кожухи, кабели, жидкости, шины и регламент обслуживания."),
        SeasonalPropertyCheck("spring_paths", "SPRING", "STRUCTURES", "Check paths, steps and outdoor lighting", "Проверить дорожки, ступени и освещение", "Remove trip hazards and identify unstable surfaces or damaged lights.", "Уберите препятствия и отметьте нестабильные поверхности и неисправные светильники."),
        SeasonalPropertyCheck("summer_shade", "SUMMER", "STRUCTURES", "Check shade, awnings and outdoor fixtures", "Проверить навесы, тенты и уличные конструкции", "Secure fittings and inspect for wear before periods of heat or storms.", "Закрепите элементы и проверьте износ перед жарой и грозами."),
        SeasonalPropertyCheck("summer_water_leaks", "SUMMER", "UTILITIES", "Check irrigation and water storage for leaks", "Проверить полив и ёмкости на протечки", "Inspect hoses, connections, pumps and tank levels.", "Осмотрите шланги, соединения, насосы и уровень воды в ёмкостях."),
        SeasonalPropertyCheck("summer_ventilation", "SUMMER", "SAFETY", "Review ventilation and heat precautions", "Проверить вентиляцию и меры защиты от жары", "Keep occupied spaces ventilated and review safe handling of fuels and chemicals.", "Обеспечьте вентиляцию помещений и безопасное хранение топлива и химикатов."),
        SeasonalPropertyCheck("summer_machinery", "SUMMER", "EQUIPMENT", "Inspect frequently used tools and machinery", "Осмотреть часто используемый инструмент и технику", "Check guards, handles, blades, cables and abnormal vibration before use.", "Перед работой проверьте защиту, рукоятки, лезвия, кабели и вибрацию."),
        SeasonalPropertyCheck("summer_fire_clearance", "SUMMER", "SAFETY", "Keep access routes and fire breaks clear", "Освободить проходы и противопожарные полосы", "Keep exits, access for responders and designated clear zones unobstructed.", "Не загромождайте выходы, подъезды для служб и обозначенные свободные зоны."),
        SeasonalPropertyCheck("autumn_roof", "AUTUMN", "STRUCTURES", "Clear leaves from gutters and drains", "Очистить желоба и водостоки от листьев", "Clear drainage paths safely from ground level where possible.", "По возможности безопасно очистите водостоки с земли."),
        SeasonalPropertyCheck("autumn_water_drain", "AUTUMN", "UTILITIES", "Prepare exposed water lines for freezing weather", "Подготовить наружные водопроводы к морозам", "Drain or protect exposed lines and follow equipment instructions.", "Слейте воду или защитите открытые трубы согласно инструкциям оборудования."),
        SeasonalPropertyCheck("autumn_heating", "AUTUMN", "SAFETY", "Check heating and chimney arrangements", "Проверить отопление и дымоходы", "Arrange qualified inspection where required; keep combustibles away from heat sources.", "При необходимости организуйте профессиональную проверку; уберите горючие материалы от источников тепла."),
        SeasonalPropertyCheck("autumn_machinery_store", "AUTUMN", "EQUIPMENT", "Clean and store seasonal machinery", "Очистить и убрать сезонную технику", "Clean, dry and store equipment as directed by its manufacturer.", "Очистите, высушите и храните технику по инструкции производителя."),
        SeasonalPropertyCheck("autumn_openings", "AUTUMN", "STRUCTURES", "Inspect doors, windows and weather seals", "Проверить двери, окна и уплотнители", "Repair obvious drafts and secure openings before severe weather.", "Устраните заметные щели и закрепите створки до ухудшения погоды."),
        SeasonalPropertyCheck("winter_access", "WINTER", "SAFETY", "Prepare safe access and snow-clearing equipment", "Подготовить безопасные проходы и инвентарь для снега", "Check paths, lighting, shovels and suitable traction materials.", "Проверьте дорожки, освещение, лопаты и подходящие противоскользящие материалы."),
        SeasonalPropertyCheck("winter_heating", "WINTER", "SAFETY", "Review safe heating and carbon-monoxide precautions", "Проверить безопасное отопление и защиту от угарного газа", "Keep vents clear, test alarms and follow appliance instructions.", "Не закрывайте вентиляцию, проверьте сигнализаторы и соблюдайте инструкции приборов."),
        SeasonalPropertyCheck("winter_roof_load", "WINTER", "STRUCTURES", "Monitor roof and outbuilding condition", "Следить за состоянием крыши и построек", "Watch for visible damage or unusual sagging; do not climb onto icy roofs.", "Следите за повреждениями и необычным прогибом; не выходите на обледенелую крышу."),
        SeasonalPropertyCheck("winter_pipe_check", "WINTER", "UTILITIES", "Check vulnerable pipes and water systems", "Проверить уязвимые трубы и водоснабжение", "Check accessible areas for freezing signs or leaks and maintain suitable protection.", "Проверяйте доступные участки на признаки замерзания и протечек, поддерживайте защиту."),
        SeasonalPropertyCheck("winter_emergency", "WINTER", "SAFETY", "Review emergency contacts and essential supplies", "Проверить экстренные контакты и необходимые запасы", "Keep contact details, basic lighting and essential supplies accessible.", "Держите под рукой контакты, базовое освещение и необходимые запасы."),
    )

    fun forSeason(season: String): List<SeasonalPropertyCheck> =
        checks.filter { it.season == season }

    fun completedCount(season: String, completedIds: Set<String>): Int =
        forSeason(season).count { it.id in completedIds }

    fun completionPercent(season: String, completedIds: Set<String>): Int {
        val total = forSeason(season).size
        return if (total == 0) 0 else completedCount(season, completedIds) * 100 / total
    }

    fun categoryProgress(season: String, completedIds: Set<String>): Map<String, Pair<Int, Int>> =
        forSeason(season).groupBy { it.category }.mapValues { (_, checks) ->
            checks.count { it.id in completedIds } to checks.size
        }

    fun remainingSafetyChecks(season: String, completedIds: Set<String>): Int =
        forSeason(season).count { it.category == "SAFETY" && it.id !in completedIds }

    fun remainingChecks(season: String, completedIds: Set<String>): Int =
        forSeason(season).count { it.id !in completedIds }

    fun isReadyForCloseOut(season: String, completedIds: Set<String>): Boolean {
        val checks = forSeason(season)
        return checks.isNotEmpty() && checks.all { it.id in completedIds }
    }
}

internal object SeasonalPropertyChecklistStore {
    private const val PREFS = "dachamate_seasonal_property_checklist"
    private fun key(gardenId: String, year: Int, season: String) = "${gardenId}_${year}_${season}"

    fun load(context: Context, gardenId: String, year: Int, season: String): Set<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(gardenId, year, season), "[]") ?: "[]"
        return runCatching {
            val json = JSONArray(raw)
            buildSet { for (index in 0 until json.length()) add(json.getString(index)) }
        }.getOrDefault(emptySet())
            .intersect(SeasonalPropertyChecklist.forSeason(season).map { it.id }.toSet())
    }

    fun setCompleted(context: Context, gardenId: String, year: Int, season: String, checkId: String, checked: Boolean): Set<String> {
        val validIds = SeasonalPropertyChecklist.forSeason(season).map { it.id }.toSet()
        if (checkId !in validIds) return load(context, gardenId, year, season)
        val updated = load(context, gardenId, year, season).toMutableSet().apply {
            if (checked) add(checkId) else remove(checkId)
        }
        val json = JSONArray().apply { updated.sorted().forEach(::put) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(key(gardenId, year, season), json.toString()).apply()
        return updated
    }
}

@Composable
internal fun SeasonalPropertyChecklistCard(
    context: Context,
    gardenId: String,
    year: Int,
    season: String,
    languageTag: String,
) {
    val semantic = LocalDachaMateColors.current
    val english = languageTag == "en-IN"
    var completed by remember(gardenId, year, season) {
        mutableStateOf(SeasonalPropertyChecklistStore.load(context, gardenId, year, season))
    }
    val tasks = SeasonalPropertyChecklist.forSeason(season)
    val done = SeasonalPropertyChecklist.completedCount(season, completed)
    val percent = SeasonalPropertyChecklist.completionPercent(season, completed)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (english) "Seasonal property readiness" else "Сезонная подготовка участка",
                modifier = Modifier.semantics { heading() },
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                if (english) "$done of ${tasks.size} checks complete · $percent%"
                else "Выполнено проверок: $done из ${tasks.size} · $percent%",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            LinearProgressIndicator(
                progress = { if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
            )
            val remainingChecks = SeasonalPropertyChecklist.remainingChecks(season, completed)
            Text(
                if (SeasonalPropertyChecklist.isReadyForCloseOut(season, completed)) {
                    if (english) "All listed checks are complete. Seasonal checklist ready for close-out."
                    else "Все пункты списка выполнены. Сезонный контрольный список готов к завершению."
                } else {
                    if (english) "$remainingChecks checks remain before checklist close-out."
                    else "До завершения контрольного списка осталось пунктов: $remainingChecks."
                },
                color = if (SeasonalPropertyChecklist.isReadyForCloseOut(season, completed)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
            val remainingSafety = SeasonalPropertyChecklist.remainingSafetyChecks(season, completed)
            if (remainingSafety > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantic.softHighlightSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (english) "⚠ $remainingSafety safety checks still need review before seasonal close-out."
                        else "⚠ Перед завершением сезона осталось проверить пунктов безопасности: $remainingSafety.",
                        color = semantic.warning,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
            val categoryProgress = SeasonalPropertyChecklist.categoryProgress(season, completed)
            val categories = listOf("SAFETY", "STRUCTURES", "UTILITIES", "EQUIPMENT")
            categories.forEach { category ->
                val categoryTasks = tasks.filter { it.category == category }
                if (categoryTasks.isNotEmpty()) {
                    val progress = categoryProgress[category] ?: (0 to categoryTasks.size)
                    Text(
                        (when (category) {
                            "SAFETY" -> if (english) "Safety" else "Безопасность"
                            "STRUCTURES" -> if (english) "Buildings and structures" else "Здания и сооружения"
                            "UTILITIES" -> if (english) "Utilities" else "Коммуникации"
                            else -> if (english) "Machinery and equipment" else "Техника и оборудование"
                        }) + " · ${progress.first}/${progress.second}",
                        modifier = Modifier.semantics { heading() },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    categoryTasks.forEach { check ->
                        val isCompleted = check.id in completed
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .toggleable(
                                        value = isCompleted,
                                        role = Role.Checkbox,
                                        onValueChange = { checked ->
                                            completed = SeasonalPropertyChecklistStore.setCompleted(context, gardenId, year, season, check.id, checked)
                                        },
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Checkbox(
                                    checked = isCompleted,
                                    onCheckedChange = null,
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        if (english) check.titleEn else check.titleRu,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        if (english) check.detailEn else check.detailRu,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
