# DachaMate V1 build and validation status

## Repository and release candidate

- GitHub repository: `ErTapanJatakia/DachaMate`
- Default branch: `main`
- Latest main commit: `241441e38e2afe6450efb42999d8b977c0d58ff5`
- Application ID: `com.dachamate.app`
- Release version: `1.0.0` (V1; do not advance until the user confirms RuStore upload)
- Supported locales: Russian (`ru-RU`, default) and English (India) (`en-IN`)
- Product model: offline-first; no network permission, paid APIs or paid runtime services.
- Physical acceptance for the pre-widget app baseline: user-confirmed complete. The new launcher widget has automated build/unit-test coverage but has not received a separate physical launcher-placement check.

## Latest verified GitHub Actions builds

- [PR #38 validation — Build Android APK #122](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48284548587) — successful unit tests, debug/release APK assembly, release-certificate verification, APK output verification and artifact upload.
- [Main — Build Android APK #123](https://github.com/ErTapanJatakia/DachaMate/actions/runs/48284963740) — successful post-merge validation of the same stages on commit `241441e38e2afe6450efb42999d8b977c0d58ff5`.
- Main artifact: `DachaMate-Android-123`, 27,146,318 bytes.
- GitHub artifact archive digest: `sha256:22f088606829daa8de7e281c2dec0b4bed24b3a25572fc14e18a987a7efd79f5`.
- Artifact expiry: 2026-12-16.
- The workflow also runs temporary signing-key cleanup after validation. No keystore, private key or signing password is committed.

## V1 feature additions in the latest batch

PR #38 added:
- A resizable Android home-screen widget for the selected garden.
- Watering due/overdue count, care reminders due/overdue count, and next watering plant/date.
- Widget refresh on app resume, selected-garden changes, plant saves and care-reminder saves, plus the Android widget host's 30-minute refresh interval.
- Six independent notification categories: watering, fertilising, pruning, pest checks, harvest checks and custom care.
- Persisted category preferences in the existing `dachamate_settings` store. Existing installations default to all categories enabled.
- Disabled categories cancel their pending alarms; receiver-side checks prevent a disabled care reminder from posting or advancing if an alarm races with a preference change.
- Russian and English (India) strings and unit tests for notification preferences and garden-scoped widget summaries.

Compatibility:
- Package remains `com.dachamate.app`; version remains `1.0.0`.
- Backup schema remains 5. Notification settings reuse the existing settings preference store, which is already included in the backup.
- No new runtime dependency, network capability, server, paid API or paid infrastructure.

## Signing and build configuration

- The release workflow uses the configured GitHub Actions signing secrets and a temporary keystore file on the runner.
- CI verifies the APK signature and matches the release signer certificate against the configured keystore certificate.
- Signing identity details are maintained in [docs/SIGNING.md](docs/SIGNING.md). Never commit signing material.

## RuStore preparation

- Russian and English (India) listing copy is drafted in [docs/store/RUSTORE-LISTING-DRAFT.md](docs/store/RUSTORE-LISTING-DRAFT.md).
- Launcher logo is integrated into the Android app.
- Remaining store work:
  1. Capture at least three genuine phone screenshots from the final candidate.
  2. Confirm developer contact, category, age rating and required declarations in RuStore Console.
  3. Complete and verify the GitVerse mirror.
  4. Perform the final signed APK/version/metadata review and submit for RuStore moderation.

## Release controls

- Keep the V1 version designation at `1.0.0` until the user explicitly confirms the upload to RuStore.
- Keep the permanent package ID `com.dachamate.app`.
- Preserve offline-first operation and existing user records.
- Do not merge future feature PRs until the complete GitHub Actions workflow passes.
- Do not regenerate or replace the dedicated signing identity.
