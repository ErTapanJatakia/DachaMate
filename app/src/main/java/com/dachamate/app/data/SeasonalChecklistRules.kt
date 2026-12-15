package com.dachamate.app.data

/**
 * Derived, read-only progress for one season. Completion remains stored by
 * [SeasonalChecklistStore]; this model never writes or migrates user data.
 */
data class SeasonalChecklistProgress(
    val season: String,
    val totalTasks: Int,
    val completedTasks: Int,
    val outstandingTasks: Int,
    val completionPercent: Int,
    val completedByCategory: Map<String, Int>,
    val outstandingByCategory: Map<String, Int>,
    val nextOutstandingTask: SeasonalTask?,
) {
    val isComplete: Boolean get() = totalTasks > 0 && outstandingTasks == 0
}

/**
 * Pure rules for annual and seasonal readiness summaries.
 *
 * Only task IDs belonging to the supplied checklist are counted. Unknown or
 * stale IDs in persisted completion data are ignored, and tasks from another
 * season are never included in a season's progress.
 */
object SeasonalChecklistRules {
    fun progress(
        season: String,
        tasks: List<SeasonalTask>,
        completedTaskIds: Set<String>,
    ): SeasonalChecklistProgress {
        val scopedTasks = tasks
            .asSequence()
            .filter { it.season == season }
            .distinctBy { it.id }
            .toList()
        val completed = scopedTasks.filter { it.id in completedTaskIds }
        val outstanding = scopedTasks.filterNot { it.id in completedTaskIds }

        fun categoryCounts(items: List<SeasonalTask>): Map<String, Int> =
            items.groupingBy { it.category }.eachCount().toSortedMap()

        val total = scopedTasks.size
        return SeasonalChecklistProgress(
            season = season,
            totalTasks = total,
            completedTasks = completed.size,
            outstandingTasks = outstanding.size,
            completionPercent = if (total == 0) 0 else (completed.size * 100) / total,
            completedByCategory = categoryCounts(completed),
            outstandingByCategory = categoryCounts(outstanding),
            nextOutstandingTask = outstanding.firstOrNull(),
        )
    }

    fun annualProgress(
        tasks: List<SeasonalTask>,
        completedTaskIds: Set<String>,
    ): List<SeasonalChecklistProgress> =
        SeasonalChecklistBase.seasons.map { season ->
            progress(season, tasks, completedTaskIds)
        }

    fun outstandingTasks(
        tasks: List<SeasonalTask>,
        completedTaskIds: Set<String>,
        season: String? = null,
    ): List<SeasonalTask> =
        tasks.asSequence()
            .filter { season == null || it.season == season }
            .distinctBy { it.id }
            .filterNot { it.id in completedTaskIds }
            .toList()

    fun annualCompletionPercent(progress: List<SeasonalChecklistProgress>): Int {
        val total = progress.sumOf { it.totalTasks }
        if (total == 0) return 0
        val completed = progress.sumOf { it.completedTasks }
        return (completed * 100) / total
    }
}
