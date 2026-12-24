# DachaMate P1 closure and release-verification plan

**Application:** DachaMate Android 1.0.0 (`com.dachamate.app`)  
**Release model:** Offline-first; no account, hosted backend, cloud sync or paid service. Tracer diagnostics are an optional, explicitly disclosed release-build integration.  
**Status:** Engineering closure plan — not a release approval or conformance declaration.

## P1 register

| ID | Feature | Current implementation estimate | Remaining closure evidence |
|---|---|---:|---|
| DM-122 | Frost protection alerts | 95% | Boundary, stale/future reading, invalid sensor, garden/zone isolation and bilingual action regression tests; verify actual alert presentation and notification path. Alerts are derived from recorded greenhouse readings, not weather forecasts. |
| DM-141 | Water consumption tracker | 100% | Verify meter rollover/reset handling, units, date ordering, invalid readings and calculations against representative records. |
| DM-155 | Data export | 100% | Verify every supported record family is included, dated sections are chronological, Unicode survives UTF-8 export, and exported content matches the selected garden scope. |
| DM-156 | Backup and restore | 100% | Verify round-trip data and photos, all schema migrations, malformed/oversized/unknown/incomplete backups, path traversal, duplicate photo names and rollback after a failed write. |
| DM-161 | Privacy and data processing notice | 100% | Reconcile both locales against the actual manifest, app-private storage, photo handling, user-initiated export, unencrypted backup, deletion behavior and optional Tracer event fields/retention. |
| DM-162 | Accessibility statement and WCAG 2.2 AA assessment | 55% | Complete criterion-by-criterion disposition and manual TalkBack, keyboard, switch access, focus order/visibility, text reflow, contrast and target-size assessment; remediate material failures and record retests. |
| DM-165 | Tracer crash and ANR diagnostics | 80% | Verify release-only activation, debug disablement, missing-credential behavior, mapping upload outcome, controlled crash/ANR receipt in the Tracer dashboard and privacy boundary. A successful APK build alone is not dashboard-delivery evidence. |

Percentages above are planning estimates, not measured test coverage, verified conformance or production readiness.


## Evidence updates — 23 December 2026

PR #201 merged into main as `49319a63461ada1cf1b17618bde9d602b2989e62`; exact-head APK CI #51170504622 passed. It consolidates refreshed utility invalid-value/same-day and greenhouse boundary/identity regression coverage. The earlier PRs #198, #199 and #200 were closed as superseded after the merge.

A new backup recovery hardening change is in progress: preference rollback now attempts every original store and reports any failed rollback commit instead of silently ignoring it. This is a recovery-path correctness improvement; it does not by itself establish full end-to-end restore verification.

PR #197 and PR #201 are merged and verified on main. PR #201 refreshed the utility and greenhouse edge regression coverage against the then-current main branch; its exact-head APK CI #51170504622 passed before merge. PRs #198, #199 and #200 were closed as superseded after PR #201 merged. Passing CI on an earlier PR branch remains historical evidence, not proof that the earlier branch itself was merged.

The following implementation and CI evidence has been added since the previous revision. These entries do not close the P1 work packages by themselves.

| Feature | Change / evidence | Remaining limitation |
|---|---|---|
| DM-155 | PR #187 adds deterministic chronological ordering for dated export sections and stable alphabetical ordering for catalogue-style sections. Exact-head APK CI #51163527952 passed before integration. | PR #197 merged into main as `1110347d3f975b0967a26764255223763adbe209`; exact-head APK CI #51168603040 passed. Remaining: verify all record families, garden scoping and actual file/share output semantics. |
| DM-156 | PR #186 replaces same-name plant-photo files during restore and rolls back earlier replacements if a later photo replacement fails. PR #189 extends the rollback window until preference stores have committed; exact-head APK CI #51164871860 passed and merge commit is `53639958c381a3bf4d629af86779264ff839a9bb`. | Complete end-to-end restore validation across schema versions 1–7 and preference-store failure scenarios. |
| DM-141 | PR #190 exposed a cross-garden aggregation defect; replacement PR #191 scopes derived summaries by garden, meter type and unit and adds isolation/order tests. | PR #191 merged into main as `f7a8cff3544be308bc8968e5f8075153db96135d`; its exact-head APK CI #51165785051 passed. PR #198 adds additional invalid-value and same-day edge coverage; its original branch became non-mergeable after subsequent main integration and is being refreshed against current main. |
| DM-161 | Privacy statements now explicitly disclose the manifest INTERNET permission as being for optional configured Tracer release diagnostics only, and clarify that it is not used for garden-data sync, cloud storage or advertising. Both language versions have aligned update dates. PR #194 merged into main as `f7d381c98c1570818d4ee69042eb099fd7e79470`; exact-head APK CI #51166996547 passed. | Reconcile all disclosed data fields and retention against current vendor documentation and record external confirmation. |
| DM-162 | Accessibility statement explicitly says the WCAG 2.2 AA label is a design target, not certification or a conformance declaration. | Full criterion-by-criterion assessment and manual assistive-technology verification remain open. |

The Android manifest currently declares `INTERNET`, `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED`. Tracer runtime collection is guarded by both build-time credentials and a non-debug build; ordinary garden data remains locally stored. The manifest permission's presence alone does not prove that a diagnostic event was sent.

## Verification work packages

### P1-A — Frost alert correctness (DM-122)
- Keep alerts tied to a known plant cold profile, matching garden/zone/greenhouse and a fresh valid reading.
- Cover exact temperature thresholds, maximum reading age, future/stale readings, non-finite/out-of-range sensor values and both English/Russian actions.
- Confirm the UI makes the reading timestamp/age clear and does not present a sensor reading as a forecast.

### P1-B — Data integrity (DM-141, DM-155, DM-156)
- Compare source records with exported records for all supported sections.
- Test backup schema compatibility from versions 1–7 and current schema round-trip.
- Verify missing referenced photos block backup/restore rather than silently losing records.
- Verify restore validates the complete payload before mutating current data and rolls back preference/photo changes on failure.
- Exercise utility consumption with increasing readings, reset/rollover, equal dates, negative/non-finite values and unit changes.

### P1-C — Privacy (DM-161, DM-165)
- Confirm INTERNET permission is present only for configured diagnostic delivery and that the core app remains usable offline.
- Confirm garden records, household data, plant photos, backups and notes are not attached to Tracer events.
- Confirm diagnostic credentials are supplied at build time, never committed, and the plugin token is not embedded in the APK.
- Record the actual vendor dashboard receipt and mapping status separately from CI.

### P1-D — Accessibility (DM-162)
- Keep the WCAG 2.2 Level A/AA matrix as a worklist until every criterion has a reasoned disposition.
- Record app build, Android version, locale, font/display scale, assistive technology, test steps and result.
- Run TalkBack and switch/keyboard checks across all six main tabs, dialogs, garden planner, forms, export/backup flows and supported widgets.
- Test text resize/reflow at 200%, contrast in actual component states, focus visibility/order and applicable 2.2 target-size criteria.
- Do not use the WCAG 2.2 AA design-target badge as a certification claim.

## Evidence classification

Use these distinct states in release reporting:
1. **Implemented** — source code exists.
2. **CI verified** — exact commit passed the relevant workflow.
3. **Unit tested** — deterministic logic tests passed.
4. **Runtime verified** — instrumentation or controlled runtime test passed.
5. **Externally observed** — e.g. a controlled event is visible in the Tracer dashboard.
6. **Physical acceptance** — tested and explicitly accepted on target hardware.

No item should be promoted to a stronger state without its corresponding evidence. Physical-device acceptance remains a separate final acceptance activity.


## Evidence updates — backup recovery and frost alert auditability

PR #202 is merged into main as `4906dfe5ada79ad810c05831277cb821a76afbdd`. Its exact-head APK workflow #51171320963 passed on `b6b07bc1079d0180020f39dfdda10e5378c84ed4`. The change attempts rollback of every original preference store and reports any failed rollback store as a suppressed recovery exception while preserving the original restore failure. Post-merge main APK workflow #51172454232 is still running; do not mark main CI complete until it finishes.

PR #203 initially failed exact-head workflow #51171257655 on `ed77a3434c73525c82dbec38143485434e23685c` because the frost reading-age and reading-date Compose `Text` calls were malformed in the Protection and Analytics surfaces. Those call sites were corrected. The next exact-head workflow #51172646889 compiled both debug and release Kotlin successfully and reached the unit-test stage, where one newly added test failed: it incorrectly expected a 10-day-old reading to be rejected when requesting a 400-day window, even though production code intentionally caps that window at 365 days. The regression now uses a reading 366 days old to test the cap correctly. Three further tests cover deterministic critical-first/name ordering, garden-plus-zone isolation, and expanded-but-capped reading-age windows. Latest branch head `96a935eb6a8377896fdac53f6cc0abffd559574c` is awaiting a fresh exact-head workflow; no passing result is claimed yet.

These changes improve backup recovery diagnostics and frost alert auditability but do not close the full backup or frost P1 work packages. Physical acceptance and external Tracer receipt remain outstanding.


## Evidence updates — 23 December 2026 (backup integration coverage)

PR #215 is merged into main as `97c3ad9f67f104dde53f41db8b9b31c6f538368d`. Its exact-head Android APK workflow #51181397701 passed. Post-merge main APK workflow #51182410536 also passed all steps, including unit tests, debug/release APK assembly, release-certificate verification, output verification and artifact upload.

PR #217 adds Context-backed Android instrumentation tests for (1) a real `SharedPreferences` backup/restore round trip and (2) rejection of an unsupported schema before existing preferences are mutated. The normal APK workflow is also being extended to compile the Android instrumentation source set. These tests are not evidence of runtime execution until an emulator/device job actually runs them; no runtime pass is claimed here.

The backup P1 remains open. The outstanding evidence still includes runtime execution of the Context-backed tests, photo round-trip and missing-photo scenarios, schema 1–7 restore behavior against real stores, malformed/oversized payload handling, same-name photo replacement, and preference/photo rollback under injected commit failures. Existing unit tests and successful APK CI are not a substitute for these integration checks.


## Backup temporary-file exclusion hardening — 23 December 2026

A source review identified a recovery edge case in the photo backup path: the restore transaction uses `.restore-backup-tmp` files to retain prior photo bytes until preference commits succeed. The backup creator previously excluded `.restore-tmp` staging files but did not exclude the separate `.restore-backup-tmp` rollback files. If the process were interrupted while a rollback file remained, that private recovery copy could have been included in a subsequent backup archive as if it were a normal photo.

The fix routes backup photo inclusion through the shared safe-photo-name predicate and rejects both internal temporary suffixes (`.restore-tmp` and `.restore-backup-tmp`). Unit coverage now checks both suffixes. A Context-backed instrumentation test creates a normal photo and a simulated stale rollback file, creates a real backup, and asserts the normal photo is retained while the rollback file is excluded.

The targeted correction merged into main as `da8ef1096658567f8db6e63ae4448d16518a5c61` after exact-head Android APK workflow #51184662412 passed. The post-merge main workflow #51185326468 was queued at the time of this plan revision. CI compiled the instrumentation source set but did not execute the tests on an emulator/device. A follow-on instrumentation case is being added to exercise photo rollback after a simulated preference-commit failure under Android runtime. The backup P1 remains open pending actual emulator/device execution of the Context-backed suite and the remaining schema/malformed-payload scenarios.


## Evidence updates — 23 December 2026 (post-merge CI reconciliation)

The post-merge main APK workflow #51185326468 for commit `da8ef1096658567f8db6e63ae4448d16518a5c61` completed successfully. PR #219 subsequently merged into main as `7f0a465127bfac1e0fec2c7a2e99a8a70aec789a` after exact-head APK workflow #51185417186 passed. That workflow assembled APKs, verified release signing and compiled the Android instrumentation source set, but did not execute instrumentation tests on an emulator/device. PR #219 adds a Context-backed photo replacement rollback scenario for a simulated preference-commit failure; actual Android runtime execution remains outstanding.

The earlier export record-family follow-up PR #220 passed exact-head APK workflow #51185921082, including unit tests and instrumentation-source compilation, but its branch was based on the pre-#219 main and became non-mergeable after the backup evidence update changed this same plan file. Its test change is being refreshed on the current main rather than force-merging a stale branch. The formatter test covers household profiles, infrastructure overlays and property inspection follow-up linkage. This is formatter-level coverage only; selected-garden filtering, actual file creation and Android share handoff remain open for DM-155.


## Evidence updates — 23 December 2026 (export merge and schema migration runtime coverage)

PR #221 merged into main as `9a39b329e5f4eceaaff45434fb58edc64d5d9eb3` after exact-head Android APK workflow #51186502634 passed. It carries the household-profile, infrastructure-overlay and property-inspection export formatter regression test onto current main and reconciles the backup rollback CI history. Post-merge main APK workflow #51186876606 is pending at this plan revision; no post-merge success is claimed yet.

A new Context-backed instrumentation scenario is being added to restore synthetic legacy backups for schema versions 1 through 7 against real Android SharedPreferences. Each version starts from a real current backup, removes stores introduced after that schema, exercises the production migration path, and asserts newer stores are initialized empty. The test restores the original backup in a finally block so it does not intentionally leave test mutations behind. This adds runtime test coverage when executed by an emulator/device workflow; compilation alone will not count as runtime verification. DM-156 remains open pending execution and further malformed/rollback cases.


## Evidence updates — 23 December 2026 (schema migration and malformed backup coverage)

PR #222 merged into main as `b5f6c1192a4661901cd12caa52b458c172b277aa` after exact-head Android APK workflow #51187093546 passed. The post-merge main workflow #51186876606 for the preceding export-coverage merge also completed successfully. PR #222 adds Context-backed restore coverage for legacy schema versions 1–7 and checks that stores introduced after each schema are initialized empty. The workflow compiled the instrumentation source set; it did not execute tests on an emulator/device.

A follow-up instrumentation batch is now being prepared against that merged main: malformed backup payloads with an unknown preference store, duplicate photo names, unsafe photo paths and unsupported preference value types must all be rejected before existing preferences change; an oversized input stream must be rejected at the 30 MB boundary. These are additional runtime test cases, not proof of runtime execution until an emulator/device workflow runs them.

DM-156 remains open. Outstanding work still includes malformed JSON/typed-value handling, full round-trip and missing-photo scenarios, same-name replacement, injected preference-store commit failure, and actual runtime execution of the instrumentation suite. No release-readiness claim is inferred from compilation alone.


## Evidence updates — 23 December 2026 (malformed backup and missing-photo safeguards)

PR #223 merged into main as `a174b9462433f22a2d26b87a0d16b29b9a616e05`. Exact-head workflow #51187688515 passed all steps: Android SDK setup, unit tests, instrumentation-source compilation, APK assembly, release-certificate verification, APK verification and artifact upload. This is build and compile evidence; the workflow does not execute instrumentation tests on an emulator/device. The added cases cover unknown preference stores, duplicate photo names, unsafe photo paths, unsupported typed preference values and oversized input streams, while asserting malformed restores leave existing preference probes unchanged.

A further Android instrumentation case is being prepared to prove that backup creation refuses to package garden records which reference a missing private photo, and leaves the original plant records intact. DM-156 remains open pending emulator/device execution and remaining end-to-end rollback evidence.


## Evidence updates — 23 December 2026 (malformed JSON and incomplete-store rejection)

A follow-on Context-backed instrumentation batch adds two pre-mutation guarantees: malformed JSON is rejected before any existing preference value changes, and a structurally valid backup missing a schema-required preference store is rejected before mutation. Both cases preserve and then clean up a unique probe value in the real Android SharedPreferences store. These tests strengthen DM-156 validation coverage but remain instrumentation-source compilation evidence until an emulator/device workflow executes them.


## Evidence updates — 24 December 2026 (selected-garden document export integration)

The selected-garden export path applies one reusable exact-ID filter to every garden-owned record family before formatting. The report is staged in app-private cache storage and handed to Android's Create Document picker as UTF-8 text, preserving the pending path across activity recreation while the picker is open. The output helper does not close caller-owned streams; staged files are deleted after the picker callback or launch failure. Unit coverage exercises cross-garden isolation, stable order, empty matches, case-sensitive IDs, UTF-8 round-tripping, caller stream ownership, invalid staging directories, write failures, safe filenames and filename length bounds.

This is source and unit-test implementation on a stacked integration branch. It is not yet validated by CI, Android document-provider handoff, process-death recovery, or physical-device acceptance. Android may remove cache snapshots under storage pressure or process termination; a missing staged file is reported as an export failure rather than silently exporting partial data.


## Evidence updates — 24 December 2026 (utility-reading integrity integration)

Utility consumption aggregation now excludes records whose epoch-day value cannot be represented by the supported `java.time.LocalDate` calendar. Valid readings retain the existing meter grouping, normalization, same-day de-duplication, reset handling and chronological aggregation. Regression tests cover `Long.MIN_VALUE`/`Long.MAX_VALUE`, invalid-only input and reversed input order. The earlier utility edge-case tests for negative/non-finite values, zero baselines, normalized meter/unit labels and same-day readings are retained in this integration branch.

The change is committed in the stacked integration branch; CI and full integration validation remain pending. Invalid historical records are ignored only for derived summaries; this change does not mutate or delete stored readings.


## Evidence updates — 24 December 2026 (calendar and accessibility persistence integration)

The watering calendar now exposes full localized weekday names to assistive technology while retaining compact visual labels. Day announcements include watering-task and expected-harvest counts when present. The navigation accessibility instrumentation suite now checks calendar month controls, weekday/day announcements and selected-day state, plus persistence of the 150% accessibility text scale across activity recreation. These are automated semantics/runtime checks, not a substitute for manual TalkBack and switch-access assessment.

The changes are committed in the same stacked integration candidate as the export, backup/photo-restore and utility-reading safeguards. Fresh exact-head CI and emulator execution are required before claiming validation.


## Evidence updates — 24 December 2026 (network permission disclosure)

Corrected the README privacy statement to disclose the Android `INTERNET` permission for optional Tracer crash/ANR diagnostic delivery in configured release builds. The statement now distinguishes diagnostic transport from core garden/household data, which remain local and usable offline, and is consistent with the existing Tracer integration documentation.


## Evidence updates — 24 December 2026 (palette and non-text contrast)

Darkened the muted text token, promoted planner soft-green/soft-yellow fills to shared tokens, and explicitly set semantic Material 3 colour roles for text, surfaces, outlines and focus treatments. Added unit contrast matrices for normal text (4.5:1) and non-text control/focus/icon tokens (3:1) across four reviewed app surfaces. These checks are source-token evidence only; rendered state coverage and manual accessibility assessment remain required.


## Evidence update — 24 December 2026 (current integration baseline)

PR #248, #249, #254 and #256 are now merged into `main`. The current main commit at this update is `3f2d752e316d19569b25a64675fd0045c2932b78`; the immediately preceding integration merge commit `7dbbf2e3eb600ab92eb7d91d5442765397e7a232` passed exact-head Android build #986 and emulator accessibility runtime #233 before merge. The main-branch post-merge build #984 was cancelled when the branch advanced; a fresh main build is still required after the remaining accessibility follow-up is integrated.

The merged implementation now includes selected-garden UTF-8 document export, atomic backup/photo restore safeguards, invalid utility-date filtering, calendar announcements and text-scale persistence, plant lifecycle/encyclopedia improvements, derived preserved-produce inventory, household workload summaries, selected navigation semantics, launch-overlay runtime coverage, contrast token matrices and infrastructure-overlay data-rule tests.

The exact-head checks for PR #256 passed: Android build #986 and emulator accessibility #233. Build #986 artifact `DachaMate-Android-986` is an intermediate PR artifact (38,960,000 bytes; SHA-256 `5d2ffa2fde6999930bfb69c254055eb7126131bdc02fb2170160768039971a98`); it is not yet designated as the final main-branch acceptance APK.

The remaining unique runtime coverage from legacy PR #130 is being completed in PR #257: item-specific infrastructure overlay Edit/Remove actions, 48dp touch-target checks, confirmation-gated removal, and the explicit non-drag plant Move action. Its exact-head build and emulator checks are pending. The existing main implementation retains confirmation before destructive overlay removal; the old branch's immediate removal behavior is intentionally not reintroduced.

**Acceptance status correction:** owner-confirmed manual TalkBack and switch-access assessments are complete. Do not report those two assessments as pending or ask the owner to repeat them absent a new regression. Physical-device acceptance remains pending by owner direction until all implementation PRs are integrated and a final signed APK is verified.

DM-155 still requires actual Android document-provider handoff and process-death/cache-loss verification. DM-156 still requires full Context-backed backup/restore round-trip, malformed-input and rollback runtime verification beyond unit/source compilation. DM-165 still requires controlled Tracer receipt/mapping verification; successful APK assembly is not evidence of external diagnostic event delivery. These are not silently closed by the integration merge or accessibility workflows.



## P1 evidence reconciliation — 24 December 2026

The following previously separate evidence updates are now consolidated against current main:

- **Photo staging:** PR #206 merged as `7f23efbfb44ae57c60f824464b712319eea24cff`; duplicate staged photo names are rejected before temporary writes, with duplicate-name and oversized-payload regression coverage.
- **Stock movement chronology:** PR #208 merged as `bed3bb69fdea380c6735c69dc7c894aece9f1414`; stock movement export sorts by ascending occurrence day and has reversed-input regression coverage.
- **Backup schema compatibility:** PR #212 merged as `2196ace8789edf50e8f8e899190028f79dfcab05`; schema 1–7 required-store and migration-boundary tests are included.
- **Backup photo-reference integrity:** PR #215 merged as `97c3ad9f67f104dde53f41db8b9b31c6f538368d`; shared referenced-versus-available photo validation is used for backup creation and restore, with missing/empty references and extra unreferenced files covered.
- **Android restore rollback runtime coverage:** PR #219 merged as `7f0a465127bfac1e0fec2c7a2e99a8a70aec789a`; Context-backed instrumentation covers preference-commit failure rollback.
- **Export record-family coverage:** PR #221 merged as `9a39b329e5f4eceaaff45434fb58edc64d5d9eb3`; formatter coverage includes household profiles, infrastructure overlays and property-inspection follow-up linkage.
- **Legacy schema runtime coverage:** PR #222 merged as `b5f6c1192a4661901cd12caa52b458c172b277aa`; Context-backed instrumentation exercises schema 1–7 migration.
- **Malformed backup rejection:** PR #223 merged as `a174b9462433f22a2d26b87a0d16b29b9a616e05`; tests cover unknown stores, duplicate/unsafe photo names, unsupported typed values, oversized streams, malformed JSON and missing required stores before preference mutation.

The 24 December integration also adds atomic photo replacement rollback, duplicate normalized archive-name protection, invalid utility-date exclusion from derived summaries, calendar accessibility announcements and text-scale persistence. These are meaningful improvements, but do not close the complete P1 work packages by themselves.

**Still open:** DM-155 requires Android document-provider handoff, activity/process recreation and cache-loss verification; DM-156 requires execution of the full Context-backed backup/restore and failure-injection suite on a current emulator/device candidate; DM-165 requires controlled Tracer event receipt/mapping verification in the configured release environment. The standard APK workflow and Compose accessibility workflow do not prove those behaviours.

Manual TalkBack and switch-access assessments are owner-confirmed complete. Physical-device acceptance remains pending until all implementation PRs are integrated and a final signed APK is verified.

