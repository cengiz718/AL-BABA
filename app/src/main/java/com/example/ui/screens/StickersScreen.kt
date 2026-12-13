package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AllStickers
import com.example.data.PlayerProgress
import com.example.ui.components.StarPill
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunnyDark
import com.example.ui.theme.SunnyTertiary

@Composable
fun StickersScreen(
    progress: PlayerProgress,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.stickers_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkPrimary
                )
                Text(
                    text = stringResource(R.string.stickers_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
            StarPill(stars = progress.stars)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBadge(
                label = "Şekiller",
                value = "${progress.shapesCompleted}",
                color = Color(0xFF14B8A6),
                modifier = Modifier.weight(1f)
            )
            StatBadge(
                label = "Hayvanlar",
                value = "${progress.animalsFed}",
                color = Color(0xFF3EC45E),
                modifier = Modifier.weight(1f)
            )
            StatBadge(
                label = "Balonlar",
                value = "${progress.balloonsPopped}",
                color = Color(0xFF3AA8FF),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(AllStickers, key = { it.id }) { sticker ->
                val unlocked = progress.unlockedStickerIds.contains(sticker.id)
                val accent = Color(sticker.accentHex)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(if (unlocked) Color.White else Color(0xFFF3ECE1))
                        .border(
                            width = 2.5.dp,
                            color = if (unlocked) accent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(26.dp)
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(
                                    if (unlocked) accent.copy(alpha = 0.16f)
                                    else Color(0xFFE5DCD0)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (unlocked) {
                                Text(text = sticker.emoji, fontSize = 38.sp)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Kilitli çıkartma",
                                    tint = InkMuted,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = sticker.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = if (unlocked) InkPrimary else InkMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (unlocked) SunnyDark else InkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (unlocked) " Açıldı!" else " ${sticker.requiredStars} yıldız",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (unlocked) BerryPurple else InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(2.dp, color.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
    }
}
