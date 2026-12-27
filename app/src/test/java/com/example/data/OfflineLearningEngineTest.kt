package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLearningEngineTest {
    @Test fun emptyHistoryReturnsStarterPlan() {
        val plan = OfflineLearningEngine.analyze(emptyList())
        assertTrue(plan.insights.isEmpty())
        assertTrue(plan.prioritySkillIds.isEmpty())
        assertEquals(5, plan.suggestedQuestionCount)
    }

    @Test fun weakRecentPerformanceIsPrioritized() {
        val history = listOf(
            LearningAttempt("math_plus", true, 8_000, 1),
            LearningAttempt("math_plus", true, 9_000, 2),
            LearningAttempt("math_plus", false, 12_000, 3),
            LearningAttempt("math_plus", false, 18_000, 4),
            LearningAttempt("math_plus", false, 20_000, 5)
        )
        val plan = OfflineLearningEngine.analyze(history)
        assertEquals(listOf("math_plus"), plan.prioritySkillIds)
        assertEquals(1, plan.insights.single().suggestedDifficulty)
        assertTrue(plan.insights.single().recommendation.contains("kolay"))
    }

    @Test fun strongRecentPerformanceSuggestsHigherDifficulty() {
        val history = (1L..8L).map { LearningAttempt("letters_abc", true, 5_000, it) }
        val insight = OfflineLearningEngine.analyze(history).insights.single()
        assertEquals(100, insight.accuracyPercent)
        assertEquals(100, insight.recentAccuracyPercent)
        assertEquals(4, insight.suggestedDifficulty)
        assertEquals(96, insight.confidencePercent)
    }

    @Test fun invalidAttemptsAreIgnored() {
        val plan = OfflineLearningEngine.analyze(listOf(
            LearningAttempt("", true, 1_000, 1),
            LearningAttempt("safe", true, -1, 2)
        ))
        assertTrue(plan.insights.isEmpty())
    }
}
