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
        assertTrue(report.contains("hayvan besleme oyunundaki yiyecek seçimleri"))
    }

    @Test fun animalFoodAttemptsAppearWithReadableSkillTitle() {\n        val plan = OfflineLearningEngine.analyze(\n            listOf(\n                LearningAttempt("animals_food", true, 8_000L, 1L),\n                LearningAttempt("animals_food", false, 10_000L, 2L)\n            )\n        )\n        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, plan)\n        assertTrue(report.contains("Hayvanları Tanıma ve Beslenme"))\n        assertTrue(report.contains("hayvan besleme oyunundaki yiyecek seçimleri"))\n    }\n\n    @Test fun numberAndMemorySkillsUseReadableTitles() {\n        val attempts = listOf(\n            LearningAttempt("number_counting", true, 15_000L, 1L),\n            LearningAttempt("memory_matching", false, 9_000L, 2L)\n        )\n        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))\n        assertTrue(report.contains("Sayı Sayma ve Dikkat"))\n        assertTrue(report.contains("Görsel Hafıza ve Eşleştirme"))\n        assertTrue(report.contains("tamamlanan sayı balonu turları ve hafıza kartı eşleştirmelerinden"))\n    }\n\n    @Test fun emptyReportDoesNotInventSkillResults() {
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
