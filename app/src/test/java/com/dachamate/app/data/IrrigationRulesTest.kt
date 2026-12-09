package com.dachamate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IrrigationRulesTest {
    @Test
    fun normalizesScheduleMethodAndOperationalBounds() {
        val system = IrrigationRules.normalizeSystem(
            IrrigationSystem(
                gardenId = "",
                name = "  Tomato drip line  ",
                method = "drip",
                scheduleDays = "FRI,MON,WED,MON,INVALID",
                startTime = "25:90",
                durationMinutes = 500,
                flowRateLitresPerMinute = 2.5,
            ),
        )
        assertEquals("garden-default", system.gardenId)
        assertEquals("DRIP", system.method)
        assertEquals("MON,WED,FRI", system.scheduleDays)
        assertEquals("08:00", system.startTime)
        assertEquals(240, system.durationMinutes)
    }

    @Test
    fun validatesIrrigationRunsAndCalculatesEstimatedWaterUse() {
        val system = IrrigationSystem(gardenId = "north", name = "Drip", flowRateLitresPerMinute = 1.5)
        assertEquals(30.0, IrrigationRules.estimateLitres(20, system.flowRateLitresPerMinute), 0.0)
        assertNull(IrrigationRules.normalizeRun(IrrigationRun(gardenId = "north", systemId = "s1", durationMinutes = 0, estimatedLitres = 10.0)))
        assertNull(IrrigationRules.normalizeRun(IrrigationRun(gardenId = "north", systemId = "s1", durationMinutes = 20, estimatedLitres = -1.0)))
        val run = IrrigationRules.normalizeRun(
            IrrigationRun(gardenId = "north", systemId = "s1", durationMinutes = 20, estimatedLitres = 30.0),
        )
        assertEquals(30.0, run?.estimatedLitres ?: -1.0, 0.0)
    }

    @Test
    fun irrigationRunDeductsEstimatedUseFromLinkedWaterSourceWithoutNegativeReserve() {
        val source = WaterSupplyRecord(
            gardenId = "north",
            name = "Rain tank",
            capacityLitres = 500.0,
            currentLitres = 15.0,
        )
        val run = IrrigationRun(
            gardenId = "north",
            systemId = "s1",
            durationMinutes = 20,
            estimatedLitres = 30.0,
        )
        val updated = IrrigationRules.applyRunToWaterSource(source, run)
        assertEquals(0.0, updated?.currentLitres ?: -1.0, 0.0)
        assertTrue(WaterSupplyRules.isLow(updated!!))
    }

    @Test
    fun aggregatesWaterUsageAndSortsRunsByDate() {
        val runs = listOf(
            IrrigationRun(gardenId = "north", systemId = "s1", recordedEpochDay = 10, durationMinutes = 10, estimatedLitres = 12.0),
            IrrigationRun(gardenId = "north", systemId = "s1", recordedEpochDay = 20, durationMinutes = 15, estimatedLitres = 18.0),
            IrrigationRun(gardenId = "north", systemId = "s2", recordedEpochDay = 30, durationMinutes = 5, estimatedLitres = 5.0),
        )
        assertEquals(35.0, IrrigationRules.totalWaterUsed(runs), 0.0)
        val recent = IrrigationRules.runsForSystem(runs, "s1")
        assertEquals(2, recent.size)
        assertEquals(20L, recent.first().recordedEpochDay)
        assertTrue(recent.all { it.systemId == "s1" })
    }
}
