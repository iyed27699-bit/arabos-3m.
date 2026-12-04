package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TextbookUnit3Pages
import com.example.model.TextbookPage
import com.example.model.VoiceCharacter
import com.example.ui.components.ListenActionChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentPaper
import kotlinx.coroutines.launch

@Composable
fun TextbookScreen(
    onSpeakPage: (String, VoiceCharacter, String) -> Unit
) {
    val pages = TextbookUnit3Pages.allFortyPages // Full 40 pages: p. 29 -> p. 68
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var pageJumpInput by remember { mutableStateOf("") }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }

    val currentPage = pages[pagerState.currentPage]

    fun jumpToPageNumber(raw: String) {
        val number = raw.trim().toIntOrNull() ?: return
        val targetIndex = (number - 29).coerceIn(0, pages.lastIndex)
        coroutineScope.launch {
            pagerState.animateScrollToPage(targetIndex)
        }
        pageJumpInput = ""
        focusManager.clearFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Top Control Bar: Unit Quick Switch + Direct Page Jump + Zoom Controls
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = currentPage.unitNumber == 2,
                            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(0) } },
                            label = { Text("المقطع 2 (29–48)", style = MaterialTheme.typography.labelSmall) }
                        )
                        FilterChip(
                            selected = currentPage.unitNumber == 3,
                            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(20) } },
                            label = { Text("المقطع 3 (49–68)", style = MaterialTheme.typography.labelSmall) }
                        )
                    }

                    // Zoom Controls
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.85f) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("textbook_zoom_out")
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "تصغير النص", modifier = Modifier.size(19.dp))
                        }
                        Text(
                            text = "${(zoomScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary
                        )
                        IconButton(
                            onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(1.55f) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("textbook_zoom_in")
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "تكبير النص", modifier = Modifier.size(19.dp))
                        }
                    }
                }

                // Direct Page Input + Prev / Next Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "الصفحة السابقة")
                    }

                    OutlinedTextField(
                        value = pageJumpInput,
                        onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) pageJumpInput = it },
                        placeholder = {
                            Text(
                                "ص ${currentPage.pageNumber} / 68 (اكتب رقماً 29–68)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(onGo = { jumpToPageNumber(pageJumpInput) }),
                        textStyle = MaterialTheme.typography.bodySmall,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("textbook_page_jump_input")
                    )

                    if (pageJumpInput.isNotEmpty()) {
                        Surface(
                            color = EmeraldPrimary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("textbook_page_jump_go")
                        ) {
                            IconButton(onClick = { jumpToPageNumber(pageJumpInput) }) {
                                Icon(Icons.Default.MenuBook, contentDescription = "انتقال للصفحة", tint = Color.White)
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < pages.lastIndex) {
                                coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        enabled = pagerState.currentPage < pages.lastIndex,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "الصفحة التالية")
                    }
                }
            }
        }

        // Swipeable 40-Page Interactive Book Pager (Full content with zero cropping + Pinch Zoom!)
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 2.dp),
            pageSpacing = 10.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        if (zoom != 1f) {
                            zoomScale = (zoomScale * zoom).coerceIn(0.85f, 1.55f)
                        }
                    }
                }
        ) { pageIdx ->
            val page = pages[pageIdx]
            TextbookPageCard(
                page = page,
                zoomScale = zoomScale,
                onSpeakPage = {
                    val speech = buildString {
                        append("صَفْحَةُ ${page.pageNumber}. ")
                        append(page.title).append(". ")
                        page.contentBlocks.forEach { append(it).append(" ") }
                        page.grammarOrSkillBox?.let { append(it) }
                    }
                    onSpeakPage(speech, page.narrator, "كتابي ص ${page.pageNumber}: ${page.title}")
                }
            )
        }

        // Subtle Swipe Hint Footer
        Text(
            text = "اسْحَبْ بِإِصْبَعِكَ يَميناً أَوْ يَساراً لِتَقْليبِ الصَّفَحاتِ (ص ${currentPage.pageNumber} مِنْ 40 صَفْحَةً)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TextbookPageCard(
    page: TextbookPage,
    zoomScale: Float,
    onSpeakPage: () -> Unit
) {
    val accent = if (page.unitNumber == 2) EmeraldPrimary else IndigoAccent
    val bodyFontSize = (17.5f * zoomScale).sp
    val bodyLineHeight = (30f * zoomScale).sp
    val titleFontSize = (19f * zoomScale).sp

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ParchmentPaper,
        border = BorderStroke(1.5.dp, ParchmentBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Book Page Header Ribbon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = accent.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = page.sectionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ListenActionChip(
                        label = "اسْتَمِعْ",
                        character = page.narrator,
                        onClick = onSpeakPage,
                        modifier = Modifier.testTag("textbook_listen_p${page.pageNumber}")
                    )
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ص ${page.pageNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = page.unitTitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF6B7280)
            )

            Text(
                text = page.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = titleFontSize,
                    lineHeight = (27f * zoomScale).sp,
                    color = accent
                )
            )

            Text(
                text = page.introNote,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = (12.5f * zoomScale).sp,
                    color = Color(0xFF4B5563)
                )
            )

            HorizontalDivider(color = ParchmentBorder)

            // Main Full Page Body Paragraphs (Zero truncation)
            page.contentBlocks.forEach { block ->
                Text(
                    text = block,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = bodyFontSize,
                        lineHeight = bodyLineHeight,
                        color = Color(0xFF1F2937)
                    )
                )
            }

            // Vocabulary Enrichment Box
            if (page.vocabularyList.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldAmber.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, GoldAmber.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "أُثْري لُغَتي:",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF92400E)
                        )
                        page.vocabularyList.forEach { (word, meaning) ->
                            Text(
                                text = "• $word: $meaning",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (15.5f * zoomScale).sp,
                                    color = Color(0xFF374151)
                                )
                            )
                        }
                    }
                }
            }

            // Grammar / Skill Highlight Box
            page.grammarOrSkillBox?.let { boxText ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = boxText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (16f * zoomScale).sp,
                            lineHeight = (26f * zoomScale).sp,
                            color = accent
                        ),
                        modifier = Modifier.padding(11.dp)
                    )
                }
            }

            // Study Questions Box
            if (page.questions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "أَسْئِلَةُ الفَهْمِ وَالتَّطْبيقِ:",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        page.questions.forEachIndexed { i, q ->
                            Text(
                                text = "${i + 1}) $q",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (16f * zoomScale).sp,
                                    color = Color(0xFF1F2937)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "— ${page.pageNumber} —",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}
