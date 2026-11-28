package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.gemini.GeminiClient
import com.example.data.repository.ArticleRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.UserBriefingRepository
import com.example.data.repository.UserRepository
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

sealed class Screen {
    object Main : Screen()
    data class ArticleDetail(val articleId: String) : Screen()
    object Notifications : Screen()
    object Settings : Screen()
}

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun MainScreen(
    articleRepository: ArticleRepository,
    userRepository: UserRepository,
    notificationRepository: NotificationRepository,
    userBriefingRepository: UserBriefingRepository,
    geminiClient: GeminiClient,
    onSignOut: () -> Unit
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Main) }
    var selectedBottomNav by remember { mutableIntStateOf(0) }

    // Chatbot prompt forwarding
    var assistantInitialPrompt by remember { mutableStateOf<String?>(null) }
    var assistantInitialContext by remember { mutableStateOf<String?>(null) }

    val navItems = listOf(
        BottomNavItem("Briefing", Icons.Default.Home, "nav_briefing"),
        BottomNavItem("Discover", Icons.Default.Explore, "nav_discover"),
        BottomNavItem("Vault", Icons.Default.Bookmark, "nav_vault"),
        BottomNavItem("Interests", Icons.Default.Tune, "nav_interests"),
        BottomNavItem("Assistant", Icons.Default.AutoAwesome, "nav_assistant")
    )

    val newsBriefingViewModel = remember {
        com.example.ui.viewmodel.NewsBriefingViewModel(
            geminiClient = geminiClient,
            userBriefingRepository = userBriefingRepository,
            userRepository = userRepository
        )
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_navigation"
    ) { screen ->
        when (screen) {
            is Screen.ArticleDetail -> {
                ArticleDetailScreen(
                    articleId = screen.articleId,
                    articleRepository = articleRepository,
                    geminiClient = geminiClient,
                    onBack = { currentScreen = Screen.Main },
                    onAskAI = { prompt, context ->
                        assistantInitialPrompt = prompt
                        assistantInitialContext = context
                        selectedBottomNav = 4 // switch to assistant
                        currentScreen = Screen.Main
                    }
                )
            }
            is Screen.Notifications -> {
                NotificationsScreen(
                    notificationRepository = notificationRepository,
                    onBack = { currentScreen = Screen.Main },
                    onArticleClick = { id ->
                        currentScreen = Screen.ArticleDetail(id)
                    }
                )
            }
            is Screen.Settings -> {
                SettingsScreen(
                    userRepository = userRepository,
                    onBack = { currentScreen = Screen.Main },
                    onManageTopics = {
                        selectedBottomNav = 3 // switch to topics tab
                        currentScreen = Screen.Main
                    },
                    onSignOut = onSignOut
                )
            }
            is Screen.Main -> {
                Scaffold(
                    containerColor = BackgroundDark,
                    bottomBar = {
                        NavigationBar(
                            containerColor = SurfaceCard,
                            tonalElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                .testTag("main_bottom_nav_bar")
                        ) {
                            navItems.forEachIndexed { index, item ->
                                val isSelected = selectedBottomNav == index
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedBottomNav = index },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.title,
                                            tint = if (isSelected) com.example.ui.theme.SignalOrange else TextMuted
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.title,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) com.example.ui.theme.SignalOrange else TextMuted
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = com.example.ui.theme.SignalOrangeContainer
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (selectedBottomNav) {
                            0 -> HomeScreen(
                                articleRepository = articleRepository,
                                userRepository = userRepository,
                                notificationRepository = notificationRepository,
                                newsBriefingViewModel = newsBriefingViewModel,
                                onArticleClick = { id -> currentScreen = Screen.ArticleDetail(id) },
                                onNotificationsClick = { currentScreen = Screen.Notifications },
                                onProfileClick = { currentScreen = Screen.Settings },
                                onAskAI = { prompt, context ->
                                    assistantInitialPrompt = prompt
                                    assistantInitialContext = context
                                    selectedBottomNav = 4 // switch to assistant
                                }
                            )
                            1 -> DiscoverScreen(
                                articleRepository = articleRepository,
                                onArticleClick = { id -> currentScreen = Screen.ArticleDetail(id) }
                            )
                            2 -> SavedScreen(
                                articleRepository = articleRepository,
                                userBriefingRepository = userBriefingRepository,
                                onArticleClick = { id -> currentScreen = Screen.ArticleDetail(id) }
                            )
                            3 -> TopicsScreen(
                                userRepository = userRepository
                            )
                            4 -> AssistantScreen(
                                geminiClient = geminiClient,
                                initialPrompt = assistantInitialPrompt,
                                initialContext = assistantInitialContext
                            )
                        }
                    }
                }
            }
        }
    }
}
