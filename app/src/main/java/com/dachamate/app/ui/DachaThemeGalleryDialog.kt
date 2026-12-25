package com.dachamate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dachamate.app.R
import com.dachamate.app.ui.components.DachaPillTab
import com.dachamate.app.ui.components.DachaStatusBadge
import com.dachamate.app.ui.theme.DachaMateTheme
import com.dachamate.app.ui.theme.DachaMateThemeOption
import com.dachamate.app.ui.theme.DachaMateThemes
import com.dachamate.app.ui.theme.DachaThemeAmbientBackdrop
import com.dachamate.app.ui.theme.DachaThemeCategory
import com.dachamate.app.ui.theme.DachaThemeMode
import com.dachamate.app.ui.theme.drawDachaThemePattern

/**
 * Interactive Theme Gallery modal letting users browse, filter, and live-preview
 * Classic Dacha plus all 20 Russian-context themes across Light, Dark, and System modes
 * before applying them immediately app-wide.
 */
@Composable
internal fun DachaThemeGalleryDialog(
    activeThemeId: String,
    activeThemeMode: DachaThemeMode,
    textScalePercent: Int,
    isRussian: Boolean,
    isTwoPane: Boolean,
    onApply: (themeId: String, mode: DachaThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    var previewThemeId by rememberSaveable { mutableStateOf(activeThemeId) }
    var previewModeId by rememberSaveable { mutableStateOf(activeThemeMode.id) }
    var selectedCategoryId by rememberSaveable { mutableStateOf(DachaThemeCategory.ALL.id) }

    val previewTheme = remember(previewThemeId) { DachaMateThemes.resolve(previewThemeId) }
    val previewMode = remember(previewModeId) { DachaThemeMode.fromId(previewModeId) }
    val selectedCategory = remember(selectedCategoryId) {
        DachaThemeCategory.entries.firstOrNull { it.id == selectedCategoryId } ?: DachaThemeCategory.ALL
    }
    val filteredThemes = remember(selectedCategory) {
        DachaMateThemes.filterByCategory(selectedCategory)
    }
    val systemDark = isSystemInDarkTheme()
    val previewIsDark = previewMode.resolveIsDark(systemDark)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        DachaMateTheme(
            themeOption = previewTheme,
            themeMode = previewMode,
            textScalePercent = textScalePercent,
            syncSystemBars = false,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("theme_gallery_dialog"),
            ) {
                DachaThemeAmbientBackdrop(
                    themeOption = previewTheme,
                    isDark = previewIsDark,
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    // Header
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        tonalElevation = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Filled.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.theme_gallery_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.semantics { heading() },
                                    )
                                    Text(
                                        text = stringResource(R.string.theme_gallery_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("theme_gallery_close"),
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.cancel),
                                    )
                                }
                            }

                            // Light / Dark / System mode pills
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DachaPillTab(
                                    label = stringResource(R.string.theme_mode_system),
                                    selectedState = previewMode == DachaThemeMode.SYSTEM,
                                    onClick = { previewModeId = DachaThemeMode.SYSTEM.id },
                                    icon = Icons.Filled.BrightnessAuto,
                                    modifier = Modifier.testTag("theme_mode_system"),
                                )
                                DachaPillTab(
                                    label = stringResource(R.string.theme_mode_light),
                                    selectedState = previewMode == DachaThemeMode.LIGHT,
                                    onClick = { previewModeId = DachaThemeMode.LIGHT.id },
                                    icon = Icons.Filled.LightMode,
                                    modifier = Modifier.testTag("theme_mode_light"),
                                )
                                DachaPillTab(
                                    label = stringResource(R.string.theme_mode_dark),
                                    selectedState = previewMode == DachaThemeMode.DARK,
                                    onClick = { previewModeId = DachaThemeMode.DARK.id },
                                    icon = Icons.Filled.DarkMode,
                                    modifier = Modifier.testTag("theme_mode_dark"),
                                )
                            }
                        }
                    }

                    // Scrollable live preview + filter strip + adaptive grid
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(if (isTwoPane) 2 else 1),
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 1040.dp),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                ThemeLivePreviewCard(
                                    themeOption = previewTheme,
                                    isActive = previewTheme.id == activeThemeId && previewMode == activeThemeMode,
                                    previewIsDark = previewIsDark,
                                    isRussian = isRussian,
                                )
                            }

                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DachaThemeCategory.entries.forEach { category ->
                                        DachaPillTab(
                                            label = if (isRussian) category.labelRu else category.labelEn,
                                            selectedState = category == selectedCategory,
                                            onClick = { selectedCategoryId = category.id },
                                        )
                                    }
                                }
                            }

                            items(filteredThemes, key = { it.id }) { theme ->
                                ThemeGalleryItemCard(
                                    themeOption = theme,
                                    isRussian = isRussian,
                                    previewIsDark = previewIsDark,
                                    isSelectedPreview = theme.id == previewThemeId,
                                    isAppliedActive = theme.id == activeThemeId,
                                    onSelect = { previewThemeId = theme.id },
                                )
                            }

                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }

                    // Bottom Apply / Cancel bar
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 4.dp,
                        shadowElevation = 6.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 1040.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("theme_cancel_button"),
                            ) {
                                Text(stringResource(R.string.cancel))
                            }
                            Button(
                                onClick = { onApply(previewTheme.id, previewMode) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("theme_apply_button"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    stringResource(R.string.theme_apply),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeLivePreviewCard(
    themeOption: DachaMateThemeOption,
    isActive: Boolean,
    previewIsDark: Boolean,
    isRussian: Boolean,
) {
    val activePalette = themeOption.paletteFor(previewIsDark)
    val heroStart = Color(activePalette.heroGradientStartArgb)
    val heroEnd = Color(activePalette.heroGradientEndArgb)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Hero pattern banner preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(heroStart, heroEnd),
                            start = Offset.Zero,
                            end = Offset(900f, 500f),
                        ),
                    )
                    .drawBehind {
                        drawDachaThemePattern(
                            pattern = themeOption.pattern,
                            primaryAccent = Color.White,
                            secondaryAccent = Color.White.copy(alpha = 0.72f),
                            intensity = 0.72f,
                        )
                    }
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DachaStatusBadge(
                            label = if (isActive) {
                                stringResource(R.string.theme_active_badge)
                            } else {
                                stringResource(R.string.theme_preview_badge)
                            },
                            icon = if (isActive) Icons.Filled.CheckCircle else Icons.Filled.Palette,
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                        )
                        Text(
                            text = themeOption.displayCategory(isRussian),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                    Text(
                        text = themeOption.displayName(isRussian),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isRussian) themeOption.nameEn else themeOption.nameRu,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.86f),
                    )
                    Text(
                        text = themeOption.displayDescription(isRussian),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }

            // Sample UI preview strip + split light/dark swatches
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.theme_preview_card_sample),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = stringResource(R.string.theme_preview_button_sample),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Side-by-side Light vs Dark palette preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ThemeModeMiniSwatch(
                        label = stringResource(R.string.theme_mode_light),
                        background = Color(themeOption.lightPalette.backgroundArgb),
                        primary = Color(themeOption.lightPalette.primaryArgb),
                        secondary = Color(themeOption.lightPalette.secondaryArgb),
                        tertiary = Color(themeOption.lightPalette.tertiaryArgb),
                        textColor = Color(themeOption.lightPalette.onBackgroundArgb),
                        modifier = Modifier.weight(1f),
                    )
                    ThemeModeMiniSwatch(
                        label = stringResource(R.string.theme_mode_dark),
                        background = Color(themeOption.darkPalette.backgroundArgb),
                        primary = Color(themeOption.darkPalette.primaryArgb),
                        secondary = Color(themeOption.darkPalette.secondaryArgb),
                        tertiary = Color(themeOption.darkPalette.tertiaryArgb),
                        textColor = Color(themeOption.darkPalette.onBackgroundArgb),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeMiniSwatch(
    label: String,
    background: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = background,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(primary))
                Box(Modifier.size(14.dp).clip(CircleShape).background(secondary))
                Box(Modifier.size(14.dp).clip(CircleShape).background(tertiary))
            }
        }
    }
}

@Composable
private fun ThemeGalleryItemCard(
    themeOption: DachaMateThemeOption,
    isRussian: Boolean,
    previewIsDark: Boolean,
    isSelectedPreview: Boolean,
    isAppliedActive: Boolean,
    onSelect: () -> Unit,
) {
    val pal = themeOption.paletteFor(previewIsDark)
    val borderColor = if (isSelectedPreview) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${themeOption.id}")
            .semantics { selected = isSelectedPreview }
            .clickable(
                role = Role.RadioButton,
                onClickLabel = themeOption.displayName(isRussian),
                onClick = onSelect,
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isSelectedPreview) 2.dp else 1.dp, borderColor),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Distinctive pattern swatch header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(pal.heroGradientStartArgb), Color(pal.heroGradientEndArgb)),
                            start = Offset.Zero,
                            end = Offset(700f, 300f),
                        ),
                    )
                    .drawBehind {
                        drawDachaThemePattern(
                            pattern = themeOption.pattern,
                            primaryAccent = Color.White,
                            secondaryAccent = Color(pal.patternSecondaryArgb).copy(alpha = 0.9f),
                            intensity = 0.85f,
                        )
                    }
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    // Palette dots
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.26f))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(themeOption.lightPalette.primaryArgb)))
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(themeOption.darkPalette.primaryArgb)))
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(pal.secondaryArgb)))
                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(pal.backgroundArgb)))
                    }

                    if (isSelectedPreview || isAppliedActive) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = if (isAppliedActive) {
                                    stringResource(R.string.theme_active_badge)
                                } else {
                                    stringResource(R.string.theme_preview_badge)
                                },
                                tint = Color(themeOption.lightPalette.primaryArgb),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = themeOption.displayName(isRussian),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (isAppliedActive) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.theme_active_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    text = if (isRussian) themeOption.nameEn else themeOption.nameRu,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = themeOption.displayDescription(isRussian),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
