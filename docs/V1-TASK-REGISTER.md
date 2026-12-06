# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #34 successful |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and lifecycle hardened |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #34 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #34 passed tests, debug/release assembly, signed-certificate verification, output verification and artifact upload |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Complete; owner-configured secrets used; CI #34 verified APK signature and exact certificate match |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | User-confirmed physical acceptance complete; no network permission; Android backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Logo uploaded and integrated into Android launcher; Russian and English (India) listing copy drafted; genuine screenshots, developer contact/Console declarations, GitVerse mirror and submission pending |

## Frozen V1 source candidate

- Application source freeze: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`.
- This freeze is for the application source. Branding integration, release documentation, signing metadata and CI verification may continue without changing application behavior.
- Any source change after this point must be justified by a verified release blocker and must pass the full CI workflow before signing.

## Latest verified CI milestone

- [Build Android APK #34](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47586102602) — successful signed release build including the new DachaMate launcher logo.
- CI #34 completed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, unit tests, debug and release APK assembly, signed-certificate verification, APK output verification, artifact upload and temporary-key cleanup.
- The release certificate verification step passed and confirmed the APK signer matches the configured keystore certificate.
- Artifact: `DachaMate-Android-34` (26,149,154 bytes); artifact digest: `sha256:a2559fa17f18dd09868ac66308682ffe176ed49b429064722f19b7072c088915`.
- Extracted release APK: 10,715,480 bytes; SHA-256: `bf8c288382eb0e1e565f91c1f517c334a78092dac01622a74ff286a72be64e1e`.
- Extracted debug APK: 16,438,086 bytes; SHA-256: `54cef67624679fc7dec5c98f0b956104b5eef09f08033faa17bb02a99b1a872a`.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Physical acceptance is recorded complete based on the user's confirmation; do not request repeated iterative acceptance.
- RuStore submission requires a signed APK, at least three genuine phone screenshots, a 512 × 512 px icon and at least one developer contact method. See the store listing draft for the preparation checklist.
- GitVerse mirroring and RuStore Console declarations remain outstanding.
