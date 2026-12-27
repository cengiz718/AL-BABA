package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyUsagePolicyTest {
    @Test fun secondsAccumulateWithoutLosingPartialMinutes() {
        assertEquals(45, DailyUsagePolicy.addSeconds(30, 15))
        assertEquals(0, DailyUsagePolicy.usedMinutes(59))
        assertEquals(1, DailyUsagePolicy.usedMinutes(60))
        assertEquals(2, DailyUsagePolicy.usedMinutes(120))
    }

    @Test fun limitOnlyTripsAfterFullConfiguredMinutes() {
        assertFalse(DailyUsagePolicy.isLimitReached(899, 15))
        assertTrue(DailyUsagePolicy.isLimitReached(900, 15))
    }

    @Test fun usageIncrementNeverExceedsConfiguredLimit() {
        assertEquals(900, DailyUsagePolicy.addSeconds(899, 15, 900))
        assertEquals(900, DailyUsagePolicy.addSeconds(900, 15, 900))
        assertEquals(895, DailyUsagePolicy.addSeconds(880, 15, 895))
    }

    @Test fun usageTimerShortensFinalTickToStopAtExactLimit() {
        assertEquals(15, DailyUsagePolicy.nextUsageTickSeconds(0, 15))
        assertEquals(15, DailyUsagePolicy.nextUsageTickSeconds(885, 15))
        assertEquals(1, DailyUsagePolicy.nextUsageTickSeconds(899, 15))
        assertEquals(0, DailyUsagePolicy.nextUsageTickSeconds(900, 15))
        assertEquals(0, DailyUsagePolicy.nextUsageTickSeconds(1_900, 30))
    }

    @Test fun dailyLimitDialogReturnsAfterParentSettingsClose() {
        assertFalse(DailyUsagePolicy.shouldShowLimitDialog(15, 15, true, false))
        assertTrue(DailyUsagePolicy.shouldShowLimitDialog(15, 15, false, false))
        assertFalse(DailyUsagePolicy.shouldShowLimitDialog(15, 15, false, true))
        assertFalse(DailyUsagePolicy.shouldShowLimitDialog(14, 15, false, false))
    }

    @Test fun invalidNegativeUsageIsClamped() {
        assertEquals(0, DailyUsagePolicy.usedMinutes(-90))
        assertEquals(15, DailyUsagePolicy.addSeconds(-20, 15))
    }
}
