# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #61 successful after nullable SharedPreferences correction |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened |
| DM-12 | Unit-test coverage and regression checks | Expanded regression suite covering gardens, lifecycle, care journal, plant library, seed bank, zones, calendar, reminders, soil, harvest, household records, tasks, finance, backup validation and recurring care reminders; CI #60 and #61 passed |
| DM-13 | CI, debug APK and release APK generation | CI #61 passed tests, debug/release assembly, signed-certificate verification, output verification and artifact upload |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | CI #61 verified APK signature and exact certificate match using owner-configured secrets |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Logo uploaded and integrated into Android launcher; Russian and English (India) listing copy drafted; genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |

## Active V1 feature expansion

- The application source is actively evolving under the user's instruction to expand DachaMate before RuStore publication.
- All new functionality remains part of V1. Do not label upcoming work V2 or change the release identity.
- Keep application version `1.0.0` and package ID `com.dachamate.app` unless the user explicitly authorizes a change.
- Preserve existing plant/garden data with backward-compatible defaults and validated local migrations.
- The master feature inventory is maintained in [FEATURE-REGISTER.md](FEATURE-REGISTER.md).

## Latest verified CI milestone

- [Build Android APK #61](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48237099174) — successful signed release build after PR #21.
- CI #61 completed unit tests, debug and release APK assembly, release-certificate verification, APK output verification and artifact upload.
- Artifact: `DachaMate-Android-61` (26,771,364 bytes); digest: `sha256:4cd49d1fabecb8be011286b9da028ea66c2a2b58d608693a2cea6c7ebf428054`.
- CI #61 head commit: `c9f82355a6bb8fd2c4537f1decad9f3f45401a0d`.
- [PR validation #60](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48237090640) — successful on the final care-reminder branch commit; tests, APK assembly and signing verification all passed.
- CI #56's nullable SharedPreferences compile errors were corrected; subsequent PR and main builds passed.
- A further compatibility patch is in progress to keep schema-1 backup files restorable after the backup format advances to schema 2.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation; do not request repeated iterative acceptance.
- RuStore submission requires a signed APK, at least three genuine phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
