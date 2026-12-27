package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlinx.coroutines.flow.update

enum class AgeLevel(
    val id: String,
    val label: String,
    val subtitle: String,
    val emoji: String,
    val levelTitle: String
) {
    AGE_3_4("3_4", "3-4 Yaş", "36-48 Ay", "🌱", "Keşif Seviyesi"),
    AGE_5_6("5_6", "5-6 Yaş", "60-72 Ay", "🌳", "İlkokula Hazırlık"),
    AGE_7_8("7_8", "7-8 Yaş", "84-96 Ay", "🚀", "Gelişim ve Keşif"),
    AGE_9_10("9_10", "9-10 Yaş", "108-120 Ay", "🏆", "İleri Seviye");

    companion object {
        fun fromId(id: String?): AgeLevel = when (id) {
            "4_5" -> AGE_5_6 // Migrate the previous profile selection.
            else -> entries.firstOrNull { it.id == id } ?: AGE_5_6
        }
    }
}

data class ChildProfile(val id: String, val name: String)

data class StickerItem(
    val id: String,
    val title: String,
    val emoji: String,
    val requiredStars: Int,
    val accentHex: Long
)

internal fun nextUniqueAttemptTimestamp(nowEpochMs: Long, previousAttempts: List<LearningAttempt>): Long {
    val lastTimestamp = previousAttempts.maxOfOrNull { it.occurredAtEpochMs } ?: 0L
    return nowEpochMs.coerceAtLeast(lastTimestamp + 1L)
}

internal fun normalizeSkillId(storedId: String): String =
    if (storedId == "superman_wolf") "hero_wolf" else storedId

internal fun sanitizeProfileName(name: String): String =
    name.replace(Regex("""\\[nrt]"""), " ")
        .map { if (Character.isISOControl(it)) ' ' else it }.joinToString("")
        .replace('|', ' ')
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .joinToString(" ")
        .take(24)

data class PlayerProgress(
    val stars: Int = 0,
    val score: Int = 0,
    val shapesCompleted: Int = 0,
    val animalsFed: Int = 0,
    val balloonsPopped: Int = 0,
    val bonusCompleted: Int = 0,
    val ageLevel: AgeLevel = AgeLevel.AGE_5_6,
    val dailyLimitMinutes: Int = 30,
    val dailyUsedMinutes: Int = 0,
    val dailyUsedSeconds: Int = 0,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val unlockedStickerIds: Set<String> = emptySet()
)

val AllStickers = listOf(
    StickerItem("star_explorer", "Yıldız Kâşif", "⭐", 1, 0xFFFFB820),
    StickerItem("brave_hero", "Yıldız Kahraman", "🦸‍♂️", 2, 0xFF3A9BFF),
    StickerItem("happy_cube", "Renkli Küp", "🟥", 4, 0xFFFF595E),
    StickerItem("wise_wolf", "Bilge Kurt", "🐺", 6, 0xFF6C757D),
    StickerItem("cute_cat", "Neşeli Kedi", "🐱", 8, 0xFFFF8C42),
    StickerItem("golden_balloon", "Balon Ustası", "🎈", 11, 0xFF3A9BFF),
    StickerItem("honey_bear", "Ballı Ayıcık", "🐻", 14, 0xFF8E63F5),
    StickerItem("rainbow_crown", "Gökkuşağı Tacı", "👑", 18, 0xFF14B8A6),
    StickerItem("happy_bunny", "Zıpzıp Tavşan", "🐰", 22, 0xFFFF66A3),
    StickerItem("super_genius", "Süper Dâhi", "🏆", 25, 0xFF42C767)
)

class ProgressStore(context: Context) {
    private val profileMeta = context.getSharedPreferences("kasifci_profiles", Context.MODE_PRIVATE)
    private val appContext = context.applicationContext
    private var activeProfileId = profileMeta.getString(KEY_SELECTED_PROFILE, DEFAULT_PROFILE_ID) ?: DEFAULT_PROFILE_ID
    private var prefs = profilePreferences(activeProfileId)

    private fun profilePreferences(id: String) = if (id == DEFAULT_PROFILE_ID) {
        appContext.getSharedPreferences("kucuk_kasif_progress", Context.MODE_PRIVATE)
    } else {
        appContext.getSharedPreferences("kasifci_profile_$id", Context.MODE_PRIVATE)
    }

    private val _profiles = MutableStateFlow(loadProfiles())

    init {
        if (_profiles.value.none { it.id == activeProfileId }) {
            activeProfileId = DEFAULT_PROFILE_ID
            prefs = profilePreferences(DEFAULT_PROFILE_ID)
            profileMeta.edit().putString(KEY_SELECTED_PROFILE, activeProfileId).apply()
        }
    }

    val profiles: StateFlow<List<ChildProfile>> = _profiles.asStateFlow()
    private val _selectedProfileId = MutableStateFlow(activeProfileId)
    val selectedProfileId: StateFlow<String> = _selectedProfileId.asStateFlow()

    private fun loadProfiles(): List<ChildProfile> {
        val stored = profileMeta.getStringSet(KEY_PROFILES, emptySet()).orEmpty()
        val parsed = stored.mapNotNull { record ->
            val split = record.split('|', limit = 2)
            if (split.size == 2 && split[0].isNotBlank()) {
                val safeName = sanitizeProfileName(split[1])
                if (safeName.isNotBlank()) ChildProfile(split[0], safeName) else null
            } else null
        }.toMutableList()
        if (parsed.none { it.id == DEFAULT_PROFILE_ID }) {
            parsed.add(0, ChildProfile(DEFAULT_PROFILE_ID, "Çocuk 1"))
            saveProfiles(parsed)
        }
        return parsed.sortedBy { if (it.id == DEFAULT_PROFILE_ID) 0 else 1 }
    }

    private fun saveProfiles(items: List<ChildProfile>) {
        profileMeta.edit().putStringSet(
            KEY_PROFILES,
            items.map { "${it.id}|${sanitizeProfileName(it.name)}" }.toSet()
        ).apply()
    }

    fun createProfile(name: String): Boolean {
        val safeName = sanitizeProfileName(name)
        if (safeName.isBlank() || _profiles.value.size >= MAX_PROFILES) return false
        val created = ChildProfile(UUID.randomUUID().toString().take(8), safeName)
        val updated = _profiles.value + created
        saveProfiles(updated)
        _profiles.value = updated
        selectProfile(created.id)
        return true
    }

    fun selectProfile(profileId: String) {
        if (_profiles.value.none { it.id == profileId } || activeProfileId == profileId) return
        activeProfileId = profileId
        profileMeta.edit().putString(KEY_SELECTED_PROFILE, profileId).apply()
        prefs = profilePreferences(profileId)
        _selectedProfileId.value = profileId
        _progress.value = load()
        _learningPlan.value = OfflineLearningEngine.analyze(loadAttempts())
    }

    private val _progress = MutableStateFlow(load())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _learningPlan = MutableStateFlow(OfflineLearningEngine.analyze(loadAttempts()))
    val learningPlan: StateFlow<OfflineLearningPlan> = _learningPlan.asStateFlow()

    private fun loadAttempts(): List<LearningAttempt> = prefs
        .getStringSet(KEY_LEARNING_ATTEMPTS, mutableSetOf())
        .orEmpty()
        .mapNotNull { encoded ->
            val parts = encoded.split('|')
            if (parts.size != 4) return@mapNotNull null
            val duration = parts[2].toLongOrNull() ?: return@mapNotNull null
            val timestamp = parts[3].toLongOrNull() ?: return@mapNotNull null
            LearningAttempt(normalizeSkillId(parts[0]), parts[1] == "1", duration, timestamp)
        }
        .sortedBy { it.occurredAtEpochMs }

    fun recordSkillAttempt(skillId: String, isCorrect: Boolean, durationMs: Long) {
        if (skillId.isBlank() || '|' in skillId) return
        val previousAttempts = loadAttempts()
        // SharedPreferences stores attempts in a Set; guarantee unique keys even when
        // two answers are recorded within the same millisecond.
        val recordedAt = nextUniqueAttemptTimestamp(System.currentTimeMillis(), previousAttempts)
        val updated = (previousAttempts + LearningAttempt(
            skillId = skillId,
            isCorrect = isCorrect,
            durationMs = durationMs.coerceAtLeast(0),
            occurredAtEpochMs = recordedAt
        )).takeLast(MAX_STORED_ATTEMPTS)
        prefs.edit().putStringSet(
            KEY_LEARNING_ATTEMPTS,
            updated.map { "${it.skillId}|${if (it.isCorrect) 1 else 0}|${it.durationMs}|${it.occurredAtEpochMs}" }.toMutableSet()
        ).apply()
        _learningPlan.value = OfflineLearningEngine.analyze(updated)
    }

    private fun load(): PlayerProgress {
        val stars = prefs.getInt(KEY_STARS, 0)
        return PlayerProgress(
            stars = stars,
            score = prefs.getInt(KEY_SCORE, 0),
            shapesCompleted = prefs.getInt(KEY_SHAPES, 0),
            animalsFed = prefs.getInt(KEY_ANIMALS, 0),
            balloonsPopped = prefs.getInt(KEY_BALLOONS, 0),
            bonusCompleted = prefs.getInt(KEY_BONUS, 0),
            ageLevel = AgeLevel.fromId(prefs.getString(KEY_AGE_LEVEL, AgeLevel.AGE_5_6.id)),
            dailyLimitMinutes = prefs.getInt(KEY_DAILY_LIMIT, 30),
            dailyUsedMinutes = DailyUsagePolicy.usedMinutes(readTodayUsageSeconds()),
            dailyUsedSeconds = readTodayUsageSeconds(),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            voiceEnabled = prefs.getBoolean(KEY_VOICE, true),
            unlockedStickerIds = AllStickers.filter { stars >= it.requiredStars }.map { it.id }.toSet()
        )
    }

    private fun todayKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date())

    private fun readTodayUsageSeconds(): Int {
        return if (prefs.getString(KEY_USAGE_DAY, null) == todayKey()) {
            prefs.getInt(KEY_USAGE_SECONDS, 0).coerceAtLeast(0)
        } else 0
    }

    fun refreshDailyUsage() {
        val seconds = readTodayUsageSeconds()
        _progress.update {
            it.copy(dailyUsedSeconds = seconds, dailyUsedMinutes = DailyUsagePolicy.usedMinutes(seconds))
        }
    }

    fun recordUsageSeconds(seconds: Int = 15) {
        val today = todayKey()
        val current = if (prefs.getString(KEY_USAGE_DAY, null) == today) {
            prefs.getInt(KEY_USAGE_SECONDS, 0).coerceAtLeast(0)
        } else 0
        val maximumSeconds = _progress.value.dailyLimitMinutes.coerceAtLeast(1) * 60
        val updated = DailyUsagePolicy.addSeconds(current, seconds, maximumSeconds)
        prefs.edit()
            .putString(KEY_USAGE_DAY, today)
            .putInt(KEY_USAGE_SECONDS, updated)
            .apply()
        _progress.update {
            it.copy(dailyUsedSeconds = updated, dailyUsedMinutes = DailyUsagePolicy.usedMinutes(updated))
        }
    }

    private fun save(p: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_STARS, p.stars)
            .putInt(KEY_SCORE, p.score)
            .putInt(KEY_SHAPES, p.shapesCompleted)
            .putInt(KEY_ANIMALS, p.animalsFed)
            .putInt(KEY_BALLOONS, p.balloonsPopped)
            .putInt(KEY_BONUS, p.bonusCompleted)
            .putString(KEY_AGE_LEVEL, p.ageLevel.id)
            .putInt(KEY_DAILY_LIMIT, p.dailyLimitMinutes)
            .putBoolean(KEY_SOUND, p.soundEnabled)
            .putBoolean(KEY_VOICE, p.voiceEnabled)
            .apply()
    }

    fun recordShapeMatch(earnedPoints: Int = 10, earnedStars: Int = 1): StickerItem? {
        return updateWithReward { current ->
            current.copy(
                stars = current.stars + earnedStars,
                score = current.score + earnedPoints,
                shapesCompleted = current.shapesCompleted + 1
            )
        }
    }

    fun recordAnimalFed(earnedPoints: Int = 15, earnedStars: Int = 1): StickerItem? {
        return updateWithReward { current ->
            current.copy(
                stars = current.stars + earnedStars,
                score = current.score + earnedPoints,
                animalsFed = current.animalsFed + 1
            )
        }
    }

    fun recordBalloonRound(poppedCount: Int, earnedPoints: Int = 15, earnedStars: Int = 1): StickerItem? {
        return updateWithReward { current ->
            current.copy(
                stars = current.stars + earnedStars,
                score = current.score + earnedPoints,
                balloonsPopped = current.balloonsPopped + poppedCount
            )
        }
    }

    fun recordBonusSuccess(earnedPoints: Int = 10, earnedStars: Int = 1): StickerItem? {
        return updateWithReward { current ->
            current.copy(
                stars = current.stars + earnedStars,
                score = current.score + earnedPoints,
                bonusCompleted = current.bonusCompleted + 1
            )
        }
    }

    private fun updateWithReward(transform: (PlayerProgress) -> PlayerProgress): StickerItem? {
        var newlyUnlocked: StickerItem? = null
        _progress.update { current ->
            val updatedBase = transform(current)
            val newIds = AllStickers.filter { updatedBase.stars >= it.requiredStars }.map { it.id }.toSet()
            val added = newIds - current.unlockedStickerIds
            if (added.isNotEmpty()) {
                newlyUnlocked = AllStickers.firstOrNull { it.id == added.first() }
            }
            val finalState = updatedBase.copy(unlockedStickerIds = newIds)
            save(finalState)
            finalState
        }
        return newlyUnlocked
    }

    fun setAgeLevel(level: AgeLevel) {
        _progress.update { current ->
            val updated = current.copy(ageLevel = level)
            save(updated)
            updated
        }
    }

    fun setDailyLimit(minutes: Int) {
        _progress.update { current ->
            val updated = current.copy(dailyLimitMinutes = minutes)
            save(updated)
            updated
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        _progress.update { current ->
            val updated = current.copy(soundEnabled = enabled)
            save(updated)
            updated
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        _progress.update { current ->
            val updated = current.copy(voiceEnabled = enabled)
            save(updated)
            updated
        }
    }

    fun resetAll() {
        val reset = PlayerProgress(
            ageLevel = _progress.value.ageLevel,
            dailyLimitMinutes = _progress.value.dailyLimitMinutes,
            dailyUsedMinutes = _progress.value.dailyUsedMinutes,
            dailyUsedSeconds = _progress.value.dailyUsedSeconds,
            soundEnabled = _progress.value.soundEnabled,
            voiceEnabled = _progress.value.voiceEnabled
        )
        _progress.value = reset
        prefs.edit().remove(KEY_LEARNING_ATTEMPTS).apply()
        _learningPlan.value = OfflineLearningEngine.analyze(emptyList())
        save(reset)
    }

    companion object {
        private const val DEFAULT_PROFILE_ID = "default"
        private const val MAX_PROFILES = 5
        private const val KEY_PROFILES = "child_profiles"
        private const val KEY_SELECTED_PROFILE = "selected_child_profile"
        private const val KEY_STARS = "stars"
        private const val KEY_SCORE = "score"
        private const val KEY_SHAPES = "shapes_completed"
        private const val KEY_ANIMALS = "animals_fed"
        private const val KEY_BALLOONS = "balloons_popped"
        private const val KEY_BONUS = "bonus_completed"
        private const val KEY_AGE_LEVEL = "age_level"
        private const val KEY_DAILY_LIMIT = "daily_limit_minutes"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VOICE = "voice_enabled"
        private const val KEY_LEARNING_ATTEMPTS = "learning_attempts"
        private const val KEY_USAGE_DAY = "daily_usage_day"
        private const val KEY_USAGE_SECONDS = "daily_usage_seconds"
        private const val MAX_STORED_ATTEMPTS = 500
    }
}
