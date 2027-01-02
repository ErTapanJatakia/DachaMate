# DachaMate Accessibility Statement

**Application:** DachaMate for Android  
**Application ID:** `com.dachamate.app`  
**Current version line:** `1.0.0`  
**Assessment target:** Web Content Accessibility Guidelines (WCAG) 2.2 Level AA, interpreted for applicable native Android user-interface outcomes.

## Our commitment

DachaMate aims to make garden planning and record-keeping usable by people with a range of abilities, preferences and assistive technologies. Accessibility is treated as an ongoing engineering and verification responsibility across navigation, forms, reminders, dialogs, garden-planning controls, local widgets and content.

WCAG 2.2 Level AA is the project's **assessment target**. It is not a statement of independent certification, completed conformance or endorsement by the W3C or another certification body. Native Android controls and platform behaviour are assessed against equivalent applicable outcomes; criteria that do not apply to the current application must be documented with a reason.

## Accessibility work in the application

The project includes or is engineering:

- Localised English (India) and Russian user-interface content.
- Compose accessibility semantics for navigation, buttons, selection controls, checkboxes and other interactive elements.
- Accessible names and state information for important controls.
- Minimum interactive target-size checks and focus behaviour.
- Text-size controls and system text scaling, with layout/reflow testing.
- Contrast regression tests for selected application colour tokens.
- Accessibility descriptions for the garden overview widget.
- Keyboard, switch-access and TalkBack review of representative workflows.

The detailed implementation evidence, test results, applicability decisions and outstanding work are maintained in [docs/ACCESSIBILITY-AUDIT.md](docs/ACCESSIBILITY-AUDIT.md).

## Current assessment status

The project owner has completed manual TalkBack and switch-access assessment. This is recorded as owner-performed testing, not independent certification. Automated emulator instrumentation and remediation of keyboard focus, control semantics, dialog behaviour, large-text layout and related regressions remain in progress.

The assessment record must be read for the exact test scope and result. A passing unit test, build, isolated control test or workflow wrapper is not evidence that the entire application conforms to WCAG 2.2 AA.

Latest verification snapshot (1 January 2027): Build Android APK #1323 passed APK v2 signature verification against the configured production certificate, artifact upload and release provenance attestation. Release APK SHA-256: `f3246a3e1853e388dede3ea220713315a97a7394ce5415cafbd84233af5abc06` (20,284,502 bytes). Signer certificate SHA-256: `895fca466c0013ddb235369d4ced63c2df6cb5fef75bdc6d22336948eaa1d6b0`. Accessibility Runtime Tests #538 passed 76 instrumentation tests with zero failures, errors or skips. Six narrow-viewport screenshots at 320dp / 200% system font scale passed the screenshot quality gate and were visually inspected without a known system/Quickstep unresponsive overlay. The compact navigation and main-content reflow have focused evidence; horizontally scrollable secondary rows and representative content-heavy screens still need review. The full accessibility assessment remains in progress; no WCAG 2.2 AA conformance claim is made.

## Known limitations and ongoing work

Accessibility is not yet declared fully conformant. The remaining assessment includes, as applicable:

- Screen-by-screen review of text and non-text contrast, focus indicators and status cues.
- Text resizing, display scaling, spacing, narrow layouts, scrolling and reflow.
- Keyboard and switch operation, focus order, focus visibility and dialog focus restoration.
- TalkBack reading order, accessible names, roles, states, grouping and dynamic announcements.
- Form instructions, validation, error identification and recovery.
- Representative Android versions, locales and device configurations.
- Criterion-by-criterion mapping of applicable WCAG 2.2 Level A and AA success criteria to evidence-backed dispositions.

## Feedback and accessibility barriers

If you encounter an accessibility barrier, please open a GitHub issue:

[Report an accessibility issue](https://github.com/ErTapanJatakia/DachaMate/issues)

Please include, where possible:

- DachaMate version or commit.
- Android version and device model.
- Assistive technology and version (for example, TalkBack or switch access).
- App language, text/display scale and relevant settings.
- The screen and steps where the barrier occurs.
- What you expected and what happened.

Do not include personal garden records, private backups, passwords or security-sensitive information. For exploitable security issues, use [private vulnerability reporting](https://github.com/ErTapanJatakia/DachaMate/security/advisories/new) instead.

We will review feedback and prioritise barriers based on severity, impact and feasibility. We cannot promise a fixed response time.

## Scope and update policy

This statement covers the DachaMate Android application and its repository-maintained documentation. It is updated as implementation and assessment evidence changes. The detailed audit register is the authoritative source for test-level status; this statement is a high-level public summary.

Last reviewed: 1 January 2027.


## Verification status update — 2 January 2027

The latest main-branch Accessibility Runtime Tests #598 passed 161 test executions across 25 JUnit reports, with zero failures, errors or skips. Coverage includes Garden Planner accessibility, navigation, settings/dialogs, backup/restore rollback, export recovery, offline barcode decoding, narrow-viewport large-text reflow and four configured phone/tablet system-bar emulator profiles. The detailed test record is maintained in [docs/ACCESSIBILITY-AUDIT.md](docs/ACCESSIBILITY-AUDIT.md).

This passing suite is bounded automated evidence. The app-wide criterion-by-criterion assessment and representative rendered review of content-heavy screens, contrast/focus states and form/error/status messaging remain in progress. The owner's TalkBack and Switch Access assessments are complete. DachaMate does not currently claim WCAG 2.2 AA conformance or universal physical-device compatibility.

Last reviewed: 2 January 2027.
