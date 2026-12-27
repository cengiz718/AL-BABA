package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumContentTest {
    @Test fun adaptiveDifficultyStaysWithinOneAgeBand() {
        assertEquals(setOf(2), adaptiveDifficultyLevels(AgeLevel.AGE_5_6, null))
        assertEquals(setOf(1, 2), adaptiveDifficultyLevels(AgeLevel.AGE_5_6, 1))
        assertEquals(setOf(2, 3), adaptiveDifficultyLevels(AgeLevel.AGE_5_6, 4))
        assertEquals(setOf(1, 2), adaptiveDifficultyLevels(AgeLevel.AGE_3_4, 4))
        assertEquals(setOf(3, 4), adaptiveDifficultyLevels(AgeLevel.AGE_9_10, 1))
    }

    @Test fun adaptiveSelectorReturnsOnlyAgeAndAdjacentDifficultyQuestions() {
        val topic = CurriculumTopics.first()
        val easierAndAgeLevel = selectAdaptiveQuestions(topic, AgeLevel.AGE_5_6, 1)
        assertEquals(setOf(1, 2), easierAndAgeLevel.map { it.difficulty }.toSet())
        assertEquals(6, easierAndAgeLevel.size)

        val ageAndHarder = selectAdaptiveQuestions(topic, AgeLevel.AGE_5_6, 4)
        assertEquals(setOf(2, 3), ageAndHarder.map { it.difficulty }.toSet())
        assertEquals(6, ageAndHarder.size)

        val youngestBand = selectAdaptiveQuestions(topic, AgeLevel.AGE_3_4, 4)
        assertEquals(setOf(1, 2), youngestBand.map { it.difficulty }.toSet())
    }

    @Test fun everyTopicHasUniqueQuestionsAndValidAnswers() {
        assertEquals(25, CurriculumTopics.size)
        assertEquals(300, CurriculumTopics.sumOf { it.questions.size })
        CurriculumTopics.forEach { topic ->
            assertEquals("Unexpected question count for ${topic.id}", 12, topic.questions.size)
            assertEquals("Repeated prompts in ${topic.id}", topic.questions.size, topic.questions.map { it.prompt }.toSet().size)
            topic.questions.forEach { question ->
                assertTrue(question.correctIndex in question.options.indices)
                assertEquals(3, question.options.size)
                assertEquals(question.options.size, question.options.map { it.second }.toSet().size)
                assertTrue(question.options.all { it.second.isNotBlank() })
                assertTrue(question.prompt.isNotBlank())
                assertTrue(question.speechPrompt.isNotBlank())
                assertTrue(question.praiseSpeech.isNotBlank())
                assertTrue(question.minAge in 3..9)
                assertEquals(question.minAge + 1, question.maxAge)
                assertTrue(question.difficulty in 1..4)
                assertEquals((question.minAge - 3) / 2 + 1, question.difficulty)
            }
            assertEquals(setOf(3, 5, 7, 9), topic.questions.map { it.minAge }.toSet())
            assertEquals(setOf(1, 2, 3, 4), topic.questions.map { it.difficulty }.toSet())
            assertEquals(listOf(3, 3, 3, 3), (1..4).map { level -> topic.questions.count { it.difficulty == level } })
        }
    }
}
