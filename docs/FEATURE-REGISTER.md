# DachaMate V1 — Master Feature Register

**Application ID:** `com.dachamate.app`  
**Application version:** `1.0.0` (retained under the user's V1-only instruction)  
**Release identity:** V1 remains V1 until the user explicitly confirms RuStore upload.  
**Storage model:** Offline-first, local Android storage.  
**Locales:** Russian (default) and English (India).

Status reflects code merged to `main` through PR #71. Harvest estimates now support normalized English/Russian crop aliases and feed Smart Recommendations with provenance-aware readiness checks; greenhouse cold alerts reject stale/future readings and display sensor age. Companion links and advisory cautions are now available in offline plant guides. Crop-family recognition now covers all 30 bundled crop guides and common aliases; companion relationships are being surfaced as a structured offline guide. The V1 baseline includes expanded offline crop knowledge, completed-task history and recurring care-calendar tasks. Stock consumption valuation is presented separately from cash expenses to prevent double-counting. Cold alerts use recorded greenhouse readings only; they are not weather forecasts. A feature is marked implemented only when its core workflow exists; partial means meaningful related functionality exists but the full proposal is not complete.

| ID | Proposed Feature | What it will do? | Implementation Status |
|---|---|---|---|
| DM-101 | Multiple gardens | Manage multiple dachas and gardens independently. | Implemented |
| DM-102 | Garden zones | Divide gardens into structured zones and sections. | Implemented |
| DM-103 | Visual garden planner | Arrange beds and plants on a visual 6×6 zone grid. | Partially implemented — grid planner exists; no drag-and-drop or drawn structures. |
| DM-104 | Plant positioning | Record plant position within a garden zone. | Implemented |
| DM-105 | Plant companions | Identify plants that grow well together. | Expanded — curated, symmetric offline companion relationships now connect crops across the 30-guide library; crop-specific guide notes remain visible. |
| DM-106 | Crop rotation planner | Track planting history and warn about repeated crop families. | Expanded — merged in PR #65; botanical-family recognition resolves canonical crop IDs plus common English/Russian aliases; three-year warnings are isolated by both garden and zone so matching zone IDs in separate gardens cannot cross-trigger. |
| DM-107 | Plant lifecycle tracking | Track sowing date, expected harvest date, current stage and dated lifecycle-stage history. | Expanded — dated stage history now records explicit previous-to-next transitions while retaining compatibility with legacy single-stage journal entries; all six lifecycle stages now surface bilingual, stage-specific care prompts in Smart Recommendations; phenology remains manually confirmed. |
| DM-108 | Plant photographs | Maintain photographic histories of plants. | Implemented — app-private offline photo storage and plant-card display. |
| DM-109 | Plant encyclopedia | Provide a searchable database of garden plants. | Expanded — 30+ curated crops with localized growing, companion, soil, light, watering and planting guidance; common English/Russian crop aliases resolve in guide lookup and full-text search. |
| DM-110 | Growing instructions | Provide soil, sunlight, temperature and watering requirements. | Expanded — localized crop-specific growing and feeding guides across the expanded offline library; six lifecycle stages now surface actionable stage-specific care notes. |
| DM-111 | Planting calendar | Recommend planting periods according to region and season. | Expanded — date-aware offline planner now surfaces the next indoor-sowing and outdoor-planting date ranges in localized crop guides for all four Russian macro-regions; frost and microclimate remain user-led. |
| DM-112 | Seed management | Record seed varieties, suppliers and expiry dates. | Implemented |
| DM-113 | Germination tracker | Monitor seed germination and success rates. | Implemented |
| DM-114 | Fertilizer recommendations | Recommend appropriate fertilizers and application schedules. | Expanded — bilingual crop-specific feeding guidance now covers all 30 bundled crop guides; conservative timing and caution notes avoid unsupported dosing, and no soil-test-driven rates are invented. |
| DM-115 | Companion planting guide | Identify beneficial and incompatible plant combinations. | Expanded — structured offline companion links and crop-specific cautions are shown in plant guide cards; cautions are advisory, not absolute compatibility claims. |
| DM-116 | Plant health journal | Record symptoms, severity, treatments and follow-up dates. | Implemented — structured observations capture severity, symptoms, action taken and optional dated local follow-up reminders in the existing care journal. |
| DM-117 | Intelligent care calendar | Consolidate watering and other gardening activities into a calendar. | Expanded — 30-day agenda now expands recurring household tasks (7–365-day intervals); completing a recurring task preserves its history and creates the next independent occurrence. Watering, harvest, care reminders and irrigation remain integrated; full-season auto-generation remains future work. |
| DM-118 | Fertilizing reminders | Schedule fertilizer applications and reminders. | Implemented — one-time or recurring fertilizing reminders with local Android notifications and reboot/time-change rescheduling. |
| DM-119 | Pruning reminders | Schedule seasonal pruning activities. | Implemented — one-time or recurring pruning reminders with local Android notifications and reboot/time-change rescheduling. |
| DM-120 | Pest management | Identify common pests and record infestations, treatments and follow-ups. | Implemented — expanded offline pest guide plus structured pest observations, severity, action history and optional local follow-up reminders. |
| DM-121 | Disease management | Identify common diseases and record symptoms, treatments and follow-ups. | Implemented — expanded offline disease guide plus structured disease observations, severity, action history and optional local follow-up reminders. |
| DM-122 | Frost protection alerts | Surface cold-stress risks for sensitive plants. | Expanded — linked greenhouse readings are garden/zone scoped, stale or future-dated readings are excluded, and alerts display sensor age with localized actions; no outdoor forecast is claimed. |
| DM-123 | Seasonal maintenance | Track spring, summer, autumn and winter gardening activities. | Implemented — persistent garden-specific seasonal checklist. |
| DM-124 | Task completion history | Maintain a detailed record of completed gardening tasks. | Expanded — garden-scoped completed-task history sorted newest-first, with completion date, category and assignee; legacy records without dates remain visible. |
| DM-125 | Harvest tracker | Record harvested produce and quantities. | Implemented |
| DM-126 | Yield analytics | Calculate production by crop, bed and season. | Expanded — crop, zone, bed, monthly, seasonal and five-year comparisons; per-tracked-plant yield now groups explicit plant-linked harvest records only within the selected garden and keeps units separate. Advanced cost allocation remains future work. |
| DM-127 | Harvest calendar | Estimate and track harvesting periods. | Expanded — user-entered expected dates take priority; offline maturity references support canonical English/Russian crop aliases, garden-scoped estimates are grouped by month, and estimate provenance is shown. |
| DM-128 | Produce inventory | Track stored vegetables, fruits and herbs. | Implemented — harvested, remaining and used quantities summarised by crop and unit. |
| DM-129 | Preservation journal | Record freezing, drying, pickling and preserving activities. | Partially implemented — storage method and method-level summaries; dated preservation batches remain future work. |
| DM-130 | Production comparison | Compare yields across different seasons. | Expanded — five-year same-season trends by crop and unit, alongside adjacent-year crop/bed comparisons; custom user-selected date ranges remain future work. |
| DM-131 | Greenhouse management | Manage greenhouse structures, plants and growing conditions. | Implemented — garden-scoped structures, covering/area/ventilation/heating details, optional greenhouse-zone links, dated temperature/humidity readings and frost/high-humidity flags. |
| DM-132 | Irrigation management | Manage irrigation zones, watering equipment and systems. | Implemented — garden-scoped systems linked to zones and water sources, configurable methods/schedules, dated run logs, estimated water use and linked reserve deductions; search, export and schema-5 backup included. |
| DM-133 | Tool inventory | Track gardening tools and equipment. | Partially implemented — household asset inventory with direct equipment-maintenance task scheduling. |
| DM-134 | Equipment maintenance | Schedule repairs and maintenance. | Partially implemented — asset-linked service tasks, due dates, overdue indicators and seasonal service checks; recurring schedules remain future work. |
| DM-135 | Garden infrastructure | Track fences, sheds, paths and other structures. | Partially implemented — dacha property register supports structures and condition notes. |
| DM-136 | Soil management | Maintain soil composition, pH and amendment records. | Partially implemented — zone-linked pH, texture, organic matter and amendment notes. |
| DM-137 | Garden expenditure tracker | Record gardening expenses and purchases. | Implemented |
| DM-138 | Budget planner | Set seasonal and annual gardening budgets. | Implemented — annual per-garden budget and year-to-date spend. |
| DM-139 | Purchase inventory | Track seeds, fertilizers and gardening supplies. | Partially implemented — purchase/opening-balance/consumption/adjustment ledger; explicit stock consumption reduces available quantity, records date/crop/notes and preserves signed adjustment history; recent movements are shown in the finance screen and included in export. No purchase-order workflow or automatic reorder. PR #40 CI #126 passed. |
| DM-140 | Cost versus yield | Calculate approximate production costs and returns. | Partially implemented — retains cash-expense-based crop cost per harvest unit and adds separate crop-attributed inventory-consumption valuation at purchase unit cost, grouped by currency; consumption valuation is not added again to cash expenses. No revenue/profit calculation or shared-cost allocation. PR #40 CI #126 passed. |
| DM-141 | Water consumption tracker | Record and analyse utility-meter consumption between dated readings. | In review — implementation on PR #42 calculates cumulative and latest-period consumption by meter type/unit, excludes decreasing/reset intervals and flags excluded resets; raw readings remain exportable and included in existing backup. CI validation pending. |
| DM-142 | Resource usage analytics | Analyse seed, fertilizer, utility and other resource consumption. | Partially implemented — includes auditable stock movement history and crop-attributed consumed-stock valuation, monthly irrigation-water totals, seed sowing/germination, fertilizer spend by currency and dated utility-meter consumption analytics. |
| DM-143 | Dacha property register | Maintain records of dacha property and structures. | Implemented |
| DM-144 | Household maintenance | Schedule household maintenance. | Partially implemented — categorised property/equipment tasks, due-window summaries and completion history. |
| DM-145 | Seasonal property checklist | Prepare and close the property seasonally. | Partially implemented — expanded safety, machinery and seasonal property checks. |
| DM-146 | Electricity and utilities log | Record utility meter readings and consumption. | Implemented — electricity, water, gas and other manual meter readings. |
| DM-147 | Water supply management | Track wells, tanks and water storage. | Implemented — garden-scoped wells, tanks, rainwater, mains and pond sources; capacity/current-level tracking, low-reserve status, validation, local persistence, export and backup compatibility. |
| DM-148 | Household inventory | Record household possessions and equipment. | Implemented |
| DM-149 | Dacha activity journal | Maintain a diary of visits, activities and observations. | Implemented |
| DM-150 | Family task management | Assign gardening and household tasks to family members. | Implemented — named assignees; no account-based multi-user sync. |
| DM-151 | Garden analytics dashboard | Visualise plant health, activities, tasks and production. | Implemented — consolidated snapshot includes garden counts, task completion rate, irrigation, harvest by crop/year and currency-safe expense, revenue and net-position summaries. |
| DM-152 | Seasonal reports | Generate seasonal garden performance reports. | Implemented — shareable reports include season-filtered harvest, expenses and care entries plus task overview. |
| DM-153 | Smart recommendations | Provide contextual gardening recommendations. | Offline rules now surface garden-scoped overdue/upcoming watering, explicit-date or maturity-reference harvest readiness (including overdue checks and estimate provenance), six-stage lifecycle care prompts, stage-aware crop feeding guidance and due care reminders; deterministic, prioritised and bilingual. Weather forecasting, soil-test inference and broader predictive models remain out of scope. |
| DM-154 | Offline plant knowledgebase | Access comprehensive gardening reference information offline. | Expanded bilingual offline library: 30+ crop guides, crop-specific feeding notes, and 16+ pest/disease entries; full-text search covers growing, soil, companion, feeding, symptom, prevention and response guidance. Further specialist crops and region-specific depth remain future work. |
| DM-155 | Data export | Export garden records and reports. | Implemented — share-sheet export covers selected-garden plants, zones, care journal, seeds, soil, harvest, water supplies, greenhouse structures/climate logs, property, inventory, utilities, visits, tasks, expenses and crop rotation; irrigation systems/run logs are included. |
| DM-156 | Backup and restore | Allow users to create, export and restore backups. | Implemented — main supports all 20 persistent preference stores and plant photos with schema 5 backward compatibility; schema 1–4 restore support is retained. |
| DM-157 | Home-screen widgets | Display upcoming watering and gardening tasks. | Implemented — resizable offline garden overview widget shows selected-garden watering due count, today's care reminders and next watering; refreshes on app resume and relevant record changes, with a 30-minute host refresh fallback. |
| DM-158 | Advanced notifications | Customise reminders and notification categories. | Implemented — independent in-app toggles for watering, fertilising, pruning, pest checks, harvest checks and custom care; disabled categories cancel pending alarms and existing installs retain enabled defaults. Android channels remain available for OS-level controls. |
| DM-159 | Search and filtering | Search and filter plants, activities and inventory. | Implemented — one local search spans 20 record categories in the selected garden, including purchase stock, with case-insensitive matching and a 50-result cap. |
| DM-160 | Multiple profiles | Support household members with individual profiles. | Not implemented — named task assignees exist, but no separate user profiles. |

## Engineering controls

- Keep all ongoing work under the V1 release identity until the user confirms RuStore upload.
- Preserve package ID `com.dachamate.app`.
- Preserve existing local data and add backward-compatible defaults for new fields.
- Keep core functionality offline-first and free of paid APIs/services.
- Russian remains the default locale; English (India) remains supported.
- Every merged feature batch must pass the full GitHub Actions workflow, including unit tests, debug/release APK assembly, signing-certificate verification and artifact upload.
