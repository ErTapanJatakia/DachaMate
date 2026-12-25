package com.dachamate.app.ui

import android.content.SharedPreferences
import com.dachamate.app.ui.theme.DachaMatePalette
import com.dachamate.app.ui.theme.DachaMateThemeStore
import com.dachamate.app.ui.theme.DachaMateThemes
import com.dachamate.app.ui.theme.DachaThemeCategory
import com.dachamate.app.ui.theme.DachaThemeMode
import com.dachamate.app.ui.theme.DachaThemePattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class DachaThemesCatalogTest {

    private val requiredRussianThemeIds = setOf(
        "moscow_metro",
        "northern_lights",
        "white_nights",
        "russian_birch",
        "siberian_taiga",
        "volga_river",
        "golden_autumn",
        "amber_coast",
        "winter_frost",
        "khokhloma_heritage",
        "russian_garden",
        "wildflower_meadow",
        "pine_forest_camouflage",
        "digital_arctic_camouflage",
        "moss_and_fern",
        "sakura_far_east",
        "karelia_lakes",
        "caucasus_mountains",
        "russian_countryside",
        "cosmic_baikal",
    )

    @Test
    fun catalogContainsAllTwentyDistinctRussianContextThemesPlusClassic() {
        val russianThemes = DachaMateThemes.russianContextThemes
        assertTrue("Expected at least 20 Russian-context themes", russianThemes.size >= 20)
        assertEquals(requiredRussianThemeIds, russianThemes.map { it.id }.toSet())

        val allThemes = DachaMateThemes.all
        assertEquals(allThemes.size, allThemes.map { it.id }.toSet().size)
        assertEquals(allThemes.size, allThemes.map { it.nameEn }.toSet().size)
        assertEquals(allThemes.size, allThemes.map { it.nameRu }.toSet().size)
        assertTrue(allThemes.all { it.nameEn.isNotBlank() && it.nameRu.isNotBlank() })
        assertTrue(allThemes.all { it.descriptionEn.isNotBlank() && it.descriptionRu.isNotBlank() })
    }

    @Test
    fun themesAreVisuallyDistinctAndUseIndependentLightAndDarkPalettes() {
        val allThemes = DachaMateThemes.all

        // Every theme must define distinct light and dark palettes (not identical/inverted).
        allThemes.forEach { theme ->
            assertFalse("${theme.id} lightPalette must have isDark=false", theme.lightPalette.isDark)
            assertTrue("${theme.id} darkPalette must have isDark=true", theme.darkPalette.isDark)
            assertNotEquals("${theme.id} light and dark backgrounds must differ", theme.lightPalette.backgroundArgb, theme.darkPalette.backgroundArgb)
            assertNotEquals("${theme.id} light and dark primary colors must differ", theme.lightPalette.primaryArgb, theme.darkPalette.primaryArgb)
        }

        // Confirm palettes are genuinely diverse across the 20 Russian-context themes.
        val uniqueLightPrimaries = DachaMateThemes.russianContextThemes.map { it.lightPalette.primaryArgb }.toSet()
        val uniqueDarkPrimaries = DachaMateThemes.russianContextThemes.map { it.darkPalette.primaryArgb }.toSet()
        val uniqueHeroStarts = DachaMateThemes.russianContextThemes.map { it.lightPalette.heroGradientStartArgb }.toSet()
        assertEquals("Each Russian-context theme must have a unique light primary", 20, uniqueLightPrimaries.size)
        assertEquals("Each Russian-context theme must have a unique dark primary", 20, uniqueDarkPrimaries.size)
        assertEquals("Each Russian-context theme must have a unique hero gradient start", 20, uniqueHeroStarts.size)

        // Confirm rich pattern variety (at least 18 distinct motifs across 20 themes).
        val uniquePatterns = DachaMateThemes.russianContextThemes.map { it.pattern }.toSet()
        assertTrue("Expected broad pattern variety, got ${uniquePatterns.size}", uniquePatterns.size >= 18)
        assertEquals(DachaThemePattern.entries.size, allThemes.map { it.pattern }.toSet().size)
    }

    @Test
    fun allLightAndDarkPalettesMeetWcagAaContrastThresholds() {
        val violations = mutableListOf<String>()

        DachaMateThemes.all.forEach { theme ->
            listOf("light" to theme.lightPalette, "dark" to theme.darkPalette).forEach { (variant, palette) ->
                checkPaletteContrast("${theme.id} ($variant)", palette, violations)
            }
        }

        assertTrue(
            "WCAG AA contrast violations:\n${violations.joinToString("\n")}",
            violations.isEmpty(),
        )
    }

    @Test
    fun themeModeResolutionAndCategoryFilteringWorkCorrectly() {
        assertEquals(DachaThemeMode.SYSTEM, DachaThemeMode.fromId(null))
        assertEquals(DachaThemeMode.SYSTEM, DachaThemeMode.fromId("unknown"))
        assertEquals(DachaThemeMode.LIGHT, DachaThemeMode.fromId("light"))
        assertEquals(DachaThemeMode.DARK, DachaThemeMode.fromId("dark"))

        assertTrue(DachaThemeMode.SYSTEM.resolveIsDark(systemIsDark = true))
        assertFalse(DachaThemeMode.SYSTEM.resolveIsDark(systemIsDark = false))
        assertFalse(DachaThemeMode.LIGHT.resolveIsDark(systemIsDark = true))
        assertTrue(DachaThemeMode.DARK.resolveIsDark(systemIsDark = false))

        assertEquals(DachaMateThemes.all.size, DachaMateThemes.filterByCategory(DachaThemeCategory.ALL).size)
        assertTrue(DachaMateThemes.filterByCategory(DachaThemeCategory.CAMOUFLAGE).size >= 2)
        assertTrue(DachaMateThemes.filterByCategory(DachaThemeCategory.ARCTIC_SKY).size >= 4)
        assertTrue(DachaMateThemes.filterByCategory(DachaThemeCategory.FOREST_NATURE).size >= 3)
    }

    @Test
    fun themeStorePersistsRestoresAndFallsBackCleanly() {
        val prefs = InMemorySharedPreferences()

        // Default values before anything is saved.
        assertEquals(DachaMateThemes.DEFAULT_THEME_ID, DachaMateThemeStore.loadThemeId(prefs))
        assertEquals(DachaThemeMode.SYSTEM, DachaMateThemeStore.loadThemeMode(prefs))

        // Saving and switching across themes & modes.
        val savedBaikal = DachaMateThemeStore.saveThemeId(prefs, "cosmic_baikal")
        assertEquals("cosmic_baikal", savedBaikal)
        assertEquals("cosmic_baikal", DachaMateThemeStore.loadThemeId(prefs))

        val savedMode = DachaMateThemeStore.saveThemeMode(prefs, DachaThemeMode.DARK)
        assertEquals(DachaThemeMode.DARK, savedMode)
        assertEquals(DachaThemeMode.DARK, DachaMateThemeStore.loadThemeMode(prefs))

        // Switching to another theme persists immediately.
        DachaMateThemeStore.saveThemeId(prefs, "khokhloma_heritage")
        assertEquals("khokhloma_heritage", DachaMateThemeStore.loadThemeId(prefs))

        // Unknown ID safely falls back to Classic Dacha.
        DachaMateThemeStore.saveThemeId(prefs, "deleted_legacy_theme")
        assertEquals(DachaMateThemes.DEFAULT_THEME_ID, DachaMateThemeStore.loadThemeId(prefs))

        // Corrupted stored value also safely falls back.
        prefs.edit().putString(DachaMateThemeStore.KEY_THEME_ID, "corrupt_id").apply()
        assertEquals(DachaMateThemes.DEFAULT_THEME_ID, DachaMateThemeStore.loadThemeId(prefs))
    }

    private fun checkPaletteContrast(
        label: String,
        p: DachaMatePalette,
        violations: MutableList<String>,
    ) {
        val textPairs = listOf(
            "onPrimary/primary" to (p.onPrimaryArgb to p.primaryArgb),
            "onPrimaryContainer/primaryContainer" to (p.onPrimaryContainerArgb to p.primaryContainerArgb),
            "onSecondary/secondary" to (p.onSecondaryArgb to p.secondaryArgb),
            "onSecondaryContainer/secondaryContainer" to (p.onSecondaryContainerArgb to p.secondaryContainerArgb),
            "onTertiary/tertiary" to (p.onTertiaryArgb to p.tertiaryArgb),
            "onBackground/background" to (p.onBackgroundArgb to p.backgroundArgb),
            "onSurface/surface" to (p.onSurfaceArgb to p.surfaceArgb),
            "onSurfaceVariant/surface" to (p.onSurfaceVariantArgb to p.surfaceArgb),
            "onSurfaceVariant/background" to (p.onSurfaceVariantArgb to p.backgroundArgb),
            "warning/surface" to (p.warningArgb to p.surfaceArgb),
            "warning/background" to (p.warningArgb to p.backgroundArgb),
            "error/surface" to (p.errorArgb to p.surfaceArgb),
            "error/background" to (p.errorArgb to p.backgroundArgb),
            "onError/error" to (p.onErrorArgb to p.errorArgb),
            "onSurface/softAccentSurface" to (p.onSurfaceArgb to p.softAccentSurfaceArgb),
            "onSurface/softHighlightSurface" to (p.onSurfaceArgb to p.softHighlightSurfaceArgb),
        )
        textPairs.forEach { (pairName, colors) ->
            val ratio = contrastRatio(colors.first, colors.second)
            if (ratio < 4.5) {
                violations.add("$label $pairName = ${"%.2f".format(ratio)}:1 (< 4.5:1)")
            }
        }
        val outlineRatio = contrastRatio(p.outlineArgb, p.surfaceArgb)
        if (outlineRatio < 3.0) {
            violations.add("$label outline/surface = ${"%.2f".format(outlineRatio)}:1 (< 3.0:1)")
        }
        val heroWhiteStart = contrastRatio(0xFFFFFFFFL, p.heroGradientStartArgb)
        val heroWhiteEnd = contrastRatio(0xFFFFFFFFL, p.heroGradientEndArgb)
        if (heroWhiteStart < 4.5) {
            violations.add("$label white/heroGradientStart = ${"%.2f".format(heroWhiteStart)}:1 (< 4.5:1)")
        }
        if (heroWhiteEnd < 4.5) {
            violations.add("$label white/heroGradientEnd = ${"%.2f".format(heroWhiteEnd)}:1 (< 4.5:1)")
        }
    }

    private fun contrastRatio(first: Long, second: Long): Double {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun relativeLuminance(argb: Long): Double {
        fun linear(channel: Int): Double {
            val v = channel / 255.0
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        val r = linear(((argb shr 16) and 0xFF).toInt())
        val g = linear(((argb shr 8) and 0xFF).toInt())
        val b = linear((argb and 0xFF).toInt())
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /** Minimal pure-JVM SharedPreferences implementation for persistence unit tests. */
    private class InMemorySharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            (data[key] as? Set<String>)?.toMutableSet() ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun edit(): SharedPreferences.Editor = EditorImpl(data)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

        private class EditorImpl(private val backing: MutableMap<String, Any?>) : SharedPreferences.Editor {
            private val staged = mutableMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor = apply { if (key != null) staged[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor = apply { if (key != null) staged[key] = values?.toSet() }
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor = apply { if (key != null) staged[key] = value }
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor = apply { if (key != null) staged[key] = value }
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = apply { if (key != null) staged[key] = value }
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = apply { if (key != null) staged[key] = value }
            override fun remove(key: String?): SharedPreferences.Editor = apply { if (key != null) staged[key] = null }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean {
                apply()
                return true
            }
            override fun apply() {
                if (clearAll) backing.clear()
                staged.forEach { (k, v) -> if (v == null) backing.remove(k) else backing[k] = v }
                staged.clear()
                clearAll = false
            }
        }
    }
}
