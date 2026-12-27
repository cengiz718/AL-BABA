package com.example

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.SoundManager
import com.example.data.CurriculumTopic
import com.example.data.DailyUsagePolicy
import com.example.data.LearningReportFormatter
import com.example.data.ProgressStore
import com.example.data.StickerItem
import com.example.ui.components.ParentPanelDialog
import com.example.ui.components.StickerUnlockPopup
import com.example.ui.screens.AnimalsGameScreen
import com.example.ui.screens.AppScreen
import com.example.ui.screens.ColoringGameScreen
import com.example.ui.screens.CurriculumScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettersGameScreen
import com.example.ui.screens.MathBasketGameScreen
import com.example.ui.screens.MemoryGameScreen
import com.example.ui.screens.MusicRhythmScreen
import com.example.ui.screens.NumbersGameScreen
import com.example.ui.screens.OddOneOutGameScreen
import com.example.ui.screens.PatternGameScreen
import com.example.ui.screens.SeasonsGameScreen
import com.example.ui.screens.ShadowGameScreen
import com.example.ui.screens.ShapesGameScreen
import com.example.ui.screens.SpaceScienceGameScreen
import com.example.ui.screens.StickersScreen
import com.example.ui.screens.TopicActivityScreen
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SoftPeachContainer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                KucukKasifApp(context = this)
            }
        }
    }
}

private data class BottomNavDest(
    val screen: AppScreen,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
private fun KucukKasifApp(context: ComponentActivity) {
    val progressStore = remember { ProgressStore(context) }
    val soundManager = remember {
        val initialProgress = progressStore.progress.value
        SoundManager(
            context = context,
            initialSoundEnabled = initialProgress.soundEnabled,
            initialVoiceEnabled = initialProgress.voiceEnabled
        )
    }
    val voiceAvailable by soundManager.voiceAvailable.collectAsState()
    val progress by progressStore.progress.collectAsState()
    val learningPlan by progressStore.learningPlan.collectAsState()
    val childProfiles by progressStore.profiles.collectAsState()
    val selectedProfileId by progressStore.selectedProfileId.collectAsState()
    val selectedProfileName = childProfiles.firstOrNull { it.id == selectedProfileId }?.name ?: "Çocuk 1"

    LaunchedEffect(progress.soundEnabled, progress.voiceEnabled) {
        soundManager.soundEnabled = progress.soundEnabled
        soundManager.voiceEnabled = progress.voiceEnabled
    }

    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var activeTopic by remember { mutableStateOf<CurriculumTopic?>(null) }
    var newlyUnlockedSticker by remember { mutableStateOf<StickerItem?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showDailyLimitDialog by remember { mutableStateOf(false) }
    var limitSettingsButtonFocused by remember { mutableStateOf(false) }
    var resetConfirmFocused by remember { mutableStateOf(false) }
    var resetCancelFocused by remember { mutableStateOf(false) }
    var isAppForeground by remember { mutableStateOf(true) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    isAppForeground = true
                    progressStore.refreshDailyUsage()
                }
                Lifecycle.Event.ON_STOP -> isAppForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isAppForeground, progress.dailyLimitMinutes) {
        if (isAppForeground) {
            var lastRecordedAt = SystemClock.elapsedRealtime()
            try {
                while (true) {
                    progressStore.refreshDailyUsage()
                    val latestProgress = progressStore.progress.value
                    val tickSeconds = DailyUsagePolicy.nextUsageTickSeconds(
                        usedSeconds = latestProgress.dailyUsedSeconds,
                        limitMinutes = latestProgress.dailyLimitMinutes
                    )
                    if (tickSeconds <= 0) break

                    // Use 15-second batches normally, then stop exactly at the configured limit.
                    delay(tickSeconds * 1_000L)
                    val now = SystemClock.elapsedRealtime()
                    val elapsedSeconds = ((now - lastRecordedAt) / 1_000L).toInt()
                    if (elapsedSeconds > 0) {
                        progressStore.recordUsageSeconds(elapsedSeconds)
                        lastRecordedAt += elapsedSeconds * 1_000L
                    }
                }
            } finally {
                // Count the final partial interval when Android backgrounds or destroys the activity.
                val now = SystemClock.elapsedRealtime()
                val elapsedSeconds = ((now - lastRecordedAt) / 1_000L).toInt()
                if (elapsedSeconds > 0) progressStore.recordUsageSeconds(elapsedSeconds)
            }
        }
    }

    LaunchedEffect(
        currentScreen,
        showSettingsDialog,
        showResetConfirm,
        progress.dailyUsedMinutes,
        progress.dailyLimitMinutes
    ) {
        if (progress.dailyUsedMinutes < progress.dailyLimitMinutes) {
            showDailyLimitDialog = false
        } else {
            if (currentScreen != AppScreen.HOME) currentScreen = AppScreen.HOME
            // The limit dialog is temporarily replaced by parent settings/confirmation.
            // Re-open it when those dialogs close unless the parent raises the limit.
            showDailyLimitDialog = DailyUsagePolicy.shouldShowLimitDialog(
                usedMinutes = progress.dailyUsedMinutes,
                limitMinutes = progress.dailyLimitMinutes,
                parentSettingsOpen = showSettingsDialog,
                resetConfirmationOpen = showResetConfirm
            )
        }
    }

    val navItems = remember {
        listOf(
            BottomNavDest(AppScreen.HOME, R.string.nav_home, Icons.Rounded.Home),
            BottomNavDest(AppScreen.CURRICULUM, R.string.nav_curriculum, Icons.Rounded.MenuBook),
            BottomNavDest(AppScreen.SHAPES, R.string.nav_shapes, Icons.Rounded.Extension),
            BottomNavDest(AppScreen.ANIMALS, R.string.nav_animals, Icons.Rounded.Pets),
            BottomNavDest(AppScreen.STICKERS, R.string.nav_stickers, Icons.Rounded.AutoAwesome)
        )
    }

    val showBottomBar = currentScreen == AppScreen.HOME ||
        currentScreen == AppScreen.CURRICULUM ||
        currentScreen == AppScreen.STICKERS

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    navItems.forEach { item ->
                        val selected = currentScreen == item.screen
                        var navFocused by remember(item.screen) { mutableStateOf(false) }
                        NavigationBarItem(
                            modifier = Modifier
                                .testTag("nav_${item.screen.name.lowercase()}")
                                .onFocusChanged { navFocused = it.isFocused }
                                .border(
                                    width = if (navFocused) 4.dp else 0.dp,
                                    color = BerryPurple,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            selected = selected,
                            onClick = {
                                soundManager.playTap()
                                currentScreen = item.screen
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CoralPrimary,
                                selectedTextColor = CoralPrimary,
                                indicatorColor = SoftPeachContainer,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    progress = progress,
                    onSelectAgeLevel = { level ->
                        soundManager.playTap()
                        progressStore.setAgeLevel(level)
                        soundManager.speak("${level.label} ${level.levelTitle} seçildi!")
                    },
                    onOpenGame = { target ->
                        soundManager.playTap()
                        currentScreen = target
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onOpenSettings = {
                        soundManager.playTap()
                        showSettingsDialog = true
                    },
                    profileName = selectedProfileName
                )

                AppScreen.CURRICULUM -> CurriculumScreen(
                    progress = progress,
                    onOpenTopic = { topic ->
                        soundManager.playTap()
                        activeTopic = topic
                        currentScreen = AppScreen.TOPIC
                    },
                    onOpenMusic = {
                        soundManager.playTap()
                        currentScreen = AppScreen.MUSIC
                    }
                )

                AppScreen.SHAPES -> ShapesGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onMatchSuccess = {
                        val unlocked = progressStore.recordShapeMatch()
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.ANIMALS -> AnimalsGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onAnimalFed = {
                        val unlocked = progressStore.recordAnimalFed()
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.NUMBERS -> NumbersGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onRoundComplete = { popped ->
                        val unlocked = progressStore.recordBalloonRound(popped)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.COLORING -> ColoringGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onColoringComplete = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 15, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.SHADOW -> ShadowGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onMatchSuccess = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 10, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.ODD_ONE_OUT -> OddOneOutGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onSuccess = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 10, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.LETTERS -> LettersGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onLetterMatched = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 10, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.MEMORY -> MemoryGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onWin = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 20, earnedStars = 2)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.PATTERN -> PatternGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onSuccess = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 15, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.MUSIC -> MusicRhythmScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onPlayReward = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 10, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.CURRICULUM
                    }
                )

                AppScreen.SEASONS -> SeasonsGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onSuccess = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 15, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.MATH_BASKET -> MathBasketGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onRoundComplete = { count ->
                        val unlocked = progressStore.recordBalloonRound(count)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.SPACE_SCIENCE -> SpaceScienceGameScreen(
                    progress = progress,
                    soundManager = soundManager,
                    onExperimentComplete = {
                        val unlocked = progressStore.recordBonusSuccess(earnedPoints = 15, earnedStars = 1)
                        if (unlocked != null) newlyUnlockedSticker = unlocked
                    },
                    onAnswerAttempt = { skillId, isCorrect, durationMs ->
                        progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                    },
                    onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                    onBack = {
                        soundManager.playTap()
                        currentScreen = AppScreen.HOME
                    }
                )

                AppScreen.TOPIC -> {
                    val topic = activeTopic
                    if (topic != null) {
                        TopicActivityScreen(
                            topic = topic,
                            progress = progress,
                            learningPlan = learningPlan,
                            soundManager = soundManager,
                            onQuestionSolved = {
                                val unlocked = progressStore.recordBonusSuccess(earnedPoints = 10, earnedStars = 1)
                                if (unlocked != null) newlyUnlockedSticker = unlocked
                            },
                            onAnswerAttempt = { skillId, isCorrect, durationMs ->
                                progressStore.recordSkillAttempt(skillId, isCorrect, durationMs)
                            },
                            onToggleSound = { progressStore.setSoundEnabled(!progress.soundEnabled) },
                            onBack = {
                                soundManager.playTap()
                                currentScreen = AppScreen.CURRICULUM
                            }
                        )
                    } else {
                        currentScreen = AppScreen.CURRICULUM
                    }
                }

                AppScreen.STICKERS -> StickersScreen(progress = progress)
            }

            StickerUnlockPopup(
                sticker = newlyUnlockedSticker,
                onDismiss = { newlyUnlockedSticker = null }
            )
        }
    }

    if (showSettingsDialog) {
        ParentPanelDialog(
            progress = progress,
            learningPlan = learningPlan,
            childProfiles = childProfiles,
            selectedProfileId = selectedProfileId,
            voiceAvailable = voiceAvailable,
            onSelectProfile = { progressStore.selectProfile(it) },
            onCreateProfile = { progressStore.createProfile(it) },
            onSetDailyLimit = { progressStore.setDailyLimit(it) },
            onSetSound = { progressStore.setSoundEnabled(it) },
            onSetVoice = { progressStore.setVoiceEnabled(it) },
            onResetProgress = {
                showSettingsDialog = false
                showResetConfirm = true
            },
            onShareReport = {
                val report = LearningReportFormatter.format(
                    childName = selectedProfileName,
                    ageLabel = progress.ageLevel.label,
                    stars = progress.stars,
                    score = progress.score,
                    usedMinutes = progress.dailyUsedMinutes,
                    dailyLimitMinutes = progress.dailyLimitMinutes,
                    plan = learningPlan
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Kaşifci gelişim raporu")
                    putExtra(Intent.EXTRA_TEXT, report)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Gelişim raporunu paylaş"))
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showDailyLimitDialog) {
        AlertDialog(
            onDismissRequest = { },
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White,
            title = { Text("Bugünkü keşif zamanı tamamlandı") },
            text = {
                Text("Bugün için belirlenen ${progress.dailyLimitMinutes} dakikalık öğrenme süresi doldu. Yeni süre belirlemek için ebeveyn kontrolünü açın.")
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier
                        .testTag("daily_limit_parent_settings")
                        .onFocusChanged { limitSettingsButtonFocused = it.isFocused }
                        .border(
                            width = if (limitSettingsButtonFocused) 4.dp else 0.dp,
                            color = BerryPurple,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    onClick = {
                        showDailyLimitDialog = false
                        showSettingsDialog = true
                    }
                ) {
                    Text("Ebeveyn Ayarları", color = CoralPrimary)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White,
            title = { Text(stringResource(R.string.settings_reset)) },
            text = { Text(stringResource(R.string.settings_reset_confirm)) },
            confirmButton = {
                TextButton(
                    modifier = Modifier
                        .testTag("reset_confirm_yes")
                        .onFocusChanged { resetConfirmFocused = it.isFocused }
                        .border(
                            width = if (resetConfirmFocused) 4.dp else 0.dp,
                            color = BerryPurple,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    onClick = {
                        progressStore.resetAll()
                        showResetConfirm = false
                    }
                ) {
                    Text(stringResource(R.string.btn_yes), color = CoralPrimary)
                }
            },
            dismissButton = {
                TextButton(
                    modifier = Modifier
                        .testTag("reset_confirm_cancel")
                        .onFocusChanged { resetCancelFocused = it.isFocused }
                        .border(
                            width = if (resetCancelFocused) 4.dp else 0.dp,
                            color = BerryPurple,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    onClick = { showResetConfirm = false }
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}
