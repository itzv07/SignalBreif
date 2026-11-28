package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.utils.shareArticle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ArticleRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.UserRepository
import com.example.domain.model.Article
import com.example.ui.components.ArticleCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SignalPulse
import com.example.ui.theme.AccentAI
import com.example.ui.theme.AccentBreaking
import com.example.ui.theme.AccentImportant
import com.example.ui.theme.AccentProduct
import com.example.ui.theme.AccentResearch
import com.example.ui.theme.AccentStartups
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.SignalOrangeContainer
import com.example.ui.theme.SurfaceDark
import com.example.ui.viewmodel.NewsBriefingViewModel

@Composable
fun HomeScreen(
    articleRepository: ArticleRepository,
    userRepository: UserRepository,
    notificationRepository: NotificationRepository,
    newsBriefingViewModel: NewsBriefingViewModel,
    onArticleClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAskAI: ((prompt: String, context: String) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val profile by userRepository.userProfile.collectAsState()
    val articles by articleRepository.observeAllArticles().collectAsState(initial = emptyList())
    val unreadNotifsCount by notificationRepository.observeUnreadCount().collectAsState(initial = 0)

    var briefingMode by remember { androidx.compose.runtime.mutableIntStateOf(0) } // 0: AI Briefings, 1: Curated Radar
    var isRefreshing by remember { mutableStateOf(false) }
    var newStoriesBannerVisible by remember { mutableStateOf(false) }

    val breakingArticles = remember(articles) { articles.filter { it.isBreaking } }
    val todayImportantArticles = remember(articles) {
        articles.filter { it.isTodayImportant && !it.isBreaking }
    }
    val aiArticles = remember(articles) {
        articles.filter { it.category.equals("AI", ignoreCase = true) && !it.isBreaking && !it.isTodayImportant }
    }
    val productArticles = remember(articles) {
        articles.filter { it.category.equals("Product", ignoreCase = true) && !it.isBreaking && !it.isTodayImportant }
    }
    val startupArticles = remember(articles) {
        articles.filter { it.category.equals("Startups", ignoreCase = true) && !it.isBreaking && !it.isTodayImportant }
    }
    val researchArticles = remember(articles) {
        articles.filter { it.category.equals("Research", ignoreCase = true) && !it.isBreaking && !it.isTodayImportant }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Good morning, ${profile.displayName} 👋",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "SignalBrief · Wednesday, October 7, 2026",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Notification bell
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("notification_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifsCount > 0) {
                                        Badge(containerColor = AccentBreaking) {
                                            Text("$unreadNotifsCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary
                                )
                            }
                        }

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SignalOrangeContainer)
                                .border(1.dp, SignalOrange.copy(alpha = 0.4f), CircleShape)
                                .clickable(onClick = onProfileClick)
                                .testTag("profile_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = SignalOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Earshot Segmented Toggle: AI Briefings vs Curated Radar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceDark)
                        .border(1.dp, com.example.ui.theme.GlassBorder, RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (briefingMode == 0) SignalOrange else Color.Transparent)
                            .clickable { briefingMode = 0 }
                            .padding(vertical = 8.dp)
                            .testTag("tab_ai_briefings"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (briefingMode == 0) Color.White else TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Briefings",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (briefingMode == 0) Color.White else TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (briefingMode == 1) SignalOrange else Color.Transparent)
                            .clickable { briefingMode = 1 }
                            .padding(vertical = 8.dp)
                            .testTag("tab_curated_radar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (briefingMode == 1) Color.White else TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Curated Radar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (briefingMode == 1) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body Switch
            if (briefingMode == 0) {
                GeneratedBriefingsScreen(
                    viewModel = newsBriefingViewModel,
                    onAskAI = onAskAI,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                        .testTag("home_briefing_list")
                ) {
            // Header: Greeting, Date & Profile Avatar
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Good morning, ${profile.displayName} 👋",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your AI & Product Brief · Wednesday, October 7, 2026",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Notification bell
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("notification_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifsCount > 0) {
                                        Badge(containerColor = AccentBreaking) {
                                            Text("$unreadNotifsCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary
                                )
                            }
                        }

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SignalCyan.copy(alpha = 0.2f))
                                .clickable(onClick = onProfileClick)
                                .testTag("profile_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = SignalCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Intelligence Executive Pill
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = SurfaceCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SignalPulse(size = 18.dp, color = SignalCyan)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${articles.size} stories curated · ~${articles.take(5).sumOf { it.readTimeMinutes }} min read",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    isRefreshing = true
                                    coroutineScope.launch {
                                        articleRepository.refreshArticles()
                                        delay(800)
                                        isRefreshing = false
                                        newStoriesBannerVisible = false
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = SignalCyan,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = SignalCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isRefreshing) "Refreshing..." else "Sync",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SignalCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Optional "New Stories Available" Banner
            item {
                AnimatedVisibility(
                    visible = newStoriesBannerVisible,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SignalCyan.copy(alpha = 0.2f))
                            .clickable {
                                coroutineScope.launch {
                                    articleRepository.refreshArticles()
                                    newStoriesBannerVisible = false
                                }
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⚡ 4 new intelligence briefings ready · Tap to update",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = SignalCyan
                        )
                    }
                }
            }

            // Section 1: 🔥 BREAKING
            if (breakingArticles.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "🔥 BREAKING",
                        badgeText = "HIGH SIGNAL",
                        badgeColor = AccentBreaking
                    )
                }
                items(breakingArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Section 2: ⭐ TODAY'S IMPORTANT
            if (todayImportantArticles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "⭐ TODAY'S IMPORTANT",
                        badgeText = "MUST READ",
                        badgeColor = AccentImportant
                    )
                }
                items(todayImportantArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Section 3: 🤖 AI
            if (aiArticles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "🤖 ARTIFICIAL INTELLIGENCE",
                        badgeColor = AccentAI
                    )
                }
                items(aiArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Section 4: 📦 PRODUCT
            if (productArticles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "📦 PRODUCT & MONETIZATION",
                        badgeColor = AccentProduct
                    )
                }
                items(productArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Section 5: 🚀 STARTUPS
            if (startupArticles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "🚀 STARTUPS & VENTURE",
                        badgeColor = AccentStartups
                    )
                }
                items(startupArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Section 6: 🧠 RESEARCH
            if (researchArticles.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "🧠 RESEARCH & ADVANCEMENTS",
                        badgeColor = AccentResearch
                    )
                }
                items(researchArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onSaveToggle = {
                            coroutineScope.launch { articleRepository.toggleSave(article) }
                        },
                        onShare = { shareArticle(context, article) },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            // Bottom Spacing for navigation bar
            item {
                Spacer(modifier = Modifier.height(88.dp))
            }
        }
    }
}
}
}


