<div align="center">

<img src="assets/branding/DachaMate_Logo.png" alt="DachaMate logo" width="220" />

# DachaMate

### Your garden, close at hand.

**An offline-first garden and dacha companion for Android.**

[Features](#what-dachamate-helps-you-do) · [Privacy](#offline-first-by-design) · [Accessibility](ACCESSIBILITY.md) · [Security](SECURITY.md) · [Contributing](CONTRIBUTING.md)

</div>

---

DachaMate brings everyday garden management into one practical Android app. Keep track of gardens, beds and zones; plan plant placement; maintain crop and care records; organise watering and maintenance; and consult a bilingual offline gardening knowledge library.

It is designed for dacha owners and home gardeners who want useful records on their own device without depending on an account or continuous internet access.

> **Project status:** Android application under active development and release-readiness verification. A successful build or an open pull request is not, by itself, a release approval. See [BUILD-STATUS.md](BUILD-STATUS.md) and the [release-readiness notes](docs/RELEASE-READINESS-STATUS-2026-12-24.md) for engineering status.

## What DachaMate helps you do

### 🌱 Organise your gardens
- Maintain multiple gardens and their zones.
- Keep plant records, crop varieties, bed/zone placement and plant photographs.
- Use the visual 10 × 10 Garden Planner to assign and position plants within a zone.
- Record planting and lifecycle events, including sowing, growth stages and harvest-related information.

### 💧 Keep care routines on track
- Set plant watering intervals and mark watering as completed.
- Review due watering tasks and local reminders.
- Maintain recurring equipment-maintenance tasks and service history.
- Record soil profiles, inspections and garden infrastructure information.

### 🌾 Make informed growing decisions
- Browse the bundled crop and growing-guide library in English and Russian.
- Check companion-plant relationships, including beneficial, caution and unknown pairings.
- Review crop-rotation guidance and planting/lifecycle information.
- Search offline plant-health knowledge notes covering common nutrient, root, sun, pest and weed topics.

### 🧺 Track the wider garden
- Record harvested produce and inventory quantities.
- Maintain preservation records for methods such as freezing, drying and pickling.
- Track gardening expenditure and compare selected production/yield records.
- Keep greenhouse and irrigation information alongside the relevant garden.

Feature availability is tracked in the [master feature register](docs/FEATURE-REGISTER.md). Some expanded workflows are still undergoing integration, runtime verification or release acceptance; the register and release-status notes distinguish those from completed work.

## Offline-first by design

- Garden and household records are stored locally in Android app-private storage.
- DachaMate does not require an account and does not provide cloud synchronisation.
- Core garden workflows are designed to remain available without a network connection.
- User-initiated JSON backups/exports are separate files; **they are not encrypted by DachaMate** and may contain plant photographs. Store and share them carefully.
- Android automatic app backup is disabled in the application manifest.

### A clear note about diagnostics

The Android manifest includes the `INTERNET` permission for the optional Tracer crash and ANR diagnostics integration. Tracer collection is configured for release builds only when the required build credentials are supplied; debug builds disable collection. Diagnostic events may include technical device/app metadata and crash stack traces. DachaMate does not intentionally attach garden records, plant photographs, household records, backup files or user-entered notes to those events. See [Tracer integration and privacy boundaries](docs/TRACER-INTEGRATION.md) and the in-app privacy notice.

## Accessibility

Accessibility is an active engineering and assessment workstream, not a marketing certification claim. The project uses **WCAG 2.2 Level AA as an assessment target** for applicable native Android outcomes. TalkBack and switch-access assessment has been completed by the project owner; automated emulator tests and remaining focus, semantics, scaling and reflow issues continue to be addressed.

No independent WCAG certification or blanket conformance claim is made. Read the [DachaMate Accessibility Statement](ACCESSIBILITY.md) and the detailed [accessibility audit and evidence register](docs/ACCESSIBILITY-AUDIT.md).

## Languages

- Russian (`ru-RU`) — default application locale.
- English (India) (`en-IN`).

Gardening guidance is general information. Adjust planting dates, watering and care to local climate, soil, microclimate and cultivar requirements.

## Android project

| Item | Value |
|---|---|
| Application ID / namespace | `com.dachamate.app` |
| Current version line | `1.0.0` (version code 1) |
| Minimum Android version | Android 8.0 / API 26 |
| Compile SDK | API 36 |
| Target SDK | API 36 |
| Main technology | Kotlin, Jetpack Compose, Material 3 |
| Build system | Gradle / Android Gradle Plugin |
| JVM target | Java 17 |

## Build and test

You need a compatible JDK and Android SDK installation to build locally. The repository includes the Gradle wrapper.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

The release variant is signed only when the dedicated DachaMate signing configuration is supplied to the build. A locally assembled unsigned release APK is not a distributable release candidate. See [Android release signing](docs/SIGNING.md).

GitHub Actions provides the project build, security analysis and Android emulator accessibility workflows. Inspect the actual job results and test reports; a workflow wrapper marked successful does not replace review of the underlying instrumentation XML reports. Pull-request builds intentionally do not receive production signing secrets.

## Repository guide

| Path | Purpose |
|---|---|
| `app/` | Android application source, resources and tests |
| `assets/branding/` | DachaMate logo and project accessibility artwork |
| `docs/FEATURE-REGISTER.md` | Feature scope and implementation register |
| `docs/ACCESSIBILITY-AUDIT.md` | WCAG 2.2 A/AA assessment worklist and evidence |
| `docs/SECURITY-HARDENING.md` | Repository and CI security controls |
| `docs/SIGNING.md` | Dedicated Android release-signing process |
| `docs/TRACER-INTEGRATION.md` | Optional crash/ANR diagnostics and privacy boundary |
| `BUILD-STATUS.md` | Build and engineering status |
| `CHANGELOG.md` | Project change history |

## Project policies

- [License — All Rights Reserved](LICENSE)
- [Security Policy](SECURITY.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Accessibility Statement](ACCESSIBILITY.md)

## Reporting a security issue

Please do not publish exploitable vulnerability details in public issues. Use [GitHub private vulnerability reporting](https://github.com/ErTapanJatakia/DachaMate/security/advisories/new) and follow [SECURITY.md](SECURITY.md).

## Ownership

Copyright © 2026 Er. Tapan Jatakia. All rights reserved. DachaMate is proprietary software; public availability of this repository does not grant a licence to reuse or redistribute its code, artwork or documentation. See [LICENSE](LICENSE).

---

<div align="center">

**DachaMate — thoughtful tools for a well-kept garden.**

</div>
