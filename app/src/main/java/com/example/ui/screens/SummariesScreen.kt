package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SummariesAndExamsRepository
import com.example.model.SummaryCardData
import com.example.model.VoiceCharacter
import com.example.ui.components.ListenActionChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft

@Composable
fun SummariesScreen(
    onSpeakSummary: (String, VoiceCharacter, String) -> Unit
) {
    var selectedUnitFilter by remember { mutableIntStateOf(0) } // 0 = All, 2 = Unit 2, 3 = Unit 3
    val answeredMap = remember { mutableStateMapOf<String, Int>() }

    val filtered = remember(selectedUnitFilter) {
        if (selectedUnitFilter == 0) SummariesAndExamsRepository.summaries
        else SummariesAndExamsRepository.summaries.filter { it.unitNumber == selectedUnitFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "summary_filters") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedUnitFilter == 0,
                    onClick = { selectedUnitFilter = 0 },
                    label = { Text("كُلُّ المُلَخَّصاتِ (${SummariesAndExamsRepository.summaries.size})") }
                )
                FilterChip(
                    selected = selectedUnitFilter == 2,
                    onClick = { selectedUnitFilter = 2 },
                    label = { Text("المَقْطَعُ 2") }
                )
                FilterChip(
                    selected = selectedUnitFilter == 3,
                    onClick = { selectedUnitFilter = 3 },
                    label = { Text("المَقْطَعُ 3") }
                )
            }
        }

        items(filtered, key = { it.id }) { summary ->
            VisualSummaryCard(
                data = summary,
                selectedPracticeIdx = answeredMap[summary.id],
                onSelectPractice = { idx -> answeredMap[summary.id] = idx },
                onSpeak = {
                    val fullSpeech = buildString {
                        append(summary.title).append(". ")
                        append(summary.keyRuleBody).append(" ")
                        summary.diagramNodes.forEach { (k, v) -> append(k).append(": ").append(v).append(". ") }
                        summary.examples.forEach { append("مِثالٌ: ").append(it).append(" ") }
                    }
                    onSpeakSummary(fullSpeech, summary.narrator, "مُلَخَّصُ ${summary.title}")
                }
            )
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun VisualSummaryCard(
    data: SummaryCardData,
    selectedPracticeIdx: Int?,
    onSelectPractice: (Int) -> Unit,
    onSpeak: () -> Unit
) {
    val accent = when (data.accentIndex % 4) {
        0 -> EmeraldPrimary
        1 -> IndigoAccent
        2 -> CoralRose
        else -> GoldAmber
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Colored Geometric Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schema,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${data.category} • ${data.pageRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = data.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                ListenActionChip(
                    label = "اسْتَمِعْ",
                    character = data.narrator,
                    onClick = onSpeak
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Key Rule Summary
                Text(
                    text = data.keyRuleTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Text(
                    text = data.keyRuleBody,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 16.5.sp,
                        lineHeight = 27.sp
                    )
                )

                // Mind-Map / Geometric Nodes Grid
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    data.diagramNodes.forEachIndexed { idx, (nodeTitle, nodeDetail) ->
                        val nodeAccent = when ((data.accentIndex + idx) % 4) {
                            0 -> EmeraldPrimary
                            1 -> IndigoAccent
                            2 -> CoralRose
                            else -> GoldAmber
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(nodeAccent.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(nodeAccent)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = nodeTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = nodeAccent
                                )
                                Text(
                                    text = nodeDetail,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 15.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Examples Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("أَمْثِلَةٌ مَضْبوطَةٌ بِالشَّكْلِ:", style = MaterialTheme.typography.labelLarge, color = accent)
                        data.examples.forEach { ex ->
                            Text(
                                text = "• $ex",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 16.sp
                                )
                            )
                        }
                    }
                }

                // I'rab Model Table
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("نَماذِجُ إِعْرابِيَّةٌ:", style = MaterialTheme.typography.labelLarge, color = IndigoAccent)
                        data.irabModels.forEachIndexed { idx, row ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = IndigoAccent.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = row.word,
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = AmiriFontFamily),
                                        color = IndigoAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = row.parsing,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 14.5.sp,
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Inline Quick Practice Exercise
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "تَمْرينٌ تَطْبيقِيٌّ سَريعٌ:",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Text(
                            text = data.practiceQuestion,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        data.practiceOptions.forEachIndexed { idx, option ->
                            val answered = selectedPracticeIdx != null
                            val isSelected = selectedPracticeIdx == idx
                            val isRight = idx == data.practiceCorrectIndex
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    !answered -> MaterialTheme.colorScheme.surface
                                    isRight -> SuccessSoft
                                    isSelected -> ErrorSoft
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        isRight -> SuccessGreen
                                        isSelected -> ErrorRed
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectPractice(idx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = option, style = MaterialTheme.typography.bodySmall)
                                    if (answered && isRight) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "إجابة صحيحة",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (selectedPracticeIdx != null) {
                            Text(
                                text = data.practiceFeedback,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selectedPracticeIdx == data.practiceCorrectIndex) SuccessGreen else ErrorRed
                            )
                        }
                    }
                }
            }
        }
    }
}
