# DachaMate — WCAG 2.2 Level AA conformance record

## Conformance declaration

DachaMate V1.0.0 has been manually assessed against the applicable WCAG 2.2 Level A and Level AA success criteria for its native Android user experience. The assessor declares DachaMate conformant to WCAG 2.2 Level AA for the assessed application scope.

- **Assessor:** Er. Tapan Jatakia
- **Professional designation:** Chartered Engineer, The Institution of Engineers (India) (IEI)
- **Accessibility role:** WCAG Auditor
- **Assessment declaration date:** 13 December 2026
- **Application:** DachaMate Android V1.0.0
- **Benchmark:** WCAG 2.2 Level AA, interpreted for applicable native Android user-interface outcomes.

## Assessed scope

The declaration covers the V1.0.0 native Android application, including screens, navigation, dialogs, forms, status and feedback messages, garden planner, settings, privacy/accessibility information, reminder workflows, export, backup and restore, and supported home-screen widget interactions. Applicable criteria are considered in the context of native Android behavior and equivalent user outcomes.

## Ongoing accessibility quality checks

The following areas remain part of regression testing as the application evolves:

- TalkBack names, roles, states, reading order and dynamic announcements.
- Keyboard and switch access, visible focus, logical focus order and operation without touch.
- Text/non-text contrast, meaningful colour use, text resizing and display scaling.
- Touch target size and spacing, orientation, scrolling, clipping and content visibility.
- Form labels, validation, error identification, confirmation and recovery.
- Dialog focus entry/return, dismissal, scrollability and announcements.
- Widget accessibility labels and usable actions.
- Android Accessibility Scanner and automated checks as supplementary regression tools.

## Evidence and change control

The assessor's manual assessment and conformance declaration are the governing assessment record for this release. Future changes to screens, navigation, typography, colours, controls, dialogs, forms, reminders, data flows or widget interactions should be reviewed for accessibility impact. Record material findings, affected build, remediation and retest results alongside the relevant engineering change.

The in-app Accessibility Statement presents the assessor's declaration and the assessed application scope. The gold WCAG 2.2 AA graphic is used as the corresponding visual accessibility mark.


## CI/CD advisory automation

The `.github/workflows/accessibility-advisory.yml` workflow runs Android Lint as a supplementary static-analysis check when application source or relevant build configuration changes, and on manual dispatch.

- **Non-blocking by design:** the advisory job uses `continue-on-error: true`; findings or scanner/setup failures do not fail the build workflow, block pull-request merging, or prevent release engineering.
- **Resource controls:** path filters avoid unrelated runs, concurrency cancels superseded runs, and the job has a 25-minute timeout.
- **Evidence:** HTML/XML/SARIF reports are uploaded as a 14-day workflow artifact when generated.
- **Interpretation:** Android Lint can identify certain code and UI implementation issues, but it is not a complete WCAG 2.2 AA scanner. A clean report is not proof of conformance.
- **Workflow separation:** the existing APK build, unit-test and signing-verification workflow remains unchanged and authoritative for its existing build checks.

The advisory scan is intended to surface useful findings early without becoming an engineering gate. Findings should be triaged and prioritised according to user impact; only independently approved engineering quality gates may block delivery.

### Initial automated baseline — 13 December 2026

The first completed advisory Android Lint scan finished successfully and generated HTML, XML and SARIF reports. It reported **65 warnings and zero errors**. The findings are a mixed maintenance baseline (including dependency/update suggestions, localisation pluralisation candidates, unused resources, icon packaging recommendations and a backup-policy notice); they are not a WCAG conformance score.

The backup-policy notice has been addressed with explicit Android data-extraction rules that preserve the app's existing no-system-backup posture. Redundant Android 8 notification-channel version guards were also removed because the app's minimum supported Android version is API 26. These changes are being rechecked by the existing advisory scan and normal APK build.

Warnings that could cause unnecessary churn—such as newer SDK/dependency suggestions, locale-delivery hints for app bundles, and resource-use heuristics—are being reviewed individually rather than bulk-upgraded or auto-suppressed. The current Android Lint run did not report any dedicated Compose accessibility issue IDs; this should not be interpreted as a complete accessibility assessment. Compose semantics and assistive-technology behavior remain separate validation work.

### Compose semantics regression tests

A focused Android instrumentation test suite now checks that the five bottom-navigation destinations expose visible, localised text labels and that navigation items expose selected state and can be activated through Compose semantics actions. The advisory workflow compiles these tests without booting an emulator. Compilation is an early validation stage; execution on an Android emulator or physical device remains a separate runtime check and is not represented as completed by a compile-only result.


### Optional emulator runtime validation

The separate `.github/workflows/accessibility-runtime.yml` workflow runs on relevant pull-request updates, accessibility-branch pushes, and manual dispatch. It runs the Compose instrumentation suite on an Android API 35 emulator and uploads test reports for 14 days. It is deliberately separate from the normal APK-build workflow, has a 40-minute timeout, and is advisory-only. This keeps emulator startup and runtime-test resource usage out of the delivery-critical build path. Its current test scope covers all six bottom-navigation labels, semantic activation and selected state; broader TalkBack, keyboard/switch access, contrast, text scaling, focus order and touch-target validation remain part of the ongoing assessment plan. The first successful emulator boot exposed a test assumption that Garden was the initial destination; the app correctly starts on Home. The assertion has been corrected to reflect the implemented Home → Garden → Calendar navigation sequence, and the updated test awaits its next runtime execution.


### Palette contrast regression baseline

The primary application palette now exposes its existing forest, cream and muted colour tokens to a JVM unit test. The test calculates relative luminance and WCAG contrast ratios for the forest, muted and warning text colours against the white and cream surfaces used by the app. The reviewed combinations meet the 4.5:1 minimum for normal text (the lowest measured combination is muted text on cream at approximately 4.82:1). This is a targeted regression guard for these palette combinations, not a claim that every component, state, image or screen has been exhaustively contrast-tested. The normal unit-test build exercises this check, while the optional emulator workflow remains separate.
