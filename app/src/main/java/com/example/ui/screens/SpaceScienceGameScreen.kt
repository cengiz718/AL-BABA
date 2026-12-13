package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.TactileButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SpaceItem(
    val id: String,
    val name: String,
    val emoji: String,
    val fact: String,
    val speech: String,
    val color: Color
)

private data class ScienceExperiment(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val result: String,
    val speech: String
)

private val SpaceList = listOf(
    SpaceItem("sun", "Güneş", "☀️", "Etrafına ısı ve ışık saçan dev yıldızımızdır.", "Güneş, dünyamızı ısıtan ve aydınlatan büyük yıldızımızdır!", Color(0xFFFFC933)),
    SpaceItem("moon", "Ay", "🌕", "Dünyamızın gece gökyüzündeki neşeli komşusudur.", "Ay, dünyamızın etrafında dönen sevimli uydumuzdur!", Color(0xFFE2E8F0)),
    SpaceItem("earth", "Dünya", "🌍", "Üzerinde yaşadığımız mavi ve yeşil evimizdir.", "Dünya, üzerinde neşeyle yaşadığımız masmavi evimizdir!", Color(0xFF3AA8FF)),
    SpaceItem("mars", "Mars", "🔴", "Kızıl gezegen olarak bilinir.", "Mars, kırmızı kumlarıyla bilinen kızıl gezegendir!", Color(0xFFFF595E)),
    SpaceItem("saturn", "Satürn", "🪐", "Etrafında muhteşem buz halkaları vardır.", "Satürn, etrafında halkaları olan çok güzel bir gezegendir!", Color(0xFFFFB820)),
    SpaceItem("rocket", "Roket", "🚀", "Astronotları uzaya taşıyan hızlı araçtır.", "Roketler bizi uzayın derinliklerine taşır!", Color(0xFF8E63F5))
)

private val ExperimentList = listOf(
    ScienceExperiment("ice", "Buzun Erimesi", "🧊", "Buz sıcağa gelince su olur.", "Buz güneş ışığıyla eriyip suya dönüştü!", "Buz sıcağı görünce erir ve su olur!"),
    ScienceExperiment("magnet", "Mıknatıs", "🧲", "Mıknatıs demir nesneleri kendine çeker.", "Mıknatıs demir çivileri ve ataçları çekti!", "Mıknatıs demir eşyaları görünce hemen kendine çeker!"),
    ScienceExperiment("plant", "Bitki Çimlenmesi", "🌱", "Tohum su ve güneşle büyüyüp ağaç olur.", "Tohum filizlenip yeşil bir yaprak açtı!", "Tohumlar toprak, su ve güneşle büyüyüp koca bir ağaç olur!"),
    ScienceExperiment("float", "Yüzen ve Batan", "⛵", "Tahta yüzer, demir top suya batar.", "Tahta parça suyun üstünde neşeyle yüzdü!", "Tahta hafif olduğu için suyun üstünde yüzer!")
)

@Composable
fun SpaceScienceGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onExperimentComplete: () -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf("space") } // "space" or "science"
    var activeSpaceItem by remember { mutableStateOf(SpaceList[0]) }
    var activeExp by remember { mutableStateOf(ExperimentList[0]) }
    var expRunState by remember { mutableStateOf(false) }

    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    val cardScale = remember { Animatable(1f) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == "space") {
            soundManager.speak(activeSpaceItem.speech)
        } else {
            soundManager.speak(activeExp.speech)
        }
    }

    fun exploreSpace(item: SpaceItem) {
        activeSpaceItem = item
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playPop()
        soundManager.speak(item.speech)
        scope.launch {
            cardScale.animateTo(1.12f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    fun runExperiment(exp: ScienceExperiment) {
        activeExp = exp
        expRunState = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        soundManager.playSuccessChime()
        soundManager.speak(exp.result)
        confettiMessage = "${exp.title} Başarılı!"
        confettiKey += 1
        onExperimentComplete()
        scope.launch {
            cardScale.animateTo(1.16f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            delay(1500)
            expRunState = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF111827))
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
                title = "Uzay & Bilim",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = SkyBlue
            )

            // Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                listOf("space" to "🚀 Uzay Keşfi", "science" to "🧪 Bilim Deneyleri").forEach { (id, label) ->
                    val selected = selectedTab == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) SkyBlue else Color.White.copy(alpha = 0.15f))
                            .border(
                                width = 2.dp,
                                color = if (selected) SkyBlue else Color.White.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                soundManager.playTap()
                                selectedTab = id
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == "space") {
                // Space Exploration View
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(cardScale.value)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color.White)
                            .border(3.dp, SkyBlue.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                            .clickable { soundManager.speak(activeSpaceItem.speech) }
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(activeSpaceItem.color.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = activeSpaceItem.emoji, fontSize = 52.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = activeSpaceItem.name,
                                style = MaterialTheme.typography.headlineLarge,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activeSpaceItem.fact,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SpaceList, key = { it.id }) { item ->
                            val selected = activeSpaceItem.id == item.id
                            Box(
                                modifier = Modifier
                                    .height(90.dp)
                                    .testTag("space_item_${item.id}")
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (selected) SkyBlue else Color.White.copy(alpha = 0.9f))
                                    .border(
                                        width = 2.5f.dp,
                                        color = if (selected) Color.White else SkyBlue.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .clickable { exploreSpace(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = item.emoji, fontSize = 34.sp)
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Science Experiments View
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(cardScale.value)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color.White)
                            .border(3.dp, MeadowGreen.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = activeExp.emoji, fontSize = 54.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeExp.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (expRunState) activeExp.result else activeExp.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (expRunState) MeadowGreen else InkSecondary,
                                textAlign = TextAlign.Center,
                                fontWeight = if (expRunState) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ExperimentList, key = { it.id }) { exp ->
                            val selected = activeExp.id == exp.id
                            Box(
                                modifier = Modifier
                                    .height(104.dp)
                                    .testTag("science_exp_${exp.id}")
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(if (selected) MeadowGreen.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.9f))
                                    .border(
                                        width = 2.5f.dp,
                                        color = if (selected) MeadowGreen else MeadowGreen.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(26.dp)
                                    )
                                    .clickable { runExperiment(exp) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(text = exp.emoji, fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = exp.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                        color = InkPrimary,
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
