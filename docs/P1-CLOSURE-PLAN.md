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
