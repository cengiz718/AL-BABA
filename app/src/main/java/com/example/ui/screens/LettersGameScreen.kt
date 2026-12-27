package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.SpeakChoicesButton
import com.example.ui.components.TactileButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class LetterCard(
    val letter: String,
    val word: String,
    val emoji: String,
    val color: Color,
    val questionPrompt: String = "İlk harfi hangisi?",
    val spokenPrompt: String = "$letter harfi! $word! $letter harfini bulabilir misin?"
)

private val TurkishLetters = listOf(
    LetterCard("A", "Arı", "🐝", Color(0xFFFFB820)),
    LetterCard("B", "Balık", "🐟", Color(0xFF3AA8FF)),
    LetterCard("C", "Civciv", "🐥", Color(0xFF9B7653)),
    LetterCard("Ç", "Çiçek", "🌸", Color(0xFFFF66A3)),
    LetterCard("D", "Dondurma", "🍦", Color(0xFFFF8C42)),
    LetterCard("E", "Elma", "🍎", Color(0xFFFF595E)),
    LetterCard("F", "Fil", "🐘", Color(0xFF8E63F5)),
    LetterCard("G", "Güneş", "☀️", Color(0xFFFFC933)),
    LetterCard("Ğ", "Dağ", "⛰️", Color(0xFF78909C), "Dağ kelimesinin içinde hangi harf var?", "Ğ harfi. Dağ kelimesinin sonunda ğ sesini duyuyor musun?"),
    LetterCard("H", "Havuç", "🥕", Color(0xFFFF8C42)),
    LetterCard("I", "Ihlamur", "🌳", Color(0xFF5B9A68)),
    LetterCard("İ", "İnek", "🐄", Color(0xFF6AA6D9)),
    LetterCard("J", "Jet", "🛩️", Color(0xFF6D83B5)),
    LetterCard("K", "Kedi", "🐱", Color(0xFFFFA94D)),
    LetterCard("L", "Limon", "🍋", Color(0xFFFFD43B)),
    LetterCard("M", "Muz", "🍌", Color(0xFFFFD43B)),
    LetterCard("N", "Nane", "🌿", Color(0xFF4E9A51)),
    LetterCard("O", "Okul", "🏫", Color(0xFF4C9F70)),
    LetterCard("Ö", "Ördek", "🦆", Color(0xFF42C767)),
    LetterCard("P", "Panda", "🐼", Color(0xFF14B8A6)),
    LetterCard("R", "Robot", "🤖", Color(0xFF7C78D4)),
    LetterCard("S", "Su", "💧", Color(0xFF3AA8FF)),
    LetterCard("Ş", "Şemsiye", "☂️", Color(0xFF9B6DFF)),
    LetterCard("T", "Tavşan", "🐰", Color(0xFFFF66A3)),
    LetterCard("U", "Uçak", "✈️", Color(0xFF3AA8FF)),
    LetterCard("Ü", "Üzüm", "🍇", Color(0xFF8E63F5)),
    LetterCard("V", "Vazo", "🏺", Color(0xFFB58A61)),
    LetterCard("Y", "Yıldız", "⭐", Color(0xFFFFB820)),
    LetterCard("Z", "Zürafa", "🦒", Color(0xFFFF8C42))
)

@Composable
fun LettersGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onLetterMatched: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val letterSet = remember(progress.ageLevel) {
        when (progress.ageLevel) {
            com.example.data.AgeLevel.AGE_3_4 -> TurkishLetters.filter { it.letter in setOf("A", "E", "I", "İ", "O", "Ö", "U", "Ü") }
            com.example.data.AgeLevel.AGE_5_6 -> TurkishLetters.filter { it.letter in setOf("A", "B", "C", "Ç", "D", "E", "G", "H", "İ", "K", "M", "O", "S", "T", "U", "Y") }
            com.example.data.AgeLevel.AGE_7_8, com.example.data.AgeLevel.AGE_9_10 -> TurkishLetters
        }
    }
    var targetIndex by remember(progress.ageLevel) { mutableIntStateOf(0) }
    var questionStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    val target = letterSet[targetIndex % letterSet.size]
    var showcaseFocused by remember(target.letter) { mutableStateOf(false) }

    val choices = remember(targetIndex, progress.ageLevel) {
        val distractors = letterSet.filter { it.letter != target.letter }
            .shuffled(Random(System.nanoTime()))
            .take(3)
        (listOf(target) + distractors).shuffled(Random(System.nanoTime() + 9))
    }

    var solved by remember { mutableStateOf(false) }
    var wrongLetter by remember { mutableStateOf<String?>(null) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val cardScale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    fun speakPrompt() {
        soundManager.speak(target.spokenPrompt)
    }

    LaunchedEffect(targetIndex, progress.ageLevel) {
        solved = false
        wrongLetter = null
        questionStartedAt = SystemClock.elapsedRealtime()
        speakPrompt()
    }

    fun pick(card: LetterCard) {
        if (solved) return
        onAnswerAttempt("letter_recognition", card.letter == target.letter, SystemClock.elapsedRealtime() - questionStartedAt)
        if (card.letter == target.letter) {
            solved = true
            wrongLetter = null
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Harika! ${target.letter}, ${target.word}!")
            confettiMessage = "${target.letter} - ${target.word}!"
            confettiKey += 1
            onLetterMatched()
            scope.launch {
                cardScale.animateTo(1.16f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1300)
                targetIndex = (targetIndex + 1) % letterSet.size
            }
        } else {
            wrongLetter = card.letter
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Bu ${card.letter} harfi. ${target.letter} harfini bulalım!")
            scope.launch {
                listOf(-12f, 12f, -8f, 8f, 0f).forEach { shake.animateTo(it, tween(45)) }
                delay(300)
                wrongLetter = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE0FBF6), Color(0xFFFFF8EC))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopBar(
                title = "Harfleri Öğren",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = TealSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Big showcase card with emoji & word
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .scale(cardScale.value)
                    .onFocusChanged { showcaseFocused = it.isFocused }
                    .semantics {
                        contentDescription = "${target.word}. ${target.questionPrompt}. Dokunarak veya OK tuşuyla yönergeyi dinle."
                    }
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color.White)
                    .border(
                        width = if (showcaseFocused) 6.dp else 4.dp,
                        color = when {
                            showcaseFocused -> TealDark
                            solved -> MeadowGreen
                            else -> target.color.copy(alpha = 0.55f)
                        },
                        shape = RoundedCornerShape(34.dp)
                    )
                    .clickable { speakPrompt() }
                    .padding(vertical = 22.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(target.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = target.emoji, fontSize = 54.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = target.word,
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = target.questionPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileButton(
                    text = "Soruyu Dinle",
                    onClick = { speakPrompt() },
                    modifier = Modifier.weight(1f),
                    color = TealSecondary,
                    shadowColor = TealDark,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    testTag = "letter_listen_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
                SpeakChoicesButton(
                    choices = choices.map { "${it.letter}. ${it.word}" },
                    soundManager = soundManager,
                    accentColor = TealSecondary,
                    testTag = "letter_speak_choices_button",
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Big chunky 3D letter choices
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                choices.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowItems.forEach { card ->
                            val isWrong = wrongLetter == card.letter
                            val isCorrect = solved && card.letter == target.letter
                            var hasFocus by remember(card.letter) { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .offset { IntOffset(if (isWrong) shake.value.roundToInt() else 0, 0) }
                                    .height(110.dp)
                                    .testTag("letter_option_${card.letter}")
                                    .onFocusChanged { hasFocus = it.isFocused }
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(if (isCorrect) MeadowGreen else Color.White)
                                    .border(
                                        width = if (hasFocus) 6.dp else 3.5.dp,
                                        color = when {
                                            hasFocus -> Color(0xFF1677B8)
                                            isCorrect -> MeadowGreen
                                            isWrong -> CoralPrimary
                                            else -> card.color.copy(alpha = 0.5f)
                                        },
                                        shape = RoundedCornerShape(28.dp)
                                    )
                                    .clickable(enabled = !solved) { pick(card) },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = card.letter,
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontSize = 48.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isCorrect) Color.White else card.color,
                                        textAlign = TextAlign.Center
                                    )

                                }
                            }
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
