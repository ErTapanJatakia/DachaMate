# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #31 successful |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened; CI #31 passed |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #31 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #31 passed tests, debug/release assembly, signed-certificate verification, output verification and artifact upload |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Complete; owner-configured secrets used; CI #31 verified APK signature and exact certificate match |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Russian and English (India) listing copy drafted; raster icon, genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |

## Frozen V1 source candidate

- Application source freeze: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`.
- This freeze is for the application source. Release documentation, signing metadata and CI verification may continue to be updated without changing application behavior.
- Any source change after this point must be justified by a verified release blocker and must pass the full CI workflow before signing.

## Latest verified CI milestone

- [Build Android APK #31](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47519333143) — successful signed release build.
- CI #31 completed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, unit tests, debug and release APK assembly, signed-certificate verification, APK output verification, artifact upload and temporary-key cleanup.
- The certificate verification step confirmed that the APK signer SHA-256 digest matches the certificate exported from the configured keystore.
- Automated unit coverage: 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Artifact: `DachaMate-Android-31` (26,117,182 bytes); digest: `sha256:0f2f65670cd9bf538b8a7b1a55a0df4b27026d3f1b27632698c443a52614d6e7`.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation.
- RuStore submission requires a signed APK, at least three phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
