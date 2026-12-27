package com.example.data

/**
 * Deterministic adaptive analysis executed entirely on the device.
 * It uses accuracy, recent performance, response time and sample size;
 * it is an educational heuristic, not a clinical or diagnostic assessment.
 */
data class LearningAttempt(
    val skillId: String,
    val isCorrect: Boolean,
    val durationMs: Long,
    val occurredAtEpochMs: Long
)

data class SkillInsight(
    val skillId: String,
    val attempts: Int,
    val correctAnswers: Int,
    val accuracyPercent: Int,
    val confidencePercent: Int,
    val suggestedDifficulty: Int,
    val recentAccuracyPercent: Int = accuracyPercent,
    val averageDurationSeconds: Int = 0,
    val recommendation: String = ""
)

data class OfflineLearningPlan(
    val insights: List<SkillInsight>,
    val prioritySkillIds: List<String>,
    val suggestedQuestionCount: Int,
    val parentSummary: String
)

object OfflineLearningEngine {
    fun analyze(attempts: List<LearningAttempt>): OfflineLearningPlan {
        val valid = attempts.filter { it.skillId.isNotBlank() && it.durationMs >= 0L }
        val insights = valid.groupBy { it.skillId }.map { (skillId, rawRecords) ->
            val records = rawRecords.sortedBy { it.occurredAtEpochMs }
            val correct = records.count { it.isCorrect }
            val accuracy = correct * 100 / records.size
            val recent = records.takeLast(5)
            val recentAccuracy = recent.count { it.isCorrect } * 100 / recent.size
            val averageSeconds = (records.map { it.durationMs }.average() / 1000.0).toInt()
            val confidence = (records.size * 12).coerceAtMost(96)
            val difficulty = when {
                records.size < 3 || recentAccuracy < 50 -> 1
                recentAccuracy < 70 -> 2
                recentAccuracy < 88 -> 3
                else -> 4
            }
            val recommendation = when {
                records.size < 3 -> "Beceri hakkında daha güvenilir gözlem için birkaç etkinlik daha yapın."
                recentAccuracy < 60 -> "Daha kolay örneklerle tekrar edin; birlikte düşünme ve ipucu kullanın."
                recentAccuracy < 80 -> "Benzer seviyede kısa alıştırmalarla pekiştirin."
                averageSeconds > 45 -> "Doğru yanıtlar için zaman tanıyın; acele ettirmeden akıcılığı destekleyin."
                else -> "Beceri güçlü görünüyor; bir üst zorlukta yeni örnekler deneyin."
            }
            SkillInsight(
                skillId = skillId,
                attempts = records.size,
                correctAnswers = correct,
                accuracyPercent = accuracy,
                confidencePercent = confidence,
                suggestedDifficulty = difficulty,
                recentAccuracyPercent = recentAccuracy,
                averageDurationSeconds = averageSeconds,
                recommendation = recommendation
            )
        }.sortedWith(
            compareBy<SkillInsight> { it.recentAccuracyPercent }
                .thenBy { it.confidencePercent }
                .thenByDescending { it.attempts }
        )

        val priority = insights
            .filter { it.attempts >= 3 && it.recentAccuracyPercent < 75 }
            .take(4)
            .map { it.skillId }

        val questionCount = when {
            priority.isNotEmpty() -> 6
            insights.any { it.attempts < 3 } -> 8
            insights.isNotEmpty() -> 10
            else -> 5
        }
        val summary = when {
            insights.isEmpty() -> "Henüz yeterli etkinlik verisi yok. Birkaç oyun tamamlandığında beceri bazlı öneriler hazırlanır."
            priority.isNotEmpty() -> "Bazı becerilerde tekrar yararlı olabilir. Önce kolay örneklerle başlayıp başarı arttıkça zorluğu yükseltin."
            insights.any { it.attempts < 3 } -> "İlk gözlemler olumlu. Her beceride daha güvenilir sonuç için birkaç etkinlik daha tamamlayın."
            else -> "İlerleme olumlu görünüyor. Öğrenilen becerileri farklı etkinliklerle pekiştirin."
        }
        return OfflineLearningPlan(insights, priority, questionCount, summary)
    }
}
