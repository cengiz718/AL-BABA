package com.example.ui.screens

import androidx.activity.compose.BackHandler
import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.ToyBlue
import com.example.ui.theme.ToyGreen
import com.example.ui.theme.ToyOrange
import com.example.ui.theme.ToyPurple
import com.example.ui.theme.ToyRed
import com.example.ui.theme.ToyYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val NumberWordsTr = mapOf(
    1 to "Bir",
    2 to "İki",
    3 to "Üç",
    4 to "Dört",
    5 to "Beş",
    6 to "Altı",
    7 to "Yedi",
    8 to "Sekiz",
    9 to "Dokuz",
    10 to "On"
)

private val BalloonPalette = listOf(ToyRed, ToyYellow, ToyBlue, ToyGreen, ToyOrange, ToyPurple)

@Composable
fun NumbersGameScreen(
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

    val targetRange = when (progress.ageLevel) {
        com.example.data.AgeLevel.AGE_3_4 -> 1..4
        com.example.data.AgeLevel.AGE_5_6 -> 2..6
        com.example.data.AgeLevel.AGE_7_8 -> 3..8
        com.example.data.AgeLevel.AGE_9_10 -> 4..10
    }
    var roundStartedAt by remember(progress.ageLevel) { mutableStateOf(SystemClock.elapsedRealtime()) }
    var targetCount by remember(progress.ageLevel) {
        mutableIntStateOf(targetRange.first.coerceAtLeast(2))
    }
    val poppedIds = remember(progress.ageLevel) { mutableStateListOf<Int>() }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }

    val balloonColors = remember(targetCount) {
        List(targetCount) { i -> BalloonPalette[i % BalloonPalette.size] }
    }

    val infinite = rememberInfiniteTransition(label = "balloon_bob")
    val bobOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    fun startNewRound(nextCount: Int? = null) {
        roundStartedAt = SystemClock.elapsedRealtime()
        poppedIds.clear()
        targetCount = nextCount ?: targetRange.random(Random(System.nanoTime()))
    }

    LaunchedEffect(targetCount) {
        soundManager.speak("$targetCount balonu tek tek patlat ve sayalım!")
    }

    fun popBalloon(id: Int) {
        if (poppedIds.contains(id)) return
        poppedIds.add(id)
        val countSoFar = poppedIds.size
        val word = NumberWordsTr[countSoFar] ?: "$countSoFar"
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playPop(pitchMultiplier = 0.85f + countSoFar * 0.08f)
        soundManager.speak(word)

        if (countSoFar == targetCount) {
            confettiMessage = "Aferin! $targetCount balon!"
            confettiKey += 1
            onAnswerAttempt("number_counting", true, SystemClock.elapsedRealtime() - roundStartedAt)
            onRoundComplete(targetCount)
            soundManager.playCelebrationFanfare()
            scope.launch {
                delay(400)
                soundManager.speak("Harika saydın! Tam $targetCount balon!")
                delay(1400)
                val next = if (targetCount < targetRange.last) targetCount + 1 else targetRange.first
                startNewRound(next)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFCDEEFF), Color(0xFFEBF7FF), Color(0xFFFFF8EC))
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
                title = "Sayı Balonları",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = SkyBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Big target number counter card
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .border(3.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SunnyTertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${poppedIds.size}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                }
                Column {
                    Text(
                        text = "Hedef: $targetCount Balon",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = "Balonlara dokunarak say!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Balloon field arranged neatly in rows
            val rows = (0 until targetCount).chunked(3)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { rowIds ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowIds.forEach { idx ->
                            val isPopped = poppedIds.contains(idx)
                            val poppedOrder = poppedIds.indexOf(idx) + 1
                            var hasFocus by remember(idx) { mutableStateOf(false) }
                            val bob = if (idx % 2 == 0) bobOffset else -bobOffset
                            Box(
                                modifier = Modifier
                                    .size(96.dp, 118.dp)
                                    .offset(y = if (isPopped) 0.dp else bob.dp)
                                    .testTag("balloon_item_$idx")
                                    .semantics {
                                        contentDescription = if (isPopped) {
                                            "Patlatılmış balon, sayım sırası $poppedOrder"
                                        } else {
                                            "Balon ${idx + 1}, patlatmak için seç"
                                        }
                                        role = Role.Button
                                    }
                                    .onFocusChanged { hasFocus = it.isFocused }
                                    .border(
                                        width = if (hasFocus) 5.dp else 0.dp,
                                        color = if (hasFocus) SkyBlueDark else Color.Transparent,
                                        shape = RoundedCornerShape(28.dp)
                                    )
                                    .clickable(enabled = !isPopped) { popBalloon(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isPopped) {
                                    Balloon3D(
                                        color = balloonColors[idx],
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(SunnyTertiary.copy(alpha = 0.25f))
                                            .border(2.5.dp, SunnyTertiary, RoundedCornerShape(50)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$poppedOrder",
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TactileButton(
                text = "Yeni Balonlar",
                onClick = {
                    soundManager.playTap()
                    startNewRound()
                },
                color = SkyBlue,
                shadowColor = SkyBlueDark,
                testTag = "numbers_new_round_button"
            )
        }

        CelebrationConfettiOverlay(
            triggerKey = confettiKey,
            message = confettiMessage
        )
    }
}

@Composable
private fun Balloon3D(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Curly string
        val stringPath = Path().apply {
            moveTo(cx, h * 0.72f)
            quadraticTo(cx - 10f, h * 0.84f, cx + 8f, h * 0.96f)
        }
        drawPath(
            stringPath,
            color = Color(0xFF9C94B0),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        // Knot
        val knot = Path().apply {
            moveTo(cx - 8f, h * 0.74f)
            lineTo(cx, h * 0.67f)
            lineTo(cx + 8f, h * 0.74f)
            close()
        }
        drawPath(knot, color = color)

        // Glossy 3D Balloon body
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.65f), color, color.copy(alpha = 0.88f)),
                center = Offset(cx - w * 0.16f, h * 0.24f),
                radius = w * 0.70f
            ),
            topLeft = Offset(w * 0.06f, h * 0.04f),
            size = Size(w * 0.88f, h * 0.66f)
        )

        // Specular highlight bean
        drawOval(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.24f, h * 0.14f),
            size = Size(w * 0.18f, h * 0.12f)
        )
    }
}
