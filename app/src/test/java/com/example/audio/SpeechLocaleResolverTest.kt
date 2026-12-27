package com.example.audio

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class SpeechLocaleResolverTest {
    @Test fun supportedLanguageIsPreserved() { assertEquals("de", SpeechLocaleResolver.resolve(Locale.GERMANY).language) }
    @Test fun unsupportedLanguageFallsBackToTurkish() { assertEquals("tr", SpeechLocaleResolver.resolve(Locale.JAPAN).language) }
    @Test fun chineseUsesSimplifiedChineseVoiceTag() { assertEquals("zh-CN", SpeechLocaleResolver.resolve(Locale.CHINA).toLanguageTag()) }
}