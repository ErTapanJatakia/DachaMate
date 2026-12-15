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
            "forest on soft yellow" to (FOREST_ARGB to SOFT_YELLOW_SURFACE_ARGB),
            "muted on soft yellow" to (MUTED_ARGB to SOFT_YELLOW_SURFACE_ARGB),
            "warning on soft yellow" to (WARNING_ARGB to SOFT_YELLOW_SURFACE_ARGB),
            "error on soft yellow" to (ERROR_ARGB to SOFT_YELLOW_SURFACE_ARGB),
            "alternate error on soft yellow" to (ERROR_ALT_ARGB to SOFT_YELLOW_SURFACE_ARGB),
            "forest on soft green surface" to (FOREST_ARGB to SOFT_GREEN_SURFACE_ARGB),
            "warning on soft green surface" to (WARNING_ARGB to SOFT_GREEN_SURFACE_ARGB),
            "error on soft green surface" to (ERROR_ARGB to SOFT_GREEN_SURFACE_ARGB),
            "alternate error on soft green surface" to (ERROR_ALT_ARGB to SOFT_GREEN_SURFACE_ARGB),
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

    @Test
    fun semanticStatusTextPaletteMeetsAaAcrossPlannerSurfaces() {
        val surfaces = listOf(
            "white" to 0xFFFFFFFFL,
            "cream" to CREAM_ARGB,
            "soft green" to SOFT_GREEN_SURFACE_ARGB,
            "soft yellow" to SOFT_YELLOW_SURFACE_ARGB,
        )
        val statusText = listOf(
            "forest" to FOREST_ARGB,
            "muted" to MUTED_ARGB,
            "warning" to WARNING_ARGB,
            "error" to ERROR_ARGB,
            "alternate error" to ERROR_ALT_ARGB,
        )

        statusText.forEach { (foregroundName, foreground) ->
            surfaces.forEach { (surfaceName, surface) ->
                val ratio = contrastRatio(foreground, surface)
                assertTrue(
                    "$foregroundName text on $surfaceName must reach 4.5:1; was ${"%.2f".format(ratio)}:1",
                    ratio >= 4.5,
                )
            }
        }
    }
    @Test
    fun interactiveBoundariesAndFocusColourMeetNonTextContrastOnAppSurfaces() {
        // Material3 primary/outline also supplies the app's visible keyboard-focus
        // and outlined-control colour. WCAG 1.4.11 uses a 3:1 threshold.
        val appSurfaces = listOf(
            "white" to 0xFFFFFFFFL,
            "cream" to CREAM_ARGB,
            "soft green" to SOFT_GREEN_SURFACE_ARGB,
            "soft yellow" to SOFT_YELLOW_SURFACE_ARGB,
        )
        val nonTextColours = listOf(
            "primary/focus/outline" to FOREST_ARGB,
            "secondary outline" to MUTED_ARGB,
        )

        nonTextColours.forEach { (colourName, foreground) ->
            appSurfaces.forEach { (surfaceName, surface) ->
                val ratio = contrastRatio(foreground, surface)
                assertTrue(
                    "$colourName against $surfaceName must reach 3:1; was ${"%.2f".format(ratio)}:1",
                    ratio >= 3.0,
                )
            }
        }
    }

}
