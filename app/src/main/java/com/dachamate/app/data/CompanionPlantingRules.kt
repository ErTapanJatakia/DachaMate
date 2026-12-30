package com.dachamate.app.data

/**
 * Curated companion-planting links derived from the bundled offline crop guides.
 * A link means the crop is listed as a useful neighbour in this guide; it is not
 * a guarantee of improved yield or a substitute for spacing and rotation.
 */
enum class CompanionRelationship { BENEFICIAL, CAUTION, NO_CURATED_RELATIONSHIP }

object CompanionPlantingRules {
    private val companionPairs = setOf(
        "tomato" to "basil", "tomato" to "carrot", "tomato" to "lettuce",
        "cucumber" to "dill", "cucumber" to "beans", "cucumber" to "lettuce",
        "carrot" to "onion", "carrot" to "radish", "carrot" to "lettuce",
        "potato" to "beans", "potato" to "cabbage", "potato" to "corn",
        "lettuce" to "radish", "lettuce" to "strawberry",
        "strawberry" to "spinach", "strawberry" to "onion",
        "basil" to "pepper", "eggplant" to "beans",
        "zucchini" to "corn", "zucchini" to "beans",
        "pumpkin" to "corn", "pumpkin" to "beans",
        "garlic" to "carrot", "garlic" to "strawberry",
        "peas" to "carrot", "peas" to "radish",
        "spinach" to "radish", "parsley" to "tomato",
        "leek" to "carrot", "leek" to "celery",
        "broccoli" to "celery", "broccoli" to "onion",
        "cauliflower" to "celery", "turnip" to "peas",
        "parsnip" to "peas", "celery" to "onion",
        "raspberry" to "garlic", "blackcurrant" to "strawberry",
        // Complete the bundled 42-crop guide coverage using its own neighbour notes.
        "beetroot" to "onion", "beetroot" to "lettuce", "beetroot" to "cabbage",
        "blackberry" to "garlic",
        "blueberry" to "strawberry",
        "gooseberry" to "onion",
        "redcurrant" to "onion",
        "sea-buckthorn" to "lettuce",
        "rhubarb" to "beans",
        "asparagus" to "parsley",
        "kale" to "onion",
        "arugula" to "lettuce",
        "chard" to "beans",
        "watermelon" to "corn",
        "melon" to "corn",
    )

    // These are advisory cautions already supported by the bundled crop notes:
    // shared botanical family, rotation pressure, or explicit separation guidance.
    private val cautionPairs = setOf(
        "tomato" to "potato", "tomato" to "eggplant", "tomato" to "pepper",
        "onion" to "beans", "onion" to "peas",
        "cabbage" to "broccoli", "cabbage" to "cauliflower",
        "broccoli" to "cauliflower", "broccoli" to "turnip",
        "carrot" to "parsley", "carrot" to "parsnip",
        "garlic" to "onion", "leek" to "garlic",
        "blackberry" to "raspberry", "redcurrant" to "blackcurrant",
        "kale" to "cabbage", "kale" to "broccoli", "arugula" to "cabbage",
        "watermelon" to "melon",
    )

    private fun normalizedKnownCropId(cropId: String): String? {
        val normalized = PlantingCalendarPlanner.normalizeCropId(cropId)
        return normalized.takeIf { PlantKnowledgeBase.find(it) != null }
    }

    private fun linkedIds(pairs: Set<Pair<String, String>>, cropId: String): List<String> =
        pairs.flatMap { (first, second) ->
            when (cropId) {
                first -> listOf(second)
                second -> listOf(first)
                else -> emptyList()
            }
        }.distinct().sorted()

    private fun displayNames(ids: List<String>, languageTag: String): List<String> =
        ids.mapNotNull { id ->
            PlantKnowledgeBase.find(id)?.let { guide ->
                if (languageTag == "en-IN") guide.nameEn else guide.nameRu
            }
        }

    /** Returns a symmetric, explicit relationship without treating missing data as incompatibility. */
    fun relationshipBetween(firstCropId: String, secondCropId: String): CompanionRelationship {
        val first = normalizedKnownCropId(firstCropId)
        val second = normalizedKnownCropId(secondCropId)
        if (first == null || second == null || first == second) {
            return CompanionRelationship.NO_CURATED_RELATIONSHIP
        }
        val pair = first to second
        val reverse = second to first
        return when {
            pair in cautionPairs || reverse in cautionPairs -> CompanionRelationship.CAUTION
            pair in companionPairs || reverse in companionPairs -> CompanionRelationship.BENEFICIAL
            else -> CompanionRelationship.NO_CURATED_RELATIONSHIP
        }
    }

    /** Symmetric curated links; supports canonical IDs and the knowledgebase's English/Russian aliases. */
    fun companionsFor(cropId: String, languageTag: String): List<String> {
        val normalized = normalizedKnownCropId(cropId) ?: return emptyList()
        return displayNames(linkedIds(companionPairs, normalized), languageTag)
    }

    /** Advisory separation/rotation cautions, not absolute incompatibility labels. */
    fun cautionsFor(cropId: String, languageTag: String): List<String> {
        val normalized = normalizedKnownCropId(cropId) ?: return emptyList()
        return displayNames(linkedIds(cautionPairs, normalized), languageTag)
    }
}
