package com.example.data

/** Pure helpers for the on-device daily screen-time guard. */
object DailyUsagePolicy {
    fun usedMinutes(totalSeconds: Int): Int = totalSeconds.coerceAtLeast(0) / 60

    fun addSeconds(
        currentSeconds: Int,
        additionalSeconds: Int,
        maximumSeconds: Int = Int.MAX_VALUE
    ): Int {
        val total = currentSeconds.coerceAtLeast(0).toLong() + additionalSeconds.coerceIn(1, 60).toLong()
        return total.coerceAtMost(maximumSeconds.coerceAtLeast(0).toLong()).toInt()
    }

    fun isLimitReached(totalSeconds: Int, limitMinutes: Int): Boolean =
        usedMinutes(totalSeconds) >= limitMinutes.coerceAtLeast(1)

    fun shouldShowLimitDialog(
        usedMinutes: Int,
        limitMinutes: Int,
        parentSettingsOpen: Boolean,
        resetConfirmationOpen: Boolean
    ): Boolean = usedMinutes >= limitMinutes.coerceAtLeast(1) &&
        !parentSettingsOpen && !resetConfirmationOpen

    fun secondsUntilLimit(usedSeconds: Int, limitMinutes: Int): Int =
        (limitMinutes.coerceAtLeast(1) * 60 - usedSeconds.coerceAtLeast(0)).coerceAtLeast(0)

    fun nextUsageTickSeconds(usedSeconds: Int, limitMinutes: Int): Int =
        secondsUntilLimit(usedSeconds, limitMinutes).coerceAtMost(15)
}
