package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.UserStats
import com.example.ui.theme.*

@Composable
fun LeaderboardScreen(
    userStats: UserStats?,
    onCompleteWeeklyChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val stats = userStats ?: UserStats()
    var selectedSection by remember { mutableStateOf(0) } // 0: Rankings, 1: Badges, 2: Weekly Challenges

    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    // Static mock list of students for rankings, inserting the user at their dynamic ranking spot
    val mockedStudents = listOf(
        LeaderboardEntry("Emma Radcliffe", 2450, true),
        LeaderboardEntry("Liam Vance", 2100, false),
        LeaderboardEntry("Alex Mercer", 1950, false),
        LeaderboardEntry("You (Dynamic Achiever)", stats.totalXp, false, isCurrentUser = true),
        LeaderboardEntry("Sarah Jenkins", 1400, false),
        LeaderboardEntry("Hiroshi Sato", 1350, false),
        LeaderboardEntry("Elena Petrova", 1200, false),
        LeaderboardEntry("Michael Chang", 1100, false),
        LeaderboardEntry("Sofia Rodriguez", 950, false)
    ).sortedByDescending { it.xp }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Header
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                text = "Gamification Hub",
                fontSize = 14.sp,
                color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Leaderboard & Badges",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        }

        // Section Toggles
        TabRow(
            selectedTabIndex = selectedSection,
            containerColor = Color.Transparent,
            contentColor = if (isDark) IeltsDarkPrimary else IeltsPrimary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
        ) {
            Tab(selected = selectedSection == 0, onClick = { selectedSection = 0 }) {
                Text("Rankings", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = selectedSection == 1, onClick = { selectedSection = 1 }) {
                Text("Badges", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = selectedSection == 2, onClick = { selectedSection = 2 }) {
                Text("Challenges", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (selectedSection) {
                0 -> RankingsTab(mockedStudents, isDark)
                1 -> BadgesTab(stats, isDark)
                2 -> WeeklyChallengesTab(onCompleteWeeklyChallenge, isDark)
            }
        }
    }
}

data class LeaderboardEntry(
    val name: String,
    val xp: Int,
    val isPremium: Boolean,
    val isCurrentUser: Boolean = false
)

@Composable
fun RankingsTab(
    entries: List<LeaderboardEntry>,
    isDark: Boolean
) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Hero podio cards
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Emerald League - Active",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "Top 3 students secure monthly IELTS fee vouchers!",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(IeltsSuccess.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Active League", fontWeight = FontWeight.Bold, color = IeltsSuccess, fontSize = 11.sp)
                    }
                }
            }
        }

        itemsIndexed(entries) { index, student ->
            val rank = index + 1
            val isUser = student.isCurrentUser
            val itemBg = if (isUser) {
                (if (isDark) IeltsDarkPrimary else IeltsPrimary).copy(alpha = 0.12f)
            } else {
                surfaceColor
            }
            val cardBorder = if (isUser) {
                BorderStroke(1.5.dp, if (isDark) IeltsDarkPrimary else IeltsPrimary)
            } else null

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = itemBg),
                border = cardBorder
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Rank Number
                    Text(
                        text = "#$rank",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = when (rank) {
                            1 -> IeltsWarning
                            2 -> Color.Gray
                            3 -> Color(0xFFCD7F32)
                            else -> textSecondary
                        },
                        modifier = Modifier.width(36.dp)
                    )

                    // Avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (rank <= 3) {
                                    IeltsWarning.copy(alpha = 0.2f)
                                } else {
                                    textSecondary.copy(alpha = 0.1f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (rank == 1) Icons.Filled.Stars else Icons.Filled.Person,
                            contentDescription = null,
                            tint = if (rank == 1) IeltsWarning else textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Student Name
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = student.name,
                                fontWeight = if (isUser) FontWeight.ExtraBold else FontWeight.Bold,
                                fontSize = 14.sp,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (student.isPremium) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.Verified, contentDescription = "Premium Student", tint = IeltsPrimary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    // XP Score
                    Text(
                        text = "${student.xp} XP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun BadgesTab(stats: UserStats, isDark: Boolean) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BadgeProgressGridItem(
                title = "Speaking Knight",
                desc = "Unlock by performing an AI speaking test evaluation.",
                unlocked = stats.totalXp >= 1500,
                icon = Icons.Filled.Mic,
                color = IeltsPrimary,
                isDark = isDark
            )
        }

        item {
            BadgeProgressGridItem(
                title = "Grammar Overlord",
                desc = "Unlock by completing 5 advanced syntax lessons.",
                unlocked = stats.totalXp >= 1200,
                icon = Icons.Filled.AutoAwesome,
                color = IeltsSecondary,
                isDark = isDark
            )
        }

        item {
            BadgeProgressGridItem(
                title = "Early Bird Achiever",
                desc = "Unlock by logging into IELTS.Core 3 days consecutively.",
                unlocked = stats.dailyStreak >= 3,
                icon = Icons.Filled.LocalFireDepartment,
                color = IeltsWarning,
                isDark = isDark
            )
        }

        item {
            BadgeProgressGridItem(
                title = "Band 9 Champion",
                desc = "Achieve a perfect score in a reading mock exam.",
                unlocked = false, // Locked for simulation purposes
                icon = Icons.Filled.EmojiEvents,
                color = IeltsSuccess,
                isDark = isDark
            )
        }
    }
}

@Composable
fun BadgeProgressGridItem(
    title: String,
    desc: String,
    unlocked: Boolean,
    icon: ImageVector,
    color: Color,
    isDark: Boolean
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (unlocked) {
                            color.copy(alpha = 0.15f)
                        } else {
                            textSecondary.copy(alpha = 0.1f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (unlocked) color else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (unlocked) textPrimary else textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    color = textSecondary,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (unlocked) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Unlocked", tint = IeltsSuccess, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = textSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun WeeklyChallengesTab(
    onCompleteWeeklyChallenge: () -> Unit,
    isDark: Boolean
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    var challengeDone by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                        Text("Speaking Mastery Challenge", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = textPrimary)
                        Badge(containerColor = IeltsPrimary.copy(alpha = 0.15f), contentColor = IeltsPrimary) {
                            Text("Weekly", modifier = Modifier.padding(4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Practice Speaking evaluations 3 times this week using the AI coach to boost articulation under pressure.",
                        fontSize = 13.sp,
                        color = textSecondary,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!challengeDone) {
                        Button(
                            onClick = {
                                challengeDone = true
                                onCompleteWeeklyChallenge()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) IeltsDarkSecondary else IeltsSecondary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("complete_weekly_challenge_button")
                        ) {
                            Text("Claim Rewards (+150 XP)", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Done", tint = IeltsSuccess)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reward Claimed! 150 XP added.", color = IeltsSuccess, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
