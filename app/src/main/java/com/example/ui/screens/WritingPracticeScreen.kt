package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.TestResult
import com.example.ui.theme.*
import org.json.JSONObject

@Composable
fun WritingPracticeScreen(
    isAnalyzing: Boolean,
    lastResult: TestResult?,
    writingError: String?,
    onCheckEssay: (topic: String, essay: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    val essayTopics = listOf(
        "Many people believe that school children should be taught how to manage money responsibly as a standard core subject. To what extent do you agree or disagree?",
        "In some nations, young adults are encouraged to travel or work for a year before entering university. Discuss the advantages and disadvantages.",
        "Successful sports professionals can earn millions of dollars. Some people think this is fully justified, while others believe it is unfair. Discuss both sides and give your opinion."
    )

    var selectedTopicIndex by remember { mutableStateOf(0) }
    var essayText by remember { mutableStateOf("") }
    var resultTabState by remember { mutableStateOf(0) }

    val wordCount = if (essayText.isBlank()) 0 else essayText.trim().split("\\s+".toRegex()).size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = textPrimary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Writing Examiner",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }
            }

            // Topic Picker
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.HelpOutline, contentDescription = "Topic", tint = IeltsSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Select Writing Prompt",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDark) IeltsDarkSecondary else IeltsSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Pick next topic arrow buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (selectedTopicIndex > 0) selectedTopicIndex--
                                },
                                enabled = selectedTopicIndex > 0
                            ) {
                                Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Prev", tint = textPrimary)
                            }

                            Text(
                                text = "Prompt #${selectedTopicIndex + 1}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = textPrimary
                            )

                            IconButton(
                                onClick = {
                                    if (selectedTopicIndex < essayTopics.size - 1) selectedTopicIndex++
                                },
                                enabled = selectedTopicIndex < essayTopics.size - 1
                            ) {
                                Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next", tint = textPrimary)
                            }
                        }

                        Text(
                            text = essayTopics[selectedTopicIndex],
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Essay Editor box with live word count
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Essay Draft",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = textPrimary
                            )
                            
                            // Word Count badge
                            Badge(
                                containerColor = if (wordCount < 150) IeltsWarning.copy(alpha = 0.15f) else IeltsSuccess.copy(alpha = 0.15f),
                                contentColor = if (wordCount < 150) IeltsWarning else IeltsSuccess
                            ) {
                                Text(
                                    text = "$wordCount / 250 words",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = essayText,
                            onValueChange = { essayText = it },
                            placeholder = { Text("Begin writing your IELTS Essay here... Use transitions, academic syntax, and varied vocabulary.") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .testTag("essay_input_field"),
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 15,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (isDark) IeltsDarkSecondary else IeltsSecondary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isAnalyzing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = if (isDark) IeltsDarkSecondary else IeltsSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Analyzing Coherence, Grammar, and Vocabulary...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    onCheckEssay(essayTopics[selectedTopicIndex], essayText)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_essay_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) IeltsDarkSecondary else IeltsSecondary
                                )
                            ) {
                                Text("Analyze Essay (Gemini AI)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            // Error log
            writingError?.let { err ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = IeltsDanger.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = err,
                            color = IeltsDanger,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // AI results diagnostics
            lastResult?.let { res ->
                item {
                    Text("AI Diagnostics Review", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textPrimary)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ESTIMATED WRITING BAND", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Band ${res.estimatedBand}",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Black,
                                color = IeltsSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (res.estimatedBand >= 7.5) "Exceptional Task Achievement" else "Steady Growth Path",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = IeltsSuccess
                            )
                        }
                    }
                }

                item {
                    TabRow(
                        selectedTabIndex = resultTabState,
                        containerColor = Color.Transparent,
                        contentColor = if (isDark) IeltsDarkSecondary else IeltsSecondary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Tab(
                            selected = resultTabState == 0,
                            onClick = { resultTabState = 0 },
                            text = { Text("Examiner Feedback", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        )
                        Tab(
                            selected = resultTabState == 1,
                            onClick = { resultTabState = 1 },
                            text = { Text("Band 9.0 Essay Model", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        )
                    }
                }

                item {
                    AnimatedVisibility(visible = resultTabState == 0) {
                        EssayDiagnosticFeedback(res, isDark)
                    }

                    AnimatedVisibility(visible = resultTabState == 1) {
                        EssayModelRewrite(res, isDark)
                    }
                }
            }
        }
    }
}

@Composable
fun EssayDiagnosticFeedback(result: TestResult, isDark: Boolean) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    var taskResponse = "Good response scope."
    var coherence = "Logical structuring."
    var lexical = "Appropriate academic words."
    var grammar = "Clean syntax structure."

    try {
        if (result.feedbackJson.isNotBlank()) {
            val json = JSONObject(result.feedbackJson)
            taskResponse = json.optString("taskResponse", taskResponse)
            coherence = json.optString("coherence", coherence)
            lexical = json.optString("lexical", lexical)
            grammar = json.optString("grammar", grammar)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CriteriaFeedbackItem("Task Achievement", taskResponse, IeltsPrimary, isDark)
        CriteriaFeedbackItem("Coherence & Cohesion", coherence, IeltsSecondary, isDark)
        CriteriaFeedbackItem("Lexical Resource", lexical, IeltsSuccess, isDark)
        CriteriaFeedbackItem("Grammatical Range & Accuracy", grammar, IeltsWarning, isDark)
    }
}

@Composable
fun CriteriaFeedbackItem(
    criteriaName: String,
    feedbackText: String,
    color: Color,
    isDark: Boolean
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
                    .align(Alignment.Top)
                    .padding(top = 6.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(criteriaName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(feedbackText, fontSize = 13.sp, lineHeight = 18.sp, color = textSecondary)
            }
        }
    }
}

@Composable
fun EssayModelRewrite(result: TestResult, isDark: Boolean) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Band 9 Exemplar Essay",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textPrimary
                )
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy text",
                    tint = IeltsPrimary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { /* Copy simulation */ }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = result.improvedText,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = textSecondary
            )
        }
    }
}
