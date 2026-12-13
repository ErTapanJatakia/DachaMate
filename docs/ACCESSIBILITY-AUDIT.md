# DachaMate accessibility assessment plan

## Status

- App version: 1.0.0
- Benchmark: WCAG 2.2 Level AA, applied to relevant native Android user-interface outcomes alongside Android accessibility guidance.
- Current status: assessment not complete; no WCAG conformance or certification claim is made.
- Scope: app navigation, all screens, dialogs, forms, garden planner, status/error messages, settings, privacy/accessibility statements, export/backup/restore and home-screen widget.

## Required manual assessment

- [ ] TalkBack: accessible names, roles, states, reading order, headings and dynamic announcements.
- [ ] Keyboard: complete operation without touch, visible focus, logical focus order and no keyboard traps.
- [ ] Switch access: discoverability and operation of all interactive controls.
- [ ] Contrast: text, controls, focus indicators and meaningful non-text graphics.
- [ ] Text scaling: Android font/display scaling, clipping, truncation and horizontal overflow.
- [ ] Touch targets: size, spacing and avoidance of adjacent accidental activation.
- [ ] Colour: information is not conveyed by colour alone.
- [ ] Reflow/orientation: content remains usable across supported screen sizes and orientations.
- [ ] Forms: persistent labels, instructions, validation, error identification and recovery.
- [ ] Dialogs: focus entry/return, dismissal, scrollability and screen-reader announcement.
- [ ] Widget: meaningful accessibility label and usable actions, or documented limitations.
- [ ] Motion/time: no unnecessary time limits or motion that blocks use.
- [ ] Android Accessibility Scanner/checks: record findings and remediation; automated checks are supplementary only.

## Evidence record

For each test, record device model, Android version, display/font scaling, assistive technology and version, tested screen/flow, steps, result, defect reference and retest result. Include representative small/large screens and both supported app locales.

## Exit criteria for a future AA claim

1. Every applicable WCAG 2.2 A and AA criterion is mapped to native-app behavior or documented as not applicable with rationale.
2. Manual assistive-technology and keyboard/switch testing is completed across the defined scope.
3. All critical and high-severity barriers are remediated and retested.
4. Contrast, scaling, target-size, focus and error handling evidence is recorded.
5. A dated assessment report identifies the assessor, environment, scope, exceptions and known limitations.

A statement, checklist, automated scan or badge alone is not proof of conformance. Do not publish a WCAG AA badge or claim certification unless a competent assessment supports the claim.
