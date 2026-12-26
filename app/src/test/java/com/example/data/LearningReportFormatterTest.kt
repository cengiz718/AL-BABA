package com.example.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningReportFormatterTest {
    @Test fun reportContainsParentUsefulMetricsAndDisclaimer() {
        val plan = OfflineLearningEngine.analyze(
            (1L..4L).map { LearningAttempt("math_plus", it % 2L == 0L, 12_000L, it) }
        )
        val report = LearningReportFormatter.format(
            childName = "  Ada  ",
            ageLabel = "5–6 yaş",
            stars = 12,
            score = 180,
            usedMinutes = 14,
            dailyLimitMinutes = 30,
            plan = plan
        )

        assertTrue(report.contains("Profil: Ada"))
        assertTrue(report.contains("5–6 yaş"))
        assertTrue(report.contains("14 / 30 dakika"))
        assertTrue(report.contains("Matematik & 1-20"))
        assertTrue(report.contains("klinik"))
        assertTrue(report.contains("diğer oyunların tamamı henüz beceri bazlı doğru/yanlış kaydı üretmez"))
    }

    @Test fun emptyReportDoesNotInventSkillResults() {
        val report = LearningReportFormatter.format(
            childName = " ",
            ageLabel = "3–4 yaş",
            stars = 0,
            score = 0,
            usedMinutes = 0,
            dailyLimitMinutes = 15,
            plan = OfflineLearningEngine.analyze(emptyList())
        )
        assertTrue(report.contains("Profil: Çocuk"))
        assertTrue(report.contains("Henüz raporlanacak etkinlik verisi yok."))
        assertFalse(report.contains("- math_plus:"))
    }
}
