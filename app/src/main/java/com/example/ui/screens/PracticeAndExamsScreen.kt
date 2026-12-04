package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SummariesAndExamsRepository
import com.example.model.ExamPaper
import com.example.model.ExamQuestion
import com.example.model.ShortQuiz
import com.example.model.UserProfile
import com.example.model.VoiceCharacter
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.ListenActionChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import kotlinx.coroutines.delay

private enum class ExamSectionMode(val label: String) {
    TERM_EXAMS("الفُروضُ وَالاخْتِباراتُ"),
    SHORT_QUIZZES("اخْتَبِرْ تَعَلُّماتِكَ"),
    FAST_IRAB("تَحَدّي الإعْرابِ")
}

@Composable
fun PracticeAndExamsScreen(
    profile: UserProfile,
    onSpeak: (String, VoiceCharacter, String) -> Unit,
    onRecordExamResult: (examId: String, score: Int, xpBonus: Int, starsBonus: Int) -> Unit,
    onRecordFastIrabScore: (Int) -> Unit
) {
    var mode by remember { mutableStateOf(ExamSectionMode.TERM_EXAMS) }
    var activeExam by remember { mutableStateOf<ExamPaper?>(null) }
    var activeQuiz by remember { mutableStateOf<ShortQuiz?>(null) }
    var fastIrabActive by remember { mutableStateOf(false) }

    when {
        activeExam != null -> {
            BackHandler { activeExam = null }
            InteractiveExamSession(
                exam = activeExam!!,
                onSpeak = onSpeak,
                onFinish = { score ->
                    onRecordExamResult(activeExam!!.id, score, 35, if (score >= 14) 3 else 1)
                },
                onBack = { activeExam = null }
            )
        }

        activeQuiz != null -> {
            BackHandler { activeQuiz = null }
            InteractiveShortQuizSession(
                quiz = activeQuiz!!,
                onSpeak = onSpeak,
                onFinish = { score ->
                    onRecordExamResult(activeQuiz!!.id, score, 25, if (score >= 14) 2 else 1)
                },
                onBack = { activeQuiz = null }
            )
        }

        fastIrabActive -> {
            BackHandler { fastIrabActive = false }
            FastIrabChallengeSession(
                bestScore = profile.fastIrabBestScore,
                onSpeak = onSpeak,
                onComplete = { finalScore ->
                    onRecordFastIrabScore(finalScore)
                },
                onBack = { fastIrabActive = false }
            )
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact 3-Mode Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExamSectionMode.entries.forEach { tab ->
                        FilterChip(
                            selected = mode == tab,
                            onClick = { mode = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                when (mode) {
                    ExamSectionMode.TERM_EXAMS -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 14.dp)
                        ) {
                            items(SummariesAndExamsRepository.examPapers, key = { it.id }) { exam ->
                                val savedScore = profile.examScores[exam.id]
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { activeExam = exam }
                                        .testTag("open_exam_${exam.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(EmeraldPrimary.copy(alpha = 0.13f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Assignment,
                                                contentDescription = null,
                                                tint = EmeraldPrimary
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    color = GoldAmber.copy(alpha = 0.16f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = exam.termBadge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = GoldAmber,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (savedScore != null) {
                                                    Surface(
                                                        color = SuccessSoft,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "عَلامَتُكَ: $savedScore/20",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = SuccessGreen,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(3.dp))
                                            Text(text = exam.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = exam.unitFocus,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ExamSectionMode.SHORT_QUIZZES -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 14.dp)
                        ) {
                            items(SummariesAndExamsRepository.shortQuizzes, key = { it.id }) { quiz ->
                                val saved = profile.examScores[quiz.id]
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { activeQuiz = quiz }
                                        .testTag("open_quiz_${quiz.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(IndigoAccent.copy(alpha = 0.12f))
                                        ) {
                                            Icon(Icons.Default.Quiz, contentDescription = null, tint = IndigoAccent)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    color = IndigoAccent.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = quiz.badge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = IndigoAccent,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (saved != null) {
                                                    Text(
                                                        text = "آخرُ نَتيجَةٍ: $saved/20",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SuccessGreen
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(3.dp))
                                            Text(text = quiz.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = quiz.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ExamSectionMode.FAST_IRAB -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, GoldAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CharacterAvatar(character = VoiceCharacter.AMIN, size = 78.dp)
                                Text(
                                    text = "تَحَدّي الإعْرابِ السَّريعِ مَعَ أَمين!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldAmber
                                )
                                Text(
                                    text = "لَدَيْكَ 60 ثانِيَةً لِتَحْديدِ الإعْرابِ الصَّحيحِ لِأَكْبَرِ عَدَدٍ مِنَ الكَلِماتِ في مُقَرَّرِ السَّنَةِ الثّالِثَةِ مُتَوَسِّطٍ!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    color = GoldAmber.copy(alpha = 0.13f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAmber)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "أَفْضَلُ رَقْمٍ قِياسِيٍّ لَكَ: ${profile.fastIrabBestScore} إِجاباتٍ صَحيحَةٍ",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldAmber
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        fastIrabActive = true
                                        onSpeak(
                                            "هَيّا بِنا يا بَطَلُ! بَدَأَ تَحَدّي الإعْرابِ السَّريعِ، رَكِّزْ وَانْطَلِقْ!",
                                            VoiceCharacter.AMIN,
                                            "تَحَدّي الإعْرابِ السَّريعِ"
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("start_fast_irab_button")
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text("ابْدَأْ تَحَدّي 60 ثانِيَةً", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveExamSession(
    exam: ExamPaper,
    onSpeak: (String, VoiceCharacter, String) -> Unit,
    onFinish: (Int) -> Unit,
    onBack: () -> Unit
) {
    val answers = remember(exam.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(exam.id) { mutableStateOf(false) }

    val totalScore = remember(submitted, answers.size) {
        if (!submitted) 0
        else exam.questions.sumOf { q ->
            if (answers[q.id] == q.correctIndex) q.points else 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = exam.termBadge, style = MaterialTheme.typography.labelSmall, color = GoldAmber)
                Text(text = exam.title, style = MaterialTheme.typography.titleMedium)
            }
        }

        // Reading Passage Card with Audio Listen Button
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ParchmentPaper,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "السَّنَدُ: ${exam.readingTitle}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldPrimary
                    )
                    ListenActionChip(
                        label = "اسْتَمِعْ",
                        character = VoiceCharacter.ZAID,
                        onClick = { onSpeak(exam.readingText, VoiceCharacter.ZAID, exam.readingTitle) }
                    )
                }
                Text(
                    text = exam.readingText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 31.sp,
                        color = Color(0xFF1F2937)
                    )
                )
            }
        }

        // Graded Questions
        exam.questions.forEachIndexed { index, q ->
            ExamQuestionCard(
                index = index + 1,
                question = q,
                selectedOption = answers[q.id],
                showCorrection = submitted,
                onSelect = { optIdx ->
                    if (!submitted) answers[q.id] = optIdx
                }
            )
        }

        if (!submitted) {
            Button(
                onClick = {
                    submitted = true
                    val score = exam.questions.sumOf { q -> if (answers[q.id] == q.correctIndex) q.points else 0 }
                    onFinish(score)
                },
                enabled = answers.size == exam.questions.size,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_exam_button")
            ) {
                Text(
                    text = if (answers.size == exam.questions.size) "تَصْحيحُ المَوْضوعِ وَإِظْهارُ العَلامَةِ"
                    else "أَجِبْ عَنْ جَميعِ الأَسْئِلَةِ (${answers.size}/${exam.questions.size})",
                    color = Color.White
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (totalScore >= 12) SuccessSoft else ErrorSoft,
                border = BorderStroke(1.5.dp, if (totalScore >= 12) SuccessGreen else ErrorRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "نَتيجَتُكَ النِّهائِيَّةُ: $totalScore / ${exam.maxScore}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (totalScore >= 12) SuccessGreen else ErrorRed
                    )
                    Text(
                        text = when {
                            totalScore >= 17 -> "مُمْتازٌ! مُسْتَواكَ رائِعٌ جِدّاً في اللُّغَةِ العَرَبِيَّةِ."
                            totalScore >= 12 -> "جَيِّدٌ! راجِعْ تَعْليلَ الأَسْئِلَةِ لِتَصِلَ إِلى 20/20."
                            else -> "لا تَقْلَقْ! راجِعِ المُلَخَّصاتِ وَحاوِلْ مَرَّةً أُخْرى."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1F2937)
                    )
                    OutlinedButton(onClick = onBack) {
                        Text("العَوْدَةُ إِلى قائِمَةِ الفُروضِ")
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun InteractiveShortQuizSession(
    quiz: ShortQuiz,
    onSpeak: (String, VoiceCharacter, String) -> Unit,
    onFinish: (Int) -> Unit,
    onBack: () -> Unit
) {
    val answers = remember(quiz.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(quiz.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = quiz.badge, style = MaterialTheme.typography.labelSmall, color = IndigoAccent)
                Text(text = quiz.title, style = MaterialTheme.typography.titleMedium)
            }
        }

        quiz.questions.forEachIndexed { idx, q ->
            ExamQuestionCard(
                index = idx + 1,
                question = q,
                selectedOption = answers[q.id],
                showCorrection = submitted || answers.containsKey(q.id),
                onSelect = { optIdx ->
                    if (!answers.containsKey(q.id)) {
                        answers[q.id] = optIdx
                        if (answers.size == quiz.questions.size && !submitted) {
                            submitted = true
                            val score = quiz.questions.sumOf { item ->
                                if (answers[item.id] == item.correctIndex) item.points else 0
                            }
                            onFinish(score)
                            onSpeak(
                                "أَحْسَنْتَ! لَقَدْ أَنْهَيْتَ الاخْتِبارَ وَحَصَلْتَ عَلى $score مِنْ عِشْرينَ!",
                                VoiceCharacter.AMIN,
                                "نَتيجَةُ الاخْتِبارِ"
                            )
                        }
                    }
                }
            )
        }

        if (submitted) {
            val score = quiz.questions.sumOf { item -> if (answers[item.id] == item.correctIndex) item.points else 0 }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SuccessSoft,
                border = BorderStroke(1.dp, SuccessGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("نَتيجَتُكَ: $score / 20", style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                    Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                        Text("تَمَّ — العَوْدَةُ", color = Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ExamQuestionCard(
    index: Int,
    question: ExamQuestion,
    selectedOption: Int?,
    showCorrection: Boolean,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "السُّؤالُ $index • ${question.sectionLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = IndigoAccent
                )
                Text(
                    text = "${question.points} ن",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily, fontSize = 17.sp)
            )
            question.options.forEachIndexed { optIdx, text ->
                val isSelected = selectedOption == optIdx
                val isRight = optIdx == question.correctIndex
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        showCorrection && isRight -> SuccessSoft
                        showCorrection && isSelected && !isRight -> ErrorSoft
                        isSelected -> EmeraldPrimary.copy(alpha = 0.13f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                    border = BorderStroke(
                        width = if (isSelected || (showCorrection && isRight)) 1.5.dp else 1.dp,
                        color = when {
                            showCorrection && isRight -> SuccessGreen
                            showCorrection && isSelected && !isRight -> ErrorRed
                            isSelected -> EmeraldPrimary
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(optIdx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (showCorrection && isRight) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "صحيح",
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showCorrection) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Text(
                        text = "التَّعْليلُ: ${question.reason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedOption == question.correctIndex) SuccessGreen else ErrorRed
                    )
                }
            }
        }
    }
}

@Composable
private fun FastIrabChallengeSession(
    bestScore: Int,
    onSpeak: (String, VoiceCharacter, String) -> Unit,
    onComplete: (Int) -> Unit,
    onBack: () -> Unit
) {
    val questions = remember { SummariesAndExamsRepository.fastIrabQuestions.shuffled() }
    var timeLeft by remember { mutableIntStateOf(60) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (!finished) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            finished = true
            onComplete(score)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "خروج من التحدي")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = StreakOrange.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = StreakOrange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("$timeLeft ثا", style = MaterialTheme.typography.labelLarge, color = StreakOrange)
                    }
                }
                Surface(color = EmeraldPrimary.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "النِّقاطُ: $score",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { timeLeft / 60f },
            color = if (timeLeft > 15) EmeraldPrimary else ErrorRed,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        if (!finished) {
            val q = questions[currentIdx % questions.size]
            val shuffledOptions = remember(currentIdx) {
                q.options.mapIndexed { idx, txt -> idx to txt }.shuffled()
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ParchmentPaper,
                border = BorderStroke(1.5.dp, GoldAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("أَعْرِبِ الكَلِمَةَ المُمَيَّزَةَ بِسُرْعَةٍ:", style = MaterialTheme.typography.labelLarge, color = GoldAmber)
                        if (streak >= 2) {
                            Text("سِلْسِلَةٌ ×$streak 🔥", style = MaterialTheme.typography.labelMedium, color = StreakOrange)
                        }
                    }
                    Text(
                        text = q.sentence,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 35.sp,
                            color = Color(0xFF1F2937)
                        )
                    )
                    Surface(
                        color = IndigoAccent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "الكَلِمَةُ المَطْلوبَةُ: «${q.highlightedWord}»",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                            color = IndigoAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            shuffledOptions.forEach { (origIdx, label) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (origIdx == q.correctIndex) {
                                score++
                                streak++
                                feedbackText = "مُمْتازٌ! ${q.explanation}"
                            } else {
                                streak = 0
                                feedbackText = "الصَّوابُ: ${q.options[q.correctIndex]} — ${q.explanation}"
                            }
                            currentIdx++
                        }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)
                    )
                }
            }

            feedbackText?.let { tip ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, EmeraldPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterAvatar(character = VoiceCharacter.AMIN, size = 80.dp)
                    Text("انْتَهى الوَقْتُ! أَحْسَنْتَ!", style = MaterialTheme.typography.headlineSmall, color = EmeraldPrimary)
                    Text(
                        text = "حَقَّقْتَ $score إِجاباتٍ صَحيحَةٍ في 60 ثانِيَةً!",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "أَفْضَلُ رَقْمٍ لَكَ: ${maxOf(bestScore, score)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldAmber
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                timeLeft = 60
                                score = 0
                                streak = 0
                                currentIdx = 0
                                feedbackText = null
                                finished = false
                                onSpeak("جَوْلَةٌ جَديدَةٌ! هَيّا نُحَطِّمُ الرَّقْمَ القِياسِيَّ!", VoiceCharacter.AMIN, "تَحَدّي الإعْرابِ")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAmber)
                        ) {
                            Text("إِعادَةُ التَّحَدّي", color = Color.White)
                        }
                        OutlinedButton(onClick = onBack) {
                            Text("العَوْدَةُ")
                        }
                    }
                }
            }
        }
    }
}
