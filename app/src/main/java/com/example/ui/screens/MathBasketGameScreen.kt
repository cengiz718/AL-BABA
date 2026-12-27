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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.scale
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
import com.example.ui.components.TactileButton
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class BasketItem(
    val id: Int,
    val emoji: String,
    val name: String
)

private val NumberWordsTr = mapOf(
    1 to "Bir",
    2 to "İki",
    3 to "Üç",
    4 to "Dört",
    5 to "Beş",
    6 to "Altı",
    7 to "Yedi",
    8 to "Sekiz"
)

private fun getTargetForAge(level: AgeLevel): Int {
    return when (level) {
        AgeLevel.AGE_3_4 -> 3
        AgeLevel.AGE_5_6 -> 5
        AgeLevel.AGE_7_8 -> 7
        AgeLevel.AGE_9_10 -> 8
    }
}

private val FruitPool = listOf("🍎" to "Elma", "🍌" to "Muz", "🍓" to "Çilek", "🍊" to "Portakal", "⭐" to "Yıldız")

@Composable
fun MathBasketGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onRoundComplete: (poppedCount: Int) -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var roundStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var targetCount by remember(progress.ageLevel) { mutableIntStateOf(getTargetForAge(progress.ageLevel)) }
    val fruitPair = remember(targetCount) { FruitPool.random(Random(System.nanoTime())) }
    val availableItems = remember(targetCount, fruitPair) {
        List(targetCount + 3) { idx -> BasketItem(idx, fruitPair.first, fruitPair.second) }.shuffled(Random(System.nanoTime() + 3))
    }

    val collectedIds = remember(progress.ageLevel) { mutableStateListOf<Int>() }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val basketScale = remember { Animatable(1f) }

    LaunchedEffect(targetCount, fruitPair) {
        soundManager.speak("Sepete tam $targetCount tane ${fruitPair.second} koyalım! Haydi sayalım!")
    }

    fun collectItem(item: BasketItem) {
        if (collectedIds.contains(item.id) || collectedIds.size >= targetCount) return
        collectedIds.add(item.id)
        val countSoFar = collectedIds.size
        val word = NumberWordsTr[countSoFar] ?: "$countSoFar"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playPop(pitchMultiplier = 0.9f + countSoFar * 0.08f)
        soundManager.speak(word)

        scope.launch {
            basketScale.animateTo(1.18f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            basketScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }

        if (countSoFar == targetCount) {
            confettiMessage = "Harika! $targetCount ${fruitPair.second} toplandı!"
            confettiKey += 1
            onAnswerAttempt("math_basket_counting", true, SystemClock.elapsedRealtime() - roundStartedAt)
            onRoundComplete(targetCount)
            soundManager.playCelebrationFanfare()
            scope.launch {
                delay(500)
                soundManager.speak("Mükemmel! Tam $targetCount ${fruitPair.second} topladın!")
                delay(1400)
                val nextTarget = if (targetCount < 7) targetCount + 1 else getTargetForAge(progress.ageLevel)
                collectedIds.clear()
                targetCount = nextTarget
                roundStartedAt = SystemClock.elapsedRealtime()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE3F7FF), Color(0xFFF3FCE4), Color(0xFFFFF7E6))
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
                title = "Matematik & Sepet",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = SkyBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Target status badge
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White)
                    .border(2.5f.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SunnyTertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${collectedIds.size} / $targetCount",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                }
                Column {
                    Text(
                        text = "Sepete ${fruitPair.first} Doldur",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = InkPrimary
                    )
                    Text(
                        text = "Nesnelere dokunarak sepete at!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3D Wooden Basket Stage
            Box(
                modifier = Modifier
                    .size(220.dp, 130.dp)
                    .scale(basketScale.value)
                    .clip(RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp, topStart = 16.dp, topEnd = 16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFD9A760), Color(0xFFB57C35))
                        )
                    )
                    .border(3.dp, Color(0xFF8C581E), RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp, topStart = 16.dp, topEnd = 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🧺", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    // Display collected emojis inside basket
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        collectedIds.forEach { _ ->
                            Text(text = fruitPair.first, fontSize = 26.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Aşağıdaki ${fruitPair.second}lere dokun!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Available items in meadow
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(availableItems, key = { _, item -> item.id }) { _, item ->
                    val collected = collectedIds.contains(item.id)
                    var itemFocused by remember(item.id) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .height(96.dp)
                            .testTag("basket_item_${item.id}")
                            .onFocusChanged { itemFocused = it.isFocused }
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (collected) Color(0xFFE8E4DC) else Color.White)
                            .border(
                                width = if (itemFocused) 6.dp else 2.5f.dp,
                                color = if (itemFocused) Color(0xFF25203A) else if (collected) Color(0xFFC8BFA8) else MeadowGreen.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(enabled = !collected) { collectItem(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!collected) {
                            Text(text = item.emoji, fontSize = 44.sp)
                        } else {
                            Text(text = "✨", fontSize = 28.sp)
                        }
                    }
                }
            }

            TactileButton(
                text = "Yeniden Başla",
                onClick = {
                    soundManager.playTap()
                    collectedIds.clear()
                },
                color = SkyBlue,
                shadowColor = SkyBlueDark,
                testTag = "math_reset_button"
            )
        }

        CelebrationConfettiOverlay(
            triggerKey = confettiKey,
            message = confettiMessage
        )
    }
}
