package com.example.data.db

import androidx.room.*
import com.example.data.models.CourseProgress
import com.example.data.models.TestResult
import com.example.data.models.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface IeltsDao {
    @Query("SELECT * FROM test_results ORDER BY timestamp DESC")
    fun getAllTestResultsFlow(): Flow<List<TestResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResult(result: TestResult)

    @Query("SELECT * FROM course_progress")
    fun getAllCourseProgressFlow(): Flow<List<CourseProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourseProgress(progressList: List<CourseProgress>)

    @Query("UPDATE course_progress SET progressPercent = :progress, isEnrolled = :isEnrolled WHERE courseId = :courseId")
    suspend fun updateCourseProgress(courseId: String, progress: Int, isEnrolled: Boolean)

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Query("UPDATE user_stats SET totalXp = totalXp + :xpToAdd WHERE id = 1")
    suspend fun addXp(xpToAdd: Int)

    @Query("UPDATE user_stats SET dailyStreak = dailyStreak + 1 WHERE id = 1")
    suspend fun incrementStreak()
}

@Database(entities = [TestResult::class, CourseProgress::class, UserStats::class], version = 1, exportSchema = false)
abstract class IeltsDatabase : RoomDatabase() {
    abstract fun ieltsDao(): IeltsDao
}
