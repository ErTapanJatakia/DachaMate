# DachaMate — WCAG 2.2 Level AA accessibility assessment

## Current status

**Assessment in progress.** DachaMate V1.0.0 is being evaluated against the applicable WCAG 2.2 Level A and Level AA success criteria, interpreted for equivalent native Android user-interface outcomes.

This record distinguishes implemented accessibility measures, automated regression evidence, manual verification still required, and criteria that may be not applicable to this native application. A conformance declaration will be published only after the applicable criteria have been assessed and evidence reviewed.

- **Application:** DachaMate Android V1.0.0
- **Package:** `com.dachamate.app`
- **Assessment benchmark:** WCAG 2.2 Level AA
- **Assessment owner:** Er. Tapan Jatakia, Chartered Engineer (IEI), WCAG Auditor
- **Assessment scope:** Android application screens, navigation, controls, dialogs, forms, status and feedback, settings, garden workflows, reminders, export, backup/restore and supported widget interactions.
- **Current source branch:** `feature/wcag-assessor-gold-badge`
- **Latest verified build:** GitHub Actions Build Android APK #413
- **Latest verified accessibility runs:** Runtime #20 and Advisory #32 (13 December 2026)

## Verified engineering evidence

| Area | Evidence | Result and limitation |
|---|---|---|
| Navigation labels | Compose instrumentation test checks all six visible localised bottom-navigation labels. | Implemented and runtime-tested. |
| Navigation state and activation | Compose instrumentation test checks Home initial selection and Home → Garden → Calendar semantic activation/selected state. | Implemented and runtime-tested. |
| Selected palette contrast | JVM regression test checks forest, muted and warning text against white and cream surfaces. | All six sampled combinations meet 4.5:1; lowest is approximately 4.82:1. This is not a whole-app contrast audit. |
| Android Lint | Advisory `:app:lintDebug` workflow. | Run #32 completed successfully and published reports. The initial baseline reported 65 warnings and zero errors; these are not a WCAG score. |
| Instrumentation test compilation | Advisory `:app:compileDebugAndroidTestKotlin`. | Run #32 completed successfully. |
| Emulator runtime | `:app:connectedDebugAndroidTest` on Android API 35 emulator. | Run #20 completed successfully. Current runtime scope is the two navigation-focused test methods. |
| Release build | Signed APK assembly and certificate/output verification. | Build #413 completed successfully. Build success is not accessibility conformance evidence. |

All accessibility workflows are advisory-only and remain separate from the normal APK build and release path. Accessibility automation must not become a development or release bottleneck.

## Assessment work remaining

The following work must be completed and evidenced before a Level AA declaration:

1. **Perceivable**
   - Verify text and non-text contrast across actual screens, components, states, icons and meaningful graphics.
   - Verify text resizing, display scaling, clipping, truncation, scrolling and supported orientations.
   - Verify colour is not the only means of conveying information.
   - Review images and other non-text content for appropriate alternatives.

2. **Operable**
   - Verify keyboard and switch-access operation, logical focus order, visible focus, focus visibility and absence of traps.
   - Measure interactive target dimensions and spacing, including relevant WCAG 2.2 target-size requirements and exceptions.
   - Verify dialogs, menus, navigation and controls can be operated without touch-only gestures.
   - Review motion, timing and other interaction constraints where applicable.

3. **Understandable**
   - Verify labels, instructions, input purposes, validation, error identification and recovery across forms.
   - Verify consistent navigation and predictable control behavior.
   - Verify language metadata and English (India)/Russian localisation, including accessible announcements.

4. **Robust**
   - Inspect TalkBack names, roles, states, reading order, grouping and dynamic announcements.
   - Verify accessibility semantics for custom controls, widgets and stateful components.
   - Check representative supported Android versions and assistive-technology behavior.

5. **Criterion mapping and evidence**
   - Map every WCAG 2.2 A and AA success criterion to pass, fail, not applicable (with rationale), or not yet tested.
   - Record device/emulator, Android version, app build, locale, font/display scale, assistive technology, steps, observed result, evidence and retest.
   - Remediate material barriers and rerun affected checks.

## Native Android assessment approach

WCAG is a web-content standard. For this native Android application, each criterion must be considered against the equivalent user outcome and applicable Android interaction model. Any criterion marked not applicable must include a reason; it must not be silently omitted. Automated checks are supplementary and do not replace manual assistive-technology and interaction testing.

## In-app statement and visual mark

The in-app Accessibility Statement currently describes the assessment as in progress. The gold WCAG 2.2 AA visual mark is reserved for the completed, evidence-supported conformance handover and will be displayed with the final declaration.

## CI/CD advisory automation

- `.github/workflows/accessibility-advisory.yml` runs Android Lint and compiles the Compose accessibility tests.
- `.github/workflows/accessibility-runtime.yml` runs the focused Compose instrumentation tests on an Android emulator.
- Both workflows use non-blocking execution and do not gate builds, pull requests, merges or releases.
- Reports are retained as workflow artifacts for 14 days.
- Path filters and workflow separation keep unrelated work and the standard APK build free of additional accessibility gates.

## Exit criteria for handover

Engineering will be ready for physical-device acceptance when:
- The applicable WCAG 2.2 A/AA criteria have a completed evidence-based disposition.
- Automated checks and focused emulator tests pass, with limitations clearly recorded.
- Source-level issues found during assessment are fixed and retested.
- The bilingual statement and assessment record accurately describe the verified scope.
- A concise physical acceptance checklist is prepared for TalkBack, font/display scaling, keyboard/switch access, touch targets, focus, contrast and critical user journeys.

Physical-device acceptance is a separate final validation stage. Its completion will be requested only after engineering sign-off.
