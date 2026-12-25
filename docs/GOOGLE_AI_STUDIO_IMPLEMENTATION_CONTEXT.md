# DachaMate — Google AI Studio Implementation Context

This document records the actual architecture, inventory, conventions, baseline verification results, and technical debt of the imported **DachaMate** Android application (`com.dachamate.app`, v`1.0.0`) as inspected directly from source.

## 1. Project Identity & Build Configuration

| Property | Value |
| --- | --- |
| Application ID / Namespace | `com.dachamate.app` (debug suffix `.debug`) |
| Version | `1.0.0` (`versionCode = 1`) — **do not increment** |
| SDK levels | `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36` |
| Build toolchain (AI Studio container) | JDK 21 (Temurin 21.0.13.1), Gradle `9.3.1`, AGP `9.1.1` (aligned from repo `9.5.0`), Kotlin Compose plugin `2.4.10`, Compose BOM `2025.01.00`, Activity Compose `1.10.1` |
| Signing | `debugConfig` uses `${rootDir}/debug.keystore` (`androiddebugkey` / `android`). Release signing activates only when `ANDROID_KEYSTORE_PATH` is set. |
| Static analysis & SBOM | `dev.detekt` (`2.0.0-alpha.8`, `ignoreFailures = true`), `org.cyclonedx.bom` (`3.6.1`) |
| Crash diagnostics | `ru.ok.tracer` (`1.6.0`). Disabled in debug builds and whenever `TRACER_APP_TOKEN`/`TRACER_PLUGIN_TOKEN` are absent (`TracerDiagnosticsPolicy.isEnabled`). |
| Manifest permissions | `INTERNET` (Tracer release diagnostics only), `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` |
| Backup rules | `android:allowBackup="false"`, `res/xml/data_extraction_rules.xml` excludes cloud backup and device transfer. |
| App components | `DachaMateApplication`, `MainActivity` (`configChanges="locale|layoutDirection"`), `GardenOverviewWidgetProvider`, `GardenReminderReceiver` |

**Note on `INTERNET` permission:** Declared in `AndroidManifest.xml` solely for optional release-build Tracer crash/ANR diagnostics. Do not expand network usage or introduce cloud APIs, ads, or analytics SDKs.

## 2. Application Architecture

- **UI framework:** Pure Jetpack Compose with Material 3 (`Scaffold`, `NavigationBar`, `Card`, `AlertDialog`, `OutlinedTextField`, `Slider`). No XML activity layouts; only the home-screen widget uses XML (`res/layout/widget_garden_overview.xml`).
- **Entry points:**
  - `DachaMateApplication.kt` — implements `HasTracerConfiguration`; returns `emptyList()` in debug or unconfigured builds.
  - `MainActivity.kt` — applies stored locale (`LanguageStore.getLanguageTag`) in `attachBaseContext`, refreshes home-screen widget in `onResume`, mounts `DachaMateApp(onLanguageSelected = ...)`. Does **not** currently call `enableEdgeToEdge()`.
- **State management:** Single root composable `DachaMateApp` holds all app state via `remember` / `rememberSaveable` and mutates `Store` singletons directly (no ViewModel layer or Navigation Compose graph).
- **Source size:** ~14,795 lines of Kotlin across `app/src/main/java/com/dachamate/app/`.
  - `ui/DachaMateApp.kt`: **6,001 lines** (primary monolithic UI file containing all 6 tabs, 11 Library sub-modes, 8 Dacha sub-modes, and ~40 dialogs/cards).
  - Remaining UI files: `CareReminderComponents.kt` (150 lines), `DachaMateLaunchOverlay.kt` (113 lines), `GardenSearchComponents.kt` (61 lines), `LegalStatements.kt` (201 lines), `SeasonalPropertyChecklist.kt` (218 lines), `V1EnhancementComponents.kt` (159 lines).
  - `data/`: 46 files containing domain models, pure validation/analytics rules, and `SharedPreferences`-backed stores.

## 3. Navigation Structure & Complete Screen Inventory

No Navigation Compose library is used. Routing uses integer/string state (`selectedTab`, `libraryMode`, `dachaMode`) inside `DachaMateApp`.

### Primary Bottom Navigation (`NavigationBar`, test tags `bottom_navigation_0`..`5`)

| Tab index | Label (RU / EN-IN) | Icon | Contents |
| --- | --- | --- | --- |
| `0` | Обзор / Home | `Icons.Filled.Home` | Greeting, 3 `MetricCard`s (plants, watering due, beds), global search (`GardenSearchRules`), upcoming watering list, garden tip, reminders overview |
| `1` | Мой сад / My Garden | `Icons.Filled.LocalFlorist` | `gardenViewMode` toggle: `LIST` (plant search, plant rows, lifecycle/photo/remove/add dialogs) and `PLANNER` (`GardenPlanner` 10×10 grid with drag-and-drop + accessible move actions + infrastructure overlays) |
| `2` | Полив / Watering | `Icons.Filled.WaterDrop` | `WateringCalendar` monthly view + 30-day agenda (watering, expected harvest, care reminders, tasks, irrigation, planting windows) |
| `3` | Журнал / Journal | `Icons.Filled.History` | Care journal events, add care event dialog, care reminders management |
| `4` | Справочник / Library | `Icons.AutoMirrored.Filled.MenuBook` | Horizontal chip/button switcher for **11 sub-modes** (see below) |
| `5` | Настройки / Settings | `Icons.Filled.Settings` | Text size slider (`50%`–`200%`), language switcher (`ru-RU` / `en-IN`), notification permission + 6 category checkboxes, about, Privacy & Accessibility statement dialogs, export garden report (SAF), JSON backup/restore, corrupted-data recovery, version label |

A persistent horizontal **garden selector strip** (`gardens` + `Manage gardens`) renders above `when (selectedTab)` on every tab.

### Tab 4 (`libraryMode`) Sub-Screens

1. `GUIDE` — Bilingual crop guides, region selector (`PlantingRegion`), topic filter chips, companion planting pair checker, plant protection/feeding notes.
2. `SEEDS` — Seed bank (`SeedBatchCard`, add batch, germination test update).
3. `PROTECTION` — Pest/disease guides, cold-stress alerts (from greenhouse sensors), plant health observation logger.
4. `SEASONAL` — Seasonal garden checklist + `SeasonalPropertyChecklistCard` (safety, structures, utilities, equipment).
5. `SOIL` — Soil profiles (`SoilProfileCard`), review interval config, pH trend comparison, `SoilAmendmentHistoryCard`.
6. `HARVEST` — Harvest records, remaining stock updates, harvest sales, preservation batches, monthly harvest calendar.
7. `DACHA` — Nested switcher with **8 sub-modes** (`dachaMode`):
   - `PROPERTY` (buildings/structures + `PropertyInspectionHistoryCard`)
   - `ASSETS` (household assets, maintenance forecast, status filter, link to tasks)
   - `UTILITIES` (electricity/water/gas readings & consumption deltas)
   - `WATER` (wells/tanks/rainwater levels & low-stock alerts)
   - `VISITS` (dacha visit log)
   - `TASKS` (task list, recurrence, overdue/upcoming summary, completed task history filter)
   - `MEMBERS` (local household member profiles & task workload)
   - `FINANCE` (expenses, annual budget, purchases, stock movements & thresholds)
8. `IRRIGATION` — Irrigation systems & logged runs.
9. `GREENHOUSE` — Greenhouses & temperature/humidity climate readings (frost/humidity warnings).
10. `ROTATION` — Crop rotation history & same-family warnings.
11. `ANALYTICS` — Overview metrics, yield by crop/zone/bed, multi-year comparisons, resource usage, unit economics, profitability/sales, seasonal report sharing.

### Overlays & Legal Dialogs

- **Launch overlay:** `DachaMateLaunchOverlay` (`testTag("launch_overlay")`) — 5-second auto-dismiss splash card with tap-anywhere dismiss, `Role.Button`, `heading()`, and `R.mipmap.dachamate_logo`.
- **Privacy dialog:** `PrivacyStatementDialog` in `LegalStatements.kt` (inline `PRIVACY_RU` and `PRIVACY_EN`, dated 23 December 2026).
- **Accessibility dialog:** `AccessibilityStatementDialog` in `LegalStatements.kt` (inline `ACCESSIBILITY_RU` and `ACCESSIBILITY_EN`, dated 23 December 2026). Shows text-only WCAG 2.2 AA design-target header (`showWcagBadge = true`); does **not** yet render the gold badge PNG (`res/drawable-nodpi/wcag_22_aa_gold.png`).

## 4. Existing Design System & Theme Implementation

- **No centralized `Theme.kt` existed** prior to Prompt 1.
- Inline `MaterialTheme(colorScheme = lightColorScheme(...))` lives in `DachaMateApp.kt` (lines 513–531) using a single light Forest & Cream palette:
  - `FOREST_ARGB = 0xFF1E513B`, `CREAM_ARGB = 0xFFF7F5EC`, `MUTED_ARGB = 0xFF5B685F`
  - `WARNING_ARGB = 0xFF9A5A00`, `ERROR_ARGB = 0xFFB3261E`, `ERROR_ALT_ARGB = 0xFFB42318`
  - `SOFT_GREEN_SURFACE_ARGB = 0xFFE5EFE7`, `SOFT_YELLOW_SURFACE_ARGB = 0xFFFFF2CC`
- **Hardcoded colors across UI files:** `Color(0xFF...)` appears 20 times in `app/src/main/java/com/dachamate/app/ui/` (`DachaMateLaunchOverlay`, `CareReminderComponents`, `GardenSearchComponents`, `SeasonalPropertyChecklist`, `V1EnhancementComponents`, and `DachaMateApp`), plus frequent `Color.White` card containers.
- **No dark theme**, no custom `Typography`, and no custom `Shapes` overrides currently exist.
- **Home-screen widget** uses hardcoded `#1E513B`, `#FFFFFF`, and `#E5F0E8` in XML drawables/layouts.
- **Branding assets present:**
  - `app/src/main/res/mipmap-nodpi/dachamate_logo.png` (2.6 MB) — referenced by `AndroidManifest.xml` and `DachaMateLaunchOverlay.kt`
  - `app/src/main/res/drawable/ic_dachamate.png` (2.6 MB) — currently unused in code (reported by lint `UnusedResources`)
  - `app/src/main/res/drawable-nodpi/wcag_22_aa_gold.png` (7.5 KB) — **ready on disk, not yet rendered in UI**
  - `assets/branding/DachaMate_Logo.png`, `WCAG-2._2-AA-Blue.png`, `WCAG-2._2-AA-Gold.png`

## 5. Data Storage, Backup & Privacy Architecture

- **Storage mechanism:** 100% local `SharedPreferences` (JSON arrays/objects) + app-private file storage (`filesDir/plant-photos/` and `noBackupFilesDir/pending-garden-exports/`). No Room/SQLite, no DataStore, no remote database.
- **Backup allowlist (`GardenBackupRules`, schema version 7):**
  - Tracks 21 preference stores including `dachamate_settings`, `dachamate_garden`, `dachamate_gardens`, `dachamate_care_journal`, `dachamate_zones`, `dachamate_seed_bank`, `dachamate_soil_profiles`, `dachamate_harvest`, `dachamate_property`, `dachamate_household_assets`, `dachamate_utility_readings`, `dachamate_visits`, `dachamate_tasks`, `dachamate_finance`, `dachamate_crop_rotation`, `dachamate_seasonal_checklists`, `dachamate_care_reminders`, `dachamate_water_supply`, `dachamate_greenhouses`, `dachamate_irrigation`, `dachamate_preservation_batches`, `dachamate_household_members`.
  - **Important:** `dachamate_accessibility` (holds `text_scale_percent`) and `dachamate_seasonal_property_checklist` are **not** currently in `GardenBackupRules.currentPreferenceStores`.
  - Storing new theme preferences in **`dachamate_settings`** (`app_theme_id`) ensures automatic backup inclusion without changing schema version 7.
- **Export / backup:** User-initiated SAF `CreateDocument` / `OpenDocument` for plain-text garden export and unencrypted JSON backups (max 30 MB, includes base64 plant photos).
- **Recovery:** `GardenStore` keeps a recovery snapshot when malformed JSON is detected.

## 6. Accessibility & Localisation Architecture

- **In-app text scaling:** Persisted in `dachamate_accessibility` (`text_scale_percent`, 50–200%, step 5%), applied via `CompositionLocalProvider(LocalDensity provides Density(density, fontScale = baseDensity.fontScale * (textScalePercent / 100f)))`.
- **Semantics & tests:** Extensive `semantics` usage (`heading()`, `selected`, `Role.Button`, `Role.RadioButton`, `Role.Checkbox`, `stateDescription`) and `testTag` attributes (`launch_overlay`, `bottom_navigation_0..5`, `accessibility_text_scale_*`).
- **Contrast regression tests:** `AccessibilityContrastTest.kt` checks the V1 forest/cream palette constants against 4.5:1 (text) and 3.0:1 (non-text). Prompts 2–3 should extend contrast testing to cover all 20+ themes!
- **Localisation:**
  - Default `res/values/strings.xml` is **Russian (`ru-RU`)** (678 lines).
  - Secondary `res/values-en-rIN/strings.xml` is **English (India) (`en-IN`)**.
  - Key `legal_language` switches inline legal text in `LegalStatements.kt`.
  - **Debt:** Several secondary UI components (`V1EnhancementComponents.kt`, `SeasonalPropertyChecklist.kt`, and parts of `DachaMateApp.kt`) branch inline on `locale.language == "en"` instead of `strings.xml`.

## 7. Tablet & Responsive-Layout Status

- **Before Prompt 1:** Zero responsive breakpoints (`WindowSizeClass` / `BoxWithConstraints` / `NavigationRail`). All tabs render a single scrollable `Column` centered inside `Modifier.widthIn(max = 760.dp)` with a bottom `NavigationBar` regardless of screen width or orientation.
- **Prompt 1 foundation added:** `ui/layout/AdaptiveWindowLayout.kt` provides dependency-free `DachaWindowWidthClass` (`Compact` < 600dp, `Medium` 600–839dp, `Expanded` ≥ 840dp), `DachaWindowLayoutInfo`, `LocalDachaWindowLayout`, and `ProvideDachaWindowLayout`.

## 8. Foundations Added in Prompt 1

1. **`app/src/main/java/com/dachamate/app/ui/theme/DachaMateThemeTokens.kt`**
   - `DachaMatePalette`, `DachaMateThemeOption`, `DachaMateSemanticColors`, `LocalDachaMateColors`, `DachaMateThemes` (seeded with `ClassicDacha`), and `DachaMateThemeStore` (backed by existing `dachamate_settings`).
2. **`app/src/main/java/com/dachamate/app/ui/layout/AdaptiveWindowLayout.kt`**
   - `DachaWindowWidthClass`, `DachaWindowLayoutInfo`, `LocalDachaWindowLayout`, `ProvideDachaWindowLayout`.
3. **`app/src/test/java/com/dachamate/app/ui/FoundationArchitectureTest.kt`**
   - JVM unit tests covering theme resolution, fallback behavior, semantic color mapping, and responsive width breakpoints.
4. **Compiler warning fixes:**
   - Removed unnecessary `!!` in `data/SoilProfile.kt` (`SoilProfileTrendRules.compare`).
   - Replaced deprecated `Icons.Filled.MenuBook` with `Icons.AutoMirrored.Filled.MenuBook` in `ui/DachaMateApp.kt`.

## 9. Baseline Verification Results (25 Dec 2026)

| Check | Command / Tool | Result | Notes |
| --- | --- | --- | --- |
| Debug build | `compile_applet` (`assembleDebug`) | **PASS** | `app/build/outputs/apk/debug/app-debug.apk` (23 MB) |
| Release build | `./gradlew :app:assembleRelease` | **PASS** | `app/build/outputs/apk/release/app-release-unsigned.apk` (17 MB); `lintVitalRelease` passed; unsigned because `ANDROID_KEYSTORE_PATH` is unset |
| Unit tests | `./gradlew :app:testDebugUnitTest` | **PASS** | **61 suites, 468 tests, 0 failures, 0 errors, 0 skipped** (pre-foundation baseline) |
| Android Lint | `./gradlew :app:lintDebug` | **PASS (warnings only)** | **0 errors, 93 warnings** (`UseKtx`: 37, `UnusedResources`: 28, `PluralsCandidate`: 13, `GradleDependency`: 6, `NewerVersionAvailable`: 2, others: 7) |
| Detekt | `./gradlew :app:detekt` | **PASS (`ignoreFailures = true`)** | **2,152 findings** (`MaxLineLength`: 1,601, `MagicNumber`: 359, `FunctionNaming`: 75, `CyclomaticComplexMethod`: 34, `ReturnCount`: 27, `ComplexCondition`: 22, `LongMethod`: 17, others: 17) |
| Instrumented tests (`androidTest/`) | N/A | **NOT RUN** | No Android emulator or ADB available in the AI Studio container. `LaunchOverlayAccessibilityTest` and `NavigationAccessibilitySemanticsTest` must be kept compatible by preserving existing `testTag` and semantic contracts. |

## 10. Known Technical Debt & Risks

1. **Monolithic UI file (`DachaMateApp.kt`, 6,001 lines):** Extract cohesive sections/screens incrementally during redesign rather than rewriting in one pass.
2. **Hardcoded UI colors:** Replace the 20 `Color(0xFF...)` occurrences and `Color.White` card fills with `MaterialTheme.colorScheme` / `LocalDachaMateColors` so all 20+ themes and dark modes apply cleanly.
3. **Hardcoded inline bilingual strings:** `V1EnhancementComponents.kt`, `SeasonalPropertyChecklist.kt`, and sections of `DachaMateApp.kt` use `if (english) ... else ...` instead of `strings.xml`.
4. **Backup allowlist gaps:** `dachamate_accessibility` and `dachamate_seasonal_property_checklist` are not in `GardenBackupRules.currentPreferenceStores`.
5. **Uncompressed branding PNGs:** `dachamate_logo.png` and `ic_dachamate.png` are each ~2.6 MB; keep manifest/resource references stable unless intentionally optimizing.
6. **Edge-to-edge:** `MainActivity.kt` does not call `enableEdgeToEdge()`; verify inset handling when adopting it.
7. **Instrumentation test contract:** Preserve `launch_overlay`, `bottom_navigation_0..5`, `accessibility_text_scale_slider`, `accessibility_text_scale_value`, and `accessibility_text_scale_reset` tags and semantics.
8. **WCAG badge asset:** `res/drawable-nodpi/wcag_22_aa_gold.png` exists on disk but is not yet displayed in `LegalStatements.kt` / Settings.

## 11. Recommended Execution Sequence for Prompts 2–5

1. **Prompt 2 (Design System & Visual Redesign):** Wire `DachaMateTheme` + `LocalDachaMateColors` into `DachaMateApp`, add Material 3 `Typography` and `Shapes`, replace hardcoded colors in all UI files (including `DachaMateLaunchOverlay`, `CareReminderComponents`, `GardenSearchComponents`, `SeasonalPropertyChecklist`, `V1EnhancementComponents`), refresh the visual hierarchy of cards/headers/navigation/launch overlay while keeping every existing workflow and `testTag`.
2. **Prompt 3 (20+ Russian-Context Themes & Settings UX):** Expand `DachaMateThemes.all` to ≥ 20 curated light & dark Russian-context themes (seasonal, nature, heritage, high-contrast/evening), add WCAG 2.2 AA automated contrast tests across every theme, and build a clean bilingual theme picker inside Settings persisted via `DachaMateThemeStore`.
3. **Prompt 4 (Privacy, Accessibility & WCAG Badge Integration):** Update `PRIVACY_RU`/`PRIVACY_EN` and `ACCESSIBILITY_RU`/`ACCESSIBILITY_EN` accurately, display `R.drawable.wcag_22_aa_gold` with truthful non-certification captions and proper `contentDescription` in the Accessibility Statement dialog (and optionally Settings summary), and ensure no exaggerated claims.
4. **Prompt 5 (Comprehensive Tablet & Landscape Optimization + Final Verification):** Wrap `DachaMateApp` in `ProvideDachaWindowLayout`, replace bottom `NavigationBar` with `NavigationRail` on `Medium`/`Expanded` widths, introduce adaptive multi-column grids / supporting panes for Home, Garden/Planner, Library sub-sections, Analytics, and Settings, audit 200% text scaling reflow, and run final debug/release builds, unit tests, lint, and detekt checks.
