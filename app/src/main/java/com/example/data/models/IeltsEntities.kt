package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_results")
data class TestResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Speaking", "Writing", "Reading", "Listening"
    val timestamp: Long = System.currentTimeMillis(),
    val estimatedBand: Double, // e.g. 7.5
    val durationSeconds: Int = 0,
    val originalText: String = "", // Speech text or Essay text
    val feedbackJson: String = "", // Breakdown feedback from Gemini
    val improvedText: String = "" // Suggested rewrite or feedback essay
)

@Entity(tableName = "course_progress")
data class CourseProgress(
    @PrimaryKey val courseId: String,
    val title: String,
    val category: String, // "Speaking", "Writing", "Reading", "Listening", "Vocabulary", "Grammar"
    val instructor: String,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val duration: String,
    val lessonsCount: Int,
    val progressPercent: Int = 0,
    val isEnrolled: Boolean = false
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Single-row entity for easy tracking
    val dailyStreak: Int = 3,
    val totalXp: Int = 1250,
    val level: Int = 4,
    val leaderboardPosition: Int = 14,
    val completedChallengesCount: Int = 8,
    val lastActiveTime: Long = System.currentTimeMillis()
)
