package com.example.data.repository

import com.example.data.db.IeltsDao
import com.example.data.models.CourseProgress
import com.example.data.models.TestResult
import com.example.data.models.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class IeltsRepository(private val dao: IeltsDao) {

    val allTestResults: Flow<List<TestResult>> = dao.getAllTestResultsFlow()
    val allCourseProgress: Flow<List<CourseProgress>> = dao.getAllCourseProgressFlow()
    val userStats: Flow<UserStats?> = dao.getUserStatsFlow()

    suspend fun insertTestResult(result: TestResult) {
        dao.insertTestResult(result)
    }

    suspend fun updateCourseProgress(courseId: String, progressPercent: Int, isEnrolled: Boolean) {
        dao.updateCourseProgress(courseId, progressPercent, isEnrolled)
    }

    suspend fun addXp(xp: Int) {
        dao.addXp(xp)
    }

    suspend fun incrementStreak() {
        dao.incrementStreak()
    }

    suspend fun initializeDataIfNeeded() {
        // Prepopulate course data if none exists
        val existingCourses = dao.getAllCourseProgressFlow().firstOrNull()
        if (existingCourses.isNullOrEmpty()) {
            val initialCourses = listOf(
                CourseProgress(
                    courseId = "c1",
                    title = "Band 8.0 Speaking Intensive",
                    category = "Speaking",
                    instructor = "Dr. Adrian Vance",
                    difficulty = "Intermediate",
                    duration = "12 hours",
                    lessonsCount = 24,
                    progressPercent = 35,
                    isEnrolled = true
                ),
                CourseProgress(
                    courseId = "c2",
                    title = "Academic Writing Task 2 Masterclass",
                    category = "Writing",
                    instructor = "Emma Radcliffe (Ex-Examiner)",
                    difficulty = "Advanced",
                    duration = "8 hours",
                    lessonsCount = 15,
                    progressPercent = 0,
                    isEnrolled = false
                ),
                CourseProgress(
                    courseId = "c3",
                    title = "Speed Reading & Scanning Strategy",
                    category = "Reading",
                    instructor = "Prof. Marcus Brody",
                    difficulty = "Beginner",
                    duration = "6 hours",
                    lessonsCount = 10,
                    progressPercent = 100,
                    isEnrolled = true
                ),
                CourseProgress(
                    courseId = "c4",
                    title = "Active Listening & Distractor Defense",
                    category = "Listening",
                    instructor = "Sarah Jenkins",
                    difficulty = "Intermediate",
                    duration = "7 hours",
                    lessonsCount = 12,
                    progressPercent = 50,
                    isEnrolled = true
                ),
                CourseProgress(
                    courseId = "c5",
                    title = "High-Scoring Collocations & Idioms",
                    category = "Vocabulary",
                    instructor = "Liam Fletcher",
                    difficulty = "Intermediate",
                    duration = "10 hours",
                    lessonsCount = 20,
                    progressPercent = 15,
                    isEnrolled = true
                ),
                CourseProgress(
                    courseId = "c6",
                    title = "Complex Structures & Cohesion",
                    category = "Grammar",
                    instructor = "Emma Radcliffe (Ex-Examiner)",
                    difficulty = "Advanced",
                    duration = "5 hours",
                    lessonsCount = 8,
                    progressPercent = 0,
                    isEnrolled = false
                )
            )
            dao.insertCourseProgress(initialCourses)
        }

        // Prepopulate initial user stats
        val existingStats = dao.getUserStatsFlow().firstOrNull()
        if (existingStats == null) {
            dao.insertUserStats(
                UserStats(
                    id = 1,
                    dailyStreak = 5,
                    totalXp = 1450,
                    level = 5,
                    leaderboardPosition = 12,
                    completedChallengesCount = 6
                )
            )
        }
    }
}
