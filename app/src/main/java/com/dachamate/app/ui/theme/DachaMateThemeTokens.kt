package com.dachamate.app.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * User-selectable appearance mode across every theme.
 */
enum class DachaThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    fun resolveIsDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun fromId(id: String?): DachaThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

/**
 * Lightweight native Compose motif drawn at low opacity in hero banners,
 * launch surfaces, theme previews, and subtle ambient corners.
 */
enum class DachaThemePattern {
    GARDEN_TRELLIS,
    METRO_ARCHES,
    AURORA_RIBBONS,
    TWILIGHT_HORIZON,
    BIRCH_BARK,
    PINE_NEEDLES,
    RIVER_WAVES,
    AUTUMN_LEAVES,
    AMBER_DUNES,
    FROST_CRYSTALS,
    KHOKHLOMA_MOTIF,
    MEADOW_PETALS,
    FOREST_CAMO,
    DIGITAL_ARCTIC_CAMO,
    FERN_FRONDS,
    SAKURA_BLOSSOMS,
    GRANITE_RIPPLES,
    MOUNTAIN_PEAKS,
    WOODEN_CARVING,
    COSMIC_ICE,
}

/**
 * Theme grouping for the interactive theme gallery filter strip.
 */
enum class DachaThemeCategory(val id: String, val labelRu: String, val labelEn: String) {
    ALL("all", "Все", "All"),
    ARCTIC_SKY("arctic_sky", "Небо и север", "Arctic & Sky"),
    FOREST_NATURE("forest_nature", "Лес и природа", "Forest & Nature"),
    WATER_MOUNTAINS("water_mountains", "Вода и горы", "Water & Mountains"),
    BOTANICAL("botanical", "Сад и сезоны", "Garden & Seasons"),
    HERITAGE_CITY("heritage_city", "Культура и город", "Heritage & City"),
    CAMOUFLAGE("camouflage", "Камуфляж", "Camouflage"),
}

/**
 * Semantic palette tokens shared across DachaMate's Material 3 themes.
 * Every foreground/background pair is verified by automated JVM tests to meet
 * WCAG 2.2 AA contrast (4.5:1 normal text, 3.0:1 non-text UI components).
 */
@Immutable
data class DachaMatePalette(
    val primaryArgb: Long,
    val onPrimaryArgb: Long,
    val primaryContainerArgb: Long,
    val onPrimaryContainerArgb: Long,
    val secondaryArgb: Long,
    val onSecondaryArgb: Long,
    val secondaryContainerArgb: Long,
    val onSecondaryContainerArgb: Long,
    val tertiaryArgb: Long,
    val onTertiaryArgb: Long,
    val backgroundArgb: Long,
    val onBackgroundArgb: Long,
    val surfaceArgb: Long,
    val onSurfaceArgb: Long,
    val surfaceVariantArgb: Long,
    val onSurfaceVariantArgb: Long,
    val outlineArgb: Long,
    val outlineVariantArgb: Long,
    val warningArgb: Long,
    val errorArgb: Long,
    val onErrorArgb: Long,
    val softAccentSurfaceArgb: Long,
    val softHighlightSurfaceArgb: Long,
    val heroGradientStartArgb: Long = primaryArgb,
    val heroGradientEndArgb: Long = tertiaryArgb,
    val patternAccentArgb: Long = primaryArgb,
    val patternSecondaryArgb: Long = tertiaryArgb,
    val isDark: Boolean = false,
) {
    fun toColorScheme(): ColorScheme = if (isDark) {
        darkColorScheme(
            primary = Color(primaryArgb),
            onPrimary = Color(onPrimaryArgb),
            primaryContainer = Color(primaryContainerArgb),
            onPrimaryContainer = Color(onPrimaryContainerArgb),
            secondary = Color(secondaryArgb),
            onSecondary = Color(onSecondaryArgb),
            secondaryContainer = Color(secondaryContainerArgb),
            onSecondaryContainer = Color(onSecondaryContainerArgb),
            tertiary = Color(tertiaryArgb),
            onTertiary = Color(onTertiaryArgb),
            background = Color(backgroundArgb),
            onBackground = Color(onBackgroundArgb),
            surface = Color(surfaceArgb),
            onSurface = Color(onSurfaceArgb),
            surfaceVariant = Color(surfaceVariantArgb),
            onSurfaceVariant = Color(onSurfaceVariantArgb),
            outline = Color(outlineArgb),
            outlineVariant = Color(outlineVariantArgb),
            error = Color(errorArgb),
            onError = Color(onErrorArgb),
        )
    } else {
        lightColorScheme(
            primary = Color(primaryArgb),
            onPrimary = Color(onPrimaryArgb),
            primaryContainer = Color(primaryContainerArgb),
            onPrimaryContainer = Color(onPrimaryContainerArgb),
            secondary = Color(secondaryArgb),
            onSecondary = Color(onSecondaryArgb),
            secondaryContainer = Color(secondaryContainerArgb),
            onSecondaryContainer = Color(onSecondaryContainerArgb),
            tertiary = Color(tertiaryArgb),
            onTertiary = Color(onTertiaryArgb),
            background = Color(backgroundArgb),
            onBackground = Color(onBackgroundArgb),
            surface = Color(surfaceArgb),
            onSurface = Color(onSurfaceArgb),
            surfaceVariant = Color(surfaceVariantArgb),
            onSurfaceVariant = Color(onSurfaceVariantArgb),
            outline = Color(outlineArgb),
            outlineVariant = Color(outlineVariantArgb),
            error = Color(errorArgb),
            onError = Color(onErrorArgb),
        )
    }
}

@Immutable
data class DachaMateThemeOption(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val categoryRu: String,
    val categoryEn: String,
    val category: DachaThemeCategory,
    val pattern: DachaThemePattern,
    val lightPalette: DachaMatePalette,
    val darkPalette: DachaMatePalette,
) {
    /** Default (light) palette alias preserved for V1/foundation compatibility. */
    val palette: DachaMatePalette get() = lightPalette

    fun paletteFor(isDark: Boolean): DachaMatePalette = if (isDark) darkPalette else lightPalette

    fun displayName(isRussian: Boolean): String = if (isRussian) nameRu else nameEn

    fun displayDescription(isRussian: Boolean): String = if (isRussian) descriptionRu else descriptionEn

    fun displayCategory(isRussian: Boolean): String = if (isRussian) categoryRu else categoryEn
}

/**
 * Exposes non-Material semantic colors (warning, soft planner surfaces, muted text,
 * hero gradients, and pattern accents) so UI components stay 100% theme-aware.
 */
@Immutable
data class DachaMateSemanticColors(
    val mutedText: Color,
    val warning: Color,
    val softAccentSurface: Color,
    val softHighlightSurface: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val patternAccent: Color,
    val patternSecondary: Color,
    val isDark: Boolean,
)

val LocalDachaMateColors = staticCompositionLocalOf {
    DachaMateThemes.ClassicDacha.lightPalette.toSemanticColors()
}

val LocalDachaMateThemeOption = staticCompositionLocalOf {
    DachaMateThemes.ClassicDacha
}

fun DachaMatePalette.toSemanticColors(): DachaMateSemanticColors = DachaMateSemanticColors(
    mutedText = Color(onSurfaceVariantArgb),
    warning = Color(warningArgb),
    softAccentSurface = Color(softAccentSurfaceArgb),
    softHighlightSurface = Color(softHighlightSurfaceArgb),
    heroGradientStart = Color(heroGradientStartArgb),
    heroGradientEnd = Color(heroGradientEndArgb),
    patternAccent = Color(patternAccentArgb),
    patternSecondary = Color(patternSecondaryArgb),
    isDark = isDark,
)

/**
 * Registry of all DachaMate themes: Classic Dacha plus 20 distinctive Russian-context
 * themes with independently designed Light and Dark Material 3 palettes and motifs.
 */
object DachaMateThemes {
    const val DEFAULT_THEME_ID = "classic_dacha"

    val ClassicDacha = DachaMateThemeOption(
        id = DEFAULT_THEME_ID,
        nameRu = "Классическая дача",
        nameEn = "Classic Dacha",
        descriptionRu = "Хвойный зелёный и тёплый кремовый фон.",
        descriptionEn = "Pine forest green and warm cream canvas.",
        categoryRu = "Базовая",
        categoryEn = "Classic",
        category = DachaThemeCategory.BOTANICAL,
        pattern = DachaThemePattern.GARDEN_TRELLIS,
        lightPalette = DachaMatePalette(
            primaryArgb = 0xFF1E513B,
            onPrimaryArgb = 0xFFFFFFFF,
            primaryContainerArgb = 0xFFE5EFE7,
            onPrimaryContainerArgb = 0xFF1E513B,
            secondaryArgb = 0xFF1E513B,
            onSecondaryArgb = 0xFFFFFFFF,
            secondaryContainerArgb = 0xFFE5EFE7,
            onSecondaryContainerArgb = 0xFF1E513B,
            tertiaryArgb = 0xFF315C45,
            onTertiaryArgb = 0xFFFFFFFF,
            backgroundArgb = 0xFFF7F5EC,
            onBackgroundArgb = 0xFF1E513B,
            surfaceArgb = 0xFFFFFFFF,
            onSurfaceArgb = 0xFF1E513B,
            surfaceVariantArgb = 0xFFE5EFE7,
            onSurfaceVariantArgb = 0xFF5B685F,
            outlineArgb = 0xFF1E513B,
            outlineVariantArgb = 0xFF5B685F,
            warningArgb = 0xFF9A5A00,
            errorArgb = 0xFFB3261E,
            onErrorArgb = 0xFFFFFFFF,
            softAccentSurfaceArgb = 0xFFE5EFE7,
            softHighlightSurfaceArgb = 0xFFFFF2CC,
            heroGradientStartArgb = 0xFF1E513B,
            heroGradientEndArgb = 0xFF2D6A4F,
            patternAccentArgb = 0xFF1E513B,
            patternSecondaryArgb = 0xFF6B8E76,
            isDark = false,
        ),
        darkPalette = DachaMatePalette(
            primaryArgb = 0xFF8CD6A8,
            onPrimaryArgb = 0xFF0A2A1A,
            primaryContainerArgb = 0xFF1F4231,
            onPrimaryContainerArgb = 0xFFD9F5E3,
            secondaryArgb = 0xFF9BC8AD,
            onSecondaryArgb = 0xFF0E291C,
            secondaryContainerArgb = 0xFF243D30,
            onSecondaryContainerArgb = 0xFFD5EEDD,
            tertiaryArgb = 0xFFD5BC78,
            onTertiaryArgb = 0xFF2E2405,
            backgroundArgb = 0xFF101713,
            onBackgroundArgb = 0xFFE5ECE7,
            surfaceArgb = 0xFF17211C,
            onSurfaceArgb = 0xFFE5ECE7,
            surfaceVariantArgb = 0xFF24322A,
            onSurfaceVariantArgb = 0xFFB2C3B8,
            outlineArgb = 0xFF7B9484,
            outlineVariantArgb = 0xFF586D60,
            warningArgb = 0xFFF2C16B,
            errorArgb = 0xFFFFA399,
            onErrorArgb = 0xFF470C07,
            softAccentSurfaceArgb = 0xFF1F3027,
            softHighlightSurfaceArgb = 0xFF332B14,
            heroGradientStartArgb = 0xFF1E513B,
            heroGradientEndArgb = 0xFF123024,
            patternAccentArgb = 0xFF8CD6A8,
            patternSecondaryArgb = 0xFFD5BC78,
            isDark = true,
        ),
    )

    val all: List<DachaMateThemeOption> = buildList {
        add(ClassicDacha)
        addAll(DachaThemeCatalogA.themes)
        addAll(DachaThemeCatalogB.themes)
    }

    /** Count of the 20 Russian-context themes excluding the V1 Classic Dacha baseline. */
    val russianContextThemes: List<DachaMateThemeOption>
        get() = DachaThemeCatalogA.themes + DachaThemeCatalogB.themes

    fun resolve(themeId: String?): DachaMateThemeOption =
        all.firstOrNull { it.id == themeId } ?: ClassicDacha

    fun filterByCategory(category: DachaThemeCategory): List<DachaMateThemeOption> =
        if (category == DachaThemeCategory.ALL) all
        else all.filter { it.category == category }
}

/**
 * Persists selected theme ID and appearance mode inside the existing `dachamate_settings`
 * SharedPreferences file so preferences are automatically included in offline backups
 * without altering the backup schema version.
 */
object DachaMateThemeStore {
    internal const val PREFS_NAME = "dachamate_settings"
    internal const val KEY_THEME_ID = "app_theme_id"
    internal const val KEY_THEME_MODE = "app_theme_mode"

    fun loadThemeId(context: Context): String =
        loadThemeId(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

    fun loadThemeId(preferences: SharedPreferences): String =
        preferences.getString(KEY_THEME_ID, DachaMateThemes.DEFAULT_THEME_ID)
            ?.takeIf { id -> DachaMateThemes.all.any { it.id == id } }
            ?: DachaMateThemes.DEFAULT_THEME_ID

    fun saveThemeId(context: Context, themeId: String): String =
        saveThemeId(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE), themeId)

    fun saveThemeId(preferences: SharedPreferences, themeId: String): String {
        val resolved = DachaMateThemes.resolve(themeId).id
        preferences.edit()
            .putString(KEY_THEME_ID, resolved)
            .apply()
        return resolved
    }

    fun loadThemeMode(context: Context): DachaThemeMode =
        loadThemeMode(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

    fun loadThemeMode(preferences: SharedPreferences): DachaThemeMode =
        DachaThemeMode.fromId(preferences.getString(KEY_THEME_MODE, DachaThemeMode.SYSTEM.id))

    fun saveThemeMode(context: Context, mode: DachaThemeMode): DachaThemeMode =
        saveThemeMode(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE), mode)

    fun saveThemeMode(preferences: SharedPreferences, mode: DachaThemeMode): DachaThemeMode {
        preferences.edit()
            .putString(KEY_THEME_MODE, mode.id)
            .apply()
        return mode
    }
}
