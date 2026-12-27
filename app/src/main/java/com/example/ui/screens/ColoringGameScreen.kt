package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.TactileButton
import com.example.ui.theme.BubblePink
import com.example.ui.theme.BubblePinkDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.ToyBlue
import com.example.ui.theme.ToyGreen
import com.example.ui.theme.ToyOrange
import com.example.ui.theme.ToyPurple
import com.example.ui.theme.ToyRed
import com.example.ui.theme.ToyYellow

private data class ColoringPage(
    val id: String,
    val title: String,
    val emoji: String
)

private val ColoringPages = listOf(
    ColoringPage("house", "Ev", "🏠"),
    ColoringPage("flower", "Çiçek", "🌸"),
    ColoringPage("butterfly", "Kelebek", "🦋"),
    ColoringPage("fish", "Balık", "🐟")
)

private val CrayonPalette = listOf(
    "Kırmızı" to ToyRed,
    "Turuncu" to ToyOrange,
    "Sarı" to ToyYellow,
    "Yeşil" to ToyGreen,
    "Mavi" to ToyBlue,
    "Mor" to ToyPurple,
    "Pembe" to BubblePink,
    "Kahve" to Color(0xFF8D5524)
)

private data class ColoringRegion(val id: String, val label: String, val emoji: String)

private fun coloringRegions(pageId: String): List<ColoringRegion> = when (pageId) {
    "house" -> listOf(
        ColoringRegion("grass", "Çimen", "🌱"),
        ColoringRegion("sun", "Güneş", "☀️"),
        ColoringRegion("wall", "Duvar", "🏠"),
        ColoringRegion("roof", "Çatı", "🔺"),
        ColoringRegion("door", "Kapı", "🚪"),
        ColoringRegion("win_l", "Sol pencere", "🪟"),
        ColoringRegion("win_r", "Sağ pencere", "🪟")
    )
    "flower" -> listOf(
        ColoringRegion("stem", "Gövde", "🌿"),
        ColoringRegion("leaf_l", "Sol yaprak", "🍃"),
        ColoringRegion("leaf_r", "Sağ yaprak", "🍃"),
        ColoringRegion("center", "Orta", "🌼"),
        ColoringRegion("petal_tl", "Sol üst taç", "🌸"),
        ColoringRegion("petal_tr", "Sağ üst taç", "🌸"),
        ColoringRegion("petal_bl", "Sol alt taç", "🌸"),
        ColoringRegion("petal_br", "Sağ alt taç", "🌸")
    )
    "butterfly" -> listOf(
        ColoringRegion("body", "Gövde", "🦋"),
        ColoringRegion("wing_tl", "Sol üst kanat", "🪽"),
        ColoringRegion("wing_tr", "Sağ üst kanat", "🪽"),
        ColoringRegion("wing_bl", "Sol alt kanat", "🪽"),
        ColoringRegion("wing_br", "Sağ alt kanat", "🪽")
    )
    else -> listOf(
        ColoringRegion("head", "Baş", "🐟"),
        ColoringRegion("body", "Gövde", "🐠"),
        ColoringRegion("tail", "Kuyruk", "🐟"),
        ColoringRegion("fin_top", "Üst yüzgeç", "🫧"),
        ColoringRegion("fin_bottom", "Alt yüzgeç", "🫧")
    )
}

@Composable
fun ColoringGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onColoringComplete: () -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current

    var pageIndex by remember { mutableIntStateOf(0) }
    val page = ColoringPages[pageIndex]
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    val activeColor = CrayonPalette[selectedColorIndex].second
    val partColors = remember(pageIndex) { mutableStateMapOf<String, Color>() }

    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }

    fun paintPart(partId: String) {
        partColors[partId] = activeColor
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundManager.playPop(pitchMultiplier = 1.08f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFEEF6), Color(0xFFFFF8EC), Color(0xFFFFF1DB))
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
                title = "Sihirli Boyama",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = BubblePink
            )

            // Page selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                ColoringPages.forEachIndexed { idx, p ->
                    val selected = idx == pageIndex
                    var pageFocused by remember(idx) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .onFocusChanged { pageFocused = it.isFocused }
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) BubblePink else Color.White)
                            .border(if (pageFocused) 4.dp else 2.dp, if (pageFocused) InkPrimary else BubblePink.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .clickable {
                                soundManager.playTap()
                                pageIndex = idx
                                soundManager.speak("${p.title} sayfasını boyayalım!")
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = p.emoji, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = p.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (selected) Color.White else InkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Renk seç; kumandayla aşağıdaki bölge adlarını seç veya ekrana dokun!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Big Interactive Coloring Canvas Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .border(3.dp, BubblePink.copy(alpha = 0.35f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .testTag("coloring_canvas")
                        .pointerInput(pageIndex, activeColor) {
                            detectTapGestures { tap ->
                                val nx = tap.x / size.width
                                val ny = tap.y / size.height
                                val hit = when (page.id) {
                                    "house" -> when {
                                        nx > 0.70f && ny < 0.28f -> "sun"
                                        ny < 0.44f && nx in 0.14f..0.86f -> "roof"
                                        ny in 0.54f..0.86f && nx in 0.41f..0.59f -> "door"
                                        ny in 0.50f..0.68f && nx in 0.23f..0.38f -> "win_l"
                                        ny in 0.50f..0.68f && nx in 0.62f..0.77f -> "win_r"
                                        ny > 0.80f -> "grass"
                                        else -> "wall"
                                    }
                                    "flower" -> when {
                                        ny > 0.68f && nx in 0.44f..0.56f -> "stem"
                                        ny > 0.68f && nx < 0.44f -> "leaf_l"
                                        ny > 0.68f && nx > 0.56f -> "leaf_r"
                                        (nx - 0.5f) * (nx - 0.5f) + (ny - 0.42f) * (ny - 0.42f) < 0.018f -> "center"
                                        ny < 0.42f && nx < 0.5f -> "petal_tl"
                                        ny < 0.42f && nx >= 0.5f -> "petal_tr"
                                        ny >= 0.42f && nx < 0.5f -> "petal_bl"
                                        else -> "petal_br"
                                    }
                                    "butterfly" -> when {
                                        nx in 0.43f..0.57f -> "body"
                                        ny < 0.50f && nx < 0.43f -> "wing_tl"
                                        ny < 0.50f && nx > 0.57f -> "wing_tr"
                                        ny >= 0.50f && nx < 0.43f -> "wing_bl"
                                        else -> "wing_br"
                                    }
                                    else -> when {
                                        nx > 0.68f -> "tail"
                                        ny < 0.28f && nx in 0.30f..0.60f -> "fin_top"
                                        ny > 0.68f && nx in 0.30f..0.60f -> "fin_bottom"
                                        nx < 0.36f -> "head"
                                        else -> "body"
                                    }
                                }
                                paintPart(hit)
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val outline = Color(0xFF2D2540)
                    val stroke = Stroke(width = 7f, join = StrokeJoin.Round)
                    fun c(key: String) = partColors[key] ?: Color(0xFFFAF6F0)

                    when (page.id) {
                        "house" -> {
                            // Grass
                            drawRoundRect(c("grass"), Offset(0f, h * 0.82f), Size(w, h * 0.18f), CornerRadius(24f, 24f))
                            drawRoundRect(outline, Offset(0f, h * 0.82f), Size(w, h * 0.18f), CornerRadius(24f, 24f), style = stroke)
                            // Sun
                            drawCircle(c("sun"), w * 0.11f, Offset(w * 0.83f, h * 0.14f))
                            drawCircle(outline, w * 0.11f, Offset(w * 0.83f, h * 0.14f), style = stroke)
                            // Wall
                            drawRoundRect(c("wall"), Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.42f), CornerRadius(18f, 18f))
                            drawRoundRect(outline, Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.42f), CornerRadius(18f, 18f), style = stroke)
                            // Roof
                            val roof = Path().apply {
                                moveTo(w * 0.10f, h * 0.44f)
                                lineTo(w * 0.50f, h * 0.14f)
                                lineTo(w * 0.90f, h * 0.44f)
                                close()
                            }
                            drawPath(roof, c("roof"))
                            drawPath(roof, outline, style = stroke)
                            // Door
                            drawRoundRect(c("door"), Offset(w * 0.42f, h * 0.56f), Size(w * 0.16f, h * 0.28f), CornerRadius(18f, 18f))
                            drawRoundRect(outline, Offset(w * 0.42f, h * 0.56f), Size(w * 0.16f, h * 0.28f), CornerRadius(18f, 18f), style = stroke)
                            // Windows
                            drawRoundRect(c("win_l"), Offset(w * 0.23f, h * 0.51f), Size(w * 0.14f, h * 0.16f), CornerRadius(12f, 12f))
                            drawRoundRect(outline, Offset(w * 0.23f, h * 0.51f), Size(w * 0.14f, h * 0.16f), CornerRadius(12f, 12f), style = stroke)
                            drawRoundRect(c("win_r"), Offset(w * 0.63f, h * 0.51f), Size(w * 0.14f, h * 0.16f), CornerRadius(12f, 12f))
                            drawRoundRect(outline, Offset(w * 0.63f, h * 0.51f), Size(w * 0.14f, h * 0.16f), CornerRadius(12f, 12f), style = stroke)
                        }
                        "flower" -> {
                            // Stem
                            drawRoundRect(c("stem"), Offset(w * 0.46f, h * 0.54f), Size(w * 0.08f, h * 0.40f), CornerRadius(16f, 16f))
                            drawRoundRect(outline, Offset(w * 0.46f, h * 0.54f), Size(w * 0.08f, h * 0.40f), CornerRadius(16f, 16f), style = stroke)
                            // Leaves
                            drawOval(c("leaf_l"), Offset(w * 0.18f, h * 0.68f), Size(w * 0.28f, h * 0.14f))
                            drawOval(outline, Offset(w * 0.18f, h * 0.68f), Size(w * 0.28f, h * 0.14f), style = stroke)
                            drawOval(c("leaf_r"), Offset(w * 0.54f, h * 0.68f), Size(w * 0.28f, h * 0.14f))
                            drawOval(outline, Offset(w * 0.54f, h * 0.68f), Size(w * 0.28f, h * 0.14f), style = stroke)
                            // Petals
                            val petalR = w * 0.18f
                            val pts = listOf(
                                "petal_tl" to Offset(w * 0.34f, h * 0.28f),
                                "petal_tr" to Offset(w * 0.66f, h * 0.28f),
                                "petal_bl" to Offset(w * 0.34f, h * 0.54f),
                                "petal_br" to Offset(w * 0.66f, h * 0.54f)
                            )
                            pts.forEach { (id, o) ->
                                drawCircle(c(id), petalR, o)
                                drawCircle(outline, petalR, o, style = stroke)
                            }
                            drawCircle(c("center"), w * 0.14f, Offset(w * 0.50f, h * 0.41f))
                            drawCircle(outline, w * 0.14f, Offset(w * 0.50f, h * 0.41f), style = stroke)
                        }
                        "butterfly" -> {
                            drawOval(c("wing_tl"), Offset(w * 0.08f, h * 0.14f), Size(w * 0.38f, h * 0.34f))
                            drawOval(outline, Offset(w * 0.08f, h * 0.14f), Size(w * 0.38f, h * 0.34f), style = stroke)
                            drawOval(c("wing_tr"), Offset(w * 0.54f, h * 0.14f), Size(w * 0.38f, h * 0.34f))
                            drawOval(outline, Offset(w * 0.54f, h * 0.14f), Size(w * 0.38f, h * 0.34f), style = stroke)
                            drawOval(c("wing_bl"), Offset(w * 0.14f, h * 0.48f), Size(w * 0.32f, h * 0.34f))
                            drawOval(outline, Offset(w * 0.14f, h * 0.48f), Size(w * 0.32f, h * 0.34f), style = stroke)
                            drawOval(c("wing_br"), Offset(w * 0.54f, h * 0.48f), Size(w * 0.32f, h * 0.34f))
                            drawOval(outline, Offset(w * 0.54f, h * 0.48f), Size(w * 0.32f, h * 0.34f), style = stroke)
                            drawRoundRect(c("body"), Offset(w * 0.44f, h * 0.22f), Size(w * 0.12f, h * 0.56f), CornerRadius(32f, 32f))
                            drawRoundRect(outline, Offset(w * 0.44f, h * 0.22f), Size(w * 0.12f, h * 0.56f), CornerRadius(32f, 32f), style = stroke)
                        }
                        else -> {
                            // Tail
                            val tail = Path().apply {
                                moveTo(w * 0.68f, h * 0.50f)
                                lineTo(w * 0.92f, h * 0.26f)
                                lineTo(w * 0.92f, h * 0.74f)
                                close()
                            }
                            drawPath(tail, c("tail"))
                            drawPath(tail, outline, style = stroke)
                            // Fins
                            drawOval(c("fin_top"), Offset(w * 0.32f, h * 0.16f), Size(w * 0.26f, h * 0.20f))
                            drawOval(outline, Offset(w * 0.32f, h * 0.16f), Size(w * 0.26f, h * 0.20f), style = stroke)
                            drawOval(c("fin_bottom"), Offset(w * 0.32f, h * 0.64f), Size(w * 0.26f, h * 0.20f))
                            drawOval(outline, Offset(w * 0.32f, h * 0.64f), Size(w * 0.26f, h * 0.20f), style = stroke)
                            // Body
                            drawOval(c("body"), Offset(w * 0.10f, h * 0.28f), Size(w * 0.62f, h * 0.44f))
                            drawOval(outline, Offset(w * 0.10f, h * 0.28f), Size(w * 0.62f, h * 0.44f), style = stroke)
                            // Head tint
                            drawOval(c("head"), Offset(w * 0.10f, h * 0.32f), Size(w * 0.26f, h * 0.36f))
                            drawOval(outline, Offset(w * 0.10f, h * 0.32f), Size(w * 0.26f, h * 0.36f), style = stroke)
                            // Eye
                            drawCircle(Color.White, 16f, Offset(w * 0.22f, h * 0.44f))
                            drawCircle(outline, 8f, Offset(w * 0.21f, h * 0.44f))
                        }
                    }
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(coloringRegions(page.id), key = { _, region -> region.id }) { _, region ->
                    val regionColor = partColors[region.id] ?: Color.White
                    val regionLuminance = regionColor.red * 0.299f + regionColor.green * 0.587f + regionColor.blue * 0.114f
                    val regionTextColor = if (regionLuminance > 0.58f) InkPrimary else Color.White
                    TactileButton(
                        text = "${region.emoji} ${region.label}",
                        onClick = { paintPart(region.id) },
                        color = regionColor,
                        contentColor = regionTextColor,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        cornerRadius = 16.dp,
                        testTag = "coloring_region_${region.id}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Crayon color palette
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                itemsIndexed(CrayonPalette) { idx, (name, color) ->
                    val selected = idx == selectedColorIndex
                    var paletteFocused by remember(idx) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(if (selected) 52.dp else 44.dp)
                            .onFocusChanged { paletteFocused = it.isFocused }
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = when {
                                    paletteFocused -> 5.dp
                                    selected -> 4.dp
                                    else -> 2.dp
                                },
                                color = when {
                                    paletteFocused -> InkPrimary
                                    selected -> InkPrimary
                                    else -> Color.White
                                },
                                shape = CircleShape
                            )
                            .clickable {
                                selectedColorIndex = idx
                                soundManager.playTap()
                                soundManager.speak(name)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Actions row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var clearFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .onFocusChanged { clearFocused = it.isFocused }
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(if (clearFocused) 4.dp else 2.dp, if (clearFocused) InkPrimary else BubblePink.copy(alpha = 0.35f), CircleShape)
                        .clickable {
                            partColors.clear()
                            soundManager.playTap()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Temizle",
                        tint = InkPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                TactileButton(
                    text = "Harika Oldu! ⭐",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        soundManager.playCelebrationFanfare()
                        soundManager.speak("Çok güzel boyadın! Eline sağlık!")
                        confettiMessage = "Harika Resim!"
                        confettiKey += 1
                        onColoringComplete()
                    },
                    color = if (partColors.isNotEmpty()) MeadowGreen else BubblePink,
                    shadowColor = if (partColors.isNotEmpty()) Color(0xFF289643) else BubblePinkDark,
                    testTag = "coloring_done_button"
                )
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey, message = confettiMessage)
    }
}
