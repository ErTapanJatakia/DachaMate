package com.dachamate.app.data

/** A conservative assessment of a requested plant lifecycle transition. */
data class PlantLifecycleTransitionAssessment(
    val allowed: Boolean,
    val fromStage: String?,
    val toStage: String?,
    val reasonEn: String,
    val reasonRu: String,
)

/**
 * Validates ordinary lifecycle progression without changing stored stage identifiers.
 * Dormancy may be entered from any active stage; waking from dormancy resumes at seedling
 * or active growth. Harvest-ready plants may return to fruiting for repeat picking.
 */
object PlantLifecycleProgressionRules {
    private val forwardTransitions = mapOf(
        "SEEDLING" to setOf("GROWING"),
        "GROWING" to setOf("FLOWERING"),
        "FLOWERING" to setOf("FRUITING"),
        "FRUITING" to setOf("HARVEST_READY"),
        "HARVEST_READY" to setOf("FRUITING"),
        "DORMANT" to setOf("SEEDLING", "GROWING"),
    )

    private fun canonical(value: String): String? =
        value.trim().uppercase().replace(' ', '_').takeIf { it in GardenPlantLifecycle.stages }

    fun assess(currentStage: String, requestedStage: String): PlantLifecycleTransitionAssessment {
        val from = canonical(currentStage)
        val to = canonical(requestedStage)
        if (from == null || to == null) {
            return PlantLifecycleTransitionAssessment(
                false, from, to,
                "Choose a recognised lifecycle stage.",
                "Выберите известную стадию жизненного цикла.",
            )
        }
        if (from == to) {
            return PlantLifecycleTransitionAssessment(
                false, from, to,
                "The plant is already recorded at this stage.",
                "Эта стадия уже указана для растения.",
            )
        }

        val allowed = to == "DORMANT" && from != "DORMANT" ||
            to in forwardTransitions.getValue(from)
        if (allowed) {
            return PlantLifecycleTransitionAssessment(
                true, from, to,
                "This transition follows the supported lifecycle sequence.",
                "Этот переход соответствует поддерживаемой последовательности стадий.",
            )
        }
        return PlantLifecycleTransitionAssessment(
            false, from, to,
            "Review the current stage before skipping ahead in the lifecycle.",
            "Проверьте текущую стадию, прежде чем пропускать этапы жизненного цикла.",
        )
    }

    fun nextStages(currentStage: String): List<String> {
        val stage = canonical(currentStage) ?: return emptyList()
        return (forwardTransitions.getValue(stage) +
            if (stage == "DORMANT") emptySet() else setOf("DORMANT"))
            .sortedBy { GardenPlantLifecycle.stages.indexOf(it) }
    }
}
