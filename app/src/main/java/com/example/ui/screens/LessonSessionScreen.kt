package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioPlayerState
import com.example.model.Lesson
import com.example.model.LessonExercise
import com.example.model.VoiceCharacter
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.CompactAudioControlBar
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.ListenActionChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonSessionScreen(
    lesson: Lesson,
    audioState: AudioPlayerState,
    onSpeak: (String, VoiceCharacter, String) -> Unit,
    onToggleAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onCycleSpeed: () -> Unit,
    onLessonFinished: (xpEarned: Int, starsEarned: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)

    // Step 0 = Explanation & Reading; Steps 1..exercises.size = Exercises; exercises.size + 1 = Summary
    var currentStep by remember(lesson.id) { mutableIntStateOf(0) }
    var correctAnswersCount by remember(lesson.id) { mutableIntStateOf(0) }
    var answeredCorrectly by remember(currentStep) { mutableStateOf<Boolean?>(null) }
    var showConfetti by remember(currentStep) { mutableStateOf(false) }
    var hasRecordedCompletion by remember(lesson.id) { mutableStateOf(false) }

    val totalSteps = lesson.exercises.size + 1 // explanation + exercises
    val isSummaryStep = currentStep > lesson.exercises.size
    val progressFraction = if (isSummaryStep) 1f else (currentStep.toFloat() / totalSteps.coerceAtLeast(1))

    val mascotScale by animateFloatAsState(
        targetValue = if (answeredCorrectly == true) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 350f),
        label = "mascot_bounce"
    )

    if (isSummaryStep && !hasRecordedCompletion) {
        LaunchedEffect(lesson.id) {
            hasRecordedCompletion = true
            onLessonFinished(lesson.xpReward, lesson.starReward)
            onSpeak(
                "أَحْسَنْتَ يا بَطَلُ! لَقَدْ أَتْمَمْتَ دَرْسَ ${lesson.title} بِنَجاحٍ وَكَسَبْتَ نِقاطَ خِبْرَةٍ وَنُجوماً جَديدَةً!",
                VoiceCharacter.ARABOS,
                "احْتِفالُ عَرَبوس"
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Lesson Header + Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "العودة للمسار")
                }
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0.05f, 1f) },
                    color = EmeraldPrimary,
                    trackColor = EmeraldPrimary.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isSummaryStep) "مُكْتَمِلٌ" else "${currentStep}/${lesson.exercises.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary
                )
            }

            // Main Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    currentStep == 0 -> {
                        // Phase 1: Explanation + Reading Passage + Listen Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CharacterAvatar(character = lesson.narrator, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${lesson.category.label} • ${lesson.pageRef}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = lesson.narrator.accentColor
                                )
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        // Listen to Full Explanation Button
                        val fullExplanationSpeech = buildString {
                            append(lesson.title).append(". ")
                            lesson.readingPassage?.let { append(it).append(" ") }
                            lesson.explanationCards.forEach { card ->
                                append(card.heading).append(". ").append(card.body).append(" ")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ListenActionChip(
                                label = "اسْتَمِعْ لِلشَّرْحِ بِصَوْتِ ${lesson.narrator.arabicName}",
                                character = lesson.narrator,
                                onClick = { onSpeak(fullExplanationSpeech, lesson.narrator, lesson.title) },
                                modifier = Modifier.testTag("lesson_listen_explanation")
                            )
                        }

                        // Reading Passage (if any) rendered in clear Amiri font with Tashkeel
                        if (!lesson.readingPassage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ParchmentPaper,
                                border = BorderStroke(1.dp, ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lesson.readingPassageTitle ?: "النَّصُّ",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EmeraldPrimary
                                        )
                                        ListenActionChip(
                                            label = "قِراءَةُ النَّصِّ",
                                            character = VoiceCharacter.SARA,
                                            onClick = {
                                                onSpeak(
                                                    lesson.readingPassage,
                                                    VoiceCharacter.SARA,
                                                    lesson.readingPassageTitle ?: lesson.title
                                                )
                                            }
                                        )
                                    }
                                    Text(
                                        text = lesson.readingPassage,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 32.sp,
                                            color = Color(0xFF1F2937)
                                        )
                                    )
                                }
                            }
                        }

                        // Explanation Cards
                        lesson.explanationCards.forEach { card ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = card.heading,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldPrimary
                                    )
                                    Text(
                                        text = card.body,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 17.sp,
                                            lineHeight = 29.sp
                                        )
                                    )
                                    card.highlightFormula?.let { formula ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = IndigoAccent.copy(alpha = 0.1f),
                                            border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.25f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = formula,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IndigoAccent,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    !isSummaryStep -> {
                        val exercise = lesson.exercises[currentStep - 1]

                        // Exercise Character Header + Listen Prompt
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CharacterAvatar(
                                character = exercise.character,
                                size = 48.dp,
                                modifier = Modifier.scale(mascotScale)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exerciseTypeArabicLabel(exercise),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = exercise.character.accentColor
                                )
                                Text(
                                    text = exercise.prompt,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            ListenActionChip(
                                label = "اسْتَمِعْ",
                                character = exercise.character,
                                onClick = {
                                    val spokenPrompt = when (exercise) {
                                        is LessonExercise.MidLessonPractice ->
                                            "${exercise.targetSentence}. ${exercise.questionText}"
                                        is LessonExercise.FillBlankShadda ->
                                            "${exercise.prompt}. ${exercise.sentenceWithBlank.replace("______", "فراغ")}"
                                        else -> exercise.prompt
                                    }
                                    onSpeak(spokenPrompt, exercise.character, "سُؤالُ التَّمْرينِ")
                                }
                            )
                        }

                        // Exercise Interactive Body
                        when (exercise) {
                            is LessonExercise.MultipleChoice -> {
                                MultipleChoiceExerciseView(
                                    exercise = exercise,
                                    answeredCorrectly = answeredCorrectly,
                                    onSelect = { isCorrect ->
                                        if (answeredCorrectly == null) {
                                            answeredCorrectly = isCorrect
                                            if (isCorrect) {
                                                correctAnswersCount++
                                                showConfetti = true
                                            }
                                        }
                                    }
                                )
                            }

                            is LessonExercise.FillBlankShadda -> {
                                FillBlankShaddaExerciseView(
                                    exercise = exercise,
                                    answeredCorrectly = answeredCorrectly,
                                    onSelect = { isCorrect ->
                                        if (answeredCorrectly == null) {
                                            answeredCorrectly = isCorrect
                                            if (isCorrect) {
                                                correctAnswersCount++
                                                showConfetti = true
                                            }
                                        }
                                    }
                                )
                            }

                            is LessonExercise.MidLessonPractice -> {
                                MidLessonPracticeView(
                                    exercise = exercise,
                                    answeredCorrectly = answeredCorrectly,
                                    onSelect = { isCorrect ->
                                        if (answeredCorrectly == null) {
                                            answeredCorrectly = isCorrect
                                            if (isCorrect) {
                                                correctAnswersCount++
                                                showConfetti = true
                                            }
                                        }
                                    }
                                )
                            }

                            is LessonExercise.WordOrder -> {
                                WordOrderExerciseView(
                                    exercise = exercise,
                                    answeredCorrectly = answeredCorrectly,
                                    onEvaluate = { isCorrect ->
                                        if (answeredCorrectly == null) {
                                            answeredCorrectly = isCorrect
                                            if (isCorrect) {
                                                correctAnswersCount++
                                                showConfetti = true
                                            }
                                        }
                                    }
                                )
                            }

                            is LessonExercise.MatchPairs -> {
                                MatchPairsExerciseView(
                                    exercise = exercise,
                                    onCompletedAll = {
                                        if (answeredCorrectly == null) {
                                            answeredCorrectly = true
                                            correctAnswersCount++
                                            showConfetti = true
                                        }
                                    }
                                )
                            }
                        }

                        // Instant Explanation & Feedback Banner
                        AnimatedVisibility(visible = answeredCorrectly != null) {
                            val isCorrect = answeredCorrectly == true
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCorrect) SuccessSoft else ErrorSoft,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCorrect) SuccessGreen.copy(alpha = 0.4f) else ErrorRed.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isCorrect) "أَحْسَنْتَ! إِجابَةٌ صَحيحَةٌ (+10 XP)" else "حاوِلْ فَهْمَ القاعِدَةِ:",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isCorrect) SuccessGreen else ErrorRed
                                        )
                                        ListenActionChip(
                                            label = "اسْمَعِ التَّعْليلَ",
                                            character = VoiceCharacter.ZAID,
                                            onClick = { onSpeak(exercise.explanation, VoiceCharacter.ZAID, "التَّعْليلُ") }
                                        )
                                    }
                                    Text(
                                        text = exercise.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF1F2937)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // Celebration Summary Screen
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CharacterAvatar(character = VoiceCharacter.ARABOS, size = 104.dp)
                            Text(
                                text = "عَمَلٌ رائِعٌ! أَتْمَمْتَ الدَّرْسَ",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EmeraldPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                RewardSummaryChip(
                                    icon = { Icon(Icons.Default.Bolt, contentDescription = null, tint = IndigoAccent) },
                                    label = "+${lesson.xpReward} XP",
                                    color = IndigoAccent
                                )
                                RewardSummaryChip(
                                    icon = { Icon(Icons.Default.Star, contentDescription = null, tint = GoldAmber) },
                                    label = "+${lesson.starReward} نُجومٍ",
                                    color = GoldAmber
                                )
                                RewardSummaryChip(
                                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen) },
                                    label = "$correctAnswersCount/${lesson.exercises.size}",
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }

            CompactAudioControlBar(
                audioState = audioState,
                onTogglePlayPause = onToggleAudio,
                onStop = onStopAudio,
                onCycleSpeed = onCycleSpeed
            )

            // Bottom Action Bar
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    when {
                        currentStep == 0 -> {
                            Button(
                                onClick = {
                                    onStopAudio()
                                    currentStep = 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_start_exercises_button")
                            ) {
                                Text("ابْدَأِ التَّمارينَ التَّفاعُلِيَّةَ (${lesson.exercises.size})", color = Color.White)
                            }
                        }

                        isSummaryStep -> {
                            Button(
                                onClick = onExit,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_finish_button")
                            ) {
                                Text("العَوْدَةُ إِلى مَسارِ التَّعَلُّمِ", color = Color.White)
                            }
                        }

                        else -> {
                            Button(
                                onClick = {
                                    onStopAudio()
                                    showConfetti = false
                                    currentStep++
                                },
                                enabled = answeredCorrectly != null,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_next_step_button")
                            ) {
                                Text(
                                    text = if (currentStep == lesson.exercises.size) "إِنْهاءُ الدَّرْسِ وَاسْتِلامُ المُكافَأَةِ" else "التَّمْرينُ التّالي",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiCelebrationOverlay(visible = showConfetti || isSummaryStep)
    }
}

@Composable
private fun MultipleChoiceExerciseView(
    exercise: LessonExercise.MultipleChoice,
    answeredCorrectly: Boolean?,
    onSelect: (Boolean) -> Unit
) {
    var chosenIndex by remember(exercise.id) { mutableIntStateOf(-1) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        exercise.options.forEachIndexed { idx, option ->
            val isSelected = chosenIndex == idx
            val isCorrectOption = idx == exercise.correctIndex
            val bg = when {
                answeredCorrectly == null -> MaterialTheme.colorScheme.surface
                isCorrectOption -> SuccessSoft
                isSelected && !isCorrectOption -> ErrorSoft
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                answeredCorrectly == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                isCorrectOption -> SuccessGreen
                isSelected && !isCorrectOption -> ErrorRed
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(if (isSelected || (answeredCorrectly != null && isCorrectOption)) 2.dp else 1.dp, border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = answeredCorrectly == null) {
                        chosenIndex = idx
                        onSelect(isCorrectOption)
                    }
                    .testTag("mc_option_$idx")
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillBlankShaddaExerciseView(
    exercise: LessonExercise.FillBlankShadda,
    answeredCorrectly: Boolean?,
    onSelect: (Boolean) -> Unit
) {
    var chosenWord by remember(exercise.id) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ParchmentPaper,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val displayedSentence = if (chosenWord != null) {
                    exercise.sentenceWithBlank.replace("______", "【 $chosenWord 】")
                } else {
                    exercise.sentenceWithBlank
                }
                Text(
                    text = displayedSentence,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp,
                        color = Color(0xFF1F2937)
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = GoldAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = exercise.shaddaHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF92400E)
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            exercise.choices.forEach { choice ->
                val isSelected = chosenWord == choice
                val isRight = choice == exercise.correctChoice
                val bg = when {
                    answeredCorrectly == null -> MaterialTheme.colorScheme.surface
                    isRight -> SuccessSoft
                    isSelected -> ErrorSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(
                        width = if (isSelected || (answeredCorrectly != null && isRight)) 2.dp else 1.dp,
                        color = when {
                            answeredCorrectly == null -> EmeraldPrimary.copy(alpha = 0.5f)
                            isRight -> SuccessGreen
                            isSelected -> ErrorRed
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = answeredCorrectly == null) {
                            chosenWord = choice
                            onSelect(isRight)
                        }
                ) {
                    Text(
                        text = choice,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MidLessonPracticeView(
    exercise: LessonExercise.MidLessonPractice,
    answeredCorrectly: Boolean?,
    onSelect: (Boolean) -> Unit
) {
    var chosenIndex by remember(exercise.id) { mutableIntStateOf(-1) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = IndigoAccent.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = exercise.targetSentence,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 34.sp
                    ),
                    color = IndigoAccent
                )
                Text(
                    text = exercise.questionText,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        exercise.options.forEachIndexed { idx, opt ->
            val isSelected = chosenIndex == idx
            val isCorrect = idx == exercise.correctIndex
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = when {
                    answeredCorrectly == null -> MaterialTheme.colorScheme.surface
                    isCorrect -> SuccessSoft
                    isSelected -> ErrorSoft
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected || (answeredCorrectly != null && isCorrect)) 2.dp else 1.dp,
                    color = when {
                        answeredCorrectly == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        isCorrect -> SuccessGreen
                        isSelected -> ErrorRed
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = answeredCorrectly == null) {
                        chosenIndex = idx
                        onSelect(isCorrect)
                    }
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordOrderExerciseView(
    exercise: LessonExercise.WordOrder,
    answeredCorrectly: Boolean?,
    onEvaluate: (Boolean) -> Unit
) {
    val shuffledWords = remember(exercise.id) { exercise.correctOrder.shuffled() }
    val selectedIndices = remember(exercise.id) { mutableStateListOf<Int>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Constructed sentence box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectedIndices.isEmpty()) {
                    Text(
                        text = "اضْغَطْ عَلى الكَلِماتِ أَدْناهُ بِالتَّرْتيبِ الصَّحيحِ...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedIndices.forEachIndexed { pos, wordIdx ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = answeredCorrectly == null) {
                                        selectedIndices.removeAt(pos)
                                    }
                            ) {
                                Text(
                                    text = shuffledWords[wordIdx],
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontSize = 17.sp),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Word bank
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shuffledWords.forEachIndexed { idx, word ->
                val used = idx in selectedIndices
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (used) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        else EmeraldPrimary.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !used && answeredCorrectly == null) {
                            selectedIndices.add(idx)
                        }
                ) {
                    Text(
                        text = word,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontSize = 17.sp),
                        color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (answeredCorrectly == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val userOrder = selectedIndices.map { shuffledWords[it] }
                        onEvaluate(userOrder == exercise.correctOrder)
                    },
                    enabled = selectedIndices.size == exercise.correctOrder.size,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تَحَقَّقْ مِنَ التَّرْتيبِ", color = Color.White)
                }
                OutlinedButton(
                    onClick = { selectedIndices.clear() },
                    enabled = selectedIndices.isNotEmpty()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "إعادة", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun MatchPairsExerciseView(
    exercise: LessonExercise.MatchPairs,
    onCompletedAll: () -> Unit
) {
    val leftItems = remember(exercise.id) { exercise.pairs.map { it.first } }
    val rightItems = remember(exercise.id) { exercise.pairs.map { it.second }.shuffled() }
    val matchedLeft = remember(exercise.id) { mutableStateMapOf<String, String>() }
    var selectedLeft by remember(exercise.id) { mutableStateOf<String?>(null) }
    var wrongFlash by remember(exercise.id) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "اخْتَرْ عُنْصُراً مِنَ العَمودِ الأَيْمَنِ ثُمَّ ما يُناسِبُهُ مِنَ العَمودِ الأَيْسَرِ:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Right column (start in RTL)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leftItems.forEach { left ->
                    val isMatched = matchedLeft.containsKey(left)
                    val isSelected = selectedLeft == left
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isMatched -> SuccessSoft
                            isSelected -> EmeraldPrimary.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected || isMatched) 2.dp else 1.dp,
                            color = when {
                                isMatched -> SuccessGreen
                                isSelected -> EmeraldPrimary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isMatched) {
                                selectedLeft = left
                                wrongFlash = null
                            }
                    ) {
                        Text(
                            text = left,
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontSize = 16.sp),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Left column (end in RTL)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rightItems.forEach { right ->
                    val isMatched = matchedLeft.values.contains(right)
                    val isWrong = wrongFlash == right
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isMatched -> SuccessSoft
                            isWrong -> ErrorSoft
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isMatched || isWrong) 2.dp else 1.dp,
                            color = when {
                                isMatched -> SuccessGreen
                                isWrong -> ErrorRed
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isMatched && selectedLeft != null) {
                                val currentLeft = selectedLeft ?: return@clickable
                                val expectedRight = exercise.pairs.firstOrNull { it.first == currentLeft }?.second
                                if (expectedRight == right) {
                                    matchedLeft[currentLeft] = right
                                    selectedLeft = null
                                    wrongFlash = null
                                    if (matchedLeft.size == exercise.pairs.size) {
                                        onCompletedAll()
                                    }
                                } else {
                                    wrongFlash = right
                                }
                            }
                    ) {
                        Text(
                            text = right,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardSummaryChip(
    icon: @Composable () -> Unit,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(Modifier.width(5.dp))
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

private fun exerciseTypeArabicLabel(exercise: LessonExercise): String = when (exercise) {
    is LessonExercise.MultipleChoice -> "اخْتِيارٌ مِنْ مُتَعَدِّدٍ"
    is LessonExercise.FillBlankShadda -> "إِكْمالُ الفَراغِ وَضَبْطُ الشَّدَّةِ"
    is LessonExercise.WordOrder -> "تَرْتيبُ الكَلِماتِ"
    is LessonExercise.MatchPairs -> "وَصْلُ الأَزْواجِ"
    is LessonExercise.MidLessonPractice -> "تَمْرينٌ تَطْبيقِيٌّ مُباشِرٌ"
}
