# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #6–#18 and #20–#23 successful; #19 failed on a corrected import |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and retained recovery copy; verified through CI #23 |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #23 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #23 passed tests, debug/release assembly, APK verification and artifact upload; release APK remains unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | No network permission; backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified; final device pass pending |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Russian and English listing copy drafted in `docs/store/RUSTORE-LISTING-DRAFT.md`; icon/screenshots, contact confirmation, GitVerse mirror and submission pending |

## Latest verified build milestone

- A plant-removal confirmation dialog was added in Russian and English (India) to prevent accidental deletion. This source change is pending CI verification.

- [Build Android APK #23](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47512874326) — successful.
- Source revision: `42018ca439adfd382ae60fc6d40a9ebde231dc9c`.
- The workflow completed JDK/SDK setup, Gradle setup, `:app:testDebugUnitTest`, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Automated unit coverage: 13 test methods, including recovery snapshot validation for empty, partially invalid and valid/normalizable snapshots.
- Accessibility hardening included clear navigation icons with localized labels, locale-aware date presentation and secondary-text contrast improvement. Build verification does not replace the final visual/accessibility acceptance pass.
- Artifact: `DachaMate-Android-23`; archive digest: `sha256:d7844a40bbfc9e14fbe620d7b6bca4adfa2aa7e7d53c7fbe94c6471829202853`.
- The release APK remains unsigned because the four release-signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Complete engineering hardening before the single consolidated phone/tablet acceptance pass.
- RuStore requires a signed APK, at least three phone screenshots, a 512 × 512 px icon and at least one developer contact method for the app listing. See the store listing draft for the preparation checklist.
- RuStore moderation submission is gated on signed APK verification, final store assets/metadata and release checks.
