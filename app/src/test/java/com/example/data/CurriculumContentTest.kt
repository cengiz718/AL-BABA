package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumContentTest {
    @Test fun everyTopicHasUniqueQuestionsAndValidAnswers() {
        assertEquals(25, CurriculumTopics.size)
        CurriculumTopics.forEach { topic ->
            assertEquals("Unexpected question count for ${topic.id}", 4, topic.questions.size)
            assertEquals("Repeated prompts in ${topic.id}", topic.questions.size, topic.questions.map { it.prompt }.toSet().size)
            topic.questions.forEach { question ->
                assertTrue(question.correctIndex in question.options.indices)
                assertEquals(question.options.size, question.options.map { it.second }.toSet().size)
                assertTrue(question.minAge in 3..9)
                assertEquals(question.minAge + 1, question.maxAge)
            }
            assertEquals(setOf(3, 5, 7, 9), topic.questions.map { it.minAge }.toSet())
        }
    }
}
