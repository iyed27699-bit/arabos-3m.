package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioSettings
import com.example.model.UserProfile
import com.example.model.VoiceCharacter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arabosDataStore by preferencesDataStore(name = "arabos_3m_local_prefs")

class UserProgressRepository(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("student_name")
        val CHARACTER = stringPreferencesKey("selected_character")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val XP = intPreferencesKey("xp_points")
        val STARS = intPreferencesKey("stars_count")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STUDY_DAY = longPreferencesKey("last_study_epoch_day")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val CLAIMED_CHESTS = stringSetPreferencesKey("claimed_chests")
        val EXAM_SCORES = stringSetPreferencesKey("exam_scores_encoded")
        val FAST_IRAB_BEST = intPreferencesKey("fast_irab_best")

        val USE_AI_VOICES = booleanPreferencesKey("use_ai_voices_online")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val AUTO_PLAY_GREETING = booleanPreferencesKey("auto_play_greeting")
    }

    val userProfileFlow: Flow<UserProfile> = context.arabosDataStore.data.map { prefs ->
        val rawScores = prefs[Keys.EXAM_SCORES].orEmpty()
        val parsedScores = buildMap {
            rawScores.forEach { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    parts[1].toIntOrNull()?.let { score -> put(parts[0], score) }
                }
            }
        }
        UserProfile(
            name = prefs[Keys.NAME] ?: "تلميذ عربوس",
            selectedCharacter = VoiceCharacter.fromId(prefs[Keys.CHARACTER] ?: VoiceCharacter.ARABOS.id),
            isGuest = prefs[Keys.IS_GUEST] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            xp = prefs[Keys.XP] ?: 50,
            stars = prefs[Keys.STARS] ?: 3,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastStudyEpochDay = prefs[Keys.LAST_STUDY_DAY] ?: 0L,
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
            claimedChestIds = prefs[Keys.CLAIMED_CHESTS].orEmpty(),
            examScores = parsedScores,
            fastIrabBestScore = prefs[Keys.FAST_IRAB_BEST] ?: 0
        )
    }

    val audioSettingsFlow: Flow<AudioSettings> = context.arabosDataStore.data.map { prefs ->
        AudioSettings(
            useAiVoicesWhenOnline = prefs[Keys.USE_AI_VOICES] ?: true,
            speechSpeed = prefs[Keys.SPEECH_SPEED] ?: 1.0f,
            autoPlayGreeting = prefs[Keys.AUTO_PLAY_GREETING] ?: true
        )
    }

    suspend fun saveProfile(
        name: String,
        character: VoiceCharacter,
        isGuest: Boolean,
        markOnboardingDone: Boolean = true
    ) {
        val today = currentEpochDay()
        context.arabosDataStore.edit { prefs ->
            prefs[Keys.NAME] = name.trim().ifEmpty { "زائر عربوس" }
            prefs[Keys.CHARACTER] = character.id
            prefs[Keys.IS_GUEST] = isGuest
            if (markOnboardingDone) {
                prefs[Keys.ONBOARDING_DONE] = true
            }
            if ((prefs[Keys.LAST_STUDY_DAY] ?: 0L) == 0L) {
                prefs[Keys.LAST_STUDY_DAY] = today
                prefs[Keys.STREAK_DAYS] = 1
            }
        }
    }

    suspend fun updateNameAndCharacter(name: String, character: VoiceCharacter) {
        context.arabosDataStore.edit { prefs ->
            prefs[Keys.NAME] = name.trim().ifEmpty { "تلميذ عربوس" }
            prefs[Keys.CHARACTER] = character.id
            prefs[Keys.IS_GUEST] = false
        }
    }

    suspend fun recordLessonCompletion(lessonId: String, xpEarned: Int, starsEarned: Int) {
        val today = currentEpochDay()
        context.arabosDataStore.edit { prefs ->
            val completed = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
            val isFirstCompletion = completed.add(lessonId)
            prefs[Keys.COMPLETED_LESSONS] = completed

            val currentXp = prefs[Keys.XP] ?: 50
            val currentStars = prefs[Keys.STARS] ?: 3
            prefs[Keys.XP] = currentXp + if (isFirstCompletion) xpEarned else (xpEarned / 2).coerceAtLeast(10)
            prefs[Keys.STARS] = currentStars + if (isFirstCompletion) starsEarned else 1

            updateStreakLocked(prefs, today)
        }
    }

    suspend fun claimRewardChest(chestId: String, xpBonus: Int, starsBonus: Int): Boolean {
        var claimedNow = false
        val today = currentEpochDay()
        context.arabosDataStore.edit { prefs ->
            val chests = prefs[Keys.CLAIMED_CHESTS].orEmpty().toMutableSet()
            if (chests.add(chestId)) {
                claimedNow = true
                prefs[Keys.CLAIMED_CHESTS] = chests
                prefs[Keys.XP] = (prefs[Keys.XP] ?: 50) + xpBonus
                prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 3) + starsBonus
                updateStreakLocked(prefs, today)
            }
        }
        return claimedNow
    }

    suspend fun recordExamOrQuizResult(examId: String, score: Int, xpBonus: Int, starsBonus: Int) {
        val today = currentEpochDay()
        context.arabosDataStore.edit { prefs ->
            val existing = prefs[Keys.EXAM_SCORES].orEmpty()
                .filterNot { it.startsWith("$examId:") }
                .toMutableSet()
            existing.add("$examId:$score")
            prefs[Keys.EXAM_SCORES] = existing
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 50) + xpBonus
            prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 3) + starsBonus
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun recordFastIrabScore(score: Int) {
        val today = currentEpochDay()
        context.arabosDataStore.edit { prefs ->
            val prevBest = prefs[Keys.FAST_IRAB_BEST] ?: 0
            if (score > prevBest) {
                prefs[Keys.FAST_IRAB_BEST] = score
            }
            prefs[Keys.XP] = (prefs[Keys.XP] ?: 50) + (score * 5).coerceAtLeast(10)
            if (score >= 5) {
                prefs[Keys.STARS] = (prefs[Keys.STARS] ?: 3) + 2
            }
            updateStreakLocked(prefs, today)
        }
    }

    suspend fun updateAudioSettings(
        useAiVoices: Boolean? = null,
        speed: Float? = null,
        autoPlayGreeting: Boolean? = null
    ) {
        context.arabosDataStore.edit { prefs ->
            if (useAiVoices != null) prefs[Keys.USE_AI_VOICES] = useAiVoices
            if (speed != null) prefs[Keys.SPEECH_SPEED] = speed.coerceIn(0.75f, 1.4f)
            if (autoPlayGreeting != null) prefs[Keys.AUTO_PLAY_GREETING] = autoPlayGreeting
        }
    }

    private fun updateStreakLocked(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        today: Long
    ) {
        val lastDay = prefs[Keys.LAST_STUDY_DAY] ?: 0L
        val currentStreak = prefs[Keys.STREAK_DAYS] ?: 1
        when {
            lastDay == 0L -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_STUDY_DAY] = today
            }
            today == lastDay -> Unit
            today == lastDay + 1L -> {
                prefs[Keys.STREAK_DAYS] = currentStreak + 1
                prefs[Keys.LAST_STUDY_DAY] = today
            }
            today > lastDay + 1L -> {
                prefs[Keys.STREAK_DAYS] = 1
                prefs[Keys.LAST_STUDY_DAY] = today
            }
        }
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
}
