package com.dachamate.app.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityContrastTest {

    @Test
    fun reviewedTextPaletteCombinationsMeetWcagAaNormalTextContrast() {
        val combinations = listOf(
            "forest on white" to (FOREST_ARGB to 0xFFFFFFFFL),
            "forest on cream" to (FOREST_ARGB to CREAM_ARGB),
            "forest on soft green" to (FOREST_ARGB to 0xFFE5EFE7L),
            "muted on white" to (MUTED_ARGB to 0xFFFFFFFFL),
            "muted on cream" to (MUTED_ARGB to CREAM_ARGB),
            "muted on soft green" to (MUTED_ARGB to 0xFFE5EFE7L),
            "warning on white" to (WARNING_ARGB to 0xFFFFFFFFL),
            "warning on cream" to (WARNING_ARGB to CREAM_ARGB),
            "warning on soft green" to (WARNING_ARGB to 0xFFE5EFE7L),
            "error on white" to (ERROR_ARGB to 0xFFFFFFFFL),
            "error on cream" to (ERROR_ARGB to CREAM_ARGB),
            "error on soft green" to (ERROR_ARGB to 0xFFE5EFE7L),
            "alternate error on white" to (ERROR_ALT_ARGB to 0xFFFFFFFFL),
            "alternate error on cream" to (ERROR_ALT_ARGB to CREAM_ARGB),
            "alternate error on soft green" to (ERROR_ALT_ARGB to 0xFFE5EFE7L),
            "enhancement forest on white" to (ENHANCEMENT_FOREST_ARGB to 0xFFFFFFFFL),
            "enhancement forest on cream" to (ENHANCEMENT_FOREST_ARGB to CREAM_ARGB),
            "enhancement muted on white" to (ENHANCEMENT_MUTED_ARGB to 0xFFFFFFFFL),
            "enhancement muted on cream" to (ENHANCEMENT_MUTED_ARGB to CREAM_ARGB),
        )

        combinations.forEach { (description, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$description must reach 4.5:1; was ${"%.2f".format(ratio)}:1",
                ratio >= 4.5,
            )
        }
    }

    private fun contrastRatio(first: Long, second: Long): Double {
        val firstLuminance = relativeLuminance(first)
        val secondLuminance = relativeLuminance(second)
        val lighter = maxOf(firstLuminance, secondLuminance)
        val darker = minOf(firstLuminance, secondLuminance)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(argb: Long): Double {
        fun linear(channel: Int): Double {
            val value = channel / 255.0
            return if (value <= 0.04045) value / 12.92
            else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        val red = linear(((argb shr 16) and 0xFF).toInt())
        val green = linear(((argb shr 8) and 0xFF).toInt())
        val blue = linear((argb and 0xFF).toInt())
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }
}
