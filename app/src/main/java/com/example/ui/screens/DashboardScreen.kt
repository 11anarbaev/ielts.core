package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.TestResult
import com.example.data.models.UserStats
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    userStats: UserStats?,
    testResults: List<TestResult>,
    onCompleteDailyChallenge: () -> Unit,
    onNavigateToPractice: () -> Unit,
    onNavigateToCourses: () -> Unit,
    onViewTestResult: (TestResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val stats = userStats ?: UserStats()

    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) IeltsDarkBackground else IeltsBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- WELCOME HEADER ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) IeltsDarkPrimary else IeltsPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "C",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                    Text(
                        text = "IELTS.Core",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isDark) IeltsDarkPrimary else IeltsPrimary)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1))
                        )
                    }
                }
            }
        }

        // --- WELCOME SUB-HEADER ---
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Welcome back, Achiever!",
                    fontSize = 14.sp,
                    color = textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Your Study Progress",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    letterSpacing = (-0.5).sp
                )
            }
        }

        // --- CURRENT PERFORMANCE BANNER ---
        item {
            val averageBand = if (testResults.isNotEmpty()) {
                String.format(Locale.US, "%.1f", testResults.map { it.estimatedBand }.average())
            } else {
                "7.5"
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                val gradient = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2563EB),
                        Color(0xFF4F46E5)
                    )
                )
                Box(
                    modifier = Modifier
                        .background(gradient)
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CURRENT PERFORMANCE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f),
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${stats.dailyStreak} DAY STREAK",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = averageBand,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                lineHeight = 52.sp
                            )
                            Text(
                                text = "Band Score",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val progressValue = try {
                                val avg = averageBand.toFloat()
                                (avg / 9.0f).coerceIn(0f, 1f)
                            } catch (e: Exception) {
                                0.75f
                            }
                            LinearProgressIndicator(
                                progress = progressValue,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.2f)
                            )
                            Text(
                                text = "${(progressValue * 100).toInt()}% of goal (8.0)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // --- AI PRACTICE TOOLS QUICK LAUNCH ROW ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToPractice() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF1E3A8A) else Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Speaking",
                                tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
                            )
                        }
                        Column {
                            Text(
                                text = "AI Speaking",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Live assessment",
                                fontSize = 11.sp,
                                color = textSecondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToPractice() },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF312E81) else Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Writing",
                                tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                            )
                        }
                        Column {
                            Text(
                                text = "Writing Lab",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Task 1 & 2 Pro",
                                fontSize = 11.sp,
                                color = textSecondary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- LEARNING PATH STUDY TRACK ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Learning Path",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = textPrimary
                )
                Text(
                    text = "View All",
                    fontSize = 13.sp,
                    color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToCourses() }
                )
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LearningPathItem(
                    title = "Complex Sentences",
                    category = "Grammar",
                    lesson = "Lesson 04",
                    duration = "12m",
                    icon = Icons.Filled.MenuBook,
                    iconBgLight = Color(0xFFECFDF5),
                    iconBgDark = Color(0xFF064E3B),
                    iconTint = Color(0xFF10B981),
                    isDark = isDark
                )

                LearningPathItem(
                    title = "Listening Section 3",
                    category = "Practice",
                    lesson = "Academic",
                    duration = "25m",
                    icon = Icons.Filled.HeadsetMic,
                    iconBgLight = Color(0xFFFFFBEB),
                    iconBgDark = Color(0xFF78350F),
                    iconTint = Color(0xFFF59E0B),
                    isDark = isDark,
                    opacity = 0.7f
                )

                LearningPathItem(
                    title = "Vocabulary Boost",
                    category = "Review",
                    lesson = "Education",
                    duration = "5m",
                    icon = Icons.Filled.Psychology,
                    iconBgLight = Color(0xFFEFF6FF),
                    iconBgDark = Color(0xFF1E3A8A),
                    iconTint = Color(0xFF2563EB),
                    isDark = isDark
                )
            }
        }

        // --- STATS OVERVIEW CARDS (XP, Level) ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // XP Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IeltsSuccess.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "XP",
                                tint = IeltsSuccess,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Total XP", fontSize = 12.sp, color = textSecondary)
                            Text("${stats.totalXp} XP", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        }
                    }
                }

                // Level Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) IeltsDarkPrimary.copy(alpha = 0.15f) else IeltsPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = "Level",
                                tint = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Level", fontSize = 12.sp, color = textSecondary)
                            Text("Lv ${stats.level}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        }
                    }
                }
            }
        }

        // --- LEVEL PROGRESS DETAIL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Level ${stats.level} Achiever",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "${stats.totalXp % 500} / 500 XP to Lv ${stats.level + 1}",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val progress = (stats.totalXp % 500).toFloat() / 500f
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                        trackColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                    )
                }
            }
        }

        // --- INTERACTIVE DAILY CHALLENGE CARD ---
        item {
            var challengeCompleted by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                val gradient = Brush.horizontalGradient(
                    colors = listOf(
                        if (isDark) IeltsDarkPrimary else IeltsPrimary,
                        if (isDark) IeltsDarkSecondary else IeltsSecondary
                    )
                )
                Column(
                    modifier = Modifier
                        .background(gradient)
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DAILY CHALLENGE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp
                        )
                        Badge(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White) {
                            Text("+50 XP", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Write a 150-word Academic Essay on 'The impact of social media on high school educational standards.'",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!challengeCompleted) {
                            Button(
                                onClick = {
                                    challengeCompleted = true
                                    onCompleteDailyChallenge()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                modifier = Modifier.testTag("complete_challenge_button")
                            ) {
                                Text("Mark as Completed", color = IeltsPrimary, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Completed! Streak and XP updated.", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // --- RECENT COMPLETED TESTS / FEEDBACK FEED ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent AI Feedbacks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = textPrimary
                )
                Text(
                    text = "View Practice",
                    fontSize = 13.sp,
                    color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToPractice() }
                )
            }
        }

        if (testResults.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HistoryToggleOff,
                            contentDescription = "No tests",
                            tint = textSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No practice history found",
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your completed AI Speech & Essay checklists will appear here.",
                            color = textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(testResults.take(4)) { result ->
                RecentFeedbackItem(
                    result = result,
                    isDark = isDark,
                    onClick = { onViewTestResult(result) }
                )
            }
        }

        // --- STUDY PLAN CALENDAR / RECOMMENDATION ---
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Calendar", tint = IeltsPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recommended Study Track", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    CalendarDayItem("Today", "Review academic collocations (Vocabulary)", "15 mins left", isDark)
                    CalendarDayItem("Tomorrow", "Complete standard AI Speaking test", "Not started", isDark)
                    CalendarDayItem("Tue, Jun 30", "Academic Writing task 1 practice", "Locked", isDark)
                }
            }
        }
    }
}

@Composable
fun RecentFeedbackItem(
    result: TestResult,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = when (result.category) {
        "Speaking" -> IeltsPrimary
        "Writing" -> IeltsSecondary
        "Listening" -> IeltsSuccess
        else -> IeltsWarning
    }

    val categoryIcon = when (result.category) {
        "Speaking" -> Icons.Filled.Mic
        "Writing" -> Icons.Filled.Edit
        "Listening" -> Icons.Filled.VolumeUp
        else -> Icons.Filled.Assignment
    }

    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(result.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) IeltsDarkSurface else Color.White
        ),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = result.category,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IELTS ${result.category} Practice",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isDark) Color.White else IeltsTextPrimary
                )
                Text(
                    text = formattedDate,
                    fontSize = 11.sp,
                    color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(IeltsPrimary.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Band ${result.estimatedBand}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = IeltsPrimary
                )
            }
        }
    }
}

@Composable
fun LearningPathItem(
    title: String,
    category: String,
    lesson: String,
    duration: String,
    icon: ImageVector,
    iconBgLight: Color,
    iconBgDark: Color,
    iconTint: Color,
    isDark: Boolean,
    opacity: Float = 1f
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(opacity),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) iconBgDark else iconBgLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = textPrimary
                )
                Text(
                    text = "$category • $lesson",
                    fontSize = 11.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Text(
                text = duration,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textSecondary
            )
        }
    }
}

@Composable
fun CalendarDayItem(
    day: String,
    title: String,
    status: String,
    isDark: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(day, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) IeltsDarkPrimary else IeltsPrimary)
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color.White else IeltsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = status,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (status == "Locked") IeltsDanger else if (status.contains("mins")) IeltsWarning else IeltsSuccess
        )
    }
}
