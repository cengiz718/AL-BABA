package com.example.data

/**
 * Deterministic, on-device learning analysis. No network, account, or cloud model is used.
 * Attempts should be recorded by the activity that presents each question.
 */
data class LearningAttempt(val skillId: String, val isCorrect: Boolean, val durationMs: Long, val occurredAtEpochMs: Long)

data class SkillInsight(val skillId: String, val attempts: Int, val correctAnswers: Int, val accuracyPercent: Int, val confidencePercent: Int, val suggestedDifficulty: Int)

data class OfflineLearningPlan(val insights: List<SkillInsight>, val prioritySkillIds: List<String>, val suggestedQuestionCount: Int, val parentSummary: String)

object OfflineLearningEngine {
    fun analyze(attempts: List<LearningAttempt>): OfflineLearningPlan {
        val insights = attempts.filter { it.skillId.isNotBlank() }.groupBy { it.skillId }.map { (skillId, records) ->
            val correct = records.count { it.isCorrect }
            val accuracy = ((correct * 100.0) / records.size).toInt()
            val confidence = (records.size * 20).coerceAtMost(100)
            val difficulty = when { records.size < 3 || accuracy < 50 -> 1; accuracy < 75 -> 2; accuracy < 90 -> 3; else -> 4 }
            SkillInsight(skillId, records.size, correct, accuracy, confidence, difficulty)
        }.sortedWith(compareBy<SkillInsight> { it.accuracyPercent }.thenBy { it.attempts })
        val priority = insights.filter { it.attempts >= 3 && it.accuracyPercent < 75 }.take(3).map { it.skillId }
        val questionCount = when { priority.isNotEmpty() -> 5; insights.any { it.attempts < 3 } -> 6; insights.isNotEmpty() -> 10; else -> 5 }
        val summary = when {
            insights.isEmpty() -> "Öğrenme önerisi hazırlamak için henüz etkinlik verisi yok."
            priority.isNotEmpty() -> "Bazı becerilerde kısa tekrarlar yararlı olabilir. Bugün küçük adımlarla ilerleyin."
            insights.any { it.attempts < 3 } -> "Çocuğun becerilerini daha doğru değerlendirmek için birkaç etkinlik daha tamamlayın."
            else -> "Güzel ilerleme! Bir sonraki oturumda yeni bir zorluk seviyesi deneyebilirsiniz."
        }
        return OfflineLearningPlan(insights, priority, questionCount, summary)
    }
}
