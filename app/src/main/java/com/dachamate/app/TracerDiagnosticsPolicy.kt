package com.dachamate.app

/** Keeps optional release diagnostics inactive in debug builds, even when build credentials exist. */
internal object TracerDiagnosticsPolicy {
    fun isEnabled(isConfigured: Boolean, isDebugBuild: Boolean): Boolean =
        isConfigured && !isDebugBuild

    /** The one-shot dashboard smoke event is opt-in at build time and never runs in debug builds. */
    fun shouldSendSmokeTestEvent(
        isConfigured: Boolean,
        isDebugBuild: Boolean,
        isSmokeTestBuild: Boolean,
    ): Boolean = isConfigured && !isDebugBuild && isSmokeTestBuild
}
