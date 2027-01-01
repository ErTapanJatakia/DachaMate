# Tracer Android integration

**Integration:** Tracer Android SDK 1.7.0  
**Application:** DachaMate V1.0.0 (`com.dachamate.app`)  
**Scope:** Release crash reports, ANR reports, crash-free sessions and release mapping uploads.

## Runtime integration

- Uses the official Tracer Android Gradle plugin and Maven repository.
- Includes `tracer-crash-report` and the platform BOM.
- `DachaMateApplication` implements `HasTracerConfiguration`.
- Crash reporting and ANR reporting are enabled; crash-free session measurement is enabled.
- The recommended non-fatal rate limiter is enabled.
- No native crash, heap-dump, disk-usage or profiling modules are included; DachaMate has no app-owned native-code requirement for those modules.
- Debug variants disable Tracer collection and mapping uploads.
- If either Tracer build credential is absent, the app returns an empty Tracer configuration and remains buildable; diagnostics are inactive.

## GitHub Actions secrets

| Secret | Purpose | Handling |
|---|---|---|
| `TRACER_APP_TOKEN` | Identifies the Android app to the runtime SDK; the Gradle plugin embeds its generated resource into the APK. | Supplied as an Actions environment variable; do not hardcode in source. The token is not a runtime secret once embedded in an APK. |
| `TRACER_PLUGIN_TOKEN` | Authenticates release mapping uploads from the Gradle plugin. | Secret; supplied only to the build process and never written to source or APK. |
| `TRACER_SENTRY_DSN` | Sentry-protocol endpoint for the alternative Sentry SDK transport. | Not used by this native Android SDK integration. Kept in repository secrets but not injected into the Android app. |

Tracer's Android SDK is the recommended integration for Android. The Sentry DSN is documented as an alternative for platforms without a native Tracer SDK. DachaMate does not add Sentry Android SDK alongside Tracer, avoiding duplicate crash streams.

## Build and release behavior

- Tracer Gradle plugin and platform BOM version: `1.7.0`.
- Release mapping upload enabled.
- Two upload retries.
- `dontFailOnUploadFailure = true`: a Tracer upload/network failure is a warning and does not block APK assembly.
- Debug collection and mapping upload disabled.
- Android `INTERNET` permission is present solely to permit diagnostic delivery; core gardening features and local data remain available offline.
- Android Gradle Plugin 9 requires `resValues = true`; this is explicitly enabled.

## Privacy boundary

Tracer may process crash/ANR diagnostic events, app version and technical device metadata (including model, manufacturer, ABI, Android version, mobile operator and installer package). Stack traces are diagnostic content and can include source symbols. Tracer's documentation states that event data is retained for 90 days.

DachaMate does not deliberately attach garden/household records, plant photos, backup files or user-entered notes to diagnostic events. No custom event keys or user-identifying metadata are added by this integration. The in-app English and Russian privacy statements disclose Tracer and its diagnostic data processing. Tracer is a third-party service; its own privacy terms govern the data it receives.

## Verification

The standard main-branch build verifies dependency resolution, debug/release APK assembly, APK signature and configured-certificate equality, and release artifact attestation. It also confirms that both Tracer build credentials are injected into the Gradle process without exposing their values.

Release diagnostics are configured for crash and ANR reporting and crash-free session measurement. Debug builds are disabled. The current V1 release build has `isMinifyEnabled = false`, so it does not generate an R8 mapping file; readable application stack traces are not obfuscated by R8. The Tracer Gradle plugin's mapping-upload option remains enabled for a future minified release, but no mapping-upload success is claimed for the current unminified APK. If minification is enabled later, the mapping upload must be revalidated on the exact release build.

### One-shot release smoke event

`.github/workflows/tracer-release-smoke.yml` is a manually dispatched, main-branch-only workflow. It requires the operator to set `confirm_send=true` and requires both Tracer credentials. It builds a one-off release APK with an ephemeral CI signing key and a build-time-only `TRACER_SMOKE_TEST=true` flag. On first launch, that smoke build submits exactly one static `NON_FATAL` event under issue key `DACHAMATE-TRACER-SMOKE-TEST`. The event contains no garden records, photos, notes, account identifiers or custom user metadata. Normal builds default the flag to false and never emit this event.

The workflow verifies that the SDK call was invoked without a local exception. This is not proof of server ingestion or dashboard display. The Tracer project dashboard must be checked for the exact issue key, and that external observation must be recorded separately. The workflow's ephemeral signing key makes its APK a test artifact, not a production release.


## Vendor documentation

- [Android quick start](https://apptracer.ru/doc/android/quick-start/)
- [Configuration parameters](https://apptracer.ru/doc/android/config/)
- [Crash and ANR module](https://apptracer.ru/doc/android/crash-report/)
- [Sentry SDK transport for platforms without a native SDK](https://apptracer.ru/doc/other-platforms/quick-start/)


## Security review boundary and residual risk — 2 January 2027

The bounded MobSF/OSV/Grype review of the unsigned CI analysis APK found zero trackers, zero high-severity code-analysis findings, zero high-severity manifest findings, zero OSV matches and zero Grype matches. The unsigned-certificate warning belongs to the deliberately unsigned analysis APK and is not a production signing assessment. Public Maven metadata identifies Tracer 1.7.0 and its private vendor GitLab SCM; trusted public source for the flagged SDK classes was unavailable.

The app-owned garden export staging path is app-private (`noBackupFilesDir/pending-garden-exports`), validates canonical parent/name before streaming, deletes staging files in `finally`, and prunes abandoned files after seven days. A process/device interruption may leave a staged file until pruning. Vendor `TracerFiles` temporary-file behavior could not be call-path validated. Public vendor documentation describes Tracer's own logging as internal SDK/integration logging distinct from server payloads; scanner logger call-sites do not establish that those messages are transmitted. Exact event payload content remains unverified. MobSF's weak-RNG heuristic in `DropManager` remains unresolved: DEX strings naming RNG classes do not establish the generator used by that method or whether its output is security-sensitive.

The zero-filled token sentinel is a disabled/placeholder value, not a live credential. Exported widget/profile-install receivers are protected by platform permissions; no high-severity manifest finding was reported. The certificate resources are public trust anchors, not private signing keys. The minSdk heuristic alone does not justify changing the supported OS level.

**Release gate:** DM-167 is not fully cleared. No SDK, permission, feature or release-configuration change has been made. The residual uncertainty around vendor RNG, logging payloads and temporary-file handling must be disclosed for an explicit release-risk decision before final APK handoff, unless trusted vendor evidence becomes available. The MobSF score and unsigned-certificate warning must not be represented as a production APK security score or production-signature result.
