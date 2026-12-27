package com.example.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.example.ui.components.TactileButton
import com.example.ui.components.SpeakChoicesButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SunnyTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class FoodItem(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Color
)

private data class AnimalFriend(
    val id: String,
    val name: String,
    val emoji: String,
    val soundWord: String,
    val favoriteFoodId: String,
    val primaryColor: Color,
    val accentColor: Color,
    val innerEarColor: Color
)

private val AllFoods = listOf(
    FoodItem("fish", "Balık", "🐟", Color(0xFF4DA6FF)),
    FoodItem("bone", "Kemik", "🦴", Color(0xFFFFD8A8)),
    FoodItem("carrot", "Havuç", "🥕", Color(0xFFFF8C42)),
    FoodItem("honey", "Bal", "🍯", Color(0xFFFFC933)),
    FoodItem("banana", "Muz", "🍌", Color(0xFFFFE066)),
    FoodItem("corn", "Mısır", "🌽", Color(0xFF74C655))
)

private val AllAnimals = listOf(
    AnimalFriend("cat", "Kedi", "🐱", "Miyav miyav!", "fish", Color(0xFFFFA94D), Color(0xFFFFE8CC), Color(0xFFFFB3C6)),
    AnimalFriend("dog", "Köpek", "🐶", "Hav hav!", "bone", Color(0xFFD99B52), Color(0xFFFCE8C5), Color(0xFF9C6644)),
    AnimalFriend("rabbit", "Tavşan", "🐰", "Kıtır kıtır!", "carrot", Color(0xFFF8F9FA), Color(0xFFE9ECEF), Color(0xFFFFB3C6)),
    AnimalFriend("bear", "Ayı", "🐻", "Homur homur!", "honey", Color(0xFFA47148), Color(0xFFE6CCB2), Color(0xFF7F5539)),
    AnimalFriend("wolf", "Kurt", "🐺", "Auuuu!", "bone", Color(0xFF6C757D), Color(0xFFDEE2E6), Color(0xFF495057)),
    AnimalFriend("monkey", "Maymun", "🐵", "U-u-a-a!", "banana", Color(0xFF9C6644), Color(0xFFE6CCB2), Color(0xFFEDE0D4)),
    AnimalFriend("duck", "Ördek", "🦆", "Vak vak!", "corn", Color(0xFFFFD43B), Color(0xFFFFF3BF), Color(0xFFFF922B))
)

@Composable
fun AnimalsGameScreen(
    progress: PlayerProgress,
    soundManager: SoundManager,
    onAnimalFed: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var animalIndex by remember { mutableIntStateOf(0) }
    val animal = AllAnimals[animalIndex]
    val questionStartedAt = remember(animalIndex) { SystemClock.elapsedRealtime() }
    var isFed by remember { mutableStateOf(false) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }
    var speechBubble by remember { mutableStateOf("${animal.soundWord} Acıktım!") }
    var wrongFoodId by remember { mutableStateOf<String?>(null) }

    val foodChoices = remember(animalIndex) {
        val correct = AllFoods.first { it.id == animal.favoriteFoodId }
        val distractors = AllFoods.filter { it.id != animal.favoriteFoodId }
            .shuffled(Random(System.nanoTime()))
            .take(2)
        (listOf(correct) + distractors).shuffled(Random(System.nanoTime() + 7))
    }

    val animalJump = remember { Animatable(0f) }
    val animalScale = remember { Animatable(1f) }
    val wrongShake = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "breathe")
    val breatheScale by infinite.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )

    fun introduceAnimal(target: AnimalFriend) {
        soundManager.playAnimalCue(target.id)
        soundManager.speak("Ben bir ${target.name}! ${target.soundWord} Bana ne yedirmek istersin?")
        speechBubble = "${target.soundWord} Acıktım!"
    }

    LaunchedEffect(animalIndex) {
        isFed = false
        wrongFoodId = null
        introduceAnimal(animal)
    }

    fun feedAnimal(food: FoodItem) {
        if (isFed) return
        onAnswerAttempt("animals_food", food.id == animal.favoriteFoodId, SystemClock.elapsedRealtime() - questionStartedAt)
        if (food.id == animal.favoriteFoodId) {
            isFed = true
            wrongFoodId = null
            speechBubble = "Mmm! ${food.name} çok lezzetli!"
            confettiMessage = "Harika! ${animal.name} doydu!"
            confettiKey += 1
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak("Nefis! ${animal.name} ${food.name} yedi, çok mutlu oldu!")
            onAnimalFed()
            scope.launch {
                animalScale.animateTo(1.18f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                animalJump.animateTo(-28f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                animalJump.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                animalScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1500)
                animalIndex = (animalIndex + 1) % AllAnimals.size
            }
        } else {
            wrongFoodId = food.id
            speechBubble = "Hımm, bunu sevmedim!"
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("${animal.name} ${food.name} sevmez. Başka bir yiyecek dene!")
            scope.launch {
                listOf(-12f, 12f, -8f, 8f, 0f).forEach { target ->
                    wrongShake.animateTo(target, tween(45))
                }
                delay(400)
                wrongFoodId = null
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFD6F5FF), Color(0xFFEAFCE4), Color(0xFFC2F0AE))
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
                title = "Hayvanları Besle",
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = MeadowGreen
            )

            // Animal friend selector row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                itemsIndexed(AllAnimals) { idx, item ->
                    val selected = idx == animalIndex
                    var animalFocused by remember(item.id) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .semantics {
                                contentDescription = "${item.name} hayvanını seç"
                                role = Role.Button
                            }
                            .onFocusChanged { animalFocused = it.isFocused }
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.6f))
                            .border(
                                width = if (animalFocused) 5.dp else if (selected) 3.dp else 1.5.dp,
                                color = if (animalFocused) Color(0xFF1677B8) else if (selected) MeadowGreen else Color.White,
                                shape = CircleShape
                            )
                            .clickable {
                                soundManager.playTap()
                                animalIndex = idx
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = item.emoji, fontSize = 24.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Speech bubble
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(2.5.dp, SunnyTertiary.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = speechBubble,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sunny 3D Meadow Stage with plush 3D Animal
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Soft grass mound
                Canvas(
                    modifier = Modifier
                        .size(280.dp, 90.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = (-8).dp)
                ) {
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF7AE582), Color(0xFF40B85A))
                        ),
                        topLeft = Offset.Zero,
                        size = size
                    )
                }

                // Tappable 3D Plush Animal Character
                var animalCardFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .offset(y = animalJump.value.dp)
                        .scale(breatheScale * animalScale.value)
                        .size(210.dp)
                        .focusable()
                        .onFocusChanged { animalCardFocused = it.isFocused }
                        .border(
                            width = if (animalCardFocused) 6.dp else 0.dp,
                            color = Color(0xFF1677B8),
                            shape = RoundedCornerShape(34.dp)
                        )
                        .testTag("animal_character_card")
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            introduceAnimal(animal)
                            scope.launch {
                                animalJump.animateTo(-16f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                animalJump.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Animal3DCharacter(
                        animal = animal,
                        isHappy = isFed,
                        modifier = Modifier.size(196.dp)
                    )
                }
            }

            // Animal Name + Listen Sound Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = animal.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                TactileButton(
                    text = "Sesini Dinle",
                    onClick = { introduceAnimal(animal) },
                    color = MeadowGreen,
                    shadowColor = MeadowGreenDark,
                    testTag = "animal_sound_button",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }

            Text(
                text = "Yiyeceğe dokun veya ${animal.name}'ye doğru sürükle!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            SpeakChoicesButton(
                choices = foodChoices.map { it.name },
                soundManager = soundManager,
                accentColor = MeadowGreen,
                testTag = "animals_speak_food_choices_button",
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))

            // 3D Wooden Feeding Tray
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFE8C2), Color(0xFFF3CF98))
                        )
                    )
                    .border(3.dp, Color(0xFFD9A760), RoundedCornerShape(30.dp))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                foodChoices.forEach { food ->
                    var dragOffset by remember(animalIndex, food.id) { mutableStateOf(Offset.Zero) }
                    val isWrong = wrongFoodId == food.id
                    var hasFocus by remember(food.id) { mutableStateOf(false) }
                    val isDragging = dragOffset != Offset.Zero

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .zIndex(if (isDragging) 12f else 0f)
                            .offset {
                                val xShift = if (isWrong) wrongShake.value.roundToInt() else dragOffset.x.roundToInt()
                                IntOffset(xShift, dragOffset.y.roundToInt())
                            }
                            .scale(if (isDragging) 1.12f else 1f)
                            .height(104.dp)
                            .testTag("food_option_${food.id}")
                            .onFocusChanged { hasFocus = it.isFocused }
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(
                                width = if (hasFocus) 6.dp else 3.dp,
                                color = when {
                                    hasFocus -> Color(0xFF1677B8)
                                    isFed && food.id == animal.favoriteFoodId -> MeadowGreen
                                    isWrong -> CoralPrimary
                                    else -> food.color.copy(alpha = 0.55f)
                                },
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(enabled = !isFed) { feedAnimal(food) }
                            .pointerInput(animalIndex, food.id, isFed) {
                                if (!isFed) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (dragOffset.y < -85f) {
                                                feedAnimal(food)
                                            }
                                            dragOffset = Offset.Zero
                                        },
                                        onDragCancel = { dragOffset = Offset.Zero },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragOffset += amount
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
                            Text(text = food.emoji, fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(
            triggerKey = confettiKey,
            message = confettiMessage
        )
    }
}

@Composable
private fun Animal3DCharacter(
    animal: AnimalFriend,
    isHappy: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.52f
        val headR = w * 0.34f

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.14f),
            topLeft = Offset(cx - w * 0.30f, h * 0.88f),
            size = Size(w * 0.60f, h * 0.09f)
        )

        // Ears based on animal type
        when (animal.id) {
            "cat" -> {
                val leftEar = Path().apply {
                    moveTo(cx - headR * 0.85f, cy - headR * 0.35f)
                    lineTo(cx - headR * 0.62f, cy - headR * 1.18f)
                    lineTo(cx - headR * 0.12f, cy - headR * 0.72f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(cx + headR * 0.85f, cy - headR * 0.35f)
                    lineTo(cx + headR * 0.62f, cy - headR * 1.18f)
                    lineTo(cx + headR * 0.12f, cy - headR * 0.72f)
                    close()
                }
                drawPath(leftEar, color = animal.primaryColor)
                drawPath(rightEar, color = animal.primaryColor)
                drawCircle(animal.innerEarColor, headR * 0.16f, Offset(cx - headR * 0.55f, cy - headR * 0.78f))
                drawCircle(animal.innerEarColor, headR * 0.16f, Offset(cx + headR * 0.55f, cy - headR * 0.78f))
            }
            "rabbit" -> {
                drawOval(
                    color = animal.primaryColor,
                    topLeft = Offset(cx - headR * 0.56f, cy - headR * 1.62f),
                    size = Size(headR * 0.42f, headR * 1.05f)
                )
                drawOval(
                    color = animal.innerEarColor,
                    topLeft = Offset(cx - headR * 0.46f, cy - headR * 1.46f),
                    size = Size(headR * 0.22f, headR * 0.72f)
                )
                drawOval(
                    color = animal.primaryColor,
                    topLeft = Offset(cx + headR * 0.14f, cy - headR * 1.62f),
                    size = Size(headR * 0.42f, headR * 1.05f)
                )
                drawOval(
                    color = animal.innerEarColor,
                    topLeft = Offset(cx + headR * 0.24f, cy - headR * 1.46f),
                    size = Size(headR * 0.22f, headR * 0.72f)
                )
            }
            "dog" -> {
                // Cute floppy ears
                drawOval(
                    color = animal.innerEarColor,
                    topLeft = Offset(cx - headR * 1.15f, cy - headR * 0.45f),
                    size = Size(headR * 0.46f, headR * 0.92f)
                )
                drawOval(
                    color = animal.innerEarColor,
                    topLeft = Offset(cx + headR * 0.69f, cy - headR * 0.45f),
                    size = Size(headR * 0.46f, headR * 0.92f)
                )
            }
            "bear", "monkey" -> {
                val earR = headR * 0.36f
                drawCircle(animal.primaryColor, earR, Offset(cx - headR * 0.80f, cy - headR * 0.62f))
                drawCircle(animal.innerEarColor, earR * 0.56f, Offset(cx - headR * 0.80f, cy - headR * 0.62f))
                drawCircle(animal.primaryColor, earR, Offset(cx + headR * 0.80f, cy - headR * 0.62f))
                drawCircle(animal.innerEarColor, earR * 0.56f, Offset(cx + headR * 0.80f, cy - headR * 0.62f))
            }
            "wolf" -> {
                val leftEar = Path().apply {
                    moveTo(cx - headR * 0.78f, cy - headR * 0.38f)
                    lineTo(cx - headR * 0.58f, cy - headR * 1.28f)
                    lineTo(cx - headR * 0.12f, cy - headR * 0.68f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(cx + headR * 0.78f, cy - headR * 0.38f)
                    lineTo(cx + headR * 0.58f, cy - headR * 1.28f)
                    lineTo(cx + headR * 0.12f, cy - headR * 0.68f)
                    close()
                }
                drawPath(leftEar, color = animal.primaryColor)
                drawPath(rightEar, color = animal.primaryColor)
                drawCircle(animal.innerEarColor, headR * 0.18f, Offset(cx - headR * 0.52f, cy - headR * 0.82f))
                drawCircle(animal.innerEarColor, headR * 0.18f, Offset(cx + headR * 0.52f, cy - headR * 0.82f))
            }
        }

        // Chubby 3D Body
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(animal.accentColor, animal.primaryColor),
                center = Offset(cx - headR * 0.2f, cy + headR * 0.7f),
                radius = headR * 1.1f
            ),
            topLeft = Offset(cx - headR * 0.72f, cy + headR * 0.38f),
            size = Size(headR * 1.44f, headR * 0.92f)
        )

        // 3D Head sphere shading
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f),
                    animal.primaryColor,
                    animal.primaryColor.copy(alpha = 0.92f)
                ),
                center = Offset(cx - headR * 0.28f, cy - headR * 0.30f),
                radius = headR * 1.5f
            ),
            radius = headR,
            center = Offset(cx, cy)
        )

        // Snout / belly face patch
        if (animal.id != "duck") {
            drawOval(
                color = animal.accentColor,
                topLeft = Offset(cx - headR * 0.42f, cy + headR * 0.02f),
                size = Size(headR * 0.84f, headR * 0.56f)
            )
        } else {
            // Cute orange duck bill
            drawOval(
                color = animal.innerEarColor,
                topLeft = Offset(cx - headR * 0.34f, cy + headR * 0.06f),
                size = Size(headR * 0.68f, headR * 0.34f)
            )
        }

        // Rosy cheeks
        drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.55f), headR * 0.14f, Offset(cx - headR * 0.52f, cy + headR * 0.14f))
        drawCircle(Color(0xFFFF8FA3).copy(alpha = 0.55f), headR * 0.14f, Offset(cx + headR * 0.52f, cy + headR * 0.14f))

        // Eyes
        val eyeColor = Color(0xFF2D2540)
        val eyeY = cy - headR * 0.16f
        val eyeX = headR * 0.34f
        if (isHappy) {
            // Happy squinting arcs
            listOf(cx - eyeX, cx + eyeX).forEach { ex ->
                val arc = Path().apply {
                    moveTo(ex - headR * 0.12f, eyeY + headR * 0.04f)
                    quadraticTo(ex, eyeY - headR * 0.12f, ex + headR * 0.12f, eyeY + headR * 0.04f)
                }
                drawPath(arc, color = eyeColor, style = Stroke(width = 7f, cap = StrokeCap.Round))
            }
        } else {
            drawCircle(eyeColor, headR * 0.11f, Offset(cx - eyeX, eyeY))
            drawCircle(eyeColor, headR * 0.11f, Offset(cx + eyeX, eyeY))
            drawCircle(Color.White, headR * 0.042f, Offset(cx - eyeX - 4f, eyeY - 4f))
            drawCircle(Color.White, headR * 0.042f, Offset(cx + eyeX - 4f, eyeY - 4f))
        }

        // Nose & smile
        if (animal.id != "duck") {
            drawOval(
                color = if (animal.id == "rabbit") Color(0xFFFF8FA3) else eyeColor,
                topLeft = Offset(cx - headR * 0.10f, cy + headR * 0.08f),
                size = Size(headR * 0.20f, headR * 0.13f)
            )
            val smile = Path().apply {
                moveTo(cx - headR * 0.20f, cy + headR * 0.28f)
                quadraticTo(cx, cy + headR * 0.44f, cx + headR * 0.20f, cy + headR * 0.28f)
            }
            drawPath(smile, color = eyeColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
        }
    }
}
