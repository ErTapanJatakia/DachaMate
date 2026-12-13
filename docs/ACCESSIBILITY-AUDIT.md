# DachaMate — WCAG 2.2 Level AA accessibility assessment

## Current status

**Assessment in progress.** DachaMate V1.0.0 is being evaluated against the applicable WCAG 2.2 Level A and Level AA success criteria, interpreted for equivalent native Android user-interface outcomes.

This record distinguishes implemented accessibility measures, automated regression evidence, manual verification still required, and criteria that may be not applicable to this native application. A conformance declaration will be published only after the applicable criteria have been assessed and evidence reviewed.

- **Application:** DachaMate Android V1.0.0
- **Package:** `com.dachamate.app`
- **Assessment benchmark:** WCAG 2.2 Level AA
- **Assessment owner:** Er. Tapan Jatakia, Chartered Engineer (IEI), WCAG Auditor
- **Assessment scope:** Android application screens, navigation, controls, dialogs, forms, status and feedback, garden workflows, reminders, export, backup/restore and supported widget interactions.
- **Assessment branch:** `feature/wcag-assessor-gold-badge`
- **Last verified signed APK:** Build #442; signed APK assembly, unit tests, certificate verification and output checks passed.

## Verified evidence and latest implementation

| Area | Evidence / implementation | Result and limitation |
|---|---|---|
| Navigation labels | Compose instrumentation test checks all six visible localised bottom-navigation labels. | Runtime-verified in Run #20. |
| Navigation state and activation | Test checks Home initial selection and Home → Garden → Calendar semantic activation/selected state. | Runtime-verified in Run #20. |
| Navigation target size | Added test checks all six navigation targets are at least 48dp in each dimension. | Added; latest emulator execution pending. |
| Increased text scale | Runtime workflow sets Android system font scale to 200% before Compose instrumentation checks, including all six navigation labels. | Test environment configured; latest emulator execution pending. |
| In-app text-size slider semantics | Compose instrumentation reads the exposed 50%–200% range and 100% initial value, invokes the semantic `SetProgress` action at 150%, verifies the exposed current value and visible percentage, then checks reset to 100%. | Test added in the current engineering batch; CI execution pending. This verifies the accessibility adjustment action and range, not full visual reflow at every scale. |
| Interactive accessible names | Added a Compose instrumentation scan for visible clickable controls across all six main tabs; it checks for visible text or a content description. | Test added; latest emulator execution pending. |
| Garden Planner cell | Occupied cells now expose a Button role; the plant name remains the visible accessible label. Added instrumentation coverage for click action, minimum 24dp width and 48dp height; cell height now grows with content to support text scaling. | Source change and test added; latest emulator execution pending. |
| Labelled checkbox controls | Notification preferences and task-completion controls group the visible text with a semantic Checkbox toggle action. Care-reminder type options expose selected state. | Source change and focused notification-preference semantics test added; latest runtime execution pending. |
| Main palette contrast | Regression test covers forest, muted, warning and error text combinations against white, cream and soft-green surfaces. | Unit tests passed in Advisory #69 and APK Build #442. |
| Enhancement component palette | Regression test now includes the separate soil-amendment/property-history forest and muted text tokens against white and cream surfaces. | Unit tests passed in Advisory #69 and APK Build #442. |
| Soil-review warning colour | Replaced the low-contrast amber text token (approximately 3.64:1 on white) with the darker warning token. | Source remediation included in passing unit tests. |
| Home-screen widget | Added a bilingual dynamic content description to the clickable widget root, including garden name and due-task counts. | Included in successful APK Build #442. |
| Android Lint | Advisory `:app:lintDebug` workflow. | Run #69 completed successfully and published reports. Initial baseline: 65 warnings and zero errors; not a WCAG score. |
| Release build | Signed APK assembly, unit tests and certificate/output verification. | Build #442 completed successfully for the current app source. |

## Assessment work remaining

1. **Perceivable**
   - Verify text and non-text contrast across actual screens, components, states, icons and meaningful graphics.
   - Verify text resizing, display scaling, clipping, truncation, scrolling and supported orientations.
   - Verify colour is not the only means of conveying information.
   - Review images and other non-text content for appropriate alternatives.

2. **Operable**
   - Verify keyboard and switch-access operation, logical focus order, visible focus, focus visibility and absence of traps.
   - Verify interactive target dimensions and spacing across controls, including relevant WCAG 2.2 target-size requirements and exceptions.
   - Verify dialogs, menus, navigation, garden planner and widgets can be operated without touch-only gestures.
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

The in-app Accessibility Statement describes the assessment as in progress. The gold WCAG 2.2 AA visual mark is reserved for the completed, evidence-supported conformance handover and will be displayed with the final declaration.

## In-app text scaling control

- Settings includes a labelled, keyboard/screen-reader adjustable text-size slider from 50% to 200% in 5% increments, defaulting to 100%.
- The selected scale is applied immediately across Compose text while preserving Android's system font-scale multiplier.
- The preference is stored locally on-device and survives app restarts; a reset action returns it to 100%.
- English (India) and Russian labels are provided. Emulator instrumentation checks the slider's 50%–200% range and reset action.
- The 200% runtime test remains complementary coverage; visual reflow, clipping and task completion still require review across the full app at representative scale settings.

## CI/CD advisory automation

- `.github/workflows/accessibility-advisory.yml` runs Android Lint, the palette contrast unit tests and Compose accessibility-test compilation.
- `.github/workflows/accessibility-runtime.yml` runs the focused Compose instrumentation tests on an Android emulator for relevant pull-request updates.
- Both workflows are advisory-only and do not gate builds, pull requests, merges or releases.
- Reports are retained as workflow artifacts for 14 days.
- Superseded runtime runs are cancelled to avoid unnecessary emulator queueing and CI usage.
- The normal APK build remains independent and includes the standard unit-test task.

## Exit criteria for handover

Engineering will be ready for physical-device acceptance when:
- The applicable WCAG 2.2 A/AA criteria have a completed evidence-based disposition.
- Automated checks and focused emulator tests pass, with limitations clearly recorded.
- Source-level issues found during assessment are fixed and retested.
- The bilingual statement and assessment record accurately describe the verified scope.
- A concise physical acceptance checklist is prepared for TalkBack, font/display scaling, keyboard/switch access, touch targets, focus, contrast and critical user journeys.

Physical-device acceptance is a separate final validation stage. Its completion will be requested only after engineering sign-off.
