package com.dachamate.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.dachamate.app.BuildConfig
import ru.ok.tracer.HasTracerConfiguration
import ru.ok.tracer.TracerConfiguration
import ru.ok.tracer.crash.report.CrashFreeConfiguration
import ru.ok.tracer.crash.report.TracerCrashReport
import ru.ok.tracer.crash.report.CrashReportConfiguration

/**
 * Configures Tracer only when both repository credentials are supplied at build time.
 * The debug build deliberately disables collection; release builds report crashes and ANRs.
 */
class DachaMateApplication : Application(), HasTracerConfiguration {
    override fun onCreate() {
        super.onCreate()
        if (TracerDiagnosticsPolicy.shouldSendSmokeTestEvent(
                isConfigured = BuildConfig.TRACER_ENABLED,
                isDebugBuild = BuildConfig.DEBUG,
                isSmokeTestBuild = BuildConfig.TRACER_SMOKE_TEST,
            )
        ) {
            // A dedicated, manually dispatched smoke build emits one static NON_FATAL event.
            // It contains no garden data, account identifier, photo, or user-entered content.
            Handler(Looper.getMainLooper()).postDelayed({
                runCatching {
                    TracerCrashReport.report(
                        IllegalStateException("DachaMate release diagnostics smoke test; no user data"),
                        issueKey = "DACHAMATE-TRACER-SMOKE-TEST",
                    )
                }.onSuccess {
                    Log.i("DachaMateTracerSmoke", "Submitted one static NON_FATAL event: DACHAMATE-TRACER-SMOKE-TEST")
                }.onFailure {
                    Log.e("DachaMateTracerSmoke", "Tracer smoke event could not be submitted", it)
                }
            }, 5_000L)
        }
    }

    override val tracerConfiguration: List<TracerConfiguration>
        get() = if (!TracerDiagnosticsPolicy.isEnabled(BuildConfig.TRACER_ENABLED, BuildConfig.DEBUG)) {
            emptyList()
        } else {
            listOf(
                CrashReportConfiguration.build {
                    setSendAnr(true)
                    setExperimentalNonFatalRateLimitEnabled(true)
                },
                CrashFreeConfiguration.build {
                    setEnabled(true)
                },
            )
        }
}
