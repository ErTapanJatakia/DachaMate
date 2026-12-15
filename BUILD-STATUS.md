# DachaMate V1 build and validation status

## Privacy and accessibility statements — merged to main (PR #122)

- Added Settings entry points for **How does DachaMate process your Data?** and **Accessibility Statement**.
- Both statements are available in English (India) and Russian and use scrollable native dialogs.
- Privacy disclosure is based on source review of local SharedPreferences stores, private plant-photo files, manifest permissions, local reminders/widget, export, and JSON backup/restore behavior.
- Explicitly documents that user-created JSON backups are not encrypted by DachaMate and that externally saved exports/backups must be deleted separately.
- WCAG 2.2 Level AA is an evaluation benchmark only; no conformance or certification claim is made pending full manual/assistive-technology assessment.
- Added `docs/ACCESSIBILITY-AUDIT.md` with manual test scope, evidence requirements and AA exit criteria.
- No application ID, version, storage schema, signing identity, permissions, network capability or dependency changes.
- PR #122 merged as `e03a85aa9b68a22afc8a667b5f6af96d10d0d542`. Main Build Android APK #376 is running; signed release artifact is pending verification.



## Latest integrated engineering batch — property and equipment maintenance (PR in progress)

- Added direct equipment-maintenance task creation from household asset cards, prefilled with the selected asset details.
- Added overdue and next-seven-day task summaries, plus visible overdue status on task cards.
- Expanded seasonal property checks for safety equipment, machinery servicing and winter security.
- Added unit tests for due-date windows, overdue tasks and completed-task exclusion.
- Existing task storage is reused; no new permissions, dependencies, cloud services or backup schema changes.
- Harvest inventory and preservation analytics from PR #44 are merged and validated by CI #137.
- V1 package and version remain unchanged.

## Repository and release candidate

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Latest main commit at baseline: `5b6396d4e4795809dd1014d2125bfcf990477a3f`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0` (V1; do not advance until the user confirms RuStore upload)
- Supported locales: Russian (`ru-RU`, default) and English (India) (`en-IN`)
- Product model: offline-first; no network permission, paid APIs or paid runtime services.
- Existing physical acceptance for the pre-widget app baseline is user-confirmed complete. The launcher widget and new stock ledger have automated build/unit-test coverage; stock ledger UI has not received separate physical-device acceptance.

## Latest verified GitHub Actions builds

- [PR #40 validation — Build Android APK #126](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48288693564) — successful unit tests, debug/release APK assembly, release-certificate verification, APK output verification and artifact upload.
- [Main — Build Android APK #127](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48289146808) — successful post-merge validation on commit `e0dbaa5d5264f9f7c97fcf141d014aca40cd1b92`, including tests, debug/release assembly, release-certificate verification and artifact upload.
- PR artifact: `DachaMate-Android-126`, 27,179,111 bytes; digest `sha256:7e8e19d0dcafa415b6cc03f47e556ff0ec1b3220eaf3665f26a49a8d3b32920f`.
- Main artifact: `DachaMate-Android-127`, 27,179,113 bytes.
- Main artifact archive digest: `sha256:d97ab041626012cc9c6de07513ea5896da094f46a1d84f8a2f26e04cfd374011`.
- Both artifacts expire 2026-12-16.
- CI #126 and #127 passed all steps, including release-certificate matching, artifact upload and temporary signing-key cleanup.

## V1 feature additions

PR #38:
- Resizable offline home-screen widget for selected-garden watering and care status.
- Six independently configurable notification categories, persisted in the existing settings store.

PR #40:
- Auditable stock ledger for purchases, legacy opening balances, consumption and manual signed adjustments.
- Explicit stock consumption validates available quantity, reduces stock and records date, crop attribution and notes.
- Recent stock movement history appears in the finance screen and is included in garden export.
- Crop-level consumed-stock valuation is calculated at purchase unit cost and grouped by currency.
- Consumption valuation is kept separate from acquisition cash expenses to prevent double-counting.

## Storage and compatibility

- Movement history uses the existing `dachamate_finance` SharedPreferences store, already included in backup schema 5.
- No new preference store, schema bump or migration is required.
- Existing purchases receive a one-time opening-balance entry based on their current saved remaining stock; no historical consumption dates are invented.
- New purchases receive a purchase movement entry.
- Package remains `com.dachamate.app`; version remains `1.0.0`.
- No new runtime dependencies, network permissions, paid APIs, servers or paid infrastructure.

## Signing and build configuration

- The release workflow uses configured GitHub Actions signing secrets and a temporary keystore file on the runner.
- CI verifies the APK signature and matches the release signer certificate against the configured keystore certificate.
- Signing identity details are maintained in [docs/SIGNING.md](docs/SIGNING.md). Never commit signing material.

## Current engineering batch — PR #42

- Utility-meter consumption analytics derive usage between dated readings by meter type and unit, including total usage, latest-period usage and elapsed days.
- Same-day duplicate readings are collapsed to the highest reading; meter decreases/resets are excluded rather than reported as negative consumption and are counted for visibility.
- The utilities screen displays the analytics alongside the existing raw reading history.
- Existing utility-reading storage, backup schema and export format are unchanged.
- Automated unit tests cover increasing readings, resets, same-day duplicates, independent units and insufficient history.

## RuStore preparation

- Russian and English (India) listing copy is drafted in [docs/store/RUSTORE-LISTING-DRAFT.md](docs/store/RUSTORE-LISTING-DRAFT.md).
- Launcher logo is integrated into the Android app.
- Remaining store work:
  1. Capture at least three genuine phone screenshots from the final candidate.
  2. Confirm developer contact, category, age rating and required declarations in RuStore Console.
  3. Complete and verify the GitVerse mirror.
  4. Perform the final signed APK/version/metadata review and submit for RuStore moderation.

## Release controls

- Keep the V1 version designation at `1.0.0` until the user explicitly confirms upload to RuStore.
- Keep the permanent package ID `com.dachamate.app`.
- Preserve offline-first operation and existing user records.
- Do not merge future feature PRs until the complete GitHub Actions workflow passes.
- Do not regenerate or replace the dedicated signing identity.


## Current engineering batch — plant protection journal (PR pending)

- Added structured pest/disease observation capture: plant, issue category, severity, symptoms, action taken and optional follow-up date.
- Observations persist in the existing bounded offline care journal; existing records and backup schema are unchanged.
- Future follow-up dates create local PEST_CHECK reminders through the existing scheduler and notification preferences.
- Expanded the bundled bilingual protection knowledgebase with whiteflies, cutworms, bacterial leaf spot and root rot.
- Surfaced greenhouse-derived cold-stress alerts in Plant Protection and clearly labelled their sensor source; no outdoor forecast is implied.
- Added English (India) and Russian strings and expanded knowledgebase unit assertions.
- DM-116, DM-120 and DM-121 advanced to implemented; DM-122 remains partial because outdoor forecast data is not available offline.


## Current engineering batch — harvest inventory and preservation analytics (PR pending)

- Added remaining-produce analytics grouped by crop and unit, with harvested, remaining and derived used quantities kept distinct.
- Added preservation-method summaries grouped by method and unit; unlike units are never combined.
- Integrated both summaries into the selected garden's harvest screen with English (India) and Russian strings.
- Added unit tests for remaining-stock arithmetic, multiple records and unit-safe preservation aggregation.
- No new data fields, preference stores, backup schema changes, permissions, dependencies or network services.
- Package remains `com.dachamate.app`; version remains `1.0.0` (V1).


## WCAG 2.2 AA accessibility engineering (PR #124)

- Assessment status: **in progress**; no completed Level AA declaration is made at this stage.
- Non-blocking Android Lint, palette contrast unit tests, Compose test compilation and emulator runtime workflows are configured separately from the APK delivery path.
- Implemented selected-palette contrast regression coverage, navigation semantics and target-size checks, a Button role and 24dp width/48dp height target test for occupied Garden Planner cells, with content-driven cell height for text scaling, grouped label/Checkbox semantics for notification and task controls, selected-state semantics for care-reminder type options, and a bilingual dynamic accessibility description for the home-screen widget, plus an interactive-control accessible-name scan across all six main tabs.
- Corrected the soil-review warning text colour after identifying a 3.64:1 contrast ratio against white.
- Latest verified build: APK Build #442 passed unit tests, signed release certificate verification and APK output checks.
- Advisory #69 passed Android Lint, expanded palette contrast unit tests and Compose instrumentation-test compilation. The expanded emulator run (interactive names, target sizes, Garden Planner, notification toggle and 200% text scale) is queued.
- Remaining assessment includes TalkBack, keyboard/switch access, focus order/visibility, text/display scaling, screen-wide contrast, forms/errors, dialogs, widgets and criterion-by-criterion WCAG 2.2 A/AA disposition.
- The gold WCAG visual mark is reserved for the completed evidence-supported declaration.
- Added a persistent Settings text-size slider (50%–200%, 5% increments, default 100%) with immediate app-wide Compose text scaling, local preference persistence, accessible naming, bilingual labels and a reset-to-default action; instrumentation now checks the slider range and reset.
- PR #124 remains open and unmerged.


## Current engineering batch — household tool inventory (PR #124)

- Household asset records now support editing existing entries without changing their stable IDs.
- Added garden-scoped deletion with a confirmation prompt; maintenance tasks already created for an asset are retained.
- Added shared inventory rules for insert/update/remove, including normalized garden identifiers and bounded fields.
- Added unit coverage for stable-ID updates, new inserts, normalization, and deletion isolation between gardens.
- Existing local preference storage is retained; no permission, network, cloud, dependency or backup-schema changes.
- DM-133 advanced from 60% to 75%; automated build and advisory verification are pending.


## Multi-feature engineering batch — preservation journal and soil profiles (PR #124)

- DM-129: preservation batches now support editing and confirmed deletion. Updates preserve stable IDs; deletion is garden-scoped. Added rule tests for update isolation and deletion scope. Existing harvest linkage fields are preserved when editing, but new harvest selection and stock integration remain future work.
- DM-136: soil profiles now support editing and confirmed deletion. Updates preserve stable IDs; deletion is garden-scoped and removes associated soil-amendment history to avoid orphaned records. Added rule tests for update isolation and deletion scope.
- Existing SharedPreferences stores and JSON record shapes are retained; no new dependencies, network permissions, cloud services or backup schema changes.
- DM-129 advanced to 90%; DM-136 advanced to 90%. Build, unit tests and non-blocking accessibility checks are pending for this commit.
- Physical-device acceptance remains deferred to the final acceptance phase.
