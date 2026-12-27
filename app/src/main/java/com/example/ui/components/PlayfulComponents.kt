package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.data.StickerItem
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunnyDark
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.ToyBlue
import com.example.ui.theme.ToyGreen
import com.example.ui.theme.ToyOrange
import com.example.ui.theme.ToyPurple
import com.example.ui.theme.ToyRed
import com.example.ui.theme.ToyYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val ConfettiColors = listOf(
    ToyRed,
    ToyYellow,
    ToyBlue,
    ToyGreen,
    ToyOrange,
    ToyPurple,
    Color(0xFFFF66A3)
)

@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = CoralPrimary,
    shadowColor: Color = CoralDark,
    contentColor: Color = Color.White,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    testTag: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isFocused by remember { mutableStateOf(false) }
    val lipHeight by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 5.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "lip_height"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "press_offset"
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) 5.dp else 0.dp,
                color = if (isFocused) BerryPurple else Color.Transparent,
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D bottom lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .clip(shape)
                .background(shadowColor)
        )
        // Top tactile surface
        Box(
            modifier = Modifier
                .offset(y = pressOffset)
                .clip(shape)
                .background(color)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = contentColor
                )
            }
        }
        // Subtle inner height spacer so layout respects lip
        Spacer(modifier = Modifier.height(lipHeight))
    }
}

@Composable
fun SpeakChoicesButton(
    choices: List<String>,
    soundManager: SoundManager,
    accentColor: Color = CoralPrimary,
    testTag: String = "speak_choices_button",
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    modifier: Modifier = Modifier
) {
    if (choices.isEmpty()) return
    TactileButton(
        text = stringResource(R.string.btn_speak_choices),
        onClick = {
            choices.forEachIndexed { index, choice ->
                soundManager.speak(choice, flush = index == 0)
            }
        },
        modifier = modifier,
        color = accentColor,
        shadowColor = accentColor.copy(alpha = 0.62f),
        testTag = testTag,
        contentPadding = contentPadding,
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = Color.White
            )
        }
    )
}

@Composable
fun GameTopBar(
    title: String,
    stars: Int,
    score: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    accentColor: Color = CoralPrimary,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Round tactile back button
        val backDesc = stringResource(R.string.cd_back)
        var backFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .size(48.dp)
                .testTag("game_back_button")
                .onFocusChanged { backFocused = it.isFocused }
                .semantics { contentDescription = backDesc }
                .clip(CircleShape)
                .background(Color.White)
                .border(if (backFocused) 4.dp else 2.dp, if (backFocused) BerryPurple else accentColor.copy(alpha = 0.25f), CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = InkPrimary,
                modifier = Modifier.size(26.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                maxLines = 1
            )
            Text(
                text = "$score puan",
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StarPill(stars = stars)
            val soundDesc = stringResource(R.string.cd_sound_toggle)
            var soundFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sound_toggle_button")
                    .onFocusChanged { soundFocused = it.isFocused }
                    .semantics { contentDescription = soundDesc }
                    .clip(CircleShape)
                    .background(if (soundEnabled) accentColor.copy(alpha = 0.14f) else Color.White)
                    .border(if (soundFocused) 4.dp else 2.dp, if (soundFocused) BerryPurple else accentColor.copy(alpha = 0.3f), CircleShape)
                    .clickable(onClick = onToggleSound),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = null,
                    tint = if (soundEnabled) accentColor else InkSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun StarPill(
    stars: Int,
    modifier: Modifier = Modifier
) {
    val cd = stringResource(R.string.cd_star_count)
    Row(
        modifier = modifier
            .semantics { contentDescription = "$cd: $stars" }
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFFFF3CC))
            .border(2.dp, SunnyTertiary.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = SunnyDark,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$stars",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = InkPrimary
        )
    }
}

private data class ConfettiParticle(
    val xFactor: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
    val spin: Float,
    val isStar: Boolean
)

@Composable
fun CelebrationConfettiOverlay(
    triggerKey: Int,
    message: String?,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember(triggerKey) {
        val rng = Random(triggerKey * 997 + 13)
        List(38) {
            ConfettiParticle(
                xFactor = 0.1f + rng.nextFloat() * 0.8f,
                startY = 0.25f + rng.nextFloat() * 0.2f,
                vx = (rng.nextFloat() - 0.5f) * 1.1f,
                vy = -(0.35f + rng.nextFloat() * 0.55f),
                size = 10f + rng.nextFloat() * 14f,
                color = ConfettiColors[rng.nextInt(ConfettiColors.size)],
                rotation = rng.nextFloat() * 360f,
                spin = (rng.nextFloat() - 0.5f) * 520f,
                isStar = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
            )
        }
    }

    if (triggerKey > 0 && progress.value < 1f) {
        val t = progress.value
        val alpha = (1f - (t - 0.65f).coerceAtLeast(0f) / 0.35f).coerceIn(0f, 1f)
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                particles.forEach { p ->
                    val px = size.width * (p.xFactor + p.vx * t * 0.45f)
                    val py = size.height * (p.startY + p.vy * t + 0.95f * t * t)
                    rotate(degrees = p.rotation + p.spin * t, pivot = Offset(px, py)) {
                        if (p.isStar) {
                            drawMiniStar(
                                center = Offset(px, py),
                                radius = p.size,
                                color = p.color.copy(alpha = alpha)
                            )
                        } else {
                            drawRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(px - p.size / 2f, py - p.size / 3f),
                                size = Size(p.size, p.size * 0.62f)
                            )
                        }
                    }
                }
            }

            if (!message.isNullOrBlank()) {
                val bubbleScale = when {
                    t < 0.2f -> (t / 0.2f) * 1.12f
                    t < 0.35f -> 1.12f - ((t - 0.2f) / 0.15f) * 0.12f
                    else -> 1f
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 74.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SunnyTertiary.copy(alpha = alpha))
                        .border(3.dp, Color.White.copy(alpha = alpha), RoundedCornerShape(50))
                        .padding(horizontal = 24.dp, vertical = (10f * bubbleScale).dp)
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary.copy(alpha = alpha)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMiniStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path()
    val spikes = 5
    val innerRadius = radius * 0.48f
    for (i in 0 until spikes * 2) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = (i * PI / spikes) - PI / 2.0
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

@Composable
fun StickerUnlockPopup(
    sticker: StickerItem?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = sticker != null,
        enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut() + scaleOut()
    ) {
        if (sticker != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Yeni Çıkartma Açıldı!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CoralPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(CircleShape)
                                .background(Color(sticker.accentHex).copy(alpha = 0.18f))
                                .border(4.dp, Color(sticker.accentHex), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = sticker.emoji, fontSize = 52.sp)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = sticker.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TactileButton(
                            text = "Harika!",
                            onClick = onDismiss,
                            color = SunnyTertiary,
                            shadowColor = SunnyDark,
                            contentColor = InkPrimary,
                            testTag = "sticker_unlock_ok_button"
                        )
                    }
                }
            }
        }
    }
}
