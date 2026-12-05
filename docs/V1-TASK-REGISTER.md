# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI runs #6–#10 pass |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add and remove supported |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; recovery copy is preserved, but no user-facing restore screen yet |
| DM-07 | Watering intervals and due-state calculations | Implemented; interval and date-boundary unit tests pass |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; both resource sets have matching identifiers |
| DM-11 | Unit-test coverage and regression checks | Four watering-schedule test methods currently included; broader data/language tests remain |
| DM-12 | CI, debug APK and release APK generation | Verified by CI runs #6–#10; release output is currently unsigned |
| DM-13 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-14 | Manifest/permission review, consolidated device acceptance, store assets, GitVerse mirror and RuStore moderation submission | Permission baseline reviewed; remaining release tasks pending |

## Latest verified build milestone

- [Build Android APK #10](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47510144120) — successful.
- Source revision: `660d5cfcdf583a22a17b9b67ddbf88b0edfe6323`.
- The build ran `:app:testDebugUnitTest`, `:app:assembleDebug` and `:app:assembleRelease`; APK output verification and artifact upload succeeded.
- Artifact: `DachaMate-Android-10`; SHA-256 archive digest: `e17c216ce5724b7bea6fc3aa077c76c0536cb591d9bba7e3e0f2836c615b63c9`.
- The release APK remains unsigned because the four release-signing secrets are not configured.
- The prior data-recovery change was also built successfully in [run #9](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47510132773).

## Release controls

- Do not commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the successful Android build toolchain stable unless a verified defect requires a change.
- Complete one consolidated phone/tablet acceptance pass after engineering hardening.
- Submit to RuStore moderation only after signed APK and store-package checks pass.
