package com.example.data

/** Pure helpers for the on-device daily screen-time guard. */
object DailyUsagePolicy {
    fun usedMinutes(totalSeconds: Int): Int = totalSeconds.coerceAtLeast(0) / 60

    fun addSeconds(currentSeconds: Int, additionalSeconds: Int): Int =
        currentSeconds.coerceAtLeast(0) + additionalSeconds.coerceIn(1, 60)

    fun isLimitReached(totalSeconds: Int, limitMinutes: Int): Boolean =
        usedMinutes(totalSeconds) >= limitMinutes.coerceAtLeast(1)
}
