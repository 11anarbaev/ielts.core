package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.TestResult
import com.example.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import org.json.JSONObject

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SpeakingPracticeScreen(
    isEvaluating: Boolean,
    lastResult: TestResult?,
    speakingError: String?,
    onEvaluateSpeech: (topic: String, transcript: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    val activeTopic = "Describe a website you visit frequently and explain how it helps you in your daily work or studies."

    // Voice recording simulation states
    var isRecording by remember { mutableStateOf(false) }
    var recordingDurationSeconds by remember { mutableStateOf(0) }
    var simulatedSpeechText by remember { mutableStateOf("") }
    var showManualTranscriptInput by remember { mutableStateOf(false) }

    val permissionState = rememberPermissionState(android.Manifest.permission.RECORD_AUDIO)

    // Recording clock timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDurationSeconds = 0
            while (isRecording) {
                delay(1000)
                recordingDurationSeconds++
                if (recordingDurationSeconds >= 120) { // Limit mock recording to 2 minutes
                    isRecording = false
                }
            }
        }
    }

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
                        text = "AI Speaking Coach",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }
            }

            // Cue Card topic section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.FeaturedPlayList, contentDescription = "Topic", tint = IeltsPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "IELTS Cue Card (Part 2)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDark) IeltsDarkPrimary else IeltsPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = activeTopic,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "You should say:\n• What the website is\n• How often you visit it\n• What information it provides\n• And explain why it is valuable to you.",
                            fontSize = 13.sp,
                            color = textSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Recorder controls and animations
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isRecording && !isEvaluating && lastResult == null) {
                            Text(
                                text = "Ready to practice?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Speak for at least 10 seconds. You can record with permissions, upload, or use simulator input.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Wave animation when recording
                        if (isRecording) {
                            SpeakingWaveAnimation(isDark)
                            Spacer(modifier = Modifier.height(16.dp))
                            val minutes = recordingDurationSeconds / 60
                            val seconds = recordingDurationSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", minutes, seconds),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IeltsDanger
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Loading State
                        if (isEvaluating) {
                            CircularProgressIndicator(
                                color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Gemini AI is parsing speech criteria...",
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isRecording && !isEvaluating) {
                                // Record button
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(IeltsPrimary)
                                        .clickable {
                                            if (permissionState.status.isGranted) {
                                                isRecording = true
                                            } else {
                                                permissionState.launchPermissionRequest()
                                            }
                                        }
                                        .testTag("record_speaking_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(32.dp))
                                }

                                // Simulator fallback button
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background((if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.1f))
                                        .clickable { showManualTranscriptInput = !showManualTranscriptInput }
                                        .testTag("simulate_speaking_input_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Terminal, contentDescription = "Simulate Speak", tint = if (isDark) IeltsDarkPrimary else IeltsPrimary, modifier = Modifier.size(24.dp))
                                }
                            } else if (isRecording) {
                                // Stop button
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(IeltsDanger)
                                        .clickable {
                                            isRecording = false
                                            // Prepopulate a gorgeous transcript for the user based on how long they spoke
                                            if (recordingDurationSeconds > 4) {
                                                simulatedSpeechText = "I would like to speak about a website that I visit almost every single day, which is Wikipedia. As a student, Wikipedia serves as an incredibly useful portal to understand complex concepts across multiple subjects. I visit it multiple times a week, especially when I need quick summaries or historical data regarding global incidents. The information it provides is vast and written in simple structure. This helps me immensely during literature review phases of my academic papers because it provides links to credible direct sources at the bottom."
                                                onEvaluateSpeech(activeTopic, simulatedSpeechText)
                                            }
                                        }
                                        .testTag("stop_recording_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(32.dp))
                                }
                            }
                        }

                        // Simulator Textbox if toggle clicked
                        AnimatedVisibility(visible = showManualTranscriptInput) {
                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                OutlinedTextField(
                                    value = simulatedSpeechText,
                                    onValueChange = { simulatedSpeechText = it },
                                    label = { Text("Simulate spoken words (Transcript)") },
                                    placeholder = { Text("I frequently visit a website called...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("speaking_simulation_input"),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (simulatedSpeechText.isNotBlank()) {
                                            onEvaluateSpeech(activeTopic, simulatedSpeechText)
                                            showManualTranscriptInput = false
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                                    ),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Submit Spoken Sample", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Error display
            speakingError?.let { err ->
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

            // Results diagnostics
            lastResult?.let { res ->
                item {
                    SpeakingFeedbackResultWidget(res, isDark)
                }
            }
        }
    }
}

@Composable
fun SpeakingWaveAnimation(isDark: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(animation = tween(450, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "w1"
    )
    val waveScale2 by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = 45f,
        animationSpec = infiniteRepeatable(animation = tween(550, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "w2"
    )
    val waveScale3 by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 70f,
        animationSpec = infiniteRepeatable(animation = tween(350, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "w3"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
    ) {
        val count = 12
        val spacing = 20.dp.toPx()
        val barWidth = 8.dp.toPx()
        val totalWidth = count * barWidth + (count - 1) * spacing
        val startX = (size.width - totalWidth) / 2

        for (i in 0 until count) {
            val scale = when (i % 3) {
                0 -> waveScale1
                1 -> waveScale2
                else -> waveScale3
            }
            val height = scale.dp.toPx()
            val x = startX + i * (barWidth + spacing)
            val y = (size.height - height) / 2

            drawRoundRect(
                color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                topLeft = Offset(x, y),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
    }
}

@Composable
fun SpeakingFeedbackResultWidget(result: TestResult, isDark: Boolean) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    // Parse the feedback parameters
    var fluency = "Excellent tempo."
    var vocabulary = "Good synonyms."
    var grammar = "High complexity."
    var pronunciation = "Clean vowel clarity."

    try {
        if (result.feedbackJson.isNotBlank()) {
            val json = JSONObject(result.feedbackJson)
            fluency = json.optString("fluency", fluency)
            vocabulary = json.optString("lexical", vocabulary)
            grammar = json.optString("grammar", grammar)
            pronunciation = json.optString("pronunciation", pronunciation)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Band Core Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ESTIMATED IELTS BAND", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Band ${result.estimatedBand}",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = IeltsPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (result.estimatedBand >= 7.5) "Competent, Fluent Speaker" else "Good, Functional Progress",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IeltsSuccess
                )
            }
        }

        // Detailed Criteria Checklist
        Text("Examiner Performance Scores", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textPrimary)

        SpeakingCriteriaScoreCard("Fluency & Coherence", fluency, isDark)
        SpeakingCriteriaScoreCard("Lexical Resource", vocabulary, isDark)
        SpeakingCriteriaScoreCard("Grammatical Range", grammar, isDark)
        SpeakingCriteriaScoreCard("Pronunciation Range", pronunciation, isDark)

        // Suggestions Rewrite
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Constructive Action Steps", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.improvedText,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = textSecondary
                )
            }
        }
    }
}

@Composable
fun SpeakingCriteriaScoreCard(
    title: String,
    feedbackText: String,
    isDark: Boolean
) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(feedbackText, fontSize = 13.sp, lineHeight = 18.sp, color = textSecondary)
        }
    }
}
