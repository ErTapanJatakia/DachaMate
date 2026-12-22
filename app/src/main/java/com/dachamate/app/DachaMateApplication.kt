package com.dachamate.app

import android.app.Application
import com.dachamate.app.BuildConfig
import ru.ok.tracer.HasTracerConfiguration
import ru.ok.tracer.TracerConfiguration
import ru.ok.tracer.crash.report.CrashFreeConfiguration
import ru.ok.tracer.crash.report.CrashReportConfiguration

/**
 * Configures Tracer only when both repository credentials are supplied at build time.
 * The debug build deliberately disables collection; release builds report crashes and ANRs.
 */
class DachaMateApplication : Application(), HasTracerConfiguration {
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
