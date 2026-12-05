# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #6–#16 successful |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, validation failure handling and retained recovery snapshot; build verified in CI #16; recovery-specific automated tests remain |
| DM-12 | Unit-test coverage and regression checks | 10 test methods across watering, plant normalization and language rules; recovery decoder still needs isolated test coverage |
| DM-13 | CI, debug APK and release APK generation | Verified; latest CI #16 passed all configured tasks and artifact upload; release APK is unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-15 | Manifest/permission review and consolidated phone/tablet acceptance | Manifest permission baseline reviewed; one consolidated device pass pending |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Pending release candidate and signed APK |

## Latest verified build milestone

- [Build Android APK #16](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47511205241) — successful.
- Source revision: `15b5fc0a94385e5151c916a20e10977e8e16d7cf`.
- The workflow completed JDK/SDK setup, Gradle setup, `:app:testDebugUnitTest`, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Artifact: `DachaMate-Android-16`; archive digest: `sha256:c089b24669577bb0bea75c74f10894b637f1273b71f618879d714664b18fa4a1`.
- The release APK remains unsigned because the four release-signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Complete engineering hardening before the single consolidated phone/tablet acceptance pass.
- RuStore moderation submission is gated on signed APK verification, final store assets/metadata and release checks.
