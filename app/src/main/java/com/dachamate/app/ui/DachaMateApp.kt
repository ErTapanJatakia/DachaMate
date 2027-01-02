package com.dachamate.app.ui

import android.Manifest
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.selection.toggleable
import android.content.Intent
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Villa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.dachamate.app.ui.components.DachaEmptyStateCard
import com.dachamate.app.ui.components.DachaHeroBanner
import com.dachamate.app.ui.components.DachaMetricTile
import com.dachamate.app.ui.components.DachaPillTab
import com.dachamate.app.ui.components.DachaSectionHeader
import com.dachamate.app.ui.components.DachaSettingsGroupCard
import com.dachamate.app.ui.components.DachaStatusBadge
import com.dachamate.app.ui.layout.ProvideDachaWindowLayout
import com.dachamate.app.ui.theme.DachaMateTheme
import com.dachamate.app.ui.theme.DachaMateThemeStore
import com.dachamate.app.ui.theme.DachaMateThemes
import com.dachamate.app.ui.theme.DachaThemeAmbientBackdrop
import com.dachamate.app.ui.theme.DachaThemeMode
import com.dachamate.app.ui.theme.LocalDachaMateColors
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.layout.widthIn
import com.dachamate.app.R
import com.dachamate.app.data.GardenPlant
import com.dachamate.app.data.PlantLifecycleProgressionRules
import com.dachamate.app.data.HarvestRecord
import com.dachamate.app.data.HarvestRecordRules
import com.dachamate.app.data.HarvestRecordStore
import com.dachamate.app.data.HarvestSale
import com.dachamate.app.data.HarvestSaleStore
import com.dachamate.app.data.HarvestSaleRules
import com.dachamate.app.data.PreservationBatch
import com.dachamate.app.data.PreservationBatchRules
import com.dachamate.app.data.PreservationBatchStore
import com.dachamate.app.data.DachaPropertyRecord
import com.dachamate.app.data.DachaPropertyStore
import com.dachamate.app.data.HouseholdAsset
import com.dachamate.app.data.HouseholdAssetRules
import com.dachamate.app.data.HouseholdAssetStore
import com.dachamate.app.data.UtilityReading
import com.dachamate.app.data.UtilityReadingStore
import com.dachamate.app.data.UtilityConsumptionRules
import com.dachamate.app.data.DachaVisit
import com.dachamate.app.data.DachaVisitStore
import com.dachamate.app.data.AssetMaintenanceForecastRules
import com.dachamate.app.data.AssetMaintenanceSuggestionRules
import com.dachamate.app.data.AssetLifecycleRules
import com.dachamate.app.data.DachaTask
import com.dachamate.app.data.DachaTaskRules
import com.dachamate.app.data.DachaTaskStore
import com.dachamate.app.data.HouseholdMember
import com.dachamate.app.data.HouseholdMemberRules
import com.dachamate.app.data.HouseholdMemberStore
import com.dachamate.app.data.GardenExpense
import com.dachamate.app.data.GardenExpenseRules
import com.dachamate.app.data.GardenBudget
import com.dachamate.app.data.GardenFinanceStore
import com.dachamate.app.data.GardenPurchase
import com.dachamate.app.data.GardenPurchaseRules
import com.dachamate.app.data.GardenPurchaseStore
import com.dachamate.app.data.GardenPurchaseOrder
import com.dachamate.app.data.GardenPurchaseOrderRules
import com.dachamate.app.data.GardenPurchaseOrderStore
import com.dachamate.app.data.GardenRestockPlanItem
import com.dachamate.app.data.GardenStockMovementRules
import com.dachamate.app.data.GardenStockMovementStore
import com.dachamate.app.data.DachaRecordRules
import com.dachamate.app.data.GardenReminderScheduler
import com.dachamate.app.data.AssetBarcodeScanner
import com.dachamate.app.data.PlantPhotoStore
import com.dachamate.app.data.GardenCareEvent
import com.dachamate.app.data.GardenCareEventRules
import com.dachamate.app.data.GardenCareStore
import com.dachamate.app.data.GardenCalendarRules
import com.dachamate.app.data.GardenClimateRules
import com.dachamate.app.data.LanguageStore
import com.dachamate.app.data.GardenProfile
import com.dachamate.app.data.GardenExportFormatter
import com.dachamate.app.data.GardenExportScope
import com.dachamate.app.data.GardenAnalyticsRules
import com.dachamate.app.data.GardenStockMovement
import com.dachamate.app.data.CropOperationalCostSummary
import com.dachamate.app.data.GardenAnalyticsFormatter
import com.dachamate.app.data.GardenBackupStore
import com.dachamate.app.data.GardenCareReminder
import com.dachamate.app.data.GardenCareReminderStore
import com.dachamate.app.data.GardenNotificationPreferences
import com.dachamate.app.data.GardenNotificationPreferencesRules
import com.dachamate.app.data.GardenNotificationPreferencesStore
import com.dachamate.app.data.GardenSearchRules
import com.dachamate.app.data.WaterSupplyRecord
import com.dachamate.app.data.WaterSupplyRules
import com.dachamate.app.data.WaterSupplyStore
import com.dachamate.app.data.GreenhouseRecord
import com.dachamate.app.data.GreenhouseClimateReading
import com.dachamate.app.data.GreenhouseRules
import com.dachamate.app.data.GreenhouseStore
import com.dachamate.app.data.IrrigationSystem
import com.dachamate.app.data.IrrigationRun
import com.dachamate.app.data.IrrigationRules
import com.dachamate.app.data.IrrigationStore
import com.dachamate.app.data.CropRotationRecord
import com.dachamate.app.data.CropRotationRules
import com.dachamate.app.data.CompanionPlantingRules
import com.dachamate.app.data.CropRotationStore
import com.dachamate.app.data.GardenZone
import com.dachamate.app.data.GardenZoneRules
import com.dachamate.app.data.GardenZoneStore
import com.dachamate.app.data.GardenInfrastructureOverlay
import com.dachamate.app.data.GardenInfrastructureOverlayRules
import com.dachamate.app.data.GardenInfrastructureOverlayStore
import com.dachamate.app.data.GardenProfileStore
import com.dachamate.app.data.GardenStore
import com.dachamate.app.data.PlantGuide
import com.dachamate.app.data.PlantingCalendarRules
import com.dachamate.app.data.PlantingCalendarPlanner
import com.dachamate.app.data.PlantingPhase
import com.dachamate.app.data.PlantingTiming
import com.dachamate.app.data.PlantingRegion
import com.dachamate.app.data.GardenPlantLifecycle
import com.dachamate.app.data.PlantStageGuidanceRules
import com.dachamate.app.data.PlantFeedingKnowledgeBase
import com.dachamate.app.data.SoilProfile
import com.dachamate.app.data.SoilAssessmentRules
import com.dachamate.app.data.SoilProfileRules
import com.dachamate.app.data.SoilProfileStore
import com.dachamate.app.data.SoilProfileTrendRules
import com.dachamate.app.data.SoilTestReviewRules
import com.dachamate.app.data.SoilTestReviewStatus
import com.dachamate.app.data.SoilAmendment
import com.dachamate.app.data.SoilAmendmentRules
import com.dachamate.app.data.SoilAmendmentStore
import com.dachamate.app.data.PropertyInspection
import com.dachamate.app.data.PropertyInspectionRules
import com.dachamate.app.data.PropertyInspectionStore
import com.dachamate.app.data.StockThreshold
import com.dachamate.app.data.StockThresholdStore
import com.dachamate.app.data.LowStockRules
import com.dachamate.app.data.HarvestEstimateRules
import com.dachamate.app.data.TaskHistoryFilterRules
import com.dachamate.app.data.OfflineKnowledgeExpansion
import com.dachamate.app.ui.SoilAmendmentHistoryCard
import com.dachamate.app.ui.AddSoilAmendmentDialog
import com.dachamate.app.ui.PropertyInspectionHistoryCard
import com.dachamate.app.ui.AddPropertyInspectionDialog
import com.dachamate.app.data.PlantKnowledgeBase
import com.dachamate.app.data.PlantTemperatureKnowledgeBase
import com.dachamate.app.data.PlantProtectionGuide
import com.dachamate.app.data.PlantProtectionKnowledgeBase
import com.dachamate.app.data.GardenRecommendationRules
import com.dachamate.app.data.SeasonalChecklistBase
import com.dachamate.app.data.SeasonalChecklistStore
import com.dachamate.app.data.SeasonalChecklistRules
import com.dachamate.app.data.SeedBatch
import com.dachamate.app.data.SeedBatchRules
import com.dachamate.app.data.SeedBatchStore
import com.dachamate.app.data.WateringSchedule
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

internal const val FOREST_ARGB: Long = 0xFF1E513B
internal const val CREAM_ARGB: Long = 0xFFF7F5EC
internal const val MUTED_ARGB: Long = 0xFF5B685F
internal const val WARNING_ARGB: Long = 0xFF9A5A00
internal const val ERROR_ARGB: Long = 0xFFB3261E
internal const val ERROR_ALT_ARGB: Long = 0xFFB42318
internal const val SOFT_GREEN_SURFACE_ARGB: Long = 0xFFE5EFE7
internal const val SOFT_YELLOW_SURFACE_ARGB: Long = 0xFFFFF2CC
internal const val CONTROL_OUTLINE_ARGB: Long = FOREST_ARGB
internal const val FOCUS_INDICATOR_ARGB: Long = FOREST_ARGB
internal const val ICON_FOREGROUND_ARGB: Long = FOREST_ARGB

private val Forest: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
private val Cream: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
private val Muted: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DachaMateApp(onLanguageSelected: (String) -> Unit) {
    val context = LocalContext.current
    val accessibilityPreferences = remember {
        context.getSharedPreferences("dachamate_accessibility", Context.MODE_PRIVATE)
    }
    var selectedThemeId by rememberSaveable {
        mutableStateOf(DachaMateThemeStore.loadThemeId(context))
    }
    var selectedThemeModeId by rememberSaveable {
        mutableStateOf(DachaMateThemeStore.loadThemeMode(context).id)
    }
    var showThemeGallery by rememberSaveable { mutableStateOf(false) }
    val activeTheme = remember(selectedThemeId) { DachaMateThemes.resolve(selectedThemeId) }
    val activeThemeMode = remember(selectedThemeModeId) { DachaThemeMode.fromId(selectedThemeModeId) }
    var textScalePercent by rememberSaveable {
        mutableIntStateOf(accessibilityPreferences.getInt("text_scale_percent", 100).coerceIn(50, 200))
    }
    var showPrivacyStatement by rememberSaveable { mutableStateOf(false) }
    var showAccessibilityStatement by rememberSaveable { mutableStateOf(false) }
    val privacyLauncherFocusRequester = remember { FocusRequester() }
    val accessibilityLauncherFocusRequester = remember { FocusRequester() }
    var settingsDialogFocusTarget by remember { mutableStateOf<String?>(null) }
    var plants by remember { mutableStateOf(GardenStore.load(context)) }
    var careEvents by remember { mutableStateOf(GardenCareStore.load(context)) }
    var showCareEventDialog by remember { mutableStateOf(false) }
    var showProtectionLogDialog by remember { mutableStateOf(false) }
    var gardens by remember { mutableStateOf(GardenProfileStore.load(context)) }
    var zones by remember { mutableStateOf(GardenZoneStore.load(context)) }
    var infrastructureOverlays by remember { mutableStateOf(GardenInfrastructureOverlayStore.load(context)) }
    var showAddZoneDialog by remember { mutableStateOf(false) }
    var gardenViewMode by rememberSaveable { mutableStateOf("LIST") }
    var selectedGardenId by remember { mutableStateOf(GardenProfileStore.getSelectedGardenId(context, gardens)) }
    var showGardenManager by remember { mutableStateOf(false) }
    var showAddGardenDialog by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var globalSearchQuery by rememberSaveable { mutableStateOf("") }
    var libraryQuery by rememberSaveable { mutableStateOf("") }
    var knowledgeTopic by rememberSaveable { mutableStateOf("ALL") }
    var libraryMode by rememberSaveable { mutableStateOf("GUIDE") }
    var plantingRegion by rememberSaveable { mutableStateOf(PlantingRegion.CENTRAL_RUSSIA.name) }
    var agendaHorizonDays by rememberSaveable { mutableStateOf(30) }
    var selectedSeason by rememberSaveable { mutableStateOf(SeasonalChecklistBase.currentSeason()) }
    val checklistYear = LocalDate.now().year
    var completedTaskIds by remember(selectedGardenId, checklistYear) { mutableStateOf(SeasonalChecklistStore.loadCompleted(context, selectedGardenId, checklistYear)) }
    var seedBatches by remember { mutableStateOf(SeedBatchStore.load(context)) }
    var soilProfiles by remember { mutableStateOf(SoilProfileStore.load(context)) }
    var soilReviewIntervalDays by rememberSaveable {
        mutableStateOf(context.getSharedPreferences("dachamate_soil_profiles", Context.MODE_PRIVATE)
            .getInt("soil_review_interval_days", SoilTestReviewRules.DEFAULT_REVIEW_INTERVAL_DAYS.toInt())
            .coerceIn(SoilTestReviewRules.MIN_REVIEW_INTERVAL_DAYS.toInt(), SoilTestReviewRules.MAX_REVIEW_INTERVAL_DAYS.toInt()).toString())
    }
    var soilAmendments by remember { mutableStateOf(SoilAmendmentStore.load(context)) }
    var selectedSoilProfile by remember { mutableStateOf<SoilProfile?>(null) }
    var soilProfileBeingEdited by remember { mutableStateOf<SoilProfile?>(null) }
    var soilProfilePendingDeletion by remember { mutableStateOf<SoilProfile?>(null) }
    var harvestRecords by remember { mutableStateOf(HarvestRecordStore.load(context)) }
    var harvestSales by remember { mutableStateOf(HarvestSaleStore.load(context)) }
    var preservationBatches by remember { mutableStateOf(PreservationBatchStore.load(context)) }
    var preservationBatchBeingEdited by remember { mutableStateOf<PreservationBatch?>(null) }
    var preservationBatchPendingDeletion by remember { mutableStateOf<PreservationBatch?>(null) }
    var preservationBatchPendingConversion by remember { mutableStateOf<PreservationBatch?>(null) }
    var propertyRecords by remember { mutableStateOf(DachaPropertyStore.load(context)) }
    var propertyInspections by remember { mutableStateOf(PropertyInspectionStore.load(context)) }
    var selectedPropertyRecord by remember { mutableStateOf<DachaPropertyRecord?>(null) }
    var propertyInspectionPendingDeletion by remember { mutableStateOf<PropertyInspection?>(null) }
    var householdAssets by remember { mutableStateOf(HouseholdAssetStore.load(context)) }
    var utilityReadings by remember { mutableStateOf(UtilityReadingStore.load(context)) }
    var waterSupplyRecords by remember { mutableStateOf(WaterSupplyStore.load(context)) }
    var greenhouses by remember { mutableStateOf(GreenhouseStore.loadGreenhouses(context)) }
    var greenhouseReadings by remember { mutableStateOf(GreenhouseStore.loadReadings(context)) }
    var irrigationSystems by remember { mutableStateOf(IrrigationStore.loadSystems(context)) }
    var irrigationRuns by remember { mutableStateOf(IrrigationStore.loadRuns(context)) }
    var dachaVisits by remember { mutableStateOf(DachaVisitStore.load(context)) }
    var dachaTasks by remember { mutableStateOf(DachaTaskStore.load(context)) }
    var householdMembers by remember { mutableStateOf(HouseholdMemberStore.load(context)) }
    var showHouseholdMemberDialog by remember { mutableStateOf(false) }
    var memberBeingEdited by remember { mutableStateOf<HouseholdMember?>(null) }
    var memberPendingDeletion by remember { mutableStateOf<HouseholdMember?>(null) }
    var gardenExpenses by remember { mutableStateOf(GardenFinanceStore.loadExpenses(context)) }
    var gardenPurchases by remember { mutableStateOf(GardenPurchaseStore.load(context)) }
    var purchaseOrders by remember { mutableStateOf(GardenPurchaseOrderStore.load(context)) }
    var purchaseOrderDraftPlan by remember { mutableStateOf<List<GardenRestockPlanItem>?>(null) }
    var stockThresholds by remember { mutableStateOf(StockThresholdStore.load(context)) }
    var stockThresholdDrafts by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var maintenanceStatusFilter by rememberSaveable { mutableStateOf("ALL") }
    var taskHistoryCategory by rememberSaveable { mutableStateOf("") }
    var taskHistoryFrom by rememberSaveable { mutableStateOf("") }
    var taskHistoryThrough by rememberSaveable { mutableStateOf("") }
    var stockMovements by remember { mutableStateOf(GardenStockMovementStore.ensureOpeningBalances(context, gardenPurchases)) }
    var purchasePendingConsumption by remember { mutableStateOf<GardenPurchase?>(null) }
    var cropRotationRecords by remember { mutableStateOf(CropRotationStore.load(context)) }
    var showCropRotationDialog by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var taskDialogInitialTitle by remember { mutableStateOf("") }
    var taskDialogInitialCategory by remember { mutableStateOf("PROPERTY") }
    var taskDialogInitialNotes by remember { mutableStateOf("") }
    var taskDialogInitialDueDate by remember { mutableStateOf("") }
    var taskDialogLinkedAssetId by remember { mutableStateOf("") }
    var taskBeingEdited by remember { mutableStateOf<DachaTask?>(null) }
    var taskPendingDeletion by remember { mutableStateOf<DachaTask?>(null) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var purchasePendingUpdate by remember { mutableStateOf<GardenPurchase?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var dachaMode by rememberSaveable { mutableStateOf("PROPERTY") }
    var showPropertyDialog by remember { mutableStateOf(false) }
    var showAssetDialog by remember { mutableStateOf(false) }
    var assetBeingEdited by remember { mutableStateOf<HouseholdAsset?>(null) }
    var assetPendingDeletion by remember { mutableStateOf<HouseholdAsset?>(null) }
    var showUtilityDialog by remember { mutableStateOf(false) }
    var showWaterSupplyDialog by remember { mutableStateOf(false) }
    var waterSupplyPendingUpdate by remember { mutableStateOf<WaterSupplyRecord?>(null) }
    var showGreenhouseDialog by remember { mutableStateOf(false) }
    var greenhousePendingReading by remember { mutableStateOf<GreenhouseRecord?>(null) }
    var showIrrigationSystemDialog by remember { mutableStateOf(false) }
    var irrigationPendingRun by remember { mutableStateOf<IrrigationSystem?>(null) }
    var showVisitDialog by remember { mutableStateOf(false) }
    var showHarvestDialog by remember { mutableStateOf(false) }
    var showPreservationDialog by remember { mutableStateOf(false) }
    var harvestPendingUpdate by remember { mutableStateOf<HarvestRecord?>(null) }
    var harvestPendingSale by remember { mutableStateOf<HarvestRecord?>(null) }
    var showSoilProfileDialog by remember { mutableStateOf(false) }
    var showSeedBatchDialog by remember { mutableStateOf(false) }
    var batchPendingGermination by remember { mutableStateOf<SeedBatch?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(showPrivacyStatement, showAccessibilityStatement, settingsDialogFocusTarget, selectedTab) {
        if (!showPrivacyStatement && !showAccessibilityStatement && settingsDialogFocusTarget != null && selectedTab == 5) {
            // Dialog content is hosted in a separate window. Retry focus restoration
            // across layout frames so the launcher is reattached after that window closes.
            repeat(4) {
                androidx.compose.runtime.withFrameNanos { }
                if (settingsDialogFocusTarget == "privacy") {
                    privacyLauncherFocusRequester.requestFocus()
                } else {
                    accessibilityLauncherFocusRequester.requestFocus()
                }
            }
            settingsDialogFocusTarget = null
        }
    }
    var showLaunchOverlay by rememberSaveable { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var recoveryFailed by remember { mutableStateOf(false) }
    var showBackupRestoreConfirm by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var careReminders by remember { mutableStateOf(GardenCareReminderStore.load(context)) }
    var notificationPreferences by remember { mutableStateOf(GardenNotificationPreferencesStore.load(context)) }
    var showCareReminderDialog by remember { mutableStateOf(false) }
    var plantPendingRemoval by remember { mutableStateOf<GardenPlant?>(null) }
    var plantPendingPlacement by remember { mutableStateOf<GardenPlant?>(null) }
    var plantPendingPhoto by remember { mutableStateOf<GardenPlant?>(null) }
    var assetPendingPhoto by remember { mutableStateOf<HouseholdAsset?>(null) }
    var plantPendingLifecycle by remember { mutableStateOf<GardenPlant?>(null) }

    fun updatePlants(updated: List<GardenPlant>) {
        val updatedIds = updated.map { it.id }.toSet()
        plants.filter { it.id !in updatedIds }.forEach { GardenReminderScheduler.cancel(context, it.id) }
        plants = updated
        GardenStore.save(context, updated)
        GardenReminderScheduler.scheduleAll(context, updated)
    }

    fun updateNotificationPreferences(updated: GardenNotificationPreferences) {
        notificationPreferences = GardenNotificationPreferencesStore.save(context, updated)
        GardenReminderScheduler.scheduleAll(context, plants)
    }

    LaunchedEffect(Unit) {
        GardenReminderScheduler.scheduleAll(context, plants)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) GardenReminderScheduler.scheduleAll(context, plants)
    }

    // Stage the selected-garden report privately while the Android document picker is open.
    val gardenExportStagingDirectory = java.io.File(context.noBackupFilesDir, "pending-garden-exports")
    var pendingGardenExportPath by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        com.dachamate.app.data.GardenExportDocument.pruneStale(gardenExportStagingDirectory)
    }
    val gardenExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        val stagedPath = pendingGardenExportPath
        pendingGardenExportPath = null
        val stagedReport = stagedPath?.let { java.io.File(it) }
        try {
            if (uri != null && stagedReport != null) {
                backupStatus = runCatching {
                    require(com.dachamate.app.data.GardenExportDocument.isStagedFile(gardenExportStagingDirectory, stagedReport)) {
                        "The staged export is no longer available"
                    }
                    context.contentResolver.openOutputStream(uri)?.use {
                        com.dachamate.app.data.GardenExportDocument.write(stagedReport, it)
                    } ?: throw IllegalStateException("Unable to write export")
                    context.getString(R.string.garden_export_saved)
                }.getOrElse { error ->
                    context.getString(R.string.backup_failed, error.message ?: "Unknown error")
                }
            }
        } finally {
            stagedReport?.takeIf {
                com.dachamate.app.data.GardenExportDocument.isStagedFile(gardenExportStagingDirectory, it)
            }?.delete()
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            backupStatus = runCatching {
                val bytes = GardenBackupStore.createBackup(context)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: throw IllegalStateException("Unable to write backup file")
                context.getString(R.string.backup_created, bytes.size / 1024)
            }.getOrElse { error ->
                context.getString(R.string.backup_failed, error.message ?: "Unknown error")
            }
        }
    }
    val backupRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val restored = context.contentResolver.openInputStream(uri)?.use {
                    GardenBackupStore.restoreBackup(context, it)
                } ?: throw IllegalStateException("Unable to read backup file")
                backupStatus = context.getString(R.string.backup_restored, restored)
                onLanguageSelected(com.dachamate.app.data.LanguageStore.getLanguageTag(context))
            }.onFailure { error ->
                backupStatus = context.getString(R.string.backup_failed, error.message ?: "Unknown error")
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val pendingPlant = plantPendingPhoto
        if (uri != null && pendingPlant != null) {
            val fileName = PlantPhotoStore.copyToAppStorage(context, uri, pendingPlant.id)
            if (fileName != null) {
                updatePlants(plants.map { if (it.id == pendingPlant.id) it.copy(photoFileName = fileName) else it })
            }
        }
        plantPendingPhoto = null
    }

    val assetPhotoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val pendingAsset = assetPendingPhoto
        if (uri != null && pendingAsset != null) {
            val fileName = PlantPhotoStore.copyToAppStorage(context, uri, "asset-${pendingAsset.id}")
            if (fileName != null) {
                householdAssets = householdAssets.map {
                    if (it.id == pendingAsset.id && it.gardenId == pendingAsset.gardenId) it.copy(photoFileName = fileName) else it
                }
                HouseholdAssetStore.save(context, householdAssets)
            }
        }
        assetPendingPhoto = null
    }

    val gardenPlants = plants.filter { it.gardenId == selectedGardenId }
    val gardenZones = zones.filter { it.gardenId == selectedGardenId }

    fun selectGarden(id: String) {
        selectedGardenId = id
        GardenProfileStore.setSelectedGardenId(context, id)
        searchQuery = ""
    }

    fun addZone(name: String, type: String) {
        val cleanName = name.trim().take(40)
        if (cleanName.isNotBlank() && gardenZones.none { it.name.equals(cleanName, ignoreCase = true) }) {
            zones = zones + GardenZone(gardenId = selectedGardenId, name = cleanName, type = type)
            GardenZoneStore.save(context, zones)
        }
    }

    fun saveInfrastructureOverlay(overlay: GardenInfrastructureOverlay) {
        infrastructureOverlays = GardenInfrastructureOverlayRules.upsert(infrastructureOverlays, overlay)
        GardenInfrastructureOverlayStore.save(context, infrastructureOverlays)
    }

    fun removeInfrastructureOverlay(overlayId: String) {
        infrastructureOverlays = GardenInfrastructureOverlayRules.remove(infrastructureOverlays, selectedGardenId, overlayId)
        GardenInfrastructureOverlayStore.save(context, infrastructureOverlays)
    }

    fun addGarden(name: String) {
        val cleanName = name.trim().take(40)
        if (cleanName.isNotBlank()) {
            val profile = GardenProfile(name = cleanName)
            gardens = gardens + profile
            GardenProfileStore.save(context, gardens)
            selectGarden(profile.id)
        }
    }

    val activeNavigationIcons = listOf(
        Icons.Filled.Home,
        Icons.Filled.LocalFlorist,
        Icons.Filled.WaterDrop,
        Icons.Filled.History,
        Icons.AutoMirrored.Filled.MenuBook,
        Icons.Filled.Settings,
    )
    val inactiveNavigationIcons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.LocalFlorist,
        Icons.Outlined.WaterDrop,
        Icons.Outlined.History,
        Icons.AutoMirrored.Outlined.MenuBook,
        Icons.Outlined.Settings,
    )
    val labels = listOf(
        stringResource(R.string.nav_home),
        stringResource(R.string.nav_garden),
        stringResource(R.string.nav_calendar),
        stringResource(R.string.nav_journal),
        stringResource(R.string.nav_library),
        stringResource(R.string.nav_settings),
    )

    BackHandler(enabled = !showLaunchOverlay && (selectedTab != 0 || libraryMode != "GUIDE" || dachaMode != "PROPERTY" || gardenViewMode != "LIST")) {
        when {
            selectedTab == 4 && libraryMode == "DACHA" && dachaMode != "PROPERTY" -> dachaMode = "PROPERTY"
            selectedTab == 4 && libraryMode != "GUIDE" -> libraryMode = "GUIDE"
            selectedTab == 1 && gardenViewMode != "LIST" -> gardenViewMode = "LIST"
            selectedTab != 0 -> selectedTab = 0
        }
    }

    DachaMateTheme(
        themeOption = activeTheme,
        themeMode = activeThemeMode,
        textScalePercent = textScalePercent,
    ) {
        ProvideDachaWindowLayout { windowLayout ->
        // Compact windows use a modal drawer so navigation never consumes the content width.
        // Medium and expanded windows retain the persistent rail.
        val useRail = windowLayout.widthClass.useNavigationRail
        val currentGardenName = gardens.firstOrNull { it.id == selectedGardenId }?.name.orEmpty()
        val dueWaterCount = gardenPlants.count { it.nextWateringEpochDay <= LocalDate.now().toEpochDay() }
        val distinctBedsCount = gardenPlants.map { it.bed.trim() }.filter { it.isNotBlank() }.distinct().size
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!useRail) Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 1.dp,
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(4.dp)
                                    .testTag("top_safe_anchor"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.mipmap.dachamate_logo),
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "DachaMate",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    labels[selectedTab],
                                    modifier = Modifier.testTag("selected_destination_title"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier.windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bottom_navigation_bar"),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            labels.forEachIndexed { index, label ->
                                val isSelected = selectedTab == index
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .focusable()
                                        .onPreviewKeyEvent { event ->
                                            if (event.type == KeyEventType.KeyUp &&
                                                (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                            ) {
                                                selectedTab = index
                                                true
                                            } else false
                                        }
                                        .clickable(role = Role.Tab) { selectedTab = index }
                                        .semantics {
                                            selected = isSelected
                                            contentDescription = label
                                        }
                                        .testTag("bottom_navigation_$index")
                                        .padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) activeNavigationIcons[index] else inactiveNavigationIcons[index],
                                        contentDescription = null,
                                    )

                                }
                            }
                        }
                    }
                }
            },
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (useRail) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(5.dp)
                                            .testTag("top_safe_anchor"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Image(
                                            painter = painterResource(R.mipmap.dachamate_logo),
                                            contentDescription = stringResource(R.string.app_name),
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Text(
                                        "DachaMate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            },
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .testTag("navigation_rail"),
                        ) {
                            labels.forEachIndexed { index, label ->
                                val isSelected = selectedTab == index
                                NavigationRailItem(
                                    modifier = Modifier.testTag("bottom_navigation_$index"),
                                    selected = isSelected,
                                    onClick = { selectedTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) activeNavigationIcons[index] else inactiveNavigationIcons[index],
                                            contentDescription = null,
                                        )
                                    },
                                    label = {
                                        Text(
                                            label,
                                            maxLines = 1,
                                            softWrap = false,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                    )
                }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .imePadding()
                    .testTag("app_main_content"),
                contentAlignment = Alignment.TopCenter,
            ) {
                DachaThemeAmbientBackdrop(
                    themeOption = activeTheme,
                    isDark = LocalDachaMateColors.current.isDark,
                )
                Column(
                    Modifier
                        .widthIn(max = windowLayout.widthClass.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = windowLayout.widthClass.horizontalPadding,
                            vertical = 16.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_selector_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    gardens.forEach { garden ->
                        DachaPillTab(
                            label = garden.name,
                            selectedState = garden.id == selectedGardenId,
                            onClick = { selectGarden(garden.id) },
                            icon = Icons.Filled.Eco,
                            showCheckWhenSelected = true,
                        )
                    }
                    OutlinedButton(
                        onClick = { showGardenManager = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.manage_gardens))
                    }
                }
                when (selectedTab) {
                    0 -> {
                        val searchResults = if (globalSearchQuery.isNotBlank()) {
                            GardenSearchRules.search(
                                query = globalSearchQuery,
                                gardenId = selectedGardenId,
                                plants = plants,
                                zones = zones,
                                careEvents = careEvents,
                                seeds = seedBatches,
                                soilProfiles = soilProfiles,
                                harvestRecords = harvestRecords,
                                propertyRecords = propertyRecords,
                                householdAssets = householdAssets,
                                utilityReadings = utilityReadings,
                                visits = dachaVisits,
                                tasks = dachaTasks,
                                expenses = gardenExpenses,
                                rotationRecords = cropRotationRecords,
                                careReminders = careReminders,
                                waterSupplies = waterSupplyRecords,
                                greenhouses = greenhouses,
                                climateReadings = greenhouseReadings,
                                irrigationSystems = irrigationSystems,
                                irrigationRuns = irrigationRuns,
                                purchases = gardenPurchases,
                            )
                        } else {
                            emptyList()
                        }
                        DachaHomeSection(
                            currentGardenName = currentGardenName,
                            gardenPlants = gardenPlants,
                            dueWaterCount = dueWaterCount,
                            distinctBedsCount = distinctBedsCount,
                            globalSearchQuery = globalSearchQuery,
                            onGlobalSearchQueryChange = { globalSearchQuery = it },
                            searchResults = searchResults,
                            isTwoPane = windowLayout.isTwoPaneCandidate,
                            onAddPlant = { showAddDialog = true },
                            plantCard = { plant ->
                                PlantRow(
                                    plant = plant,
                                    onWater = {
                                        updatePlants(markWatered(plants, plant.id))
                                        careEvents = GardenCareStore.append(
                                            context,
                                            GardenCareEvent(
                                                gardenId = selectedGardenId,
                                                plantId = plant.id,
                                                plantName = plant.name,
                                                type = "WATERED",
                                            ),
                                        )
                                    },
                                    onRemove = null,
                                )
                            },
                            emptyState = { EmptyState() },
                        )
                    }
                    1 -> {
                        DachaSectionHeader(
                            title = stringResource(R.string.garden_title),
                            subtitle = stringResource(R.string.garden_subtitle),
                            icon = Icons.Filled.LocalFlorist,
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("garden_view_mode_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DachaPillTab(
                                label = stringResource(R.string.garden_list_view),
                                selectedState = gardenViewMode == "LIST",
                                onClick = { gardenViewMode = "LIST" },
                                icon = Icons.AutoMirrored.Filled.ViewList,
                            )
                            DachaPillTab(
                                label = stringResource(R.string.garden_planner_view),
                                selectedState = gardenViewMode == "PLANNER",
                                onClick = { gardenViewMode = "PLANNER" },
                                icon = Icons.Filled.GridView,
                            )
                            OutlinedButton(
                                onClick = { showAddZoneDialog = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.garden_add_zone))
                            }
                        }
                        if (gardenViewMode == "PLANNER") {
                            GardenPlanner(
                                zones = gardenZones,
                                plants = gardenPlants,
                                overlays = infrastructureOverlays.filter { it.gardenId == selectedGardenId },
                                onPosition = { plantPendingPlacement = it },
                                onMove = { plant, zoneId, x, y ->
                                    updatePlants(plants.map { if (it.id == plant.id && it.gardenId == selectedGardenId) it.copy(zoneId = zoneId, positionX = x, positionY = y) else it })
                                },
                                onAddOverlay = ::saveInfrastructureOverlay,
                                onRemoveOverlay = ::removeInfrastructureOverlay,
                            )
                        } else {
                            if (gardenPlants.isEmpty()) EmptyState()
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cancel))
                                        }
                                    }
                                },
                                label = { Text(stringResource(R.string.search_plants)) },
                                singleLine = true,
                            )
                            val visiblePlants = gardenPlants.filter {
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.variety.contains(searchQuery, ignoreCase = true) ||
                                    it.bed.contains(searchQuery, ignoreCase = true)
                            }
                            val onPlantWater: (GardenPlant) -> Unit = { plant ->
                                updatePlants(markWatered(plants, plant.id))
                                careEvents = GardenCareStore.append(
                                    context,
                                    GardenCareEvent(
                                        gardenId = selectedGardenId,
                                        plantId = plant.id,
                                        plantName = plant.name,
                                        type = "WATERED",
                                    ),
                                )
                            }
                            if (windowLayout.isTwoPaneCandidate && visiblePlants.size > 1) {
                                visiblePlants.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        pair.forEach { plant ->
                                            Box(Modifier.weight(1f)) {
                                                PlantRow(
                                                    plant = plant,
                                                    onWater = { onPlantWater(plant) },
                                                    onRemove = { plantPendingRemoval = plant },
                                                    onPosition = { plantPendingPlacement = plant },
                                                    onPhoto = {
                                                        plantPendingPhoto = plant
                                                        photoPickerLauncher.launch("image/*")
                                                    },
                                                    careHistory = careEvents.filter { it.plantId == plant.id && it.type in setOf("LIFECYCLE_STAGE", "HARVESTED") }.sortedWith(compareByDescending<GardenCareEvent> { it.epochDay }.thenByDescending { it.id }),
                                                    onStageChange = { plantPendingLifecycle = plant },
                                                )
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                visiblePlants.forEach { plant ->
                                    PlantRow(
                                        plant = plant,
                                        onWater = { onPlantWater(plant) },
                                        onRemove = { plantPendingRemoval = plant },
                                        onPosition = { plantPendingPlacement = plant },
                                        onPhoto = {
                                            plantPendingPhoto = plant
                                            photoPickerLauncher.launch("image/*")
                                        },
                                        careHistory = careEvents.filter { it.plantId == plant.id && it.type in setOf("LIFECYCLE_STAGE", "HARVESTED") }.sortedWith(compareByDescending<GardenCareEvent> { it.epochDay }.thenByDescending { it.id }),
                                        onStageChange = { plantPendingLifecycle = plant },
                                    )
                                }
                            }
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.add_plant))
                            }
                        }
                    }
                    2 -> {
                        DachaSectionHeader(
                            title = stringResource(R.string.watering_title),
                            subtitle = stringResource(R.string.watering_subtitle),
                            icon = Icons.Filled.WaterDrop,
                        )
                        WateringCalendar(
                            plants = gardenPlants,
                            onWater = { plant ->
                                updatePlants(markWatered(plants, plant.id))
                                careEvents = GardenCareStore.append(
                                    context,
                                    GardenCareEvent(
                                        gardenId = selectedGardenId,
                                        plantId = plant.id,
                                        plantName = plant.name,
                                        type = "WATERED",
                                    ),
                                )
                            },
                        )
                        val agendaStart = LocalDate.now().toEpochDay()
                        val agendaRegion = PlantingRegion.values().firstOrNull { it.name == plantingRegion }
                            ?: PlantingRegion.CENTRAL_RUSSIA
                        val agenda = GardenCalendarRules.agendaForGarden(
                            selectedGardenId,
                            gardenPlants,
                            careReminders,
                            dachaTasks,
                            irrigationSystems,
                            agendaStart,
                            agendaStart + agendaHorizonDays.toLong() - 1L,
                            plantingRegion = agendaRegion,
                            plantingCropIds = gardenPlants.map { it.name },
                            plantingPhases = listOf(PlantingPhase.INDOOR_SOWING, PlantingPhase.OUTDOOR_PLANTING),
                            languageTag = if (context.resources.configuration.locales[0].language == "en") "en-IN" else "ru-RU",
                        )
                        Text(stringResource(R.string.calendar_agenda_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Forest)
                        Text(
                            if (context.resources.configuration.locales[0].language == "en") "Planning horizon" else "Горизонт планирования",
                            color = Muted, style = MaterialTheme.typography.labelSmall,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().testTag("calendar_horizon_filters"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf(30, 90, 180, 365).forEach { days ->
                                FilterChip(
                                    selected = agendaHorizonDays == days,
                                    onClick = { agendaHorizonDays = days },
                                    label = {
                                        Text(
                                            if (context.resources.configuration.locales[0].language == "en") "$days days"
                                            else "$days дн.",
                                        )
                                    },
                                )
                            }
                        }
                        val agendaSummary = GardenCalendarRules.agendaSummary(agenda)
                        if (agenda.isNotEmpty()) {
                            Text(
                                stringResource(
                                    R.string.calendar_agenda_summary,
                                    agendaSummary.total,
                                    agendaSummary.activeDays,
                                    agendaSummary.watering,
                                    agendaSummary.harvest,
                                    agendaSummary.care,
                                    agendaSummary.tasks,
                                    agendaSummary.irrigation,
                                    agendaSummary.planting,
                                ),
                                color = Muted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (agenda.isEmpty()) Text(stringResource(R.string.calendar_agenda_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                        agenda.groupBy { it.epochDay }.forEach { (day, entries) ->
                            Text(LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("EEE, d MMM", context.resources.configuration.locales[0])), fontWeight = FontWeight.SemiBold, color = Forest)
                            entries.forEach { entry ->
                                val kindLabel = when (entry.kind) {
                                    "WATERING" -> stringResource(R.string.calendar_agenda_watering)
                                    "HARVEST" -> stringResource(R.string.calendar_agenda_harvest)
                                    "CARE" -> stringResource(R.string.calendar_agenda_care)
                                    "TASK" -> stringResource(R.string.calendar_agenda_task)
                                    "PLANTING" -> if (context.resources.configuration.locales[0].language == "en") "Planting window" else "Посадочный период"
                                    else -> stringResource(R.string.calendar_agenda_irrigation)
                                }
                                Text(if (entry.detail.isBlank()) "$kindLabel · ${entry.title}" else "$kindLabel · ${entry.title} · ${entry.detail}", color = Muted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text(stringResource(R.string.care_reminders_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Forest)
                        Text(stringResource(R.string.care_reminders_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { showCareReminderDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.care_add_reminder))
                        }
                        val gardenReminders = careReminders.filter { it.gardenId == selectedGardenId }.sortedBy { it.dueEpochDay }
                        if (gardenReminders.isEmpty()) Text(stringResource(R.string.care_reminders_empty), color = Muted)
                        gardenReminders.forEach { reminder ->
                            CareReminderRow(reminder) {
                                GardenReminderScheduler.cancelCareReminder(context, reminder.id)
                                careReminders = GardenCareReminderStore.save(context, careReminders.filterNot { it.id == reminder.id })
                            }
                        }
                    }
                    3 -> {
                        DachaSectionHeader(
                            title = stringResource(R.string.nav_journal),
                            subtitle = stringResource(R.string.journal_subtitle),
                            icon = Icons.Filled.History,
                        )
                        Button(
                            onClick = { showCareEventDialog = true },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.add_journal_entry))
                        }
                        val gardenEvents = careEvents.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.epochDay }
                        if (gardenEvents.isEmpty()) {
                            DachaEmptyStateCard(
                                icon = Icons.AutoMirrored.Filled.EventNote,
                                title = stringResource(R.string.nav_journal),
                                body = stringResource(R.string.journal_empty),
                            )
                        } else {
                            gardenEvents.forEach { event -> CareEventRow(event) }
                        }
                    }
                    4 -> {
                        val languageTag = if (context.resources.configuration.locales[0].language == "en") "en-IN" else "ru-RU"
                        val libraryTabs = listOf(
                            Triple("GUIDE", R.string.library_short, Icons.AutoMirrored.Filled.MenuBook),
                            Triple("SEEDS", R.string.seed_bank_short, Icons.Filled.Spa),
                            Triple("PROTECTION", R.string.protection_short, Icons.Filled.BugReport),
                            Triple("SEASONAL", R.string.seasonal_short, Icons.Filled.CalendarMonth),
                            Triple("SOIL", R.string.soil_short, Icons.Filled.Layers),
                            Triple("HARVEST", R.string.harvest_short, Icons.Filled.Agriculture),
                            Triple("DACHA", R.string.dacha_short, Icons.Filled.Villa),
                            Triple("ROTATION", R.string.rotation_short, Icons.Filled.SwapHoriz),
                            Triple("GREENHOUSE", R.string.greenhouse_short, Icons.Filled.WbSunny),
                            Triple("IRRIGATION", R.string.irrigation_short, Icons.Filled.WaterDrop),
                            Triple("ANALYTICS", R.string.analytics_short, Icons.Filled.BarChart),
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().testTag("library_category_filters"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            libraryTabs.forEach { (key, labelRes, tabIcon) ->
                                DachaPillTab(
                                    label = stringResource(labelRes),
                                    selectedState = libraryMode == key,
                                    onClick = { libraryMode = key },
                                    icon = tabIcon,
                                    modifier = Modifier.testTag("library_category_$key"),
                                )
                            }
                        }
                        when (libraryMode) {
                            "GUIDE" -> {
                                val gardenRecommendations = GardenRecommendationRules.forGarden(
                                    plants = plants,
                                    reminders = careReminders,
                                    gardenId = selectedGardenId,
                                    todayEpochDay = LocalDate.now().toEpochDay(),
                                ).take(5)
                                if (gardenRecommendations.isNotEmpty()) {
                                    Text(
                                        if (languageTag == "en-IN") "Recommendations for your garden" else "Рекомендации для вашего сада",
                                        color = Forest,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    gardenRecommendations.forEach { recommendation ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    if (languageTag == "en-IN") recommendation.titleEn else recommendation.titleRu,
                                                    color = Forest,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Text(
                                                    if (languageTag == "en-IN") recommendation.detailEn else recommendation.detailRu,
                                                    color = Muted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(stringResource(R.string.library_subtitle), color = Muted)
                                OutlinedTextField(
                                    value = libraryQuery,
                                    onValueChange = { libraryQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text(stringResource(R.string.library_search)) },
                                    singleLine = true,
                                )
                                val selectedPlantingRegion = PlantingRegion.values().firstOrNull { it.name == plantingRegion }
                                    ?: PlantingRegion.CENTRAL_RUSSIA
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().testTag("planting_region_filters"),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    PlantingCalendarRules.regions.forEach { region ->
                                        TextButton(onClick = { plantingRegion = region.name }) {
                                            Text(
                                                PlantingCalendarRules.regionLabel(region, languageTag),
                                                color = if (selectedPlantingRegion == region) Forest else Muted,
                                            )
                                        }
                                    }
                                }
                                Text(stringResource(R.string.library_region_note), color = Muted, style = MaterialTheme.typography.bodySmall)
                                val matchingPlantGuides = PlantKnowledgeBase.search(libraryQuery, languageTag)
                                Text(stringResource(R.string.library_results_count, matchingPlantGuides.size), color = Muted, style = MaterialTheme.typography.labelSmall)
                                if (matchingPlantGuides.isEmpty()) {
                                    Text(stringResource(R.string.library_no_results), color = Muted, style = MaterialTheme.typography.bodyMedium)
                                } else {
                                    matchingPlantGuides.forEach { guide ->
                                        PlantGuideCard(guide, languageTag, selectedPlantingRegion)
                                    }
                                }
                                Text(if (languageTag == "en-IN") "Specialist offline notes" else "Специализированные офлайн-заметки", fontWeight = FontWeight.SemiBold, color = Forest)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().testTag("offline_topic_filters"),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    val topicFilters = listOf("ALL") + OfflineKnowledgeExpansion.topics()
                                    topicFilters.forEach { topic ->
                                        val label = when (topic) {
                                            "ALL" -> if (languageTag == "en-IN") "All" else "Все"
                                            "NUTRIENT" -> if (languageTag == "en-IN") "Nutrients" else "Питание"
                                            "DISORDER" -> if (languageTag == "en-IN") "Disorders" else "Нарушения"
                                            "DISEASE" -> if (languageTag == "en-IN") "Diseases" else "Болезни"
                                            "PEST" -> if (languageTag == "en-IN") "Pests" else "Вредители"
                                            "GROWING" -> if (languageTag == "en-IN") "Growing" else "Выращивание"
                                            "SEEDS" -> if (languageTag == "en-IN") "Seeds" else "Семена"
                                            "WATER" -> if (languageTag == "en-IN") "Water" else "Полив"
                                            "SOIL" -> if (languageTag == "en-IN") "Soil" else "Почва"
                                            "SEEDLINGS" -> if (languageTag == "en-IN") "Seedlings" else "Рассада"
                                            "CLIMATE" -> if (languageTag == "en-IN") "Climate" else "Климат"
                                            else -> topic
                                        }
                                        val count = OfflineKnowledgeExpansion.search("", topic).size
                                        TextButton(onClick = { knowledgeTopic = topic }) {
                                            Text(
                                                "$label · $count",
                                                color = if (knowledgeTopic == topic) Forest else Muted,
                                                fontWeight = if (knowledgeTopic == topic) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        }
                                    }
                                }
                                val specialistNotes = OfflineKnowledgeExpansion.search(libraryQuery, knowledgeTopic)
                                if (specialistNotes.isEmpty()) {
                                    Text(
                                        if (languageTag == "en-IN") "No specialist notes match this search and topic." else "Нет заметок для выбранной темы и поискового запроса.",
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                specialistNotes.forEach { note ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(if (languageTag == "en-IN") note.titleEn else note.titleRu, fontWeight = FontWeight.SemiBold, color = Forest)
                                            Text(note.topic, color = Muted, style = MaterialTheme.typography.labelSmall)
                                            Text(if (languageTag == "en-IN") note.bodyEn else note.bodyRu, color = Muted, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            "SEEDS" -> {
                                Text(stringResource(R.string.seed_bank_subtitle), color = Muted)
                                Button(onClick = { showSeedBatchDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.seed_add_batch))
                                }
                                val gardenSeeds = seedBatches.filter { it.gardenId == selectedGardenId }
                                if (gardenSeeds.isEmpty()) Text(stringResource(R.string.seed_bank_empty), color = Muted)
                                gardenSeeds.forEach { batch ->
                                    SeedBatchCard(batch, onUpdate = { batchPendingGermination = batch })
                                }
                            }
                            "PROTECTION" -> {
                                Text(stringResource(R.string.protection_title), color = Muted)
                                Button(onClick = { showProtectionLogDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.protection_log_observation)) }
                                val protectionEvents = careEvents.filter { it.gardenId == selectedGardenId && it.type in setOf("HEALTH_NOTE", "PEST_TREATMENT") }.sortedByDescending { it.epochDay }
                                Text(stringResource(R.string.protection_recent_title), fontWeight = FontWeight.SemiBold, color = Forest)
                                if (protectionEvents.isEmpty()) Text(stringResource(R.string.protection_journal_empty), color = Muted)
                                protectionEvents.take(8).forEach { event ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("${event.plantName} · ${if (event.type == "PEST_TREATMENT") stringResource(R.string.protection_pest) else stringResource(R.string.protection_health)}", fontWeight = FontWeight.SemiBold, color = Forest)
                                            Text(event.note, color = Muted, style = MaterialTheme.typography.bodySmall)
                                            Text(LocalDate.ofEpochDay(event.epochDay).toString(), color = Muted, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                val coldAlerts = GardenClimateRules.frostAlerts(plants.filter { it.gardenId == selectedGardenId }, greenhouses.filter { it.gardenId == selectedGardenId }, greenhouseReadings.filter { it.gardenId == selectedGardenId })
                                if (coldAlerts.isNotEmpty()) {
                                    Text(stringResource(R.string.protection_cold_title), fontWeight = FontWeight.SemiBold, color = Forest)
                                    Text(stringResource(R.string.protection_cold_source_note), color = Muted, style = MaterialTheme.typography.bodySmall)
                                    coldAlerts.forEach { alert ->
                                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(stringResource(R.string.climate_frost_alert, alert.plantName, alert.greenhouseName, "%.1f".format(alert.temperatureCelsius), "%.1f".format(alert.minimumSafeCelsius)), color = if (alert.severity == "CRITICAL") MaterialTheme.colorScheme.error else Forest, fontWeight = FontWeight.SemiBold)
                                                Text(if (languageTag == "en-IN") alert.actionEn else alert.actionRu, color = Muted, style = MaterialTheme.typography.bodySmall)
                                                Text(stringResource(R.string.climate_frost_reading_age, alert.readingAgeDays), color = Muted, style = MaterialTheme.typography.labelSmall)
                                                Text(stringResource(R.string.climate_frost_reading_date, LocalDate.ofEpochDay(alert.readingEpochDay).toString()), color = Muted, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                OutlinedTextField(value = libraryQuery, onValueChange = { libraryQuery = it }, modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.library_search)) }, singleLine = true)
                                PlantProtectionKnowledgeBase.search(libraryQuery, languageTag).forEach { guide -> PlantProtectionCard(guide, languageTag) }
                            }
                            "SEASONAL" -> {
                                Text(stringResource(R.string.seasonal_title), color = Muted)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().testTag("season_filters"),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    SeasonalChecklistBase.seasons.forEach { season ->
                                        TextButton(onClick = { selectedSeason = season }) {
                                            Text(
                                                text = stringResource(seasonLabelResource(season)),
                                                color = if (selectedSeason == season) Forest else Muted,
                                            )
                                        }
                                    }
                                }
                                val tasks = SeasonalChecklistBase.tasks(selectedSeason)
                                val seasonalProgress = SeasonalChecklistRules.progress(selectedSeason, tasks, completedTaskIds)
                                val annualProgress = SeasonalChecklistRules.annualProgress(
                                    SeasonalChecklistBase.seasons.flatMap { SeasonalChecklistBase.tasks(it) },
                                    completedTaskIds,
                                )
                                Text(
                                    if (languageTag == "en-IN") {
                                        "${seasonalProgress.completedTasks} of ${seasonalProgress.totalTasks} seasonal tasks complete · ${seasonalProgress.completionPercent}%"
                                    } else {
                                        "Выполнено сезонных задач: ${seasonalProgress.completedTasks} из ${seasonalProgress.totalTasks} · ${seasonalProgress.completionPercent}%"
                                    },
                                    color = Forest,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    if (languageTag == "en-IN") {
                                        "Annual readiness: ${SeasonalChecklistRules.annualCompletionPercent(annualProgress)}% · ${annualProgress.sumOf { it.outstandingTasks }} tasks remaining"
                                    } else {
                                        "Готовность за год: ${SeasonalChecklistRules.annualCompletionPercent(annualProgress)}% · Осталось задач: ${annualProgress.sumOf { it.outstandingTasks }}"
                                    },
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                seasonalProgress.outstandingByCategory.forEach { (category, count) ->
                                    Text(
                                        if (languageTag == "en-IN") "$category remaining: $count" else "Осталось ($category): $count",
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                seasonalProgress.nextOutstandingTask?.let { nextTask ->
                                    Text(
                                        if (languageTag == "en-IN") "Next: ${nextTask.titleEn}" else "Далее: ${nextTask.titleRu}",
                                        color = Forest,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                tasks.forEach { task ->
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().toggleable(
                                                value = task.id in completedTaskIds,
                                                role = Role.Checkbox,
                                                onValueChange = { checked ->
                                                    completedTaskIds = SeasonalChecklistStore.setCompleted(context, selectedGardenId, task.id, checked, checklistYear)
                                                },
                                            ).padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Checkbox(
                                                checked = task.id in completedTaskIds,
                                                onCheckedChange = null,
                                            )
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(if (languageTag == "en-IN") task.titleEn else task.titleRu, fontWeight = FontWeight.SemiBold, color = Forest)
                                                Text(if (languageTag == "en-IN") task.detailEn else task.detailRu, color = Muted, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                                SeasonalPropertyChecklistCard(
                                    context = context,
                                    gardenId = selectedGardenId,
                                    year = checklistYear,
                                    season = selectedSeason,
                                    languageTag = languageTag,
                                )
                            }
                            "SOIL" -> {
                                Text(stringResource(R.string.soil_title), color = Muted)
                                Text(stringResource(R.string.soil_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                                OutlinedTextField(
                                    value = soilReviewIntervalDays,
                                    onValueChange = { input ->
                                        val digits = input.filter(Char::isDigit).take(4)
                                        soilReviewIntervalDays = digits
                                        digits.toLongOrNull()?.takeIf {
                                            it in SoilTestReviewRules.MIN_REVIEW_INTERVAL_DAYS..SoilTestReviewRules.MAX_REVIEW_INTERVAL_DAYS
                                        }?.let { days ->
                                            context.getSharedPreferences("dachamate_soil_profiles", Context.MODE_PRIVATE)
                                                .edit().putInt("soil_review_interval_days", days.toInt()).apply()
                                        }
                                    },
                                    label = { Text(if (languageTag == "en-IN") "Soil review interval (30–1095 days)" else "Интервал проверки почвы (30–1095 дней)") },
                                    supportingText = {
                                        val valid = soilReviewIntervalDays.toLongOrNull()?.let {
                                            it in SoilTestReviewRules.MIN_REVIEW_INTERVAL_DAYS..SoilTestReviewRules.MAX_REVIEW_INTERVAL_DAYS
                                        } == true
                                        Text(
                                            if (!valid) {
                                                if (languageTag == "en-IN") "Enter 30–1095 days. Until valid, reminders use the 365-day default."
                                                else "Введите от 30 до 1095 дней. До исправления используется интервал 365 дней."
                                            } else if (languageTag == "en-IN") {
                                                "Default: 365 days. Changes apply to review reminders."
                                            } else {
                                                "По умолчанию: 365 дней. Настройка влияет на напоминания о проверке."
                                            },
                                            color = if (valid) Muted else LocalDachaMateColors.current.warning,
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(onClick = { soilProfileBeingEdited = null; showSoilProfileDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.soil_add_test))
                                }
                                val gardenSoilProfiles = soilProfiles.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.testedEpochDay }
                                if (gardenSoilProfiles.isEmpty()) Text(stringResource(R.string.soil_empty), color = Muted)
                                gardenSoilProfiles.forEach { profile ->
                                    SoilProfileCard(
                                        profile = profile,
                                        onEdit = { soilProfileBeingEdited = profile; showSoilProfileDialog = true },
                                        onDelete = { soilProfilePendingDeletion = profile },
                                    )
                                    val soilReview = SoilTestReviewRules.review(
                                        profile,
                                        LocalDate.now().toEpochDay(),
                                        SoilTestReviewRules.normalizeInterval(soilReviewIntervalDays.toLongOrNull()),
                                    )
                                    SoilProfileTrendRules.compare(gardenSoilProfiles, profile)?.let { trend ->
                                        val direction = when (trend.direction) {
                                            "INCREASED" -> if (languageTag == "en-IN") "increased" else "повысился"
                                            "DECREASED" -> if (languageTag == "en-IN") "decreased" else "снизился"
                                            else -> if (languageTag == "en-IN") "remained broadly stable" else "остался примерно стабильным"
                                        }
                                        Text(
                                            if (languageTag == "en-IN")
                                                "pH trend: ${"%.2f".format(trend.previousPh)} → ${"%.2f".format(trend.currentPh)} ($direction)"
                                            else
                                                "Динамика pH: ${"%.2f".format(trend.previousPh)} → ${"%.2f".format(trend.currentPh)} ($direction)",
                                            color = Muted,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                    if (soilReview != null) {
                                        val reviewTitle = if (languageTag == "en-IN") soilReview.titleEn else soilReview.titleRu
                                        val reviewDetail = if (languageTag == "en-IN") soilReview.detailEn else soilReview.detailRu
                                        val reviewColor = when (soilReview.status) {
                                            SoilTestReviewStatus.CURRENT -> Forest
                                            SoilTestReviewStatus.REVIEW_DUE -> LocalDachaMateColors.current.warning
                                            SoilTestReviewStatus.REVIEW_OVERDUE -> MaterialTheme.colorScheme.error
                                        }
                                        Text(reviewTitle, color = reviewColor, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text(reviewDetail, color = Muted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    SoilAmendmentHistoryCard(
                                        profile = profile,
                                        entries = SoilAmendmentRules.history(soilAmendments, selectedGardenId, profile.id),
                                        onAdd = { selectedSoilProfile = profile },
                                    )
                                }
                            }
                            "HARVEST" -> {
                                Text(stringResource(R.string.harvest_title), color = Muted)
                                Text(stringResource(R.string.harvest_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { showHarvestDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.harvest_add))
                                }
                                val gardenHarvests = harvestRecords.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.harvestedEpochDay }
                                val harvestEstimates = HarvestEstimateRules.forGarden(gardenPlants, selectedGardenId, LocalDate.now().toEpochDay())
                                Text(if (languageTag == "en-IN") "Expected harvest window (indicative)" else "Ожидаемый период сбора (ориентировочно)", fontWeight = FontWeight.SemiBold, color = Forest)
                                if (harvestEstimates.isEmpty()) Text(if (languageTag == "en-IN") "Add a planting date or expected harvest date to see estimates." else "Укажите дату посадки или ожидаемую дату сбора для расчёта.", color = Muted, style = MaterialTheme.typography.bodySmall)
                                harvestEstimates.groupBy { estimate ->
                                    YearMonth.from(LocalDate.ofEpochDay(estimate.expectedEpochDay))
                                }.forEach { (month, estimates) ->
                                    Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", context.resources.configuration.locales[0])), color = Forest, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                    estimates.forEach { estimate ->
                                        val date = runCatching { LocalDate.ofEpochDay(estimate.expectedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", context.resources.configuration.locales[0])) }.getOrDefault("")
                                        val status = when (estimate.status) {
                                            "OVERDUE" -> if (languageTag == "en-IN") "Overdue" else "Просрочено"
                                            "READY_WINDOW" -> if (languageTag == "en-IN") "Within 7 days" else "В течение 7 дней"
                                            else -> if (languageTag == "en-IN") "Upcoming" else "Предстоит"
                                        }
                                        val source = if (estimate.source == "USER_ENTERED") {
                                            if (languageTag == "en-IN") "recorded date" else "указанная дата"
                                        } else {
                                            if (languageTag == "en-IN") "crop reference" else "справочная оценка"
                                        }
                                        Text("${estimate.plantName} · $date · $status · $source", color = if (estimate.status == "OVERDUE") MaterialTheme.colorScheme.error else Muted, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                val totals = HarvestRecordRules.totalsByUnit(gardenHarvests)
                                if (totals.isNotEmpty()) {
                                    Text(stringResource(R.string.harvest_totals), fontWeight = FontWeight.SemiBold, color = Forest)
                                    totals.forEach { (unit, total) -> Text("${"%.2f".format(total)} $unit", color = Muted) }
                                }
                                Text(stringResource(R.string.harvest_inventory_title), fontWeight = FontWeight.SemiBold, color = Forest)
                                val produceInventory = GardenAnalyticsRules.produceInventory(gardenHarvests)
                                if (produceInventory.isEmpty()) Text(stringResource(R.string.harvest_inventory_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                                produceInventory.forEach { item ->
                                    Text(stringResource(R.string.harvest_inventory_line, item.crop, "%.2f".format(item.remaining), item.unit, "%.2f".format(item.used)), color = Muted)
                                }
                                Text(stringResource(R.string.harvest_preservation_title), fontWeight = FontWeight.SemiBold, color = Forest)
                                Button(onClick = { preservationBatchBeingEdited = null; showPreservationDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.preservation_add_batch)) }
                                val gardenBatches = preservationBatches.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.preservedEpochDay }
                                gardenBatches.forEach { batch ->
                                    val dateLabel = runCatching { LocalDate.ofEpochDay(batch.preservedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", context.resources.configuration.locales[0])) }.getOrDefault("")
                                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(stringResource(R.string.preservation_batch_line, dateLabel, batch.cropName, batch.method, "%.2f".format(batch.quantity), batch.unit), color = Muted, style = MaterialTheme.typography.bodySmall)
                                            if (batch.harvestRecordId.isNotBlank()) {
                                                val linkedHarvest = harvestRecords.firstOrNull { it.id == batch.harvestRecordId && it.gardenId == selectedGardenId }
                                                Text(
                                                    if (languageTag == "en-IN") "Linked harvest: " + (linkedHarvest?.plantName ?: "Record unavailable")
                                                    else "Связанный урожай: " + (linkedHarvest?.plantName ?: "Запись недоступна"),
                                                    color = Muted, style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                            if (batch.notes.isNotBlank()) Text(batch.notes, color = Muted, style = MaterialTheme.typography.bodySmall)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TextButton(onClick = { preservationBatchBeingEdited = batch; showPreservationDialog = true }) { Text(if (languageTag == "en-IN") "Edit" else "Изменить") }
                                                TextButton(onClick = { preservationBatchPendingDeletion = batch }) { Text(if (languageTag == "en-IN") "Delete" else "Удалить") }
                                            }
                                            val alreadyInInventory = gardenPurchases.any { it.id == "preservation-${batch.gardenId}-${batch.id}" && it.gardenId == selectedGardenId }
                                            TextButton(
                                                onClick = { if (!alreadyInInventory) preservationBatchPendingConversion = batch },
                                                enabled = !alreadyInInventory,
                                            ) {
                                                Text(
                                                    if (alreadyInInventory) {
                                                        if (languageTag == "en-IN") "Added to inventory" else "Добавлено в запасы"
                                                    } else {
                                                        if (languageTag == "en-IN") "Add to inventory" else "Добавить в запасы"
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                                val linkedHarvests = harvestRecords.filter {
                                    it.gardenId == selectedGardenId &&
                                        preservationBatches.any { batch -> batch.gardenId == selectedGardenId && batch.harvestRecordId == it.id }
                                }
                                if (linkedHarvests.isNotEmpty()) {
                                    Text(
                                        if (languageTag == "en-IN") "Harvest allocation review" else "Проверка распределения урожая",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Forest,
                                    )
                                    Text(
                                        if (languageTag == "en-IN")
                                            "Read-only reconciliation. These figures do not change harvest stock or sales."
                                        else
                                            "Сводка только для просмотра. Эти значения не изменяют запасы урожая или продажи.",
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    linkedHarvests.forEach { harvest ->
                                        val allocation = PreservationBatchRules.allocationForHarvest(
                                            preservationBatches, selectedGardenId, harvest.id, harvest.quantity, harvest.unit,
                                        )
                                        if (allocation != null) {
                                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text(harvest.plantName, fontWeight = FontWeight.SemiBold, color = Forest)
                                                    Text(
                                                        if (languageTag == "en-IN")
                                                            "Harvested: %.2f %s · Preserved: %.2f %s · Balance after preservation: %.2f %s".format(
                                                                allocation.harvestedQuantity, allocation.unit,
                                                                allocation.preservedQuantity, allocation.unit,
                                                                allocation.remainingQuantity, allocation.unit,
                                                            )
                                                        else
                                                            "Собрано: %.2f %s · Заготовлено: %.2f %s · Остаток после заготовки: %.2f %s".format(
                                                                allocation.harvestedQuantity, allocation.unit,
                                                                allocation.preservedQuantity, allocation.unit,
                                                                allocation.remainingQuantity, allocation.unit,
                                                            ),
                                                        color = Muted,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    if (allocation.overAllocated) {
                                                        Text(
                                                            if (languageTag == "en-IN") "Review required: preserved quantity exceeds this harvest." else "Требуется проверка: объём заготовки превышает этот урожай.",
                                                            color = MaterialTheme.colorScheme.error,
                                                            fontWeight = FontWeight.SemiBold,
                                                            style = MaterialTheme.typography.labelSmall,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                val preservationSummary = GardenAnalyticsRules.preservationByMethod(gardenHarvests)
                                if (preservationSummary.isEmpty()) Text(stringResource(R.string.harvest_preservation_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                                preservationSummary.forEach { item ->
                                    Text(stringResource(R.string.harvest_preservation_line, item.method, "%.2f".format(item.quantity), item.unit, item.records), color = Muted)
                                }
                                Text(stringResource(R.string.harvest_calendar_title), fontWeight = FontWeight.SemiBold, color = Forest)
                                val monthlyHarvest = GardenAnalyticsRules.harvestByMonth(gardenHarvests)
                                if (monthlyHarvest.isEmpty()) Text(stringResource(R.string.harvest_calendar_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                                else monthlyHarvest.groupBy { it.yearMonth }.forEach { (month, entries) ->
                                    Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", context.resources.configuration.locales[0])), fontWeight = FontWeight.SemiBold, color = Forest)
                                    entries.forEach { entry -> Text("${entry.crop}: ${"%.2f".format(entry.quantity)} ${entry.unit}", color = Muted) }
                                }
                                if (gardenHarvests.isEmpty()) Text(stringResource(R.string.harvest_empty), color = Muted)
                                gardenHarvests.forEach { record ->
                                    HarvestRecordCard(record, onUpdate = { harvestPendingUpdate = record }, onRecordSale = { harvestPendingSale = record })
                                }
                            }
                            "DACHA" -> {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().testTag("dacha_section_filters"),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    listOf("PROPERTY", "ASSETS", "UTILITIES", "WATER", "VISITS", "TASKS", "MEMBERS", "FINANCE").forEach { mode ->
                                        DachaPillTab(
                                            label = stringResource(
                                                when (mode) {
                                                    "PROPERTY" -> R.string.dacha_property
                                                    "ASSETS" -> R.string.dacha_inventory
                                                    "UTILITIES" -> R.string.dacha_utilities
                                                    "WATER" -> R.string.dacha_water_supply
                                                    "VISITS" -> R.string.dacha_visits
                                                    "TASKS" -> R.string.dacha_tasks
                                                    "MEMBERS" -> R.string.dacha_members
                                                    else -> R.string.dacha_finance
                                                },
                                            ),
                                            selectedState = dachaMode == mode,
                                            onClick = { dachaMode = mode },
                                        )
                                    }
                                }
                                when (dachaMode) {
                                    "PROPERTY" -> {
                                        Text(stringResource(R.string.dacha_property_subtitle), color = Muted)
                                        Button(onClick = { showPropertyDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_add_property)) }
                                        val records = propertyRecords.filter { it.gardenId == selectedGardenId }
                                        val conditionSummary = com.dachamate.app.data.PropertyConditionSummaryRules.summarize(
                                            records, propertyInspections, selectedGardenId,
                                        )
                                        if (conditionSummary.total > 0) {
                                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    val english = context.resources.configuration.locales[0].language == "en"
                                                    Text(if (english) "Infrastructure condition" else "Состояние инфраструктуры", fontWeight = FontWeight.Bold, color = Forest)
                                                    Text(
                                                        (if (english) "Registered: " else "Объектов: ") + conditionSummary.total +
                                                            " · " + (if (english) "Needs attention: " else "Требуют внимания: ") + conditionSummary.attentionRequired,
                                                        color = if (conditionSummary.attentionRequired > 0) Forest else Muted,
                                                    )
                                                    Text(
                                                        (if (english) "Excellent " else "Отлично ") + conditionSummary.excellent +
                                                            " · " + (if (english) "Good " else "Хорошо ") + conditionSummary.good +
                                                            " · " + (if (english) "Fair " else "Удовлетворительно ") + conditionSummary.fair +
                                                            " · " + (if (english) "Poor " else "Плохо ") + conditionSummary.poor +
                                                            " · " + (if (english) "Critical " else "Критично ") + conditionSummary.critical,
                                                        color = Muted,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                }
                                            }
                                        }
                                        val dueInspections = PropertyInspectionRules.scheduledReviews(
                                            propertyInspections, selectedGardenId, LocalDate.now().toEpochDay(),
                                        )
                                        if (dueInspections.isNotEmpty()) {
                                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        if (context.resources.configuration.locales[0].language == "en") "Inspections due" else "Осмотры по сроку",
                                                        color = Forest, fontWeight = FontWeight.SemiBold,
                                                    )
                                                    dueInspections.forEach { inspection ->
                                                        val propertyName = records.firstOrNull { it.id == inspection.propertyId }?.name ?: inspection.propertyId
                                                        val date = inspection.nextReviewEpochDay?.let {
                                                            runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", context.resources.configuration.locales[0])) }.getOrDefault("")
                                                        }.orEmpty()
                                                        Text(
                                                            "$propertyName · $date",
                                                            color = MaterialTheme.colorScheme.error,
                                                            style = MaterialTheme.typography.bodySmall,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (records.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        val latestInspectionByProperty = PropertyInspectionRules.latestByProperty(propertyInspections, selectedGardenId)
                                        records.forEach { record ->
                                            DachaPropertyCard(record, latestInspectionByProperty[record.id])
                                            PropertyInspectionHistoryCard(
                                                record = record,
                                                entries = PropertyInspectionRules.history(propertyInspections, selectedGardenId, record.id),
                                                onAdd = { selectedPropertyRecord = record },
                                                onRemove = { propertyInspectionPendingDeletion = it },
                                            )
                                        }
                                    }
                                    "ASSETS" -> {
                                        Text(stringResource(R.string.dacha_inventory_subtitle), color = Muted)
                                        Button(onClick = { assetBeingEdited = null; showAssetDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_add_asset)) }
                                        val records = householdAssets.filter { it.gardenId == selectedGardenId }
                                        if (records.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        records.forEach { asset ->
                                            HouseholdAssetCard(asset,
                                                onEdit = { assetBeingEdited = asset; showAssetDialog = true },
                                                onDelete = { assetPendingDeletion = asset },
                                                onPhoto = { assetPendingPhoto = asset; assetPhotoPickerLauncher.launch("image/*") },
                                                onScheduleMaintenance = {
                                                taskDialogInitialTitle = "Maintain ${asset.name}"
                                                taskDialogInitialCategory = "EQUIPMENT"
                                                taskDialogInitialNotes = "Asset: ${asset.name}; category: ${asset.category}; room: ${asset.room}. Record service performed and parts used."
                                                taskDialogLinkedAssetId = asset.id
                                                dachaMode = "TASKS"
                                                showTaskDialog = true
                                            })
                                            val maintenanceSuggestion = AssetMaintenanceSuggestionRules.suggest(
                                                householdAssets.filter { it.gardenId == selectedGardenId }, dachaTasks,
                                                selectedGardenId, LocalDate.now().toEpochDay(),
                                            ).firstOrNull { it.assetId == asset.id }
                                            if (maintenanceSuggestion != null) {
                                                val english = context.resources.configuration.locales[0].language == "en"
                                                val dueLabel = runCatching { LocalDate.ofEpochDay(maintenanceSuggestion.dueEpochDay).toString() }.getOrDefault("")
                                                Column(Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(
                                                        (if (english) "Suggested maintenance: " else "Рекомендуемое обслуживание: ") + dueLabel +
                                                            (if (maintenanceSuggestion.overdue) (if (english) " · overdue" else " · просрочено") else ""),
                                                        color = if (maintenanceSuggestion.overdue) MaterialTheme.colorScheme.error else Forest,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    TextButton(onClick = {
                                                        taskDialogInitialTitle = "Maintain ${asset.name}"
                                                        taskDialogInitialCategory = "EQUIPMENT"
                                                        taskDialogInitialNotes = "Suggested from recorded maintenance interval (${maintenanceSuggestion.intervalDays} days; due ${dueLabel}). Asset: ${asset.name}; category: ${asset.category}; room: ${asset.room}."
                                                        taskDialogInitialDueDate = dueLabel
                                                        taskDialogLinkedAssetId = asset.id
                                                        dachaMode = "TASKS"
                                                        showTaskDialog = true
                                                    }) { Text(if (english) "Review suggested task" else "Проверить рекомендуемую задачу") }
                                                }
                                            }
                                            val serviceHistory = DachaTaskRules.maintenanceHistory(dachaTasks, selectedGardenId, asset.id, limit = 5)
                                            if (serviceHistory.isNotEmpty()) {
                                                Text(stringResource(R.string.dacha_asset_service_history), fontWeight = FontWeight.SemiBold, color = Forest)
                                                serviceHistory.forEach { service ->
                                                    val serviceDate = service.completedEpochDay ?: service.dueEpochDay
                                                    val dateLabel = serviceDate?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") }.orEmpty()
                                                    Text(
                                                        "${service.title} · ${if (service.completed) stringResource(R.string.dacha_asset_service_completed) else stringResource(R.string.dacha_asset_service_planned)}" + if (dateLabel.isBlank()) "" else " · $dateLabel",
                                                        color = Muted,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                }
                                            }
                                            val forecast = AssetMaintenanceForecastRules.summarize(
                                                dachaTasks, selectedGardenId, listOf(asset.id), LocalDate.now().toEpochDay(),
                                            ).firstOrNull()
                                            if (forecast != null) {
                                                val english = context.resources.configuration.locales[0].language == "en"
                                                val dateLabel: (Long?) -> String = { day ->
                                                    day?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") }
                                                        ?: if (english) "Not scheduled" else "Не запланировано"
                                                }
                                                Column(Modifier.fillMaxWidth().padding(start = 4.dp, top = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(if (english) "Maintenance forecast" else "Прогноз обслуживания",
                                                        color = Forest, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        (if (english) "Last service: " else "Последнее обслуживание: ") + dateLabel(forecast.lastServiceEpochDay),
                                                        color = Muted, style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    Text(
                                                        (if (english) "Next due: " else "Следующий срок: ") + dateLabel(forecast.nextDueEpochDay),
                                                        color = if (forecast.status == AssetMaintenanceForecastRules.OVERDUE) MaterialTheme.colorScheme.error else Muted,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    val statusLabel = when (forecast.status) {
                                                        AssetMaintenanceForecastRules.OVERDUE -> if (english) "Overdue by ${forecast.overdueByDays} days" else "Просрочено на ${forecast.overdueByDays} дн."
                                                        AssetMaintenanceForecastRules.DUE_SOON -> if (english) "Due within 30 days" else "Срок в течение 30 дней"
                                                        AssetMaintenanceForecastRules.SCHEDULED -> if (english) "Scheduled" else "Запланировано"
                                                        else -> if (english) "No service schedule" else "График не задан"
                                                    }
                                                    Text(statusLabel, color = if (forecast.status == AssetMaintenanceForecastRules.OVERDUE) MaterialTheme.colorScheme.error else Forest,
                                                        style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        (if (english) "Completed services: " else "Выполнено обслуживаний: ") + forecast.completedServiceCount +
                                                            " · " + (if (english) "Open tasks: " else "Открытых задач: ") + forecast.openTaskCount,
                                                        color = Muted, style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    val costBreakdowns = AssetMaintenanceForecastRules.costBreakdowns(
                                                        dachaTasks, selectedGardenId, asset.id,
                                                    )
                                                    if (costBreakdowns.isNotEmpty()) {
                                                        Text(
                                                            if (english) "Maintenance cost breakdown" else "Структура расходов на обслуживание",
                                                            color = Forest, fontWeight = FontWeight.SemiBold,
                                                            style = MaterialTheme.typography.bodySmall,
                                                        )
                                                        costBreakdowns.forEach { cost ->
                                                            Text(
                                                                cost.currency +
                                                                    (if (english) " · Completed: parts " else " · Выполнено: детали ") +
                                                                    "%.2f".format(Locale.ROOT, cost.completedPartsCost) +
                                                                    (if (english) ", labour " else ", работа ") +
                                                                    "%.2f".format(Locale.ROOT, cost.completedLabourCost) +
                                                                    (if (english) ", total " else ", итого ") +
                                                                    "%.2f".format(Locale.ROOT, cost.completedTotal) +
                                                                    (if (english) " · Planned: parts " else " · План: детали ") +
                                                                    "%.2f".format(Locale.ROOT, cost.plannedPartsCost) +
                                                                    (if (english) ", labour " else ", работа ") +
                                                                    "%.2f".format(Locale.ROOT, cost.plannedLabourCost) +
                                                                    (if (english) ", total " else ", итого ") +
                                                                    "%.2f".format(Locale.ROOT, cost.plannedTotal),
                                                                color = Muted, style = MaterialTheme.typography.bodySmall,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "UTILITIES" -> {
                                        Text(stringResource(R.string.dacha_utilities_subtitle), color = Muted)
                                        Button(onClick = { showUtilityDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_add_reading)) }
                                        val records = utilityReadings.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.recordedEpochDay }
                                        val consumption = UtilityConsumptionRules.summaries(records)
                                        if (consumption.isNotEmpty()) {
                                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(stringResource(R.string.dacha_utility_consumption_title), fontWeight = FontWeight.Bold, color = Forest)
                                                    consumption.forEach { summary ->
                                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            Text("${summary.meterType} · ${summary.totalUsage} ${summary.unit}", color = Forest, fontWeight = FontWeight.SemiBold)
                                                            val latest = summary.latestPeriodUsage
                                                            if (latest != null) {
                                                                Text(stringResource(R.string.dacha_utility_latest_period, latest, summary.latestPeriodDays ?: 0), color = Muted, style = MaterialTheme.typography.bodySmall)
                                                            } else {
                                                                Text(stringResource(R.string.dacha_utility_need_two_readings), color = Muted, style = MaterialTheme.typography.bodySmall)
                                                            }
                                                            if (summary.resetCount > 0) {
                                                                Text(stringResource(R.string.dacha_utility_resets, summary.resetCount), color = Muted, style = MaterialTheme.typography.bodySmall)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (records.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        records.forEach { reading -> UtilityReadingCard(reading) }
                                    }
                                    "WATER" -> {
                                        Text(stringResource(R.string.dacha_water_supply_subtitle), color = Muted)
                                        Button(onClick = { showWaterSupplyDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_water_add_source)) }
                                        val sources = waterSupplyRecords.filter { it.gardenId == selectedGardenId }
                                        Text(stringResource(R.string.dacha_water_totals, WaterSupplyRules.totalAvailable(sources), WaterSupplyRules.totalCapacity(sources)), color = Forest, fontWeight = FontWeight.SemiBold)
                                        if (sources.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        sources.forEach { source -> WaterSupplyCard(source, onUpdate = { waterSupplyPendingUpdate = source }) }
                                    }
                                    "VISITS" -> {
                                        Text(stringResource(R.string.dacha_visits_subtitle), color = Muted)
                                        Button(onClick = { showVisitDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_add_visit)) }
                                        val records = dachaVisits.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.visitEpochDay }
                                        if (records.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        records.forEach { visit -> DachaVisitCard(visit) }
                                    }
                                    "MEMBERS" -> {
                                        Text(stringResource(R.string.dacha_members_subtitle), color = Muted)
                                        Button(onClick = { showHouseholdMemberDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                            Text(stringResource(R.string.dacha_add_member))
                                        }
                                        val members = householdMembers.filter { it.gardenId == selectedGardenId }.sortedBy { it.name.lowercase() }
                                        if (members.isEmpty()) Text(stringResource(R.string.dacha_members_empty), color = Muted)
                                        members.forEach { member ->
                                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text(member.name, fontWeight = FontWeight.Bold, color = Forest)
                                                    if (member.relationship.isNotBlank()) Text(member.relationship, color = Muted)
                                                    Text(if (member.active) stringResource(R.string.dacha_member_active) else stringResource(R.string.dacha_member_inactive), color = Muted, style = MaterialTheme.typography.labelSmall)
                                                    val workload = HouseholdMemberRules.workload(member, dachaTasks, LocalDate.now().toEpochDay())
                                                    Text(
                                                        stringResource(R.string.dacha_member_workload, workload.open, workload.overdue, workload.dueToday, workload.completed),
                                                        color = if (workload.overdue > 0) MaterialTheme.colorScheme.error else Muted,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                    if (member.notes.isNotBlank()) Text(member.notes, color = Muted, style = MaterialTheme.typography.bodySmall)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        TextButton(onClick = {
                                                            memberBeingEdited = member
                                                            showHouseholdMemberDialog = true
                                                        }) { Text(if (context.resources.configuration.locales[0].language == "en") "Edit" else "Изменить") }
                                                        TextButton(onClick = {
                                                            householdMembers = householdMembers.map { if (it.id == member.id && it.gardenId == selectedGardenId) it.copy(active = !it.active) else it }
                                                            HouseholdMemberStore.save(context, householdMembers)
                                                        }) { Text(stringResource(if (member.active) R.string.dacha_member_deactivate else R.string.dacha_member_activate)) }
                                                        TextButton(
                                                            onClick = { memberPendingDeletion = member },
                                                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                        ) { Text(if (context.resources.configuration.locales[0].language == "en") "Remove" else "Удалить") }
                                                    }
                                                }
                                            }
                                        }
                                        val unassignedCount = HouseholdMemberRules.unassignedOpenTaskCount(dachaTasks, selectedGardenId)
                                        if (unassignedCount > 0) {
                                            Text(
                                                stringResource(R.string.dacha_member_unassigned_open_tasks, unassignedCount),
                                                color = Muted,
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                        Text(stringResource(R.string.dacha_member_assignment_hint), color = Muted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    "TASKS" -> {
                                        Text(stringResource(R.string.dacha_tasks_subtitle), color = Muted)
                                        Button(onClick = { taskBeingEdited = null; showTaskDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dacha_add_task)) }
                                        val todayEpochDay = LocalDate.now().toEpochDay()
                                        val records = dachaTasks.filter { it.gardenId == selectedGardenId }
                                        val visibleOpenRecords = DachaTaskRules.maintenanceTasks(records, selectedGardenId, todayEpochDay, maintenanceStatusFilter)
                                        val maintenanceCounts = DachaTaskRules.maintenanceCounts(records, selectedGardenId, todayEpochDay)
                                        val completedHistory = TaskHistoryFilterRules.filter(
                                            records, selectedGardenId, taskHistoryCategory,
                                            taskHistoryFrom.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() },
                                            taskHistoryThrough.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() },
                                        )
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(Modifier.weight(1f)) {
                                                Text(stringResource(R.string.dacha_maintenance_overdue_count, maintenanceCounts["OVERDUE"] ?: 0), color = if ((maintenanceCounts["OVERDUE"] ?: 0) > 0) MaterialTheme.colorScheme.error else Forest, fontWeight = FontWeight.SemiBold)
                                                Text(stringResource(R.string.dacha_maintenance_today_count, maintenanceCounts["TODAY"] ?: 0), color = Muted, style = MaterialTheme.typography.bodySmall)
                                            }
                                            Column(Modifier.weight(1f)) {
                                                Text(stringResource(R.string.dacha_maintenance_upcoming_count, maintenanceCounts["UPCOMING"] ?: 0), color = Forest, fontWeight = FontWeight.SemiBold)
                                                Text(stringResource(R.string.dacha_maintenance_scheduled_count, maintenanceCounts["SCHEDULED"] ?: 0), color = Muted, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        FlowRow(
                                            Modifier.fillMaxWidth().testTag("maintenance_status_filters"),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            listOf("ALL", "OVERDUE", "TODAY", "UPCOMING", "SCHEDULED", "UNSCHEDULED").forEach { status ->
                                                TextButton(
                                                    onClick = { maintenanceStatusFilter = status },
                                                    colors = ButtonDefaults.textButtonColors(
                                                        contentColor = if (maintenanceStatusFilter == status) Forest else Muted,
                                                    ),
                                                ) {
                                                    Text(
                                                        when (status) {
                                                            "ALL" -> stringResource(R.string.dacha_maintenance_filter_all)
                                                            "OVERDUE" -> stringResource(R.string.dacha_maintenance_filter_overdue)
                                                            "TODAY" -> stringResource(R.string.dacha_maintenance_filter_today)
                                                            "UPCOMING" -> stringResource(R.string.dacha_maintenance_filter_upcoming)
                                                            "SCHEDULED" -> stringResource(R.string.dacha_maintenance_filter_scheduled)
                                                            else -> stringResource(R.string.dacha_maintenance_filter_unscheduled)
                                                        },
                                                        fontWeight = if (maintenanceStatusFilter == status) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                }
                                            }
                                        }
                                        if (visibleOpenRecords.isEmpty() && completedHistory.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        visibleOpenRecords.forEach { task ->
                                            DachaTaskCard(
                                                task,
                                                onCompleted = { checked ->
                                                    val today = LocalDate.now().toEpochDay()
                                                    val completedTask = DachaTaskRules.setCompleted(task, checked, today)
                                                    val updatedTasks = dachaTasks.map { if (it.id == task.id && it.gardenId == selectedGardenId) completedTask else it }.toMutableList()
                                                    if (checked) DachaTaskRules.nextOccurrence(completedTask, today)?.let(updatedTasks::add)
                                                    dachaTasks = updatedTasks
                                                    DachaTaskStore.save(context, updatedTasks)
                                                },
                                                onEdit = { taskBeingEdited = task; showTaskDialog = true },
                                                onDelete = { taskPendingDeletion = task },
                                            )
                                        }
                                        Text(stringResource(R.string.dacha_task_history_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Forest)
                                        OutlinedTextField(value = taskHistoryCategory, onValueChange = { taskHistoryCategory = it.take(40) }, modifier = Modifier.fillMaxWidth(), label = { Text(if (languageTag == "en-IN") "Filter category (optional)" else "Фильтр категории (необязательно)") }, singleLine = true)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(value = taskHistoryFrom, onValueChange = { taskHistoryFrom = it.take(10) }, modifier = Modifier.weight(1f), label = { Text(if (languageTag == "en-IN") "From YYYY-MM-DD" else "С даты ГГГГ-ММ-ДД") }, singleLine = true)
                                            OutlinedTextField(value = taskHistoryThrough, onValueChange = { taskHistoryThrough = it.take(10) }, modifier = Modifier.weight(1f), label = { Text(if (languageTag == "en-IN") "Through YYYY-MM-DD" else "По дату ГГГГ-ММ-ДД") }, singleLine = true)
                                        }
                                        TextButton(onClick = { taskHistoryCategory = ""; taskHistoryFrom = ""; taskHistoryThrough = "" }) { Text(if (languageTag == "en-IN") "Clear history filters" else "Сбросить фильтры истории") }
                                        if (completedHistory.isEmpty()) {
                                            Text(stringResource(R.string.dacha_task_history_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                                        } else {
                                            completedHistory.forEach { task -> DachaTaskHistoryRow(task) }
                                        }
                                    }
                                    else -> {
                                        Text(stringResource(R.string.dacha_finance_subtitle), color = Muted)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { showExpenseDialog = true }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.dacha_add_expense)) }
                                            TextButton(onClick = { showBudgetDialog = true }) { Text(stringResource(R.string.dacha_set_budget)) }
                                        }
                                        Button(onClick = { showPurchaseDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                            Text(stringResource(R.string.purchase_add))
                                        }
                                        val purchases = gardenPurchases.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.purchasedEpochDay }
                                        Text(stringResource(R.string.purchase_inventory), fontWeight = FontWeight.SemiBold, color = Forest)
                                        GardenPurchaseRules.totalRemaining(purchases, gardenId = selectedGardenId).forEach { (unit, remaining) ->
                                            Text(stringResource(R.string.purchase_stock_total, "%.2f".format(remaining), unit), color = Muted)
                                        }
                                        val replenishmentPlan = GardenPurchaseRules.replenishmentPlan(
                                            purchases, selectedGardenId, LocalDate.now().toEpochDay(),
                                            minimumByPurchaseId = stockThresholds.filter { it.gardenId == selectedGardenId }
                                                .associate { it.purchaseId to it.minimumQuantity },
                                        )
                                        if (replenishmentPlan.isNotEmpty()) {
                                            Text(if (languageTag == "en-IN") "Consolidated restock plan" else "План пополнения запасов", fontWeight = FontWeight.SemiBold, color = Forest)
                                            replenishmentPlan.forEach { item ->
                                                Text(
                                                    "• ${item.itemName}: +${"%.2f".format(item.suggestedQuantity)} ${item.unit} · ${item.affectedLots} lots" +
                                                        if (item.expiredLots > 0) (if (languageTag == "en-IN") " · ${item.expiredLots} expired" else " · Просрочено: ${item.expiredLots}") else "",
                                                    color = Muted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                        val hasEquivalentOrder = GardenPurchaseOrderRules.hasEquivalentOpenOrder(
                                            purchaseOrders,
                                            selectedGardenId,
                                            replenishmentPlan,
                                        )
                                        if (replenishmentPlan.isNotEmpty()) {
                                            Button(
                                                onClick = { purchaseOrderDraftPlan = replenishmentPlan },
                                                enabled = !hasEquivalentOrder,
                                            ) {
                                                Text(stringResource(R.string.purchase_order_create))
                                            }
                                            if (hasEquivalentOrder) {
                                                Text(
                                                    stringResource(R.string.purchase_order_duplicate),
                                                    color = Muted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                        val gardenPurchaseOrders = purchaseOrders
                                            .filter { it.gardenId == selectedGardenId }
                                            .sortedByDescending { it.createdEpochDay }
                                        if (gardenPurchaseOrders.isNotEmpty()) {
                                            Text(
                                                stringResource(R.string.purchase_orders_title),
                                                fontWeight = FontWeight.SemiBold,
                                                color = Forest,
                                            )
                                            gardenPurchaseOrders.take(10).forEach { order ->
                                                GardenPurchaseOrderCard(
                                                    order = order,
                                                    onMarkOrdered = {
                                                        val updated = GardenPurchaseOrderRules.markOrdered(order)
                                                        if (updated != null) {
                                                            purchaseOrders = GardenPurchaseOrderStore.save(
                                                                context,
                                                                purchaseOrders.map { if (it.id == order.id) updated else it },
                                                            )
                                                        }
                                                    },
                                                    onCancel = {
                                                        val updated = GardenPurchaseOrderRules.cancel(order)
                                                        if (updated != null) {
                                                            purchaseOrders = GardenPurchaseOrderStore.save(
                                                                context,
                                                                purchaseOrders.map { if (it.id == order.id) updated else it },
                                                            )
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                        val purchaseAlerts = GardenPurchaseRules.alerts(
                                            purchases, selectedGardenId, LocalDate.now().toEpochDay(),
                                        )
                                        if (purchaseAlerts.isNotEmpty()) {
                                            Text(
                                                if (context.resources.configuration.locales[0].language == "en")
                                                    "Stock attention · ${purchaseAlerts.size}"
                                                else "Требует внимания · ${purchaseAlerts.size}",
                                                fontWeight = FontWeight.SemiBold,
                                                color = Forest,
                                            )
                                            purchaseAlerts.forEach { alert ->
                                                val statusLabel = when (alert.status) {
                                                    "EXPIRED" -> if (context.resources.configuration.locales[0].language == "en") "Expired" else "Просрочено"
                                                    "DEPLETED" -> if (context.resources.configuration.locales[0].language == "en") "Depleted" else "Закончился запас"
                                                    "LOW" -> if (context.resources.configuration.locales[0].language == "en") "Low stock" else "Мало запасов"
                                                    else -> if (context.resources.configuration.locales[0].language == "en") "Expiring soon" else "Скоро истекает срок"
                                                }
                                                val restock = if (alert.suggestedRestockQuantity > 0.0) {
                                                    if (context.resources.configuration.locales[0].language == "en")
                                                        " · Restock up to ${"%.2f".format(alert.suggestedRestockQuantity)} ${alert.unit}"
                                                    else " · Пополнить до ${"%.2f".format(alert.suggestedRestockQuantity)} ${alert.unit}"
                                                } else ""
                                                Text(
                                                    "• ${alert.itemName}: $statusLabel · ${"%.2f".format(alert.remainingQuantity)} ${alert.unit}$restock",
                                                    color = Muted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                        if (purchases.isEmpty()) Text(stringResource(R.string.purchase_empty), color = Muted)
                                        purchases.forEach { purchaseRecord ->
                                            GardenPurchaseCard(
                                                purchaseRecord,
                                                onUpdate = { purchasePendingUpdate = purchaseRecord },
                                                onConsume = { purchasePendingConsumption = purchaseRecord },
                                            )
                                            val thresholdDraft = stockThresholdDrafts[purchaseRecord.id] ?: stockThresholds.firstOrNull { it.purchaseId == purchaseRecord.id && it.gardenId == selectedGardenId }?.minimumQuantity?.toString().orEmpty()
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(value = thresholdDraft, onValueChange = { stockThresholdDrafts = stockThresholdDrafts + (purchaseRecord.id to it.filter { ch -> ch.isDigit() || ch == '.' }.take(14)) }, modifier = Modifier.weight(1f), label = { Text(if (languageTag == "en-IN") "Low-stock threshold (${purchaseRecord.unit})" else "Порог низкого запаса (${purchaseRecord.unit})") }, singleLine = true)
                                                TextButton(onClick = {
                                                    val threshold = thresholdDraft.toDoubleOrNull()
                                                    if (threshold != null && threshold > 0.0) {
                                                        stockThresholds = stockThresholds.filterNot { it.purchaseId == purchaseRecord.id && it.gardenId == selectedGardenId } + StockThreshold(purchaseRecord.id, selectedGardenId, threshold)
                                                        StockThresholdStore.save(context, stockThresholds)
                                                    } else {
                                                        stockThresholds = stockThresholds.filterNot { it.purchaseId == purchaseRecord.id && it.gardenId == selectedGardenId }
                                                        StockThresholdStore.save(context, stockThresholds)
                                                    }
                                                }) { Text(if (languageTag == "en-IN") "Save" else "Сохранить") }
                                            }
                                        }
                                        val lowStockAlerts = LowStockRules.alerts(purchases, stockThresholds, selectedGardenId)
                                        if (lowStockAlerts.isNotEmpty()) {
                                            Text(if (languageTag == "en-IN") "Low-stock alerts" else "Предупреждения о низком запасе", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                                            lowStockAlerts.forEach { alert ->
                                                val restockHint = if (alert.suggestedRestockQuantity > 0.0) {
                                                    if (languageTag == "en-IN") " · Suggested top-up: ${"%.2f".format(alert.suggestedRestockQuantity)} ${alert.purchase.unit} to reach threshold"
                                                    else " · Рекомендуемое пополнение: ${"%.2f".format(alert.suggestedRestockQuantity)} ${alert.purchase.unit} до порогового уровня"
                                                } else ""
                                                Text(
                                                    "${alert.purchase.name}: ${alert.purchase.remainingQuantity} ${alert.purchase.unit} remaining (threshold ${alert.minimumQuantity})$restockHint",
                                                    color = MaterialTheme.colorScheme.error,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                        val recentMovements = stockMovements.filter { it.gardenId == selectedGardenId }.sortedByDescending { it.occurredEpochDay }.take(6)
                                        Text(stringResource(R.string.purchase_movement_history), fontWeight = FontWeight.SemiBold, color = Forest)
                                        if (recentMovements.isEmpty()) Text(stringResource(R.string.purchase_movement_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
                                        recentMovements.forEach { movement ->
                                            val sign = if (movement.quantityChange > 0.0) "+" else ""
                                            val movementLabel = when (movement.movementType) {
                                                "PURCHASE" -> stringResource(R.string.stock_movement_purchase)
                                                "OPENING_BALANCE" -> stringResource(R.string.stock_movement_opening)
                                                "CONSUMPTION" -> stringResource(R.string.stock_movement_consumption)
                                                else -> stringResource(R.string.stock_movement_adjustment)
                                            }
                                            Text(stringResource(R.string.purchase_movement_line, LocalDate.ofEpochDay(movement.occurredEpochDay), movement.itemName, movementLabel, "$sign${"%.2f".format(movement.quantityChange)} ${movement.unit}"), color = Muted, style = MaterialTheme.typography.bodySmall)
                                        }
                                        val year = LocalDate.now().year
                                        val expenses = gardenExpenses.filter { it.gardenId == selectedGardenId && LocalDate.ofEpochDay(it.spentEpochDay).year == year }
                                        val total = GardenExpenseRules.total(expenses)
                                        val budget = GardenFinanceStore.loadBudget(context, selectedGardenId, year)
                                        Text(stringResource(R.string.dacha_year_spend, total), fontWeight = FontWeight.SemiBold, color = Forest)
                                        if (budget != null) {
                                            Text(stringResource(R.string.dacha_year_budget, budget.amount), color = Muted)
                                            Text(stringResource(R.string.dacha_budget_remaining, (budget.amount - total).coerceAtLeast(0.0)), color = Forest)
                                        }
                                        if (expenses.isEmpty()) Text(stringResource(R.string.dacha_empty), color = Muted)
                                        expenses.sortedByDescending { it.spentEpochDay }.forEach { expense -> GardenExpenseCard(expense) }
                                    }
                                }
                            }
                            "IRRIGATION" -> {
                                Text(stringResource(R.string.irrigation_title), color = Muted)
                                Text(stringResource(R.string.irrigation_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                                val gardenSystems = irrigationSystems.filter { it.gardenId == selectedGardenId }
                                val gardenRuns = irrigationRuns.filter { it.gardenId == selectedGardenId }
                                Text(stringResource(R.string.irrigation_total_usage, IrrigationRules.totalWaterUsed(gardenRuns)), color = Forest, fontWeight = FontWeight.SemiBold)
                                Button(onClick = { showIrrigationSystemDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.irrigation_add_system))
                                }
                                if (gardenSystems.isEmpty()) Text(stringResource(R.string.irrigation_empty), color = Muted)
                                gardenSystems.forEach { system ->
                                    IrrigationSystemCard(
                                        system = system,
                                        runs = IrrigationRules.runsForSystem(gardenRuns, system.id).take(3),
                                        onLogRun = { irrigationPendingRun = system },
                                    )
                                }
                            }
                            "GREENHOUSE" -> {
                                Text(stringResource(R.string.greenhouse_title), color = Muted)
                                Text(stringResource(R.string.greenhouse_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { showGreenhouseDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.greenhouse_add))
                                }
                                val gardenHouses = greenhouses.filter { it.gardenId == selectedGardenId }
                                if (gardenHouses.isEmpty()) Text(stringResource(R.string.greenhouse_empty), color = Muted)
                                gardenHouses.forEach { house ->
                                    GreenhouseCard(
                                        greenhouse = house,
                                        readings = GreenhouseRules.latestReadings(greenhouseReadings, house.id).take(3),
                                        onAddReading = { greenhousePendingReading = house },
                                    )
                                }
                            }
                            "ROTATION" -> {
                                Text(stringResource(R.string.rotation_title), color = Muted)
                                Text(stringResource(R.string.rotation_subtitle), color = Muted, style = MaterialTheme.typography.bodySmall)
                                Button(onClick = { showCropRotationDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.rotation_add))
                                }
                                val records = cropRotationRecords.filter { it.gardenId == selectedGardenId }.sortedWith(compareBy<CropRotationRecord> { it.year }.thenBy { it.zoneName })
                                if (records.isEmpty()) Text(stringResource(R.string.rotation_empty), color = Muted)
                                records.forEach { record ->
                                    CropRotationCard(record, CropRotationRules.hasRecentSameFamily(record, records))
                                }
                            }
                            else -> {
                                DachaAnalyticsSection(
                                    context = context,
                                    selectedGardenId = selectedGardenId,
                                    languageTag = languageTag,
                                    gardens = gardens,
                                    gardenPlants = gardenPlants,
                                    gardenZones = gardenZones,
                                    harvestRecords = harvestRecords,
                                    harvestSales = harvestSales,
                                    gardenExpenses = gardenExpenses,
                                    dachaTasks = dachaTasks,
                                    careEvents = careEvents,
                                    irrigationRuns = irrigationRuns,
                                    greenhouses = greenhouses,
                                    greenhouseReadings = greenhouseReadings,
                                    seedBatches = seedBatches,
                                    stockMovements = stockMovements,
                                    preservationBatches = preservationBatches,
                                    onShareReport = { report -> shareGardenData(context, report) },
                                )
                            }
                        }
                    }
                    else -> {
                        DachaSettingsSection(
                            context = context,
                            isTwoPane = windowLayout.isTwoPaneCandidate,
                            activeTheme = activeTheme,
                            themeMode = activeThemeMode,
                            onThemeModeChange = { mode ->
                                selectedThemeModeId = DachaMateThemeStore.saveThemeMode(context, mode).id
                            },
                            onOpenThemeGallery = { showThemeGallery = true },
                            textScalePercent = textScalePercent,
                            onTextScaleChange = { textScalePercent = it },
                            accessibilityPreferences = accessibilityPreferences,
                            onLanguageSelected = onLanguageSelected,
                            notificationPreferences = notificationPreferences,
                            onUpdateNotificationPreferences = ::updateNotificationPreferences,
                            notificationPermissionLauncher = notificationPermissionLauncher,
                            plants = plants,
                            backupStatus = backupStatus,
                            onExportGarden = {
                                val exportText = GardenExportFormatter.build(
                                    gardenName = gardens.firstOrNull { it.id == selectedGardenId }?.name.orEmpty(),
                                    plants = GardenExportScope.forGarden(plants, selectedGardenId) { it.gardenId },
                                    zones = GardenExportScope.forGarden(zones, selectedGardenId) { it.gardenId },
                                    careEvents = GardenExportScope.forGarden(careEvents, selectedGardenId) { it.gardenId },
                                    seeds = GardenExportScope.forGarden(seedBatches, selectedGardenId) { it.gardenId },
                                    soilProfiles = GardenExportScope.forGarden(soilProfiles, selectedGardenId) { it.gardenId },
                                    harvestRecords = GardenExportScope.forGarden(harvestRecords, selectedGardenId) { it.gardenId },
                                    harvestSales = GardenExportScope.forGarden(harvestSales, selectedGardenId) { it.gardenId },
                                    propertyRecords = GardenExportScope.forGarden(propertyRecords, selectedGardenId) { it.gardenId },
                                    householdAssets = GardenExportScope.forGarden(householdAssets, selectedGardenId) { it.gardenId },
                                    utilityReadings = GardenExportScope.forGarden(utilityReadings, selectedGardenId) { it.gardenId },
                                    visits = GardenExportScope.forGarden(dachaVisits, selectedGardenId) { it.gardenId },
                                    tasks = GardenExportScope.forGarden(dachaTasks, selectedGardenId) { it.gardenId },
                                    householdMembers = GardenExportScope.forGarden(householdMembers, selectedGardenId) { it.gardenId },
                                    expenses = GardenExportScope.forGarden(gardenExpenses, selectedGardenId) { it.gardenId },
                                    rotationRecords = GardenExportScope.forGarden(cropRotationRecords, selectedGardenId) { it.gardenId },
                                    waterSupplies = GardenExportScope.forGarden(waterSupplyRecords, selectedGardenId) { it.gardenId },
                                    greenhouses = GardenExportScope.forGarden(greenhouses, selectedGardenId) { it.gardenId },
                                    climateReadings = GardenExportScope.forGarden(greenhouseReadings, selectedGardenId) { it.gardenId },
                                    irrigationSystems = GardenExportScope.forGarden(irrigationSystems, selectedGardenId) { it.gardenId },
                                    irrigationRuns = GardenExportScope.forGarden(irrigationRuns, selectedGardenId) { it.gardenId },
                                    completedSeasonalTaskIds = completedTaskIds,
                                    purchases = GardenExportScope.forGarden(gardenPurchases, selectedGardenId) { it.gardenId },
                                    purchaseOrders = GardenExportScope.forGarden(purchaseOrders, selectedGardenId) { it.gardenId },
                                    stockMovements = GardenExportScope.forGarden(stockMovements, selectedGardenId) { it.gardenId },
                                    preservationBatches = GardenExportScope.forGarden(preservationBatches, selectedGardenId) { it.gardenId },
                                    infrastructureOverlays = GardenExportScope.forGarden(infrastructureOverlays, selectedGardenId) { it.gardenId },
                                    propertyInspections = GardenExportScope.forGarden(propertyInspections, selectedGardenId) { it.gardenId },
                                )
                                val stagedReport = runCatching {
                                    com.dachamate.app.data.GardenExportDocument.stage(gardenExportStagingDirectory, exportText)
                                }.getOrElse { error ->
                                    backupStatus = context.getString(
                                        R.string.backup_failed,
                                        error.message ?: "Unknown error",
                                    )
                                    null
                                }
                                if (stagedReport != null) {
                                    pendingGardenExportPath = stagedReport.absolutePath
                                    runCatching {
                                        gardenExportLauncher.launch(
                                            com.dachamate.app.data.GardenExportDocument.suggestedFileName(
                                                gardens.firstOrNull { it.id == selectedGardenId }?.name.orEmpty(),
                                            ),
                                        )
                                    }.onFailure { error ->
                                        pendingGardenExportPath = null
                                        stagedReport.delete()
                                        backupStatus = context.getString(
                                            R.string.backup_failed,
                                            error.message ?: "Unknown error",
                                        )
                                    }
                                }
                            },
                            onCreateBackup = { backupExportLauncher.launch("DachaMate-backup.json") },
                            onRequestBackupRestore = { showBackupRestoreConfirm = true },
                            onRequestRecovery = {
                                recoveryFailed = false
                                showRecoveryDialog = true
                            },
                            onShowPrivacyStatement = { settingsDialogFocusTarget = "privacy"; showPrivacyStatement = true },
                            onShowAccessibilityStatement = { settingsDialogFocusTarget = "accessibility"; showAccessibilityStatement = true },
                            privacyLauncherFocusRequester = privacyLauncherFocusRequester,
                            accessibilityLauncherFocusRequester = accessibilityLauncherFocusRequester,
                        )
                    }
                    }
                }
            }
            }
        }

        if (showPrivacyStatement) {
            PrivacyStatementDialog(onDismiss = { showPrivacyStatement = false })
        }
        if (showAccessibilityStatement) {
            AccessibilityStatementDialog(onDismiss = { showAccessibilityStatement = false })
        }

        if (plantPendingPlacement != null) {
            val pendingPlant = plantPendingPlacement!!
            PlantPlacementDialog(
                plant = pendingPlant,
                zones = gardenZones,
                onDismiss = { plantPendingPlacement = null },
                onSave = { zoneId, positionX, positionY ->
                    updatePlants(plants.map {
                        if (it.id == pendingPlant.id) it.copy(zoneId = zoneId, positionX = positionX, positionY = positionY) else it
                    })
                    plantPendingPlacement = null
                },
            )
        }
        if (plantPendingRemoval != null) {
            val pendingPlant = plantPendingRemoval!!
            AlertDialog(
                onDismissRequest = { plantPendingRemoval = null },
                title = { Text(stringResource(R.string.remove_confirm_title), modifier = Modifier.semantics { heading() }) },
                text = { Text(stringResource(R.string.remove_confirm_body, pendingPlant.name)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            updatePlants(plants.filterNot { it.id == pendingPlant.id })
                            plantPendingRemoval = null
                        },
                    ) {
                        Text(stringResource(R.string.remove_confirm_action), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { plantPendingRemoval = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }

        if (plantPendingLifecycle != null) {
            val pendingPlant = plantPendingLifecycle!!
            UpdatePlantLifecycleDialog(
                currentStage = pendingPlant.lifecycleStage,
                onDismiss = { plantPendingLifecycle = null },
                onSave = { stage ->
                    val assessment = PlantLifecycleProgressionRules.assess(pendingPlant.lifecycleStage, stage)
                    val acceptedStage = assessment.toStage?.takeIf { assessment.allowed }
                    if (acceptedStage != null) {
                        updatePlants(plants.map { if (it.id == pendingPlant.id) it.copy(lifecycleStage = acceptedStage) else it })
                        careEvents = GardenCareStore.append(context, GardenCareEvent(
                            gardenId = selectedGardenId, plantId = pendingPlant.id, plantName = pendingPlant.name,
                            type = "LIFECYCLE_STAGE", note = GardenPlantLifecycle.transitionNote(pendingPlant.lifecycleStage, acceptedStage) ?: acceptedStage,
                        ))
                    }
                    plantPendingLifecycle = null
                },
            )
        }

        if (showCareReminderDialog) {
            CareReminderDialog(
                onDismiss = { showCareReminderDialog = false },
                onSave = { title, plantName, type, dueEpochDay, repeatDays, note ->
                    val reminder = GardenCareReminder(
                        gardenId = selectedGardenId,
                        title = title,
                        plantName = plantName,
                        type = type,
                        dueEpochDay = dueEpochDay,
                        repeatIntervalDays = repeatDays,
                        note = note,
                    )
                    careReminders = GardenCareReminderStore.save(context, careReminders + reminder)
                    if (!GardenReminderScheduler.canPostNotifications(context)) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        GardenReminderScheduler.scheduleCareReminder(context, reminder)
                    }
                    showCareReminderDialog = false
                },
            )
        }

        if (showBackupRestoreConfirm) {
            AlertDialog(
                onDismissRequest = { showBackupRestoreConfirm = false },
                title = { Text(stringResource(R.string.backup_restore_confirm_title), modifier = Modifier.semantics { heading() }) },
                text = { Text(stringResource(R.string.backup_restore_confirm_body)) },
                confirmButton = {
                    Button(onClick = {
                        showBackupRestoreConfirm = false
                        backupRestoreLauncher.launch(arrayOf("application/json"))
                    }) { Text(stringResource(R.string.backup_restore)) }
                },
                dismissButton = {
                    TextButton(onClick = { showBackupRestoreConfirm = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }

        if (showRecoveryDialog) {
            AlertDialog(
                onDismissRequest = { showRecoveryDialog = false },
                title = { Text(stringResource(R.string.recovery_title), modifier = Modifier.semantics { heading() }) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.recovery_body))
                        if (recoveryFailed) {
                            Text(stringResource(R.string.recovery_failed), color = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val recovered = GardenStore.restoreRecoveryCopy(context)
                        if (recovered != null) {
                            // restoreRecoveryCopy already persists the records while retaining
                            // the recovery point; the next ordinary edit will retire that copy.
                            plants = recovered
                            showRecoveryDialog = false
                        } else {
                            recoveryFailed = true
                        }
                    }) {
                        Text(stringResource(R.string.recovery_restore))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRecoveryDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }

        if (showAddDialog) {
            AddPlantDialog(
                onDismiss = { showAddDialog = false },
                zones = gardenZones,
                onSave = { name, variety, bed, interval, stage, zoneId, positionX, positionY, plantedEpochDay, expectedHarvestEpochDay ->
                    updatePlants(
                        plants + GardenPlant(
                            name = name,
                            variety = variety,
                            bed = bed,
                            wateringIntervalDays = interval,
                            nextWateringEpochDay = LocalDate.now().toEpochDay(),
                            gardenId = selectedGardenId,
                            lifecycleStage = stage,
                            plantedEpochDay = plantedEpochDay,
                            expectedHarvestEpochDay = expectedHarvestEpochDay,
                            zoneId = zoneId,
                            positionX = positionX,
                            positionY = positionY,
                        ),
                    )
                    showAddDialog = false
                    selectedTab = 1
                },
            )
        }
        if (showCropRotationDialog) {
            AddCropRotationDialog(
                zones = gardenZones,
                onDismiss = { showCropRotationDialog = false },
                onSave = { zoneId, zoneName, cropName, year ->
                    val family = CropRotationRules.familyForCrop(cropName) ?: "UNKNOWN"
                    cropRotationRecords = cropRotationRecords + CropRotationRules.normalize(
                        CropRotationRecord(gardenId = selectedGardenId, zoneId = zoneId, zoneName = zoneName, cropName = cropName, cropFamily = family, year = year),
                    )
                    CropRotationStore.save(context, cropRotationRecords)
                    showCropRotationDialog = false
                },
            )
        }
        if (showHouseholdMemberDialog) {
            val editingMember = memberBeingEdited
            var memberName by rememberSaveable(editingMember?.id) { mutableStateOf(editingMember?.name.orEmpty()) }
            var memberRelationship by rememberSaveable(editingMember?.id) { mutableStateOf(editingMember?.relationship.orEmpty()) }
            var memberNotes by rememberSaveable(editingMember?.id) { mutableStateOf(editingMember?.notes.orEmpty()) }
            SimpleRecordDialog(
                title = if (editingMember == null) stringResource(R.string.dacha_add_member) else if (context.resources.configuration.locales[0].language == "en") "Edit household member" else "Изменить профиль члена семьи",
                fields = listOf(
                    RecordField(memberName, { memberName = it.take(60) }, stringResource(R.string.dacha_member_name)),
                    RecordField(memberRelationship, { memberRelationship = it.take(40) }, stringResource(R.string.dacha_member_relationship)),
                    RecordField(memberNotes, { memberNotes = it.take(500) }, stringResource(R.string.dacha_notes)),
                ),
                onDismiss = { showHouseholdMemberDialog = false; memberBeingEdited = null },
                onSave = {
                    val member = HouseholdMemberRules.normalize(HouseholdMember(
                        id = editingMember?.id.orEmpty(), gardenId = selectedGardenId, name = memberName,
                        relationship = memberRelationship, notes = memberNotes, active = editingMember?.active ?: true,
                    ))
                    householdMembers = HouseholdMemberRules.upsert(householdMembers, member)
                    HouseholdMemberStore.save(context, householdMembers)
                    dachaTasks = DachaTaskRules.refreshAssigneeNames(dachaTasks, householdMembers, selectedGardenId)
                    DachaTaskStore.save(context, dachaTasks)
                    showHouseholdMemberDialog = false
                    memberBeingEdited = null
                },
                enabled = memberName.isNotBlank() && householdMembers.none {
                    it.gardenId == selectedGardenId && it.id != editingMember?.id &&
                        it.name.equals(memberName.trim(), ignoreCase = true)
                },
            )
        }
        memberPendingDeletion?.let { pending ->
            val english = LanguageStore.getLanguageTag(context) == "en-IN"
            AlertDialog(
                onDismissRequest = { memberPendingDeletion = null },
                title = { Text(if (english) "Remove household profile?" else "Удалить профиль члена семьи?", modifier = Modifier.semantics { heading() }) },
                text = {
                    Text(
                        if (english) "Remove ${pending.name} from this garden? Linked maintenance tasks will be unassigned but keep the recorded assignee name for history. Profiles and assignments in other gardens will not be changed."
                        else "Удалить профиль «${pending.name}» из этой дачи? Связанные задачи обслуживания потеряют связь с профилем, но сохранят записанное имя исполнителя в истории. Профили и назначения в других садах не изменятся."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val (remainingMembers, detachedTasks) = DachaTaskRules.removeProfile(
                                householdMembers, dachaTasks, pending.gardenId, pending.id,
                            )
                            householdMembers = remainingMembers
                            dachaTasks = detachedTasks
                            HouseholdMemberStore.save(context, householdMembers)
                            DachaTaskStore.save(context, dachaTasks)
                            memberPendingDeletion = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(if (english) "Remove profile" else "Удалить профиль") }
                },
                dismissButton = {
                    TextButton(onClick = { memberPendingDeletion = null }) {
                        Text(if (english) "Cancel" else "Отмена")
                    }
                },
            )
        }
        taskPendingDeletion?.let { pending ->
            AlertDialog(
                onDismissRequest = { taskPendingDeletion = null },
                title = { Text(if (LanguageStore.getLanguageTag(context) == "en-IN") "Delete maintenance task?" else "Удалить задачу обслуживания?", modifier = Modifier.semantics { heading() }) },
                text = { Text(if (LanguageStore.getLanguageTag(context) == "en-IN") "This removes only this task from the selected garden. Completed history and tasks in other gardens are not changed." else "Будет удалена только эта задача из выбранного сада. История выполненных задач и задачи других садов не изменятся.") },
                confirmButton = {
                    TextButton(onClick = {
                        dachaTasks = DachaTaskRules.remove(dachaTasks, selectedGardenId, pending.id)
                        DachaTaskStore.save(context, dachaTasks)
                        taskPendingDeletion = null
                    }) { Text(if (LanguageStore.getLanguageTag(context) == "en-IN") "Delete" else "Удалить") }
                },
                dismissButton = {
                    TextButton(onClick = { taskPendingDeletion = null }) { Text(if (LanguageStore.getLanguageTag(context) == "en-IN") "Cancel" else "Отмена") }
                },
            )
        }
        if (showTaskDialog) {
            DachaTaskDialog(
                task = taskBeingEdited,
                initialTitle = taskBeingEdited?.title ?: taskDialogInitialTitle,
                initialCategory = taskBeingEdited?.category ?: taskDialogInitialCategory,
                initialNotes = taskBeingEdited?.notes ?: taskDialogInitialNotes,
                initialDueDate = taskBeingEdited?.dueEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") } ?: taskDialogInitialDueDate,
                onDismiss = {
                    showTaskDialog = false
                    taskBeingEdited = null
                    taskDialogInitialTitle = ""
                    taskDialogInitialCategory = "PROPERTY"
                    taskDialogInitialNotes = ""
                    taskDialogInitialDueDate = ""
                    taskDialogLinkedAssetId = ""
                },
                householdMembers = HouseholdMemberRules.activeForGarden(householdMembers, selectedGardenId),
                householdAssets = householdAssets.filter { it.gardenId == selectedGardenId },
                initialLinkedAssetId = taskBeingEdited?.linkedAssetId ?: taskDialogLinkedAssetId,
                onSave = { title, category, assignee, assigneeMemberId, dueDate, priority, notes, recurrenceDays, linkedAssetId, partsCost, labourCost, currency ->
                    val dueDay = dueDate.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
                    val existing = taskBeingEdited
                    val task = if (existing == null) DachaTask(
                        gardenId = selectedGardenId, title = title, category = category, assignedTo = assignee,
                        assigneeMemberId = assigneeMemberId, dueEpochDay = dueDay, priority = priority, notes = notes,
                        recurrenceIntervalDays = recurrenceDays, linkedAssetId = linkedAssetId,
                        partsCost = partsCost, labourCost = labourCost, maintenanceCurrency = currency,
                    ) else existing.copy(
                        title = title, category = category, assignedTo = assignee, assigneeMemberId = assigneeMemberId,
                        dueEpochDay = dueDay, priority = priority, notes = notes, recurrenceIntervalDays = recurrenceDays,
                        linkedAssetId = linkedAssetId, partsCost = partsCost, labourCost = labourCost,
                        maintenanceCurrency = currency,
                    )
                    dachaTasks = DachaTaskRules.upsert(dachaTasks, DachaTaskRules.assignMember(task, assigneeMemberId, householdMembers))
                    DachaTaskStore.save(context, dachaTasks)
                    showTaskDialog = false
                    taskBeingEdited = null
                    taskDialogInitialTitle = ""
                    taskDialogInitialCategory = "PROPERTY"
                    taskDialogInitialNotes = ""
                    taskDialogLinkedAssetId = ""
                },
            )
        }
        if (showExpenseDialog) {
            GardenExpenseDialog(
                onDismiss = { showExpenseDialog = false },
                onSave = { description, category, amount, cropName, notes ->
                    gardenExpenses = gardenExpenses + GardenExpenseRules.normalize(GardenExpense(gardenId = selectedGardenId, description = description, category = category, amount = amount, cropName = cropName, notes = notes))
                    GardenFinanceStore.saveExpenses(context, gardenExpenses)
                    showExpenseDialog = false
                },
            )
        }
        if (showPurchaseDialog) {
            GardenPurchaseDialog(
                onDismiss = { showPurchaseDialog = false },
                onSave = { name, category, plantName, quantity, unit, totalCost, currency, supplier, expiryDate, notes ->
                    val expiryDay = expiryDate.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
                    val purchaseRecord = GardenPurchaseRules.normalize(
                        GardenPurchase(
                            gardenId = selectedGardenId, name = name, category = category, plantName = plantName,
                            quantity = quantity, unit = unit, totalCost = totalCost, currency = currency,
                            supplier = supplier, expiryEpochDay = expiryDay, notes = notes,
                        ),
                    )
                    if (purchaseRecord.name.isNotBlank() && purchaseRecord.quantity > 0.0) {
                        gardenPurchases = GardenPurchaseStore.save(context, gardenPurchases + purchaseRecord)
                        stockMovements = GardenStockMovementStore.save(context, stockMovements + GardenStockMovementRules.purchaseEntry(purchaseRecord))
                        if (purchaseRecord.totalCost > 0.0) {
                            val expense = GardenExpenseRules.normalize(
                                GardenExpense(
                                    gardenId = selectedGardenId, description = "Purchase: ${purchaseRecord.name}",
                                    category = "SUPPLIES", amount = purchaseRecord.totalCost, currency = purchaseRecord.currency,
                                    spentEpochDay = purchaseRecord.purchasedEpochDay, notes = purchaseRecord.notes,
                                    cropName = purchaseRecord.plantName, purchaseId = purchaseRecord.id,
                                ),
                            )
                            gardenExpenses = gardenExpenses + expense
                            GardenFinanceStore.saveExpenses(context, gardenExpenses)
                        }
                    }
                    showPurchaseDialog = false
                },
            )
        }
        if (purchasePendingUpdate != null) {
            val pending = purchasePendingUpdate!!
            UpdateGardenPurchaseDialog(
                purchaseRecord = pending,
                onDismiss = { purchasePendingUpdate = null },
                onSave = { remaining ->
                    val updated = GardenPurchaseRules.updateRemaining(pending, remaining)
                    if (updated != null) {
                        gardenPurchases = GardenPurchaseStore.save(context, gardenPurchases.map { if (it.id == pending.id) updated else it })
                        GardenStockMovementRules.adjustment(pending, updated)?.let { movement ->
                            stockMovements = GardenStockMovementStore.save(context, stockMovements + movement)
                        }
                    }
                    purchasePendingUpdate = null
                },
            )
        }
        if (purchasePendingConsumption != null) {
            val pending = purchasePendingConsumption!!
            ConsumeGardenPurchaseDialog(
                purchaseRecord = pending,
                onDismiss = { purchasePendingConsumption = null },
                onSave = { quantity, cropName, notes ->
                    val result = GardenStockMovementRules.consume(pending, quantity, cropName, notes)
                    if (result != null) {
                        gardenPurchases = GardenPurchaseStore.save(context, gardenPurchases.map { if (it.id == pending.id) result.updatedPurchase else it })
                        stockMovements = GardenStockMovementStore.save(context, stockMovements + result.movement)
                    }
                    purchasePendingConsumption = null
                },
            )
        }
        if (purchaseOrderDraftPlan != null) {
            val draftPlan = purchaseOrderDraftPlan.orEmpty()
            GardenPurchaseOrderDialog(
                plan = draftPlan,
                onDismiss = { purchaseOrderDraftPlan = null },
                onSave = { supplier, notes ->
                    val order = GardenPurchaseOrderRules.createDraft(
                        gardenId = selectedGardenId,
                        plan = draftPlan,
                        createdEpochDay = LocalDate.now().toEpochDay(),
                        supplier = supplier,
                        notes = notes,
                        existing = purchaseOrders,
                    )
                    if (order != null) {
                        purchaseOrders = GardenPurchaseOrderStore.save(context, purchaseOrders + order)
                    }
                    purchaseOrderDraftPlan = null
                },
            )
        }
        if (showBudgetDialog) {
            GardenBudgetDialog(
                onDismiss = { showBudgetDialog = false },
                onSave = { amount ->
                    GardenFinanceStore.saveBudget(context, GardenBudget(gardenId = selectedGardenId, year = LocalDate.now().year, amount = amount))
                    showBudgetDialog = false
                },
            )
        }
        if (showPropertyDialog) {
            DachaPropertyDialog(
                onDismiss = { showPropertyDialog = false },
                onSave = { name, type, location, condition, notes ->
                    propertyRecords = propertyRecords + DachaRecordRules.property(DachaPropertyRecord(gardenId = selectedGardenId, name = name, type = type, location = location, condition = condition, notes = notes))
                    DachaPropertyStore.save(context, propertyRecords)
                    showPropertyDialog = false
                },
            )
        }
        if (showAssetDialog) {
            HouseholdAssetDialog(
                asset = assetBeingEdited,
                onDismiss = { showAssetDialog = false; assetBeingEdited = null },
                onSave = { name, category, room, condition, notes, manufacturer, model, serial, barcode, purchaseEpoch, purchaseCost, currency, usefulLife, warrantyEpoch, maintenanceInterval ->
                    val existing = assetBeingEdited
                    householdAssets = HouseholdAssetRules.upsert(
                        householdAssets,
                        if (existing == null) HouseholdAsset(
                            gardenId = selectedGardenId, name = name, category = category, room = room, condition = condition, notes = notes,
                            manufacturer = manufacturer, model = model, serialNumber = serial, barcode = barcode, purchaseEpochDay = purchaseEpoch,
                            purchaseCost = purchaseCost, assetCurrency = currency, expectedUsefulLifeYears = usefulLife,
                            warrantyExpiryEpochDay = warrantyEpoch, maintenanceIntervalDays = maintenanceInterval,
                        ) else existing.copy(
                            name = name, category = category, room = room, condition = condition, notes = notes,
                            manufacturer = manufacturer, model = model, serialNumber = serial, barcode = barcode, purchaseEpochDay = purchaseEpoch,
                            purchaseCost = purchaseCost, assetCurrency = currency, expectedUsefulLifeYears = usefulLife,
                            warrantyExpiryEpochDay = warrantyEpoch, maintenanceIntervalDays = maintenanceInterval,
                        ),
                    )
                    HouseholdAssetStore.save(context, householdAssets)
                    showAssetDialog = false
                    assetBeingEdited = null
                },
            )
        }
        assetPendingDeletion?.let { pending ->
            val english = context.resources.configuration.locales[0].language == "en"
            AlertDialog(
                onDismissRequest = { assetPendingDeletion = null },
                title = { Text(if (english) "Delete inventory item?" else "Удалить запись инвентаря?", modifier = Modifier.semantics { heading() }) },
                text = { Text(if (english) "“${pending.name}” will be removed from this garden's local inventory. Existing maintenance tasks are kept." else "«${pending.name}» будет удалено из локального инвентаря этой дачи. Существующие задачи обслуживания сохранятся.") },
                confirmButton = {
                    TextButton(onClick = {
                        householdAssets = HouseholdAssetRules.remove(householdAssets, selectedGardenId, pending.id)
                        HouseholdAssetStore.save(context, householdAssets)
                        assetPendingDeletion = null
                    }) { Text(if (english) "Delete" else "Удалить") }
                },
                dismissButton = {
                    TextButton(onClick = { assetPendingDeletion = null }) { Text(if (english) "Cancel" else "Отмена") }
                },
            )
        }
        if (showUtilityDialog) {
            UtilityReadingDialog(
                onDismiss = { showUtilityDialog = false },
                onSave = { type, reading, unit, notes ->
                    utilityReadings = utilityReadings + DachaRecordRules.utility(UtilityReading(gardenId = selectedGardenId, meterType = type, reading = reading, unit = unit, notes = notes))
                    UtilityReadingStore.save(context, utilityReadings)
                    showUtilityDialog = false
                },
            )
        }
        if (showWaterSupplyDialog) {
            WaterSupplyDialog(
                onDismiss = { showWaterSupplyDialog = false },
                onSave = { name, type, capacity, current, location, notes ->
                    waterSupplyRecords = WaterSupplyStore.save(
                        context,
                        waterSupplyRecords + WaterSupplyRules.normalize(
                            WaterSupplyRecord(gardenId = selectedGardenId, name = name, sourceType = type, capacityLitres = capacity, currentLitres = current, location = location, notes = notes),
                        ),
                    )
                    showWaterSupplyDialog = false
                },
            )
        }
        if (waterSupplyPendingUpdate != null) {
            val pending = waterSupplyPendingUpdate!!
            UpdateWaterSupplyLevelDialog(
                record = pending,
                onDismiss = { waterSupplyPendingUpdate = null },
                onSave = { litres ->
                    val updated = WaterSupplyRules.updateLevel(pending, litres, LocalDate.now().toEpochDay())
                    if (updated != null) {
                        waterSupplyRecords = WaterSupplyStore.save(context, waterSupplyRecords.map { if (it.id == pending.id) updated else it })
                    }
                    waterSupplyPendingUpdate = null
                },
            )
        }
        if (showIrrigationSystemDialog) {
            AddIrrigationSystemDialog(
                zones = gardenZones,
                waterSources = waterSupplyRecords.filter { it.gardenId == selectedGardenId },
                onDismiss = { showIrrigationSystemDialog = false },
                onSave = { name, zoneId, zoneName, sourceId, sourceName, method, days, time, duration, flowRate, notes ->
                    irrigationSystems = IrrigationStore.saveSystems(
                        context,
                        irrigationSystems + IrrigationRules.normalizeSystem(
                            IrrigationSystem(gardenId = selectedGardenId, name = name, zoneId = zoneId, zoneName = zoneName, waterSourceId = sourceId, waterSourceName = sourceName, method = method, scheduleDays = days, startTime = time, durationMinutes = duration, flowRateLitresPerMinute = flowRate, notes = notes),
                        ),
                    )
                    showIrrigationSystemDialog = false
                },
            )
        }
        if (irrigationPendingRun != null) {
            val pending = irrigationPendingRun!!
            AddIrrigationRunDialog(
                system = pending,
                onDismiss = { irrigationPendingRun = null },
                onSave = { duration, litres, notes ->
                    val run = IrrigationRules.normalizeRun(
                        IrrigationRun(gardenId = selectedGardenId, systemId = pending.id, durationMinutes = duration, estimatedLitres = litres, notes = notes),
                    )
                    if (run != null) {
                        irrigationRuns = IrrigationStore.saveRuns(context, irrigationRuns + run)
                        val linkedSource = waterSupplyRecords.firstOrNull { it.id == pending.waterSourceId }
                        if (linkedSource != null && run.estimatedLitres > 0.0) {
                            val updatedSource = IrrigationRules.applyRunToWaterSource(linkedSource, run)
                            if (updatedSource != null) {
                                waterSupplyRecords = WaterSupplyStore.save(context, waterSupplyRecords.map { if (it.id == linkedSource.id) updatedSource else it })
                            }
                        }
                    }
                    irrigationPendingRun = null
                },
            )
        }
        if (showGreenhouseDialog) {
            AddGreenhouseDialog(
                zones = gardenZones.filter { it.type == "GREENHOUSE" },
                onDismiss = { showGreenhouseDialog = false },
                onSave = { name, zoneId, zoneName, covering, area, ventilation, heating, notes ->
                    greenhouses = GreenhouseStore.saveGreenhouses(
                        context,
                        greenhouses + GreenhouseRules.normalizeGreenhouse(
                            GreenhouseRecord(gardenId = selectedGardenId, name = name, zoneId = zoneId, zoneName = zoneName, coveringType = covering, areaSquareMetres = area, ventilation = ventilation, heating = heating, notes = notes),
                        ),
                    )
                    showGreenhouseDialog = false
                },
            )
        }
        if (greenhousePendingReading != null) {
            val pending = greenhousePendingReading!!
            AddGreenhouseReadingDialog(
                greenhouse = pending,
                onDismiss = { greenhousePendingReading = null },
                onSave = { temperature, humidity, notes ->
                    val reading = GreenhouseRules.normalizeReading(
                        GreenhouseClimateReading(gardenId = selectedGardenId, greenhouseId = pending.id, temperatureCelsius = temperature, humidityPercent = humidity, notes = notes),
                    )
                    if (reading != null) greenhouseReadings = GreenhouseStore.saveReadings(context, greenhouseReadings + reading)
                    greenhousePendingReading = null
                },
            )
        }
        if (showVisitDialog) {
            DachaVisitDialog(
                onDismiss = { showVisitDialog = false },
                onSave = { activities, notes ->
                    dachaVisits = dachaVisits + DachaRecordRules.visit(DachaVisit(gardenId = selectedGardenId, activities = activities, notes = notes))
                    DachaVisitStore.save(context, dachaVisits)
                    showVisitDialog = false
                },
            )
        }
        if (showPreservationDialog) {
            AddPreservationBatchDialog(
                batch = preservationBatchBeingEdited,
                harvestOptions = harvestRecords.filter { it.gardenId == selectedGardenId && it.remainingQuantity > 0.0 },
                onDismiss = { showPreservationDialog = false; preservationBatchBeingEdited = null },
                onSave = { crop, method, quantity, unit, notes, harvestRecordId ->
                    val existing = preservationBatchBeingEdited
                    val batch = PreservationBatchRules.normalize(
                        if (existing == null) PreservationBatch(gardenId = selectedGardenId, harvestRecordId = harvestRecordId, cropName = crop, method = method, quantity = quantity, unit = unit, notes = notes)
                        else existing.copy(harvestRecordId = harvestRecordId, cropName = crop, method = method, quantity = quantity, unit = unit, notes = notes),
                    ).let { normalized ->
                        normalized.copy(harvestRecordId = PreservationBatchRules.validHarvestLink(normalized, harvestRecords))
                    }
                    if (batch.quantity > 0.0 && batch.cropName.isNotBlank() && batch.method.isNotBlank()) {
                        preservationBatches = PreservationBatchRules.upsert(preservationBatches, batch)
                        PreservationBatchStore.save(context, preservationBatches)
                    }
                    showPreservationDialog = false
                    preservationBatchBeingEdited = null
                },
            )
        }
        preservationBatchPendingDeletion?.let { pending ->
            val english = context.resources.configuration.locales[0].language == "en"
            AlertDialog(
                onDismissRequest = { preservationBatchPendingDeletion = null },
                title = { Text(if (english) "Delete preservation batch?" else "Удалить заготовку?", modifier = Modifier.semantics { heading() }) },
                text = { Text(if (english) "“${pending.cropName}” will be removed from this garden's preservation journal." else "«${pending.cropName}» будет удалено из журнала заготовок этой дачи.") },
                confirmButton = {
                    TextButton(onClick = {
                        preservationBatches = PreservationBatchRules.remove(preservationBatches, selectedGardenId, pending.id)
                        PreservationBatchStore.save(context, preservationBatches)
                        preservationBatchPendingDeletion = null
                    }) { Text(if (english) "Delete" else "Удалить") }
                },
                dismissButton = { TextButton(onClick = { preservationBatchPendingDeletion = null }) { Text(if (english) "Cancel" else "Отмена") } },
            )
        }
        preservationBatchPendingConversion?.let { pending ->
            val english = context.resources.configuration.locales[0].language == "en"
            AlertDialog(
                onDismissRequest = { preservationBatchPendingConversion = null },
                title = { Text(if (english) "Add preserved produce to inventory?" else "Добавить заготовку в запасы?", modifier = Modifier.semantics { heading() }) },
                text = {
                    Text(
                        if (english) "Add the full ${"%.2f".format(pending.quantity)} ${pending.unit} of ${pending.cropName} (${pending.method}) as a preserved-produce stock lot? This does not create a purchase expense."
                        else "Добавить весь объём ${"%.2f".format(pending.quantity)} ${pending.unit} — ${pending.cropName} (${pending.method}) — как запас готовой продукции? Расход на покупку не создаётся.",
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val conversion = PreservationBatchRules.convertToInventory(pending, gardenPurchases, stockMovements)
                        if (conversion != null) {
                            gardenPurchases = GardenPurchaseStore.save(context, gardenPurchases + conversion.purchase)
                            stockMovements = GardenStockMovementStore.save(context, stockMovements + conversion.movement)
                        }
                        preservationBatchPendingConversion = null
                    }) { Text(if (english) "Add to inventory" else "Добавить") }
                },
                dismissButton = {
                    TextButton(onClick = { preservationBatchPendingConversion = null }) {
                        Text(if (english) "Cancel" else "Отмена")
                    }
                },
            )
        }
        if (showHarvestDialog) {
            AddHarvestDialog(
                onDismiss = { showHarvestDialog = false },
                onSave = { plantName, quantity, unit, storage, notes ->
                    val linkedPlant = gardenPlants.firstOrNull { it.name.equals(plantName, ignoreCase = true) }
                    val linkedZoneName = linkedPlant?.zoneId?.let { zoneId ->
                        gardenZones.firstOrNull { it.id == zoneId }?.name
                    }.orEmpty().ifBlank { linkedPlant?.bed.orEmpty() }
                    val record = HarvestRecordRules.normalize(
                        HarvestRecord(
                            gardenId = selectedGardenId,
                            plantId = linkedPlant?.id.orEmpty(),
                            plantName = plantName,
                            quantity = quantity,
                            unit = unit,
                            storageMethod = storage,
                            notes = notes,
                            zoneName = linkedZoneName,
                            bedName = linkedPlant?.bed.orEmpty(),
                        ),
                    )
                    if (record.quantity > 0.0) {
                        harvestRecords = harvestRecords + record
                        HarvestRecordStore.save(context, harvestRecords)
                        if (linkedPlant != null) {
                            careEvents = GardenCareStore.append(context, GardenCareEvent(
                                gardenId = selectedGardenId, plantId = linkedPlant.id, plantName = linkedPlant.name,
                                type = "HARVESTED", note = "${record.quantity} ${record.unit}",
                            ))
                        }
                    }
                    showHarvestDialog = false
                },
            )
        }
        if (harvestPendingSale != null) {
            val pending = harvestPendingSale!!
            val alreadySold = harvestSales.filter { it.harvestRecordId == pending.id }.sumOf { it.quantity }
            val available = (pending.quantity - alreadySold).coerceAtLeast(0.0)
            AddHarvestSaleDialog(
                record = pending,
                availableQuantity = available,
                onDismiss = { harvestPendingSale = null },
                onSave = { quantity, amount, currency, notes ->
                    val sale = HarvestSaleRules.normalize(HarvestSale(
                        gardenId = selectedGardenId, harvestRecordId = pending.id, cropName = pending.plantName,
                        quantity = quantity, unit = pending.unit, amount = amount, currency = currency, notes = notes,
                    ))
                    if (sale.quantity > 0.0 && sale.amount > 0.0 && sale.quantity <= available) {
                        harvestSales = harvestSales + sale
                        HarvestSaleStore.save(context, harvestSales)
                    }
                    harvestPendingSale = null
                },
            )
        }
        if (harvestPendingUpdate != null) {
            val pending = harvestPendingUpdate!!
            UpdateHarvestRemainingDialog(
                record = pending,
                onDismiss = { harvestPendingUpdate = null },
                onSave = { remaining ->
                    harvestRecords = harvestRecords.map {
                        if (it.id == pending.id) HarvestRecordRules.normalize(it.copy(remainingQuantity = remaining)) else it
                    }
                    HarvestRecordStore.save(context, harvestRecords)
                    harvestPendingUpdate = null
                },
            )
        }
        if (selectedSoilProfile != null) {
            val profile = selectedSoilProfile!!
            AddSoilAmendmentDialog(profile, onDismiss = { selectedSoilProfile = null }) { material, quantity, unit, notes ->
                val entry = SoilAmendment(
                    gardenId = selectedGardenId,
                    soilProfileId = profile.id,
                    zoneId = profile.zoneId,
                    material = material,
                    quantity = quantity,
                    unit = unit,
                    notes = notes,
                )
                soilAmendments = soilAmendments + SoilAmendmentRules.normalize(entry)
                SoilAmendmentStore.save(context, soilAmendments)
                selectedSoilProfile = null
            }
        }
        if (selectedPropertyRecord != null) {
            val record = selectedPropertyRecord!!
            AddPropertyInspectionDialog(record, onDismiss = { selectedPropertyRecord = null }) { condition, defects, action, nextReviewEpochDay ->
                val followUp = action.takeIf { it.isNotBlank() }?.let { title ->
                    DachaTaskRules.normalize(DachaTask(
                        gardenId = selectedGardenId,
                        title = title,
                        category = "PROPERTY",
                        dueEpochDay = nextReviewEpochDay ?: (java.time.LocalDate.now().toEpochDay() + 7L),
                        priority = if (condition.equals("POOR", true) || condition.equals("CRITICAL", true)) "HIGH" else "NORMAL",
                        notes = "Inspection follow-up for ${record.name}",
                    ))
                }
                if (followUp != null) {
                    dachaTasks = dachaTasks + followUp
                    DachaTaskStore.save(context, dachaTasks)
                }
                val entry = PropertyInspectionRules.normalize(PropertyInspection(
                    gardenId = selectedGardenId,
                    propertyId = record.id,
                    condition = condition,
                    defects = defects,
                    recommendedAction = action,
                    followUpTaskId = followUp?.id.orEmpty(),
                    nextReviewEpochDay = nextReviewEpochDay,
                ))
                propertyInspections = PropertyInspectionRules.upsert(propertyInspections, entry)
                PropertyInspectionStore.save(context, propertyInspections)
                selectedPropertyRecord = null
            }
        }

        propertyInspectionPendingDeletion?.let { pending ->
            val english = context.resources.configuration.locales[0].language == "en"
            AlertDialog(
                onDismissRequest = { propertyInspectionPendingDeletion = null },
                title = { Text(if (english) "Delete inspection?" else "Удалить запись осмотра?", modifier = Modifier.semantics { heading() }) },
                text = { Text(if (english) "This dated inspection record will be removed from this property's history." else "Эта запись осмотра будет удалена из истории объекта.") },
                confirmButton = {
                    TextButton(onClick = {
                        propertyInspections = PropertyInspectionRules.remove(
                            propertyInspections, selectedGardenId, pending.propertyId, pending.id,
                        )
                        PropertyInspectionStore.save(context, propertyInspections)
                        propertyInspectionPendingDeletion = null
                    }) { Text(if (english) "Delete" else "Удалить") }
                },
                dismissButton = {
                    TextButton(onClick = { propertyInspectionPendingDeletion = null }) { Text(if (english) "Cancel" else "Отмена") }
                },
            )
        }

        if (showSoilProfileDialog) {
            AddSoilProfileDialog(
                zones = gardenZones,
                profile = soilProfileBeingEdited,
                onDismiss = { showSoilProfileDialog = false; soilProfileBeingEdited = null },
                onSave = { zoneId, zoneName, ph, texture, organicMatter, notes ->
                    val existing = soilProfileBeingEdited
                    val profile = SoilProfileRules.normalize(
                        if (existing == null) SoilProfile(gardenId = selectedGardenId, zoneId = zoneId, zoneName = zoneName, ph = ph, texture = texture, organicMatter = organicMatter, notes = notes)
                        else existing.copy(zoneId = zoneId, zoneName = zoneName, ph = ph, texture = texture, organicMatter = organicMatter, notes = notes),
                    )
                    soilProfiles = SoilProfileRules.upsert(soilProfiles, profile)
                    SoilProfileStore.save(context, soilProfiles)
                    showSoilProfileDialog = false
                    soilProfileBeingEdited = null
                },
            )
        }
        soilProfilePendingDeletion?.let { pending ->
            val english = context.resources.configuration.locales[0].language == "en"
            AlertDialog(
                onDismissRequest = { soilProfilePendingDeletion = null },
                title = { Text(if (english) "Delete soil profile?" else "Удалить профиль почвы?", modifier = Modifier.semantics { heading() }) },
                text = { Text(if (english) "The profile and its linked amendment history for this garden will be removed." else "Профиль и связанная с ним история внесения добавок для этой дачи будут удалены.") },
                confirmButton = {
                    TextButton(onClick = {
                        soilProfiles = SoilProfileRules.remove(soilProfiles, selectedGardenId, pending.id)
                        soilAmendments = soilAmendments.filterNot { it.gardenId == selectedGardenId && it.soilProfileId == pending.id }
                        SoilProfileStore.save(context, soilProfiles)
                        SoilAmendmentStore.save(context, soilAmendments)
                        soilProfilePendingDeletion = null
                    }) { Text(if (english) "Delete" else "Удалить") }
                },
                dismissButton = { TextButton(onClick = { soilProfilePendingDeletion = null }) { Text(if (english) "Cancel" else "Отмена") } },
            )
        }
        if (showSeedBatchDialog) {
            AddSeedBatchDialog(
                onDismiss = { showSeedBatchDialog = false },
                onSave = { plantName, variety, supplier, quantity, sown, germinated, expiry, acquired ->
                    val expiryDay = expiry.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
                    val acquiredDay = acquired.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
                    val batch = SeedBatch(
                        gardenId = selectedGardenId,
                        plantName = plantName,
                        variety = variety,
                        supplier = supplier,
                        quantity = quantity,
                        sownCount = sown,
                        germinatedCount = germinated,
                        expiryEpochDay = expiryDay,
                        acquiredEpochDay = acquiredDay,
                    )
                    seedBatches = (seedBatches + SeedBatchRules.normalize(batch))
                    SeedBatchStore.save(context, seedBatches)
                    showSeedBatchDialog = false
                },
            )
        }
        if (batchPendingGermination != null) {
            val pendingBatch = batchPendingGermination!!
            UpdateGerminationDialog(
                batch = pendingBatch,
                onDismiss = { batchPendingGermination = null },
                onSave = { germinated ->
                    seedBatches = seedBatches.map {
                        if (it.id == pendingBatch.id) SeedBatchRules.normalize(it.copy(germinatedCount = germinated)) else it
                    }
                    SeedBatchStore.save(context, seedBatches)
                    batchPendingGermination = null
                },
            )
        }
        if (showAddZoneDialog) {
            AddZoneDialog(
                onDismiss = { showAddZoneDialog = false },
                onSave = { name, type ->
                    addZone(name, type)
                    showAddZoneDialog = false
                },
            )
        }
        if (showProtectionLogDialog) {
            ProtectionObservationDialog(
                onDismiss = { showProtectionLogDialog = false },
                onSave = { plantName, category, severity, symptoms, action, followUpDate ->
                    val eventType = if (category == "PEST") "PEST_TREATMENT" else "HEALTH_NOTE"
                    val note = "${context.getString(R.string.protection_severity_label)}: $severity\n${context.getString(R.string.protection_symptoms_label)}: $symptoms\n${context.getString(R.string.protection_action_label)}: $action"
                    careEvents = GardenCareStore.append(context, GardenCareEvent(gardenId = selectedGardenId, plantName = plantName, type = eventType, note = note))
                    val followUpDay = runCatching { LocalDate.parse(followUpDate).toEpochDay() }.getOrNull()
                    if (followUpDay != null && followUpDay >= LocalDate.now().toEpochDay()) {
                        val reminder = GardenCareReminder(gardenId = selectedGardenId, title = context.getString(R.string.protection_follow_up_title, plantName), plantName = plantName, type = "PEST_CHECK", dueEpochDay = followUpDay, note = context.getString(R.string.protection_follow_up_note))
                        careReminders = GardenCareReminderStore.save(context, careReminders + reminder)
                        if (!GardenReminderScheduler.canPostNotifications(context)) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else GardenReminderScheduler.scheduleCareReminder(context, reminder)
                    }
                    showProtectionLogDialog = false
                },
            )
        }
        if (showCareEventDialog) {
            AddCareEventDialog(
                onDismiss = { showCareEventDialog = false },
                onSave = { plantName, type, note ->
                    careEvents = GardenCareStore.append(
                        context,
                        GardenCareEvent(
                            gardenId = selectedGardenId,
                            plantName = plantName,
                            type = type,
                            note = note,
                        ),
                    )
                    showCareEventDialog = false
                    selectedTab = 3
                },
            )
        }
        if (showAddGardenDialog) {
            AddGardenDialog(
                onDismiss = { showAddGardenDialog = false },
                onSave = { name ->
                    addGarden(name)
                    showAddGardenDialog = false
                },
            )
        }
        if (showGardenManager) {
            GardenManagerDialog(
                gardens = gardens,
                selectedGardenId = selectedGardenId,
                onSelect = { selectGarden(it); showGardenManager = false },
                onAdd = { showGardenManager = false; showAddGardenDialog = true },
                onDismiss = { showGardenManager = false },
            )
        }
        if (showThemeGallery) {
            ProvideDachaWindowLayout { dialogWindowLayout ->
                DachaThemeGalleryDialog(
                    activeThemeId = selectedThemeId,
                    activeThemeMode = activeThemeMode,
                    textScalePercent = textScalePercent,
                    isRussian = context.resources.configuration.locales[0].language != "en",
                    isTwoPane = dialogWindowLayout.widthClass.useNavigationRail,
                    onApply = { themeId, mode ->
                        selectedThemeId = DachaMateThemeStore.saveThemeId(context, themeId)
                        selectedThemeModeId = DachaMateThemeStore.saveThemeMode(context, mode).id
                        showThemeGallery = false
                    },
                    onDismiss = { showThemeGallery = false },
                )
            }
        }
        if (showLaunchOverlay) {
            DachaMateLaunchOverlay(onDismiss = { showLaunchOverlay = false })
        }
    }
}
}

@Composable
private fun MetricCard(modifier: Modifier, label: String, value: String) {
    DachaMetricTile(
        label = label,
        value = value,
        icon = Icons.Filled.LocalFlorist,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlantRow(
    plant: GardenPlant,
    onWater: () -> Unit,
    onRemove: (() -> Unit)?,
    onPosition: (() -> Unit)? = null,
    onPhoto: (() -> Unit)? = null,
    careHistory: List<GardenCareEvent> = emptyList(),
    onStageChange: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val semantic = LocalDachaMateColors.current
    val appLocale = context.resources.configuration.locales[0]
    val stageGuidance = PlantStageGuidanceRules.forStage(plant.lifecycleStage)
    val english = appLocale.language == "en"
    val days = plant.nextWateringEpochDay - LocalDate.now().toEpochDay()
    val status = when {
        days < 0 -> stringResource(R.string.overdue, -days)
        days == 0L -> stringResource(R.string.today)
        days == 1L -> stringResource(R.string.tomorrow)
        else -> stringResource(R.string.in_days, days.toInt())
    }
    val date = runCatching {
        LocalDate.ofEpochDay(plant.nextWateringEpochDay).format(DateTimeFormatter.ofPattern("d MMM", appLocale))
    }.getOrDefault("")
    val plantedDate = runCatching { LocalDate.ofEpochDay(plant.plantedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", appLocale)) }.getOrDefault("")
    val expectedHarvestDate = plant.expectedHarvestEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", appLocale)) }.getOrNull() }
    val photoBitmap = remember(plant.photoFileName) { PlantPhotoStore.loadBitmap(context, plant.photoFileName) }
    val statusBadgeContainer = when {
        days < 0 -> MaterialTheme.colorScheme.errorContainer
        days == 0L -> semantic.softHighlightSurface
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val statusBadgeContent = when {
        days < 0 -> MaterialTheme.colorScheme.error
        days == 0L -> semantic.warning
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    plant.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                DachaStatusBadge(
                    label = status,
                    icon = Icons.Filled.WaterDrop,
                    containerColor = statusBadgeContainer,
                    contentColor = statusBadgeContent,
                )
            }
            if (photoBitmap != null) {
                Image(
                    bitmap = photoBitmap.asImageBitmap(),
                    contentDescription = plant.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            val detail = listOf(plant.variety, plant.bed).filter { it.isNotBlank() }.joinToString(" · ")
            if (detail.isNotBlank()) {
                Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                stringResource(R.string.lifecycle_stage, lifecycleStageLabel(plant.lifecycleStage)),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
            )
            stageGuidance?.let { guidance ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (english) guidance.titleEn else guidance.titleRu, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                        Text(if (english) guidance.detailEn else guidance.detailRu, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text(
                stringResource(R.string.plant_planted_date) + ": " + plantedDate,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            if (expectedHarvestDate != null) {
                Text(
                    stringResource(R.string.plant_harvest_expected, expectedHarvestDate),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                "$date  •  ${stringResource(R.string.interval_label, plant.wateringIntervalDays)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            if (careHistory.isNotEmpty()) {
                var showAllLifecycleHistory by rememberSaveable(plant.id) { mutableStateOf(false) }
                val visibleHistory = if (showAllLifecycleHistory) careHistory else careHistory.take(5)
                Text(stringResource(R.string.plant_lifecycle_history), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                visibleHistory.forEach { event ->
                    val eventDate = runCatching { LocalDate.ofEpochDay(event.epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", appLocale)) }.getOrDefault("")
                    val transition = GardenPlantLifecycle.transitionFromNote(event.note)
                    val eventLabel = if (event.type == "HARVESTED") stringResource(R.string.plant_harvest_recorded) else transition?.let { "${lifecycleStageLabel(it.first)} → ${lifecycleStageLabel(it.second)}" } ?: lifecycleStageLabel(event.note)
                    Text(stringResource(R.string.plant_lifecycle_event, eventDate, eventLabel), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                if (careHistory.size > 5) {
                    TextButton(onClick = { showAllLifecycleHistory = !showAllLifecycleHistory }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Text(if (showAllLifecycleHistory) stringResource(R.string.plant_history_show_less) else stringResource(R.string.plant_history_show_all, careHistory.size))
                    }
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = onWater,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.mark_watered))
                }
                if (onPosition != null) {
                    OutlinedButton(onClick = onPosition, shape = RoundedCornerShape(14.dp), modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.garden_place_plant))
                    }
                }
                if (onPhoto != null) {
                    OutlinedButton(onClick = onPhoto, shape = RoundedCornerShape(14.dp), modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.plant_add_photo))
                    }
                }
                if (onStageChange != null) {
                    TextButton(onClick = onStageChange, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Text(stringResource(R.string.plant_stage_update))
                    }
                }
                if (onRemove != null) {
                    TextButton(onClick = onRemove, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    DachaEmptyStateCard(
        icon = Icons.Filled.LocalFlorist,
        title = stringResource(R.string.empty_plants_title),
        body = stringResource(R.string.empty_plants_body),
    )
}

@Composable
private fun UpdatePlantLifecycleDialog(currentStage: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val canonicalCurrentStage = GardenPlantLifecycle.normalize(currentStage)
    val availableStages = PlantLifecycleProgressionRules.nextStages(canonicalCurrentStage)
    var selected by rememberSaveable(canonicalCurrentStage) { mutableStateOf(availableStages.firstOrNull().orEmpty()) }
    val assessment = selected.takeIf { it.isNotBlank() }?.let {
        PlantLifecycleProgressionRules.assess(canonicalCurrentStage, it)
    }
    val english = LocalContext.current.resources.configuration.locales[0].language == "en"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.plant_stage_dialog_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.plant_stage_current, lifecycleStageLabel(canonicalCurrentStage)), color = Muted, style = MaterialTheme.typography.bodySmall)
                availableStages.forEach { stage ->
                    TextButton(onClick = { selected = stage }, modifier = Modifier.fillMaxWidth()) {
                        Text((if (selected == stage) "✓ " else "") + lifecycleStageLabel(stage), color = if (selected == stage) Forest else Muted)
                    }
                }
                assessment?.let { Text(if (english) it.reasonEn else it.reasonRu, color = Muted, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = { assessment?.takeIf { it.allowed }?.let { onSave(it.toStage!!) } }, enabled = assessment?.allowed == true) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun lifecycleStageLabel(stage: String): String = stringResource(when (stage) {
    "SEEDLING" -> R.string.plant_stage_seedling
    "GROWING" -> R.string.plant_stage_growing
    "FLOWERING" -> R.string.plant_stage_flowering
    "FRUITING" -> R.string.plant_stage_fruiting
    "HARVEST_READY" -> R.string.plant_stage_harvest_ready
    "DORMANT" -> R.string.plant_stage_dormant
    else -> R.string.plant_stage_seedling
})

@Composable
private fun AddPlantDialog(
    zones: List<GardenZone>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String, String, Int, Int, Long, Long?) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var variety by rememberSaveable { mutableStateOf("") }
    var bed by rememberSaveable { mutableStateOf("") }
    var interval by rememberSaveable { mutableStateOf("7") }
    var stage by rememberSaveable { mutableStateOf("SEEDLING") }
    var stageMenuExpanded by remember { mutableStateOf(false) }
    var selectedZoneId by rememberSaveable { mutableStateOf(zones.firstOrNull()?.id.orEmpty()) }
    var positionX by rememberSaveable { mutableStateOf("1") }
    var positionY by rememberSaveable { mutableStateOf("1") }
    var plantedDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var expectedHarvestDate by rememberSaveable { mutableStateOf("") }
    var showValidation by remember { mutableStateOf(false) }
    var showDateValidation by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(
                modifier = Modifier
                    .testTag("add_plant_dialog_content")
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(name, { name = it; showValidation = false }, label = { Text(stringResource(R.string.field_name)) }, singleLine = true)
                OutlinedTextField(variety, { variety = it }, label = { Text(stringResource(R.string.field_variety)) }, singleLine = true)
                OutlinedTextField(bed, { bed = it }, label = { Text(stringResource(R.string.field_bed)) }, singleLine = true)
                OutlinedTextField(interval, { interval = it.filter(Char::isDigit).take(2) }, label = { Text(stringResource(R.string.field_interval)) }, singleLine = true)
                Box {
                    OutlinedButton(onClick = { stageMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("${stringResource(R.string.lifecycle_stage_input)}: ${lifecycleStageLabel(stage)}")
                    }
                    DropdownMenu(expanded = stageMenuExpanded, onDismissRequest = { stageMenuExpanded = false }) {
                        GardenPlantLifecycle.stages.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(lifecycleStageLabel(option)) },
                                onClick = { stage = option; stageMenuExpanded = false },
                            )
                        }
                    }
                }
                OutlinedTextField(plantedDate, { plantedDate = it.take(10) }, label = { Text(stringResource(R.string.plant_planted_date)) }, singleLine = true)
                OutlinedTextField(expectedHarvestDate, { expectedHarvestDate = it.take(10) }, label = { Text(stringResource(R.string.plant_expected_harvest_date)) }, singleLine = true)
                if (zones.isNotEmpty()) {
                    Text(stringResource(R.string.garden_zone_label), fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        zones.forEach { zone ->
                            TextButton(onClick = { selectedZoneId = zone.id }, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = (if (selectedZoneId == zone.id) "✓ " else "") + zone.name,
                                    color = if (selectedZoneId == zone.id) Forest else Muted,
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(positionX, { positionX = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.garden_position_x)) }, singleLine = true)
                    OutlinedTextField(positionY, { positionY = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f).testTag("add_plant_position_y"), label = { Text(stringResource(R.string.garden_position_y)) }, singleLine = true)
                }
                if (showValidation) Text(stringResource(R.string.validation_name), color = MaterialTheme.colorScheme.error)
                if (showDateValidation) Text(stringResource(R.string.plant_dates_validation), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(onClick = {
                val planted = runCatching { LocalDate.parse(plantedDate).toEpochDay() }.getOrNull()
                val expected = expectedHarvestDate.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
                showValidation = name.isBlank()
                showDateValidation = planted == null || (expectedHarvestDate.isNotBlank() && (expected == null || expected < planted))
                if (name.isNotBlank() && planted != null && (expectedHarvestDate.isBlank() || (expected != null && expected >= planted))) {
                    onSave(name.trim(), variety.trim(), bed.trim(), interval.toIntOrNull()?.coerceIn(1, 60) ?: 7, stage.ifBlank { "SEEDLING" }, selectedZoneId, positionX.toIntOrNull()?.coerceIn(1, 10) ?: 1, positionY.toIntOrNull()?.coerceIn(1, 10) ?: 1, planted, expected)
                }
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun markWatered(plants: List<GardenPlant>, id: String): List<GardenPlant> {
    val today = LocalDate.now().toEpochDay()
    return plants.map { plant ->
        if (plant.id == id) {
            plant.copy(
                nextWateringEpochDay = WateringSchedule.nextWateringEpochDay(today, plant.wateringIntervalDays),
                timesWatered = plant.timesWatered + 1,
            )
        } else plant
    }
}


@Composable
private fun AddGardenDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_garden_title), modifier = Modifier.semantics { heading() }) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(stringResource(R.string.garden_name)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name.trim()) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun GardenManagerDialog(
    gardens: List<GardenProfile>,
    selectedGardenId: String,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_gardens), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                gardens.forEach { garden ->
                    TextButton(onClick = { onSelect(garden.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = (if (garden.id == selectedGardenId) "✓ " else "") + garden.name,
                            color = if (garden.id == selectedGardenId) Forest else Muted,
                        )
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onAdd) { Text(stringResource(R.string.add_garden)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun CareEventRow(event: GardenCareEvent) {
    val semantic = LocalDachaMateColors.current
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching {
        LocalDate.ofEpochDay(event.epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }.getOrDefault("")
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (semantic.isDark) 0.35f else 0.18f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (event.type == "WATERED") Icons.Filled.WaterDrop else Icons.AutoMirrored.Filled.EventNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.plantName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(R.string.care_event_type, event.type.replace('_', ' ').lowercase()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                if (event.note.isNotBlank()) Text(event.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(date, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun AddCareEventDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var plantName by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf("HEALTH_NOTE") }
    var note by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_journal_entry), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = plantName,
                    onValueChange = { plantName = it.take(80) },
                    label = { Text(stringResource(R.string.journal_plant_name)) },
                    singleLine = true,
                )
                Text(stringResource(R.string.journal_category), fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    GardenCareEventRules.types.forEach { type ->
                        TextButton(onClick = { selectedType = type }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = (if (selectedType == type) "✓ " else "") + type.replace('_', ' ').lowercase(),
                                color = if (selectedType == type) Forest else Muted,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(1000) },
                    label = { Text(stringResource(R.string.journal_note)) },
                    minLines = 2,
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (plantName.isNotBlank()) onSave(plantName.trim(), selectedType, note.trim()) }, enabled = plantName.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun shareGardenData(context: Context, report: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "DachaMate complete garden and dacha export")
        putExtra(Intent.EXTRA_TEXT, report)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.export_garden)))
}

@Composable
private fun PlantGuideCard(guide: PlantGuide, languageTag: String, region: PlantingRegion) {
    val english = languageTag == "en-IN"
    val locale = Locale.forLanguageTag(languageTag)
    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    fun opportunitySummary(phase: PlantingPhase, label: String): String? {
        val opportunity = PlantingCalendarPlanner.nextOpportunity(guide.id, region, phase, today) ?: return null
        val dates = "${opportunity.startDate.format(dateFormatter)} – ${opportunity.endDate.format(dateFormatter)}"
        val state = when (opportunity.timing) {
            PlantingTiming.IN_WINDOW -> if (english) "active window" else "подходящий период"
            PlantingTiming.UPCOMING -> if (english) "upcoming" else "предстоящий период"
        }
        return "$label: $dates · $state"
    }
    val plantingMethod = PlantingCalendarRules.windowFor(guide.id, region)?.method
    val sowingOpportunity = if (plantingMethod == "INDOOR_START") {
        opportunitySummary(PlantingPhase.INDOOR_SOWING, if (english) "Next indoor sowing" else "Следующий посев на рассаду")
    } else null
    val outdoorLabel = when (plantingMethod) {
        "TRANSPLANT" -> if (english) "Transplant outdoors" else "Высадка саженцев"
        "PLANT_SETS" -> if (english) "Plant sets/cloves" else "Посадка севка/зубков"
        else -> if (english) "Outdoor sowing/planting" else "Посев/посадка в грунт"
    }
    val outdoorOpportunity = opportunitySummary(PlantingPhase.OUTDOOR_PLANTING, outdoorLabel)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(if (english) guide.nameEn else guide.nameRu, fontWeight = FontWeight.Bold, color = Forest, style = MaterialTheme.typography.titleMedium)
            PlantingCalendarRules.windowFor(guide.id, region)?.let { window ->
                GuideLine(stringResource(R.string.guide_calendar), PlantingCalendarRules.describe(window, languageTag))
            }
            sowingOpportunity?.let { Text(it, color = Forest, style = MaterialTheme.typography.bodySmall) }
            outdoorOpportunity?.let { Text(it, color = Forest, style = MaterialTheme.typography.bodySmall) }
            GuideLine(stringResource(R.string.guide_season), if (english) guide.seasonEn else guide.seasonRu)
            GuideLine(stringResource(R.string.guide_light), if (english) guide.lightEn else guide.lightRu)
            GuideLine(stringResource(R.string.guide_soil), if (english) guide.soilEn else guide.soilRu)
            GuideLine(stringResource(R.string.guide_water), if (english) guide.waterEn else guide.waterRu)
            PlantTemperatureKnowledgeBase.find(guide.id)?.let { temperature ->
                GuideLine(if (english) "Temperature guidance" else "Температурный режим", temperature.describe(languageTag))
            }
            GuideLine(stringResource(R.string.guide_companions), if (english) guide.companionsEn else guide.companionsRu)
            CompanionPlantingRules.companionsFor(guide.id, languageTag).takeIf { it.isNotEmpty() }?.let { companions ->
                GuideLine(if (english) "Beneficial neighbours" else "Полезные соседи", companions.joinToString(", "))
            }
            CompanionPlantingRules.cautionsFor(guide.id, languageTag).takeIf { it.isNotEmpty() }?.let { cautions ->
                GuideLine(if (english) "Use separation / rotation caution" else "Учитывайте раздельную посадку и севооборот", cautions.joinToString(", "))
            }
            CompanionPairCheck(guide = guide, languageTag = languageTag)
            GuideLine(
                if (english) "Companion data note" else "Примечание о совместимости",
                if (english) "Only curated pairs are listed. An unlisted pairing means no curated guidance is available; it does not mean the plants are incompatible."
                else "Указаны только проверенные в справочнике сочетания. Отсутствие пары означает, что рекомендация не составлена, а не то, что растения несовместимы."
            )
            GuideLine(stringResource(R.string.guide_avoid), if (english) guide.avoidEn else guide.avoidRu)
            GuideLine(stringResource(R.string.guide_advice), if (english) guide.adviceEn else guide.adviceRu)
            PlantFeedingKnowledgeBase.find(guide.id)?.let { feeding ->
                GuideLine(stringResource(R.string.guide_feeding), if (english) feeding.feedingEn else feeding.feedingRu)
                GuideLine(stringResource(R.string.guide_feeding_timing), if (english) feeding.timingEn else feeding.timingRu)
                GuideLine(stringResource(R.string.guide_feeding_caution), if (english) feeding.cautionEn else feeding.cautionRu)
            }
        }
    }
}

@Composable
private fun GuideLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold, color = Forest, style = MaterialTheme.typography.labelMedium)
        Text(value, color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}


@Composable
private fun SeedBatchCard(batch: SeedBatch, onUpdate: () -> Unit) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val acquired = batch.acquiredEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrNull() }
    val expiry = batch.expiryEpochDay?.let {
        runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrNull()
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(batch.plantName, fontWeight = FontWeight.Bold, color = Forest)
            if (batch.variety.isNotBlank()) Text(batch.variety, color = Muted)
            if (batch.supplier.isNotBlank()) Text(stringResource(R.string.seed_supplier, batch.supplier), color = Muted)
            if (acquired != null) Text(stringResource(R.string.seed_acquired, acquired), color = Muted)
            Text(stringResource(R.string.seed_quantity, batch.quantity), color = Muted)
            Text(stringResource(R.string.seed_germination, batch.germinatedCount, batch.sownCount, SeedBatchRules.germinationPercent(batch)), color = Forest)
            if (expiry != null) Text(stringResource(R.string.seed_expiry, expiry), color = Muted)
            Button(onClick = onUpdate, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.seed_update_germination))
            }
        }
    }
}

@Composable
private fun AddSeedBatchDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int, Int, String, String) -> Unit,
) {
    var plantName by rememberSaveable { mutableStateOf("") }
    var variety by rememberSaveable { mutableStateOf("") }
    var supplier by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("0") }
    var sown by rememberSaveable { mutableStateOf("0") }
    var germinated by rememberSaveable { mutableStateOf("0") }
    var expiry by rememberSaveable { mutableStateOf("") }
    var acquired by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val acquisitionDateValid = runCatching { LocalDate.parse(acquired) }.isSuccess
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.seed_add_batch), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(plantName, { plantName = it.take(80) }, label = { Text(stringResource(R.string.seed_plant_name)) }, singleLine = true)
                OutlinedTextField(variety, { variety = it.take(80) }, label = { Text(stringResource(R.string.seed_variety)) }, singleLine = true)
                OutlinedTextField(supplier, { supplier = it.take(80) }, label = { Text(stringResource(R.string.seed_supplier_label)) }, singleLine = true)
                OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit).take(6) }, label = { Text(stringResource(R.string.seed_quantity_label)) }, singleLine = true)
                OutlinedTextField(sown, { sown = it.filter(Char::isDigit).take(6) }, label = { Text(stringResource(R.string.seed_sown_count)) }, singleLine = true)
                OutlinedTextField(germinated, { germinated = it.filter(Char::isDigit).take(6) }, label = { Text(stringResource(R.string.seed_germinated_count)) }, singleLine = true)
                OutlinedTextField(
                    acquired,
                    { acquired = it.take(10) },
                    label = { Text(stringResource(R.string.seed_acquired_input)) },
                    singleLine = true,
                    isError = !acquisitionDateValid,
                    supportingText = { if (!acquisitionDateValid) Text(stringResource(R.string.seed_acquired_invalid)) },
                )
                OutlinedTextField(expiry, { expiry = it.take(10) }, label = { Text(stringResource(R.string.seed_expiry_input)) }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (plantName.isNotBlank()) onSave(
                        plantName.trim(), variety.trim(), supplier.trim(),
                        quantity.toIntOrNull() ?: 0, sown.toIntOrNull() ?: 0,
                        germinated.toIntOrNull() ?: 0, expiry.trim(), acquired.trim(),
                    )
                },
                enabled = plantName.isNotBlank() && acquisitionDateValid,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun UpdateGerminationDialog(batch: SeedBatch, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var count by rememberSaveable(batch.id) { mutableStateOf(batch.germinatedCount.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.seed_update_germination), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.seed_germination_hint, batch.sownCount))
                OutlinedTextField(
                    value = count,
                    onValueChange = { count = it.filter(Char::isDigit).take(6) },
                    label = { Text(stringResource(R.string.seed_germinated_count)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave((count.toIntOrNull() ?: 0).coerceIn(0, batch.sownCount)) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GardenPlanner(
    zones: List<GardenZone>,
    plants: List<GardenPlant>,
    onPosition: (GardenPlant) -> Unit,
    overlays: List<GardenInfrastructureOverlay> = emptyList(),
    onMove: (GardenPlant, String, Int, Int) -> Unit = { _, _, _, _ -> },
    onAddOverlay: (GardenInfrastructureOverlay) -> Unit = {},
    onRemoveOverlay: (String) -> Unit = {},
) {
    var gridBounds by remember { mutableStateOf<Map<String, Rect>>(emptyMap()) }
    val latestGridBounds = rememberUpdatedState(gridBounds)
    var plantBeingMoved by remember { mutableStateOf<GardenPlant?>(null) }
    val latestPlantBeingMoved = rememberUpdatedState(plantBeingMoved)
    val latestOnMove = rememberUpdatedState(onMove)
    LaunchedEffect(plantBeingMoved?.id, plants) {
        val selectedPlantId = plantBeingMoved?.id ?: return@LaunchedEffect
        plantBeingMoved = plants.firstOrNull { it.id == selectedPlantId }
    }
    if (zones.isEmpty()) {
        Text(stringResource(R.string.garden_planner_empty), color = Muted)
        return
    }
    zones.forEach { zone ->
        val zonePlants = plants.filter { it.zoneId == zone.id }
        val zoneOverlays = GardenInfrastructureOverlayRules.forZone(overlays, zone.gardenId, zone.id)
        val overlayTypeLabels = zoneOverlays.associate { overlay ->
            overlay.id to when (overlay.type) {
                "PATH" -> stringResource(R.string.garden_overlay_path)
                "BED" -> stringResource(R.string.garden_overlay_bed)
                "FENCE" -> stringResource(R.string.garden_overlay_fence)
                "SHED" -> stringResource(R.string.garden_overlay_shed)
                "WATER" -> stringResource(R.string.garden_overlay_water)
                "GREENHOUSE" -> stringResource(R.string.garden_overlay_greenhouse)
                else -> stringResource(R.string.garden_overlay_other)
            }
        }
        val positionedCells = zonePlants.map { it.positionX to it.positionY }.distinct().size
        var showOverlayDialog by remember(zone.id) { mutableStateOf(false) }
        var overlayBeingEdited by remember(zone.id) { mutableStateOf<GardenInfrastructureOverlay?>(null) }
        var overlayPendingRemoval by remember(zone.id) { mutableStateOf<GardenInfrastructureOverlay?>(null) }
        var overlayFocusReturn by remember { mutableStateOf<FocusRequester?>(null) }
        var restoreOverlayFocus by remember { mutableStateOf(false) }
        LaunchedEffect(restoreOverlayFocus) {
            if (restoreOverlayFocus) {
                overlayFocusReturn?.requestFocus()
                restoreOverlayFocus = false
            }
        }
        val addOverlayFocusRequester = remember(zone.id) { FocusRequester() }
        val removeOverlayConfirmationFocusRequester = remember(zone.id) { FocusRequester() }
        val moveSelectionBelongsToZone = plantBeingMoved?.let { moving ->
            moving.zoneId == zone.id ||
                (zones.none { candidate -> candidate.id == moving.zoneId } && zones.firstOrNull()?.id == zone.id)
        } == true
        val cancelMoveFocusRequester = remember(zone.id) { FocusRequester() }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(zone.name, fontWeight = FontWeight.Bold, color = Forest, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.garden_zone_type, zone.type.lowercase()), color = Muted, style = MaterialTheme.typography.labelSmall)
                Text(stringResource(R.string.garden_drag_hint), color = Muted, style = MaterialTheme.typography.labelSmall)
                if (moveSelectionBelongsToZone) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            stringResource(R.string.garden_move_target_hint, plantBeingMoved!!.name),
                            color = Forest,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = { plantBeingMoved = null },
                            // TextButton owns its focus target; do not wrap it in a
                            // second requester/focus node that competes with the button.
                            modifier = Modifier
                                // Attach the requester to the TextButton's own focus target;
                                // adding another focusable node here creates competing targets.
                                .focusRequester(cancelMoveFocusRequester)
                                .onPreviewKeyEvent { event ->
                                    if (
                                        event.type == KeyEventType.KeyUp &&
                                        (event.key == Key.Escape || event.key == Key.Enter ||
                                            event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                    ) {
                                        plantBeingMoved = null
                                        true
                                    } else false
                                }
                                .focusable(),
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                }
                var draggedPlant by remember(zone.id) { mutableStateOf<GardenPlant?>(null) }
                var dragTargetRoot by remember(zone.id) { mutableStateOf(Offset.Zero) }
                var gridCoordinates by remember(zone.id) { mutableStateOf<LayoutCoordinates?>(null) }
                val latestGridCoordinates = rememberUpdatedState(gridCoordinates)
                Box(
                    Modifier.fillMaxWidth().height(480.dp)
                        .testTag("garden_planner_grid_${zone.id}")
                        .onGloballyPositioned { coordinates ->
                            // boundsInRoot() is clipped by ancestor scroll containers. Keep the
                            // grid's full layout rectangle so row/column mapping remains 10x10
                            // even when only part of a destination zone is visible.
                            val origin = coordinates.localToRoot(Offset.Zero)
                            val bounds = Rect(
                                origin.x,
                                origin.y,
                                origin.x + coordinates.size.width,
                                origin.y + coordinates.size.height,
                            )
                            gridCoordinates = coordinates
                            if (gridBounds[zone.id] != bounds) gridBounds = gridBounds + (zone.id to bounds)
                        }
                        .pointerInput(zone.id, zonePlants) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { start ->
                                    val coordinates = latestGridCoordinates.value
                                    if (coordinates != null && coordinates.isAttached) {
                                        val x = ((start.x / size.width) * 10).toInt().coerceIn(0, 9) + 1
                                        val y = ((start.y / size.height) * 10).toInt().coerceIn(0, 9) + 1
                                        draggedPlant = zonePlants.firstOrNull { it.positionX == x && it.positionY == y }
                                        dragTargetRoot = coordinates.localToRoot(start)
                                    } else {
                                        draggedPlant = null
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    latestGridCoordinates.value
                                        ?.takeIf { it.isAttached }
                                        ?.let { coordinates -> dragTargetRoot = coordinates.localToRoot(change.position) }
                                },
                                onDragEnd = {
                                    val moving = draggedPlant
                                    if (moving != null) {
                                        val destination = zones.firstNotNullOfOrNull { candidate ->
                                            latestGridBounds.value[candidate.id]
                                                ?.takeIf { it.contains(dragTargetRoot) }
                                                ?.let { candidate to it }
                                        }
                                        if (destination != null) {
                                            val (targetZone, bounds) = destination
                                            val x = (((dragTargetRoot.x - bounds.left) / bounds.width) * 10).toInt().coerceIn(0, 9) + 1
                                            val y = (((dragTargetRoot.y - bounds.top) / bounds.height) * 10).toInt().coerceIn(0, 9) + 1
                                            onMove(moving, targetZone.id, x, y)
                                        }
                                    }
                                    draggedPlant = null
                                },
                                onDragCancel = { draggedPlant = null },
                            )
                        }
                        .onPreviewKeyEvent { event ->
                            if (
                                event.type == KeyEventType.KeyUp &&
                                event.key == Key.Escape &&
                                plantBeingMoved != null
                            ) {
                                plantBeingMoved = null
                                true
                            } else {
                                false
                            }
                        },
                ) {
                    Column(Modifier.fillMaxSize()) {
                        (1..10).forEach { y ->
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                                (1..10).forEach { x ->
                                    val occupants = zonePlants.filter { it.positionX == x && it.positionY == y }
                                    val cellOverlays = zoneOverlays.filter { it.positionX == x && it.positionY == y }
                                    val gridPositionLabel = stringResource(R.string.garden_grid_cell_position, y, x)
                                    val moveTargetActionLabel = if (plantBeingMoved != null) {
                                        stringResource(R.string.garden_move_target_action)
                                    } else {
                                        ""
                                    }
                                    val cellLabel = buildList {
                                        occupants.forEach { add(it.name) }
                                        cellOverlays.forEach { add("${it.label} · ${overlayTypeLabels[it.id].orEmpty()}") }
                                    }.joinToString("\n").ifBlank { "·" }
                                    Card(
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = when {
                                                occupants.isNotEmpty() -> LocalDachaMateColors.current.softAccentSurface
                                                cellOverlays.isNotEmpty() -> LocalDachaMateColors.current.softHighlightSurface
                                                else -> Cream
                                            },
                                        ),
                                    ) {
                                        val cellCanActivate = occupants.isNotEmpty() || plantBeingMoved != null
                                        val cellFocusRequester = remember(zone.id, x, y) { FocusRequester() }
                                        val activateCell: () -> Boolean = {
                                            // Read the current selection directly from this
                                            // composition. This keeps the semantics click path
                                            // deterministic for cross-zone destination cells.
                                            val moving = plantBeingMoved
                                            if (moving != null) {
                                                onMove(moving, zone.id, x, y)
                                                plantBeingMoved = null
                                                true
                                            } else {
                                                val occupant = occupants.firstOrNull()
                                                if (occupant != null) {
                                                    onPosition(occupant)
                                                    true
                                                } else {
                                                    false
                                                }
                                            }
                                        }
                                        Box(
                                            Modifier.fillMaxSize()
                                                .focusRequester(cellFocusRequester)
                                                .onPreviewKeyEvent { event ->
                                                    if (
                                                        event.type == KeyEventType.KeyUp &&
                                                        event.key == Key.Escape &&
                                                        plantBeingMoved != null
                                                    ) {
                                                        plantBeingMoved = null
                                                        true
                                                    } else if (
                                                        cellCanActivate &&
                                                        event.type == KeyEventType.KeyUp &&
                                                        (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                                    ) {
                                                        activateCell()
                                                        true
                                                    } else false
                                                }
                                                .focusable(enabled = cellCanActivate)
                                                .clickable(
                                                    enabled = cellCanActivate,
                                                    role = Role.Button,
                                                    onClick = { activateCell() },
                                                )
                                                .testTag("garden_planner_cell_${zone.id}_${x}_${y}")
                                                .semantics(mergeDescendants = true) {
                                                    contentDescription = buildString {
                                                        append(gridPositionLabel)
                                                        if (occupants.isNotEmpty()) append(": " + occupants.joinToString { it.name })
                                                        if (cellOverlays.isNotEmpty()) append(": " + cellOverlays.joinToString { it.label + " " + overlayTypeLabels[it.id].orEmpty() })
                                                        if (moveTargetActionLabel.isNotEmpty()) append(". " + moveTargetActionLabel)
                                                    }
                                                    role = Role.Button
                                                },
                                        ) {
                                            Text(
                                                text = cellLabel,
                                                color = if (occupants.isNotEmpty()) Forest else Muted,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 3,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(stringResource(R.string.garden_zone_plants, zonePlants.size) + " · $positionedCells/100 cells", color = Muted, style = MaterialTheme.typography.labelSmall)
                if (zonePlants.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        zonePlants.sortedWith(compareBy<GardenPlant> { it.positionY }.thenBy { it.positionX }).forEach { plant ->
                            val movePlantAccessibilityLabel = stringResource(
                                R.string.garden_move_plant_accessibility,
                                plant.name,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = { onPosition(plant) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        "${stringResource(R.string.garden_placement_title, plant.name)} · ${plant.positionX},${plant.positionY}",
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Muted,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .testTag("garden_move_plant_${plant.id}")
                                        .onPreviewKeyEvent { event ->
                                            if (event.type == KeyEventType.KeyUp && event.key == Key.Escape &&
                                                plantBeingMoved?.id == plant.id
                                            ) {
                                                plantBeingMoved = null
                                                true
                                            } else if (event.type == KeyEventType.KeyUp &&
                                                (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                            ) {
                                                plantBeingMoved = plant
                                                true
                                            } else false
                                        }
                                        .focusable()
                                        .pointerInput(plantBeingMoved?.id) {
                                            detectTapGestures(onTap = { plantBeingMoved = plant })
                                        }
                                        .semantics(mergeDescendants = true) {
                                            contentDescription = movePlantAccessibilityLabel
                                            selected = plantBeingMoved?.id == plant.id
                                            role = Role.Button
                                            onClick {
                                                plantBeingMoved = plant
                                                true
                                            }
                                        }
                                        .clip(RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        stringResource(R.string.garden_move_plant),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        overlayFocusReturn = addOverlayFocusRequester
                        overlayBeingEdited = null
                        showOverlayDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_overlay_add_action")
                        .focusRequester(addOverlayFocusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                            ) {
                                overlayFocusReturn = addOverlayFocusRequester
                                overlayBeingEdited = null
                                showOverlayDialog = true
                                true
                            } else false
                        }
                        .focusable(),
                ) {
                    Text(stringResource(R.string.garden_overlay_add))
                }
                zoneOverlays.forEach { overlay ->
                    val editAccessibilityLabel = stringResource(
                        R.string.garden_overlay_edit_accessibility,
                        overlay.label,
                    )
                    val removeAccessibilityLabel = stringResource(
                        R.string.garden_overlay_remove_accessibility,
                        overlay.label,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${overlay.label} · ${overlayTypeLabels[overlay.id].orEmpty()} (${overlay.positionX},${overlay.positionY})", color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        val editOverlayFocusRequester = remember(overlay.id) { FocusRequester() }
                        val removeOverlayFocusRequester = remember(overlay.id) { FocusRequester() }
                        TextButton(
                            onClick = {
                                overlayFocusReturn = editOverlayFocusRequester
                                overlayBeingEdited = overlay
                                showOverlayDialog = true
                            },
                            modifier = Modifier
                                .testTag("garden_overlay_edit_${overlay.id}")
                                .defaultMinSize(minHeight = 48.dp)
                                .focusRequester(editOverlayFocusRequester)
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyUp &&
                                        (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                    ) {
                                        overlayFocusReturn = editOverlayFocusRequester
                                        overlayBeingEdited = overlay
                                        showOverlayDialog = true
                                        true
                                    } else false
                                }
                                .focusable()
                                .semantics { contentDescription = editAccessibilityLabel },
                        ) { Text(stringResource(R.string.garden_overlay_edit)) }
                        TextButton(
                            onClick = {
                                overlayFocusReturn = removeOverlayFocusRequester
                                overlayPendingRemoval = overlay
                            },
                            modifier = Modifier
                                .testTag("garden_overlay_remove_${overlay.id}")
                                .defaultMinSize(minHeight = 48.dp)
                                .focusRequester(removeOverlayFocusRequester)
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyUp &&
                                        (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                    ) {
                                        overlayFocusReturn = removeOverlayFocusRequester
                                        overlayPendingRemoval = overlay
                                        true
                                    } else false
                                }
                                .focusable()
                                .semantics { contentDescription = removeAccessibilityLabel },
                        ) { Text(stringResource(R.string.garden_overlay_remove)) }
                    }
                }
            }
        }
        if (overlayPendingRemoval != null) {
            val pendingRemoval = overlayPendingRemoval!!
            AlertDialog(
                onDismissRequest = { overlayPendingRemoval = null; restoreOverlayFocus = true },
                title = { Text(stringResource(R.string.garden_overlay_remove_title), modifier = Modifier.semantics { heading() }) },
                text = { Text(stringResource(R.string.garden_overlay_remove_message, pendingRemoval.label)) },
                confirmButton = {
                    // This slot is composed inside AlertDialog's popup. Request focus
                    // from that composition so the FocusRequester is attached before use.
                    LaunchedEffect(pendingRemoval.id) {
                        androidx.compose.runtime.withFrameNanos { }
                        removeOverlayConfirmationFocusRequester.requestFocus()
                    }
                    Button(
                        onClick = {
                            onRemoveOverlay(pendingRemoval.id)
                            overlayPendingRemoval = null
                            restoreOverlayFocus = true
                        },
                        modifier = Modifier
                            .focusRequester(removeOverlayConfirmationFocusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyUp &&
                                    (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                ) {
                                    onRemoveOverlay(pendingRemoval.id)
                                    overlayPendingRemoval = null
                                    restoreOverlayFocus = true
                                    true
                                } else false
                            },
                    ) { Text(stringResource(R.string.garden_overlay_remove_confirm)) }
                },
                dismissButton = {
                    TextButton(onClick = { overlayPendingRemoval = null; restoreOverlayFocus = true }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }
        if (showOverlayDialog) {
            GardenInfrastructureOverlayDialog(
                zone = zone,
                initial = overlayBeingEdited,
                onDismiss = { showOverlayDialog = false; overlayBeingEdited = null; restoreOverlayFocus = true },
                onSave = { overlay ->
                    onAddOverlay(overlay)
                    showOverlayDialog = false
                    overlayBeingEdited = null
                    restoreOverlayFocus = true
                },
            )
        }
    }
    val unassigned = plants.filter { it.zoneId.isBlank() || zones.none { zone -> zone.id == it.zoneId } }
    if (unassigned.isNotEmpty()) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text(stringResource(R.string.garden_unassigned), fontWeight = FontWeight.Bold, color = Forest, modifier = Modifier.semantics { heading() })
                unassigned.forEach { plant ->
                    val movePlantAccessibilityLabel = stringResource(
                        R.string.garden_move_plant_accessibility,
                        plant.name,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { onPosition(plant) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("${plant.name} · ${plant.positionX},${plant.positionY}", color = Muted)
                        }
                        TextButton(
                            onClick = { plantBeingMoved = plant },
                            modifier = Modifier
                                .testTag("garden_move_plant_${plant.id}")
                                .focusable()
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyUp && event.key == Key.Escape && plantBeingMoved?.id == plant.id) {
                                        plantBeingMoved = null
                                        true
                                    } else if (event.type == KeyEventType.KeyUp &&
                                        (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
                                    ) {
                                        plantBeingMoved = plant
                                        true
                                    } else false
                                }
                                .semantics {
                                    contentDescription = movePlantAccessibilityLabel
                                    selected = plantBeingMoved?.id == plant.id
                                },
                        ) {
                            Text(stringResource(R.string.garden_move_plant))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GardenInfrastructureOverlayDialog(
    zone: GardenZone,
    initial: GardenInfrastructureOverlay? = null,
    onDismiss: () -> Unit,
    onSave: (GardenInfrastructureOverlay) -> Unit,
) {
    var label by rememberSaveable(zone.id, initial?.id) { mutableStateOf(initial?.label.orEmpty()) }
    var type by rememberSaveable(zone.id, initial?.id) { mutableStateOf(initial?.type ?: "PATH") }
    var x by rememberSaveable(zone.id, initial?.id) { mutableStateOf((initial?.positionX ?: 1).toString()) }
    var y by rememberSaveable(zone.id, initial?.id) { mutableStateOf((initial?.positionY ?: 1).toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.garden_overlay_add else R.string.garden_overlay_edit), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(label, { label = it.take(32) }, modifier = Modifier.fillMaxWidth().testTag("garden_overlay_label_input"), label = { Text(stringResource(R.string.garden_overlay_label)) }, singleLine = true)
                Text(stringResource(R.string.garden_overlay_type), fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                GardenInfrastructureOverlayRules.types.forEach { option ->
                    TextButton(
                        onClick = { type = option },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("garden_overlay_type_${option.lowercase()}")
                            .focusable()
                            .semantics { selected = type == option; role = Role.RadioButton },
                    ) {
                        Text((if (type == option) "✓ " else "") + when (option) {
                            "PATH" -> stringResource(R.string.garden_overlay_path)
                            "BED" -> stringResource(R.string.garden_overlay_bed)
                            "FENCE" -> stringResource(R.string.garden_overlay_fence)
                            "SHED" -> stringResource(R.string.garden_overlay_shed)
                            "WATER" -> stringResource(R.string.garden_overlay_water)
                            "GREENHOUSE" -> stringResource(R.string.garden_overlay_greenhouse)
                            else -> stringResource(R.string.garden_overlay_other)
                        }, color = if (type == option) Forest else Muted)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(x, { x = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f).testTag("garden_overlay_x"), label = { Text(stringResource(R.string.garden_position_x)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(y, { y = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f).testTag("garden_overlay_y"), label = { Text(stringResource(R.string.garden_position_y)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (label.isNotBlank()) onSave(
                    GardenInfrastructureOverlay(
                        id = initial?.id.orEmpty(),
                        gardenId = zone.gardenId,
                        zoneId = zone.id,
                        type = type,
                        label = label.trim(),
                        positionX = x.toIntOrNull()?.coerceIn(1, 10) ?: 1,
                        positionY = y.toIntOrNull()?.coerceIn(1, 10) ?: 1,
                    ),
                )
            }, enabled = label.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
@Composable
private fun AddZoneDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("BED") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.garden_add_zone), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it.take(40) }, label = { Text(stringResource(R.string.garden_zone_name)) }, singleLine = true)
                Text(stringResource(R.string.garden_zone_type_label), fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    GardenZoneRules.types.forEach { option ->
                        TextButton(onClick = { type = option }, modifier = Modifier.fillMaxWidth().semantics { selected = type == option; role = Role.RadioButton }) {
                            Text((if (type == option) "✓ " else "") + option.lowercase(), color = if (type == option) Forest else Muted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), type) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
internal fun PlantPlacementDialog(
    plant: GardenPlant,
    zones: List<GardenZone>,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int) -> Unit,
) {
    var selectedZoneId by rememberSaveable(plant.id) { mutableStateOf(plant.zoneId) }
    var positionX by rememberSaveable(plant.id) { mutableStateOf(plant.positionX.toString()) }
    var positionY by rememberSaveable(plant.id) { mutableStateOf(plant.positionY.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.garden_placement_title, plant.name), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                zones.forEach { zone ->
                    TextButton(
                        onClick = { selectedZoneId = zone.id },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("garden_placement_zone_${zone.id}")
                            .focusable()
                            .semantics {
                                selected = selectedZoneId == zone.id
                                role = Role.RadioButton
                            },
                    ) {
                        Text((if (selectedZoneId == zone.id) "✓ " else "") + zone.name, color = if (selectedZoneId == zone.id) Forest else Muted)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(positionX, { positionX = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f).testTag("garden_placement_x"), label = { Text(stringResource(R.string.garden_position_x)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(positionY, { positionY = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f).testTag("garden_placement_y"), label = { Text(stringResource(R.string.garden_position_y)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(selectedZoneId, positionX.toIntOrNull()?.coerceIn(1, 10) ?: 1, positionY.toIntOrNull()?.coerceIn(1, 10) ?: 1)
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun WateringCalendar(plants: List<GardenPlant>, onWater: (GardenPlant) -> Unit) {
    var monthValue by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var selectedDateValue by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val month = runCatching { YearMonth.parse(monthValue) }.getOrDefault(YearMonth.now())
    val selectedDate = runCatching { LocalDate.parse(selectedDateValue) }.getOrDefault(month.atDay(1))
    val locale = LocalContext.current.resources.configuration.locales[0]
    val monthLabel = month.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
    val weekdayLabels = (0..6).map { offset ->
        val weekday = LocalDate.of(2024, 1, 1).plusDays(offset.toLong())
        weekday.format(DateTimeFormatter.ofPattern("EEEEE", locale)) to
            weekday.format(DateTimeFormatter.ofPattern("EEEE", locale))
    }

    val previousMonthDescription = stringResource(R.string.calendar_previous_month)
    val nextMonthDescription = stringResource(R.string.calendar_next_month)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = {
                val previous = month.minusMonths(1)
                monthValue = previous.toString()
                selectedDateValue = previous.atDay(1).toString()
            },
            modifier = Modifier.semantics { contentDescription = previousMonthDescription },
        ) { Text("‹") }
        Text(monthLabel, fontWeight = FontWeight.Bold, color = Forest)
        TextButton(
            onClick = {
                val next = month.plusMonths(1)
                monthValue = next.toString()
                selectedDateValue = next.atDay(1).toString()
            },
            modifier = Modifier.semantics { contentDescription = nextMonthDescription },
        ) { Text("›") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
        weekdayLabels.forEach { (shortLabel, fullLabel) ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    shortLabel,
                    modifier = Modifier.semantics { contentDescription = fullLabel },
                    color = Muted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
    val leading = GardenCalendarRules.leadingBlankCells(month)
    val weekCount = GardenCalendarRules.weekCount(month)
    repeat(weekCount) { week ->
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(7) { column ->
                val day = week * 7 + column - leading + 1
                if (day in 1..month.lengthOfMonth()) {
                    val date = month.atDay(day)
                    val dueCount = GardenCalendarRules.plantsDueOn(plants, date.toEpochDay()).size
                    val harvestCount = GardenCalendarRules.plantsExpectedHarvestOn(plants, date.toEpochDay()).size
                    val isSelectedDay = date == selectedDate
                    val formattedDate = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
                    val dayDescription = if (dueCount > 0 || harvestCount > 0) {
                        stringResource(R.string.calendar_day_accessibility_with_counts, formattedDate, dueCount, harvestCount)
                    } else {
                        stringResource(R.string.calendar_day_accessibility, formattedDate)
                    }
                    TextButton(
                        onClick = { selectedDateValue = date.toString() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .semantics {
                                selected = isSelectedDay
                                contentDescription = dayDescription
                            },
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(day.toString(), color = if (isSelectedDay) Forest else MaterialTheme.colorScheme.onSurface)
                            val markers = listOfNotNull(if (dueCount > 0) "W$dueCount" else null, if (harvestCount > 0) "H$harvestCount" else null).joinToString(" · ")
                            Text(markers.ifBlank { " " }, color = Forest, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    Box(Modifier.weight(1f).height(48.dp))
                }
            }
        }
    }
    Text(
        stringResource(R.string.calendar_selected_date, selectedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))),
        fontWeight = FontWeight.SemiBold,
        color = Forest,
    )
    val selectedHarvests = GardenCalendarRules.plantsExpectedHarvestOn(plants, selectedDate.toEpochDay())
    Text(stringResource(R.string.plant_harvest_calendar), fontWeight = FontWeight.SemiBold, color = Forest)
    if (selectedHarvests.isEmpty()) Text(stringResource(R.string.plant_harvest_calendar_empty), color = Muted, style = MaterialTheme.typography.bodySmall)
    else selectedHarvests.forEach { plant -> Text("${plant.name} · ${plant.bed.ifBlank { "—" }}", color = Forest) }
    val today = LocalDate.now()
    val upcomingHarvests = GardenCalendarRules.upcomingHarvests(plants, today.toEpochDay(), today.plusDays(30).toEpochDay())
    if (upcomingHarvests.isNotEmpty()) {
        Text(stringResource(R.string.plant_harvest_upcoming), fontWeight = FontWeight.SemiBold, color = Forest)
        upcomingHarvests.forEach { plant ->
            val expected = plant.expectedHarvestEpochDay?.let { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.orEmpty()
            Text("${plant.name} · $expected", color = Muted)
        }
    }
    val selectedTasks = GardenCalendarRules.plantsDueOn(plants, selectedDate.toEpochDay())
    if (selectedTasks.isEmpty()) {
        Text(stringResource(R.string.calendar_no_tasks), color = Muted)
    } else {
        selectedTasks.forEach { plant -> PlantRow(plant, onWater = { onWater(plant) }, onRemove = null) }
    }
    val overdue = GardenCalendarRules.overduePlants(plants, LocalDate.now().toEpochDay())
    if (overdue.isNotEmpty()) {
        Text(stringResource(R.string.calendar_overdue), fontWeight = FontWeight.SemiBold, color = Forest)
        overdue.forEach { plant -> PlantRow(plant, onWater = { onWater(plant) }, onRemove = null) }
    }
}


@Composable
private fun ProtectionObservationDialog(onDismiss: () -> Unit, onSave: (String, String, String, String, String, String) -> Unit) {
    var plantName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("PEST") }
    var severity by rememberSaveable { mutableStateOf("MODERATE") }
    var symptoms by rememberSaveable { mutableStateOf("") }
    var action by rememberSaveable { mutableStateOf("") }
    var followUp by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.protection_log_title), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(plantName, { plantName = it.take(80) }, label = { Text(stringResource(R.string.protection_plant_name)) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { category = "PEST" },
                        modifier = Modifier.semantics { selected = category == "PEST" },
                    ) { Text((if (category == "PEST") "✓ " else "") + stringResource(R.string.protection_pest)) }
                    TextButton(
                        onClick = { category = "DISEASE" },
                        modifier = Modifier.semantics { selected = category == "DISEASE" },
                    ) { Text((if (category == "DISEASE") "✓ " else "") + stringResource(R.string.protection_disease)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("LOW", "MODERATE", "HIGH").forEach { level ->
                        TextButton(
                            onClick = { severity = level },
                            modifier = Modifier.semantics { selected = severity == level },
                        ) {
                            Text((if (severity == level) "✓ " else "") + stringResource(when (level) { "LOW" -> R.string.protection_severity_low; "HIGH" -> R.string.protection_severity_high; else -> R.string.protection_severity_moderate }))
                        }
                    }
                }
                OutlinedTextField(symptoms, { symptoms = it.take(500) }, label = { Text(stringResource(R.string.protection_symptoms_label)) })
                OutlinedTextField(action, { action = it.take(500) }, label = { Text(stringResource(R.string.protection_action_label)) })
                OutlinedTextField(followUp, { followUp = it.take(10) }, label = { Text(stringResource(R.string.protection_follow_up_date)) }, singleLine = true)
                Text(stringResource(R.string.protection_follow_up_hint), color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(plantName.trim(), category, severity, symptoms.trim(), action.trim(), followUp.trim()) }, enabled = plantName.isNotBlank() && symptoms.isNotBlank() && action.isNotBlank() && (followUp.isBlank() || runCatching { LocalDate.parse(followUp) }.isSuccess)) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun PlantProtectionCard(guide: PlantProtectionGuide, languageTag: String) {
    val english = languageTag == "en-IN"
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(if (english) guide.nameEn else guide.nameRu, fontWeight = FontWeight.Bold, color = Forest, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(if (guide.category == "PEST") R.string.protection_pest else R.string.protection_disease), color = Muted, style = MaterialTheme.typography.labelSmall)
            GuideLine(stringResource(R.string.protection_signs), if (english) guide.signsEn else guide.signsRu)
            GuideLine(stringResource(R.string.protection_prevention), if (english) guide.preventionEn else guide.preventionRu)
            GuideLine(stringResource(R.string.protection_response), if (english) guide.responseEn else guide.responseRu)
        }
    }
}

private fun seasonLabelResource(season: String): Int = when (season) {
    "SPRING" -> R.string.season_spring
    "SUMMER" -> R.string.season_summer
    "AUTUMN" -> R.string.season_autumn
    else -> R.string.season_winter
}


@Composable
private fun SoilProfileCard(profile: SoilProfile, onEdit: () -> Unit, onDelete: () -> Unit) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching {
        LocalDate.ofEpochDay(profile.testedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(profile.zoneName.ifBlank { stringResource(R.string.soil_general_zone) }, fontWeight = FontWeight.Bold, color = Forest)
            profile.ph?.let { ph ->
                Text(stringResource(R.string.soil_ph_value, ph), color = Forest)
                SoilAssessmentRules.assessPh(ph)?.let { assessment ->
                    val english = locale.language == "en"
                    Text(if (english) assessment.titleEn else assessment.titleRu, fontWeight = FontWeight.SemiBold, color = Forest)
                    Text(if (english) assessment.guidanceEn else assessment.guidanceRu, color = Muted, style = MaterialTheme.typography.bodySmall)
                    Text(if (english) assessment.cautionEn else assessment.cautionRu, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (profile.texture.isNotBlank()) Text(stringResource(R.string.soil_texture_value, profile.texture), color = Muted)
            if (profile.organicMatter.isNotBlank()) Text(stringResource(R.string.soil_organic_value, profile.organicMatter), color = Muted)
            if (profile.notes.isNotBlank()) Text(profile.notes, color = Muted)
            Text(date, color = Muted, style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text(if (locale.language == "en") "Edit" else "Изменить") }
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text(if (locale.language == "en") "Delete" else "Удалить") }
            }
        }
    }
}

@Composable
private fun AddSoilProfileDialog(
    zones: List<GardenZone>,
    profile: SoilProfile? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Double?, String, String, String) -> Unit,
) {
    var selectedZoneId by rememberSaveable(profile?.id) { mutableStateOf(profile?.zoneId ?: zones.firstOrNull()?.id.orEmpty()) }
    var customZoneName by rememberSaveable(profile?.id) { mutableStateOf(profile?.zoneName.orEmpty()) }
    var ph by rememberSaveable(profile?.id) { mutableStateOf(profile?.ph?.toString().orEmpty()) }
    var texture by rememberSaveable(profile?.id) { mutableStateOf(profile?.texture.orEmpty()) }
    var organicMatter by rememberSaveable(profile?.id) { mutableStateOf(profile?.organicMatter.orEmpty()) }
    var notes by rememberSaveable(profile?.id) { mutableStateOf(profile?.notes.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (profile == null) stringResource(R.string.soil_add_test) else if (LocalContext.current.resources.configuration.locales[0].language == "en") "Edit soil profile" else "Изменить профиль почвы", modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (zones.isNotEmpty()) {
                    Text(stringResource(R.string.garden_zone_label), fontWeight = FontWeight.SemiBold)
                    zones.forEach { zone ->
                        TextButton(onClick = { selectedZoneId = zone.id }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selectedZoneId == zone.id) "✓ " else "") + zone.name, color = if (selectedZoneId == zone.id) Forest else Muted)
                        }
                    }
                } else {
                    OutlinedTextField(customZoneName, { customZoneName = it.take(40) }, label = { Text(stringResource(R.string.soil_zone_name)) }, singleLine = true)
                }
                OutlinedTextField(ph, { ph = it.filter { ch -> ch.isDigit() || ch == '.' }.take(4) }, label = { Text(stringResource(R.string.soil_ph_input)) }, singleLine = true)
                OutlinedTextField(texture, { texture = it.take(80) }, label = { Text(stringResource(R.string.soil_texture_input)) }, singleLine = true)
                OutlinedTextField(organicMatter, { organicMatter = it.take(120) }, label = { Text(stringResource(R.string.soil_organic_input)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text(stringResource(R.string.soil_notes)) }, minLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = {
                val zone = zones.firstOrNull { it.id == selectedZoneId }
                onSave(selectedZoneId, zone?.name ?: customZoneName.trim(), ph.toDoubleOrNull(), texture.trim(), organicMatter.trim(), notes.trim())
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun HarvestRecordCard(record: HarvestRecord, onUpdate: () -> Unit, onRecordSale: () -> Unit) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching {
        LocalDate.ofEpochDay(record.harvestedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(record.plantName, fontWeight = FontWeight.Bold, color = Forest)
            Text(stringResource(R.string.harvest_quantity, record.quantity, record.unit), color = Forest)
            Text(stringResource(R.string.harvest_remaining, record.remainingQuantity, record.unit), color = Muted)
            if (record.zoneName.isNotBlank()) Text(stringResource(R.string.analytics_harvest_zone, record.zoneName), color = Muted)
            if (record.bedName.isNotBlank()) Text(stringResource(R.string.analytics_harvest_bed, record.bedName), color = Muted)
            if (record.storageMethod.isNotBlank()) Text(stringResource(R.string.harvest_storage, record.storageMethod), color = Muted)
            if (record.notes.isNotBlank()) Text(record.notes, color = Muted)
            Text(date, color = Muted, style = MaterialTheme.typography.labelSmall)
            TextButton(onClick = onUpdate) { Text(stringResource(R.string.harvest_update_remaining)) }
            TextButton(onClick = onRecordSale) { Text(stringResource(R.string.harvest_record_sale)) }
        }
    }
}

@Composable
private fun AddHarvestDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String, String, String) -> Unit,
) {
    var plantName by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("kg") }
    var storage by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.harvest_add), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(plantName, { plantName = it.take(80) }, label = { Text(stringResource(R.string.harvest_plant_name)) }, singleLine = true)
                OutlinedTextField(quantity, { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) }, label = { Text(stringResource(R.string.harvest_quantity_input)) }, singleLine = true)
                OutlinedTextField(unit, { unit = it.take(20) }, label = { Text(stringResource(R.string.harvest_unit)) }, singleLine = true)
                OutlinedTextField(storage, { storage = it.take(80) }, label = { Text(stringResource(R.string.harvest_storage_input)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text(stringResource(R.string.harvest_notes)) }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { quantity.toDoubleOrNull()?.let { amount -> if (plantName.isNotBlank() && amount > 0.0) onSave(plantName.trim(), amount, unit.trim(), storage.trim(), notes.trim()) } },
                enabled = plantName.isNotBlank() && (quantity.toDoubleOrNull() ?: 0.0) > 0.0,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}



@Composable
private fun AddHarvestSaleDialog(
    record: HarvestRecord,
    availableQuantity: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Double, String, String) -> Unit,
) {
    var quantity by rememberSaveable(record.id) { mutableStateOf("") }
    var amount by rememberSaveable(record.id) { mutableStateOf("") }
    var currency by rememberSaveable(record.id) { mutableStateOf("INR") }
    var notes by rememberSaveable(record.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.harvest_record_sale_title, record.plantName), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.harvest_sale_available, "%.2f".format(availableQuantity), record.unit), color = Muted)
                OutlinedTextField(quantity, { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) }, label = { Text(stringResource(R.string.harvest_sale_quantity)) }, singleLine = true)
                OutlinedTextField(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) }, label = { Text(stringResource(R.string.harvest_sale_amount)) }, singleLine = true)
                OutlinedTextField(currency, { currency = it.filter(Char::isLetter).uppercase().take(3) }, label = { Text(stringResource(R.string.harvest_sale_currency)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(stringResource(R.string.harvest_notes)) }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sold = quantity.toDoubleOrNull() ?: 0.0
                    val revenue = amount.toDoubleOrNull() ?: 0.0
                    if (sold > 0.0 && sold <= availableQuantity && revenue > 0.0 && currency.isNotBlank()) onSave(sold, revenue, currency, notes.trim())
                },
                enabled = (quantity.toDoubleOrNull() ?: 0.0) > 0.0 &&
                    (quantity.toDoubleOrNull() ?: 0.0) <= availableQuantity &&
                    (amount.toDoubleOrNull() ?: 0.0) > 0.0 && currency.isNotBlank(),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun AddPreservationBatchDialog(
    batch: PreservationBatch? = null,
    harvestOptions: List<HarvestRecord> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, String, String) -> Unit,
) {
    var crop by rememberSaveable(batch?.id) { mutableStateOf(batch?.cropName.orEmpty()) }
    var method by rememberSaveable(batch?.id) { mutableStateOf(batch?.method.orEmpty()) }
    var quantity by rememberSaveable(batch?.id) { mutableStateOf(batch?.quantity?.toString().orEmpty()) }
    var unit by rememberSaveable(batch?.id) { mutableStateOf(batch?.unit ?: "kg") }
    var notes by rememberSaveable(batch?.id) { mutableStateOf(batch?.notes.orEmpty()) }
    var harvestRecordId by rememberSaveable(batch?.id) { mutableStateOf(batch?.harvestRecordId.orEmpty()) }
    val english = LocalContext.current.resources.configuration.locales[0].language == "en"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (batch == null) stringResource(R.string.preservation_add_batch) else if (LocalContext.current.resources.configuration.locales[0].language == "en") "Edit preservation batch" else "Изменить заготовку", modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(crop, { crop = it.take(80) }, label = { Text(stringResource(R.string.preservation_crop)) }, singleLine = true)
                OutlinedTextField(method, { method = it.take(80) }, label = { Text(stringResource(R.string.preservation_method)) }, singleLine = true)
                OutlinedTextField(quantity, { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) }, label = { Text(stringResource(R.string.preservation_quantity)) }, singleLine = true)
                OutlinedTextField(unit, { unit = it.take(20) }, label = { Text(stringResource(R.string.harvest_unit)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text(stringResource(R.string.harvest_notes)) }, minLines = 2)
                Text(if (english) "Link to harvest record (optional)" else "Связать с записью урожая (необязательно)", fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { harvestRecordId = "" }) {
                    Text(if (harvestRecordId.isBlank()) (if (english) "No harvest linked" else "Урожай не связан") else (if (english) "Clear harvest link" else "Убрать связь"))
                }
                harvestOptions.forEach { harvest ->
                    val date = LocalDate.ofEpochDay(harvest.harvestedEpochDay)
                        .format(DateTimeFormatter.ofPattern("d MMM yyyy", LocalContext.current.resources.configuration.locales[0]))
                    TextButton(onClick = {
                        harvestRecordId = harvest.id
                        if (crop.isBlank()) crop = harvest.plantName
                        if (unit.isBlank() || unit == "kg") unit = harvest.unit
                    }) {
                        Text((if (harvestRecordId == harvest.id) "✓ " else "") + harvest.plantName + " · " + "%.2f".format(harvest.remainingQuantity) + " " + harvest.unit + " · " + date)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { quantity.toDoubleOrNull()?.let { amount -> if (crop.isNotBlank() && method.isNotBlank() && amount > 0.0) onSave(crop.trim(), method.trim(), amount, unit.trim(), notes.trim(), harvestRecordId) } },
                enabled = crop.isNotBlank() && method.isNotBlank() && (quantity.toDoubleOrNull() ?: 0.0) > 0.0,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun UpdateHarvestRemainingDialog(record: HarvestRecord, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var remaining by rememberSaveable(record.id) { mutableStateOf(record.remainingQuantity.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.harvest_update_remaining), modifier = Modifier.semantics { heading() }) },
        text = {
            OutlinedTextField(
                value = remaining,
                onValueChange = { remaining = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                label = { Text(stringResource(R.string.harvest_remaining_input, record.unit, record.quantity)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(onClick = { onSave((remaining.toDoubleOrNull() ?: 0.0).coerceIn(0.0, record.quantity)) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun IrrigationSystemCard(
    system: IrrigationSystem,
    runs: List<IrrigationRun>,
    onLogRun: () -> Unit,
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(system.name, fontWeight = FontWeight.Bold, color = Forest)
            Text(listOf(system.method, system.zoneName, system.waterSourceName).filter { it.isNotBlank() }.joinToString(" · "), color = Muted)
            Text(
                stringResource(R.string.irrigation_schedule_line, system.scheduleDays.ifBlank { "—" }, system.startTime, system.durationMinutes),
                color = Forest,
                style = MaterialTheme.typography.bodySmall,
            )
            if (system.flowRateLitresPerMinute > 0.0) {
                Text(stringResource(R.string.irrigation_flow_rate, system.flowRateLitresPerMinute), color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (system.notes.isNotBlank()) Text(system.notes, color = Muted)
            if (runs.isNotEmpty()) {
                Text(stringResource(R.string.irrigation_recent_runs), color = Forest, fontWeight = FontWeight.SemiBold)
                runs.forEach { run ->
                    val date = runCatching { LocalDate.ofEpochDay(run.recordedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                    Text(stringResource(R.string.irrigation_run_line, date, run.durationMinutes, run.estimatedLitres), color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onLogRun, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.irrigation_log_run))
            }
        }
    }
}

@Composable
private fun AddIrrigationSystemDialog(
    zones: List<GardenZone>,
    waterSources: List<WaterSupplyRecord>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, Int, Double, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selectedZoneId by rememberSaveable { mutableStateOf("") }
    var selectedSourceId by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf("DRIP") }
    var days by rememberSaveable { mutableStateOf("MON,WED,FRI") }
    var time by rememberSaveable { mutableStateOf("08:00") }
    var duration by rememberSaveable { mutableStateOf("20") }
    var flowRate by rememberSaveable { mutableStateOf("0") }
    var notes by rememberSaveable { mutableStateOf("") }
    val zone = zones.firstOrNull { it.id == selectedZoneId }
    val source = waterSources.firstOrNull { it.id == selectedSourceId }
    val durationValue = duration.toIntOrNull()
    val flowValue = flowRate.toDoubleOrNull()
    val validTime = time.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$"))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.irrigation_add_system), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(name, { name = it.take(80) }, label = { Text(stringResource(R.string.irrigation_name)) }, singleLine = true)
                Text(stringResource(R.string.irrigation_link_zone), color = Forest, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { selectedZoneId = "" }) { Text(stringResource(R.string.irrigation_no_zone), color = if (selectedZoneId.isBlank()) Forest else Muted) }
                zones.forEach { item ->
                    TextButton(onClick = { selectedZoneId = item.id }, modifier = Modifier.fillMaxWidth()) {
                        Text((if (selectedZoneId == item.id) "✓ " else "") + item.name, color = if (selectedZoneId == item.id) Forest else Muted)
                    }
                }
                Text(stringResource(R.string.irrigation_link_water_source), color = Forest, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { selectedSourceId = "" }) { Text(stringResource(R.string.irrigation_no_source), color = if (selectedSourceId.isBlank()) Forest else Muted) }
                waterSources.forEach { item ->
                    TextButton(onClick = { selectedSourceId = item.id }, modifier = Modifier.fillMaxWidth()) {
                        Text((if (selectedSourceId == item.id) "✓ " else "") + item.name, color = if (selectedSourceId == item.id) Forest else Muted)
                    }
                }
                OutlinedTextField(method, { method = it.uppercase().take(20) }, label = { Text(stringResource(R.string.irrigation_method)) }, singleLine = true)
                OutlinedTextField(days, { days = it.uppercase().take(40) }, label = { Text(stringResource(R.string.irrigation_days)) }, singleLine = true)
                OutlinedTextField(time, { time = it.take(5) }, label = { Text(stringResource(R.string.irrigation_start_time)) }, singleLine = true)
                OutlinedTextField(duration, { duration = it.filter(Char::isDigit).take(3) }, label = { Text(stringResource(R.string.irrigation_duration)) }, singleLine = true)
                OutlinedTextField(flowRate, { flowRate = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text(stringResource(R.string.irrigation_flow_rate_input)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text(stringResource(R.string.dacha_notes)) })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedZoneId, zone?.name.orEmpty(), selectedSourceId, source?.name.orEmpty(), method, days, time, durationValue!!, flowValue!!, notes) },
                enabled = name.isNotBlank() && validTime && durationValue != null && durationValue in 1..240 && flowValue != null && flowValue >= 0.0,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun AddIrrigationRunDialog(
    system: IrrigationSystem,
    onDismiss: () -> Unit,
    onSave: (Int, Double, String) -> Unit,
) {
    var duration by rememberSaveable(system.id) { mutableStateOf(system.durationMinutes.toString()) }
    var litres by rememberSaveable(system.id) { mutableStateOf(IrrigationRules.estimateLitres(system.durationMinutes, system.flowRateLitresPerMinute).toString()) }
    var notes by rememberSaveable(system.id) { mutableStateOf("") }
    val durationValue = duration.toIntOrNull()
    val litresValue = litres.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.irrigation_log_title, system.name), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(duration, { duration = it.filter(Char::isDigit).take(3) }, label = { Text(stringResource(R.string.irrigation_duration)) }, singleLine = true)
                OutlinedTextField(litres, { litres = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text(stringResource(R.string.irrigation_estimated_litres)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(stringResource(R.string.dacha_notes)) })
            }
        },
        confirmButton = {
            Button(
                onClick = { if (durationValue != null && litresValue != null) onSave(durationValue, litresValue, notes) },
                enabled = durationValue != null && durationValue in 1..600 && litresValue != null && litresValue >= 0.0,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun GreenhouseCard(
    greenhouse: GreenhouseRecord,
    readings: List<GreenhouseClimateReading>,
    onAddReading: () -> Unit,
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(greenhouse.name, fontWeight = FontWeight.Bold, color = Forest)
            Text(
                listOf(greenhouse.coveringType, greenhouse.zoneName, greenhouse.areaSquareMetres.takeIf { it > 0.0 }?.let { "${it} m²" })
                    .filterNotNull().filter { it.isNotBlank() }.joinToString(" · "),
                color = Muted,
            )
            Text(stringResource(R.string.greenhouse_systems, greenhouse.ventilation, greenhouse.heating), color = Muted, style = MaterialTheme.typography.bodySmall)
            if (greenhouse.notes.isNotBlank()) Text(greenhouse.notes, color = Muted)
            if (readings.isEmpty()) {
                Text(stringResource(R.string.greenhouse_no_readings), color = Muted, style = MaterialTheme.typography.bodySmall)
            } else {
                Text(stringResource(R.string.greenhouse_recent_readings), color = Forest, fontWeight = FontWeight.SemiBold)
                readings.forEach { reading ->
                    val date = runCatching { LocalDate.ofEpochDay(reading.recordedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                    Text(
                        stringResource(R.string.greenhouse_reading_line, date, reading.temperatureCelsius, reading.humidityPercent),
                        color = Forest,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (GreenhouseRules.frostRisk(reading)) Text(stringResource(R.string.greenhouse_frost_warning), color = LocalDachaMateColors.current.warning, style = MaterialTheme.typography.bodySmall)
                    if (GreenhouseRules.highHumidity(reading)) Text(stringResource(R.string.greenhouse_humidity_warning), color = LocalDachaMateColors.current.warning, style = MaterialTheme.typography.bodySmall)
                    if (reading.notes.isNotBlank()) Text(reading.notes, color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onAddReading, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.greenhouse_add_reading))
            }
        }
    }
}

@Composable
private fun AddGreenhouseDialog(
    zones: List<GardenZone>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Double, String, String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selectedZoneId by rememberSaveable { mutableStateOf(zones.firstOrNull()?.id.orEmpty()) }
    var covering by rememberSaveable { mutableStateOf("POLYCARBONATE") }
    var area by rememberSaveable { mutableStateOf("") }
    var ventilation by rememberSaveable { mutableStateOf("MANUAL") }
    var heating by rememberSaveable { mutableStateOf("NONE") }
    var notes by rememberSaveable { mutableStateOf("") }
    val areaValue = area.toDoubleOrNull() ?: 0.0
    val selectedZone = zones.firstOrNull { it.id == selectedZoneId }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.greenhouse_add), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it.take(80) }, label = { Text(stringResource(R.string.greenhouse_name)) }, singleLine = true)
                if (zones.isNotEmpty()) {
                    Text(stringResource(R.string.greenhouse_link_zone), color = Forest, fontWeight = FontWeight.SemiBold)
                    zones.forEach { zone ->
                        TextButton(onClick = { selectedZoneId = zone.id }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selectedZoneId == zone.id) "✓ " else "") + zone.name, color = if (selectedZoneId == zone.id) Forest else Muted)
                        }
                    }
                }
                OutlinedTextField(covering, { covering = it.uppercase().take(20) }, label = { Text(stringResource(R.string.greenhouse_covering)) }, singleLine = true)
                OutlinedTextField(area, { area = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text(stringResource(R.string.greenhouse_area)) }, singleLine = true)
                OutlinedTextField(ventilation, { ventilation = it.uppercase().take(20) }, label = { Text(stringResource(R.string.greenhouse_ventilation)) }, singleLine = true)
                OutlinedTextField(heating, { heating = it.uppercase().take(20) }, label = { Text(stringResource(R.string.greenhouse_heating)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(1000) }, label = { Text(stringResource(R.string.dacha_notes)) })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, selectedZoneId, selectedZone?.name.orEmpty(), covering, areaValue, ventilation, heating, notes) }, enabled = name.isNotBlank() && areaValue >= 0.0) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun AddGreenhouseReadingDialog(
    greenhouse: GreenhouseRecord,
    onDismiss: () -> Unit,
    onSave: (Double, Int, String) -> Unit,
) {
    var temperature by rememberSaveable(greenhouse.id) { mutableStateOf("20") }
    var humidity by rememberSaveable(greenhouse.id) { mutableStateOf("60") }
    var notes by rememberSaveable(greenhouse.id) { mutableStateOf("") }
    val temperatureValue = temperature.toDoubleOrNull()
    val humidityValue = humidity.toIntOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.greenhouse_add_reading_title, greenhouse.name), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(temperature, { temperature = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' } }, label = { Text(stringResource(R.string.greenhouse_temperature)) }, singleLine = true)
                OutlinedTextField(humidity, { humidity = it.filter(Char::isDigit).take(3) }, label = { Text(stringResource(R.string.greenhouse_humidity)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(stringResource(R.string.dacha_notes)) })
            }
        },
        confirmButton = {
            Button(
                onClick = { if (temperatureValue != null && humidityValue != null) onSave(temperatureValue, humidityValue, notes) },
                enabled = temperatureValue != null && temperatureValue in -50.0..80.0 && humidityValue != null && humidityValue in 0..100,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun WaterSupplyCard(record: WaterSupplyRecord, onUpdate: () -> Unit) {
    val percent = WaterSupplyRules.remainingPercent(record)
    val locale = LocalContext.current.resources.configuration.locales[0]
    val updatedDate = runCatching { LocalDate.ofEpochDay(record.updatedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(record.name, fontWeight = FontWeight.Bold, color = Forest)
            Text("${record.sourceType} · ${record.location}".trimEnd(' ', '·'), color = Muted)
            Text(stringResource(R.string.dacha_water_level, record.currentLitres, record.capacityLitres, percent), color = Forest, fontWeight = FontWeight.SemiBold)
            Text(
                stringResource(if (WaterSupplyRules.isLow(record)) R.string.dacha_water_low else R.string.dacha_water_available),
                color = if (WaterSupplyRules.isLow(record)) LocalDachaMateColors.current.warning else Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            if (record.notes.isNotBlank()) Text(record.notes, color = Muted)
            if (updatedDate.isNotBlank()) Text(stringResource(R.string.dacha_water_updated, updatedDate), color = Muted, style = MaterialTheme.typography.labelSmall)
            Button(onClick = onUpdate, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.dacha_water_update_level))
            }
        }
    }
}

@Composable
private fun WaterSupplyDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("TANK") }
    var capacity by rememberSaveable { mutableStateOf("") }
    var current by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    val capacityValue = capacity.toDoubleOrNull()
    val currentValue = current.toDoubleOrNull()
    SimpleRecordDialog(
        title = stringResource(R.string.dacha_water_add_source),
        fields = listOf(
            RecordField(name, { name = it.take(80) }, stringResource(R.string.dacha_water_name)),
            RecordField(type, { type = it.uppercase().take(20) }, stringResource(R.string.dacha_water_type)),
            RecordField(capacity, { capacity = it.filter { ch -> ch.isDigit() || ch == '.' } }, stringResource(R.string.dacha_water_capacity)),
            RecordField(current, { current = it.filter { ch -> ch.isDigit() || ch == '.' } }, stringResource(R.string.dacha_water_current)),
            RecordField(location, { location = it.take(100) }, stringResource(R.string.dacha_location)),
            RecordField(notes, { notes = it.take(1000) }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { onSave(name, type, capacityValue!!, currentValue!!, location, notes) },
        enabled = name.isNotBlank() && capacityValue != null && capacityValue > 0.0 &&
            currentValue != null && currentValue >= 0.0 && currentValue <= capacityValue,
    )
}

@Composable
private fun UpdateWaterSupplyLevelDialog(
    record: WaterSupplyRecord,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    var current by rememberSaveable(record.id) { mutableStateOf(record.currentLitres.toString()) }
    val value = current.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dacha_water_update_level), modifier = Modifier.semantics { heading() }) },
        text = {
            OutlinedTextField(
                value = current,
                onValueChange = { current = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.dacha_water_current)) },
                supportingText = { Text(stringResource(R.string.dacha_water_capacity_hint, record.capacityLitres)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(
                onClick = { value?.let(onSave) },
                enabled = value != null && value >= 0.0 && value <= record.capacityLitres,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun DachaPropertyCard(record: DachaPropertyRecord, latestInspection: PropertyInspection? = null) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(record.name, fontWeight = FontWeight.Bold, color = Forest)
            Text("${record.type} · ${record.condition}", color = Muted)
            latestInspection?.let { inspection ->
                val date = runCatching { LocalDate.ofEpochDay(inspection.inspectedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                Text(
                    if (locale.language == "en") "Latest inspection: $date · ${inspection.condition}" else "Последний осмотр: $date · ${inspection.condition}",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (record.location.isNotBlank()) Text(record.location, color = Muted)
            if (record.notes.isNotBlank()) Text(record.notes, color = Muted)
        }
    }
}

@Composable
private fun HouseholdAssetCard(asset: HouseholdAsset, onEdit: () -> Unit, onDelete: () -> Unit, onPhoto: () -> Unit, onScheduleMaintenance: () -> Unit) {
    val context = LocalContext.current
    val locale = context.resources.configuration.locales[0]
    val assetPhoto = remember(asset.photoFileName) {
        asset.photoFileName.takeIf { it.isNotBlank() }?.let { PlantPhotoStore.loadBitmap(context, it) }
    }
    val lifecycle = AssetLifecycleRules.snapshot(asset, LocalDate.now().toEpochDay())
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(asset.name, fontWeight = FontWeight.Bold, color = Forest)
            assetPhoto?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = if (locale.language == "en") "Photo of ${asset.name}" else "Фото: ${asset.name}",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(listOf(asset.category, asset.room, asset.condition).filter { it.isNotBlank() }.joinToString(" · "), color = Muted)
            if (asset.manufacturer.isNotBlank() || asset.model.isNotBlank()) Text(listOf(asset.manufacturer, asset.model).filter { it.isNotBlank() }.joinToString(" · "), color = Muted)
            if (asset.serialNumber.isNotBlank()) Text(if (locale.language == "en") "Serial: ${asset.serialNumber}" else "Серийный номер: ${asset.serialNumber}", color = Muted, style = MaterialTheme.typography.bodySmall)
            if (asset.barcode.isNotBlank()) Text(if (locale.language == "en") "Barcode / tag: ${asset.barcode}" else "Штрихкод / метка: ${asset.barcode}", color = Muted, style = MaterialTheme.typography.bodySmall)
            lifecycle.estimatedCurrentValue?.let { value -> Text("${asset.assetCurrency} ${"%.2f".format(value)} · ${if (locale.language == "en") "estimated value" else "оценочная стоимость"}", color = Muted, style = MaterialTheme.typography.bodySmall) }
            lifecycle.estimatedReplacementEpochDay?.let { day ->
                val date = runCatching { LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
                if (date.isNotBlank()) Text(if (locale.language == "en") "Estimated replacement: $date" else "Ориентировочная замена: $date", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (asset.warrantyExpiryEpochDay != null) Text(
                if (lifecycle.warrantyStatus == AssetLifecycleRules.WARRANTY_ACTIVE) { if (locale.language == "en") "Warranty active" else "Гарантия действует" }
                else if (locale.language == "en") "Warranty expired" else "Гарантия истекла",
                color = Muted, style = MaterialTheme.typography.bodySmall,
            )
            if (asset.notes.isNotBlank()) Text(asset.notes, color = Muted)
            OutlinedButton(onClick = onPhoto, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (locale.language == "en") {
                        if (asset.photoFileName.isBlank()) "Add asset photo" else "Replace asset photo"
                    } else {
                        if (asset.photoFileName.isBlank()) "Добавить фото вещи" else "Заменить фото вещи"
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text(if (LocalContext.current.resources.configuration.locales[0].language == "en") "Edit" else "Изменить") }
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text(if (LocalContext.current.resources.configuration.locales[0].language == "en") "Delete" else "Удалить") }
            }
            OutlinedButton(onClick = onScheduleMaintenance, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.dacha_asset_schedule_maintenance))
            }
        }
    }
}

@Composable
private fun UtilityReadingCard(reading: UtilityReading) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching { LocalDate.ofEpochDay(reading.recordedEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(reading.meterType, fontWeight = FontWeight.Bold, color = Forest)
            Text("${reading.reading} ${reading.unit}", color = Forest)
            if (reading.notes.isNotBlank()) Text(reading.notes, color = Muted)
            Text(date, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DachaVisitCard(visit: DachaVisit) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching { LocalDate.ofEpochDay(visit.visitEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(date, fontWeight = FontWeight.Bold, color = Forest)
            if (visit.activities.isNotBlank()) Text(visit.activities, color = Forest)
            if (visit.notes.isNotBlank()) Text(visit.notes, color = Muted)
        }
    }
}

@Composable
internal fun DachaPropertyDialog(onDismiss: () -> Unit, onSave: (String, String, String, String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("BUILDING") }
    var location by rememberSaveable { mutableStateOf("") }
    var condition by rememberSaveable { mutableStateOf("GOOD") }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var conditionMenuExpanded by remember { mutableStateOf(false) }
    var notes by rememberSaveable { mutableStateOf("") }
    val propertyTypes = listOf("BUILDING", "FENCE", "SHED", "GREENHOUSE", "PATH", "GATE", "WELL", "WATER_TANK", "OTHER")
    val conditions = listOf("EXCELLENT", "GOOD", "FAIR", "POOR", "CRITICAL")
    val typeLabel = when (type) {
        "BUILDING" -> stringResource(R.string.property_type_building)
        "FENCE" -> stringResource(R.string.property_type_fence)
        "SHED" -> stringResource(R.string.property_type_shed)
        "GREENHOUSE" -> stringResource(R.string.property_type_greenhouse)
        "PATH" -> stringResource(R.string.property_type_path)
        "GATE" -> stringResource(R.string.property_type_gate)
        "WELL" -> stringResource(R.string.property_type_well)
        "WATER_TANK" -> stringResource(R.string.property_type_water_tank)
        else -> stringResource(R.string.property_type_other)
    }
    val conditionLabel = when (condition) {
        "EXCELLENT" -> stringResource(R.string.property_condition_excellent)
        "FAIR" -> stringResource(R.string.property_condition_fair)
        "POOR" -> stringResource(R.string.property_condition_poor)
        "CRITICAL" -> stringResource(R.string.property_condition_critical)
        else -> stringResource(R.string.property_condition_good)
    }
    SimpleRecordDialog(
        title = stringResource(R.string.dacha_add_property),
        fields = listOf(
            RecordField(name, { name = it }, stringResource(R.string.dacha_name)),
            RecordField(location, { location = it }, stringResource(R.string.dacha_location)),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { onSave(name, type, location, condition, notes) },
        enabled = name.isNotBlank(),
        extraContent = {
            Text(stringResource(R.string.dacha_type), style = MaterialTheme.typography.labelLarge)
            Box {
                OutlinedButton(onClick = { typeMenuExpanded = true }, modifier = Modifier.fillMaxWidth().testTag("property_type_picker")) {
                    Text(typeLabel)
                }
                DropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                    propertyTypes.forEach { value ->
                        val label = when (value) {
                            "BUILDING" -> stringResource(R.string.property_type_building)
                            "FENCE" -> stringResource(R.string.property_type_fence)
                            "SHED" -> stringResource(R.string.property_type_shed)
                            "GREENHOUSE" -> stringResource(R.string.property_type_greenhouse)
                            "PATH" -> stringResource(R.string.property_type_path)
                            "GATE" -> stringResource(R.string.property_type_gate)
                            "WELL" -> stringResource(R.string.property_type_well)
                            "WATER_TANK" -> stringResource(R.string.property_type_water_tank)
                            else -> stringResource(R.string.property_type_other)
                        }
                        DropdownMenuItem(text = { Text(label) }, onClick = { type = value; typeMenuExpanded = false })
                    }
                }
            }
            Text(stringResource(R.string.dacha_condition), style = MaterialTheme.typography.labelLarge)
            Box {
                OutlinedButton(onClick = { conditionMenuExpanded = true }, modifier = Modifier.fillMaxWidth().testTag("property_condition_picker")) {
                    Text(conditionLabel)
                }
                DropdownMenu(expanded = conditionMenuExpanded, onDismissRequest = { conditionMenuExpanded = false }) {
                    conditions.forEach { value ->
                        val label = when (value) {
                            "EXCELLENT" -> stringResource(R.string.property_condition_excellent)
                            "FAIR" -> stringResource(R.string.property_condition_fair)
                            "POOR" -> stringResource(R.string.property_condition_poor)
                            "CRITICAL" -> stringResource(R.string.property_condition_critical)
                            else -> stringResource(R.string.property_condition_good)
                        }
                        DropdownMenuItem(text = { Text(label) }, onClick = { condition = value; conditionMenuExpanded = false })
                    }
                }
            }
        },
    )
}

@Composable
private fun HouseholdAssetDialog(asset: HouseholdAsset?, onDismiss: () -> Unit, onSave: (String, String, String, String, String, String, String, String, String, Long?, Double, String, Int, Long?, Int) -> Unit) {
    val context = LocalContext.current
    val locale = context.resources.configuration.locales[0]
    val english = locale.language == "en"
    var name by rememberSaveable(asset?.id) { mutableStateOf(asset?.name.orEmpty()) }
    var category by rememberSaveable(asset?.id) { mutableStateOf(asset?.category.orEmpty()) }
    var room by rememberSaveable(asset?.id) { mutableStateOf(asset?.room.orEmpty()) }
    var condition by rememberSaveable(asset?.id) { mutableStateOf(asset?.condition ?: "GOOD") }
    var notes by rememberSaveable(asset?.id) { mutableStateOf(asset?.notes.orEmpty()) }
    var manufacturer by rememberSaveable(asset?.id) { mutableStateOf(asset?.manufacturer.orEmpty()) }
    var model by rememberSaveable(asset?.id) { mutableStateOf(asset?.model.orEmpty()) }
    var serial by rememberSaveable(asset?.id) { mutableStateOf(asset?.serialNumber.orEmpty()) }
    var barcode by rememberSaveable(asset?.id) { mutableStateOf(asset?.barcode.orEmpty()) }
    var barcodeScanStatus by rememberSaveable(asset?.id) { mutableStateOf("") }
    var purchaseDate by rememberSaveable(asset?.id) { mutableStateOf(asset?.purchaseEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") }.orEmpty()) }
    var purchaseCost by rememberSaveable(asset?.id) { mutableStateOf(if (asset == null || asset.purchaseCost == 0.0) "" else asset.purchaseCost.toString()) }
    var currency by rememberSaveable(asset?.id) { mutableStateOf(asset?.assetCurrency ?: "INR") }
    var usefulLife by rememberSaveable(asset?.id) { mutableStateOf(asset?.expectedUsefulLifeYears?.takeIf { it > 0 }?.toString().orEmpty()) }
    var warrantyDate by rememberSaveable(asset?.id) { mutableStateOf(asset?.warrantyExpiryEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") }.orEmpty()) }
    var maintenanceInterval by rememberSaveable(asset?.id) { mutableStateOf(asset?.maintenanceIntervalDays?.takeIf { it > 0 }?.toString().orEmpty()) }
    val barcodeImagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val decoded = uri?.let { AssetBarcodeScanner.decodeFromUri(context, it) }
        if (decoded != null) {
            barcode = decoded
            barcodeScanStatus = if (locale.language == "en") "Barcode decoded offline." else "Штрихкод распознан офлайн."
        } else {
            barcodeScanStatus = if (locale.language == "en") "No supported barcode found in the selected image." else "В выбранном изображении штрихкод не найден."
        }
    }
    val purchaseEpoch = purchaseDate.trim().takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
    val warrantyEpoch = warrantyDate.trim().takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
    val cost = purchaseCost.trim().takeIf { it.isNotBlank() }?.toDoubleOrNull()
    val life = usefulLife.toIntOrNull() ?: 0
    val interval = maintenanceInterval.toIntOrNull() ?: 0
    val datesValid = (purchaseDate.isBlank() || purchaseEpoch != null) && (warrantyDate.isBlank() || warrantyEpoch != null)
    val costValid = purchaseCost.isBlank() || (cost != null && cost.isFinite() && cost >= 0.0)
    SimpleRecordDialog(
        title = if (asset == null) stringResource(R.string.dacha_add_asset) else if (english) "Edit asset" else "Изменить вещь",
        fields = listOf(
            RecordField(name, { name = it }, stringResource(R.string.dacha_name)),
            RecordField(category, { category = it }, stringResource(R.string.dacha_category)),
            RecordField(room, { room = it }, stringResource(R.string.dacha_room)),
            RecordField(condition, { condition = it }, stringResource(R.string.dacha_condition)),
            RecordField(manufacturer, { manufacturer = it }, if (english) "Manufacturer" else "Производитель"),
            RecordField(model, { model = it }, if (english) "Model" else "Модель"),
            RecordField(serial, { serial = it }, if (english) "Serial number" else "Серийный номер"),
            RecordField(barcode, { barcode = it.take(100) }, if (english) "Barcode / asset tag" else "Штрихкод / инвентарный номер"),
            RecordField(purchaseDate, { purchaseDate = it.take(10) }, if (english) "Purchase date (YYYY-MM-DD)" else "Дата покупки (ГГГГ-ММ-ДД)"),
            RecordField(purchaseCost, { purchaseCost = it.filter { ch -> ch.isDigit() || ch == '.' } }, if (english) "Purchase cost" else "Стоимость покупки"),
            RecordField(currency, { currency = it.take(3).uppercase() }, if (english) "Currency (ISO code)" else "Валюта (код ISO)"),
            RecordField(usefulLife, { usefulLife = it.filter(Char::isDigit).take(3) }, if (english) "Useful life (years)" else "Срок службы (лет)"),
            RecordField(warrantyDate, { warrantyDate = it.take(10) }, if (english) "Warranty expiry (YYYY-MM-DD)" else "Окончание гарантии (ГГГГ-ММ-ДД)"),
            RecordField(maintenanceInterval, { maintenanceInterval = it.filter(Char::isDigit).take(5) }, if (english) "Maintenance interval (days)" else "Интервал обслуживания (дней)"),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { onSave(name, category, room, condition, notes, manufacturer, model, serial, barcode, purchaseEpoch, cost ?: 0.0, currency, life, warrantyEpoch, interval) },
        enabled = name.isNotBlank() && datesValid && costValid && life in 0..100 && interval in 0..36500,
        extraContent = {
            OutlinedButton(
                onClick = { barcodeImagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (english) "Scan barcode from photo (offline)" else "Распознать штрихкод на фото (офлайн)")
            }
            if (barcodeScanStatus.isNotBlank()) {
                Text(
                    barcodeScanStatus,
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        },
    )
}

@Composable
private fun UtilityReadingDialog(onDismiss: () -> Unit, onSave: (String, Double, String, String) -> Unit) {
    var type by rememberSaveable { mutableStateOf("ELECTRICITY") }
    var reading by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("kWh") }
    var notes by rememberSaveable { mutableStateOf("") }
    SimpleRecordDialog(
        title = stringResource(R.string.dacha_add_reading),
        fields = listOf(
            RecordField(type, { type = it }, stringResource(R.string.dacha_meter_type)),
            RecordField(reading, { reading = it.filter { ch -> ch.isDigit() || ch == '.' } }, stringResource(R.string.dacha_reading_value)),
            RecordField(unit, { unit = it }, stringResource(R.string.dacha_meter_unit)),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { reading.toDoubleOrNull()?.let { onSave(type, it, unit, notes) } },
        enabled = (reading.toDoubleOrNull() ?: -1.0) >= 0.0,
    )
}

@Composable
private fun DachaVisitDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var activities by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    SimpleRecordDialog(
        title = stringResource(R.string.dacha_add_visit),
        fields = listOf(
            RecordField(activities, { activities = it }, stringResource(R.string.dacha_activities)),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { onSave(activities, notes) },
        enabled = activities.isNotBlank() || notes.isNotBlank(),
    )
}

private data class RecordField(val value: String, val onChange: (String) -> Unit, val label: String)

@Composable
private fun SimpleRecordDialog(
    title: String,
    fields: List<RecordField>,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    enabled: Boolean,
    extraContent: @Composable () -> Unit = {},
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                fields.forEach { field ->
                    OutlinedTextField(
                        value = field.value,
                        onValueChange = field.onChange,
                        label = { Text(field.label) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                extraContent()
            }
        },
        confirmButton = { Button(onClick = onSave, enabled = enabled) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun DachaTaskHistoryRow(task: DachaTask) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val completedDate = task.completedEpochDay?.let {
        runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrNull()
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold, color = Forest)
            Text(task.category, color = Muted, style = MaterialTheme.typography.labelSmall)
            if (task.assignedTo.isNotBlank()) Text(stringResource(R.string.dacha_assigned_to, task.assignedTo), color = Muted, style = MaterialTheme.typography.bodySmall)
            Text(
                completedDate?.let { stringResource(R.string.dacha_task_completed_on, it) }
                    ?: stringResource(R.string.dacha_task_completion_date_unknown),
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun DachaTaskCard(
    task: DachaTask,
    onCompleted: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val isRussian = locale.language == "ru"
    val due = task.dueEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrNull() }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                Modifier.fillMaxWidth().toggleable(
                    value = task.completed,
                    role = Role.Checkbox,
                    onValueChange = onCompleted,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(checked = task.completed, onCheckedChange = null)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(task.title, fontWeight = FontWeight.Bold, color = Forest)
                    Text("${task.category} · ${task.priority}", color = Muted, style = MaterialTheme.typography.labelSmall)
                    if (task.assignedTo.isNotBlank()) Text(stringResource(R.string.dacha_assigned_to, task.assignedTo), color = Muted)
                    if (due != null) Text(stringResource(R.string.dacha_task_due, due), color = Muted)
                    if (task.partsCost > 0.0 || task.labourCost > 0.0) {
                        Text(
                            (if (isRussian) "Расходы: " else "Recorded cost: ") +
                                "parts ${"%.2f".format(Locale.ROOT, task.partsCost)} + labour ${"%.2f".format(Locale.ROOT, task.labourCost)} ${task.maintenanceCurrency}",
                            color = Muted, style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (DachaTaskRules.isOverdue(task, LocalDate.now().toEpochDay())) {
                        Text(stringResource(R.string.dacha_task_overdue), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    if (task.completed) Text(stringResource(R.string.dacha_task_completed), color = Forest, style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit) { Text(if (isRussian) "Изменить" else "Edit") }
                TextButton(onClick = onDelete) { Text(if (isRussian) "Удалить" else "Delete") }
            }
        }
    }
}

@Composable
private fun GardenExpenseCard(expense: GardenExpense) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val date = runCatching { LocalDate.ofEpochDay(expense.spentEpochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy", locale)) }.getOrDefault("")
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(expense.description, fontWeight = FontWeight.Bold, color = Forest)
            Text(stringResource(R.string.dacha_expense_amount, expense.amount, expense.currency), color = Forest)
            Text(expense.category, color = Muted)
            if (expense.cropName.isNotBlank()) Text(stringResource(R.string.expense_crop_attribution) + ": ${expense.cropName}", color = Muted)
            if (expense.notes.isNotBlank()) Text(expense.notes, color = Muted)
            Text(date, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun DachaTaskDialog(
    task: DachaTask? = null,
    initialTitle: String = "",
    initialCategory: String = "PROPERTY",
    initialNotes: String = "",
    initialDueDate: String = "",
    initialLinkedAssetId: String = "",
    onDismiss: () -> Unit,
    householdMembers: List<HouseholdMember>,
    householdAssets: List<HouseholdAsset> = emptyList(),
    onSave: (String, String, String, String, String, String, String, Int, String, Double, Double, String) -> Unit,
) {
    var title by rememberSaveable(task?.id, initialTitle) { mutableStateOf(task?.title ?: initialTitle) }
    var category by rememberSaveable(task?.id, initialCategory) { mutableStateOf(task?.category ?: initialCategory) }
    var assignee by rememberSaveable(task?.id) { mutableStateOf(task?.assignedTo.orEmpty()) }
    var assigneeMemberId by rememberSaveable(task?.id) { mutableStateOf(task?.assigneeMemberId.orEmpty()) }
    var memberMenuExpanded by remember { mutableStateOf(false) }
    var dueDate by rememberSaveable(task?.id, initialDueDate) { mutableStateOf(task?.dueEpochDay?.let { runCatching { LocalDate.ofEpochDay(it).toString() }.getOrDefault("") } ?: initialDueDate) }
    var priority by rememberSaveable(task?.id) { mutableStateOf(task?.priority ?: "NORMAL") }
    var notes by rememberSaveable(task?.id, initialNotes) { mutableStateOf(task?.notes ?: initialNotes) }
    var repeatDays by rememberSaveable(task?.id) { mutableStateOf((task?.recurrenceIntervalDays ?: 0).toString()) }
    var linkedAssetId by rememberSaveable(task?.id, initialLinkedAssetId) { mutableStateOf(task?.linkedAssetId ?: initialLinkedAssetId) }
    var partsCost by rememberSaveable(task?.id) { mutableStateOf(if (task == null || task.partsCost == 0.0) "" else task.partsCost.toString()) }
    var labourCost by rememberSaveable(task?.id) { mutableStateOf(if (task == null || task.labourCost == 0.0) "" else task.labourCost.toString()) }
    var maintenanceCurrency by rememberSaveable(task?.id) { mutableStateOf(task?.maintenanceCurrency ?: "INR") }
    var assetMenuExpanded by remember { mutableStateOf(false) }
    var repeatMenuExpanded by remember { mutableStateOf(false) }
    val parsedRepeatDays = repeatDays.toIntOrNull()?.takeIf { it in DachaTaskRules.recurrenceIntervalsDays }
    val dueDateValid = dueDate.isBlank() || runCatching { LocalDate.parse(dueDate) }.isSuccess
    val parsedPartsCost = partsCost.trim().ifBlank { "0" }.toDoubleOrNull()
    val parsedLabourCost = labourCost.trim().ifBlank { "0" }.toDoubleOrNull()
    val costsValid = listOfNotNull(parsedPartsCost, parsedLabourCost).size == 2 &&
        listOf(parsedPartsCost, parsedLabourCost).all { it != null && it.isFinite() && it in 0.0..1_000_000_000.0 } &&
        maintenanceCurrency.trim().matches(Regex("[A-Za-z]{3}"))
    SimpleRecordDialog(
        title = if (task == null) stringResource(R.string.dacha_add_task) else if (LocalContext.current.resources.configuration.locales[0].language == "ru") "Изменить задачу" else "Edit maintenance task",
        fields = listOf(
            RecordField(title, { title = it }, stringResource(R.string.dacha_task_title)),
            RecordField(category, { category = it }, stringResource(R.string.dacha_task_category)),
            RecordField(assignee, { assignee = it; assigneeMemberId = "" }, stringResource(R.string.dacha_task_assignee)),
            RecordField(dueDate, { dueDate = it.take(10) }, stringResource(R.string.dacha_task_due_input)),
            RecordField(priority, { priority = it.uppercase() }, stringResource(R.string.dacha_task_priority)),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = {
            parsedRepeatDays?.let {
                onSave(title, category, assignee, assigneeMemberId, dueDate, priority, notes, it, linkedAssetId,
                    parsedPartsCost ?: 0.0, parsedLabourCost ?: 0.0, maintenanceCurrency.trim().uppercase())
            }
        },
        enabled = title.isNotBlank() && parsedRepeatDays != null && dueDateValid && costsValid &&
            (parsedRepeatDays == 0 || dueDate.isNotBlank()),
        extraContent = {
            val english = LocalContext.current.resources.configuration.locales[0].language == "en"
            Text(if (english) "Recorded maintenance costs (optional)" else "Учёт расходов на обслуживание (необязательно)",
                style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = partsCost, onValueChange = { partsCost = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) },
                modifier = Modifier.fillMaxWidth().testTag("maintenance_parts_cost"),
                label = { Text(if (english) "Parts cost" else "Стоимость запчастей") }, singleLine = true,
            )
            OutlinedTextField(
                value = labourCost, onValueChange = { labourCost = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) },
                modifier = Modifier.fillMaxWidth().testTag("maintenance_labour_cost"),
                label = { Text(if (english) "Labour cost" else "Стоимость работ") }, singleLine = true,
            )
            OutlinedTextField(
                value = maintenanceCurrency, onValueChange = { maintenanceCurrency = it.filter(Char::isLetter).take(3).uppercase() },
                modifier = Modifier.fillMaxWidth().testTag("maintenance_currency"),
                label = { Text(if (english) "Currency (3-letter code)" else "Валюта (3 буквы)") }, singleLine = true,
            )
            if (!costsValid) Text(
                if (english) "Enter non-negative amounts up to 1,000,000,000 and a three-letter currency code."
                else "Введите неотрицательные суммы до 1 000 000 000 и код валюты из трёх букв.",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
            )
            Text(stringResource(R.string.dacha_task_repeat_interval), style = MaterialTheme.typography.labelLarge)
            Box {
                OutlinedButton(
                    onClick = { repeatMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth().testTag("maintenance_repeat_interval"),
                ) {
                    Text(
                        if (parsedRepeatDays == 0) stringResource(R.string.dacha_task_repeat_once)
                        else stringResource(R.string.dacha_task_repeat_days, parsedRepeatDays ?: 0),
                    )
                }
                DropdownMenu(expanded = repeatMenuExpanded, onDismissRequest = { repeatMenuExpanded = false }) {
                    DachaTaskRules.recurrenceIntervalsDays.forEach { days ->
                        DropdownMenuItem(
                            text = {
                                Text(if (days == 0) stringResource(R.string.dacha_task_repeat_once)
                                    else stringResource(R.string.dacha_task_repeat_days, days))
                            },
                            onClick = { repeatDays = days.toString(); repeatMenuExpanded = false },
                        )
                    }
                }
            }
            if (householdMembers.isNotEmpty()) {
                Box {
                    OutlinedButton(onClick = { memberMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (assigneeMemberId.isBlank()) stringResource(R.string.dacha_choose_member)
                            else householdMembers.firstOrNull { it.id == assigneeMemberId }?.name ?: stringResource(R.string.dacha_choose_member))
                    }
                    DropdownMenu(expanded = memberMenuExpanded, onDismissRequest = { memberMenuExpanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.dacha_manual_assignee)) },
                            onClick = { assigneeMemberId = ""; assignee = ""; memberMenuExpanded = false })
                        householdMembers.forEach { member ->
                            DropdownMenuItem(text = { Text(member.name) },
                                onClick = { assigneeMemberId = member.id; assignee = member.name; memberMenuExpanded = false })
                        }
                    }
                }
            }
            if (householdAssets.isNotEmpty()) {
                Box {
                    OutlinedButton(onClick = { assetMenuExpanded = true }, modifier = Modifier.fillMaxWidth().testTag("maintenance_linked_asset")) {
                        Text(householdAssets.firstOrNull { it.id == linkedAssetId }?.name ?: stringResource(R.string.dacha_task_no_linked_asset))
                    }
                    DropdownMenu(expanded = assetMenuExpanded, onDismissRequest = { assetMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.dacha_task_no_linked_asset)) },
                            onClick = { linkedAssetId = ""; assetMenuExpanded = false },
                        )
                        householdAssets.forEach { asset ->
                            DropdownMenuItem(
                                text = { Text(asset.name) },
                                onClick = { linkedAssetId = asset.id; assetMenuExpanded = false },
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun GardenExpenseDialog(onDismiss: () -> Unit, onSave: (String, String, Double, String, String) -> Unit) {
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("SUPPLIES") }
    var amount by rememberSaveable { mutableStateOf("") }
    var cropName by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    SimpleRecordDialog(
        title = stringResource(R.string.dacha_add_expense),
        fields = listOf(
            RecordField(description, { description = it }, stringResource(R.string.dacha_expense_description)),
            RecordField(category, { category = it }, stringResource(R.string.dacha_expense_category)),
            RecordField(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' } }, stringResource(R.string.dacha_expense_amount_input)),
            RecordField(cropName, { cropName = it.take(80) }, stringResource(R.string.expense_crop_attribution)),
            RecordField(notes, { notes = it }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = { amount.toDoubleOrNull()?.let { value -> onSave(description, category, value, cropName, notes) } },
        enabled = description.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
    )
}

@Composable
private fun GardenPurchaseDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, String, Double, String, String, String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("SUPPLIES") }
    var crop by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf("pcs") }
    var totalCost by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("INR") }
    var supplier by rememberSaveable { mutableStateOf("") }
    var expiry by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    SimpleRecordDialog(
        title = stringResource(R.string.purchase_add),
        fields = listOf(
            RecordField(name, { name = it.take(100) }, stringResource(R.string.purchase_name)),
            RecordField(category, { category = it.take(40) }, stringResource(R.string.purchase_category)),
            RecordField(crop, { crop = it.take(80) }, stringResource(R.string.expense_crop_attribution)),
            RecordField(quantity, { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) }, stringResource(R.string.purchase_quantity)),
            RecordField(unit, { unit = it.take(20) }, stringResource(R.string.purchase_unit)),
            RecordField(totalCost, { totalCost = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) }, stringResource(R.string.purchase_total_cost)),
            RecordField(currency, { currency = it.uppercase().take(3) }, stringResource(R.string.purchase_currency)),
            RecordField(supplier, { supplier = it.take(100) }, stringResource(R.string.purchase_supplier)),
            RecordField(expiry, { expiry = it.take(10) }, stringResource(R.string.purchase_expiry)),
            RecordField(notes, { notes = it.take(1000) }, stringResource(R.string.dacha_notes)),
        ),
        onDismiss = onDismiss,
        onSave = {
            val count = quantity.toDoubleOrNull()
            val cost = totalCost.toDoubleOrNull()
            if (count != null && cost != null) onSave(name, category, crop, count, unit, cost, currency, supplier, expiry, notes)
        },
        enabled = name.isNotBlank() && (quantity.toDoubleOrNull() ?: 0.0) > 0.0 && (totalCost.toDoubleOrNull() ?: -1.0) >= 0.0 && currency.length == 3,
    )
}

@Composable
private fun GardenPurchaseCard(purchaseRecord: GardenPurchase, onUpdate: () -> Unit, onConsume: () -> Unit) {
    val status = GardenPurchaseRules.stockStatus(purchaseRecord, LocalDate.now().toEpochDay())
    val statusText = when (status) {
        "EXPIRED" -> stringResource(R.string.purchase_status_expired)
        "DEPLETED" -> stringResource(R.string.purchase_status_depleted)
        "LOW" -> stringResource(R.string.purchase_status_low)
        else -> stringResource(R.string.purchase_status_available)
    }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(purchaseRecord.name, fontWeight = FontWeight.Bold, color = Forest)
            Text(stringResource(R.string.purchase_stock_line, purchaseRecord.remainingQuantity, purchaseRecord.quantity, purchaseRecord.unit), color = Forest)
            Text("$statusText · ${purchaseRecord.category}", color = Muted)
            if (purchaseRecord.plantName.isNotBlank()) Text(stringResource(R.string.expense_crop_attribution) + ": ${purchaseRecord.plantName}", color = Muted)
            if (purchaseRecord.supplier.isNotBlank()) Text(purchaseRecord.supplier, color = Muted)
            Text(stringResource(R.string.purchase_cost_line, purchaseRecord.totalCost, purchaseRecord.currency), color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onConsume, enabled = purchaseRecord.remainingQuantity > 0.0) { Text(stringResource(R.string.purchase_consume_stock)) }
                TextButton(onClick = onUpdate) { Text(stringResource(R.string.purchase_update_stock)) }
            }
        }
    }
}


@Composable
private fun ConsumeGardenPurchaseDialog(
    purchaseRecord: GardenPurchase,
    onDismiss: () -> Unit,
    onSave: (Double, String, String) -> Unit,
) {
    var quantity by rememberSaveable(purchaseRecord.id) { mutableStateOf("") }
    var cropName by rememberSaveable(purchaseRecord.id) { mutableStateOf(purchaseRecord.plantName) }
    var notes by rememberSaveable(purchaseRecord.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.purchase_consume_stock), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.purchase_consume_available, purchaseRecord.remainingQuantity, purchaseRecord.unit), color = Muted)
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) },
                    label = { Text(stringResource(R.string.purchase_consume_quantity)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it.take(80) },
                    label = { Text(stringResource(R.string.expense_crop_attribution)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(500) },
                    label = { Text(stringResource(R.string.dacha_notes)) },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { quantity.toDoubleOrNull()?.let { onSave(it, cropName, notes) } },
                enabled = quantity.toDoubleOrNull()?.let { it > 0.0 && it <= purchaseRecord.remainingQuantity } == true,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun UpdateGardenPurchaseDialog(purchaseRecord: GardenPurchase, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var remaining by rememberSaveable(purchaseRecord.id) { mutableStateOf(purchaseRecord.remainingQuantity.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.purchase_update_stock), modifier = Modifier.semantics { heading() }) },
        text = {
            OutlinedTextField(
                value = remaining,
                onValueChange = { remaining = it.filter { ch -> ch.isDigit() || ch == '.' }.take(14) },
                label = { Text(stringResource(R.string.purchase_remaining, purchaseRecord.unit, purchaseRecord.quantity)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(
                onClick = { remaining.toDoubleOrNull()?.let(onSave) },
                enabled = remaining.toDoubleOrNull()?.let { it >= 0.0 && it <= purchaseRecord.quantity } == true,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun GardenBudgetDialog(onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dacha_set_budget), modifier = Modifier.semantics { heading() }) },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.dacha_budget_amount)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(onClick = { amount.toDoubleOrNull()?.let(onSave) }, enabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun CropRotationCard(record: CropRotationRecord, warning: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${record.year} · ${record.zoneName}", fontWeight = FontWeight.Bold, color = Forest)
            Text(record.cropName, color = Forest)
            Text(record.cropFamily, color = Muted, style = MaterialTheme.typography.labelSmall)
            if (warning) Text(stringResource(R.string.rotation_warning), color = LocalDachaMateColors.current.warning, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AddCropRotationDialog(
    zones: List<GardenZone>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit,
) {
    var selectedZoneId by rememberSaveable { mutableStateOf(zones.firstOrNull()?.id.orEmpty()) }
    var customZoneName by rememberSaveable { mutableStateOf("") }
    var cropName by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf(LocalDate.now().year.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rotation_add), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (zones.isNotEmpty()) {
                    zones.forEach { zone ->
                        TextButton(onClick = { selectedZoneId = zone.id }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selectedZoneId == zone.id) "✓ " else "") + zone.name, color = if (selectedZoneId == zone.id) Forest else Muted)
                        }
                    }
                } else {
                    OutlinedTextField(customZoneName, { customZoneName = it.take(40) }, label = { Text(stringResource(R.string.garden_zone_name)) }, singleLine = true)
                }
                OutlinedTextField(cropName, { cropName = it.take(80) }, label = { Text(stringResource(R.string.rotation_crop_name)) }, singleLine = true)
                OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.rotation_year)) }, singleLine = true)
                CropRotationRules.familyForCrop(cropName)?.let {
                    Text(stringResource(R.string.rotation_family_detected, it), color = Muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val zone = zones.firstOrNull { it.id == selectedZoneId }
                val name = zone?.name ?: customZoneName.trim()
                val parsedYear = year.toIntOrNull()
                if (name.isNotBlank() && cropName.isNotBlank() && parsedYear != null) onSave(selectedZoneId, name, cropName.trim(), parsedYear)
            }, enabled = cropName.isNotBlank() && year.toIntOrNull() != null && (zones.isNotEmpty() || customZoneName.isNotBlank())) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}


@Composable
private fun CompanionPairCheck(guide: PlantGuide, languageTag: String) {
    val english = languageTag == "en-IN"
    val candidates = remember(languageTag) {
        PlantKnowledgeBase.all(languageTag).filterNot { it.id == guide.id }
    }
    var expanded by rememberSaveable(guide.id) { mutableStateOf(false) }
    var selectedCropId by rememberSaveable(guide.id) { mutableStateOf("") }
    val selected = candidates.firstOrNull { it.id == selectedCropId }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (english) "Check another crop pairing" else "Проверить сочетание с другой культурой",
            fontWeight = FontWeight.SemiBold,
            color = Forest,
            style = MaterialTheme.typography.labelMedium,
        )
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    selected?.let { if (english) it.nameEn else it.nameRu }
                        ?: if (english) "Choose a crop" else "Выберите культуру"
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                candidates.forEach { candidate ->
                    DropdownMenuItem(
                        text = { Text(if (english) candidate.nameEn else candidate.nameRu) },
                        onClick = {
                            selectedCropId = candidate.id
                            expanded = false
                        },
                    )
                }
            }
        }
        selected?.let { crop ->
            val relationship = CompanionPlantingRules.relationshipBetween(guide.id, crop.id)
            val message = when (relationship) {
                com.dachamate.app.data.CompanionRelationship.BENEFICIAL ->
                    if (english) "Curated guidance: beneficial neighbours." else "По справочнику: благоприятное соседство."
                com.dachamate.app.data.CompanionRelationship.CAUTION ->
                    if (english) "Caution: consider separation or crop rotation." else "Осторожно: рассмотрите раздельную посадку или севооборот."
                com.dachamate.app.data.CompanionRelationship.NO_CURATED_RELATIONSHIP ->
                    if (english) "No curated pairing guidance is available; this does not mean the crops are incompatible." else "Рекомендация для этой пары не составлена; это не означает несовместимость культур."
            }
            Text(
                text = message,
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun GardenPurchaseOrderDialog(
    plan: List<GardenRestockPlanItem>,
    onDismiss: () -> Unit,
    onSave: (supplier: String, notes: String) -> Unit,
) {
    var supplier by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.purchase_order_dialog_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.purchase_order_preview, plan.size), fontWeight = FontWeight.SemiBold)
                plan.take(12).forEach { item ->
                    Text(
                        stringResource(
                            R.string.purchase_order_line,
                            item.itemName,
                            "%.2f".format(item.suggestedQuantity),
                            item.unit,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (plan.size > 12) {
                    Text(
                        stringResource(R.string.purchase_order_more_lines, plan.size - 12),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it.take(100) },
                    label = { Text(stringResource(R.string.purchase_order_supplier_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(1000) },
                    label = { Text(stringResource(R.string.purchase_order_notes_label)) },
                    minLines = 2,
                    maxLines = 3,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(supplier, notes) }) {
                Text(stringResource(R.string.purchase_order_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.purchase_order_dialog_cancel))
            }
        },
    )
}

@Composable
private fun GardenPurchaseOrderCard(
    order: GardenPurchaseOrder,
    onMarkOrdered: () -> Unit,
    onCancel: () -> Unit,
) {
    val statusText = when (order.status) {
        "ORDERED" -> stringResource(R.string.purchase_order_status_ordered)
        "CANCELLED" -> stringResource(R.string.purchase_order_status_cancelled)
        else -> stringResource(R.string.purchase_order_status_draft)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(statusText, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(
                    R.string.purchase_order_created,
                    runCatching { LocalDate.ofEpochDay(order.createdEpochDay).toString() }.getOrDefault("—"),
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                if (order.supplier.isBlank()) stringResource(R.string.purchase_order_no_supplier)
                else stringResource(R.string.purchase_order_supplier, order.supplier),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            order.lines.forEach { line ->
                Text(
                    stringResource(
                        R.string.purchase_order_line,
                        line.itemName,
                        "%.2f".format(line.quantity),
                        line.unit,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (order.status == "ORDERED") {
                Text(
                    stringResource(R.string.purchase_order_ordered_note),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (order.status == "DRAFT") {
                    TextButton(onClick = onMarkOrdered) {
                        Text(stringResource(R.string.purchase_order_mark_ordered))
                    }
                }
                if (order.status == "DRAFT" || order.status == "ORDERED") {
                    TextButton(onClick = onCancel) {
                        Text(stringResource(R.string.purchase_order_cancel))
                    }
                }
            }
        }
    }
}
