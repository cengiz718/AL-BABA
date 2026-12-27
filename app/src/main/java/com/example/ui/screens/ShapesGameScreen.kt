package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusGroup
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.ToyColorType
import com.example.ui.components.ToyShape3D
import com.example.ui.components.ToyShapeType
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class MatchMode(val label: String) {
    BOTH("Renk & Şekil"),
    COLOR("Renkler"),
    SHAPE("Şekiller")
}

private data class ShapeOption(
    val id: String,
    val shape: ToyShapeType,
    val color: ToyColorType
)

private data class ShapeChallenge(
    val target: ShapeOption,
    val options: List<ShapeOption>,
    val promptText: String,
    val speechText: String
)

private val PraiseMessages = listOf("Harika!", "Aferin Sana!", "Süpersin!", "Bravo Kâşif!")

private fun generateChallenge(mode: MatchMode, roundNumber: Int, ageLevel: com.example.data.AgeLevel): ShapeChallenge {
    val shapes = ToyShapeType.entries
    val colors = ToyColorType.entries
    val targetShape = shapes.random()
    val targetColor = colors.random()
    val target = ShapeOption("${targetShape.name}_${targetColor.name}", targetShape, targetColor)

    val optionCount = when (ageLevel) {
        com.example.data.AgeLevel.AGE_3_4 -> 2
        com.example.data.AgeLevel.AGE_5_6 -> if (roundNumber < 2) 2 else 3
        com.example.data.AgeLevel.AGE_7_8 -> if (roundNumber < 2) 3 else 4
        com.example.data.AgeLevel.AGE_9_10 -> 4
    }
    val choices = mutableListOf(target)
    var guard = 0
    while (choices.size < optionCount && guard < 40) {
        guard++
        val candidate = when (mode) {
            MatchMode.COLOR -> {
                val c = colors.random()
                ShapeOption("${targetShape.name}_${c.name}", targetShape, c)
            }
            MatchMode.SHAPE -> {
                val s = shapes.random()
                ShapeOption("${s.name}_${targetColor.name}", s, targetColor)
            }
            MatchMode.BOTH -> {
                val s = shapes.random()
                val c = colors.random()
                ShapeOption("${s.name}_${c.name}", s, c)
            }
        }
        val duplicate = when (mode) {
            MatchMode.COLOR -> choices.any { it.color == candidate.color }
            MatchMode.SHAPE -> choices.any { it.shape == candidate.shape }
            MatchMode.BOTH -> choices.any { it.shape == candidate.shape && it.color == candidate.color }
        }
        if (!duplicate) choices.add(candidate)
    }
    choices.shuffle(Random(System.nanoTime()))

    val (prompt, speech) = when (mode) {
        MatchMode.COLOR -> "${targetColor.labelTr} olanı bul!" to "${targetColor.labelTr} rengi bulabilir misin?"
        MatchMode.SHAPE -> "${targetShape.labelTr} şeklini bul!" to "${targetShape.genitiveTr} bulup dokun!"
        MatchMode.BOTH -> "${targetColor.labelTr} ${targetShape.labelTr}" to "${targetColor.labelTr} ${targetShape.genitiveTr} eşleştir!"
    }
    return ShapeChallenge(target, choices, prompt, speech)
}

@Composable
fun ShapesGameScreen(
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

    var mode by remember { mutableStateOf(MatchMode.BOTH) }
    var round by remember(progress.ageLevel) { mutableIntStateOf(0) }
    var challenge by remember(progress.ageLevel) { mutableStateOf(generateChallenge(MatchMode.BOTH, 0, progress.ageLevel)) }
    var challengeStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var isSolved by remember { mutableStateOf(false) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    var wrongOptionId by remember { mutableStateOf<String?>(null) }

    val pedestalScale = remember { Animatable(1f) }
    val shakeOffset = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "float")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    LaunchedEffect(progress.ageLevel) {
        mode = MatchMode.BOTH
        round = 0
        isSolved = false
        wrongOptionId = null
        challenge = generateChallenge(mode, round, progress.ageLevel)
    }

    LaunchedEffect(challenge) {
        soundManager.speak(challenge.speechText)
    }

    fun nextChallenge(newMode: MatchMode = mode) {
        mode = newMode
        isSolved = false
        wrongOptionId = null
        round += 1
        challenge = generateChallenge(newMode, round, progress.ageLevel)
        challengeStartedAt = SystemClock.elapsedRealtime()
    }

    fun checkAnswer(option: ShapeOption) {
        if (isSolved) return
        val matched = when (mode) {
            MatchMode.COLOR -> option.color == challenge.target.color
            MatchMode.SHAPE -> option.shape == challenge.target.shape
            MatchMode.BOTH -> option.shape == challenge.target.shape && option.color == challenge.target.color
        }
        val skillId = when (mode) {
            MatchMode.COLOR -> "shape_color"
            MatchMode.SHAPE -> "shape_form"
            MatchMode.BOTH -> "shape_combined"
        }
        onAnswerAttempt(skillId, matched, SystemClock.elapsedRealtime() - challengeStartedAt)
        if (matched) {
            isSolved = true
            wrongOptionId = null
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            val praise = PraiseMessages.random()
            confettiMessage = praise
            confettiKey += 1
            soundManager.playSuccessChime()
            soundManager.speak("$praise ${challenge.target.color.labelTr} ${challenge.target.shape.labelTr}!")
            onMatchSuccess()
            scope.launch {
                pedestalScale.animateTo(1.22f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                pedestalScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1200)
                nextChallenge()
            }
        } else {
            wrongOptionId = option.id
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Tekrar dene bakalım!")
            scope.launch {
                shakeOffset.snapTo(0f)
                listOf(-14f, 14f, -10f, 10f, 0f).forEach { target ->
                    shakeOffset.animateTo(target, tween(45))
                }
                delay(350)
                wrongOptionId = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE6F7FF), CreamBackground, Color(0xFFFFF3E0))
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
                title = "Renk & Şekil 3D",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = TealSecondary
            )

            // Mode selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                MatchMode.entries.forEach { m ->
                    val selected = mode == m
                    var modeFocused by remember(m) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .onFocusChanged { modeFocused = it.isFocused }
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) TealSecondary else Color.White)
                            .border(
                                width = if (modeFocused) 4.dp else 2.dp,
                                color = if (modeFocused) Color(0xFF1677B8) else if (selected) TealSecondary else TealSecondary.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                soundManager.playTap()
                                round = 0
                                nextChallenge(m)
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = m.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (selected) Color.White else InkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Voice Prompt Pill
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .border(2.dp, SunnyTertiary.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .clickable {
                        soundManager.playTap()
                        soundManager.speak(challenge.speechText)
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "Sesli dinle",
                    tint = CoralPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = challenge.promptText,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3D Target Pedestal
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(pedestalScale.value)
                    .clip(RoundedCornerShape(36.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFFFF5E4))
                        )
                    )
                    .border(
                        width = 4.dp,
                        color = if (isSolved) MeadowGreen else challenge.target.color.color.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(36.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Soft glow circle behind 3D toy
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSolved) MeadowGreen.copy(alpha = 0.16f)
                            else challenge.target.color.color.copy(alpha = 0.12f)
                        )
                )
                ToyShape3D(
                    shapeType = challenge.target.shape,
                    baseColor = challenge.target.color.color,
                    size = 138.dp,
                    showFace = true,
                    isSilhouette = false,
                    modifier = Modifier.offset(y = floatY.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Doğru bloğa dokun veya yukarı sürükle!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Choice Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(challenge.options, key = { it.id }) { option ->
                    var dragOffset by remember(challenge.target.id, option.id) {
                        mutableStateOf(Offset.Zero)
                    }
                    val isWrong = wrongOptionId == option.id
                    var hasFocus by remember(option.id) { mutableStateOf(false) }
                    val isDragging = dragOffset != Offset.Zero
                    val borderColor = when {
                        hasFocus -> Color(0xFF1677B8)
                        isSolved && option == challenge.target -> MeadowGreen
                        isWrong -> Color(0xFFFF595E)
                        else -> option.color.color.copy(alpha = 0.35f)
                    }

                    Box(
                        modifier = Modifier
                            .zIndex(if (isDragging) 10f else 0f)
                            .offset {
                                val xShift = if (isWrong) shakeOffset.value.roundToInt() else dragOffset.x.roundToInt()
                                IntOffset(xShift, dragOffset.y.roundToInt())
                            }
                            .scale(if (isDragging) 1.08f else 1f)
                            .height(132.dp)
                            .testTag("shape_option_${option.shape.name.lowercase()}_${option.color.name.lowercase()}")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White)
                            .border(3.dp, borderColor, RoundedCornerShape(28.dp))
                            .clickable(enabled = !isSolved) { checkAnswer(option) }
                            .pointerInput(challenge.target.id, option.id, isSolved) {
                                if (!isSolved) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (dragOffset.y < -95f) {
                                                checkAnswer(option)
                                            }
                                            dragOffset = Offset.Zero
                                        },
                                        onDragCancel = { dragOffset = Offset.Zero },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                        }
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            ToyShape3D(
                                shapeType = option.shape,
                                baseColor = option.color.color,
                                size = 78.dp,
                                showFace = true
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (mode) {
                                    MatchMode.COLOR -> option.color.labelTr
                                    MatchMode.SHAPE -> option.shape.labelTr
                                    MatchMode.BOTH -> "${option.color.labelTr} ${option.shape.labelTr}"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InkPrimary,
                                maxLines = 1
                            )
                            IconButton(
                                onClick = {
                                    val label = when (mode) {
                                        MatchMode.COLOR -> option.color.labelTr
                                        MatchMode.SHAPE -> option.shape.labelTr
                                        MatchMode.BOTH -> "${option.color.labelTr} ${option.shape.labelTr}"
                                    }
                                    soundManager.speak(label)
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Seçeneği sesli oku",
                                    tint = option.color.color,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Skip / New challenge button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.85f))
                    .border(1.5.dp, TealSecondary.copy(alpha = 0.3f), RoundedCornerShape(50))
                    .clickable {
                        soundManager.playTap()
                        nextChallenge()
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = TealSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Yeni Şekil",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = InkPrimary
                )
            }
        }

        CelebrationConfettiOverlay(
            triggerKey = confettiKey,
            message = confettiMessage
        )
    }
}
