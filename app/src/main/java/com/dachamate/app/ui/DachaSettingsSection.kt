package com.dachamate.app.ui

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.data.GardenNotificationPreferences
import com.dachamate.app.data.GardenNotificationPreferencesRules
import com.dachamate.app.data.GardenPlant
import com.dachamate.app.data.GardenReminderScheduler
import com.dachamate.app.data.GardenStore
import com.dachamate.app.ui.components.DachaPillTab
import com.dachamate.app.ui.components.DachaSectionHeader
import com.dachamate.app.ui.components.DachaSettingsGroupCard
import com.dachamate.app.ui.theme.DachaMateThemeOption
import com.dachamate.app.ui.theme.DachaMateThemes
import com.dachamate.app.ui.theme.DachaThemeMode
import com.dachamate.app.ui.theme.LocalDachaMateColors
import com.dachamate.app.ui.theme.drawDachaThemePattern
import kotlin.math.roundToInt

/**
 * Grouped, tablet-adaptive Settings screen extracted from `DachaMateApp`
 * to keep the root composable readable and safely below JVM bytecode limits.
 */
@Composable
internal fun DachaSettingsSection(
    context: Context,
    isTwoPane: Boolean,
    activeTheme: DachaMateThemeOption,
    themeMode: DachaThemeMode,
    onThemeModeChange: (DachaThemeMode) -> Unit,
    onOpenThemeGallery: () -> Unit,
    textScalePercent: Int,
    onTextScaleChange: (Int) -> Unit,
    accessibilityPreferences: SharedPreferences,
    onLanguageSelected: (String) -> Unit,
    notificationPreferences: GardenNotificationPreferences,
    onUpdateNotificationPreferences: (GardenNotificationPreferences) -> Unit,
    notificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    plants: List<GardenPlant>,
    backupStatus: String?,
    onExportGarden: () -> Unit,
    onCreateBackup: () -> Unit,
    onRequestBackupRestore: () -> Unit,
    onRequestRecovery: () -> Unit,
    onShowPrivacyStatement: () -> Unit,
    onShowAccessibilityStatement: () -> Unit,
    privacyLauncherFocusRequester: FocusRequester,
    accessibilityLauncherFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val isRussian = context.resources.configuration.locales[0].language != "en"
    val semantic = LocalDachaMateColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DachaSectionHeader(
            title = stringResource(R.string.settings_title),
            icon = Icons.Filled.Settings,
        )

        val appearanceGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.theme_section_title),
                subtitle = stringResource(R.string.theme_section_subtitle),
                icon = Icons.Filled.Palette,
            ) {
                // Active theme mini banner preview
                val pal = activeTheme.paletteFor(semantic.isDark)
                Surface(
                    onClick = onOpenThemeGallery,
                    shape = RoundedCornerShape(18.dp),
                    color = Color(pal.heroGradientStartArgb),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_theme_preview_card"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(pal.heroGradientStartArgb), Color(pal.heroGradientEndArgb)),
                                    start = Offset.Zero,
                                    end = Offset(700f, 300f),
                                ),
                            )
                            .drawBehind {
                                drawDachaThemePattern(
                                    pattern = activeTheme.pattern,
                                    primaryAccent = Color.White,
                                    secondaryAccent = Color(pal.patternSecondaryArgb),
                                    intensity = 0.72f,
                                )
                            }
                            .padding(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = activeTheme.displayName(isRussian),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = if (isRussian) activeTheme.nameEn else activeTheme.nameRu,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(activeTheme.lightPalette.primaryArgb)))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(activeTheme.darkPalette.primaryArgb)))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(pal.secondaryArgb)))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(pal.tertiaryArgb)))
                            }
                        }
                    }
                }

                // Quick Light / Dark / System selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DachaPillTab(
                        label = stringResource(R.string.theme_mode_system),
                        selectedState = themeMode == DachaThemeMode.SYSTEM,
                        onClick = { onThemeModeChange(DachaThemeMode.SYSTEM) },
                        icon = Icons.Filled.BrightnessAuto,
                        modifier = Modifier.testTag("settings_theme_mode_system"),
                    )
                    DachaPillTab(
                        label = stringResource(R.string.theme_mode_light),
                        selectedState = themeMode == DachaThemeMode.LIGHT,
                        onClick = { onThemeModeChange(DachaThemeMode.LIGHT) },
                        icon = Icons.Filled.LightMode,
                        modifier = Modifier.testTag("settings_theme_mode_light"),
                    )
                    DachaPillTab(
                        label = stringResource(R.string.theme_mode_dark),
                        selectedState = themeMode == DachaThemeMode.DARK,
                        onClick = { onThemeModeChange(DachaThemeMode.DARK) },
                        icon = Icons.Filled.DarkMode,
                        modifier = Modifier.testTag("settings_theme_mode_dark"),
                    )
                }

                Button(
                    onClick = onOpenThemeGallery,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_theme_gallery_button"),
                ) {
                    Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.theme_open_gallery, DachaMateThemes.all.size))
                }
            }
        }

        val accessibilityGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.accessibility_text_size_title),
                subtitle = stringResource(R.string.accessibility_text_size_description),
                icon = Icons.Filled.AccessibilityNew,
            ) {
                Text(
                    text = stringResource(R.string.accessibility_text_size_value, textScalePercent),
                    modifier = Modifier.testTag("accessibility_text_scale_value"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Slider(
                    value = textScalePercent.toFloat(),
                    onValueChange = { value ->
                        val updated = ((value / 5f).roundToInt() * 5).coerceIn(50, 200)
                        onTextScaleChange(updated)
                        accessibilityPreferences.edit().putInt("text_scale_percent", updated).apply()
                    },
                    valueRange = 50f..200f,
                    steps = 29,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.DirectionRight || event.key == Key.DirectionLeft)
                            ) {
                                val delta = if (event.key == Key.DirectionRight) 5 else -5
                                val updated = (textScalePercent + delta).coerceIn(50, 200)
                                onTextScaleChange(updated)
                                accessibilityPreferences.edit().putInt("text_scale_percent", updated).apply()
                                true
                            } else false
                        }
                        .semantics {
                            contentDescription = context.getString(R.string.accessibility_text_size_title)
                            stateDescription = context.getString(R.string.accessibility_text_size_value, textScalePercent)
                            progressBarRangeInfo = ProgressBarRangeInfo(textScalePercent.toFloat(), 50f..200f, 29)
                            setProgress { requested ->
                                val updated = ((requested / 5f).roundToInt() * 5).coerceIn(50, 200)
                                onTextScaleChange(updated)
                                accessibilityPreferences.edit().putInt("text_scale_percent", updated).apply()
                                true
                            }
                        }
                        .testTag("accessibility_text_scale_slider"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("50%", color = muted, style = MaterialTheme.typography.labelSmall)
                    Text("200%", color = muted, style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = {
                        onTextScaleChange(100)
                        accessibilityPreferences.edit().putInt("text_scale_percent", 100).apply()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown &&
                                (event.key == Key.Enter || event.key == Key.Spacebar)
                            ) {
                                onTextScaleChange(100)
                                accessibilityPreferences.edit().putInt("text_scale_percent", 100).apply()
                                true
                            } else false
                        }
                        .testTag("accessibility_text_scale_reset"),
                ) {
                    Text(stringResource(R.string.accessibility_text_size_reset))
                }
            }
        }

        val languageGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.language_title),
                icon = Icons.Filled.Language,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val isRussian = context.resources.configuration.locales[0].language != "en"
                    DachaPillTab(
                        label = stringResource(R.string.language_ru),
                        selectedState = isRussian,
                        onClick = { onLanguageSelected("ru-RU") },
                        showCheckWhenSelected = true,
                        modifier = Modifier.weight(1f),
                    )
                    DachaPillTab(
                        label = stringResource(R.string.language_en),
                        selectedState = !isRussian,
                        onClick = { onLanguageSelected("en-IN") },
                        showCheckWhenSelected = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        val notificationsGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.notification_categories_title),
                subtitle = stringResource(R.string.watering_reminder_explainer),
                icon = Icons.Filled.Notifications,
            ) {
                Button(
                    onClick = {
                        if (!GardenReminderScheduler.canPostNotifications(context)) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            GardenReminderScheduler.ensureChannel(context)
                            GardenReminderScheduler.scheduleAll(context, plants)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.enable_watering_reminders))
                }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_watering),
                    notificationPreferences.watering,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "WATERING", it)) }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_fertilizing),
                    notificationPreferences.fertilizing,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "FERTILIZE", it)) }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_pruning),
                    notificationPreferences.pruning,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "PRUNE", it)) }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_pests),
                    notificationPreferences.pestChecks,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "PEST_CHECK", it)) }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_harvest),
                    notificationPreferences.harvestChecks,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "HARVEST_CHECK", it)) }
                NotificationPreferenceRow(
                    stringResource(R.string.notification_category_custom),
                    notificationPreferences.customCare,
                ) { onUpdateNotificationPreferences(GardenNotificationPreferencesRules.update(notificationPreferences, "CUSTOM", it)) }
                Text(stringResource(R.string.notification_categories_hint), color = muted, style = MaterialTheme.typography.bodySmall)
            }
        }

        val dataGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.backup_title),
                subtitle = stringResource(R.string.backup_explainer),
                icon = Icons.Filled.Storage,
            ) {
                OutlinedButton(
                    onClick = onExportGarden,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.export_garden))
                }
                Button(
                    onClick = onCreateBackup,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.backup_create))
                }
                OutlinedButton(
                    onClick = onRequestBackupRestore,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.backup_restore))
                }
                backupStatus?.let { BackupStatusMessage(it) }
                if (GardenStore.hasRecoveryCopy(context)) {
                    Text(stringResource(R.string.recovery_available), color = muted)
                    Button(
                        onClick = onRequestRecovery,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(stringResource(R.string.recovery_restore))
                    }
                }
            }
        }

        val aboutGroup: @Composable () -> Unit = {
            DachaSettingsGroupCard(
                title = stringResource(R.string.about_title),
                subtitle = stringResource(R.string.data_local),
                icon = Icons.Filled.Info,
            ) {
                Text(stringResource(R.string.about_body), color = muted, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = onShowPrivacyStatement,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .focusRequester(privacyLauncherFocusRequester)
                        .focusable()
                        .testTag("privacy_statement_launcher")
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                            ) {
                                onShowPrivacyStatement()
                                true
                            } else false
                        },
                ) {
                    Text(stringResource(R.string.privacy_policy_title))
                }
                OutlinedButton(
                    onClick = onShowAccessibilityStatement,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .focusRequester(accessibilityLauncherFocusRequester)
                        .focusable()
                        .testTag("accessibility_statement_launcher")
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                            ) {
                                onShowAccessibilityStatement()
                                true
                            } else false
                        },
                ) {
                    Text(stringResource(R.string.accessibility_statement_title))
                }
                Text(
                    stringResource(R.string.version_label),
                    color = muted,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        if (isTwoPane) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    appearanceGroup()
                    accessibilityGroup()
                    languageGroup()
                    aboutGroup()
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    notificationsGroup()
                    dataGroup()
                }
            }
        } else {
            appearanceGroup()
            accessibilityGroup()
            languageGroup()
            notificationsGroup()
            dataGroup()
            aboutGroup()
        }
    }
}


@Composable
internal fun BackupStatusMessage(status: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            status,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .padding(10.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
                .testTag("backup_status_message"),
        )
    }
}
