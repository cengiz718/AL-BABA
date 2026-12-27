package com.example.ui.components

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentGateChallengeTest {
    @Test
    fun generatedFactorsStayWithinTheIntendedDifficultyRange() {
        val random = Random(718)

        repeat(200) {
            val question = ParentGateChallenge.create(random)
            assertTrue(question.firstFactor in 12..29)
            assertTrue(question.secondFactor in 6..9)
        }
    }

    @Test
    fun validatesTheMultiplicationAnswer() {
        val question = ParentGateChallenge.Question(firstFactor = 17, secondFactor = 8)

        assertTrue(ParentGateChallenge.isCorrect(question, 136))
        assertFalse(ParentGateChallenge.isCorrect(question, 25))
        assertFalse(ParentGateChallenge.isCorrect(question, null))
    }

    @Test
    fun questionProductUsesBothFactors() {
        val question = ParentGateChallenge.Question(firstFactor = 12, secondFactor = 6)

        assertEquals(72, question.answer)
    }
}
