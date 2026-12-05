# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore moderation submission  
**Version:** `1.0.0`  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified; CI #6–#18 and #20–#26 successful; #19 failed on a corrected import |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard and summary metrics | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented; add/remove supported with confirmation before deletion |
| DM-06 | Local plant-record persistence and malformed-data recovery copy | Implemented; original raw JSON is preserved before invalid data is filtered |
| DM-07 | Watering intervals and due-state calculations | Implemented; boundary and overdue/today/future calculations covered by unit tests |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; language whitelist and fallback covered by unit tests |
| DM-11 | In-app recovery restore flow | Implemented; confirmation, complete-snapshot validation and recovery-copy lifecycle hardened; verified through latest CI |
| DM-12 | Unit-test coverage and regression checks | 13 test methods across watering, plant normalization, language rules and recovery snapshot validation; CI #26 passed |
| DM-13 | CI, debug APK and release APK generation | Verified; CI #26 passed tests, debug/release assembly, APK verification and artifact upload; release APK remains unsigned |
| DM-14 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-15 | Manifest/permission review, accessibility and consolidated phone/tablet acceptance | No network permission; backup disabled; labelled navigation, locale-aware dates, secondary-text contrast and destructive-action confirmation build-verified; final device pass pending |
| DM-16 | Store assets, listing metadata, GitVerse mirror and RuStore moderation submission | Russian and English listing copy drafted in `docs/store/RUSTORE-LISTING-DRAFT.md`; icon/screenshots, contact confirmation, GitVerse mirror and submission pending |

## Latest verified build milestone

- [Build Android APK #27](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47513820981) — successful documentation synchronisation build.
- [Build Android APK #26](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47513508492) — successful.
- Source revision: `020baddbc26b28826f946c16b4bc3c176acbfba8`.
- The workflow completed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, `:app:testDebugUnitTest`, debug and release APK assembly, APK output verification, artifact upload and temporary-key cleanup.
- Automated unit coverage: 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- The latest UX change adds a Russian/English confirmation dialog before plant deletion; the dialog identifies the plant and warns that deletion cannot be undone.
- Accessibility hardening includes localized navigation labels, locale-aware dates and improved secondary-text contrast. Build verification does not replace final visual/accessibility acceptance.
- Artifact: `DachaMate-Android-26` (26.1 MB archive); digest: `sha256:5d059f9c9c99b04afe52e3c3c6f8b65dda69c6222df96861d80e62142a060dc0`.
- The debug APK and unsigned release APK were uploaded. The release APK remains unsigned because release-signing secrets are not configured.

## Release controls

- Never commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the verified Android build toolchain stable unless a reproducible defect requires a change.
- Complete engineering hardening before the single consolidated phone/tablet acceptance pass.
- RuStore requires a signed APK, at least three phone screenshots, a 512 × 512 px icon and at least one developer contact method for the app listing. See the store listing draft for the preparation checklist.
- RuStore moderation submission is gated on signed APK verification, final store assets/metadata and release checks.
