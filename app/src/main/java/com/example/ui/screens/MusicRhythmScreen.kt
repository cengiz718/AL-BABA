package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.TactileButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblePink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.ToyOrange
import com.example.ui.theme.ToyRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class XylophoneBar(
    val noteName: String,
    val pitchMultiplier: Float,
    val color: Color,
    val heightFraction: Float
)

private val OrffBars = listOf(
    XylophoneBar("Do", 0.72f, ToyRed, 0.96f),
    XylophoneBar("Re", 0.82f, ToyOrange, 0.88f),
    XylophoneBar("Mi", 0.92f, SunnyTertiary, 0.81f),
    XylophoneBar("Fa", 1.00f, MeadowGreen, 0.74f),
    XylophoneBar("Sol", 1.12f, SkyBlue, 0.67f),
    XylophoneBar("La", 1.25f, BerryPurple, 0.60f),
    XylophoneBar("Si", 1.40f, BubblePink, 0.54f)
)

@Composable
fun MusicRhythmScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onPlayReward: () -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var activeBar by remember { mutableIntStateOf(-1) }
    var tapCount by remember { mutableIntStateOf(0) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }

    fun playBar(index: Int) {
        val bar = OrffBars[index]
        activeBar = index
        tapCount += 1
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playPop(pitchMultiplier = bar.pitchMultiplier)
        soundManager.speak(bar.noteName)
        if (tapCount % 10 == 0) {
            confettiMessage = "Harika Ritim!"
            confettiKey += 1
            onPlayReward()
        }
        scope.launch {
            delay(180)
            if (activeBar == index) activeBar = -1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF3E6), Color(0xFFFFE5F1))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopBar(
                title = "Müzik & Ritim",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = CoralPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Orff Ksilofon",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary
            )
            Text(
                text = "Renkli tuşlara dokun, kendi melodini çal!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Playable 3D Xylophone Bars
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OrffBars.forEachIndexed { idx, bar ->
                    val isPressed = activeBar == idx
                    var hasFocus by remember(idx) { mutableStateOf(false) }
                    val verticalPad by animateDpAsState(
                        targetValue = if (isPressed) 3.dp else 0.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessHigh),
                        label = "bar_press"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bar.heightFraction)
                            .height(54.dp)
                            .padding(top = verticalPad)
                            .testTag("music_bar_${bar.noteName.lowercase()}")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(18.dp))
                            .background(bar.color)
                            .border(
                                width = when {
                                    hasFocus -> 5.dp
                                    isPressed -> 4.dp
                                    else -> 2.dp
                                },
                                color = if (hasFocus) BerryPurple else Color.White,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { playBar(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.7f))
                            )
                            Text(
                                text = bar.noteName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.7f))
                            )
                        }
                    }
                }
            }

            TactileButton(
                text = "Neşeli Melodi Çal ♪",
                onClick = {
                    soundManager.playCelebrationFanfare()
                    confettiMessage = "Harika Müzik!"
                    confettiKey += 1
                    onPlayReward()
                },
                color = CoralPrimary,
                shadowColor = Color(0xFFD94A2A),
                testTag = "music_melody_button"
            )
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
