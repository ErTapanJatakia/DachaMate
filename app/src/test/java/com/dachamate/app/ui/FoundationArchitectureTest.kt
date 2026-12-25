package com.dachamate.app.ui

import androidx.compose.ui.unit.dp
import com.dachamate.app.ui.layout.DachaWindowLayoutInfo
import com.dachamate.app.ui.layout.DachaWindowWidthClass
import com.dachamate.app.ui.theme.DachaMateThemes
import com.dachamate.app.ui.theme.toSemanticColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoundationArchitectureTest {

    @Test
    fun themeRegistryResolvesDefaultAndFallsBackForUnknownIds() {
        val defaultTheme = DachaMateThemes.resolve(DachaMateThemes.DEFAULT_THEME_ID)
        assertEquals(DachaMateThemes.ClassicDacha.id, defaultTheme.id)
        assertEquals(DachaMateThemes.ClassicDacha.id, DachaMateThemes.resolve(null).id)
        assertEquals(DachaMateThemes.ClassicDacha.id, DachaMateThemes.resolve("nonexistent_theme").id)
        assertFalse(defaultTheme.palette.isDark)
        assertEquals(FOREST_ARGB, defaultTheme.palette.primaryArgb)
        assertEquals(CREAM_ARGB, defaultTheme.palette.backgroundArgb)
    }

    @Test
    fun semanticColorsMatchClassicPaletteConstants() {
        val semantic = DachaMateThemes.ClassicDacha.palette.toSemanticColors()
        assertFalse(semantic.isDark)
        assertEquals(MUTED_ARGB, DachaMateThemes.ClassicDacha.palette.onSurfaceVariantArgb)
        assertEquals(WARNING_ARGB, DachaMateThemes.ClassicDacha.palette.warningArgb)
        assertEquals(ERROR_ARGB, DachaMateThemes.ClassicDacha.palette.errorArgb)
    }

    @Test
    fun windowWidthClassMatchesMaterialBreakpoints() {
        assertEquals(DachaWindowWidthClass.Compact, DachaWindowWidthClass.fromWidth(360.dp))
        assertEquals(DachaWindowWidthClass.Compact, DachaWindowWidthClass.fromWidth(599.dp))
        assertEquals(DachaWindowWidthClass.Medium, DachaWindowWidthClass.fromWidth(600.dp))
        assertEquals(DachaWindowWidthClass.Medium, DachaWindowWidthClass.fromWidth(839.dp))
        assertEquals(DachaWindowWidthClass.Expanded, DachaWindowWidthClass.fromWidth(840.dp))
        assertEquals(DachaWindowWidthClass.Expanded, DachaWindowWidthClass.fromWidth(1280.dp))

        assertFalse(DachaWindowWidthClass.Compact.useNavigationRail)
        assertTrue(DachaWindowWidthClass.Medium.useNavigationRail)
        assertTrue(DachaWindowWidthClass.Expanded.useNavigationRail)
    }

    @Test
    fun twoPaneCandidateHandlesTabletAndMediumLandscape() {
        assertFalse(DachaWindowLayoutInfo(DachaWindowWidthClass.Compact, 412.dp, 915.dp).isTwoPaneCandidate)
        assertFalse(DachaWindowLayoutInfo(DachaWindowWidthClass.Medium, 720.dp, 960.dp).isTwoPaneCandidate)
        assertTrue(DachaWindowLayoutInfo(DachaWindowWidthClass.Medium, 800.dp, 600.dp).isTwoPaneCandidate)
        assertTrue(DachaWindowLayoutInfo(DachaWindowWidthClass.Expanded, 1024.dp, 768.dp).isTwoPaneCandidate)
    }
}
