package com.boohat.app.data

/** The pace of one rep in an exercise preview, in seconds. Position 0 is the start of the rep and 1 the far end. */
class RepTiming(private val out: Float, private val hold: Float, private val back: Float, rest: Float) {
    val cycleSeconds: Float = out + hold + back + rest

    /** Where the movement is, 0 to 1, after [seconds]. */
    fun positionAt(seconds: Float): Float {
        val t = seconds % cycleSeconds
        return when {
            t < out -> ease(t / out)
            t < out + hold -> 1f
            t < out + hold + back -> 1f - ease((t - out - hold) / back)
            else -> 0f
        }
    }

    /** The time on the way out when the movement is at [position] (the reverse of [positionAt]). */
    fun secondsAt(position: Float): Float {
        var lo = 0f
        var hi = 1f
        repeat(20) {
            val mid = (lo + hi) / 2
            if (ease(mid) < position) lo = mid else hi = mid
        }
        return lo * out
    }

    private fun ease(t: Float) = t * t * (3 - 2 * t)
}
