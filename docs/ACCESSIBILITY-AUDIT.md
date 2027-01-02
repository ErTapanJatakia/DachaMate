# DachaMate — WCAG 2.2 Level AA accessibility assessment

## Current status

**Assessment record in progress.** DachaMate V1.0.0 is being evaluated against the applicable WCAG 2.2 Level A and Level AA success criteria, interpreted for equivalent native Android user-interface outcomes. The owner confirms that manual TalkBack and switch-access assessment has been completed. This owner-reported completion is not, by itself, a criterion-by-criterion WCAG conformance declaration.

This record distinguishes implemented accessibility measures, automated regression evidence, manual verification still required, and criteria that may be not applicable to this native application. A conformance declaration will be published only after the applicable criteria have been assessed and evidence reviewed.

- **Application:** DachaMate Android V1.0.0
- **Package:** `com.dachamate.app`
- **Assessment benchmark:** WCAG 2.2 Level AA
- **Assessment owner:** Er. Tapan Jatakia, Chartered Engineer (IEI), WCAG Auditor
- **Assessment scope:** Android application screens, navigation, controls, dialogs, forms, status and feedback, garden workflows, reminders, export, backup/restore and supported widget interactions.
- **Assessment branch:** `feature/wcag-assessor-gold-badge`
- **Latest verified main build:** Build Android APK #1323 (Actions run `53029938750`) on commit `07e350a9b5bf781c9da6e92d53c95683b429ce0c`; release APK v2 signature verification, exact APK/keystore certificate SHA-256 match, artifact upload and signed-release attestation passed. Release APK SHA-256: `f3246a3e1853e388dede3ea220713315a97a7394ce5415cafbd84233af5abc06` (20,284,502 bytes). Signer certificate SHA-256: `895fca466c0013ddb235369d4ced63c2df6cb5fef75bdc6d22336948eaa1d6b0`. Main Accessibility Runtime Tests #538 (Actions run `53029938799`, artifact `DachaMate-Accessibility-Runtime-538`, artifact ID `18357106099`) passed 76 instrumentation tests with zero failures, errors or skips. All six 320dp / 200% screenshots passed the quality gate and were visually inspected. No known Quickstep unresponsive overlay appeared; however, horizontal garden-selector/action rows show partially visible adjacent controls at viewport edges and need explicit scroll/label review. This remains focused evidence, not full-app reflow proof.

## Verified evidence and latest implementation

| Area | Evidence / implementation | Result and limitation |
|---|---|---|
| Navigation labels | Compose instrumentation test checks all six visible localised bottom-navigation labels. | Runtime-verified in Run #20. |
| Navigation state and activation | Test checks Home initial selection and Home → Garden → Calendar semantic activation/selected state. | Runtime-verified in Run #20. |
| Navigation target size | Tests check all six primary navigation targets are at least 48dp in each dimension at the normal layout and at 320dp × 720dp, 160dpi with Android system font scale set to 200%. | Runtime-verified on PR #312 exact head `86938b0f7591b28a0cdd881bf17c18fe484fc54b` (run `52901923208`) and main commit `64f00b2e7651e9ba2fed28d9999eb26040c895af` (run `52904860565`). The main run passed all six destination semantic/target assertions. Its six screenshots in artifact `DachaMate-Accessibility-Runtime-510` (ID `18305392243`) are **not valid visual evidence**: each is obscured by a system Quickstep overlay. Target-size/navigation assertions passed, but screenshot-based rendered review is outstanding. |
| Increased text scale | Runtime workflow sets Android system font scale to 200% and checks all six primary destinations, localized navigation labels, target dimensions and horizontal viewport bounds at 320dp × 720dp. | Semantic/runtime assertions passed in PR #312 run `52901923208` and main run `52904860565`. The main run's screenshots cannot support visual conclusions because the Quickstep system overlay obscures the app in all six captures. Full-screen reflow, clipping, scrolling and task completion remain unverified. |
| In-app text-size slider semantics | Compose instrumentation reads the exposed 50%–200% range and 100% initial value, invokes the semantic `SetProgress` action at 150%, verifies the exposed current value and visible percentage, then checks reset to 100%. | Test added in the current engineering batch; Runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`. This verifies the accessibility adjustment action and range, not full visual reflow at every scale. |
| Interactive accessible names | Added a Compose instrumentation scan for visible clickable controls across all six main tabs; it checks for visible text or a content description. | Runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`. |
| Garden Planner cell | Occupied cells now expose a Button role; the plant name remains the visible accessible label. Added instrumentation coverage for click action, minimum 24dp width and 48dp height; cell height now grows with content to support text scaling. | Source change and focused test runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`. |
| Labelled checkbox controls | Notification preferences and task-completion controls group the visible text with a semantic Checkbox toggle action. Care-reminder type options expose selected state. | Source change and focused notification-preference semantics test runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`. The five-option care-reminder radio-role/state regression test was expanded in commit `406d35389942e95b91a3a174a651cf07c56361b2`; its workflow validation is currently running. |
| Main palette contrast | Regression test covers forest, muted, warning and error text combinations against white, cream and soft-green surfaces. | Unit tests passed in Advisory #69 and APK Build #442. |
| Enhancement component palette | Regression test now includes the separate soil-amendment/property-history forest and muted text tokens against white and cream surfaces. | Unit tests passed in Advisory #69 and APK Build #442. |
| Soil-review warning colour | Replaced the low-contrast amber text token (approximately 3.64:1 on white) with the darker warning token. | Source remediation included in passing unit tests. |
| Home-screen widget | Added a bilingual dynamic content description to the clickable widget root, including garden name and due-task counts. | Included in successful APK Build #442. |
| Android Lint | Advisory `:app:lintDebug` workflow. | Run #69 completed successfully and published reports. Initial baseline: 65 warnings and zero errors; not a WCAG score. |
| Release build | Signed APK assembly, unit tests and certificate/output verification. | Build #442 completed successfully for the current app source. |

## Current engineering batch (15 December 2026)

The following source-level improvements have been added to PR #124. They remain unverified until the standard APK build and relevant instrumentation tests complete.

| Area | Implementation added | Validation state |
|---|---|---|
| Planner drag interaction | Garden Planner grid now supports moving a plant by dragging from its current cell to a destination cell; the existing Edit placement dialog remains as a non-drag alternative. | Standard APK build #49500045323 pending at the time of this update; gesture runtime coverage remains to be completed. |
| Infrastructure overlay semantics | Planner cells render named infrastructure markers and expose row/column plus marker context through semantics. | Focused Compose test added; awaiting the same build/test run. |
| Overlay lifecycle | Garden-scoped overlays support bounded labels, enumerated types, stable-ID upsert/removal and 1–10 coordinate validation. Records share the existing zone preference file, preserving the current backup-store allowlist and requiring no new preference-store migration. | Unit test added; awaiting build verification. |
| Property inspection lifecycle | Dated inspections now have stable-ID garden-scoped upsert/removal, validated dates, sorted history and latest-inspection roll-up. | Unit test added; awaiting build verification. |

The latest source commit included in the standard build queue is `7c2618f2829ca47c948c1fb653921f8f771bff48` (Actions run #49505094072). Routine commits continue to run the standard APK workflow only; the separate accessibility workflows remain manual-dispatch only.



### Source-review applicability decisions (15 December 2026)

The criterion matrix now records nine source-review applicability decisions rather than leaving them as untriaged. The app contains no prerecorded/live audio-video feature, audio playback, single-character keyboard shortcut implementation, motion/sensor-actuated command, or authentication flow. These decisions are conditional on the current V1.0.0 source and must be revisited if those capabilities are introduced. They are not a blanket pass for the remaining WCAG criteria.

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
   - Owner-confirmed manual TalkBack and switch-access assessments are complete; do not list them as outstanding absent a new regression. The remaining work is criterion-level disposition and evidence review, including full-screen reflow and rendered-state checks.


## WCAG 2.2 A/AA criterion disposition matrix

This matrix enumerates the 55 Level A and Level AA success criteria in WCAG 2.2. It is an assessment worklist, not a claim that all criteria apply directly to native Android or that any criterion has passed. A criterion may be marked not applicable only after recording a reason tied to the app's actual content and interaction model. “Evidence present” below means limited source/test evidence exists; it is not a full criterion pass.

| WCAG criterion | Success criterion | Level | DachaMate assessment scope | Current disposition |
|---|---|---|---|---|
| 1.1.1 | Non-text Content | A | Review meaningful images, icons, controls and widget descriptions. | Partial evidence only — selected clickable controls and the garden widget expose accessible names/descriptions in source and focused tests; a complete meaningful-image/icon inventory and TalkBack review remains open. |
| 1.2.1 | Audio-only and Video-only (Prerecorded) | A | Review app-provided media assets and playback components. | Not applicable — source review found no app-provided prerecorded audio or video content (15 Dec 2026). Reassess if media content is added. |
| 1.2.2 | Captions (Prerecorded) | A | Review prerecorded video with audio. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.2.3 | Audio Description or Media Alternative (Prerecorded) | A | Review prerecorded video content. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.2.4 | Captions (Live) | AA | Review live audiovisual content. | Not applicable — no live audiovisual feature or stream exists in the app (15 Dec 2026). Reassess if one is introduced. |
| 1.2.5 | Audio Description (Prerecorded) | AA | Review prerecorded video content. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.3.1 | Info and Relationships | A | Inspect labels, groups, headings, tables, forms and semantic relationships. | Partial evidence only — selected grouped checkbox/toggle, button, heading and navigation semantics have source/runtime tests; screen-wide relationships and form coverage remain open. |
| 1.3.2 | Meaningful Sequence | A | Verify TalkBack and keyboard reading/focus sequence. | Partial evidence only — navigation, planner destination movement and dialog focus restoration have focused runtime coverage; complete screen-by-screen reading order remains open. |
| 1.3.3 | Sensory Characteristics | A | Ensure instructions do not rely only on shape, location, size or sound. | Not yet assessed |
| 1.3.4 | Orientation | AA | Check portrait/landscape behavior and orientation restrictions. | Not yet assessed |
| 1.3.5 | Identify Input Purpose | AA | Review fields that collect personal/user information and input purpose semantics. | Not yet assessed |
| 1.4.1 | Use of Color | A | Check status, warnings, charts and selection cues for non-colour alternatives. | Not yet assessed |
| 1.4.2 | Audio Control | A | Review automatically playing audio and audio controls. | Not applicable — source review found no app audio playback or automatically playing audio (15 Dec 2026). Reassess if audio is introduced. |
| 1.4.3 | Contrast (Minimum) | AA | Extend sampled token tests to actual text and component states across screens. | Partial evidence only — regression tests cover selected text-token/surface pairs at 4.5:1; rendered screen, state, disabled text and graphics review remains open. |
| 1.4.4 | Resize Text | AA | Verify text scaling, clipping, scrolling and retained functionality at 200%. | Partial evidence only — 50%–200% in-app slider semantics and reset are runtime-tested; Accessibility Runtime #538 passed all six primary destinations at 320dp × 720px and 200% system font scale, with six clean screenshots reviewed. Destination reachability and selected visible content are demonstrated, but full-app resize/reflow, all labels and task completion remain open. |
| 1.4.5 | Images of Text | AA | Review logos, badges and graphics for text embedded in images. | Not yet assessed |
| 1.4.10 | Reflow | AA | Verify narrow viewport and large-text layouts without two-dimensional scrolling where applicable. | Partial evidence only — Accessibility Runtime #538 (main commit `07e350a`, run `53029938799`, artifact `18357106099`) passed the six-destination test at 320dp × 720px and 200% system font scale. Six screenshots passed the OCR overlay gate and were visually inspected; compact navigation replaces the persistent rail and main content reflows vertically. Screenshots also show horizontally scrollable garden-selector/action rows with adjacent controls partly visible at viewport edges. These rows require explicit scroll/label and representative content-heavy-screen review. Dialogs, landscape, nested workflows and full task journeys remain uncovered; no criterion pass or WCAG conformance is claimed. |
| 1.4.11 | Non-text Contrast | AA | Check control boundaries, focus indicators, icons and meaningful graphical objects. | Not yet assessed |
| 1.4.12 | Text Spacing | AA | Verify user-adjusted line, paragraph, letter and word spacing. | Not yet assessed |
| 1.4.13 | Content on Hover or Focus | AA | Review any hover/focus-triggered supplementary content; confirm applicability for native UI. | Applicability / implementation review pending |
| 2.1.1 | Keyboard | A | Operate all screens, controls, dialogs and navigation without touch. | Partial evidence only — selected Settings, dialog, planner movement, overlay and navigation controls pass keyboard/semantics runtime tests; complete touch-free operation across all screens remains open. |
| 2.1.2 | No Keyboard Trap | A | Verify focus can enter and leave every component and dialog. | Partial evidence only — legal-dialog dismissal/focus restoration and planner/overlay focus paths are runtime-tested; every dialog and destination escape path remains to be reviewed. |
| 2.1.4 | Character Key Shortcuts | A | Review single-character keyboard shortcuts. | Not applicable — source review found no single-character keyboard shortcut implementation (15 Dec 2026). Reassess if shortcuts are added. |
| 2.2.1 | Timing Adjustable | A | Review any time limits or timed interactions; local reminder timing is not itself a session timeout. | Not applicable to the current V1 task flows — source review found no task/session time limit or expiring user-input workflow. The five-second launch overlay is a dismissible introduction, not a deadline for completing a user task; it auto-dismisses and can be dismissed immediately. Reassess if timed tasks or session expiry are introduced. |
| 2.2.2 | Pause, Stop, Hide | A | Review moving, blinking, scrolling or auto-updating content. | Not applicable to the current V1 presentation — source review found no automatically moving, blinking or scrolling content presented alongside other content for more than five seconds, and no auto-updating information presented in parallel with other content. The five-second launch overlay includes a brief countdown/progress indicator but blocks the underlying screen and can be dismissed immediately. Reassess if longer-running or parallel auto-updating content is added. |
| 2.3.1 | Three Flashes or Below Threshold | A | Review all visual effects and animated content for flashing. | Not applicable to the current V1 presentation based on source review — the launch overlay uses a single spring scale entrance animation and no repeated flashing/strobing effect was found in the reviewed theme/launch implementation. Reassess if animated or flashing content is introduced; this is not a substitute for a future full rendered-motion inventory. |
| 2.4.1 | Bypass Blocks | A | Assess applicability to native screen navigation and repeated content. | Applicability / implementation review pending |
| 2.4.2 | Page Titled | A | Assess equivalent screen/activity identification for native Android. | Applicability / implementation review pending |
| 2.4.3 | Focus Order | A | Verify logical focus order across screens, dialogs and dynamic content. | Partial evidence only — selected navigation, dialog, planner move and overlay focus order have runtime coverage; full application traversal remains open. |
| 2.4.4 | Link Purpose (In Context) | A | Review repository/contact links and any other actionable links. | Not yet assessed |
| 2.4.5 | Multiple Ways | AA | Assess whether equivalent in-app destinations can be found through more than one method. | Not yet assessed |
| 2.4.6 | Headings and Labels | AA | Review screen titles, section headings, field labels and accessible control names. | Partial evidence only — visible labels and selected interactive names are covered by Compose semantics tests; complete field and heading inventory remains open. |
| 2.4.7 | Focus Visible | AA | Verify visible focus indication for keyboard and switch navigation. | Partial evidence only — keyboard focus paths are exercised for Settings, planner and overlays; rendered focus indicator contrast/visibility across all controls remains open. |
| 2.4.11 | Focus Not Obscured (Minimum) | AA | Ensure focused controls are not fully hidden by overlays, dialogs or system UI. | Partial evidence only — planner destination scrolling/visibility and dialog focus restoration have runtime assertions; all overlays, system bars and screen states remain open. |
| 2.5.1 | Pointer Gestures | A | Review multi-point and path-based gestures; provide single-pointer alternatives. | Not yet assessed |
| 2.5.2 | Pointer Cancellation | A | Verify activation behavior, cancellation and up-event handling. | Not yet assessed |
| 2.5.3 | Label in Name | A | Ensure accessible names contain the visible label text. | Not yet assessed |
| 2.5.4 | Motion Actuation | A | Review motion- or sensor-triggered actions. | Not applicable — source review found no motion/sensor-actuated commands or actions (15 Dec 2026). Reassess if sensor interaction is introduced. |
| 2.5.7 | Dragging Movements | AA | Assess drag-and-drop if/when introduced; provide non-drag alternatives. | Partial evidence only — planner drag/drop has a non-drag edit/move path and keyboard destination action, with focused runtime tests; complete gesture/equivalence review remains open. |
| 2.5.8 | Target Size (Minimum) | AA | Verify applicable 24×24 CSS-pixel equivalent targets or spacing exceptions across controls. | Partial evidence only — selected navigation and planner targets have dimension assertions; all controls, spacing exceptions and rendered target measurements remain open. |
| 3.1.1 | Language of Page | A | Assess locale/language metadata equivalent for the active Android UI. | Not yet assessed |
| 3.1.2 | Language of Parts | AA | Verify mixed-language strings and announcements identify language changes appropriately. | Not yet assessed |
| 3.2.1 | On Focus | A | Ensure focus alone does not unexpectedly change context. | Not yet assessed |
| 3.2.2 | On Input | A | Ensure changing controls does not unexpectedly change context without warning. | Not yet assessed |
| 3.2.3 | Consistent Navigation | AA | Compare navigation order and presentation across app destinations. | Partial evidence only — all six primary destinations expose localized labels and can be activated/selected consistently; Runtime #538 provides clean 320dp / 200% evidence for compact navigation. Nested destination consistency and discoverability/scroll operation of horizontally scrollable secondary selectors remain open. |
| 3.2.4 | Consistent Identification | AA | Verify controls with the same function are identified consistently. | Not yet assessed |
| 3.2.6 | Consistent Help | A | Review availability and placement of help/contact mechanisms. | Not yet assessed |
| 3.3.1 | Error Identification | A | Review validation errors and identify affected fields in text. | Not yet assessed |
| 3.3.2 | Labels or Instructions | A | Verify all input fields and required formats have visible and accessible instructions. | Not yet assessed |
| 3.3.3 | Error Suggestion | AA | Ensure errors provide correction guidance when known. | Not yet assessed |
| 3.3.4 | Error Prevention (Legal, Financial, Data) | AA | Review irreversible changes, financial records, exports, restore and deletion confirmation. | Not yet assessed |
| 3.3.7 | Redundant Entry | A | Check whether users must re-enter information during the same process. | Not yet assessed |
| 3.3.8 | Accessible Authentication (Minimum) | AA | Review authentication flows. | Not applicable — the app has no sign-in, account creation or authentication flow (15 Dec 2026). Reassess if authentication is introduced. |
| 4.1.2 | Name, Role, Value | A | Verify Compose semantics and dynamic states for custom controls. | Partial evidence only — selected navigation, checkboxes, buttons, sliders, planner cells and dialog controls expose tested names/roles/states/actions; complete custom-control inventory remains open. |
| 4.1.3 | Status Messages | AA | Verify non-focus-moving announcements for save, error, reminder and result status messages. | Partial evidence only — backup/export/restore outcome text and offline barcode scan results use polite live-region semantics with focused tests. App-wide save, validation, reminder and analytics-result announcement inventory remains open. |

### Limited evidence currently present

- **1.1.1 / 1.3.1 / 4.1.2:** selected content descriptions, labelled navigation, grouped toggles and button semantics have source or focused-test evidence; screen-wide and TalkBack review remains.
- **1.4.3:** selected palette combinations have contrast regression tests; full screen/component/state coverage remains.
- **1.4.4:** the in-app 50%–200% text-size control has keyboard adjustment/reset coverage (PR #246) and focused emulator coverage at 200% system text scale for Settings section/action reachability, notification-toggle operation, and slider/reset usability (PR #247; Android build and emulator workflow passed on `3cbf2c58d5738a10b5cdfaf0cec099a8df3a0d5f`). This is limited Settings evidence only; full-app reflow, clipping, layout and task-completion review remain.
- **2.4.6 / 2.5.3:** selected visible labels and interactive-control names have Compose test coverage; full navigation and control inventory remains.
- **2.5.8:** selected navigation and planner targets have dimension tests; all controls and applicable exceptions remain to be assessed.

- **2.1.1 / 2.1.2:** selected Settings language controls, text-size adjustment/reset, legal-dialog launch/dismissal and focus restoration have keyboard instrumentation coverage (PR #246; Android build and emulator workflow passed on `2f4a373b32f43d689a691b75c12c6c39955eb135`). This does not establish complete keyboard-only operation across the application; remaining destinations, dialogs, overlays and escape paths require review.

The next assessment pass must replace each pending disposition with **Pass**, **Fail**, or **Not applicable** plus a concise rationale and evidence reference. Criteria without a valid applicability rationale must remain open.


### Latest narrow-viewport visual evidence — 31 December 2026

Accessibility Runtime Tests #536 on main commit `c4f145787f89b30da1ab082c6596d2edcdaad2f6` passed 76/76 instrumentation tests (zero failures, errors or skips). The `NarrowViewportLargeTextReflowTest` passed at 320dp × 720px and 200% system font scale. The six screenshot files (`destination_0.png` through `destination_5.png`) were retrieved from artifact `DachaMate-Accessibility-Runtime-536` (ID `18333511665`), visually inspected, and passed the workflow OCR quality gate: six valid PNGs, no known Android system/Quickstep unresponsive dialog detected. The captures show compact horizontally scrollable navigation and content reflow within the available viewport, with vertical scrolling for longer content. This is focused evidence only. It does not establish full-app reflow, no horizontal overflow in every component, complete task completion, or WCAG 2.2 AA conformance. The earlier Quickstep dialog's root cause remains undetermined; the clean rerun is a non-reproduction.


### Latest narrow-viewport visual evidence — 1 January 2027

Accessibility Runtime Tests #538 on main commit `07e350a9b5bf781c9da6e92d53c95683b429ce0c` passed 76/76 instrumentation tests (zero failures, errors or skips). The `NarrowViewportLargeTextReflowTest` passed at 320dp × 720px and 200% system font scale. Six screenshot files (`destination_0.png` through `destination_5.png`) were retrieved from artifact `DachaMate-Accessibility-Runtime-538` (ID `18357106099`), visually inspected, and passed the workflow OCR quality gate. No known Android system/Quickstep unresponsive dialog was visible. The compact bottom navigation replaces the persistent rail, and main content is given the available width and reflows vertically. The captures also show horizontally scrollable garden-selector/action rows with adjacent controls partly visible at the viewport edge. Their scroll interaction, complete label exposure after scrolling, and representative content-heavy screens need explicit assessment. The earlier Quickstep incident's root cause remains undetermined; the clean reruns are non-reproductions, not proof of a causal fix. This evidence does not establish full-app reflow, every component's overflow behavior, complete task completion, or WCAG 2.2 AA conformance.


### Source-based timing and motion applicability review — 1 January 2027

Reviewed `DachaMateLaunchOverlay.kt` and `DachaThemePatterns.kt`. The launch overlay uses a five-second countdown/progress indicator, automatically dismisses after the interval, and is immediately dismissible by activation; it is not a deadline for a user task. Its only identified entrance motion is a single spring scale animation. No repeated flash/strobe behavior was identified in the reviewed implementation. On this bounded source evidence, SC 2.2.1, 2.2.2 and 2.3.1 are recorded as not applicable to the current V1 presentation, with explicit re-assessment triggers above. This is a source-based applicability disposition, not a full visual-motion inventory of every screen or third-party system UI.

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
- A concise physical acceptance checklist is prepared for font/display scaling, touch targets, focus, contrast and critical user journeys. TalkBack and switch-access assessment have already been completed by the owner and are not to be repeated absent a regression.

Physical-device acceptance is a separate final validation stage. The owner will perform it only after all remaining implementation work is complete and integrated.


## Asset maintenance lifecycle forecast — 15 December 2026

A new offline forecast derives each asset's last recorded service, completed-service count, next due date and overdue days from garden-scoped maintenance tasks. The next due date uses the latest completed service's configured recurrence interval and the earliest explicitly scheduled open task; the earlier valid date is surfaced. Assets with no recorded service or scheduled task remain explicitly unscheduled. Invalid dates, blank garden scope and negative warning windows are rejected. This is a planning aid, not a safety certification. Source and unit regression tests are in PR #138; UI presentation and runtime acceptance remain open.


## Asset maintenance forecast and service-cost capture — 15 December 2026

The maintenance task record now supports backward-compatible optional parts cost, labour cost and three-letter currency fields. Values are bounded and invalid/negative amounts normalise to zero; malformed currency codes fall back to INR. Task persistence reads absent fields with legacy-safe defaults and writes the new values. Per-asset summaries aggregate parts, labour and total maintenance costs only when all linked records share one currency; mixed-currency records retain the MIXED marker and expose no misleading combined numeric total. Regression coverage includes valid totals, mixed currencies and malformed values. The summary remains a domain projection; inventory UI integration and user-facing entry controls are still pending. No schema migration, network dependency or new permission is introduced.


## Maintenance forecast and cost-entry UI — 15 December 2026

The asset inventory now presents an offline maintenance forecast per selected-garden asset: last service date, next due date (or explicitly unscheduled), overdue days, completed-service count and open-task count. Maintenance task create/edit captures optional parts and labour costs and a three-letter currency; values are bounded and validated before saving. Task cards expose recorded amounts, while asset summaries total them only when all linked records use one currency. Mixed currencies are identified without producing a misleading combined amount. UI labels are bilingual and key cost controls have stable test tags. Changes are in the maintenance UI follow-up PR; standard APK build verification is pending. No device acceptance is claimed.


## Additional palette and non-text contrast engineering — 24 December 2026

The muted text token was darkened from `#626F66` to `#5B685F` after the expanded contrast matrix identified a shortfall on the soft-green planner surface. Soft-green and soft-yellow planner fills are now named shared tokens. The Material 3 theme explicitly assigns primary/on-primary, secondary/on-secondary, tertiary/on-tertiary, error/on-error, background/on-background, surface/on-surface, on-surface-variant, outline and outline-variant roles.

Automated unit coverage now checks the reviewed forest, muted, warning, error and alternate-error text tokens against white, cream, soft-green and soft-yellow surfaces at 4.5:1, and checks control-outline, focus-indicator, icon-foreground and outline-variant tokens against those surfaces at 3:1.

**Evidence limitation:** these are token-pair regressions. They do not prove every rendered control, icon, focus state, disabled/selected state or meaningful graphic meets contrast requirements across all screens. The owner confirms TalkBack and switch-access assessment is complete; rendered visual/contrast/focus review and criterion-by-criterion disposition remain engineering evidence tasks. No WCAG 2.2 AA conformance claim is made.

## Runtime evidence update — 30 December 2026

Main commit `328599e0575fb3e13173df3e73df7f853b46a9e0` completed the standard signed APK build and the dedicated Android emulator accessibility workflow.

**Accessibility Runtime Tests #434** — run `52822677370` — passed **69 tests, 0 failures, 0 errors, 0 skipped**. The uploaded report artifact is `DachaMate-Accessibility-Runtime-434` (artifact ID `18271038480`).

| Runtime batch | Tests passed | Result |
|---|---:|---|
| Backup/restore rollback and schema recovery | 15/15 | Pass |
| Export provider recovery | 1/1 | Pass |
| Garden Planner semantics, drag/drop and keyboard movement | 15/15 | Pass |
| Infrastructure overlay semantics, lifecycle and focus restoration | 14/14 | Pass |
| Navigation accessibility | 8/8 | Pass |
| Settings and dialog accessibility | 16/16 | Pass |
| **Total** | **69/69** | **Pass** |

The runtime evidence includes keyboard operation and focus restoration for planner movement and overlay add/edit/remove flows, accessible non-drag movement, visible destination-cell activation, navigation semantics, dialog focus/dismissal, text-scale controls, and Android-backed backup/export recovery scenarios.

The same main commit passed CodeQL, Gitleaks and OpenSSF Scorecard. The signed release APK build verified the APK certificate against the configured signing certificate and uploaded the release artifact. These checks establish build/security/runtime evidence for this commit; they do not establish WCAG 2.2 AA conformance.

**Still open:** complete criterion-by-criterion disposition of all applicable WCAG 2.2 A/AA criteria; full-screen reflow and rendered-state contrast/graphics review; and any remaining screen-specific evidence not covered by the automated suite. The owner-confirmed TalkBack and switch-access assessments remain complete. Physical-device acceptance remains deferred until all implementation PRs are integrated and the final signed APK is verified.



## Evidence refresh — 31 December 2026

Main commit `d25b20dde9a6b818381297d2ef6faae4e36f50e1` completed Build Android APK #1271 (run `52844889645`) and Accessibility Runtime Tests #485 (run `52844889492`). The release workflow verified the APK v2 signature and confirmed that the signer SHA-256 fingerprint exactly matched the configured production keystore certificate. APK output verification, artifact upload and release attestation passed. The main accessibility emulator suite passed 69 instrumentation tests with zero failures, errors or skips. Runtime artifact: `DachaMate-Accessibility-Runtime-485` (artifact ID `18278904513`).

PR #300 was merged as the same main commit and added offline QR/linear barcode decoding, app-private asset-photo storage, backup/restore and export coverage. On its exact head, Build Android APK #1270, Accessibility Runtime Tests #484, CodeQL, Dependency Review, Gitleaks and Android Security Scanners all passed. The PR's accessibility report records 74 unique tests, including QR, Code 128 and invalid-image cases, with zero failures, errors or skips. The implementation adds no camera permission or network upload.

The 69-test main runtime suite and 74-test PR-specific suite are separate runs and must not be added together as unique application test coverage. They establish only their enumerated automated scenarios.

**Still open:** the remaining 55-criterion matrix needs criterion-by-criterion evidence review; full-screen reflow at narrow widths and large text, rendered contrast/graphics/focus review, and screen-wide form/error/status-message review are not complete. The owner-confirmed TalkBack and switch-access assessments remain complete. No WCAG 2.2 AA conformance claim is made.


## Latest verification refresh — 31 December 2026 (after narrow-screen batch)

Main commit `964a25c67e07b8b1f162001f115d3e7deadb7ff0` completed Build Android APK #1283 (run `52893296752`) and Accessibility Runtime Tests #497 (run `52893296735`).

- **Production release:** APK #1283 passed APK v2 signature verification and exact comparison with the configured production signing certificate. Release artifact upload and signed-release provenance attestation passed. APK SHA-256: `3461514b6db2bb3852d0f945b1112588950a34eaf92a03833da31c09500a99d2`; size 20,284,090 bytes. Signer certificate SHA-256: `895fca466c0013ddb235369d4ced63c2df6cb5fef75bdc6d22336948eaa1d6b0`.
- **Main runtime:** artifact `DachaMate-Accessibility-Runtime-497` (ID `18300770971`) contains 76 distinct test cases, all passed, zero failures, zero errors and zero skips.
- **Runtime batches:** backup/restore 17/17; export recovery 1/1; barcode decoding 3/3; Garden Planner 15/15; infrastructure overlays 14/14; narrow/large-text navigation 1/1; navigation semantics 8/8; settings/dialog accessibility 17/17.
- **Narrow-screen test:** the dedicated batch configured emulator size 320×720 at 160dpi and Android system font scale 2.0 before launching the activity. It visited all six primary destinations and verified visible localized labels, click activation and selected state. The PR #310 exact-head runtime #495 and main runtime #497 both passed the complete 76-test suite.
- **Other main checks:** Build Android APK, CodeQL, Android Security Scanners, Gitleaks and OpenSSF Scorecard passed on commit `964a25c`.

This is stronger focused evidence for navigation at a narrow viewport and large text. It does **not** establish full-app WCAG 1.4.10 reflow, all-screen resize behavior, rendered contrast, complete keyboard-only operation, or a WCAG 2.2 AA conformance result. The 55-criterion matrix still requires evidence-based dispositions; full-screen reflow, rendered contrast/graphics/focus and form/error/status-message review remain open. Owner-confirmed TalkBack and Switch Access assessments remain complete. Physical-device acceptance remains separate.


## System-bar and narrow-viewport evidence refresh — 1 January 2027

Main commit `b96dc6e4ae1f4b51fee752ffa59ceb5497b97a01` completed Accessibility Runtime Tests #554 (Actions run `53046643261`, artifact `DachaMate-Accessibility-Runtime-554`, artifact ID `18363757741`). The report contains **80 instrumentation tests: 80 passed, 0 failures, 0 errors and 0 skipped**.

The system-bar matrix passed all four explicit profile assertions at 160dpi:
- Phone portrait: expected portrait orientation and 320–400dp × 700–900dp.
- Phone landscape: expected landscape orientation and 600–700dp × 300–420dp.
- Tablet portrait: expected portrait orientation and 700–900dp × 1100–1400dp.
- Tablet landscape: expected landscape orientation and 1100–1400dp × 700–900dp.

For each profile, the test reads runtime root window insets (status bar, navigation bar and display cutout) and checks the main-content bounds, top application anchor and selected navigation control against the safe drawing region. The test also verifies that the emulator's actual orientation and dp dimensions match the profile argument; it is not merely a display-size command check.

The same run's six narrow-viewport screenshots at 320dp and 200% Android system font scale passed the workflow screenshot/OCR quality gate and were visually inspected. No known Quickstep/unresponsive-system dialog was visible. The captures show that the compact layout preserves the six primary destinations and provides vertical content reflow, but the garden-selector/action rows remain horizontally scrollable and adjacent controls are partly clipped at the viewport edge. Their scroll discoverability, complete label exposure and representative content-heavy workflow behavior remain open under issue #316.

**Interpretation and limitations:** this is focused emulator evidence for four logical display profiles. It does not establish universal safe-area compatibility across all OEMs, physical cutouts, gesture or three-button navigation configurations, IME/keyboard states, foldables or every app screen. It also does not close WCAG 2.2 criteria 1.3.4 (Orientation), 1.4.10 (Reflow), 1.4.4 (Resize Text), or the remaining 55-criterion assessment. No WCAG 2.2 AA conformance claim is made. Owner-confirmed TalkBack and Switch Access assessments remain complete; physical-device acceptance remains deferred.

The same commit passed Android Build #1339 (run `53046643256`), including production-certificate verification and signed-release APK provenance attestation, CodeQL #338 (run `53046643245`), Gitleaks #338 (run `53046643222`) and OpenSSF Scorecard #71 (run `53046643305`). These are engineering/CI checks; the generated CI APK is not the final user-acceptance APK.


## Post-merge navigation and reflow evidence — 1 January 2027

PR #323 was merged to main as `b9146d9ffd3bd88d14f9800154f7724e2f5adb57`. It replaces the compact bottom-navigation label layout with six equal-width icon targets and places the selected localized destination title in the flexible application header. This resolves the previously observed label fragmentation inside narrow bottom-navigation cells; it does not resolve all compact-window reflow concerns.

Accessibility Runtime Tests #567 on the post-merge main commit completed with **80 instrumentation tests passed, 0 failures, 0 errors and 0 skipped**. The six 320dp / 200% system-font-scale screenshots were reviewed: all six navigation targets remain visible, the selected destination title is in the flexible header, and no Quickstep/system dialog obscures the app in these captures.

**Remaining reflow evidence gap:** the six screenshots are a focused destination/navigation capture, not a complete app-wide review. Garden selector/action rows, representative content-heavy garden/library/calendar workflows, horizontal overflow and scroll discoverability still require targeted instrumentation and rendered review. Do not infer that all screens reflow correctly from the 80-test aggregate or six screenshots.

The same main commit's Android build, Accessibility Runtime, Android Security Scanners, CodeQL, Gitleaks and OpenSSF Scorecard workflows all completed successfully. This does not close the 55-criterion accessibility assessment. DM-162 remains at its existing 65% implementation estimate; no WCAG 2.2 AA conformance claim is made. The user's TalkBack and Switch Access assessments remain accepted evidence and are not being requested again. Physical-device acceptance remains deferred until the final production-signed APK is ready.


## Narrow-viewport screenshot consistency follow-up — 1 January 2027

PR #325 was merged to main as `b61a8073fef079d513af1a2872d0318c2fcac114`. The test now scrolls the shared content container back to the global garden selector before capturing each destination screenshot, preventing destination-specific reachability checks from leaking their scroll position into the next screenshot. The change is test-only; no production UI, feature, permission, dependency, SDK or release configuration changed.

All six exact-head PR workflows passed before merge: Android build, Accessibility Runtime Tests, Android Security Scanners (including MobSF, SBOM, OSV and Grype jobs), CodeQL, Gitleaks and Dependency Review. The post-merge main-branch workflows were still running at the time of this note. This evidence closes screenshot capture consistency only; it does not close the remaining app-wide reflow review or the accessibility criterion assessment. DM-162 remains open and no WCAG 2.2 AA conformance claim is made.


## Evidence addendum — 2 January 2027

PR #326 (merged as `277801297d85730715f272a792f7acc1ee1a9c6d`) replaces the Settings Light / Dark / System horizontally scrolling selector with a wrapping layout. Exact PR-head commit `1461c1e70024128eeb9ff63a38e8ecf12bc19219` passed all six required checks. Accessibility Runtime run #586 (`53126416870`; artifact `18396169429`) passed 80 instrumentation tests with zero failures, errors or skips. The run includes 320dp / 200% narrow-viewport reflow and four phone/tablet portrait/landscape system-bar profiles. Six destination screenshots were visually inspected; no Quickstep ANR dialog or system overlay obscured the app. This is focused emulator evidence only. Garden/content-heavy screen reflow, complete criterion dispositions and full WCAG 2.2 A/AA assessment remain open. No WCAG conformance claim is made.


## Main-branch evidence addendum — 2 January 2027 (post-Tracer audit change)

Main commit: `f7ffb50f3cf1d8fa3c1b738862fae62332105965`.

- Accessibility Runtime Tests #596 passed. Artifact `DachaMate-Accessibility-Runtime-596` (ID `18442874469`) contains 12 JUnit XML reports and 80 test executions: 0 failures, 0 errors, 0 skipped. The focused `NarrowViewportLargeTextReflowTest` passed at 320dp / 200% system font scale.
- All six destination screenshots from the same run were visually inspected. Compact bottom navigation remains visible; Garden/Dacha filter controls wrap vertically; destination content continues vertically. No obvious horizontal clipping was visible in these six captures. This is a bounded screen review, not proof of full-app reflow or formal WCAG 2.2 AA conformance.
- Build Android APK #1381 passed, including the signed-release APK attestation job. This is an intermediate CI build, not the final acceptance APK.
- Android Security Scanners #274 passed. The generated SBOM contains 114 components; OSV results are empty; Grype matches are zero. MobSF reported 0 high code findings, 3 warnings, 1 informational finding and 2 secure findings; tracker detections were 0/432. The MobSF input is the intentionally unsigned analysis APK, so the missing-certificate warning is expected. The three manifest warnings and Tracer-specific indicators require contextual interpretation and are not silently treated as application vulnerabilities or as cleared findings.
- CodeQL #384, Gitleaks #384 and OpenSSF Scorecard #93 passed.

DM-162 remains open. Remaining work is criterion-by-criterion applicability/evidence reconciliation and representative review of content-heavy screens and rendered states. The user's TalkBack and Switch Access assessments remain accepted evidence and are not being requested again. No WCAG 2.2 AA conformance claim or universal OEM compatibility claim is made.


## Main-branch verification addendum — 2 January 2027 (post-Tracer audit merge)

Main commit: `ce2eb057b030f48b7de4d1a1b3f2cec93a0f7be7`.

Accessibility Runtime Tests #598 completed successfully (Actions run `53245712239`; artifact `DachaMate-Accessibility-Runtime-598`, ID `18444003202`). The artifact was downloaded and 25 JUnit XML reports were parsed: **161 test executions, 0 failures, 0 errors and 0 skipped**. Batch totals: asset barcode offline decoding 6; backup/restore rollback 34; export-provider recovery 2; Garden Planner accessibility 30; infrastructure/overlay accessibility 28; narrow/large-text reflow 2; navigation accessibility 16; settings/dialog accessibility 34; and four system-bar profiles (phone portrait, phone landscape, tablet portrait, tablet landscape) with 2 tests each.

The dedicated 320dp / 200% all-destinations reflow test passed. The four configured emulator system-bar profiles passed. These are bounded automated results; they do not establish full-app reflow, universal OEM/physical-device compatibility, or WCAG 2.2 AA conformance. DM-162 remains open for criterion-by-criterion applicability/evidence reconciliation and broader rendered-state/content-heavy workflow review. The owner's TalkBack and Switch Access assessments remain accepted and are not being requested again.

On the same main commit, Build Android APK #1383, Android Security Scanners #276, CodeQL #387, Gitleaks #387 and OpenSSF Scorecard #95 all completed successfully. The build is an intermediate CI artifact, not the final acceptance APK. No WCAG conformance claim is made.

### Six-destination rendered review — Runtime #598

All six PNGs in artifact `18444003202` were visually inspected at 320dp / 200% system font scale. The six primary bottom-navigation destinations remain visible; the selected title is in the flexible header; garden selector/management controls wrap; Library chips wrap across rows; Journal's add-entry action expands to full width; and content continues vertically below the viewport. No Quickstep/system dialog or obvious horizontal clipping is visible in these captures. The lower viewport edge cuts off content that continues below, so this review does not assess all lower-page cards, forms, validation/error states, dialog focus restoration or every horizontal-scroll state. This is a six-screen top-of-scroll visual sample, not full-app reflow evidence. DM-162 remains open.


## Release-readiness evidence refresh — 2 January 2027 (PR #332 / main commit 7dae644c)

- PR #332 is merged. Its two UI-only changes make the multi-control `AddZoneDialog` and `ConsumeGardenPurchaseDialog` content vertically scrollable.
- Main Build Android APK #1395 (run `53263564043`) passed. Both `Build DachaMate` and `Attest signed release APK` jobs succeeded, including the configured production signing/provenance checks. Artifact `DachaMate-Android-1395` remains an intermediate CI artifact, not the dedicated final acceptance APK.
- Main Accessibility Runtime Tests #610 (run `53263564060`, artifact `18452246805`) passed all 81 instrumentation executions across 12 batches: zero failures, errors or skipped tests. This includes the focused narrow/large-text test for Add Plant dialog lower-field reachability, all six destinations, navigation and Settings/dialog semantics, Garden Planner, backup/restore, export recovery, infrastructure overlays, and four logical system-bar profiles.
- Six 320dp / 200% system-font-scale screenshots were visually inspected. They show the compact bottom navigation, wrapping global garden selector/management action, wrapping Library chips, full-width Journal add-entry action, and vertical continuation. No obvious horizontal overflow or system overlay is visible in these top-of-scroll captures. They do not cover lower-page content, every horizontal control, long-form validation/error states, or all dialog focus paths.
- A source review found that the care-reminder type selector itself used a horizontally scrolling row of five radio options. Although the options have radio semantics and keyboard operation coverage, this layout can conceal options beyond the narrow viewport. PR #333 replaces that row with a wrapping FlowRow and adds an instrumentation assertion that all five options remain displayed with their radio role. This PR is pending exact-head CI; no pass is claimed yet.
- The 81 passing runtime tests and screenshot sample strengthen the evidence but do not close the 55-criterion WCAG 2.2 A/AA assessment. No conformance declaration is made. Owner-confirmed TalkBack and Switch Access assessments remain accepted and are not being requested again.
- Tracer 1.7.0 deep-dive is deferred from the V1 critical path by the project owner's instruction. Its unresolved vendor-specific payload/logging, DropManager RNG and TracerFiles lifecycle uncertainties remain recorded in issue #320 as a post-V1 security follow-up; this is not a full SDK clearance. No Tracer runtime/configuration change was made.
- Final regression and dedicated final production-signed APK generation remain pending until the remaining material V1 engineering/accessibility gates close. Previous signed CI APKs, including #1395, are intermediate only.
