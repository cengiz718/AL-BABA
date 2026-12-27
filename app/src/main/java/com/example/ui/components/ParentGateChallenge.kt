package com.example.ui.components

import kotlin.random.Random

/**
 * Multiplication challenge used to keep the parent settings behind an adult check.
 */
object ParentGateChallenge {
    data class Question(
        val firstFactor: Int,
        val secondFactor: Int
    ) {
        val answer: Int
            get() = firstFactor * secondFactor
    }

    fun create(random: Random = Random.Default): Question = Question(
        firstFactor = random.nextInt(12, 30),
        secondFactor = random.nextInt(6, 10)
    )

    fun isCorrect(question: Question, answer: Int?): Boolean =
        answer != null && answer == question.answer
}
