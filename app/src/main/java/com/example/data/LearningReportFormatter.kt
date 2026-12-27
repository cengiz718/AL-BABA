package com.example.data

/**
 * Builds a parent-readable, shareable progress snapshot.
 * No child identifiers or device data are included beyond the chosen profile name.
 */
object LearningReportFormatter {
    fun format(
        childName: String,
        ageLabel: String,
        stars: Int,
        score: Int,
        usedMinutes: Int,
        dailyLimitMinutes: Int,
        plan: OfflineLearningPlan
    ): String = buildString {
        appendLine("KAŞİFCİ — EBEVEYN GELİŞİM RAPORU")
        appendLine("Profil: ${sanitizeProfileName(childName).ifBlank { "Çocuk" }}")
        appendLine("Yaş grubu: $ageLabel")
        appendLine("Yıldız: $stars | Puan: $score")
        appendLine("Bugünkü süre: $usedMinutes / $dailyLimitMinutes dakika")
        appendLine()
        appendLine("GENEL DEĞERLENDİRME")
        appendLine(plan.parentSummary)
        appendLine("Önerilen soru hedefi: ${plan.suggestedQuestionCount}")
        appendLine()
        appendLine("BECERİ GÖZLEMLERİ")
        if (plan.insights.isEmpty()) {
            appendLine("Henüz raporlanacak etkinlik verisi yok.")
        } else {
            plan.insights.forEach { insight ->
                val skillTitle = when (insight.skillId) {
                    "animals_food" -> "Hayvanları Tanıma ve Beslenme"
                    "number_counting" -> "Sayı Sayma ve Dikkat"
                    "memory_matching" -> "Görsel Hafıza ve Eşleştirme"
                    "odd_one_out" -> "Görsel Dikkat ve Farkı Bulma"
                    "pattern_logic" -> "Örüntü ve Mantık"
                    "shape_color" -> "Renkleri Tanıma"
                    "shape_form" -> "Şekilleri Tanıma"
                    "shape_combined" -> "Şekil ve Renk Eşleştirme"
                    "math_basket_counting" -> "Sepetle Sayma"
                    "letter_recognition" -> "Harf Tanıma"
                    "seasonal_clothing" -> "Mevsim ve Giysi Seçimi"
                    "shadow_shape_recognition" -> "Gölge ve Şekil Tanıma"
                    "science_ice" -> "Bilim: Buzun Erimesi"
                    "science_magnet" -> "Bilim: Mıknatıslar"
                    "science_plant" -> "Bilim: Bitki Çimlenmesi"
                    "science_float" -> "Bilim: Yüzen ve Batan"
                    "hero_wolf" -> "Yıldız Kahraman ve Bilge Kurt"
                    else -> CurriculumTopics.firstOrNull { it.id == insight.skillId }?.title ?: insight.skillId
                }
                appendLine("- $skillTitle: %${insight.accuracyPercent} genel başarı, %${insight.recentAccuracyPercent} son yanıt başarısı, ${insight.attempts} deneme.")
                appendLine("  Veri miktarı göstergesi: %${insight.confidencePercent}; ortalama yanıt: ${insight.averageDurationSeconds} sn; önerilen zorluk: ${insight.suggestedDifficulty}/4.")
                appendLine("  Öneri: ${insight.recommendation}")
            }
        }
        appendLine()
        appendLine("Veri miktarı göstergesi, kayıt sayısına dayalı uygulama içi bir göstergedir; istatistiksel güven aralığı değildir.")
        appendLine("Veri kapsamı: Beceri başarıları; konu etkinlikleri, hayvan besleme seçimleri, tamamlanan sayı balonu turları, hafıza kartı eşleştirmeleri, farklı olanı bul ve örüntü sorularından, şekil/renk eşleştirme sorularından, sepetle sayma ve harf tanıma etkinliklerinden, mevsim/giysi seçimi ve gölge/şekil tanıma etkinliklerinden ve dört bilim deneyi sonrasındaki bilgi sorularından hesaplanır. Boyama ve ritim gibi serbest keşif etkinlikleri doğru/yanlış ölçümü sayılmaz.")
        appendLine("Not: Bu rapor uygulama içi etkinlik gözlemleridir; klinik, psikolojik veya tanısal değerlendirme değildir.")
    }.trim()
}
