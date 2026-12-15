# Tracer Android integration

**Integration:** Tracer Android SDK 1.6.0  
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

- Tracer plugin version: `1.6.0`.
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

The repository build workflow runs unit tests, debug/release APK assembly, release signing verification and artifact upload. CI must verify dependency resolution, compile/runtime configuration and release mapping upload behavior. A successful APK build alone does not prove that a crash event has reached the Tracer dashboard; dashboard receipt requires a controlled release-build test and must be recorded separately.

## Vendor documentation

- [Android quick start](https://apptracer.ru/doc/android/quick-start/)
- [Configuration parameters](https://apptracer.ru/doc/android/config/)
- [Crash and ANR module](https://apptracer.ru/doc/android/crash-report/)
- [Sentry SDK transport for platforms without a native SDK](https://apptracer.ru/doc/other-platforms/quick-start/)
