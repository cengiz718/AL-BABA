package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumTopic
import com.example.data.CurriculumTopics
import com.example.data.DevelopmentDomain
import com.example.data.DevelopmentDomains
import com.example.data.PlayerProgress
import com.example.ui.components.StarPill
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumScreen(
    progress: PlayerProgress,
    onOpenTopic: (CurriculumTopic) -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gelişim Alanları & Konular",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = "Okul öncesi ve ilkokula hazırlık etkinlikleri",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
                StarPill(stars = progress.stars)
            }
        }

        // Playable Music & Rhythm Spotlight
        item {
            var musicFocused by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("curriculum_music_card")
                    .onFocusChanged { musicFocused = it.isFocused }
                    .clip(RoundedCornerShape(26.dp))
                    .background(CoralPrimary)
                    .border(if (musicFocused) 5.dp else 0.dp, Color.White, RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenMusic)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎵", fontSize = 30.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Müzik ve Ritim",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Renkli ksilofonda kendi melodini çal!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // Interactive Topics Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Temel Öğrenme Konuları",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        }

        items(CurriculumTopics, key = { it.id }) { topic ->
            var topicFocused by remember(topic.id) { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topic_card_${topic.id}")
                    .onFocusChanged { topicFocused = it.isFocused }
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(if (topicFocused) 5.dp else 2.dp, if (topicFocused) CoralPrimary else topic.accentColor.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                    .clickable { onOpenTopic(topic) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(topic.accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = topic.emoji, fontSize = 28.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        color = InkPrimary
                    )
                    Text(
                        text = topic.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Text(
                        text = "${topic.questions.size} özgün soru",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = topic.accentColor
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(topic.accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Development Domains Section
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "5 Gelişim Alanı",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        }

        items(DevelopmentDomains, key = { it.id }) { domain ->
            DomainCard(
                domain = domain,
                onClick = {
                    val linked = CurriculumTopics.firstOrNull { it.id == domain.linkedTopicId }
                    if (linked != null) onOpenTopic(linked)
                }
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DomainCard(
    domain: DevelopmentDomain,
    onClick: () -> Unit
) {
    var focused by remember(domain.id) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(if (focused) 5.dp else 2.dp, if (focused) CoralPrimary else domain.accentColor.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(domain.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = domain.emoji, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = domain.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Text(
                    text = domain.summary,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            domain.skills.forEach { skill ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(domain.accentColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = skill,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = domain.accentColor
                    )
                }
            }
        }
    }
}
