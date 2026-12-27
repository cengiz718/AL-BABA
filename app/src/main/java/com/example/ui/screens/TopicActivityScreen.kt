package com.example.ui.screens

import android.os.SystemClock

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundManager
import com.example.data.CurriculumTopic
import com.example.data.OfflineLearningPlan
import com.example.data.adaptiveDifficultyLevels
import com.example.data.PlayerProgress
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.components.TactileButton
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TopicActivityScreen(
    topic: CurriculumTopic,
    progress: PlayerProgress,
    learningPlan: OfflineLearningPlan,
    soundManager: SoundManager,
    onQuestionSolved: () -> Unit,
    onAnswerAttempt: (skillId: String, isCorrect: Boolean, durationMs: Long) -> Unit,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Freeze the recommended difficulty for this visit so a wrong answer never
    // changes the question while the child is still trying to solve it.
    val activeQuestions = remember(topic.id, progress.ageLevel) {
        val recommendedDifficulty = learningPlan.insights
            .firstOrNull { it.skillId == topic.id }
            ?.suggestedDifficulty
        val allowedDifficulties = adaptiveDifficultyLevels(progress.ageLevel, recommendedDifficulty)
        topic.questions.filter { it.difficulty in allowedDifficulties }.ifEmpty { topic.questions }
    }
    var qIndex by remember(topic.id, progress.ageLevel) { mutableIntStateOf(0) }
    val question = activeQuestions[qIndex.coerceIn(0, activeQuestions.lastIndex)]
    val questionStartedAt = remember(topic.id, qIndex) { SystemClock.elapsedRealtime() }
    var solved by remember(topic.id, qIndex) { mutableStateOf(false) }
    var wrongIdx by remember(topic.id, qIndex) { mutableIntStateOf(-1) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var confettiMessage by remember { mutableStateOf<String?>(null) }

    val cardScale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(topic.id, qIndex) {
        soundManager.speak(question.speechPrompt)
    }

    fun pick(index: Int) {
        if (solved) return
        onAnswerAttempt(topic.id, index == question.correctIndex, SystemClock.elapsedRealtime() - questionStartedAt)
        if (index == question.correctIndex) {
            solved = true
            wrongIdx = -1
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSuccessChime()
            soundManager.speak(question.praiseSpeech)
            confettiMessage = "Aferin Kâşif!"
            confettiKey += 1
            onQuestionSolved()
            scope.launch {
                cardScale.animateTo(1.12f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                delay(1350)
                qIndex = (qIndex + 1) % activeQuestions.size
            }
        } else {
            wrongIdx = index
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            soundManager.playGentleRetry()
            soundManager.speak("Tekrar dene bakalım!")
            scope.launch {
                listOf(-12f, 12f, -8f, 8f, 0f).forEach { shake.animateTo(it, tween(45)) }
                delay(300)
                wrongIdx = -1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topic.accentColor.copy(alpha = 0.16f), Color(0xFFFFF8EC))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopBar(
                title = topic.title,
                stars = progress.stars,
                score = progress.score,
                soundEnabled = progress.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound,
                accentColor = topic.accentColor
            )

            // Progress dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                activeQuestions.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(width = if (i == qIndex) 26.dp else 10.dp, height = 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (i == qIndex) topic.accentColor
                                else topic.accentColor.copy(alpha = 0.28f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Big Prompt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .scale(cardScale.value)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color.White)
                    .border(
                        width = 3.5.dp,
                        color = if (solved) MeadowGreen else topic.accentColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(34.dp)
                    )
                    .clickable { soundManager.speak(question.speechPrompt) }
                    .padding(horizontal = 20.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = question.visualEmoji,
                    fontSize = 48.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = topic.domain,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TactileButton(
                text = "Soruyu Dinle",
                onClick = { soundManager.speak(question.speechPrompt) },
                color = topic.accentColor,
                shadowColor = topic.accentColor.copy(alpha = 0.72f),
                testTag = "topic_listen_button",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            TactileButton(
                text = stringResource(R.string.btn_speak_all_choices),
                onClick = {
                    question.options.forEachIndexed { index, option ->
                        soundManager.speak(option.second, flush = index == 0)
                    }
                },
                color = topic.accentColor,
                shadowColor = topic.accentColor.copy(alpha = 0.55f),
                testTag = "topic_listen_all_options_button",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Answer Choices Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                question.options.chunked(2).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, (emoji, label) ->
                            val actualIndex = rowIdx * 2 + colIdx
                            val isWrong = wrongIdx == actualIndex
                            val isCorrect = solved && actualIndex == question.correctIndex
                            var hasFocus by remember(topic.id, qIndex, actualIndex) { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .offset { IntOffset(if (isWrong) shake.value.roundToInt() else 0, 0) }
                                    .height(114.dp)
                                    .testTag("topic_option_$actualIndex")
                                    .onFocusChanged { hasFocus = it.isFocused }
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(if (isCorrect) MeadowGreen else Color.White)
                                    .border(
                                        width = if (hasFocus) 5.dp else 3.dp,
                                        color = when {
                                            hasFocus -> InkPrimary
                                            isCorrect -> MeadowGreen
                                            isWrong -> CoralPrimary
                                            else -> topic.accentColor.copy(alpha = 0.35f)
                                        },
                                        shape = RoundedCornerShape(28.dp)
                                    )
                                    .clickable(enabled = !solved) { pick(actualIndex) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = emoji, fontSize = 30.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isCorrect) Color.White else InkPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        IconButton(
                                            onClick = { soundManager.speak(label) },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = "$label seçeneğini sesli oku",
                                                tint = if (isCorrect) Color.White else topic.accentColor,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                    }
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
