package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioPlaybackSource
import com.example.model.AudioPlayerState
import com.example.model.AudioSettings
import com.example.model.UserProfile
import com.example.model.VoiceCharacter
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.StreakOrange
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CharacterAvatar(
    character: VoiceCharacter,
    size: Dp = 44.dp,
    showBorder: Boolean = true,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = character.avatarRes),
        contentDescription = character.arabicName,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (showBorder) {
                    Modifier.border(2.dp, character.accentColor.copy(alpha = 0.7f), CircleShape)
                } else {
                    Modifier
                }
            )
    )
}

@Composable
fun CompactTopHud(
    profile: UserProfile,
    isAudioActive: Boolean,
    onProfileClick: () -> Unit,
    onSoundSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Compact Student Badge (Name + Avatar, tappable to edit)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("hud_profile_button")
            ) {
                CharacterAvatar(
                    character = profile.selectedCharacter,
                    size = 32.dp,
                    showBorder = true
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Compact Gamification Stats Row (Streak, XP, Stars, Unlimited ∞, Sound Settings)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HudStatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "السلسلة اليومية",
                            tint = StreakOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    text = "${profile.streakDays}",
                    bg = StreakOrange.copy(alpha = 0.12f),
                    textColor = StreakOrange
                )
                HudStatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "نقاط الخبرة",
                            tint = IndigoAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    text = "${profile.xp}",
                    bg = IndigoAccent.copy(alpha = 0.11f),
                    textColor = IndigoAccent
                )
                HudStatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "النجوم",
                            tint = GoldAmber,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    text = "${profile.stars}",
                    bg = GoldBright.copy(alpha = 0.16f),
                    textColor = GoldAmber
                )
                HudStatPill(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "طاقة لا محدودة",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    text = "",
                    bg = EmeraldPrimary.copy(alpha = 0.12f),
                    textColor = EmeraldPrimary
                )

                IconButton(
                    onClick = onSoundSettingsClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isAudioActive) EmeraldPrimary.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("hud_sound_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "إعدادات الأصوات",
                        tint = if (isAudioActive) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HudStatPill(
    icon: @Composable () -> Unit,
    text: String,
    bg: Color,
    textColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        icon()
        if (text.isNotEmpty()) {
            Spacer(Modifier.width(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CompactAudioControlBar(
    audioState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onCycleSpeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = audioState.isPlaying || audioState.isPaused || audioState.isLoading
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, audioState.activeCharacter.accentColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CharacterAvatar(
                        character = audioState.activeCharacter,
                        size = 36.dp
                    )
                    if (audioState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            strokeWidth = 2.dp,
                            color = audioState.activeCharacter.accentColor
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.activeTitle.ifBlank { audioState.activeCharacter.arabicName },
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildString {
                        append(audioState.activeCharacter.arabicName)
                        if (audioState.totalChunks > 1) {
                            append(" • ${audioState.currentChunkIndex.coerceAtMost(audioState.totalChunks - 1) + 1}/${audioState.totalChunks}")
                        }
                        if (audioState.source != AudioPlaybackSource.NONE) {
                            append(" • ${audioState.source.arabicBadge}")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Speed pill
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCycleSpeed)
                        .testTag("audio_speed_button")
                ) {
                    Text(
                        text = "${"%.2f".format(audioState.speed).trimEnd('0').trimEnd('.')}x",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                FilledTonalIconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("audio_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل"
                    )
                }

                Spacer(Modifier.width(2.dp))

                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("audio_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "إيقاف القراءة",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ListenActionChip(
    label: String,
    character: VoiceCharacter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = character.accentColor.copy(alpha = 0.13f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, character.accentColor.copy(alpha = 0.3f)),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "استماع بصوت ${character.arabicName}",
                tint = character.accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = character.accentColor
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundSettingsBottomSheet(
    audioSettings: AudioSettings,
    audioState: AudioPlayerState,
    cachedFilesCount: Int,
    onDismiss: () -> Unit,
    onToggleAiVoices: (Boolean) -> Unit,
    onToggleAutoGreeting: (Boolean) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTestCharacterVoice: (VoiceCharacter) -> Unit,
    onClearCache: () -> Int
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var localCacheCount by remember(cachedFilesCount) { mutableIntStateOf(cachedFilesCount) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = EmeraldPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "إِعْداداتُ الأَصْواتِ وَالشَّخْصِيّاتِ",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق")
                }
            }

            // AI Voice Toggle + Offline fallback note
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أَصْواتُ الذَّكاءِ الاصْطِناعِيِّ الواقِعِيَّةُ",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "تَشْغيلٌ واقِعِيٌّ عِنْدَ تَوَفُّرِ الإنْتَرْنِتِ مَعَ تَخْزينٍ مُؤَقَّتٍ وَبَديلٍ مَحَلِّيٍّ فَوْرِيٍّ عِنْدَ الانْقِطاعِ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = audioSettings.useAiVoicesWhenOnline,
                            onCheckedChange = onToggleAiVoices,
                            modifier = Modifier.testTag("switch_ai_voices")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تَرْحيبُ عَرَبوس الصَّوْتِيُّ عِنْدَ البَدْءِ",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = audioSettings.autoPlayGreeting,
                            onCheckedChange = onToggleAutoGreeting
                        )
                    }
                }
            }

            // Speed Slider
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سُرْعَةُ القِراءَةِ الصَّوْتِيَّةِ", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${"%.2f".format(audioSettings.speechSpeed)}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary
                        )
                    }
                    Slider(
                        value = audioSettings.speechSpeed,
                        onValueChange = onSpeedChange,
                        valueRange = 0.75f..1.35f,
                        steps = 5
                    )
                }
            }

            Text(
                text = "اخْتَبِرْ صَوْتَ كُلِّ شَخْصِيَّةٍ:",
                style = MaterialTheme.typography.titleMedium
            )

            VoiceCharacter.entries.forEach { character ->
                val isSpeakingThis = audioState.isPlaying && audioState.activeCharacter == character
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSpeakingThis) character.accentColor.copy(alpha = 0.1f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSpeakingThis) 1.5.dp else 1.dp,
                        color = if (isSpeakingThis) character.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CharacterAvatar(character = character, size = 46.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${character.arabicName} — ${character.roleLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = character.accentColor
                            )
                            Text(
                                text = character.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onTestCharacterVoice(character) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = character.accentColor),
                            modifier = Modifier.testTag("test_voice_${character.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "تجربة صوت ${character.arabicName}",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("جَرِّبْ", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Cache Clear Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "المَقاطِعُ الصَّوْتِيَّةُ المَحْفوظَةُ مُؤَقَّتاً: $localCacheCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        onClearCache()
                        localCacheCount = 0
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("مَسْحُ الذّاكِرَةِ المُؤَقَّتَةِ", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun ProfileEditorDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, VoiceCharacter) -> Unit
) {
    var nameInput by remember(profile.name) { mutableStateOf(profile.name) }
    var selectedChar by remember(profile.selectedCharacter) { mutableStateOf(profile.selectedCharacter) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تَعْديلُ المَلَفِّ الشَّخْصِيِّ", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text("اسْمُ التِّلْميذِ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("اخْتَرْ شَخْصِيَّتَكَ المُفَضَّلَةَ:", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    VoiceCharacter.entries.forEach { ch ->
                        val isSelected = selectedChar == ch
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) ch.accentColor.copy(alpha = 0.16f) else Color.Transparent
                                )
                                .clickable { selectedChar = ch }
                                .padding(6.dp)
                        ) {
                            CharacterAvatar(
                                character = ch,
                                size = 44.dp,
                                showBorder = isSelected
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ch.arabicName.replace("الأستاذ ", ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) ch.accentColor else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nameInput, selectedChar) }) {
                Text("حِفْظُ التَّغْييراتِ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إِلْغاءٌ")
            }
        }
    )
}

@Composable
fun ConfettiCelebrationOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    val colors = remember {
        listOf(EmeraldBright, GoldBright, CoralRose, IndigoAccent, StreakOrange)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val count = 28
        for (i in 0 until count) {
            val seed = (i * 37) % 100
            val xFraction = ((seed * 1.13f) % 100f) / 100f
            val yFraction = ((progress + (i * 0.07f)) % 1f)
            val sway = sin((progress * 6.28f) + i) * 18f
            val cx = (size.width * xFraction) + sway
            val cy = size.height * yFraction
            val radius = (5f + (i % 4) * 2.5f)
            val color = colors[i % colors.size].copy(alpha = (1f - yFraction * 0.6f).coerceIn(0.2f, 0.95f))
            if (i % 2 == 0) {
                drawCircle(color = color, radius = radius, center = Offset(cx, cy))
            } else {
                val dx = cos(progress * 6.28f + i) * radius
                drawLine(
                    color = color,
                    start = Offset(cx - dx, cy - radius),
                    end = Offset(cx + dx, cy + radius),
                    strokeWidth = 5f
                )
            }
        }
    }
}
