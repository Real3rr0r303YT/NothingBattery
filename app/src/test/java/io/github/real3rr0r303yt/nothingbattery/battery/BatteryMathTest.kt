// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 Real3rr0r303YT — NothingBattery. Made by Real3rr0r303YT.

package io.github.real3rr0r303yt.nothingbattery.battery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryMathTest {

    @Test fun `level is scaled to percent`() {
        assertEquals(87, BatteryMath.levelPercent(87, 100))
        assertEquals(50, BatteryMath.levelPercent(128, 256))
        assertEquals(-1, BatteryMath.levelPercent(-1, 100))
        assertEquals(-1, BatteryMath.levelPercent(50, 0))
    }

    @Test fun `temperature is tenths of a degree`() {
        assertEquals(31.4f, BatteryMath.temperatureC(314), 0.001f)
    }

    @Test fun `current in microamps is converted to milliamps`() {
        assertEquals(1480, BatteryMath.currentMa(1_480_000))
        assertEquals(-350, BatteryMath.currentMa(-350_000))
    }

    @Test fun `current already in milliamps is kept`() {
        assertEquals(1480, BatteryMath.currentMa(1480))
        assertEquals(-350, BatteryMath.currentMa(-350))
    }

    @Test fun `unsupported current is null`() {
        assertNull(BatteryMath.currentMa(Int.MIN_VALUE))
    }

    @Test fun `charge counter is converted to mAh`() {
        assertEquals(3936, BatteryMath.chargeCounterMah(3_936_000))
        assertNull(BatteryMath.chargeCounterMah(0))
        assertNull(BatteryMath.chargeCounterMah(Int.MIN_VALUE))
    }

    @Test fun `capacity estimate needs enough charge`() {
        assertEquals(4800, BatteryMath.estimateCapacityMah(3840, 80))
        assertNull(BatteryMath.estimateCapacityMah(500, 10))
        assertNull(BatteryMath.estimateCapacityMah(null, 80))
    }

    @Test fun `plug bitmask maps to type`() {
        assertEquals(PlugType.AC, BatteryMath.plug(BatteryMath.PLUGGED_AC))
        assertEquals(PlugType.WIRELESS, BatteryMath.plug(BatteryMath.PLUGGED_WIRELESS))
        assertEquals(PlugType.NONE, BatteryMath.plug(0))
    }

    @Test fun `status and health map platform constants`() {
        assertEquals(ChargeStatus.CHARGING, BatteryMath.status(BatteryMath.STATUS_CHARGING))
        assertEquals(ChargeStatus.UNKNOWN, BatteryMath.status(42))
        assertEquals(BatteryHealth.OVERHEAT, BatteryMath.health(BatteryMath.HEALTH_OVERHEAT))
        assertEquals(BatteryHealth.UNKNOWN, BatteryMath.health(-1))
    }

    @Test fun `time to full uses missing charge over charge current`() {
        // 2500 of 5000 mAh at +1500 mA -> 100 min
        assertEquals(100, BatteryMath.minutesRemaining(2500, 5000, 1500))
    }

    @Test fun `time left uses remaining charge over discharge current`() {
        // 3000 mAh at -600 mA -> 300 min
        assertEquals(300, BatteryMath.minutesRemaining(3000, null, -600))
    }

    @Test fun `time estimate is null when it cannot be trusted`() {
        assertNull(BatteryMath.minutesRemaining(null, 5000, 1500))
        assertNull(BatteryMath.minutesRemaining(2500, 5000, 5))
        assertNull(BatteryMath.minutesRemaining(2500, null, 1500))
        assertNull(BatteryMath.minutesRemaining(4000, null, -20)) // 200 h
    }

    @Test fun `hours and minutes are formatted with padded minutes`() {
        assertEquals("1:42", BatteryMath.formatHoursMinutes(102))
        assertEquals("0:05", BatteryMath.formatHoursMinutes(5))
    }
}
