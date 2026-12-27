# Contributing to DachaMate

Thank you for your interest in improving DachaMate. Contributions should make the Android application more reliable, understandable, secure, useful to gardeners and accessible to people using different interaction methods.

DachaMate is proprietary software. **Submitting a contribution does not grant permission to use, redistribute or relicense the project.** Submit only material that you created or are authorised to contribute, and identify any third-party material and its licence. Opening a pull request authorises review of the submitted material within the GitHub project workflow; it does not, by itself, transfer ownership or grant a broad licence to incorporate, publish or distribute that material. Any permission required to accept and incorporate a contribution must be agreed with the project owner in writing before it is merged.

Please read the [Code of Conduct](CODE_OF_CONDUCT.md), [Security Policy](SECURITY.md) and [LICENSE](LICENSE) before contributing.

## Before opening an issue

- Search existing issues and pull requests to avoid duplicates.
- Use a concise title and describe the user problem, not only a proposed implementation.
- Include the app version/commit, Android version, device or emulator, locale and reproduction steps when relevant.
- Use synthetic garden data and redact personal information, tokens and logs.
- Do not disclose vulnerabilities publicly; follow [SECURITY.md](SECURITY.md).

## Before opening a pull request

1. Confirm the change is relevant to DachaMate's Android application.
2. Keep the change focused and explain the user-visible impact.
3. Check existing feature scope in [docs/FEATURE-REGISTER.md](docs/FEATURE-REGISTER.md) and release constraints in [BUILD-STATUS.md](BUILD-STATUS.md).
4. Avoid introducing account requirements, cloud synchronisation, analytics or network dependencies for core garden workflows without an explicit project decision.
5. Preserve local-data compatibility and existing backup/restore behaviour. Document any schema, preference-key or export-format change.
6. Preserve Russian (`ru-RU`) and English (India) (`en-IN`) coverage for user-facing strings.
7. Add or update tests for changed business logic, persistence, validation, UI semantics and regression cases.
8. Update relevant documentation when behaviour, permissions, privacy, build configuration or release steps change.

## Android engineering conventions

- Primary stack: Kotlin, Jetpack Compose and Material 3.
- Application ID and namespace: `com.dachamate.app`.
- Minimum Android version: API 26.
- Compile/target SDK: API 36 (confirm the current Gradle configuration before changing).
- JVM target: Java 17.
- Keep garden and household data in app-private local storage unless an explicitly approved architecture change says otherwise.
- Use stable identifiers and garden-scoped operations where records belong to a particular garden.
- Validate dates, quantities, coordinates, enum values and imported data at the boundary.
- Prefer deterministic, testable business logic and avoid hidden side effects.
- Do not hardcode credentials or commit signing material.
- Keep Tracer diagnostics optional and respect the data-minimisation boundary documented in [docs/TRACER-INTEGRATION.md](docs/TRACER-INTEGRATION.md).

## Accessibility expectations

- Give interactive controls meaningful accessible names, roles, states and actions.
- Preserve logical focus order and visible focus; support keyboard and switch operation where applicable.
- Do not rely on colour alone to communicate status.
- Check target sizes, text scaling, scrolling, clipping and dialog focus behaviour.
- Keep the in-app and repository accessibility statements accurate; do not describe WCAG 2.2 AA as certified or fully conformant without completed evidence.
- Add Compose instrumentation coverage for accessibility semantics and important interaction regressions.

See [ACCESSIBILITY.md](ACCESSIBILITY.md) and [docs/ACCESSIBILITY-AUDIT.md](docs/ACCESSIBILITY-AUDIT.md).

## Local build and tests

Use a compatible JDK and Android SDK. The repository includes the Gradle wrapper.

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

For focused Compose instrumentation tests, use Android Studio or the repository's **Accessibility Runtime Tests** GitHub Actions workflow. Emulator instrumentation requires an available configured Android emulator.

Before requesting review:

- Ensure the relevant unit tests pass.
- Build the affected APK variant.
- Run relevant instrumentation tests where UI, semantics or platform behaviour changed.
- Inspect test XML and logs for failures; do not rely only on a workflow summary.
- Review dependency, secret-scanning and static-analysis results.
- State clearly which tests were not run and why.

A pull-request build is not a production-signed APK. Production signing secrets are intentionally unavailable to pull-request workflows.

## Pull-request description

Please include:

- **Problem:** What user or engineering problem is being solved?
- **Change:** What was changed and why?
- **Data impact:** Any storage, migration, backup, import/export or privacy impact.
- **Accessibility:** Semantics, focus, scaling and assistive-technology impact.
- **Tests:** Exact commands/workflows and their outcomes.
- **Limitations:** Known gaps, deferred work and any manual verification still required.

## Review and merge

A pull request may be reviewed, revised or declined. Passing CI does not guarantee acceptance. Changes affecting security, privacy, data integrity, signing, permissions or release behaviour require particular scrutiny. Do not merge a change that has unresolved release-critical failures or whose evidence does not match the exact head commit.

Thank you for helping make DachaMate a dependable companion for the garden.
