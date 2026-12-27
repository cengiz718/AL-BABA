package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgeLevel
import com.example.data.PlayerProgress
import com.example.ui.components.StarPill
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BubblePink
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.ToyOrange

enum class AppScreen {
    HOME,
    CURRICULUM,
    SHAPES,
    ANIMALS,
    NUMBERS,
    COLORING,
    SHADOW,
    ODD_ONE_OUT,
    LETTERS,
    MEMORY,
    PATTERN,
    MUSIC,
    SEASONS,
    MATH_BASKET,
    SPACE_SCIENCE,
    TOPIC,
    STICKERS
}

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    onSelectAgeLevel: (AgeLevel) -> Unit,
    onOpenGame: (AppScreen) -> Unit,
    onToggleSound: () -> Unit,
    onOpenSettings: () -> Unit,
    profileName: String = "Çocuk 1",
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_greeting),
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.home_tagline),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CoralPrimary
                    )
                    Text(
                        text = "Profil: $profileName",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StarPill(stars = progress.stars)
                    val soundCd = stringResource(R.string.cd_sound_toggle)
                    var soundFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("home_sound_toggle")
                            .onFocusChanged { soundFocused = it.isFocused }
                            .semantics { contentDescription = soundCd }
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(if (soundFocused) 4.dp else 2.dp, if (soundFocused) BerryPurple else CoralPrimary.copy(alpha = 0.25f), CircleShape)
                            .clickable(onClick = onToggleSound),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = if (progress.soundEnabled) CoralPrimary else InkSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    val settingsCd = stringResource(R.string.cd_settings)
                    var settingsFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("home_settings_button")
                            .onFocusChanged { settingsFocused = it.isFocused }
                            .semantics { contentDescription = settingsCd }
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(if (settingsFocused) 4.dp else 2.dp, if (settingsFocused) BerryPurple else TealSecondary.copy(alpha = 0.25f), CircleShape)
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Age Group Level Selector (3-4, 5-6, 7-8, 9-10)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgeLevel.entries.forEach { level ->
                    val selected = progress.ageLevel == level
                    var levelFocused by remember(level.id) { mutableStateOf(false) }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("age_level_${level.id}")
                            .onFocusChanged { levelFocused = it.isFocused }
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) CoralPrimary else Color.White)
                            .border(
                                width = if (levelFocused) 4.dp else 2.dp,
                                color = if (levelFocused) BerryPurple else if (selected) CoralPrimary else CoralPrimary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectAgeLevel(level) }
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${level.emoji} ${level.label}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (selected) Color.White else InkPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = level.subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = if (selected) Color.White.copy(alpha = 0.9f) else InkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Guides Card: Süperman & Kurt
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE8F4FF))
                    .border(2.dp, SkyBlue.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SkyBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🦸‍♂️🐺", fontSize = 26.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kaşifci rehberleri: Cesur Kâşif & Bilge Kurt",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Çevrimdışı öğrenme • Telefon, tablet ve TV",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }
            }
        }

        // Hero Banner
        item {
            var heroFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .onFocusChanged { heroFocused = it.isFocused }
                    .shadow(16.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .border(if (heroFocused) 5.dp else 3.dp, if (heroFocused) BerryPurple else Color.White, RoundedCornerShape(30.dp))
                    .clickable { onOpenGame(AppScreen.SHAPES) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_world),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2D2540).copy(alpha = 0.56f),
                                    Color.Transparent
                                ),
                                endX = 560f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.58f)
                ) {
                    Text(
                        text = "3-10 Yaş\nKeşif Dünyası",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SunnyTertiary)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Hadi Başla",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = InkPrimary
                        )
                    }
                }
            }
        }

        // Section: Featured 3D Games
        item {
            Text(
                text = "3D Öne Çıkan Oyunlar",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        }

        item {
            FeaturedGameCard(
                title = stringResource(R.string.game_shapes_title),
                subtitle = stringResource(R.string.game_shapes_desc),
                imageRes = R.drawable.img_game_shapes,
                imageContentDesc = stringResource(R.string.cd_shapes_card),
                accentColor = TealSecondary,
                badgeText = "RENK & ŞEKİL",
                testTag = "card_game_shapes",
                onClick = { onOpenGame(AppScreen.SHAPES) }
            )
        }

        item {
            FeaturedGameCard(
                title = stringResource(R.string.game_animals_title),
                subtitle = stringResource(R.string.game_animals_desc),
                imageRes = R.drawable.img_game_animals,
                imageContentDesc = stringResource(R.string.cd_animals_card),
                accentColor = MeadowGreen,
                badgeText = "SESLİ DOSTLAR",
                testTag = "card_game_animals",
                onClick = { onOpenGame(AppScreen.ANIMALS) }
            )
        }

        item {
            FeaturedGameCard(
                title = stringResource(R.string.game_numbers_title),
                subtitle = stringResource(R.string.game_numbers_desc),
                imageRes = R.drawable.img_game_numbers,
                imageContentDesc = stringResource(R.string.cd_numbers_card),
                accentColor = SkyBlue,
                badgeText = "1 - 8 SAYMA",
                testTag = "card_game_numbers",
                onClick = { onOpenGame(AppScreen.NUMBERS) }
            )
        }

        // Section: Expanded Educational Suite
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Dikkat, Okuma ve Boyama",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniGameTile(
                        title = "Sihirli Boyama",
                        subtitle = "Boyama sayfası",
                        emoji = "🎨",
                        accent = BubblePink,
                        testTag = "card_game_coloring",
                        onClick = { onOpenGame(AppScreen.COLORING) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Gölge Oyunu",
                        subtitle = "Dikkat artır",
                        emoji = "🌒",
                        accent = BerryPurple,
                        testTag = "card_game_shadow",
                        onClick = { onOpenGame(AppScreen.SHADOW) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniGameTile(
                        title = "Farklıyı Bul",
                        subtitle = "Görsel zekâ",
                        emoji = "🔍",
                        accent = ToyOrange,
                        testTag = "card_game_odd_one_out",
                        onClick = { onOpenGame(AppScreen.ODD_ONE_OUT) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Harfleri Öğren",
                        subtitle = "Okumaya giriş",
                        emoji = "🔤",
                        accent = TealSecondary,
                        testTag = "card_game_letters",
                        onClick = { onOpenGame(AppScreen.LETTERS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniGameTile(
                        title = "Hafıza Kartları",
                        subtitle = "Zeka oyunu",
                        emoji = "🧠",
                        accent = BerryPurple,
                        testTag = "card_game_memory",
                        onClick = { onOpenGame(AppScreen.MEMORY) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Örüntü & Zeka",
                        subtitle = "Sıralı mantık",
                        emoji = "🧩",
                        accent = CoralPrimary,
                        testTag = "card_game_pattern",
                        onClick = { onOpenGame(AppScreen.PATTERN) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniGameTile(
                        title = "Müzik & Ritim",
                        subtitle = "Renkli nota tuşları",
                        emoji = "🎵",
                        accent = BubblePink,
                        testTag = "card_game_music",
                        onClick = { onOpenGame(AppScreen.MUSIC) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Öğrenme Konuları",
                        subtitle = "Zıt, fen, İngilizce",
                        emoji = "📚",
                        accent = MeadowGreen,
                        testTag = "card_game_curriculum",
                        onClick = { onOpenGame(AppScreen.CURRICULUM) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniGameTile(
                        title = "Mevsim & Giysi",
                        subtitle = "Doğa ve fen",
                        emoji = "☀️",
                        accent = SkyBlue,
                        testTag = "card_game_seasons",
                        onClick = { onOpenGame(AppScreen.SEASONS) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Matematik Sepeti",
                        subtitle = "Nesne sayma",
                        emoji = "🧺",
                        accent = SunnyTertiary,
                        testTag = "card_game_math_basket",
                        onClick = { onOpenGame(AppScreen.MATH_BASKET) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Uzay ve Bilim",
                        subtitle = "Gezegen & deney",
                        emoji = "🚀",
                        accent = BerryPurple,
                        testTag = "card_game_space_science",
                        onClick = { onOpenGame(AppScreen.SPACE_SCIENCE) },
                        modifier = Modifier.weight(1f)
                    )
                    MiniGameTile(
                        title = "Ödüllerim",
                        subtitle = "${progress.unlockedStickerIds.size} çıkartma",
                        emoji = "🏆",
                        accent = SunnyTertiary,
                        testTag = "card_game_stickers",
                        onClick = { onOpenGame(AppScreen.STICKERS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FeaturedGameCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    imageContentDesc: String,
    accentColor: Color,
    badgeText: String,
    testTag: String,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .onFocusChanged { focused = it.isFocused }
            .shadow(if (focused) 18.dp else 12.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(Color.White, accentColor.copy(alpha = 0.07f))))
            .border(if (focused) 4.dp else 2.dp, if (focused) BerryPurple else accentColor.copy(alpha = 0.32f), RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = imageContentDesc,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(106.dp, 92.dp)
                .shadow(7.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.14f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                maxLines = 2
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun MiniGameTile(
    title: String,
    subtitle: String,
    emoji: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .testTag(testTag)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .shadow(if (focused) 16.dp else 10.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(Color.White, accent.copy(alpha = 0.10f))))
            .border(if (focused) 4.dp else 2.dp, if (focused) BerryPurple else accent.copy(alpha = 0.34f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.10f)))),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 32.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
            color = InkPrimary,
            maxLines = 1
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
    }
}
