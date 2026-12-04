package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schema
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CurriculumRepository
import com.example.model.MainTab
import com.example.ui.components.CompactAudioControlBar
import com.example.ui.components.CompactTopHud
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.ProfileEditorDialog
import com.example.ui.components.SoundSettingsBottomSheet
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonSessionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeAndExamsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SummariesScreen
import com.example.ui.screens.TextbookScreen
import com.example.ui.screens.YouTubeScreen
import com.example.ui.theme.ArabosTheme
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAmber
import com.example.viewmodel.AppEntryStage
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            ArabosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ArabosAppRoot()
                }
            }
        }
    }
}

@Composable
private fun ArabosAppRoot(viewModel: MainViewModel = viewModel()) {
    val entryStage by viewModel.entryStage.collectAsStateWithLifecycle()
    val splashProgress by viewModel.splashProgress.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val audioSettings by viewModel.audioSettings.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeLessonId by viewModel.activeLessonId.collectAsStateWithLifecycle()
    val showSoundSettings by viewModel.showSoundSettings.collectAsStateWithLifecycle()
    val showProfileEditor by viewModel.showProfileEditor.collectAsStateWithLifecycle()
    val celebrationMessage by viewModel.celebrationMessage.collectAsStateWithLifecycle()

    when (entryStage) {
        AppEntryStage.SPLASH -> {
            SplashScreen(progress = splashProgress)
        }

        AppEntryStage.ONBOARDING -> {
            OnboardingScreen(
                onStartLearning = { name, character, asGuest ->
                    viewModel.completeOnboarding(name, character, asGuest)
                }
            )
        }

        AppEntryStage.MAIN -> {
            val activeLesson = activeLessonId?.let { CurriculumRepository.findLessonById(it) }

            if (activeLesson != null) {
                LessonSessionScreen(
                    lesson = activeLesson,
                    audioState = audioState,
                    onSpeak = viewModel::speakText,
                    onToggleAudio = viewModel::toggleAudioPlayPause,
                    onStopAudio = viewModel::stopAudio,
                    onCycleSpeed = viewModel::cycleSpeechSpeed,
                    onLessonFinished = { xp, stars ->
                        viewModel.completeLesson(activeLesson.id, xp, stars)
                    },
                    onExit = viewModel::closeLesson
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            CompactTopHud(
                                profile = profile,
                                isAudioActive = audioState.isPlaying || audioState.isPaused,
                                onProfileClick = viewModel::openProfileEditor,
                                onSoundSettingsClick = viewModel::openSoundSettings
                            )
                        },
                        bottomBar = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                CompactAudioControlBar(
                                    audioState = audioState,
                                    onTogglePlayPause = viewModel::toggleAudioPlayPause,
                                    onStop = viewModel::stopAudio,
                                    onCycleSpeed = viewModel::cycleSpeechSpeed
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 4.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = selectedTab == tab
                                        val (selectedIcon, unselectedIcon) = when (tab) {
                                            MainTab.PATH -> Icons.Filled.Explore to Icons.Outlined.Explore
                                            MainTab.TEXTBOOK -> Icons.Filled.AutoStories to Icons.Outlined.AutoStories
                                            MainTab.SUMMARIES -> Icons.Filled.Schema to Icons.Outlined.Schema
                                            MainTab.EXAMS -> Icons.Filled.Assignment to Icons.Outlined.Assignment
                                            MainTab.YOUTUBE -> Icons.Filled.PlayCircle to Icons.Outlined.PlayCircle
                                        }
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) selectedIcon else unselectedIcon,
                                                    contentDescription = tab.title
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = EmeraldPrimary,
                                                selectedTextColor = EmeraldPrimary,
                                                indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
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
                            when (selectedTab) {
                                MainTab.PATH -> LearningPathScreen(
                                    profile = profile,
                                    onOpenLesson = viewModel::openLesson,
                                    onClaimChest = viewModel::claimChest,
                                    onSpeakGreeting = viewModel::speakText
                                )

                                MainTab.TEXTBOOK -> TextbookScreen(
                                    onSpeakPage = viewModel::speakText
                                )

                                MainTab.SUMMARIES -> SummariesScreen(
                                    onSpeakSummary = viewModel::speakText
                                )

                                MainTab.EXAMS -> PracticeAndExamsScreen(
                                    profile = profile,
                                    onSpeak = viewModel::speakText,
                                    onRecordExamResult = viewModel::recordExamScore,
                                    onRecordFastIrabScore = viewModel::recordFastIrabScore
                                )

                                MainTab.YOUTUBE -> YouTubeScreen()
                            }
                        }
                    }

                    // Chest Celebration Banner + Confetti Overlay
                    ConfettiCelebrationOverlay(visible = celebrationMessage != null)
                    AnimatedVisibility(
                        visible = celebrationMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 86.dp, start = 20.dp, end = 20.dp)
                    ) {
                        celebrationMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = GoldAmber,
                                shadowElevation = 6.dp
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showSoundSettings) {
                SoundSettingsBottomSheet(
                    audioSettings = audioSettings,
                    audioState = audioState,
                    cachedFilesCount = viewModel.cachedAudioCount(),
                    onDismiss = viewModel::closeSoundSettings,
                    onToggleAiVoices = viewModel::setUseAiVoices,
                    onToggleAutoGreeting = viewModel::setAutoPlayGreeting,
                    onSpeedChange = viewModel::setSpeechSpeed,
                    onTestCharacterVoice = { ch ->
                        viewModel.speakText(ch.samplePhrase, ch, "تَجْرِبَةُ صَوْتِ ${ch.arabicName}")
                    },
                    onClearCache = viewModel::clearAudioCache
                )
            }

            if (showProfileEditor) {
                ProfileEditorDialog(
                    profile = profile,
                    onDismiss = viewModel::closeProfileEditor,
                    onSave = viewModel::updateProfile
                )
            }
        }
    }
}
