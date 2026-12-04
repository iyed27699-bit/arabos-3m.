package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArabosAudioEngine
import com.example.data.UserProgressRepository
import com.example.model.AudioPlayerState
import com.example.model.AudioSettings
import com.example.model.MainTab
import com.example.model.UserProfile
import com.example.model.VoiceCharacter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppEntryStage {
    SPLASH,
    ONBOARDING,
    MAIN
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepo = UserProgressRepository(application.applicationContext)
    val audioEngine = ArabosAudioEngine(application.applicationContext)

    val userProfile: StateFlow<UserProfile> = progressRepo.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserProfile()
        )

    val audioSettings: StateFlow<AudioSettings> = progressRepo.audioSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AudioSettings()
        )

    val audioState: StateFlow<AudioPlayerState> = audioEngine.state

    private val _entryStage = MutableStateFlow(AppEntryStage.SPLASH)
    val entryStage: StateFlow<AppEntryStage> = _entryStage.asStateFlow()

    private val _splashProgress = MutableStateFlow(0f)
    val splashProgress: StateFlow<Float> = _splashProgress.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.PATH)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeLessonId = MutableStateFlow<String?>(null)
    val activeLessonId: StateFlow<String?> = _activeLessonId.asStateFlow()

    private val _showSoundSettings = MutableStateFlow(false)
    val showSoundSettings: StateFlow<Boolean> = _showSoundSettings.asStateFlow()

    private val _showProfileEditor = MutableStateFlow(false)
    val showProfileEditor: StateFlow<Boolean> = _showProfileEditor.asStateFlow()

    private val _celebrationMessage = MutableStateFlow<String?>(null)
    val celebrationMessage: StateFlow<String?> = _celebrationMessage.asStateFlow()

    private var profileLoaded = false

    init {
        viewModelScope.launch {
            progressRepo.audioSettingsFlow.collectLatest { settings ->
                audioEngine.updateSettings(settings)
            }
        }
        viewModelScope.launch {
            progressRepo.userProfileFlow.collectLatest {
                profileLoaded = true
            }
        }
        runFastSplash()
    }

    private fun runFastSplash() {
        viewModelScope.launch {
            val steps = 18
            for (i in 1..steps) {
                _splashProgress.value = i / steps.toFloat()
                delay(55L)
            }
            // Wait briefly if DataStore hasn't emitted yet (usually instant)
            var guard = 0
            while (!profileLoaded && guard < 10) {
                delay(30L)
                guard++
            }
            val current = userProfile.value
            _entryStage.value = if (current.onboardingCompleted) {
                AppEntryStage.MAIN
            } else {
                AppEntryStage.ONBOARDING
            }
        }
    }

    fun completeOnboarding(name: String, character: VoiceCharacter, asGuest: Boolean) {
        viewModelScope.launch {
            progressRepo.saveProfile(
                name = if (asGuest) "زائر عربوس" else name,
                character = character,
                isGuest = asGuest,
                markOnboardingDone = true
            )
            _entryStage.value = AppEntryStage.MAIN
            if (audioSettings.value.autoPlayGreeting) {
                audioEngine.speak(
                    text = "مَرْحَباً بِكَ في عَرَبوس! هَيّا نَنْطَلِقْ لِتَعَلُّمِ اللُّغَةِ العَرَبِيَّةِ بِمُتْعَةٍ وَإِتْقانٍ.",
                    character = VoiceCharacter.ARABOS,
                    title = "تَرْحيبُ عَرَبوس"
                )
            }
        }
    }

    fun updateProfile(name: String, character: VoiceCharacter) {
        viewModelScope.launch {
            progressRepo.updateNameAndCharacter(name, character)
            _showProfileEditor.value = false
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openLesson(lessonId: String) {
        audioEngine.stop()
        _activeLessonId.value = lessonId
    }

    fun closeLesson() {
        audioEngine.stop()
        _activeLessonId.value = null
    }

    fun completeLesson(lessonId: String, xpReward: Int, starReward: Int) {
        viewModelScope.launch {
            progressRepo.recordLessonCompletion(lessonId, xpReward, starReward)
        }
    }

    fun claimChest(chestId: String, xpBonus: Int, starsBonus: Int, chestTitle: String) {
        viewModelScope.launch {
            val claimed = progressRepo.claimRewardChest(chestId, xpBonus, starsBonus)
            if (claimed) {
                _celebrationMessage.value = "فَتَحْتَ $chestTitle! +$xpBonus XP وَ +$starsBonus ⭐"
                audioEngine.speak(
                    text = "أَحْسَنْتَ يا بَطَلُ! لَقَدْ فَتَحْتَ صُنْدوقَ المُكافَأَةِ وَحَصَلْتَ عَلى نِقاطِ خِبْرَةٍ وَنُجومٍ جَديدَةٍ!",
                    character = VoiceCharacter.ARABOS,
                    title = "مُكافَأَةُ عَرَبوس"
                )
                delay(3200L)
                _celebrationMessage.value = null
            }
        }
    }

    fun recordExamScore(examId: String, score: Int, xpBonus: Int, starsBonus: Int) {
        viewModelScope.launch {
            progressRepo.recordExamOrQuizResult(examId, score, xpBonus, starsBonus)
        }
    }

    fun recordFastIrabScore(score: Int) {
        viewModelScope.launch {
            progressRepo.recordFastIrabScore(score)
        }
    }

    fun speakText(text: String, character: VoiceCharacter, title: String) {
        audioEngine.speak(text, character, title)
    }

    fun toggleAudioPlayPause() = audioEngine.togglePlayPause()

    fun stopAudio() = audioEngine.stop()

    fun cycleSpeechSpeed() {
        val speeds = listOf(0.85f, 1.0f, 1.15f, 1.3f)
        val current = audioSettings.value.speechSpeed
        val next = speeds.firstOrNull { it > current + 0.04f } ?: speeds.first()
        setSpeechSpeed(next)
    }

    fun setSpeechSpeed(speed: Float) {
        audioEngine.setSpeed(speed)
        viewModelScope.launch {
            progressRepo.updateAudioSettings(speed = speed)
        }
    }

    fun setUseAiVoices(enabled: Boolean) {
        viewModelScope.launch {
            progressRepo.updateAudioSettings(useAiVoices = enabled)
        }
    }

    fun setAutoPlayGreeting(enabled: Boolean) {
        viewModelScope.launch {
            progressRepo.updateAudioSettings(autoPlayGreeting = enabled)
        }
    }

    fun clearAudioCache(): Int = audioEngine.clearAudioCache()

    fun cachedAudioCount(): Int = audioEngine.cachedFileCount()

    fun openSoundSettings() {
        _showSoundSettings.value = true
    }

    fun closeSoundSettings() {
        _showSoundSettings.value = false
    }

    fun openProfileEditor() {
        _showProfileEditor.value = true
    }

    fun closeProfileEditor() {
        _showProfileEditor.value = false
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
