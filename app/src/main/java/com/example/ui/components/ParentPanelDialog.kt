package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.PlayerProgress
import com.example.data.ChildProfile
import com.example.data.CurriculumTopics
import com.example.data.OfflineLearningPlan
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.TealSecondary

@Composable
fun ParentPanelDialog(
    progress: PlayerProgress,
    learningPlan: OfflineLearningPlan,
    childProfiles: List<ChildProfile>,
    selectedProfileId: String,
    voiceAvailable: Boolean,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String) -> Boolean,
    onSetDailyLimit: (Int) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetVoice: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onShareReport: () -> Unit,
    onDismiss: () -> Unit
) {
    var gateQuestion by remember { mutableStateOf(ParentGateChallenge.create()) }
    var answerInput by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var wrongGate by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var profileMessage by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = if (unlocked) "Ebeveyn Kontrol Paneli" else "Ebeveyn Doğrulaması",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary
            )
        },
        text = {
            if (!unlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Devam etmek için soruyu çözün:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Text(
                        text = "${gateQuestion.firstFactor} × ${gateQuestion.secondFactor} = ?",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                        color = CoralPrimary
                    )
                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = {
                            answerInput = it.filter { ch -> ch.isDigit() }.take(3)
                            wrongGate = false
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Cevap") },
                        isError = wrongGate,
                        modifier = Modifier.fillMaxWidth().testTag("parent_gate_answer")
                    )
                    // Physical TV remotes can enter the parent-gate answer without opening an on-screen keyboard.
                    listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("Sil", "0", "Temizle")).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                var keyFocused by remember(key) { mutableStateOf(false) }
                                TextButton(
                                    modifier = Modifier
                                        .weight(1f)
                                        .onFocusChanged { keyFocused = it.isFocused }
                                        .border(
                                            width = if (keyFocused) 3.dp else 1.dp,
                                            color = if (keyFocused) BerryPurple else Color(0xFFE5DED3),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    onClick = {
                                        answerInput = when (key) {
                                            "Sil" -> answerInput.dropLast(1)
                                            "Temizle" -> ""
                                            else -> (answerInput + key).take(3)
                                        }
                                        wrongGate = false
                                    }
                                ) {
                                    Text(key, color = TealSecondary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (wrongGate) {
                        Text(
                            text = "Lütfen tekrar deneyin.",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoralPrimary
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Çocuk Profilleri",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Her çocuğun yıldızları ve gelişim kayıtları ayrı tutulur. En fazla 5 profil oluşturulabilir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    childProfiles.forEach { profile ->
                        var profileFocused by remember(profile.id) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { profileFocused = it.isFocused }
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (profile.id == selectedProfileId) TealSecondary.copy(alpha = 0.14f) else Color(0xFFF5F2EC))
                                .border(
                                    width = if (profileFocused) 4.dp else 1.dp,
                                    color = if (profileFocused) BerryPurple else if (profile.id == selectedProfileId) TealSecondary else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectProfile(profile.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (profile.id == selectedProfileId) "●  ${profile.name}" else "○  ${profile.name}",
                                color = InkPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    if (childProfiles.size < 5) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newProfileName,
                                onValueChange = {
                                    newProfileName = it.take(24)
                                    profileMessage = null
                                },
                                singleLine = true,
                                label = { Text("Yeni çocuk adı") },
                                modifier = Modifier.weight(1f)
                            )
                            TactileButton(
                                text = "Ekle",
                                onClick = {
                                    val created = onCreateProfile(newProfileName)
                                    profileMessage = if (created) "Profil oluşturuldu." else "Bir ad yazın veya profil sınırını kontrol edin."
                                    if (created) newProfileName = ""
                                },
                                color = TealSecondary,
                                shadowColor = TealSecondary.copy(alpha = 0.72f),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                testTag = "parent_add_profile_button"
                            )
                        }
                        profileMessage?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }

                    // Screen Time Limit
                    Text(
                        text = "Günlük Ekran Süresi Limiti",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = "Bugün kullanılan: ${progress.dailyUsedMinutes} / ${progress.dailyLimitMinutes} dakika",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEFEAE2))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (progress.dailyUsedMinutes.toFloat() /
                                        progress.dailyLimitMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
                                )
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (progress.dailyUsedMinutes >= progress.dailyLimitMinutes) CoralPrimary else TealSecondary)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 30, 45).forEach { mins ->
                            val selected = progress.dailyLimitMinutes == mins
                            var limitFocused by remember(mins) { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .onFocusChanged { limitFocused = it.isFocused }
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) TealSecondary else Color(0xFFF3EFE8))
                                    .border(
                                        width = if (limitFocused) 4.dp else 1.5.dp,
                                        color = if (limitFocused) BerryPurple else if (selected) TealSecondary else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSetDailyLimit(mins) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$mins dk",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                    color = if (selected) Color.White else InkPrimary
                                )
                            }
                        }
                    }

                    // Audio Toggles: outline the complete row while the switch receives TV remote focus.
                    var soundRowFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { soundRowFocused = it.hasFocus }
                            .border(
                                width = if (soundRowFocused) 3.dp else 1.dp,
                                color = if (soundRowFocused) BerryPurple else Color(0xFFEDE7DE),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Oyun Sesleri", style = MaterialTheme.typography.bodyLarge, color = InkPrimary)
                        Switch(checked = progress.soundEnabled, onCheckedChange = onSetSound)
                    }
                    var voiceRowFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { voiceRowFocused = it.hasFocus }
                            .border(
                                width = if (voiceRowFocused) 3.dp else 1.dp,
                                color = if (voiceRowFocused) BerryPurple else Color(0xFFEDE7DE),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sesli Anlatım (TTS)", style = MaterialTheme.typography.bodyLarge, color = InkPrimary)
                        Switch(checked = progress.voiceEnabled, onCheckedChange = onSetVoice)
                    }
                    Text(
                        text = if (voiceAvailable) {
                            "Türkçe sesli okuma hazır."
                        } else {
                            "Türkçe ses paketi bulunamadı veya hazırlanıyor. Cihazın metin okuma ayarlarından Türkçe ses paketini yükleyin."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (voiceAvailable) MeadowGreen else CoralPrimary
                    )

                    // Graphical Development Report
                    Text(
                        text = "Gelişim Raporu (${progress.ageLevel.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    ProgressBarRow("Bilişsel & Şekil", progress.shapesCompleted, 10, BerryPurple)
                    ProgressBarRow("Hayvan & Doğa", progress.animalsFed, 10, MeadowGreen)
                    ProgressBarRow("Matematik & Sayı", progress.balloonsPopped, 25, SkyBlue)
                    ProgressBarRow("Dil, Sanat & Diğer", progress.bonusCompleted, 10, SunnyTertiary)

                    Text("Çevrimdışı öğrenme analizi", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                    TactileButton(
                        text = stringResource(R.string.parent_share_report),
                        onClick = onShareReport,
                        color = TealSecondary,
                        shadowColor = TealSecondary.copy(alpha = 0.72f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                        testTag = "parent_share_report_button"
                    )
                    Text(learningPlan.parentSummary, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    Text(
                        "Önerilen soru hedefi: ${learningPlan.suggestedQuestionCount} soru",
                        style = MaterialTheme.typography.bodySmall,
                        color = TealSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    learningPlan.insights.take(4).forEach { insight ->
                        val skillTitle = CurriculumTopics.firstOrNull { it.id == insight.skillId }?.title ?: insight.skillId
                        Text(
                            text = "$skillTitle: %${insight.accuracyPercent} genel · %${insight.recentAccuracyPercent} son yanıtlar · ${insight.attempts} deneme",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "Veri miktarı göstergesi: %${insight.confidencePercent} · Ortalama yanıt: ${insight.averageDurationSeconds} sn · Önerilen seviye: ${insight.suggestedDifficulty}/4",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Text(
                            text = insight.recommendation,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    if (confirmReset) {
                        Text(
                            "Bu işlem seçili çocuğun kayıtlı ilerlemesini siler. Devam etmek istiyor musun?",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TactileButton(
                                text = "Vazgeç",
                                onClick = { confirmReset = false },
                                modifier = Modifier.weight(1f),
                                color = TealSecondary,
                                shadowColor = TealSecondary.copy(alpha = 0.72f),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                testTag = "parent_reset_cancel_button"
                            )
                            TactileButton(
                                text = "Evet, sıfırla",
                                onClick = {
                                    confirmReset = false
                                    onResetProgress()
                                },
                                modifier = Modifier.weight(1f),
                                color = CoralPrimary,
                                shadowColor = CoralPrimary.copy(alpha = 0.72f),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                testTag = "parent_reset_confirm_button"
                            )
                        }
                    } else {
                        TactileButton(
                            text = "Tüm İlerlemeyi Sıfırla",
                            onClick = { confirmReset = true },
                            color = CoralPrimary,
                            shadowColor = CoralPrimary.copy(alpha = 0.72f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                            testTag = "parent_reset_progress_button"
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!unlocked) {
                TactileButton(
                    text = "Giriş",
                    onClick = {
                        if (ParentGateChallenge.isCorrect(gateQuestion, answerInput.toIntOrNull())) {
                            unlocked = true
                        } else {
                            wrongGate = true
                            // Yanlış yanıtta yeni soru üret ve önceki cevabı temizle.
                            gateQuestion = ParentGateChallenge.create()
                            answerInput = ""
                        }
                    },
                    color = TealSecondary,
                    shadowColor = TealSecondary.copy(alpha = 0.72f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    testTag = "parent_gate_submit_button"
                )
            } else {
                TactileButton(
                    text = "Tamam",
                    onClick = onDismiss,
                    color = TealSecondary,
                    shadowColor = TealSecondary.copy(alpha = 0.72f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    testTag = "parent_dialog_confirm_button"
                )
            }
        },
        dismissButton = {
            TactileButton(
                text = "Kapat",
                onClick = onDismiss,
                color = CoralPrimary,
                shadowColor = CoralPrimary.copy(alpha = 0.72f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                testTag = "parent_dialog_dismiss_button"
            )
        }
    )
}

@Composable
private fun ProgressBarRow(
    label: String,
    value: Int,
    goal: Int,
    color: Color
) {
    val ratio = (value.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            Text(text = "$value / $goal", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFEEE8DE))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (ratio == 0f) 0.04f else ratio)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
