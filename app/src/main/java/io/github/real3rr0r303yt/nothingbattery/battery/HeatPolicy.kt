package io.github.real3rr0r303yt.nothingbattery.battery

/**
 * Warns once when the battery gets hot while charging (heat ages lithium cells fastest).
 * Re-arms after it cools [REARM_DROP] degrees below the threshold or after unplugging.
 */
object HeatPolicy {
    const val HOT_C = 42f
    const val REARM_DROP = 3f

    data class Decision(val notify: Boolean, val armed: Boolean)

    fun evaluate(temperatureC: Float, plugged: Boolean, armed: Boolean): Decision = when {
        !plugged || temperatureC.isNaN() || temperatureC <= HOT_C - REARM_DROP -> Decision(notify = false, armed = true)
        armed && temperatureC >= HOT_C -> Decision(notify = true, armed = false)
        else -> Decision(notify = false, armed = armed)
    }
}
