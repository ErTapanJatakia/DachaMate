package com.dachamate.app.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityContrastTest {

    @Test
    fun primaryTextPaletteMeetsWcagAaNormalTextContrast() {
        val backgrounds = listOf(
            "white" to 0xFFFFFFFFL,
            "cream" to CREAM_ARGB,
        )
        val foregrounds = listOf(
            "forest" to FOREST_ARGB,
            "muted" to MUTED_ARGB,
            "warning" to 0xFF9A5A00L,
        )

        foregrounds.forEach { (foregroundName, foreground) ->
            backgrounds.forEach { (backgroundName, background) ->
                val ratio = contrastRatio(foreground, background)
                assertTrue(
                    "$foregroundName on $backgroundName must reach 4.5:1; was ${"%.2f".format(ratio)}:1",
                    ratio >= 4.5,
                )
            }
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
