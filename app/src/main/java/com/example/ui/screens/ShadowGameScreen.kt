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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.example.ui.components.ToyColorType
import com.example.ui.components.ToyShape3D
import com.example.ui.components.ToyShapeType
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class ShadowItem(
    val shape: ToyShapeType,
    val color: ToyColorType
)

private fun newShadowRound(): Pair<ShadowItem, List<ShadowItem>> {
    val shapes = ToyShapeType.entries.shuffled(Random(System.nanoTime()))
    val colors = ToyColorType.entries.shuffled(Random(System.nanoTime() + 5))
    val target = ShadowItem(shapes.first(), colors.first())
    val distractors = shapes.drop(1).take(3).mapIndexed { i, sh ->
        ShadowItem(sh, colors[(i + 1) % colors.size])
    }
    return target to (listOf(target) + distractors).shuffled(Random(System.nanoTime() + 11))
}

@Composable
fun ShadowGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onMatchSuccess: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var round by remember { mutableStateOf(newShadowRound()) }
    var roundStartedAt by remember { mutableStateOf(SystemClock.elapsedRealtime()) }
    val target = round.first
    val options = round.second

    var solved by remember { mutableStateOf(false) }
    var wrongShape by remember { mutableStateOf<ToyShapeType?>(null) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val scale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(round) {
        soundManager.speak("Bu gölge hangi şekle ait? Dikkatlice bak!")
    }

    fun pick(item: ShadowItem) {
        if (solved) return
        onAnswerAttempt("shadow_shape_recognition", item.shape == target.shape, SystemClock.elapsedRealtime() - roundStartedAt)
        if (item.shape == target.shape) {
            solved = true
            wrongShape = null
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Harika dikkat! Bu bir ${target.shape.labelTr}!")
            confettiMessage = "Doğru Gölge!"
            confettiKey += 1
            onMatchSuccess()
            scope.launch {
                scale.animateTo(1.18f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1200)
                solved = false
                round = newShadowRound()
                roundStartedAt = SystemClock.elapsedRealtime()
            }
        } else {
            wrongShape = item.shape
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Dikkatli bak, tekrar dene!")
            scope.launch {
                listOf(-12f, 12f, -8f, 8f, 0f).forEach { shake.animateTo(it, tween(45)) }
                delay(300)
                wrongShape = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF0E8FF), Color(0xFFFFF8EC))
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
                title = "Gölge Oyunu",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = BerryPurple
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Bu gölge kime ait?",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary
            )
            Text(
                text = "Dikkatini topla ve eşini bul!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            SpeakChoicesButton(
                choices = options.map { "${it.color.labelTr} ${it.shape.labelTr}" },
                soundManager = soundManager,
                accentColor = BerryPurple,
                testTag = "shadow_speak_choices"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Shadow Mystery Card
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(scale.value)
                    .clip(RoundedCornerShape(36.dp))
                    .background(Color.White)
                    .border(
                        width = 4.dp,
                        color = if (solved) MeadowGreen else BerryPurple.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(36.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(if (solved) MeadowGreen.copy(alpha = 0.14f) else Color(0xFFF1ECF8))
                )
                ToyShape3D(
                    shapeType = target.shape,
                    baseColor = if (solved) target.color.color else Color(0xFF4A4458),
                    size = 136.dp,
                    showFace = solved,
                    isSilhouette = !solved
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(options, key = { it.shape.name }) { item ->
                    val isWrong = wrongShape == item.shape
                    var hasFocus by remember(item.shape) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(if (isWrong) shake.value.roundToInt() else 0, 0) }
                            .height(132.dp)
                            .testTag("shadow_option_${item.shape.name.lowercase()}")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White)
                            .border(
                                width = if (hasFocus) 6.dp else 3.dp,
                                color = when {
                                    hasFocus -> Color(0xFF1677B8)
                                    solved && item.shape == target.shape -> MeadowGreen
                                    isWrong -> Color(0xFFFF595E)
                                    else -> BerryPurple.copy(alpha = 0.28f)
                                },
                                shape = RoundedCornerShape(28.dp)
                            )
                            .clickable(enabled = !solved) { pick(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ToyShape3D(
                                shapeType = item.shape,
                                baseColor = item.color.color,
                                size = 80.dp,
                                showFace = true
                            )
                            Text(
                                text = item.shape.labelTr,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
