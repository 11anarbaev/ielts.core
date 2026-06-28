package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.TestResult
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun PracticeScreen(
    onNavigateToSpeaking: () -> Unit,
    onNavigateToWriting: () -> Unit,
    onAddMockTestResult: (TestResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var selectedTab by remember { mutableStateOf(0) }

    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                text = "Simulation Hub",
                fontSize = 14.sp,
                color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "IELTS Practice Tests",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("AI Evaluators", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Listening & Reading Exam", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (selectedTab) {
                0 -> AiToolsTab(onNavigateToSpeaking, onNavigateToWriting, isDark)
                1 -> MockTestTab(onAddMockTestResult, isDark)
            }
        }
    }
}

@Composable
fun AiToolsTab(
    onNavigateToSpeaking: () -> Unit,
    onNavigateToWriting: () -> Unit,
    isDark: Boolean
) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AiAssistantLaunchCard(
                title = "AI Speaking Evaluator",
                desc = "Record or upload your audio speech on random cards. Gemini AI will analyze your pronunciation, lexical precision, fluency, and syntax to grade your Band score instantly.",
                tag = "Speaking Module",
                icon = Icons.Filled.Mic,
                color = IeltsPrimary,
                isDark = isDark,
                onClick = onNavigateToSpeaking,
                testTag = "launch_speaking_button"
            )
        }

        item {
            AiAssistantLaunchCard(
                title = "AI Writing Essay Checker",
                desc = "Input your IELTS Task 1 or Task 2 response. Our examiner AI parses vocabulary, coherence, grammar accuracy, and outputs a Band 9.0 perfected rewrite of your essay.",
                tag = "Writing Module",
                icon = Icons.Filled.Edit,
                color = IeltsSecondary,
                isDark = isDark,
                onClick = onNavigateToWriting,
                testTag = "launch_writing_button"
            )
        }
    }
}

@Composable
fun AiAssistantLaunchCard(
    title: String,
    desc: String,
    tag: String,
    icon: ImageVector,
    color: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(
                    containerColor = color.copy(alpha = 0.15f),
                    contentColor = color
                ) {
                    Text(tag, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = desc,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = textSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Launch Practice",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// --- MOCK TEST SIMULATOR ---
@Composable
fun MockTestTab(
    onAddMockTestResult: (TestResult) -> Unit,
    isDark: Boolean
) {
    var examStarted by remember { mutableStateOf(false) }
    var examSubmitted by remember { mutableStateOf(false) }

    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    if (!examStarted && !examSubmitted) {
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Academic Reading Practice Test",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "A 4-question intensive reading assessment assessing skimming and detail synthesis under strict time constraints.",
                            fontSize = 13.sp,
                            color = textSecondary,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            IconTextBadge(Icons.Filled.Timer, "5 Mins", isDark)
                            IconTextBadge(Icons.Filled.ListAlt, "4 Questions", isDark)
                            IconTextBadge(Icons.Filled.Insights, "Band 9.0 Scale", isDark)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { examStarted = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_mock_exam_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                    )
                ) {
                    Text("Start Practice Exam", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else if (examStarted) {
        // --- REALTIME EXAM ACTIVE STATE ---
        ActiveExamWidget(
            isDark = isDark,
            onCancel = { examStarted = false },
            onSubmit = { answersScore ->
                val estimatedBand = when (answersScore) {
                    4 -> 9.0
                    3 -> 7.5
                    2 -> 6.5
                    1 -> 5.5
                    else -> 4.5
                }
                val result = TestResult(
                    category = "Reading",
                    estimatedBand = estimatedBand,
                    originalText = "Correct Answers: $answersScore/4 questions",
                    improvedText = "Focus on scanning headings to find topic sentences quickly.",
                    feedbackJson = "{\"taskResponse\":\"You answered $answersScore out of 4 questions correctly.\",\"coherence\":\"Review explanation answers to consolidate correct reasoning pattern.\",\"lexical\":\"Skilled comprehension of advanced synonyms like 'diminish' and 'unprecedented'.\",\"grammar\":\"Strong understanding of active syntactical clauses used in questions.\"}"
                )
                onAddMockTestResult(result)
                examStarted = false
                examSubmitted = true
            }
        )
    } else {
        // --- EXAM RESULT RECEIVED ---
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(IeltsSuccess.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = IeltsSuccess, modifier = Modifier.size(44.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Practice Exam Submitted!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Result saved in your History",
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { examSubmitted = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Take Another Test", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveExamWidget(
    isDark: Boolean,
    onCancel: () -> Unit,
    onSubmit: (Int) -> Unit
) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    var activeQuestionIndex by remember { mutableStateOf(0) }
    var timerSeconds by remember { mutableStateOf(300) }

    // Selected answers for 4 questions
    val selectedAnswers = remember { mutableStateListOf(-1, -1, -1, -1) }

    val correctAnswers = listOf(0, 1, 2, 0) // indices of correct answers

    val questions = listOf(
        "According to Paragraph 1, what has led to an unprecedented increase in student engagement?",
        "What does the term 'diminish' in Paragraph 3 most likely mean?",
        "Which of the following is NOT mentioned as an advantage of AI education?",
        "What is the recommended approach recommended by academic researchers?"
    )

    val options = listOf(
        listOf("Integrating structured online learning platforms", "Relying purely on traditional classroom lectures", "Reducing the duration of study hours"),
        listOf("To increase or expand", "To reduce or decrease", "To eliminate completely"),
        listOf("Adaptive lesson pacing", "Individualised vocabulary building", "Automatic guaranteed band 9 score"),
        listOf("Strategic supplementary technology integration", "Eliminating digital software from schools", "Exclusive use of textbooks")
    )

    // Countdown Timer logic
    LaunchedEffect(Unit) {
        while (timerSeconds > 0) {
            delay(1000)
            timerSeconds--
        }
        // Auto submit if timer runs out
        var score = 0
        for (i in 0..3) {
            if (selectedAnswers[i] == correctAnswers[i]) score++
        }
        onSubmit(score)
    }

    val formattedTime = String.format("%02d:%02d", timerSeconds / 60, timerSeconds % 60)

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Timer and Action Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = textSecondary)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IeltsDanger.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = "Timer", tint = IeltsDanger, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(formattedTime, color = IeltsDanger, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Question Navigation Indicators (Duolingo style)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..3) {
                    val isActive = activeQuestionIndex == i
                    val isAnswered = selectedAnswers[i] != -1
                    val buttonColor = if (isActive) {
                        if (isDark) IeltsDarkPrimary else IeltsPrimary
                    } else if (isAnswered) {
                        IeltsSuccess
                    } else {
                        textSecondary.copy(alpha = 0.2f)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(buttonColor)
                    )
                }
            }
        }

        // Active Question Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Question ${activeQuestionIndex + 1} of 4",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) IeltsDarkPrimary else IeltsPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = questions[activeQuestionIndex],
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Options Radio selection
        items(options[activeQuestionIndex].size) { optionIndex ->
            val isSelected = selectedAnswers[activeQuestionIndex] == optionIndex
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedAnswers[activeQuestionIndex] = optionIndex },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                    } else {
                        surfaceColor
                    }
                ),
                border = if (isSelected) {
                    BorderStroke(1.5.dp, if (isDark) IeltsDarkPrimary else IeltsPrimary)
                } else null
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedAnswers[activeQuestionIndex] = optionIndex },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = options[activeQuestionIndex][optionIndex],
                        fontSize = 13.sp,
                        color = textPrimary
                    )
                }
            }
        }

        // Question navigation buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { if (activeQuestionIndex > 0) activeQuestionIndex-- },
                    enabled = activeQuestionIndex > 0
                ) {
                    Text("Previous", fontWeight = FontWeight.Bold, color = if (activeQuestionIndex > 0) (if (isDark) IeltsDarkPrimary else IeltsPrimary) else textSecondary.copy(alpha = 0.4f))
                }

                if (activeQuestionIndex < 3) {
                    Button(
                        onClick = { activeQuestionIndex++ },
                        enabled = selectedAnswers[activeQuestionIndex] != -1,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                        )
                    ) {
                        Text("Next Question", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            var score = 0
                            for (i in 0..3) {
                                if (selectedAnswers[i] == correctAnswers[i]) score++
                            }
                            onSubmit(score)
                        },
                        enabled = selectedAnswers.all { it != -1 },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IeltsSuccess),
                        modifier = Modifier.testTag("submit_mock_exam_button")
                    ) {
                        Text("Submit Exam", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun IconTextBadge(icon: ImageVector, label: String, isDark: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background((if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary).copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (isDark) IeltsDarkPrimary else IeltsPrimary)
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = if (isDark) Color.White else IeltsTextPrimary, fontWeight = FontWeight.Bold)
    }
}

private fun Modifier.size(size: Int) = this.size(size.dp)
