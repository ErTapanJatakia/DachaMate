# Build and validation status

## Repository and release candidate

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Frozen application source revision: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`
- Physical acceptance: user-confirmed complete.

## Latest verified GitHub Actions build

- [Build Android APK #31](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47519333143) — successful signed release build.
- CI #31 passed all stages, including `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, signed certificate verification, APK output verification, artifact upload and temporary signing-key cleanup.
- The workflow reported: **Release APK signature verified and matches configured keystore certificate.**
- CI #31 confirmed the configured signing secrets were available and usable; no private signing material was committed to the repository.
- CI #31 is based on the frozen application source revision `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`; the intervening work is CI/release verification and documentation.
- Automated unit coverage includes 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Artifact: `DachaMate-Android-31` (26,117,182 bytes); digest: `sha256:0f2f65670cd9bf538b8a7b1a55a0df4b27026d3f1b27632698c443a52614d6e7`.

## Source and privacy review

- Plant deletion from the Garden screen requires explicit confirmation; the dialog identifies the plant and explains that deletion cannot be undone. Russian and English (India) strings are supplied.
- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- The main content and top app header use a centered maximum content width of 760 dp for wider tablet displays while retaining full-width phone layouts.
- No signing keystore or signing passwords are committed to the repository.

## Signing identity and handling

- Dedicated offline keystore: `DachaMate-Android-App.jks`; alias: `DachaMate-Android-App`.
- Key: RSA 3072; signature algorithm: SHA256withRSA; validity: 10,000 days.
- Certificate identity and GitHub Actions secret names are documented in [docs/SIGNING.md](docs/SIGNING.md).
- The CI workflow verifies the release APK signature and compares the APK certificate SHA-256 digest with the certificate exported from the configured keystore.
- CI #31 passed that comparison. The keystore and passwords remain outside Git.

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

1. Prepare the compliant 512 × 512 px store icon and at least three genuine phone screenshots.
2. Confirm developer contact, category, age rating and required declarations in RuStore Console.
3. Complete GitVerse mirroring and verify the mirror.
4. Perform final release-package/version/metadata review, then submit the signed APK and store assets for RuStore moderation.

The signed artifact from CI #31 passed automated signature and certificate-match verification. Do not regenerate or replace the dedicated signing identity.
