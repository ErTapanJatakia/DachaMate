# DachaMate

**Your garden, close at hand.**

DachaMate is an offline-first Android garden journal designed around the everyday needs of dacha and home gardeners. The first release focuses on practical plant records and a simple watering routine rather than requiring an account, network connection, or subscription.

## V1 functionality

- Add and remove plants.
- Record crop/variety and garden-bed location.
- Set a watering interval from 1 to 60 days.
- View an overview of plants, beds, and watering due.
- Mark a plant as watered and automatically calculate its next watering date.
- View the watering list in due-date order.
- Store garden data locally on the device.
- Restore a preserved garden snapshot after malformed local data is detected.
- Switch between Russian (`ru-RU`, default) and English (India) (`en-IN`).
- Use a responsive Compose layout with labelled navigation and locale-aware watering dates.
- Browse offline bilingual crop guides, companion-planting relationships and plant-health knowledge notes.
- Check another crop against the selected guide, with beneficial, caution or unknown relationship guidance.
- Search offline plant-health notes in English and Russian, including nutrient, root, sunscald, pest and weed topics.
- Keep all garden and household workflows available offline; release builds use network access only for Tracer crash and ANR diagnostics when configured.

Planting and watering guidance is intentionally general. Dates and routines should be adapted to local weather, region, soil, and plant variety.

## Branding

The refreshed DachaMate artwork is maintained in the repository's `branding/` directory and integrated into the Android launcher icon resources. The application manifest references the DachaMate launcher resource. The branding update is included in commit [9bb8e180](https://github.com/ErTapanJatakia/DachaMate/commit/9bb8e1800a5c5a21e1b6b9f1e207161deac4ed8d).

## Android identity

- Application ID: `com.dachamate.app`
- Namespace: `com.dachamate.app`
- Version: `1.0.0` (version code `1`)
- Minimum Android: API 26
- Target Android: API 36
- License: All Rights Reserved

## Build

The project uses Kotlin, Jetpack Compose, Android Gradle Plugin 9.5.0, Gradle 9.6.0, Compose BOM 2025.01.00, Activity Compose 1.10.1, and JDK 21 in CI. Run the repository's **Build Android APK** workflow from the Actions tab to run unit tests and build debug and release APKs.

The latest completed validation is [Build Android APK #341](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48996126029), run against the PR #107 source tree before merge. It passed unit tests, debug/release APK assembly, signed APK certificate verification, output verification and artifact upload. The workflow verified that the release APK certificate matches the configured DachaMate keystore. Artifact `DachaMate-Android-341` digest: `sha256:aa7053e5fc39ea06c79df0909ddce8aad0700ad87a498c0a9150b9941262a84d`. PR #107 was subsequently merged into `main` as `170aa663ca92bdb977a8c0cd1c781716001a2c99`; the post-merge main-branch build is pending.

## Release candidate

The V1 release line remains version `1.0.0`. The current main branch includes the refreshed branding, the interactive companion crop checker and the reconciled offline knowledge expansion. These changes preserve offline operation, English/Russian support, application identity and the existing signing configuration. User-confirmed physical acceptance is recorded as complete. Proposed V1 enhancements remain separate pull requests and are not represented as merged release functionality.

## Signing

DachaMate has its own dedicated signing identity, independent of every other application in the portfolio. Its private keystore must never be committed to Git. See [docs/SIGNING.md](docs/SIGNING.md) for the actual key identity, GitHub Actions secret names and signed-build verification process. CI #341 verified the release APK signature and certificate match for the PR #107 source tree; the post-merge main build is pending.

## Privacy and accessibility

The in-app Settings section includes **How does DachaMate process your Data?** and an **Accessibility Statement**, in English (India) and Russian. The privacy notice explains local app-private storage, plant photos, local notifications and widgets, user-initiated export, unencrypted JSON backups, restore behavior, and deletion boundaries.

DachaMate requests Android `INTERNET` permission solely to support optional Tracer crash and ANR diagnostic delivery in configured release builds; it does not provide an account, remote database or cloud synchronisation. Core garden and household data workflows remain local and usable offline. Accessibility engineering and evidence-based assessment against WCAG 2.2 Level AA are in progress for the native Android V1.0.0 experience. Current work includes navigation semantics and target-size checks, expanded palette contrast regression tests, Garden Planner action semantics, labelled checkbox/toggle semantics and a bilingual home-screen widget description, plus an interactive-control accessible-name scan across the six main tabs. Advisory #69 and APK Build #442 have passed; the expanded emulator run at 200% system text scale is queued. Broader TalkBack, keyboard/switch, focus and screen-wide validation remains in the assessment plan. See [docs/ACCESSIBILITY-AUDIT.md](docs/ACCESSIBILITY-AUDIT.md) for evidence and completion criteria.

## Security

Security reporting instructions are in [SECURITY.md](SECURITY.md). Repository automation, dependency monitoring, secret scanning, CodeQL, and the required GitHub-side security settings are documented in [docs/SECURITY-HARDENING.md](docs/SECURITY-HARDENING.md).

## Local data

Garden and household records and preferences are stored in Android app-private SharedPreferences; plant photos are stored in app-private files. The app does not synchronise data between devices. User-created JSON backups are not encrypted by DachaMate and may include plant photos.

## Ownership

Copyright (c) 2026 Er. Tapan Jatakia. All Rights Reserved. See [LICENSE](LICENSE).


## Crash and ANR diagnostics (Tracer)

Release builds integrate the native Tracer Android SDK (1.6.0) for crash reports, ANR monitoring and crash-free session metrics. The SDK is configured only when both TRACER_APP_TOKEN and TRACER_PLUGIN_TOKEN are present in the build environment. GitHub Actions injects the repository secrets at build time; credentials are never stored in source control. The plugin token is used for release mapping uploads and is not embedded in the APK. Mapping upload retries twice and upload failures are warnings rather than APK-build blockers. Debug variants disable Tracer collection and mapping uploads.

TRACER_SENTRY_DSN is intentionally not consumed by this native Android integration. Tracer documents the Sentry DSN as an alternative transport for platforms without a native Tracer SDK; Android has a native SDK, and enabling both transports would risk duplicate reports. The DSN can remain in GitHub Secrets for a future Sentry-protocol integration if the architecture changes.

Tracer diagnostic events may include technical device/app metadata and crash stack traces. DachaMate does not attach garden records, plant photos, household records, backups or user-entered notes. The bilingual in-app privacy notice describes the diagnostic data and third-party processing. Core garden workflows remain offline-first. See docs/TRACER-INTEGRATION.md.
