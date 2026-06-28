package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.data.db.IeltsDatabase
import com.example.data.models.TestResult
import com.example.data.repository.IeltsRepository
import com.example.ui.IeltsViewModel
import com.example.ui.IeltsViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            IeltsDatabase::class.java, "ielts_core_db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository by lazy {
        IeltsRepository(database.ieltsDao())
    }

    private val viewModel: IeltsViewModel by viewModels {
        IeltsViewModelFactory(repository, application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScaffold(viewModel)
            }
        }
    }
}

@Composable
fun MainAppScaffold(viewModel: IeltsViewModel) {
    val navController = rememberNavController()
    val isDark = isSystemInDarkTheme()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Collect Room Flows
    val stats by viewModel.userStats.collectAsStateWithLifecycle()
    val testResults by viewModel.allTestResults.collectAsStateWithLifecycle()
    val courses by viewModel.allCourseProgress.collectAsStateWithLifecycle()

    // Gemini states
    val isAnalyzingWriting by viewModel.isAnalyzingWriting.collectAsStateWithLifecycle()
    val lastWritingResult by viewModel.lastWritingResult.collectAsStateWithLifecycle()
    val writingError by viewModel.writingError.collectAsStateWithLifecycle()

    val isEvaluatingSpeaking by viewModel.isEvaluatingSpeaking.collectAsStateWithLifecycle()
    val lastSpeakingResult by viewModel.lastSpeakingResult.collectAsStateWithLifecycle()
    val speakingError by viewModel.speakingError.collectAsStateWithLifecycle()

    var activeDetailedResultDetail by remember { mutableStateOf<TestResult?>(null) }

    // Bottom Navigation destinations
    val bottomNavRoutes = listOf("dashboard", "courses", "practice", "leaderboard", "pricing")
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_scaffold"),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = if (isDark) IeltsDarkSurface else Color.White,
                    contentColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "dashboard",
                        onClick = { navController.navigate("dashboard") { popUpTo("dashboard") { inclusive = false } } },
                        icon = { Icon(imageVector = if (currentRoute == "dashboard") Icons.Filled.Dashboard else Icons.Outlined.Dashboard, contentDescription = "Home") },
                        label = { Text("Home", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedTextColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            indicatorColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "courses",
                        onClick = { navController.navigate("courses") { popUpTo("dashboard") } },
                        icon = { Icon(imageVector = if (currentRoute == "courses") Icons.Filled.School else Icons.Outlined.School, contentDescription = "Courses") },
                        label = { Text("Courses", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedTextColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            indicatorColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "practice",
                        onClick = { navController.navigate("practice") { popUpTo("dashboard") } },
                        icon = { Icon(imageVector = if (currentRoute == "practice") Icons.Filled.Assignment else Icons.Outlined.Assignment, contentDescription = "Practice") },
                        label = { Text("Practice", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedTextColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            indicatorColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "leaderboard",
                        onClick = { navController.navigate("leaderboard") { popUpTo("dashboard") } },
                        icon = { Icon(imageVector = if (currentRoute == "leaderboard") Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents, contentDescription = "Leaderboard") },
                        label = { Text("Ranks", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedTextColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            indicatorColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "pricing",
                        onClick = { navController.navigate("pricing") { popUpTo("dashboard") } },
                        icon = { Icon(imageVector = if (currentRoute == "pricing") Icons.Filled.Stars else Icons.Outlined.Stars, contentDescription = "Pricing") },
                        label = { Text("Premium", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            selectedTextColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                            indicatorColor = (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "landing",
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable("landing") {
                LandingScreen(
                    onGetStarted = { navController.navigate("dashboard") { popUpTo("landing") { inclusive = true } } },
                    onExploreCourses = { navController.navigate("courses") }
                )
            }

            composable("dashboard") {
                DashboardScreen(
                    userStats = stats,
                    testResults = testResults,
                    onCompleteDailyChallenge = { viewModel.completeChallenge() },
                    onNavigateToPractice = { navController.navigate("practice") },
                    onNavigateToCourses = { navController.navigate("courses") },
                    onViewTestResult = { activeDetailedResultDetail = it }
                )
            }

            composable("courses") {
                CoursesScreen(
                    courses = courses,
                    onEnrollCourse = { viewModel.enrollInCourse(it) },
                    onStudyCourse = { courseId, nextProgress -> viewModel.updateCourseProgress(courseId, nextProgress) }
                )
            }

            composable("practice") {
                PracticeScreen(
                    onNavigateToSpeaking = { navController.navigate("speaking") },
                    onNavigateToWriting = { navController.navigate("writing") },
                    onAddMockTestResult = { result ->
                        viewModel.insertTestResultAndReward(result)
                    }
                )
            }

            composable("speaking") {
                SpeakingPracticeScreen(
                    isEvaluating = isEvaluatingSpeaking,
                    lastResult = lastSpeakingResult,
                    speakingError = speakingError,
                    onEvaluateSpeech = { topic, transcript -> viewModel.evaluateSpeech(topic, transcript) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("writing") {
                WritingPracticeScreen(
                    isAnalyzing = isAnalyzingWriting,
                    lastResult = lastWritingResult,
                    writingError = writingError,
                    onCheckEssay = { topic, essay -> viewModel.checkEssay(topic, essay) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("leaderboard") {
                LeaderboardScreen(
                    userStats = stats,
                    onCompleteWeeklyChallenge = { viewModel.claimWeeklyChallengeReward() }
                )
            }

            composable("pricing") {
                PricingScreen()
            }
        }

        // Detailed overlay modal to read completed AI feedback reviews from history
        activeDetailedResultDetail?.let { detail ->
            AlertDialog(
                onDismissRequest = { activeDetailedResultDetail = null },
                confirmButton = {
                    Button(onClick = { activeDetailedResultDetail = null }) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                },
                title = {
                    Text(
                        text = "Practice History Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (isDark) Color.White else IeltsTextPrimary
                    )
                },
                text = {
                    Box(modifier = Modifier.heightIn(max = 400.dp)) {
                        if (detail.category == "Speaking") {
                            SpeakingFeedbackResultWidget(result = detail, isDark = isDark)
                        } else if (detail.category == "Writing") {
                            Column(modifier = androidx.compose.foundation.rememberScrollState().let { Modifier.verticalScroll(it) }) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isDark) IeltsDarkSurface else Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("ESTIMATED BAND SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary)
                                        Text("Band ${detail.estimatedBand}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = IeltsPrimary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Diagnostic Checklist:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                EssayDiagnosticFeedback(result = detail, isDark = isDark)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Perfected Rewrite Model:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                EssayModelRewrite(result = detail, isDark = isDark)
                            }
                        } else {
                            // Reading / Listening simple details
                            Column {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isDark) IeltsDarkSurface else Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("ESTIMATED BAND SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary)
                                        Text("Band ${detail.estimatedBand}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = IeltsPrimary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(detail.originalText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(detail.improvedText, fontSize = 13.sp, color = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary)
                            }
                        }
                    }
                },
                containerColor = if (isDark) IeltsDarkSurface else Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}
