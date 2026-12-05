# Build and validation status

## Repository

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Latest verified source revision: `42018ca439adfd382ae60fc6d40a9ebde231dc9c`

## Verified in GitHub Actions

- Latest verified application build: [Build Android APK #23](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47512874326) — successful.
- CI #22 passed after navigation icon and locale-aware date improvements; CI #23 passed after secondary-text contrast was improved.
- The workflow completed JDK 21 and Android SDK setup, Gradle 9.6.0 setup, `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, APK output verification, artifact upload and temporary signing-key cleanup.
- Automated unit coverage includes 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Recovery validation tests reject empty snapshots and snapshots containing unnamed records; valid complete snapshots are accepted and normalized.
- The Settings recovery action validates a complete, non-empty snapshot before replacing current garden records. The recovery snapshot is retained after restoration.
- Accessibility hardening includes localized visible labels for navigation destinations, decorative icons excluded from duplicate screen-reader announcements, locale-aware date formatting and a secondary text color selected for AA contrast against the app's light surfaces. Compose Material 3 components supply standard interactive sizing; actual visual scaling and assistive-technology behavior remain part of final device acceptance.
- Artifact: `DachaMate-Android-23`; archive digest: `sha256:d7844a40bbfc9e14fbe620d7b6bca4adfa2aa7e7d53c7fbe94c6471829202853`.
- Debug and unsigned release APKs were generated and uploaded. The release APK is not yet suitable for RuStore submission.

## Source and privacy review

- Plant deletion from the Garden screen now requires an explicit confirmation; the dialog identifies the plant and explains that deletion cannot be undone. Russian and English (India) strings are supplied. This source change is pending CI verification.

- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- The main content and top app header use a centered maximum content width of 760 dp, avoiding excessively stretched cards and text on wider tablet displays while retaining full-width phone layouts. Visual behavior still needs physical device acceptance.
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
- RuStore requires the APK to be signed, the first version's package name to be unique, at least three phone screenshots, a 512 × 512 px store icon and at least one developer contact method.
- Tablet screenshots are optional; if submitted as a separate device set, at least three are required.
- Store copy is intentionally limited to implemented V1 functionality. Category and age rating must be selected in the Console based on its available options and questionnaire.
- The launcher vector is present, but a compliant raster store icon and genuine screenshots still need to be prepared.

## Non-blocking CI maintenance notes

- GitHub Actions emitted upstream Node.js 20 deprecation warnings for several actions in earlier runs. These did not fail the workflow; review action versions during release hardening rather than destabilizing the currently verified build chain.

## Remaining release gates

1. Verify CI #24 for the documentation and listing-draft commit.
2. Complete final accessibility review with TalkBack, enlarged font/display scaling and phone/tablet visual acceptance.
3. Provision a dedicated release keystore securely through GitHub Actions secrets; never send key material in chat or commit it.
4. Build a signed release APK and verify its signing certificate/fingerprint.
5. Complete the one consolidated physical phone/tablet acceptance pass.
6. Prepare the compliant store icon and at least three genuine phone screenshots; confirm developer contact and Console declarations.
7. Complete GitVerse mirroring and submit the signed release candidate for RuStore moderation.

Do not treat the current unsigned release APK as suitable for RuStore submission.
