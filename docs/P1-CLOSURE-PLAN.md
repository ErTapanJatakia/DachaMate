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


## Evidence updates — 23 December 2026 (latest main checkpoint)

PR #208, **Export stock movement history chronologically**, merged into main as `bed3bb69fdea380c6735c69dc7c894aece9f1414`. Its exact-head Android APK workflow #51178150485 passed before merge. The post-merge main Android APK workflow #51179258957 also passed on that commit. Stock movement rows now use ascending `occurredEpochDay` ordering, with a regression test using deliberately reversed input.

PR #212, **Expand backup schema compatibility regression coverage**, merged into main as `2196ace8789edf50e8f8e899190028f79dfcab05`. Its exact-head Android APK workflow #51179526735 passed, including unit tests, debug/release APK assembly, release-certificate verification and artifact upload. The test coverage checks that schemas 1–7 reject empty preference payloads as incomplete, preserve all predecessor stores, and include each documented schema-introduced store. This is schema-boundary unit evidence, not a full Android Context-backed restore test.

PR #215, **Strengthen backup photo-reference integrity coverage**, is open and awaiting exact-head CI. It extracts the referenced-versus-available photo check into a shared internal rule used by both backup creation and restore, and adds tests for missing references, empty references, and extra unreferenced files. Do not treat it as merged or validated until its exact head passes the Android workflow and merge readback is confirmed.

The latest verified main commit is `2196ace8789edf50e8f8e899190028f79dfcab05`. The successful post-merge build #51179258957 verifies the main commit produced debug and release APK outputs and that the configured release certificate matched. It does not establish physical-device acceptance, RuStore submission readiness, end-to-end backup round-trip behavior, or external Tracer event delivery.

### Current P1 evidence position

- **DM-155 — Export:** chronological stock movement export is now merged and CI-verified. Full record-family completeness, selected-garden scoping and actual file/share behavior remain separate verification tasks.
- **DM-156 — Backup/restore:** schema 1–7 boundary tests are merged and CI-verified; duplicate/oversized photo staging and preference rollback hardening are already present. Missing referenced-photo handling is under additional unit-test coverage in PR #215. Full Context-backed round-trip, malformed backup and rollback integration verification remains open.
- **DM-162 — Accessibility:** criterion-by-criterion assessment and manual TalkBack, switch-access, focus, reflow and target-size verification remain open. The automated workflow remains manual-dispatch and advisory-only.
- **DM-165 — Tracer:** a successful signed APK build is not proof of event receipt. Controlled release-event and mapping verification remain outstanding.

Keep all implementation percentages provisional. No P1 work package is closed solely because the standard Android APK workflow passes.
