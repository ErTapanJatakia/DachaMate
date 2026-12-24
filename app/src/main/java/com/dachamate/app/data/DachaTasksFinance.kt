package com.dachamate.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class DachaTask(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val title: String,
    val category: String = "PROPERTY",
    val assignedTo: String = "",
    val assigneeMemberId: String = "",
    val dueEpochDay: Long? = null,
    val priority: String = "NORMAL",
    val completed: Boolean = false,
    val completedEpochDay: Long? = null,
    val notes: String = "",
    val recurrenceIntervalDays: Int = 0,
    val linkedAssetId: String = "",
    val partsCost: Double = 0.0,
    val labourCost: Double = 0.0,
    val maintenanceCurrency: String = "INR",
)

object DachaTaskRules {
    fun isValidEpochDay(epochDay: Long): Boolean =
        runCatching { LocalDate.ofEpochDay(epochDay) }.isSuccess

    val recurrenceIntervalsDays = listOf(0, 7, 14, 30, 60, 90, 180, 365)

    fun normalize(task: DachaTask): DachaTask = task.copy(
        id = task.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = task.gardenId.trim().ifBlank { "garden-default" },
        title = task.title.trim().take(100),
        category = task.category.trim().take(40).ifBlank { "PROPERTY" },
        assignedTo = task.assignedTo.trim().take(60),
        assigneeMemberId = task.assigneeMemberId.trim().take(80),
        dueEpochDay = task.dueEpochDay?.takeIf(::isValidEpochDay),
        priority = task.priority.trim().uppercase().takeIf { it in listOf("LOW", "NORMAL", "HIGH") } ?: "NORMAL",
        completedEpochDay = task.completedEpochDay?.takeIf(::isValidEpochDay),
        notes = task.notes.trim().take(1000),
        recurrenceIntervalDays = task.recurrenceIntervalDays.takeIf { it in recurrenceIntervalsDays } ?: 0,
        linkedAssetId = task.linkedAssetId.trim().take(80),
        partsCost = task.partsCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        labourCost = task.labourCost.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        maintenanceCurrency = task.maintenanceCurrency.trim().uppercase().takeIf { it.matches(Regex("[A-Z]{3}")) } ?: "INR",
    )

    /** Insert or update a task without changing its stable ID or crossing garden boundaries. */
    fun upsert(tasks: List<DachaTask>, value: DachaTask): List<DachaTask> {
        val normalized = normalize(value)
        val existingIndex = tasks.indexOfFirst {
            it.id == normalized.id && it.gardenId.trim() == normalized.gardenId
        }
        return if (existingIndex < 0) tasks + normalized
        else tasks.mapIndexed { index, current -> if (index == existingIndex) normalized else current }
    }

    /** Delete only the matching task in the requested garden. */
    fun remove(tasks: List<DachaTask>, gardenId: String, taskId: String): List<DachaTask> {
        val scope = gardenId.trim()
        val id = taskId.trim()
        if (scope.isBlank() || id.isBlank()) return tasks
        return tasks.filterNot { it.id == id && it.gardenId.trim() == scope }
    }

    fun assignMember(task: DachaTask, memberId: String, members: List<HouseholdMember>): DachaTask {
        val normalized = normalize(task)
        val member = HouseholdMemberRules.activeForGarden(members, normalized.gardenId).firstOrNull { it.id == memberId }
        return if (member == null) normalized.copy(assigneeMemberId = "")
        else normalized.copy(assignedTo = member.name, assigneeMemberId = member.id)
    }

    /**
     * Refresh the display name on existing task assignments after a household profile is edited.
     * Stable member IDs remain authoritative; unrelated gardens and legacy name-only assignments are untouched.
     */
    fun refreshAssigneeNames(
        tasks: List<DachaTask>,
        members: List<HouseholdMember>,
        gardenId: String,
    ): List<DachaTask> {
        val scope = gardenId.trim()
        if (scope.isBlank()) return tasks
        val namesById = members.map(HouseholdMemberRules::normalize)
            .filter { it.gardenId == scope && it.name.isNotBlank() }
            .associate { it.id to it.name }
        if (namesById.isEmpty()) return tasks
        return tasks.map { task ->
            if (task.gardenId.trim() != scope || task.assigneeMemberId.isBlank()) task
            else namesById[task.assigneeMemberId]?.let { name ->
                if (task.assignedTo == name) task else task.copy(assignedTo = name)
            } ?: task
        }
    }

    fun removeProfile(
        members: List<HouseholdMember>,
        tasks: List<DachaTask>,
        gardenId: String,
        memberId: String,
    ): Pair<List<HouseholdMember>, List<DachaTask>> {
        val scope = gardenId.trim()
        val id = memberId.trim()
        if (scope.isBlank() || id.isBlank()) return members to tasks
        val exists = members.any { it.gardenId.trim() == scope && it.id.trim() == id }
        if (!exists) return members to tasks
        val remainingMembers = members.filterNot { it.gardenId.trim() == scope && it.id.trim() == id }
        val detachedTasks = tasks.map { task ->
            if (task.gardenId.trim() == scope && task.assigneeMemberId.trim() == id) {
                task.copy(assigneeMemberId = "")
            } else task
        }
        return remainingMembers to detachedTasks
    }

    fun setCompleted(task: DachaTask, completed: Boolean, todayEpochDay: Long): DachaTask =
        normalize(task.copy(
            completed = completed && isValidEpochDay(todayEpochDay),
            completedEpochDay = if (completed && isValidEpochDay(todayEpochDay)) todayEpochDay else null,
        ))

    fun completedHistory(tasks: List<DachaTask>, gardenId: String, limit: Int = 20): List<DachaTask> =
        if (limit <= 0) emptyList()
        else tasks.asSequence()
            .map(::normalize)
            .filter { it.gardenId.trim() == gardenId.trim() && it.completed }
            .sortedWith(
                compareByDescending<DachaTask> { it.completedEpochDay ?: Long.MIN_VALUE }
                    .thenByDescending { it.dueEpochDay ?: Long.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
            .take(limit.coerceAtMost(100))
            .toList()

    /** Asset-linked service history, isolated by both selected garden and stable asset ID. */
    fun maintenanceHistory(tasks: List<DachaTask>, gardenId: String, assetId: String, limit: Int = 10): List<DachaTask> {
        val garden = gardenId.trim()
        val asset = assetId.trim()
        if (garden.isBlank() || asset.isBlank() || limit <= 0) return emptyList()
        return tasks.asSequence()
            .map(::normalize)
            .filter { it.gardenId == garden && it.linkedAssetId == asset }
            .sortedWith(
                compareByDescending<DachaTask> { it.completedEpochDay ?: it.dueEpochDay ?: Long.MIN_VALUE }
                    .thenBy { it.title.lowercase() },
            )
            .take(limit.coerceAtMost(100))
            .toList()
    }

    fun nextOccurrence(task: DachaTask, todayEpochDay: Long): DachaTask? {
        // Do not silently turn a malformed persisted due date into a new schedule.
        if (task.dueEpochDay != null && !isValidEpochDay(task.dueEpochDay)) return null
        val normalized = normalize(task)
        val interval = normalized.recurrenceIntervalDays
        if (interval <= 0 || !isValidEpochDay(todayEpochDay)) return null
        val nextDue = runCatching {
            Math.addExact(maxOf(normalized.dueEpochDay?.takeIf(::isValidEpochDay) ?: todayEpochDay, todayEpochDay), interval.toLong())
        }.getOrNull()?.takeIf(::isValidEpochDay) ?: return null
        return normalize(normalized.copy(
            id = UUID.randomUUID().toString(),
            dueEpochDay = nextDue,
            completed = false,
            completedEpochDay = null,
        ))
    }

    fun isOverdue(task: DachaTask, todayEpochDay: Long): Boolean =
        isValidEpochDay(todayEpochDay) && !task.completed &&
            task.dueEpochDay?.takeIf(::isValidEpochDay)?.let { it < todayEpochDay } == true

    fun isDueWithin(task: DachaTask, todayEpochDay: Long, days: Long = 7L): Boolean {
        if (!isValidEpochDay(todayEpochDay) || days < 0L || task.completed) return false
        val end = runCatching { Math.addExact(todayEpochDay, days) }.getOrNull()?.takeIf(::isValidEpochDay) ?: return false
        return task.dueEpochDay?.takeIf(::isValidEpochDay)?.let { it in todayEpochDay..end } == true
    }

    fun overdueTasks(tasks: List<DachaTask>, todayEpochDay: Long): List<DachaTask> =
        tasks.filter { isOverdue(it, todayEpochDay) }.sortedBy { it.dueEpochDay }

    fun dueWithinTasks(tasks: List<DachaTask>, todayEpochDay: Long, days: Long = 7L): List<DachaTask> =
        tasks.filter { isDueWithin(it, todayEpochDay, days) }.sortedBy { it.dueEpochDay }

    fun maintenanceStatus(task: DachaTask, todayEpochDay: Long): String {
        if (task.completed) return "COMPLETED"
        val due = task.dueEpochDay?.takeIf(::isValidEpochDay) ?: return "UNSCHEDULED"
        if (!isValidEpochDay(todayEpochDay)) return "UNSCHEDULED"
        return when {
            due < todayEpochDay -> "OVERDUE"
            due == todayEpochDay -> "TODAY"
            due <= runCatching { Math.addExact(todayEpochDay, 7L) }.getOrDefault(Long.MIN_VALUE) -> "UPCOMING"
            else -> "SCHEDULED"
        }
    }

    fun maintenanceTasks(
        tasks: List<DachaTask>,
        gardenId: String,
        todayEpochDay: Long,
        status: String = "ALL",
    ): List<DachaTask> = tasks.asSequence()
        .map(::normalize)
        .filter { it.gardenId == gardenId.trim() && !it.completed }
        .filter { status == "ALL" || maintenanceStatus(it, todayEpochDay) == status }
        .sortedWith(
            compareByDescending<DachaTask> { it.priority == "HIGH" }
                .thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
                .thenBy { it.title.lowercase() },
        )
        .toList()

    fun maintenanceCounts(tasks: List<DachaTask>, gardenId: String, todayEpochDay: Long): Map<String, Int> {
        val open = maintenanceTasks(tasks, gardenId, todayEpochDay)
        return listOf("OVERDUE", "TODAY", "UPCOMING", "SCHEDULED", "UNSCHEDULED").associateWith { status ->
            open.count { maintenanceStatus(it, todayEpochDay) == status }
        }
    }
}

object DachaTaskStore {
    private const val PREFS = "dachamate_tasks"
    private const val KEY = "tasks"
    fun load(context: Context): List<DachaTask> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val due = if (item.optBoolean("dueDatePresent", false)) item.optLong("dueEpochDay", 0L).takeIf(DachaTaskRules::isValidEpochDay)
                        else item.optLong("dueEpochDay", -1L).takeIf { it >= 0L && DachaTaskRules.isValidEpochDay(it) }
                    val completedOn = if (item.optBoolean("completedDatePresent", false)) item.optLong("completedEpochDay", 0L).takeIf(DachaTaskRules::isValidEpochDay)
                        else item.optLong("completedEpochDay", -1L).takeIf { it >= 0L && DachaTaskRules.isValidEpochDay(it) }
                    val task = DachaTask(
                        id = item.optString("id"), gardenId = item.optString("gardenId"),
                        title = item.optString("title"), category = item.optString("category"),
                        assignedTo = item.optString("assignedTo"), assigneeMemberId = item.optString("assigneeMemberId"),
                        dueEpochDay = due,
                        priority = item.optString("priority"), completed = item.optBoolean("completed"),
                        completedEpochDay = completedOn, notes = item.optString("notes"), recurrenceIntervalDays = item.optInt("recurrenceIntervalDays", 0),
                        linkedAssetId = item.optString("linkedAssetId"),
                        partsCost = item.optDouble("partsCost", 0.0), labourCost = item.optDouble("labourCost", 0.0),
                        maintenanceCurrency = item.optString("maintenanceCurrency", "INR"),
                    ).let(DachaTaskRules::normalize)
                    if (task.title.isNotBlank()) add(task)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, tasks: List<DachaTask>) {
        val json = JSONArray()
        tasks.forEach { raw ->
            val task = DachaTaskRules.normalize(raw)
            if (task.title.isNotBlank()) json.put(
                JSONObject().put("id", task.id).put("gardenId", task.gardenId).put("title", task.title)
                    .put("category", task.category).put("assignedTo", task.assignedTo)
                    .put("assigneeMemberId", task.assigneeMemberId)
                    .put("dueEpochDay", task.dueEpochDay ?: -1L).put("dueDatePresent", task.dueEpochDay != null).put("priority", task.priority)
                    .put("completed", task.completed).put("completedEpochDay", task.completedEpochDay ?: -1L)
                    .put("completedDatePresent", task.completedEpochDay != null)
                    .put("notes", task.notes).put("recurrenceIntervalDays", task.recurrenceIntervalDays)
                    .put("linkedAssetId", task.linkedAssetId).put("partsCost", task.partsCost)
                    .put("labourCost", task.labourCost).put("maintenanceCurrency", task.maintenanceCurrency),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
    }
}

data class HouseholdMember(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val name: String,
    val relationship: String = "",
    val notes: String = "",
    val active: Boolean = true,
)

object HouseholdMemberRules {
    fun normalize(member: HouseholdMember): HouseholdMember = member.copy(
        id = member.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = member.gardenId.trim().ifBlank { "garden-default" },
        name = member.name.trim().take(60),
        relationship = member.relationship.trim().take(40),
        notes = member.notes.trim().take(500),
    )

    /** Update a profile without changing its stable ID or touching another garden. */
    fun upsert(members: List<HouseholdMember>, value: HouseholdMember): List<HouseholdMember> {
        val normalized = normalize(value)
        if (normalized.name.isBlank()) return members
        val duplicate = members.any {
            it.gardenId.trim() == normalized.gardenId && it.id != normalized.id &&
                it.name.trim().equals(normalized.name, ignoreCase = true)
        }
        if (duplicate) return members
        val index = members.indexOfFirst {
            it.id == normalized.id && it.gardenId.trim() == normalized.gardenId
        }
        return if (index < 0) members + normalized
        else members.mapIndexed { position, current -> if (position == index) normalized else current }
    }

    fun activeForGarden(members: List<HouseholdMember>, gardenId: String): List<HouseholdMember> =
        members.map(::normalize).filter { it.gardenId == gardenId.trim() && it.active }.sortedBy { it.name.lowercase() }

    /** Summarise a member's linked workload without counting other gardens or name-only legacy assignments. */
    fun workload(
        member: HouseholdMember,
        tasks: List<DachaTask>,
        todayEpochDay: Long,
    ): HouseholdMemberWorkload {
        val profile = normalize(member)
        if (profile.id.isBlank() || profile.gardenId.isBlank() || !DachaTaskRules.isValidEpochDay(todayEpochDay)) {
            return HouseholdMemberWorkload()
        }
        val assigned = tasks.asSequence().map(DachaTaskRules::normalize).filter {
            it.gardenId == profile.gardenId && it.assigneeMemberId == profile.id
        }.toList()
        val open = assigned.filterNot { it.completed }
        return HouseholdMemberWorkload(
            open = open.size,
            overdue = open.count { DachaTaskRules.isOverdue(it, todayEpochDay) },
            dueToday = open.count { it.dueEpochDay == todayEpochDay },
            completed = assigned.count { it.completed },
        )
    }

    /** Count only genuinely unassigned open tasks; preserve legacy name-only assignments. */
    fun unassignedOpenTaskCount(tasks: List<DachaTask>, gardenId: String): Int {
        val scope = gardenId.trim()
        if (scope.isBlank()) return 0
        return tasks.asSequence().map(DachaTaskRules::normalize).count {
            it.gardenId == scope && !it.completed && it.assigneeMemberId.isBlank() && it.assignedTo.isBlank()
        }
    }
}

data class HouseholdMemberWorkload(
    val open: Int = 0,
    val overdue: Int = 0,
    val dueToday: Int = 0,
    val completed: Int = 0,
)

object HouseholdMemberStore {
    const val PREFERENCES_NAME = "dachamate_household_profiles"
    private const val KEY = "members"

    fun load(context: Context): List<HouseholdMember> {
        val raw = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val member = HouseholdMember(
                        id = item.optString("id"), gardenId = item.optString("gardenId"),
                        name = item.optString("name"), relationship = item.optString("relationship"),
                        notes = item.optString("notes"), active = item.optBoolean("active", true),
                    ).let(HouseholdMemberRules::normalize)
                    if (member.name.isNotBlank()) add(member)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, members: List<HouseholdMember>) {
        val json = JSONArray()
        members.map(HouseholdMemberRules::normalize).filter { it.name.isNotBlank() }.forEach { member ->
            json.put(JSONObject().put("id", member.id).put("gardenId", member.gardenId)
                .put("name", member.name).put("relationship", member.relationship)
                .put("notes", member.notes).put("active", member.active))
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE).edit().putString(KEY, json.toString()).apply()
    }
}

data class GardenExpense(
    val id: String = UUID.randomUUID().toString(),
    val gardenId: String,
    val description: String,
    val category: String = "SUPPLIES",
    val amount: Double,
    val currency: String = "INR",
    val spentEpochDay: Long = LocalDate.now().toEpochDay(),
    val notes: String = "",
    val cropName: String = "",
    val purchaseId: String = "",
)

data class GardenBudget(
    val gardenId: String,
    val year: Int,
    val amount: Double,
    val currency: String = "INR",
)

object GardenExpenseRules {
    fun normalize(expense: GardenExpense): GardenExpense = expense.copy(
        id = expense.id.ifBlank { UUID.randomUUID().toString() },
        gardenId = expense.gardenId.ifBlank { "garden-default" },
        description = expense.description.trim().take(100),
        category = expense.category.trim().take(40).ifBlank { "SUPPLIES" },
        amount = expense.amount.takeIf { it.isFinite() && it >= 0.0 }?.coerceAtMost(1_000_000_000.0) ?: 0.0,
        currency = expense.currency.trim().take(3).uppercase().ifBlank { "INR" },
        spentEpochDay = expense.spentEpochDay.takeIf { runCatching { LocalDate.ofEpochDay(it) }.isSuccess } ?: LocalDate.now().toEpochDay(),
        notes = expense.notes.trim().take(1000),
        cropName = expense.cropName.trim().take(80),
        purchaseId = expense.purchaseId.trim().take(80),
    )

    fun total(expenses: List<GardenExpense>): Double =
        expenses.map(GardenExpenseRules::normalize).sumOf { it.amount }
}

object GardenFinanceStore {
    private const val PREFS = "dachamate_finance"
    private const val EXPENSES_KEY = "expenses"
    private const val BUDGETS_KEY = "budgets"

    fun loadExpenses(context: Context): List<GardenExpense> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(EXPENSES_KEY, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    val expense = GardenExpense(
                        id = item.optString("id"), gardenId = item.optString("gardenId"),
                        description = item.optString("description"), category = item.optString("category"),
                        amount = item.optDouble("amount", 0.0), currency = item.optString("currency", "INR"),
                        spentEpochDay = item.optLong("spentEpochDay", LocalDate.now().toEpochDay()),
                        notes = item.optString("notes"), cropName = item.optString("cropName"),
                        purchaseId = item.optString("purchaseId"),
                    ).let(GardenExpenseRules::normalize)
                    if (expense.description.isNotBlank() && expense.amount > 0.0) add(expense)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveExpenses(context: Context, expenses: List<GardenExpense>) {
        val json = JSONArray()
        expenses.forEach { raw ->
            val expense = GardenExpenseRules.normalize(raw)
            if (expense.description.isNotBlank() && expense.amount > 0.0) json.put(
                JSONObject().put("id", expense.id).put("gardenId", expense.gardenId)
                    .put("description", expense.description).put("category", expense.category)
                    .put("amount", expense.amount).put("currency", expense.currency)
                    .put("spentEpochDay", expense.spentEpochDay).put("notes", expense.notes)
                    .put("cropName", expense.cropName).put("purchaseId", expense.purchaseId),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(EXPENSES_KEY, json.toString()).apply()
    }

    fun loadBudget(context: Context, gardenId: String, year: Int): GardenBudget? {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(BUDGETS_KEY, null) ?: return null
        return runCatching {
            val json = JSONArray(raw)
            (0 until json.length()).map { json.getJSONObject(it) }
                .firstOrNull { it.optString("gardenId") == gardenId && it.optInt("year") == year }
                ?.let { GardenBudget(gardenId, year, it.optDouble("amount", 0.0), it.optString("currency", "INR")) }
        }.getOrNull()
    }

    fun saveBudget(context: Context, budget: GardenBudget) {
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = runCatching { JSONArray(preferences.getString(BUDGETS_KEY, "[]")) }.getOrDefault(JSONArray())
        val updated = JSONArray()
        for (index in 0 until existing.length()) {
            val item = existing.getJSONObject(index)
            if (item.optString("gardenId") != budget.gardenId || item.optInt("year") != budget.year) updated.put(item)
        }
        updated.put(JSONObject().put("gardenId", budget.gardenId).put("year", budget.year).put("amount", budget.amount).put("currency", budget.currency))
        preferences.edit().putString(BUDGETS_KEY, updated.toString()).apply()
    }
}
