package com.example.audio

import java.util.Locale

/** Resolves TTS to a supported app language; Turkish is the source-language fallback. */
object SpeechLocaleResolver {
    private val supported = setOf("tr", "en", "de", "fr", "es", "ar", "ru", "it", "zh")
    fun resolve(deviceLocale: Locale): Locale {
        val language = deviceLocale.language.lowercase(Locale.ROOT)
        if (language !in supported) return Locale.forLanguageTag("tr-TR")
        return if (language == "zh") Locale.forLanguageTag("zh-CN") else deviceLocale
    }
}