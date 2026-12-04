package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.LearningUnit
import com.example.model.Lesson
import com.example.model.UserProfile
import com.example.model.VoiceCharacter
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ListenActionChip
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.SuccessGreen

@Composable
fun LearningPathScreen(
    profile: UserProfile,
    onOpenLesson: (String) -> Unit,
    onClaimChest: (chestId: String, xp: Int, stars: Int, title: String) -> Unit,
    onSpeakGreeting: (String, VoiceCharacter, String) -> Unit
) {
    val units = CurriculumRepository.learningUnits
    val totalLessons = units.sumOf { it.lessons.size }
    val completedCount = profile.completedLessonIds.size.coerceAtMost(totalLessons)
    var unit1Expanded by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact Arabos Mascot Welcome & Progress Banner
        item(key = "path_banner") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CharacterAvatar(character = VoiceCharacter.ARABOS, size = 50.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مَرْحَباً يا ${profile.name}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "أَكْمَلْتَ $completedCount مِنْ $totalLessons دَرْساً — طاقَتُكَ لا مَحْدودَةٌ ∞",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ListenActionChip(
                            label = "تَرْحيبٌ",
                            character = VoiceCharacter.ARABOS,
                            onClick = {
                                onSpeakGreeting(
                                    "مَرْحَباً بِكَ يا ${profile.name} في عَرَبوس! هَيّا نُواصِلْ تَعَلُّمَ دُروسِ السَّنَةِ الثّالِثَةِ مُتَوَسِّطٍ!",
                                    VoiceCharacter.ARABOS,
                                    "تَرْحيبُ عَرَبوس"
                                )
                            },
                            modifier = Modifier.testTag("arabos_greeting_listen_chip")
                        )
                    }
                    LinearProgressIndicator(
                        progress = { if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons },
                        color = EmeraldPrimary,
                        trackColor = EmeraldPrimary.copy(alpha = 0.14f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // Render Learning Units (Unit 2, Unit 3 prominently, Unit 1 collapsible review)
        units.forEach { unit ->
            item(key = "unit_card_${unit.id}") {
                val unitColor = when (unit.unitNumber) {
                    2 -> EmeraldPrimary
                    3 -> IndigoAccent
                    else -> CoralRose
                }
                val unitCompleted = unit.lessons.count { it.id in profile.completedLessonIds }
                val isExpanded = if (unit.isCollapsibleReview) unit1Expanded else true

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Unit Header Banner (Compact & Vibrant)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(unitColor, unitColor.copy(alpha = 0.82f))
                                )
                            )
                            .then(
                                if (unit.isCollapsibleReview) {
                                    Modifier
                                        .clickable { unit1Expanded = !unit1Expanded }
                                        .testTag("toggle_unit1_review")
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = unit.badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = unit.pageRange,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = unit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = unit.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$unitCompleted/${unit.lessons.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                if (unit.isCollapsibleReview) {
                                    Icon(
                                        imageVector = if (unit1Expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (unit1Expanded) "طيّ القسم" else "توسيع المراجعة",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Winding Duolingo-Style Lesson Path Nodes + Reward Chest
                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            unit.lessons.forEachIndexed { index, lesson ->
                                val isDone = lesson.id in profile.completedLessonIds
                                val isNextUp = !isDone && unit.lessons.take(index).all { it.id in profile.completedLessonIds }
                                // Subtle winding horizontal offset for engaging path feel without crowding
                                val offsetX = when (index % 4) {
                                    0 -> 0.dp
                                    1 -> (-10).dp
                                    2 -> 0.dp
                                    else -> 10.dp
                                }
                                LessonPathNodeCard(
                                    lesson = lesson,
                                    index = index + 1,
                                    unitColor = unitColor,
                                    isCompleted = isDone,
                                    isHighlighted = isNextUp,
                                    modifier = Modifier.offset(x = offsetX),
                                    onClick = { onOpenLesson(lesson.id) }
                                )
                            }

                            // Unit Reward Chest Card
                            RewardChestCard(
                                unit = unit,
                                isUnlocked = unitCompleted >= 1,
                                isClaimed = unit.chestId in profile.claimedChestIds,
                                onClaim = {
                                    onClaimChest(unit.chestId, unit.chestXp, unit.chestStars, unit.chestTitle)
                                }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LessonPathNodeCard(
    lesson: Lesson,
    index: Int,
    unitColor: Color,
    isCompleted: Boolean,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = when {
                isCompleted -> SuccessGreen.copy(alpha = 0.55f)
                isHighlighted -> unitColor
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
        ),
        tonalElevation = if (isHighlighted) 3.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("lesson_node_${lesson.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Duolingo-style Lesson Node Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> SuccessGreen
                            isHighlighted -> unitColor
                            else -> unitColor.copy(alpha = 0.14f)
                        }
                    )
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "درس مكتمل",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isHighlighted) Icons.Default.PlayArrow else Icons.Default.School,
                        contentDescription = "ابدأ الدرس",
                        tint = if (isHighlighted) Color.White else unitColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = unitColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${lesson.category.label} • ${lesson.pageRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = unitColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "#$index",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${lesson.exercises.size} تمارين تفاعلية • +${lesson.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(6.dp))

            CharacterAvatar(
                character = lesson.narrator,
                size = 34.dp,
                showBorder = false
            )
        }
    }
}

@Composable
private fun RewardChestCard(
    unit: LearningUnit,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = when {
            isClaimed -> SuccessGreen.copy(alpha = 0.08f)
            isUnlocked -> GoldBright.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isClaimed -> SuccessGreen.copy(alpha = 0.4f)
                isUnlocked -> GoldAmber
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clickable(enabled = isUnlocked && !isClaimed, onClick = onClaim)
            .testTag("reward_chest_${unit.chestId}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isClaimed) SuccessGreen else GoldAmber)
            ) {
                Icon(
                    imageVector = if (isClaimed) Icons.Default.Star else Icons.Default.CardGiftcard,
                    contentDescription = "صندوق المكافأة",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = unit.chestTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when {
                        isClaimed -> "تَمَّ اسْتِلامُ المُكافَأَةِ (+${unit.chestXp} XP و +${unit.chestStars} ⭐)"
                        isUnlocked -> "اضْغَطْ لِفَتْحِ الصُّنْدوقِ وَاسْتِلامِ +${unit.chestXp} XP وَ +${unit.chestStars} ⭐"
                        else -> "أَكْمِلْ دَرْساً واحِداً في هٰذا المَقْطَعِ لِفَتْحِ الصُّنْدوقِ!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isUnlocked && !isClaimed) {
                Surface(
                    color = GoldAmber,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "افْتَحْ",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
