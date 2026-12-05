# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #29 successful |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened; CI #28 passed |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #29 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #29 passed tests, debug/release assembly, APK verification and artifact upload; release APK remains unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Russian and English listing copy drafted; raster icon, genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |

## Frozen V1 source candidate

- Application source freeze: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`.
- This freeze is for the application source. Release documentation and signing metadata may continue to be updated without changing application behavior.
- Any source change after this point must be justified by a verified release blocker and must pass the full CI workflow before signing.

## Latest verified CI milestone

- [Build Android APK #29](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47514485370) — successful documentation synchronisation build.
- CI #29 completed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, unit tests, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Automated unit coverage: 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Artifact: `DachaMate-Android-29` (26,110,988 bytes); digest: `sha256:0571b7b69479e1e8e6706bad518cc9c481ce623dd5d735283125e1d76de1b41e`.
- CI #29 is a documentation-only build based on the frozen application source. The release APK remains unsigned because signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation.
- RuStore submission requires a signed APK, at least three phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- RuStore moderation submission remains gated on signed APK verification, final store assets/metadata and release checks.
