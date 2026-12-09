# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | CI #55 successful; CI #56 failed on nullable SharedPreferences values; type handling corrected in active PR |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened |
| DM-12 | Unit-test coverage and regression checks | Expanded regression suite covering gardens, lifecycle, care journal, plant library, seed bank, zones, calendar, reminders, soil, harvest, household records, tasks, finance, backup validation and recurring care reminders; CI #56 compilation failure under repair |
| DM-13 | CI, debug APK and release APK generation | CI #55 passed tests, debug/release assembly and signing verification; CI #56 failed at Kotlin compilation; corrected source awaiting next main-branch CI |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | CI #54 verified APK signature and exact certificate match using owner-configured secrets |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Logo uploaded and integrated into Android launcher; Russian and English (India) listing copy drafted; genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |

## Active V1 feature expansion

- The application source is actively evolving under the user's instruction to expand DachaMate before RuStore publication.
- All new functionality remains part of V1. Do not label upcoming work V2 or change the release identity.
- Keep application version `1.0.0` and package ID `com.dachamate.app` unless the user explicitly authorizes a change.
- Preserve existing plant/garden data with backward-compatible defaults and validated local migrations.
- The master feature inventory is maintained in [FEATURE-REGISTER.md](FEATURE-REGISTER.md).

## Latest verified CI milestone

- [Build Android APK #55](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48235406119) — latest fully successful signed release build before the full backup/restore merge.
- CI #55 completed unit tests, debug/release assembly, release-certificate verification, APK output verification and artifact upload.
- [Build Android APK #56](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48236204983) — failed during Kotlin compilation in `GardenBackupStore.kt`.
- Root cause: nullable values from `SharedPreferences.all` were passed to non-null encoder/snapshot map types.
- Remediation: skip impossible null preference values during encoding and build a non-null rollback snapshot; fix is included in the active care-reminder branch.
- Next merged batch must trigger a fresh full workflow. Do not treat CI #56 as a passing build.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation; do not request repeated iterative acceptance.
- RuStore submission requires a signed APK, at least three genuine phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
