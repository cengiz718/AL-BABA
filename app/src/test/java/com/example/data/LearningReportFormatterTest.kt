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
        assertTrue(report.contains("hayvan besleme seçimleri"))
    }

    @Test fun animalFoodAttemptsAppearWithReadableSkillTitle() {
        val plan = OfflineLearningEngine.analyze(
            listOf(
                LearningAttempt("animals_food", true, 8_000L, 1L),
                LearningAttempt("animals_food", false, 10_000L, 2L)
            )
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, plan)
        assertTrue(report.contains("Hayvanları Tanıma ve Beslenme"))
        assertTrue(report.contains("hayvan besleme seçimleri"))
    }

    @Test fun numberAndMemorySkillsUseReadableTitles() {
        val attempts = listOf(
            LearningAttempt("number_counting", true, 15_000L, 1L),
            LearningAttempt("memory_matching", false, 9_000L, 2L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Sayı Sayma ve Dikkat"))
        assertTrue(report.contains("Görsel Hafıza ve Eşleştirme"))
        assertTrue(report.contains("tamamlanan sayı balonu turları, hafıza kartı eşleştirmeleri"))
    }

    @Test fun attentionAndPatternSkillsUseReadableTitles() {
        val attempts = listOf(
            LearningAttempt("odd_one_out", true, 11_000L, 1L),
            LearningAttempt("pattern_logic", false, 13_000L, 2L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Görsel Dikkat ve Farkı Bulma"))
        assertTrue(report.contains("Örüntü ve Mantık"))
        assertTrue(report.contains("farklı olanı bul ve örüntü sorularından"))
    }

    @Test fun shapeAndColorSkillsUseReadableTitles() {
        val attempts = listOf(
            LearningAttempt("shape_color", true, 7_000L, 1L),
            LearningAttempt("shape_form", false, 8_000L, 2L),
            LearningAttempt("shape_combined", true, 9_000L, 3L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Renkleri Tanıma"))
        assertTrue(report.contains("Şekilleri Tanıma"))
        assertTrue(report.contains("Şekil ve Renk Eşleştirme"))
        assertTrue(report.contains("şekil/renk eşleştirme sorularından"))
    }

    @Test fun basketAndLetterSkillsUseReadableTitles() {
        val attempts = listOf(
            LearningAttempt("math_basket_counting", true, 18_000L, 1L),
            LearningAttempt("letter_recognition", false, 6_000L, 2L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Sepetle Sayma"))
        assertTrue(report.contains("Harf Tanıma"))
        assertTrue(report.contains("sepetle sayma ve harf tanıma etkinliklerinden"))
    }

    @Test fun seasonalAndShadowSkillsUseReadableTitles() {
        val attempts = listOf(
            LearningAttempt("seasonal_clothing", true, 10_000L, 1L),
            LearningAttempt("shadow_shape_recognition", false, 12_000L, 2L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Mevsim ve Giysi Seçimi"))
        assertTrue(report.contains("Gölge ve Şekil Tanıma"))
        assertTrue(report.contains("mevsim/giysi seçimi ve gölge/şekil tanıma etkinliklerinden"))
    }

    @Test fun scienceQuizSkillsUseReadableTitlesAndAreIncludedInScope() {
        val attempts = listOf(
            LearningAttempt("science_ice", true, 8_000L, 1L),
            LearningAttempt("science_magnet", false, 9_000L, 2L),
            LearningAttempt("science_plant", true, 7_000L, 3L),
            LearningAttempt("science_float", true, 10_000L, 4L)
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, OfflineLearningEngine.analyze(attempts))
        assertTrue(report.contains("Bilim: Buzun Erimesi"))
        assertTrue(report.contains("Bilim: Mıknatıslar"))
        assertTrue(report.contains("Bilim: Bitki Çimlenmesi"))
        assertTrue(report.contains("Bilim: Yüzen ve Batan"))
        assertTrue(report.contains("dört bilim deneyi sonrasındaki bilgi sorularından"))
    }

    @Test fun originalHeroSkillTitleAppearsInParentReport() {
        val plan = OfflineLearningEngine.analyze(
            listOf(LearningAttempt("hero_wolf", true, 8_000L, 1L))
        )
        val report = LearningReportFormatter.format("Ada", "5–6 yaş", 1, 15, 1, 30, plan)
        assertTrue(report.contains("Yıldız Kahraman ve Bilge Kurt"))
    }

    @Test fun reportIncludesRecommendedPracticeCount() {
        val report = LearningReportFormatter.format(
            childName = "Ada",
            ageLabel = "5–6 yaş",
            stars = 0,
            score = 0,
            usedMinutes = 0,
            dailyLimitMinutes = 15,
            plan = OfflineLearningEngine.analyze(emptyList())
        )
        assertTrue(report.contains("Önerilen tekrar soru sayısı: 5"))
    }

    @Test fun reportProfileNameCannotInjectAdditionalLines() {
        val report = LearningReportFormatter.format(
            childName = "Ada\\nSahte",
            ageLabel = "5–6 yaş",
            stars = 0,
            score = 0,
            usedMinutes = 0,
            dailyLimitMinutes = 15,
            plan = OfflineLearningEngine.analyze(emptyList())
        )
        assertTrue(report.contains("Profil: Ada Sahte"))
        assertFalse(report.contains("\\nSahte"))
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
