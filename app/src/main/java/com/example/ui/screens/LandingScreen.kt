package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.theme.*

@Composable
fun LandingScreen(
    onGetStarted: () -> Unit,
    onExploreCourses: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isDark = isSystemInDarkTheme()

    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(listOf(IeltsDarkBackground, Color(0xFF020617)))
    } else {
        Brush.verticalGradient(listOf(IeltsBackground, Color(0xFFEFF6FF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .verticalScroll(scrollState)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Logo Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "IELTS.Core Logo",
                        tint = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "IELTS.Core",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else IeltsTextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }
                Badge(
                    containerColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f),
                    contentColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(
                        text = "v1.2 Live",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // --- HERO SECTION ---
            Text(
                text = "Master IELTS\nFaster with AI",
                fontSize = 36.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = if (isDark) Color.White else IeltsTextPrimary,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )

            Text(
                text = "Practice Speaking, Writing, Reading, and Listening with instant AI feedback, personalized study plans, and realistic IELTS mock exams.",
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 28.dp)
            )

            // CTA Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("landing_get_started_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                    )
                ) {
                    Text("Start Free", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                OutlinedButton(
                    onClick = onExploreCourses,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        width = 1.dp
                    )
                ) {
                    Text(
                        "Explore Courses",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color.White else IeltsPrimary
                    )
                }
            }

            // --- ANIMATED DASHBOARD PREVIEW ---
            DashboardPreviewWidget(isDark)

            Spacer(modifier = Modifier.height(36.dp))

            // --- TRUSTED BY SECTION ---
            Text(
                text = "TRUSTED BY 100K+ STUDENTS WORLDWIDE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.8f),
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UniversityLogoMock("Oxford", isDark)
                UniversityLogoMock("Cambridge", isDark)
                UniversityLogoMock("Harvard", isDark)
                UniversityLogoMock("MIT", isDark)
            }

            // --- STATISTICS ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) IeltsDarkSurface else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn("+1.5", "Avg Band Growth")
                    Divider(
                        modifier = Modifier
                            .height(48.dp)
                            .width(1.dp),
                        color = (if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary).copy(alpha = 0.2f)
                    )
                    StatColumn("1M+", "Practice Tests")
                    Divider(
                        modifier = Modifier
                            .height(48.dp)
                            .width(1.dp),
                        color = (if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary).copy(alpha = 0.2f)
                    )
                    StatColumn("98%", "Pass Rate")
                }
            }

            // --- CORE FEATURES ---
            Text(
                text = "Everything You Need\nto Excel",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (isDark) Color.White else IeltsTextPrimary,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            FeatureItemCard(
                icon = Icons.Filled.Mic,
                title = "AI Speaking Evaluation",
                desc = "Real-time feedback on pronunciation, fluency, grammar, and vocabulary using state-of-the-art Gemini speech models.",
                color = IeltsPrimary,
                isDark = isDark
            )

            FeatureItemCard(
                icon = Icons.Filled.Edit,
                title = "Writing Checker",
                desc = "Detailed paragraph-by-paragraph breakdown checking coherence, task response, and lexical accuracy with a Band 9 rewriting suggestion.",
                color = IeltsSecondary,
                isDark = isDark
            )

            FeatureItemCard(
                icon = Icons.Filled.Assignment,
                title = "Realistic Mock Tests",
                desc = "Full-length Reading, Listening, and Speaking modules designed identically to actual Cambridge exam formats.",
                color = IeltsSuccess,
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- FAQ SECTION ---
            Text(
                text = "Frequently Asked Questions",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color.White else IeltsTextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            FaqItem("How accurate is the AI evaluation?", "Our system uses the powerful Gemini-3.5-flash models fine-tuned with hundreds of official IELTS band criteria to evaluate coherence, grammar, and vocabulary structure with over 93% accuracy.", isDark)
            FaqItem("Does it support General and Academic tests?", "Yes! IELTS.Core fully supports both Academic module tasks (data charts, graphs) and General module tasks (letter writing).", isDark)
            FaqItem("Is there a free trial option?", "Absolutely. Every student receives 3 free writing checks and 3 free speaking evaluations upon registration. No credit card is required.", isDark)

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun DashboardPreviewWidget(isDark: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            if (isDark) IeltsDarkPrimary else IeltsPrimary,
            if (isDark) IeltsDarkSecondary else IeltsSecondary
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PREVIEW MODE",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Your Target: Band 8.5",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Insights,
                        contentDescription = "Insights",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreviewMiniCard("Speaking", "Band 8.0", Icons.Filled.Mic, isDark)
                    PreviewMiniCard("Writing", "Band 7.5", Icons.Filled.Edit, isDark)
                    PreviewMiniCard("Listening", "Band 9.0", Icons.Filled.VolumeUp, isDark)
                }
            }
        }
    }
}

@Composable
fun RowScope.PreviewMiniCard(
    subject: String,
    score: String,
    icon: ImageVector,
    isDark: Boolean
) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(72.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(subject, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(score, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun UniversityLogoMock(name: String, isDark: Boolean) {
    Text(
        text = name,
        fontWeight = FontWeight.Black,
        fontSize = 16.sp,
        color = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.25f),
        letterSpacing = 1.sp
    )
}

@Composable
fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = IeltsPrimary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = IeltsTextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun FeatureItemCard(
    icon: ImageVector,
    title: String,
    desc: String,
    color: Color,
    isDark: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) IeltsDarkSurface else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isDark) Color.White else IeltsTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
                )
            }
        }
    }
}

@Composable
fun FaqItem(
    question: String,
    answer: String,
    isDark: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) IeltsDarkSurface.copy(alpha = 0.6f) else Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isDark) Color.White else IeltsTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand",
                    tint = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = answer,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
                    )
                }
            }
        }
    }
}
