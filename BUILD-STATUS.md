# Build and validation status

## Repository and release candidate

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Latest branding/build revision: `92e5ce38a82adbb461f980ae7eea600fc2089b4e`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Frozen application source revision: `58c28aa034cf7eaf77d0ed3570100d1fb436dd0b`
- Physical acceptance: user-confirmed complete.

## Latest verified GitHub Actions build

- [Build Android APK #34](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47586102602) — successful signed release build including the new launcher logo.
- CI #34 passed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, unit tests, debug and release APK assembly, signed certificate verification, APK output verification, artifact upload and temporary signing-key cleanup.
- The workflow's release-signature verification step passed and confirmed the APK signer matches the certificate exported from the configured keystore.
- No signing keystore or signing passwords were committed to the repository.
- Artifact: `DachaMate-Android-34`, 26,149,154 bytes; artifact digest: `sha256:a2559fa17f18dd09868ac66308682ffe176ed49b429064722f19b7072c088915`.
- Extracted release APK: `app-release.apk`, 10,715,480 bytes; SHA-256: `bf8c288382eb0e1e565f91c1f517c334a78092dac01622a74ff286a72be64e1e`.
- Extracted debug APK: `app-debug.apk`, 16,438,086 bytes; SHA-256: `54cef67624679fc7dec5c98f0b956104b5eef09f08033faa17bb02a99b1a872a`.
- Automated unit coverage: 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.

## Source and privacy review

- Plant deletion from the Garden screen requires explicit confirmation; the dialog identifies the plant and explains that deletion cannot be undone. Russian and English (India) strings are supplied.
- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- The main content and top app header use a centered maximum content width of 760 dp for wider tablet displays while retaining full-width phone layouts.
- No signing keystore or signing passwords are committed to the repository.

## Branding

- Approved user-supplied 512 × 512 logo: `assets/branding/dachamate-logo-512.webp`.
- Android launcher resource: `app/src/main/res/mipmap-nodpi/dachamate_logo.webp`.
- Manifest launcher icon reference is integrated; CI #34 compiled the branded app successfully.

## Signing identity and handling

- Dedicated offline keystore: `DachaMate-Android-App.jks`; alias: `DachaMate-Android-App`.
- Key: RSA 3072; signature algorithm: SHA256withRSA; validity: 10,000 days.
- Certificate identity and GitHub Actions secret names are documented in [docs/SIGNING.md](docs/SIGNING.md).
- The CI workflow verifies the release APK signature and compares the APK certificate SHA-256 digest with the certificate exported from the configured keystore.
- CI #34 passed that comparison. The keystore and passwords remain outside Git.

## Toolchain baseline

- Android Gradle Plugin: 9.5.0
- Gradle: 9.6.0
- JDK in CI: 21
- Compile/target SDK: 36
- Compose BOM: 2025.01.00
- Activity Compose: 1.10.1

## RuStore preparation

- Russian and English (India) listing copy is drafted in [docs/store/RUSTORE-LISTING-DRAFT.md](docs/store/RUSTORE-LISTING-DRAFT.md).
- Approved 512 × 512 logo is now committed and integrated into the Android launcher. The listing draft still needs a store-compliant PNG/JPG export if RuStore does not accept WebP.
- At least three genuine phone screenshots remain required.
- Developer contact, category, age rating and Console declarations must be confirmed in RuStore Console.
- Tablet screenshots are optional; if submitted as a separate device set, at least three are required.

## Remaining release gates

1. Prepare the store icon in an accepted PNG/JPG format and capture at least three genuine phone screenshots.
2. Confirm developer contact, category, age rating and required declarations in RuStore Console.
3. Complete GitVerse mirroring and verify the mirror.
4. Perform final release-package/version/metadata review, then submit the signed APK and store assets for RuStore moderation.

The signed artifact from CI #34 passed automated signature and certificate-match verification. Do not regenerate or replace the dedicated signing identity.
