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
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.onFocusChanged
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
import com.example.ui.components.TactileButton
import com.example.ui.components.SpeakChoicesButton
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class SeasonOutfit(
    val id: String,
    val seasonName: String,
    val weatherEmoji: String,
    val skyTop: Color,
    val skyBottom: Color,
    val speechPrompt: String,
    val correctClothing: Pair<String, String>,
    val choices: List<Pair<String, String>>
)

private val SeasonRounds = listOf(
    SeasonOutfit(
        id = "winter",
        seasonName = "Kış Mevsimi",
        weatherEmoji = "❄️⛄🌨️",
        skyTop = Color(0xFFD6EEFF),
        skyBottom = Color(0xFFF3FAFF),
        speechPrompt = "Kış geldi ve kar yağıyor! Üşümemek için hangisini giymeliyiz?",
        correctClothing = "🧥" to "Mont ve Bere",
        choices = listOf(
            "🧥" to "Mont ve Bere",
            "🩳" to "Şort",
            "🕶️" to "Güneş Gözlüğü"
        )
    ),
    SeasonOutfit(
        id = "summer",
        seasonName = "Yaz Mevsimi",
        weatherEmoji = "☀️🏖️🌻",
        skyTop = Color(0xFFFFF3C4),
        skyBottom = Color(0xFFFFFBF0),
        speechPrompt = "Yaz geldi ve güneş çok sıcak! Hangisini takmalıyız?",
        correctClothing = "🕶️" to "Şapka & Gözlük",
        choices = listOf(
            "🧤" to "Eldiven",
            "🕶️" to "Şapka & Gözlük",
            "🧣" to "Atkı"
        )
    ),
    SeasonOutfit(
        id = "autumn",
        seasonName = "Sonbahar",
        weatherEmoji = "🍂🌧️🍁",
        skyTop = Color(0xFFFFE5CC),
        skyBottom = Color(0xFFFFF7EF),
        speechPrompt = "Sonbahar geldi ve yağmur yağıyor! Islanmamak için hangisini alırız?",
        correctClothing = "☂️" to "Şemsiye",
        choices = listOf(
            "👙" to "Mayo",
            "☂️" to "Şemsiye",
            "🩴" to "Terlik"
        )
    ),
    SeasonOutfit(
        id = "spring",
        seasonName = "İlkbahar",
        weatherEmoji = "🌸🦋🌈",
        skyTop = Color(0xFFE0FAEA),
        skyBottom = Color(0xFFF6FFF9),
        speechPrompt = "İlkbahar geldi, çiçekler açtı! Parkta oynamak için hangisini giyeriz?",
        correctClothing = "👟" to "Spor Ayakkabı",
        choices = listOf(
            "👟" to "Spor Ayakkabı",
            "🎿" to "Kayak Botu",
            "🧣" to "Kalın Atkı"
        )
    )
)

@Composable
fun SeasonsGameScreen(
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

    var roundIndex by remember { mutableIntStateOf(0) }
    var roundStartedAt by remember { mutableStateOf(SystemClock.elapsedRealtime()) }
    val round = SeasonRounds[roundIndex]
    var dressed by remember(roundIndex) { mutableStateOf(false) }
    var wrongHint by remember(roundIndex) { mutableStateOf<String?>(null) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val characterScale = remember { Animatable(1f) }
    val gentleWiggle = remember { Animatable(0f) }

    LaunchedEffect(roundIndex) {
        soundManager.speak(round.speechPrompt)
    }

    fun pickClothing(item: Pair<String, String>) {
        if (dressed) return
        onAnswerAttempt("seasonal_clothing", item.second == round.correctClothing.second, SystemClock.elapsedRealtime() - roundStartedAt)
        if (item.second == round.correctClothing.second) {
            dressed = true
            wrongHint = null
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Harika! ${round.seasonName} için ${item.second} seçtin!")
            confettiMessage = "Harika Seçim!"
            confettiKey += 1
            onSuccess()
            scope.launch {
                characterScale.animateTo(1.16f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                characterScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1500)
                roundIndex = (roundIndex + 1) % SeasonRounds.size
                roundStartedAt = SystemClock.elapsedRealtime()
            }
        } else {
            wrongHint = item.second
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Bir daha düşün! ${round.seasonName} için daha uygun olan hangisi?")
            scope.launch {
                listOf(-10f, 10f, -6f, 6f, 0f).forEach { gentleWiggle.animateTo(it, tween(45)) }
                delay(400)
                wrongHint = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(round.skyTop, round.skyBottom))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopBar(
                title = "Doğa & Mevsimler",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = MeadowGreen
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Season chip row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                SeasonRounds.forEachIndexed { idx, s ->
                    val selected = idx == roundIndex
                    var tabFocused by remember(s.id) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .focusable()
                            .onFocusChanged { tabFocused = it.isFocused }
                            .testTag("season_tab_$idx")
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) MeadowGreen else Color.White)
                            .border(
                                width = if (tabFocused) 5.dp else 1.5.dp,
                                color = if (tabFocused) Color(0xFF1677B8) else MeadowGreen.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                soundManager.playTap()
                                roundIndex = idx
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = s.seasonName.replace(" Mevsimi", ""),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else InkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Character & weather stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .scale(characterScale.value)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color.White)
                    .border(
                        width = 3.5.dp,
                        color = if (dressed) MeadowGreen else SkyBlue.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(34.dp)
                    )
                    .padding(vertical = 22.dp, horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = round.weatherEmoji, fontSize = 30.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(SunnyTertiary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (dressed) "${round.correctClothing.first}😊" else "🧒",
                        fontSize = if (dressed) 42.sp else 58.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (dressed) "Yaşasın! Hazırım!" else "${round.seasonName} geldi!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (wrongHint != null) "Hımm, tekrar deneyelim!" else "Beni uygun giydir!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            TactileButton(
                text = "İpucunu Dinle",
                onClick = { soundManager.speak(round.speechPrompt) },
                color = MeadowGreen,
                shadowColor = MeadowGreenDark,
                testTag = "seasons_hint_button",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SpeakChoicesButton(
                choices = round.choices.map { it.second },
                soundManager = soundManager,
                accentColor = MeadowGreen,
                testTag = "seasons_speak_choices"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Clothing choices row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                round.choices.forEachIndexed { idx, item ->
                    val isWrong = wrongHint == item.second
                    val isCorrect = dressed && item.second == round.correctClothing.second
                    var hasFocus by remember(item.second) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset(if (isWrong) gentleWiggle.value.roundToInt() else 0, 0) }
                            .height(124.dp)
                            .testTag("season_choice_$idx")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(28.dp))
                            .background(if (isCorrect) MeadowGreen else Color.White)
                            .border(
                                width = if (hasFocus) 6.dp else 3.dp,
                                color = when {
                                    hasFocus -> Color(0xFF1677B8)
                                    isCorrect -> MeadowGreen
                                    isWrong -> SunnyTertiary
                                    else -> SkyBlue.copy(alpha = 0.35f)
                                },
                                shape = RoundedCornerShape(28.dp)
                            )
                            .clickable(enabled = !dressed) { pickClothing(item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Text(text = item.first, fontSize = 42.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.second,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isCorrect) Color.White else InkPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
