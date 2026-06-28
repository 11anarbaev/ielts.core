package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.models.CourseProgress
import com.example.ui.theme.*

@Composable
fun CoursesScreen(
    courses: List<CourseProgress>,
    onEnrollCourse: (String) -> Unit,
    onStudyCourse: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var selectedCategory by remember { mutableStateOf("All") }
    var activeStudyCourseId by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "Speaking", "Writing", "Reading", "Listening", "Vocabulary", "Grammar")

    val filteredCourses = if (selectedCategory == "All") {
        courses
    } else {
        courses.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(
                    text = "Interactive Modules",
                    fontSize = 14.sp,
                    color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "IELTS Preparation Courses",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }

            // Categories Filter Bar
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = if (isDark) IeltsDarkSurface else Color.White,
                            labelColor = textSecondary
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            // Courses List
            if (filteredCourses.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inbox,
                        contentDescription = "No courses found",
                        tint = textSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No courses available in this category",
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "We are continuously expanding our curriculum. Check back soon!",
                        color = textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredCourses) { course ->
                        CourseItemCard(
                            course = course,
                            isDark = isDark,
                            onEnroll = { onEnrollCourse(course.courseId) },
                            onResume = { activeStudyCourseId = course.courseId }
                        )
                    }
                }
            }
        }

        // Simulating Course Study Mode with a micro-lesson dialog
        activeStudyCourseId?.let { courseId ->
            val activeCourse = courses.find { it.courseId == courseId }
            if (activeCourse != null) {
                MicroLessonDialog(
                    course = activeCourse,
                    isDark = isDark,
                    onDismiss = { activeStudyCourseId = null },
                    onCompleteLesson = { xpAdded ->
                        val nextProgress = minOf(100, activeCourse.progressPercent + 20)
                        onStudyCourse(courseId, nextProgress)
                        activeStudyCourseId = null
                    }
                )
            }
        }
    }
}

@Composable
fun CourseItemCard(
    course: CourseProgress,
    isDark: Boolean,
    onEnroll: () -> Unit,
    onResume: () -> Unit
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    val categoryColor = when (course.category) {
        "Speaking" -> IeltsPrimary
        "Writing" -> IeltsSecondary
        "Listening" -> IeltsSuccess
        "Reading" -> IeltsDarkPrimary
        "Vocabulary" -> IeltsWarning
        else -> IeltsDanger
    }

    val thumbnailBrush = Brush.linearGradient(
        colors = listOf(categoryColor.copy(alpha = 0.8f), categoryColor.copy(alpha = 0.3f))
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Course Thumbnail Simulation
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(thumbnailBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = course.category.take(4).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                }

                // Course Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(
                            containerColor = categoryColor.copy(alpha = 0.15f),
                            contentColor = categoryColor
                        ) {
                            Text(
                                text = course.category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = course.difficulty,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = course.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Instructor: ${course.instructor}",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Duration & Lessons Count Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Duration",
                            tint = textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(course.duration, fontSize = 12.sp, color = textSecondary)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = "Lessons Count",
                            tint = textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${course.lessonsCount} lessons", fontSize = 12.sp, color = textSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons / Progress Bars
            if (course.isEnrolled) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (course.progressPercent == 100) "Completed" else "Course Progress",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (course.progressPercent == 100) IeltsSuccess else textSecondary
                        )
                        Text(
                            text = "${course.progressPercent}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = course.progressPercent / 100f,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = categoryColor,
                            trackColor = categoryColor.copy(alpha = 0.15f)
                        )
                        if (course.progressPercent < 100) {
                            Button(
                                onClick = onResume,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = categoryColor),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("resume_course_button")
                            ) {
                                Text("Resume", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = IeltsSuccess,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = onEnroll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .testTag("enroll_course_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = categoryColor)
                ) {
                    Text("Enroll Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun MicroLessonDialog(
    course: CourseProgress,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onCompleteLesson: (Int) -> Unit
) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onCompleteLesson(25) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Complete Lesson (+25 XP)", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = textSecondary)
            }
        },
        title = {
            Text(
                text = "Lesson in Progress",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = course.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "This lesson focuses on the key band parameters examiners use to grade candidates. Read the following core strategy:\n\n" +
                            "1. Keep answers structured and flowing naturally without unnecessary pausing.\n" +
                            "2. Expand on your ideas by introducing relevant examples and comparing scenarios.\n" +
                            "3. Incorporate high-quality vocabulary collocations dynamically.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = textSecondary
                )
            }
        },
        containerColor = if (isDark) IeltsDarkSurface else Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}
