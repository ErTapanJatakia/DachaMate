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
- **Latest verified main build:** Build Android APK #1268 (Actions run `52842476055`) on commit `baf7e33c2a91fcf1bfae68a53f29bc9cc2dd5db1`; signed release APK assembly, exact production certificate verification, output verification, artifact upload and release attestation passed. APK SHA-256: `7775a758a48c703b34a3e9e64acf9eff1ebd7b7adb28b9fe5b6deda052d47c62` (20,054,714 bytes). The signing workflow confirmed the APK signer fingerprint matches the configured production certificate. Accessibility Runtime Tests (Actions run `52842476122`, artifact `DachaMate-Accessibility-Runtime-482`) passed 69 unique instrumentation tests with zero failures, errors or skips.

## Verified evidence and latest implementation

| Area | Evidence / implementation | Result and limitation |
|---|---|---|
| Navigation labels | Compose instrumentation test checks all six visible localised bottom-navigation labels. | Runtime-verified in Run #20. |
| Navigation state and activation | Test checks Home initial selection and Home → Garden → Calendar semantic activation/selected state. | Runtime-verified in Run #20. |
| Navigation target size | Added test checks all six navigation targets are at least 48dp in each dimension. | Runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`. |
| Increased text scale | Runtime workflow sets Android system font scale to 200% before Compose instrumentation checks, including all six navigation labels. | Runtime-verified in Accessibility Runtime Tests #49153004178 on commit `442178ed40a6eb60c08a3c5df904ccf8d2df2f3b`; the run configured Android system font scale to 200% and exercised the navigation labels. Full-screen reflow review remains open. |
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

## Historical engineering batch (15 December 2026; superseded by the merged baseline below)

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

## Latest verified engineering and accessibility evidence (31 December 2026)

| Area | Evidence | Result and limitation |
|---|---|---|
| Production release | Main APK #1268, run #52842476055, commit `baf7e33c2a91fcf1bfae68a53f29bc9cc2dd5db1`; signer fingerprint matched configured production certificate; release attestation completed. | Signed release build verified. This does not replace physical-device acceptance. |
| Main-branch accessibility runtime | Run #52842476122, artifact `DachaMate-Accessibility-Runtime-482`. | 69 unique instrumentation tests passed; 0 failures, 0 errors, 0 skips. |
| Recent exact-head runtime suites | PRs #294, #296, #297, #298, #300 and #302 each passed their required Accessibility Runtime Tests on the reviewed head. PR #300's runtime artifact #484 contained 74 unique tests, including offline QR, Code 128 and invalid-image barcode cases; 0 failures, 0 errors and 0 skips. PR #294 artifact #459 independently parsed to 69 unique tests, 0 failures, 0 errors and 0 skips. | Repeated runtime regression evidence across asset maintenance, full-season agenda, crop frost profiles, plant cost analytics and maintenance/yield analytics. Not a full WCAG conformance result. |
| Keyboard and focus semantics | Existing Compose tests cover settings keyboard operations, legal-dialog dismissal/focus restoration, planner move actions, dialog controls and navigation semantics. | Focused regression evidence exists; full-app keyboard-only sweep and all focus paths remain open. |
| Target sizes | Navigation and Garden Planner controls have dimension assertions, including 48dp navigation targets and planner cell actions. | Focused target-size evidence exists; complete control inventory and WCAG 2.2 spacing exceptions remain open. |
| Text scaling | In-app 50%–200% slider, reset semantics and 200% system-font runtime checks. | Settings and selected navigation evidence exists; full-screen reflow and task completion at representative scales remain open. |
| Manual assistive technology | Owner confirms TalkBack and Switch Access assessments are complete. | Recorded as owner-performed testing; do not ask the owner to repeat these assessments. This is not independent certification. |

### Updated criterion-level evidence notes

The following criteria now have focused implementation or test evidence. They remain **partial evidence**, not full criterion passes, until the remaining screen-wide and rendered-state review is completed.

- **1.1.1 Non-text Content:** selected widget, image and interactive-control descriptions are present; complete image/icon inventory remains.
- **1.3.1 Info and Relationships:** labelled/grouped controls, headings, form semantics and table-like outputs have focused tests; full-screen relationship review remains.
- **1.4.3 Contrast (Minimum):** selected palette tokens have contrast regression tests; rendered text/component/state coverage remains.
- **1.4.4 Resize Text:** the 50%–200% in-app control and selected 200% system-scale workflows have runtime evidence; full-app reflow remains.
- **2.1.1 Keyboard / 2.1.2 No Keyboard Trap:** focused keyboard and dialog focus tests exist; full-app keyboard-only operation remains.
- **2.4.3 Focus Order / 2.4.6 Headings and Labels:** navigation, planner and dialog semantics have focused tests; all destinations and dynamic content remain to be reviewed.
- **2.5.7 Dragging Movements:** the Garden Planner has a non-drag move/edit alternative and semantic move actions; complete gesture and assistive-technology review remains.
- **2.5.8 Target Size (Minimum):** navigation and planner target dimensions are tested; the full control inventory and spacing exceptions remain.
- **3.2.3 Consistent Navigation:** six-tab navigation order, labels and selected state have runtime coverage; consistency across every destination remains.
- **4.1.2 Name, Role, Value:** visible clickable controls and selected custom controls have Compose semantics tests; dynamic state coverage remains.
- **4.1.3 Status Messages:** selected status messages, including offline barcode scan success/failure, now use polite live-region semantics; app-wide save/error/result announcement review remains.

The matrix below continues to use “Not yet assessed” where evidence is absent. A focused test must not be promoted to a full WCAG pass without checking the complete criterion outcome.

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
| 1.1.1 | Non-text Content | A | Review meaningful images, icons, controls and widget descriptions. | Not yet assessed |
| 1.2.1 | Audio-only and Video-only (Prerecorded) | A | Review app-provided media assets and playback components. | Not applicable — source review found no app-provided prerecorded audio or video content (15 Dec 2026). Reassess if media content is added. |
| 1.2.2 | Captions (Prerecorded) | A | Review prerecorded video with audio. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.2.3 | Audio Description or Media Alternative (Prerecorded) | A | Review prerecorded video content. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.2.4 | Captions (Live) | AA | Review live audiovisual content. | Not applicable — no live audiovisual feature or stream exists in the app (15 Dec 2026). Reassess if one is introduced. |
| 1.2.5 | Audio Description (Prerecorded) | AA | Review prerecorded video content. | Not applicable — no prerecorded video content is shipped (15 Dec 2026). Reassess if media content is added. |
| 1.3.1 | Info and Relationships | A | Inspect labels, groups, headings, tables, forms and semantic relationships. | Not yet assessed |
| 1.3.2 | Meaningful Sequence | A | Verify TalkBack and keyboard reading/focus sequence. | Not yet assessed |
| 1.3.3 | Sensory Characteristics | A | Ensure instructions do not rely only on shape, location, size or sound. | Not yet assessed |
| 1.3.4 | Orientation | AA | Check portrait/landscape behavior and orientation restrictions. | Not yet assessed |
| 1.3.5 | Identify Input Purpose | AA | Review fields that collect personal/user information and input purpose semantics. | Not yet assessed |
| 1.4.1 | Use of Color | A | Check status, warnings, charts and selection cues for non-colour alternatives. | Not yet assessed |
| 1.4.2 | Audio Control | A | Review automatically playing audio and audio controls. | Not applicable — source review found no app audio playback or automatically playing audio (15 Dec 2026). Reassess if audio is introduced. |
| 1.4.3 | Contrast (Minimum) | AA | Extend sampled token tests to actual text and component states across screens. | Not yet assessed |
| 1.4.4 | Resize Text | AA | Verify text scaling, clipping, scrolling and retained functionality at 200%. | Not yet assessed |
| 1.4.5 | Images of Text | AA | Review logos, badges and graphics for text embedded in images. | Not yet assessed |
| 1.4.10 | Reflow | AA | Verify narrow viewport and large-text layouts without two-dimensional scrolling where applicable. | Not yet assessed |
| 1.4.11 | Non-text Contrast | AA | Check control boundaries, focus indicators, icons and meaningful graphical objects. | Not yet assessed |
| 1.4.12 | Text Spacing | AA | Verify user-adjusted line, paragraph, letter and word spacing. | Not yet assessed |
| 1.4.13 | Content on Hover or Focus | AA | Review any hover/focus-triggered supplementary content; confirm applicability for native UI. | Applicability / implementation review pending |
| 2.1.1 | Keyboard | A | Operate all screens, controls, dialogs and navigation without touch. | Not yet assessed |
| 2.1.2 | No Keyboard Trap | A | Verify focus can enter and leave every component and dialog. | Not yet assessed |
| 2.1.4 | Character Key Shortcuts | A | Review single-character keyboard shortcuts. | Not applicable — source review found no single-character keyboard shortcut implementation (15 Dec 2026). Reassess if shortcuts are added. |
| 2.2.1 | Timing Adjustable | A | Review any time limits or timed interactions; local reminder timing is not itself a session timeout. | Not yet assessed |
| 2.2.2 | Pause, Stop, Hide | A | Review moving, blinking, scrolling or auto-updating content. | Not yet assessed |
| 2.3.1 | Three Flashes or Below Threshold | A | Review all visual effects and animated content for flashing. | Not yet assessed |
| 2.4.1 | Bypass Blocks | A | Assess applicability to native screen navigation and repeated content. | Applicability / implementation review pending |
| 2.4.2 | Page Titled | A | Assess equivalent screen/activity identification for native Android. | Applicability / implementation review pending |
| 2.4.3 | Focus Order | A | Verify logical focus order across screens, dialogs and dynamic content. | Not yet assessed |
| 2.4.4 | Link Purpose (In Context) | A | Review repository/contact links and any other actionable links. | Not yet assessed |
| 2.4.5 | Multiple Ways | AA | Assess whether equivalent in-app destinations can be found through more than one method. | Not yet assessed |
| 2.4.6 | Headings and Labels | AA | Review screen titles, section headings, field labels and accessible control names. | Not yet assessed |
| 2.4.7 | Focus Visible | AA | Verify visible focus indication for keyboard and switch navigation. | Not yet assessed |
| 2.4.11 | Focus Not Obscured (Minimum) | AA | Ensure focused controls are not fully hidden by overlays, dialogs or system UI. | Not yet assessed |
| 2.5.1 | Pointer Gestures | A | Review multi-point and path-based gestures; provide single-pointer alternatives. | Not yet assessed |
| 2.5.2 | Pointer Cancellation | A | Verify activation behavior, cancellation and up-event handling. | Not yet assessed |
| 2.5.3 | Label in Name | A | Ensure accessible names contain the visible label text. | Not yet assessed |
| 2.5.4 | Motion Actuation | A | Review motion- or sensor-triggered actions. | Not applicable — source review found no motion/sensor-actuated commands or actions (15 Dec 2026). Reassess if sensor interaction is introduced. |
| 2.5.7 | Dragging Movements | AA | Assess drag-and-drop if/when introduced; provide non-drag alternatives. | Applicability / implementation review pending |
| 2.5.8 | Target Size (Minimum) | AA | Verify applicable 24×24 CSS-pixel equivalent targets or spacing exceptions across controls. | Not yet assessed |
| 3.1.1 | Language of Page | A | Assess locale/language metadata equivalent for the active Android UI. | Not yet assessed |
| 3.1.2 | Language of Parts | AA | Verify mixed-language strings and announcements identify language changes appropriately. | Not yet assessed |
| 3.2.1 | On Focus | A | Ensure focus alone does not unexpectedly change context. | Not yet assessed |
| 3.2.2 | On Input | A | Ensure changing controls does not unexpectedly change context without warning. | Not yet assessed |
| 3.2.3 | Consistent Navigation | AA | Compare navigation order and presentation across app destinations. | Not yet assessed |
| 3.2.4 | Consistent Identification | AA | Verify controls with the same function are identified consistently. | Not yet assessed |
| 3.2.6 | Consistent Help | A | Review availability and placement of help/contact mechanisms. | Not yet assessed |
| 3.3.1 | Error Identification | A | Review validation errors and identify affected fields in text. | Not yet assessed |
| 3.3.2 | Labels or Instructions | A | Verify all input fields and required formats have visible and accessible instructions. | Not yet assessed |
| 3.3.3 | Error Suggestion | AA | Ensure errors provide correction guidance when known. | Not yet assessed |
| 3.3.4 | Error Prevention (Legal, Financial, Data) | AA | Review irreversible changes, financial records, exports, restore and deletion confirmation. | Not yet assessed |
| 3.3.7 | Redundant Entry | A | Check whether users must re-enter information during the same process. | Not yet assessed |
| 3.3.8 | Accessible Authentication (Minimum) | AA | Review authentication flows. | Not applicable — the app has no sign-in, account creation or authentication flow (15 Dec 2026). Reassess if authentication is introduced. |
| 4.1.2 | Name, Role, Value | A | Verify Compose semantics and dynamic states for custom controls. | Not yet assessed |
| 4.1.3 | Status Messages | AA | Verify non-focus-moving announcements for save, error, reminder and result status messages. | Not yet assessed |

### Limited evidence currently present

- **1.1.1 / 1.3.1 / 4.1.2:** selected content descriptions, labelled navigation, grouped toggles and button semantics have source or focused-test evidence; screen-wide and TalkBack review remains.
- **1.4.3:** selected palette combinations have contrast regression tests; full screen/component/state coverage remains.
- **1.4.4:** the in-app 50%–200% text-size control has keyboard adjustment/reset coverage (PR #246) and focused emulator coverage at 200% system text scale for Settings section/action reachability, notification-toggle operation, and slider/reset usability (PR #247; Android build and emulator workflow passed on `3cbf2c58d5738a10b5cdfaf0cec099a8df3a0d5f`). This is limited Settings evidence only; full-app reflow, clipping, layout and task-completion review remain.
- **2.4.6 / 2.5.3:** selected visible labels and interactive-control names have Compose test coverage; full navigation and control inventory remains.
- **2.5.8:** selected navigation and planner targets have dimension tests; all controls and applicable exceptions remain to be assessed.

- **2.1.1 / 2.1.2:** selected Settings language controls, text-size adjustment/reset, legal-dialog launch/dismissal and focus restoration have keyboard instrumentation coverage (PR #246; Android build and emulator workflow passed on `2f4a373b32f43d689a691b75c12c6c39955eb135`). This does not establish complete keyboard-only operation across the application; remaining destinations, dialogs, overlays and escape paths require review.

The next assessment pass must replace each pending disposition with **Pass**, **Fail**, or **Not applicable** plus a concise rationale and evidence reference. Criteria without a valid applicability rationale must remain open.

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

