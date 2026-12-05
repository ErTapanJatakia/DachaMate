# Build and validation status

## Repository and release candidate

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Frozen application source revision: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`
- Physical acceptance: user-confirmed complete.

## Verified in GitHub Actions

- Latest workflow: [Build Android APK #29](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47514485370) — successful.
- CI #29 passed all stages, including `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, APK output verification, artifact upload and temporary signing-key cleanup.
- CI #29 is a documentation-only build based on the frozen application source revision `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`.
- Automated unit coverage includes 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Recovery validation tests reject empty snapshots and snapshots containing unnamed records; valid complete snapshots are accepted and normalized.
- The Settings recovery action validates a complete, non-empty snapshot before replacing current garden records. The recovery snapshot remains available immediately after restoration, then is cleared on the next ordinary garden save so an obsolete snapshot cannot overwrite later edits.
- Accessibility hardening includes localized visible labels for navigation destinations, decorative icons excluded from duplicate screen-reader announcements, locale-aware date formatting and a secondary text color selected for AA contrast against the app's light surfaces.
- Artifact: `DachaMate-Android-29` (26,110,988 bytes); digest: `sha256:0571b7b69479e1e8e6706bad518cc9c481ce623dd5d735283125e1d76de1b41e`.
- Debug and unsigned release APKs were generated and uploaded. The release APK is not yet suitable for RuStore submission.

## Source and privacy review

- Plant deletion from the Garden screen requires explicit confirmation; the dialog identifies the plant and explains that deletion cannot be undone. Russian and English (India) strings are supplied.
- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- The main content and top app header use a centered maximum content width of 760 dp for wider tablet displays while retaining full-width phone layouts.
- No signing keystore or signing passwords are committed to the repository.

## Toolchain baseline

- Android Gradle Plugin: 9.5.0
- Gradle: 9.6.0
- JDK in CI: 21
- Compile/target SDK: 36
- Compose BOM: 2025.01.00
- Activity Compose: 1.10.1

## RuStore preparation

- Russian and English (India) listing copy is drafted in [docs/store/RUSTORE-LISTING-DRAFT.md](docs/store/RUSTORE-LISTING-DRAFT.md).
- Store media still required: a 512 × 512 px raster icon and at least three genuine phone screenshots.
- Developer contact, category, age rating and Console declarations must be confirmed in RuStore Console.
- Tablet screenshots are optional; if submitted as a separate device set, at least three are required.
- The launcher vector is present, but a compliant raster store icon and genuine screenshots still need to be prepared.

## Remaining release gates

1. Provision the dedicated DachaMate release keystore securely; never send key material in chat or commit it.
2. Configure the four GitHub Actions signing secrets and generate a signed release APK.
3. Verify APK signature, package/version and certificate SHA-256 fingerprint; securely back up the keystore.
4. Prepare the compliant store icon and at least three genuine phone screenshots; confirm developer contact and Console declarations.
5. Complete GitVerse mirroring.
6. Submit the signed release candidate for RuStore moderation.

The current unsigned release APK must not be submitted to RuStore.
