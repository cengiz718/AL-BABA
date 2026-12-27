package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.TactileButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val MemoryEmojis = listOf("🐱", "🐶", "🐰", "🍎", "⭐", "🎈", "🌸", "🚗", "🦋", "🍉", "🚀", "🐢")

private val MemorySpokenLabels = mapOf(
    "🐱" to "Kedi", "🐶" to "Köpek", "🐰" to "Tavşan", "🍎" to "Elma",
    "⭐" to "Yıldız", "🎈" to "Balon", "🌸" to "Çiçek", "🚗" to "Araba",
    "🦋" to "Kelebek", "🍉" to "Karpuz", "🚀" to "Roket", "🐢" to "Kaplumbağa"
)

private data class MemoryCard(
    val uid: Int,
    val emoji: String
)

private fun buildDeck(pairCount: Int): List<MemoryCard> {
    val chosen = MemoryEmojis.shuffled(Random(System.nanoTime())).take(pairCount.coerceIn(2, MemoryEmojis.size / 2))
    return (chosen + chosen)
        .shuffled(Random(System.nanoTime() + 17))
        .mapIndexed { idx, emoji -> MemoryCard(idx, emoji) }
}

@Composable
fun MemoryGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onWin: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val pairCount = when (progress.ageLevel) {
        com.example.data.AgeLevel.AGE_3_4 -> 2
        com.example.data.AgeLevel.AGE_5_6 -> 3
        com.example.data.AgeLevel.AGE_7_8 -> 4
        com.example.data.AgeLevel.AGE_9_10 -> 6
    }
    var deck by remember(progress.ageLevel) { mutableStateOf(buildDeck(pairCount)) }
    var pairStartedAt by remember { mutableStateOf(SystemClock.elapsedRealtime()) }
    val flippedIndices = remember(progress.ageLevel) { mutableStateListOf<Int>() }
    val matchedIndices = remember(progress.ageLevel) { mutableStateListOf<Int>() }
    var busy by remember(progress.ageLevel) { mutableStateOf(false) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }

    fun resetGame() {
        deck = buildDeck(pairCount)
        pairStartedAt = SystemClock.elapsedRealtime()
        flippedIndices.clear()
        matchedIndices.clear()
        busy = false
    }

    LaunchedEffect(Unit) {
        soundManager.speak("Aynı resimli kartları eşleştir!")
    }

    fun onCardTap(index: Int) {
        if (busy || flippedIndices.contains(index) || matchedIndices.contains(index)) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playTap()
        if (flippedIndices.isEmpty()) pairStartedAt = SystemClock.elapsedRealtime()
        flippedIndices.add(index)
        soundManager.speak(MemorySpokenLabels[deck[index].emoji] ?: "Resim")

        if (flippedIndices.size == 2) {
            busy = true
            val a = flippedIndices[0]
            val b = flippedIndices[1]
            val isMatch = deck[a].emoji == deck[b].emoji
            onAnswerAttempt("memory_matching", isMatch, SystemClock.elapsedRealtime() - pairStartedAt)
            if (isMatch) {
                scope.launch {
                    delay(280)
                    matchedIndices.add(a)
                    matchedIndices.add(b)
                    flippedIndices.clear()
                    soundManager.playSuccessChime()
                    if (matchedIndices.size == deck.size) {
                        confettiMessage = "Harika Hafıza!"
                        confettiKey += 1
                        soundManager.playCelebrationFanfare()
                        soundManager.speak("Tebrikler! Tüm eşleri buldun!")
                        onWin()
                        delay(1500)
                        resetGame()
                    }
                    busy = false
                }
            } else {
                scope.launch {
                    delay(650)
                    soundManager.playGentleRetry()
                    flippedIndices.clear()
                    busy = false
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEE6FF), Color(0xFFFFF8EC))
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
                title = "Hafıza Kartları",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = BerryPurple
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Eşlerini Bul!",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Text(
                text = "${matchedIndices.size / 2} / ${deck.size / 2} eşleşme tamamlandı",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(22.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 110.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(deck, key = { _, c -> c.uid }) { idx, card ->
                    val isMatched = matchedIndices.contains(idx)
                    val isFaceUp = isMatched || flippedIndices.contains(idx)
                    var hasFocus by remember(card.uid) { mutableStateOf(false) }
                    val scale by animateFloatAsState(
                        targetValue = if (isFaceUp) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "card_scale"
                    )
                    Box(
                        modifier = Modifier
                            .scale(scale)
                            .height(108.dp)
                            .testTag("memory_card_$idx")
                            .semantics {
                                contentDescription = when {
                                    isMatched -> "${MemorySpokenLabels[card.emoji] ?: "Resim"}, eşleşti"
                                    isFaceUp -> MemorySpokenLabels[card.emoji] ?: "Açık resim"
                                    else -> "Kapalı hafıza kartı, açmak için seç"
                                }
                                role = Role.Button
                            }
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                when {
                                    isMatched -> MeadowGreen.copy(alpha = 0.22f)
                                    isFaceUp -> Color.White
                                    else -> BerryPurple
                                }
                            )
                            .border(
                                width = if (hasFocus) 6.dp else 3.dp,
                                color = when {
                                    hasFocus -> SkyBlueDark
                                    isMatched -> MeadowGreen
                                    isFaceUp -> SunnyTertiary
                                    else -> Color.White.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(26.dp)
                            )
                            .clickable(enabled = !isFaceUp && !busy) { onCardTap(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isFaceUp) {
                            Text(text = card.emoji, fontSize = 48.sp)
                        } else {
                            Text(
                                text = "?",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            TactileButton(
                text = "Yeniden Karıştır",
                onClick = {
                    soundManager.playTap()
                    resetGame()
                },
                color = BerryPurple,
                shadowColor = BerryPurpleDark,
                testTag = "memory_reset_button"
            )
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
