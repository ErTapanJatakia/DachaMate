package com.dachamate.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TracerDiagnosticsPolicyTest {
    @Test
    fun smokeEventRequiresConfiguredReleaseBuildAndExplicitBuildFlag() {
        assertFalse(TracerDiagnosticsPolicy.shouldSendSmokeTestEvent(false, false, true))
        assertFalse(TracerDiagnosticsPolicy.shouldSendSmokeTestEvent(true, true, true))
        assertFalse(TracerDiagnosticsPolicy.shouldSendSmokeTestEvent(true, false, false))
        assertTrue(TracerDiagnosticsPolicy.shouldSendSmokeTestEvent(true, false, true))
    }

    @Test
    fun diagnosticsRequireBothCredentialsAndANonDebugBuild() {
        assertFalse(TracerDiagnosticsPolicy.isEnabled(isConfigured = false, isDebugBuild = false))
        assertFalse(TracerDiagnosticsPolicy.isEnabled(isConfigured = false, isDebugBuild = true))
        assertFalse(TracerDiagnosticsPolicy.isEnabled(isConfigured = true, isDebugBuild = true))
        assertTrue(TracerDiagnosticsPolicy.isEnabled(isConfigured = true, isDebugBuild = false))
    }
}
