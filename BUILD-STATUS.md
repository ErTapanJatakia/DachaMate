# Build and validation status

## Repository

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Latest verified source revision: `21cb412380543dbbad17059054d199780e5b6667`

## Verified in GitHub Actions

- Latest workflow: [Build Android APK #20](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47512080837) — successful.
- Completed steps include JDK 21 and Android SDK setup, Gradle 9.6.0 setup, `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, APK output verification, artifact upload and temporary signing-key cleanup.
- Automated unit coverage includes 13 test methods across watering-schedule boundaries, plant normalization, language rules and recovery snapshot validation.
- Recovery validation tests reject empty snapshots and snapshots containing unnamed records; valid complete snapshots are accepted and normalized.
- The Settings recovery action validates a complete, non-empty snapshot before replacing current garden records. The recovery snapshot is retained after restoration.
- Artifact: `DachaMate-Android-20`; archive digest: `sha256:28a01238971f4bbb372d4ce2ebc82fac3b853fbe8b10677d438ad57b0f709062`.
- Debug and unsigned release APKs were generated and uploaded. The release APK is not yet suitable for RuStore submission.

## Source and privacy review

- Russian and English (India) string resources are present.
- The manifest does not request internet access and Android automatic backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- The main content and top app header use a centered maximum content width of 760 dp, avoiding excessively stretched cards and text on wider tablet displays while retaining full-width phone layouts. Visual behavior still needs physical device acceptance.
- No signing keystore or signing passwords are committed to the repository.

## Non-blocking CI maintenance notes

- GitHub Actions emitted upstream Node.js 20 deprecation warnings for several actions in earlier runs. These did not fail the workflow; review action versions during release hardening rather than destabilizing the currently verified build chain.

## Remaining release gates

1. Complete engineering review of accessibility, touch targets, text scaling, contrast and date presentation.
2. Provision a dedicated release keystore securely through GitHub Actions secrets; never send key material in chat or commit it.
3. Build a signed release APK and verify its signing certificate/fingerprint.
4. Complete the one consolidated physical phone/tablet acceptance pass.
5. Prepare final RuStore screenshots, description and store metadata.
6. Complete GitVerse mirroring and submit the signed release candidate for RuStore moderation.

Do not treat the current unsigned release APK as suitable for RuStore submission.
