package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressStorePolicyTest {
    @Test fun attemptsRecordedInSameMillisecondGetUniqueTimestamps() {
        val history = listOf(
            LearningAttempt("letters_abc", true, 1_000L, 10_000L),
            LearningAttempt("letters_abc", false, 1_200L, 10_000L)
        )
        assertEquals(10_001L, nextUniqueAttemptTimestamp(10_000L, history))
    }

    @Test fun currentClockIsUsedWhenItIsAheadOfHistory() {
        val history = listOf(
            LearningAttempt("math_plus", true, 2_000L, 10_000L)
        )
        assertEquals(12_000L, nextUniqueAttemptTimestamp(12_000L, history))
    }

    @Test fun legacyHeroSkillIdMigratesToOriginalTopicId() {
        assertEquals("hero_wolf", normalizeSkillId("superman_wolf"))
        assertEquals("math_plus", normalizeSkillId("math_plus"))
    }

    @Test fun profileNamesCannotInjectReportLinesOrStorageDelimiter() {
        assertEquals("Ada Lin", sanitizeProfileName(" Ada\\n|Lin "))
        assertEquals(24, sanitizeProfileName("abcdefghijklmnopqrstuvwxyz").length)
        assertEquals("", sanitizeProfileName(" \\n "))
    }

    @Test fun emptyHistoryUsesCurrentClock() {
        assertEquals(5_000L, nextUniqueAttemptTimestamp(5_000L, emptyList()))
    }
}
