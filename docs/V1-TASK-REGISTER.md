# DachaMate V1 task register

**Application ID:** `com.dachamate.app`  
**Release target:** RuStore  
**Supported locales:** Russian (`ru-RU`, default) and English (India) (`en-IN`)  
**Product model:** Offline-first; garden records are stored locally.

| ID | Deliverable | State |
|---|---|---|
| DM-01 | Repository bootstrap and Android project scaffold | Complete |
| DM-02 | Android SDK, Gradle and Kotlin build configuration | Verified by successful CI run #6 |
| DM-03 | Permanent application ID and version 1.0.0 | Implemented |
| DM-04 | Garden overview dashboard | Implemented |
| DM-05 | Plant records, varieties and bed labels | Implemented |
| DM-06 | Local plant-record persistence | Implemented; source audit ongoing |
| DM-07 | Watering intervals and due-state calculations | Implemented; unit tests pass |
| DM-08 | Mark-watered action and watering history counter | Implemented |
| DM-09 | Russian default localisation | Implemented |
| DM-10 | English (India) localisation and language persistence | Implemented; source audit ongoing |
| DM-11 | Unit-test coverage and regression checks | Initial tests pass; coverage expansion pending |
| DM-12 | CI, debug APK and release APK generation | Successful CI run #6; release APK currently unsigned |
| DM-13 | Dedicated release keystore, signed APK and certificate verification | Pending secure key provisioning |
| DM-14 | Manifest/permission review, consolidated device acceptance, store assets, GitVerse mirror and RuStore moderation submission | In progress / pending prerequisites |

## Verified build milestone

- Successful workflow: [Build Android APK #6](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47508313925)
- Successful source revision: `63f36ba5ae54dea266f1e64c3d4885e1a69fe01b`
- Debug APK and unsigned release APK were generated and uploaded.
- Unit-test task completed successfully.
- Release signing secrets were not configured at the time of the build; the release APK is not suitable for RuStore submission.

## Release controls

- Do not commit keystores, private keys, passwords or Base64-encoded signing material.
- Keep the successful Android build toolchain stable unless a verified defect requires a change.
- Complete one consolidated phone/tablet acceptance pass after engineering hardening.
- Submit to RuStore moderation only after signed APK and store-package checks pass.
