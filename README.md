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
- Work offline; the application requests no network permission.

Planting and watering guidance is intentionally general. Dates and routines should be adapted to local weather, region, soil, and plant variety.

## Android identity

- Application ID: `com.dachamate.app`
- Namespace: `com.dachamate.app`
- Version: `1.0.0` (version code `1`)
- Minimum Android: API 26
- Target Android: API 36
- License: All Rights Reserved

## Build

The project uses Kotlin, Jetpack Compose, Android Gradle Plugin 9.5.0, Gradle 9.6.0, Compose BOM 2025.01.00, Activity Compose 1.10.1, and JDK 21 in CI. Run the repository's **Build Android APK** workflow from the Actions tab to run unit tests and build debug and release APKs.

The latest verified workflow is [Build Android APK #31](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47519333143). It passed unit tests, debug/release APK assembly, signed APK certificate verification, output verification and artifact upload. The workflow verified that the release APK certificate matches the configured DachaMate keystore. Artifact `DachaMate-Android-31` digest: `sha256:0f2f65670cd9bf538b8a7b1a55a0df4b27026d3f1b27632698c443a52614d6e7`.

## Release candidate

The application source candidate is frozen at `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`. Subsequent commits are release documentation/metadata or CI verification only unless a verified release blocker requires a source correction. User-confirmed physical acceptance is recorded as complete.

## Signing

DachaMate has its own dedicated signing identity, independent of every other application in the portfolio. Its private keystore must never be committed to Git. See [docs/SIGNING.md](docs/SIGNING.md) for the actual key identity, GitHub Actions secret names and signed-build verification process. CI #31 verified the release APK signature and certificate match.

## Local data

Plant records and the language preference are stored locally in Android app-private preferences. This initial release does not synchronise data between devices and does not include cloud backup or accounts.

## Ownership

Copyright (c) 2026 Er. Tapan Jatakia. All Rights Reserved. See [LICENSE](LICENSE).
