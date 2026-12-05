# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; current build toolchain and CI #28 successful |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened; CI #28 passed |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #28 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #28 passed tests, debug/release assembly, APK verification and artifact upload; release APK remains unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning after V1 source freeze |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | No network permission; backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified; final TalkBack/scaling and device pass pending |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Russian and English listing copy drafted in `docs/store/RUSTORE-LISTING-DRAFT.md`; raster icon, genuine screenshots, contact confirmation, GitVerse mirror and submission pending |

## Latest verified build milestone

- [Build Android APK #28](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47514125407) — successful; verifies the recovery-snapshot lifecycle hardening.
- Source revision: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`.
- All workflow stages passed: JDK 21 and Android SDK setup, Gradle 9.6.0 setup, `:app:testDebugUnitTest`, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Automated unit coverage: 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Recovery snapshot is retained immediately after restoration and cleared on the next ordinary garden save, preventing a stale snapshot from overwriting later edits.
- Artifact: `DachaMate-Android-28` (approximately 26.1 MB archive); digest: `sha256:fa661413d827fc772894ffa2536666f126f48fb6506d2a063583b11d5bbe2dd7`.
- Debug and unsigned release APKs were uploaded. The release APK remains unsigned because release-signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Complete engineering hardening before the single consolidated phone/tablet acceptance pass.
- RuStore requires a signed APK, at least three phone screenshots, a 512 × 512 px icon and at least one developer contact method for the app listing. See the store listing draft for the preparation checklist.
- RuStore moderation submission is gated on signed APK verification, final store assets/metadata and release checks.
