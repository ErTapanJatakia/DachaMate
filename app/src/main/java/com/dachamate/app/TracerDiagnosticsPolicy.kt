package com.dachamate.app

/** Keeps optional release diagnostics inactive in debug builds, even when build credentials exist. */
internal object TracerDiagnosticsPolicy {
    fun isEnabled(isConfigured: Boolean, isDebugBuild: Boolean): Boolean =
        isConfigured && !isDebugBuild
}
