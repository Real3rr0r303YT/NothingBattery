package io.github.real3rr0r303yt.nothingbattery.battery

import org.junit.Assert.assertEquals
import org.junit.Test

class HeatPolicyTest {

    @Test fun `warns once while hot and charging, re-arms after cooling`() {
        var d = HeatPolicy.evaluate(43f, plugged = true, armed = true)
        assertEquals(HeatPolicy.Decision(notify = true, armed = false), d)
        d = HeatPolicy.evaluate(44f, plugged = true, armed = d.armed)
        assertEquals(false, d.notify)
        d = HeatPolicy.evaluate(40f, plugged = true, armed = d.armed) // inside hysteresis: still disarmed
        assertEquals(false, d.armed)
        d = HeatPolicy.evaluate(38.5f, plugged = true, armed = d.armed)
        assertEquals(true, d.armed)
    }

    @Test fun `never warns when unplugged`() {
        assertEquals(HeatPolicy.Decision(notify = false, armed = true), HeatPolicy.evaluate(50f, plugged = false, armed = true))
    }
}
