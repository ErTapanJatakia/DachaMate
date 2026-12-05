# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #6–#20 successful on corrected mainline |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and retained recovery copy; verified in CI #16–#20 |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #20 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #20 passed tests, debug/release assembly, APK verification and artifact upload; release APK remains unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-15 | Manifest/permission review and consolidated phone/tablet acceptance | Manifest permission baseline reviewed; responsive max-width layout implemented; consolidated device pass pending |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Pending signed release candidate |

## Latest verified build milestone

- [Build Android APK #20](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47512080837) — successful.
- Source revision: `21cb412380543dbbad17059054d199780e5b6667`.
- The workflow completed JDK/SDK setup, Gradle setup, `:app:testDebugUnitTest`, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Automated unit coverage: 13 test methods, including recovery snapshot validation for empty, partially invalid and valid/normalizable snapshots.
- Artifact: `DachaMate-Android-20`; archive digest: `sha256:28a01238971f4bbb372d4ce2ebc82fac3b853fbe8b10677d438ad57b0f709062`.
- The release APK remains unsigned because the four release-signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Complete engineering hardening before the single consolidated phone/tablet acceptance pass.
- RuStore moderation submission is gated on signed APK verification, final store assets/metadata and release checks.
