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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.ToyOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class OddPair(
    val normalEmoji: String,
    val normalName: String,
    val oddEmoji: String,
    val oddName: String
)

private val OddPairs = listOf(
    OddPair("🍎", "Elma", "🍌", "Muz"),
    OddPair("🐱", "Kedi", "🐶", "Köpek"),
    OddPair("🚗", "Araba", "✈️", "Uçak"),
    OddPair("⭐", "Yıldız", "🌙", "Ay"),
    OddPair("🌸", "Çiçek", "🍀", "Yonca"),
    OddPair("🎈", "Balon", "🎁", "Hediye"),
    OddPair("🐰", "Tavşan", "🐻", "Ayı"),
    OddPair("🍦", "Dondurma", "🍕", "Pizza")
)

private data class OddRound(
    val items: List<String>,
    val labels: List<String>,
    val oddIndex: Int,
    val oddName: String
)

private fun createOddRound(ageLevel: com.example.data.AgeLevel): OddRound {
    val pair = OddPairs.random(Random(System.nanoTime()))
    val count = when (ageLevel) {
        com.example.data.AgeLevel.AGE_3_4 -> 3
        com.example.data.AgeLevel.AGE_5_6 -> 4
        com.example.data.AgeLevel.AGE_7_8 -> 5
        com.example.data.AgeLevel.AGE_9_10 -> 6
    }
    val oddIdx = Random(System.nanoTime() + 3).nextInt(count)
    val list = List(count) { i -> if (i == oddIdx) pair.oddEmoji else pair.normalEmoji }
    val labels = List(count) { i -> if (i == oddIdx) pair.oddName else pair.normalName }
    return OddRound(list, labels, oddIdx, pair.oddName)
}

@Composable
fun OddOneOutGameScreen(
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

    var round by remember(progress.ageLevel) { mutableStateOf(createOddRound(progress.ageLevel)) }
    var roundStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var solved by remember { mutableStateOf(false) }
    var wrongIdx by remember { mutableIntStateOf(-1) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(progress.ageLevel) {
        solved = false
        wrongIdx = -1
    }

    LaunchedEffect(round) {
        soundManager.speak("Hangisi diğerlerinden farklı? Dikkatlice bul!")
    }

    fun pick(index: Int) {
        if (solved) return
        onAnswerAttempt("odd_one_out", index == round.oddIndex, SystemClock.elapsedRealtime() - roundStartedAt)
        if (index == round.oddIndex) {
            solved = true
            wrongIdx = -1
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Aferin! Farklı olan ${round.oddName}!")
            confettiMessage = "Harika Gözler!"
            confettiKey += 1
            onSuccess()
            scope.launch {
                delay(1200)
                solved = false
                round = createOddRound(progress.ageLevel)
                roundStartedAt = SystemClock.elapsedRealtime()
            }
        } else {
            wrongIdx = index
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Bu aynı, farklı olanı ara!")
            scope.launch {
                listOf(-10f, 10f, -6f, 6f, 0f).forEach { shake.animateTo(it, tween(45)) }
                delay(300)
                wrongIdx = -1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF0DD), Color(0xFFFFF8EC))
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
                title = "Farklı Olanı Bul",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = ToyOrange
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Hangisi farklı?",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Diğerlerinden farklı olan resme dokun!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(round.items) { idx, emoji ->
                    val isWrong = wrongIdx == idx
                    val isCorrect = solved && idx == round.oddIndex
                    var hasFocus by remember(idx) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(if (isWrong) shake.value.roundToInt() else 0, 0) }
                            .height(132.dp)
                            .testTag("odd_option_$idx")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color.White)
                            .border(
                                width = if (hasFocus) 6.dp else 3.5.dp,
                                color = when {
                                    hasFocus -> Color(0xFF1677B8)
                                    isCorrect -> MeadowGreen
                                    isWrong -> CoralPrimary
                                    else -> ToyOrange.copy(alpha = 0.30f)
                                },
                                shape = RoundedCornerShape(30.dp)
                            )
                            .clickable(enabled = !solved) { pick(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = emoji, fontSize = 54.sp)
                            IconButton(
                                onClick = { soundManager.speak(round.labels[idx]) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "${round.labels[idx]} seçeneğini sesli oku",
                                    tint = ToyOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
