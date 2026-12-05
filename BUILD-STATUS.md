# Build and validation status

## Repository

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0`
- Source revision: `660d5cfcdf583a22a17b9b67ddbf88b0edfe6323`

## Verified in GitHub Actions

- CI runs #6, #7, #8, #9 and #10 completed successfully.
- Latest run: [Build Android APK #10](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47510144120).
- The latest workflow completed `:app:testDebugUnitTest`, debug APK assembly, release APK assembly, APK output checks and artifact upload.
- Four watering-schedule unit-test methods cover configured intervals, lower/upper interval clamping, and overdue/today/future day calculations.
- Latest artifact: `DachaMate-Android-10`, archive digest `sha256:e17c216ce5724b7bea6fc3aa077c76c0536cb591d9bba7e3e0f2836c615b63c9`.
- The preceding data-recovery commit also built successfully in [run #9](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47510132773).

## Source review

- Russian and English (India) string resources are present with matching identifiers.
- The manifest does not request internet access and automatic Android backup is disabled.
- Garden JSON corruption or invalid blank-name records trigger preservation of the original raw JSON under a separate recovery preference key before the normal load result is returned.
- Stored watering intervals and watering counters are normalized on load/save.
- Language selection is restricted to `ru-RU` and `en-IN`.
- No signing keystore or signing passwords are committed to the repository.

## Known non-blocking CI warnings

- One parallel run could not reserve a Gradle transform cache entry because another job was creating it; the build itself still passed.
- GitHub Actions emitted Node.js 20 deprecation warnings for upstream actions. These did not fail the workflow and will be reviewed as part of CI maintenance.

## Remaining release gates

- Add user-facing data recovery/restore flow and test it before V1 if recovery is to be offered as a supported feature.
- Expand automated tests for data normalization and language selection.
- Provision the dedicated release keystore securely through GitHub Actions secrets; never send key material in chat or commit it.
- Build and verify a signed release APK and its certificate fingerprint.
- Complete the single consolidated physical phone/tablet acceptance pass.
- Prepare final RuStore screenshots, description and store metadata.
- Complete GitVerse mirroring and RuStore moderation submission.

Do not treat the current unsigned release APK as suitable for RuStore submission.
