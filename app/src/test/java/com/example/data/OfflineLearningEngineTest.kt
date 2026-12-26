package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLearningEngineTest {
    @Test fun weakSkillIsPrioritizedAfterEnoughAttempts() {
        val attempts = listOf(
            LearningAttempt("memory", true, 1200, 1), LearningAttempt("memory", false, 1800, 2), LearningAttempt("memory", false, 2100, 3),
            LearningAttempt("math", true, 900, 4), LearningAttempt("math", true, 950, 5), LearningAttempt("math", true, 880, 6)
        )
        val plan = OfflineLearningEngine.analyze(attempts)
        assertEquals(listOf("memory"), plan.prioritySkillIds)
        assertEquals(5, plan.suggestedQuestionCount)
    }
    @Test fun insufficientEvidenceDoesNotLabelSkillAsWeak() {
        val plan = OfflineLearningEngine.analyze(listOf(LearningAttempt("letters", false, 2000, 1)))
        assertTrue(plan.prioritySkillIds.isEmpty())
        assertEquals(20, plan.insights.single().confidencePercent)
        assertEquals(6, plan.suggestedQuestionCount)
    }
    @Test fun emptyHistoryReturnsSafeStarterPlan() {
        val plan = OfflineLearningEngine.analyze(emptyList())
        assertTrue(plan.insights.isEmpty())
        assertTrue(plan.prioritySkillIds.isEmpty())
        assertEquals(5, plan.suggestedQuestionCount)
    }
}
