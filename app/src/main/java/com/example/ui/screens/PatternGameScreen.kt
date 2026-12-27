package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.AgeLevel
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.SpeakChoicesButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class PatternRound(
    val sequence: List<String>,
    val answer: String,
    val choices: List<String>,
    val levelLabel: String
)

private val PatternSets = listOf(
    listOf("🔴", "🔵", "🟡"),
    listOf("🐱", "🐶", "🐰"),
    listOf("🍎", "🍌", "🍇"),
    listOf("⭐", "🌙", "☀️"),
    listOf("🚗", "✈️", "🚢")
)

private fun patternChoiceSpeech(emoji: String): String = when (emoji) {
    "🔴" -> "Kırmızı daire"
    "🔵" -> "Mavi daire"
    "🟡" -> "Sarı daire"
    "🐱" -> "Kedi"
    "🐶" -> "Köpek"
    "🐰" -> "Tavşan"
    "🍎" -> "Elma"
    "🍌" -> "Muz"
    "🍇" -> "Üzüm"
    "⭐" -> "Yıldız"
    "🌙" -> "Ay"
    "☀️" -> "Güneş"
    "🚗" -> "Araba"
    "✈️" -> "Uçak"
    "🚢" -> "Gemi"
    else -> "Seçenek"
}

private fun newPatternRound(ageLevel: AgeLevel): PatternRound {
    val set = PatternSets.random(Random(System.nanoTime()))
    val a = set[0]
    val b = set[1]
    val c = set[2]
    return when (ageLevel) {
        AgeLevel.AGE_3_4 -> {
            PatternRound(
                sequence = listOf(a, b, a),
                answer = b,
                choices = listOf(a, b).shuffled(Random(System.nanoTime() + 9)),
                levelLabel = "3-4 Yaş • Basit AB"
            )
        }
        AgeLevel.AGE_5_6 -> {
            PatternRound(
                sequence = listOf(a, b, a, b, a),
                answer = b,
                choices = listOf(a, b, c).shuffled(Random(System.nanoTime() + 9)),
                levelLabel = "5-6 Yaş • İkili Örüntü"
            )
        }
        AgeLevel.AGE_7_8 -> {
            PatternRound(
                sequence = listOf(a, b, c, a, b),
                answer = c,
                choices = listOf(a, b, c).shuffled(Random(System.nanoTime() + 9)),
                levelLabel = "7-8 Yaş • Üçlü Örüntü"
            )
        }
        AgeLevel.AGE_9_10 -> {
            PatternRound(
                sequence = listOf(a, b, c, a, b, c, a),
                answer = b,
                choices = listOf(a, b, c).shuffled(Random(System.nanoTime() + 9)),
                levelLabel = "9-10 Yaş • İleri Örüntü"
            )
        }
    }
}

@Composable
fun PatternGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onSuccess: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var round by remember(progress.ageLevel) { mutableStateOf(newPatternRound(progress.ageLevel)) }
    var roundStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var solved by remember { mutableStateOf(false) }
    var wrongChoice by remember { mutableStateOf<String?>(null) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(round) {
        soundManager.speak("Sıraya göre boş yere hangisi gelmeli?")
    }

    fun pick(choice: String) {
        if (solved) return
        onAnswerAttempt("pattern_logic", choice == round.answer, SystemClock.elapsedRealtime() - roundStartedAt)
        if (choice == round.answer) {
            solved = true
            wrongChoice = null
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Süper zekâ! Doğru sırayı buldun!")
            confettiMessage = "Harika Mantık!"
            confettiKey += 1
            onSuccess()
            scope.launch {
                delay(1250)
                solved = false
                round = newPatternRound(progress.ageLevel)
                roundStartedAt = SystemClock.elapsedRealtime()
            }
        } else {
            wrongChoice = choice
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Sıraya tekrar bak, bulabilirsin!")
            scope.launch {
                listOf(-10f, 10f, -6f, 6f, 0f).forEach { shake.animateTo(it, tween(45)) }
                delay(300)
                wrongChoice = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4DC), Color(0xFFFFE9E2))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopBar(
                title = "Örüntü & Zeka",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = CoralPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CoralPrimary.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = round.levelLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = CoralPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Sıradaki hangisi?",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Text(
                text = "Örüntüyü tamamla, yıldız kazan!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))
            SpeakChoicesButton(
                choices = round.choices.map(::patternChoiceSpeech),
                soundManager = soundManager,
                accentColor = CoralPrimary,
                testTag = "pattern_speak_choices"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sequence Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .border(3.dp, SunnyTertiary.copy(alpha = 0.6f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 10.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                round.sequence.forEach { emoji ->
                    Text(text = emoji, fontSize = 30.sp)
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (solved) MeadowGreen.copy(alpha = 0.22f) else SunnyTertiary.copy(alpha = 0.25f))
                        .border(
                            width = 2.5.dp,
                            color = if (solved) MeadowGreen else CoralPrimary,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (solved) round.answer else "?",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = CoralPrimary,
                        fontSize = 26.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(42.dp))

            // Answer Choices Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                round.choices.forEachIndexed { idx, emoji ->
                    val isWrong = wrongChoice == emoji
                    val isCorrect = solved && emoji == round.answer
                    var hasFocus by remember(emoji) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset(if (isWrong) shake.value.roundToInt() else 0, 0) }
                            .height(112.dp)
                            .testTag("pattern_choice_$idx")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White)
                            .border(
                                width = if (hasFocus) 6.dp else 3.5.dp,
                                color = when {
                                    hasFocus -> Color(0xFF1677B8)
                                    isCorrect -> MeadowGreen
                                    isWrong -> SunnyTertiary
                                    else -> CoralPrimary.copy(alpha = 0.30f)
                                },
                                shape = RoundedCornerShape(28.dp)
                            )
                            .clickable(enabled = !solved) { pick(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 50.sp)
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
