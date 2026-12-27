package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.ArrayDeque
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager(
    context: Context,
    initialSoundEnabled: Boolean = true,
    initialVoiceEnabled: Boolean = true
) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val audioPlaybackLock = Any()
    @Volatile
    private var tts: TextToSpeech? = null
    @Volatile
    private var activeAudioTrack: AudioTrack? = null
    @Volatile
    private var ttsReady = false
    @Volatile
    private var released = false
    private val pendingSpeech = ArrayDeque<Pair<String, Boolean>>()
    private val _voiceAvailable = MutableStateFlow(false)
    val voiceAvailable: StateFlow<Boolean> = _voiceAvailable.asStateFlow()

    @Volatile
    var soundEnabled: Boolean = initialSoundEnabled
        set(value) {
            field = value
            if (!value) runCatching { activeAudioTrack?.stop() }
        }

    @Volatile
    var voiceEnabled: Boolean = initialVoiceEnabled
        set(value) {
            field = value
            if (!value) {
                synchronized(pendingSpeech) { pendingSpeech.clear() }
                runCatching { tts?.stop() }
            }
        }

    init {
        runCatching {
            tts = TextToSpeech(appContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (released) {
            runCatching { tts?.shutdown() }
            tts = null
            return
        }
        if (status == TextToSpeech.SUCCESS) {
            val trLocale = Locale.Builder().setLanguage("tr").setRegion("TR").build()
            val result = tts?.setLanguage(trLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
            if (result >= TextToSpeech.LANG_AVAILABLE) {
                tts?.setPitch(1.12f)
                tts?.setSpeechRate(0.92f)
                ttsReady = true
            } else {
                // Never silently read Turkish prompts with an unrelated language voice.
                // A Turkish-configured device may still have a usable default Turkish voice.
                val defaultLocale = Locale.getDefault()
                if (defaultLocale.language == "tr") {
                    val fallbackResult = tts?.setLanguage(defaultLocale)
                        ?: TextToSpeech.LANG_NOT_SUPPORTED
                    ttsReady = fallbackResult >= TextToSpeech.LANG_AVAILABLE
                } else {
                    ttsReady = false
                }
            }
        }
        if (released) {
            ttsReady = false
            _voiceAvailable.value = false
            runCatching { tts?.shutdown() }
            tts = null
            return
        }
        _voiceAvailable.value = ttsReady
        if (ttsReady) {
            flushPendingSpeech()
        } else {
            synchronized(pendingSpeech) { pendingSpeech.clear() }
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (released || !voiceEnabled || text.isBlank()) return
        synchronized(pendingSpeech) {
            if (!ttsReady) {
                // Keep early screen prompts until Android finishes initializing TTS.
                if (pendingSpeech.size >= 12) pendingSpeech.removeFirst()
                pendingSpeech.addLast(text to flush)
                return
            }
            speakNow(text, flush)
        }
    }

    private fun flushPendingSpeech() {
        synchronized(pendingSpeech) {
            if (!voiceEnabled) {
                pendingSpeech.clear()
                return
            }
            while (pendingSpeech.isNotEmpty() && voiceEnabled) {
                val (text, flush) = pendingSpeech.removeFirst()
                speakNow(text, flush)
            }
        }
    }

    private fun speakNow(text: String, flush: Boolean) {
        if (!voiceEnabled || text.isBlank()) return
        runCatching {
            val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, "kk_${System.nanoTime()}")
        }
    }

    fun playPop(pitchMultiplier: Float = 1f) {
        if (!soundEnabled) return
        scope.launch {
            playTone(
                startFreq = 320.0 * pitchMultiplier,
                endFreq = 680.0 * pitchMultiplier,
                durationMs = 90,
                volume = 0.45
            )
        }
    }

    fun playTap() {
        if (!soundEnabled) return
        scope.launch {
            playTone(startFreq = 520.0, endFreq = 440.0, durationMs = 55, volume = 0.3)
        }
    }

    fun playSuccessChime() {
        if (!soundEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50) // C5 E5 G5 C6
            playMelody(notes, noteDurationMs = 110, gapMs = 20, volume = 0.42)
        }
    }

    fun playCelebrationFanfare() {
        if (!soundEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 659.25, 1046.50)
            playMelody(notes, noteDurationMs = 120, gapMs = 25, volume = 0.46)
        }
    }

    fun playGentleRetry() {
        if (!soundEnabled) return
        scope.launch {
            val notes = listOf(330.0, 262.0)
            playMelody(notes, noteDurationMs = 130, gapMs = 30, volume = 0.32)
        }
    }

    fun playAnimalCue(animalId: String) {
        if (!soundEnabled) return
        scope.launch {
            when (animalId) {
                "cat" -> playTone(startFreq = 720.0, endFreq = 520.0, durationMs = 280, volume = 0.38, vibrato = 18.0)
                "dog" -> {
                    playTone(startFreq = 280.0, endFreq = 210.0, durationMs = 110, volume = 0.45)
                    Thread.sleep(55)
                    playTone(startFreq = 310.0, endFreq = 220.0, durationMs = 130, volume = 0.45)
                }
                "rabbit" -> {
                    playTone(startFreq = 900.0, endFreq = 1200.0, durationMs = 70, volume = 0.32)
                    Thread.sleep(40)
                    playTone(startFreq = 950.0, endFreq = 1280.0, durationMs = 70, volume = 0.32)
                }
                "bear" -> playTone(startFreq = 165.0, endFreq = 130.0, durationMs = 320, volume = 0.45)
                "monkey" -> {
                    playTone(startFreq = 600.0, endFreq = 920.0, durationMs = 95, volume = 0.38)
                    Thread.sleep(35)
                    playTone(startFreq = 640.0, endFreq = 1040.0, durationMs = 110, volume = 0.38)
                }
                "duck" -> {
                    playTone(startFreq = 480.0, endFreq = 390.0, durationMs = 130, volume = 0.40, vibrato = 25.0)
                    Thread.sleep(55)
                    playTone(startFreq = 470.0, endFreq = 360.0, durationMs = 150, volume = 0.40, vibrato = 25.0)
                }
                "wolf" -> playTone(startFreq = 440.0, endFreq = 880.0, durationMs = 480, volume = 0.45, vibrato = 35.0)
                else -> playPop()
            }
        }
    }

    private fun playMelody(notes: List<Double>, noteDurationMs: Int, gapMs: Long, volume: Double) {
        synchronized(audioPlaybackLock) {
            notes.forEachIndexed { index, freq ->
                playTone(startFreq = freq, endFreq = freq, durationMs = noteDurationMs, volume = volume)
                if (index < notes.lastIndex && gapMs > 0) {
                    runCatching { Thread.sleep(gapMs) }
                }
            }
        }
    }

    private fun playTone(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double,
        vibrato: Double = 0.0
    ) {
        val sampleRate = 22050
        val totalSamples = (sampleRate * durationMs) / 1000
        if (totalSamples <= 0) return
        val buffer = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val freq = startFreq + (endFreq - startFreq) * t +
                if (vibrato > 0.0) sin(2.0 * PI * 9.0 * t) * vibrato else 0.0
            phase += 2.0 * PI * freq / sampleRate
            // Warm marimba-like attack & smooth exponential decay
            val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
            val decay = exp(-3.4 * t)
            val sample = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2) * attack * decay * volume
            buffer[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        synchronized(audioPlaybackLock) {
            if (!soundEnabled) return
            var audioTrack: AudioTrack? = null
            try {
                val createdAudioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                audioTrack = createdAudioTrack
                activeAudioTrack = createdAudioTrack
                createdAudioTrack.write(buffer, 0, buffer.size)
                createdAudioTrack.play()
                Thread.sleep(durationMs.toLong() + 30L)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } catch (_: Exception) {
                // Audio effects are optional; a device audio failure must not crash a game.
            } finally {
                runCatching { audioTrack?.stop() }
                runCatching { audioTrack?.release() }
                if (activeAudioTrack === audioTrack) activeAudioTrack = null
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        soundEnabled = false
        voiceEnabled = false
        scope.cancel()
        synchronized(pendingSpeech) { pendingSpeech.clear() }
        _voiceAvailable.value = false
        ttsReady = false
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
