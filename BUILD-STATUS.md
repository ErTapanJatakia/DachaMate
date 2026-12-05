# Build and validation status

## Repository

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Latest source revision: `15b5fc0a94385e5151c916a20e10977e8e16d7cf`

## Verified in GitHub Actions

- Latest workflow: [Build Android APK #16](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47511205241) — successful.
- Completed steps include JDK 21 and Android SDK setup, Gradle 9.6.0 setup, `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, APK output verification, artifact upload and temporary signing-key cleanup.
- Automated unit coverage currently includes 10 test methods across watering-schedule boundaries, plant normalization and language rules.
- The latest change adds a user-facing recovery flow in Settings: the user can review a warning and restore a complete, non-empty, valid recovery snapshot. The recovery snapshot is retained after restore.
- Recovery UI and resource changes compiled and packaged successfully in CI #16. Recovery-specific automated tests are not yet present.
- Artifact: `DachaMate-Android-16`; archive digest: `sha256:c089b24669577bb0bea75c74f10894b637f1273b71f618879d714664b18fa4a1`.
- Debug and unsigned release APKs were generated and uploaded. The release APK is not yet suitable for RuStore submission.

## Source and privacy review

- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- The Settings recovery action validates that the saved snapshot is non-empty and every restored plant has a non-blank name before replacing current records.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- No signing keystore or signing passwords are committed to the repository.

## Non-blocking CI maintenance notes

- GitHub Actions emitted upstream Node.js 20 deprecation warnings for several actions. These did not fail the workflow; review action versions during release hardening rather than destabilizing the currently verified build chain.

## Remaining release gates

1. Isolate recovery snapshot parsing/validation so it can receive automated tests for malformed, empty, partially invalid and valid recovery data.
2. Complete UI/accessibility and phone/tablet layout review.
3. Provision a dedicated release keystore securely through GitHub Actions secrets; never send key material in chat or commit it.
4. Build a signed release APK and verify its signing certificate/fingerprint.
5. Complete the one consolidated physical phone/tablet acceptance pass.
6. Prepare final RuStore screenshots, description and store metadata.
7. Complete GitVerse mirroring and submit the signed release candidate for RuStore moderation.

Do not treat the current unsigned release APK as suitable for RuStore submission.
