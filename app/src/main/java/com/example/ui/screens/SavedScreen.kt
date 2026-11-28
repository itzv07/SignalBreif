package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.local.entity.UserBriefingEntity
import com.example.data.repository.ArticleRepository
import com.example.data.repository.UserBriefingRepository
import com.example.ui.components.ArticleCard
import com.example.ui.components.GlassCard
import com.example.utils.shareArticle
import com.example.ui.theme.AccentBreaking
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SignalIndigo
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhyReadBackground
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedScreen(
    articleRepository: ArticleRepository,
    userBriefingRepository: UserBriefingRepository,
    onArticleClick: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Saved, 1: My Briefings, 2: Read Later

    val savedArticles by articleRepository.observeSavedArticles().collectAsState(initial = emptyList())
    val readLaterArticles by articleRepository.observeReadLaterArticles().collectAsState(initial = emptyList())
    val userBriefings by userBriefingRepository.getAllBriefings().collectAsState(initial = emptyList())

    // Dialog state for Creating / Editing User Briefings
    var showBriefingDialog by remember { mutableStateOf(false) }
    var editingBriefing by remember { mutableStateOf<UserBriefingEntity?>(null) }
    var briefingToDelete by remember { mutableStateOf<UserBriefingEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Briefing Vault",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Saved stories and user-authored executive briefings.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                if (selectedTab == 1) {
                    Button(
                        onClick = {
                            editingBriefing = null
                            showBriefingDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.SignalOrange),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("create_briefing_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "New Brief",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = com.example.ui.theme.SignalOrange,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = com.example.ui.theme.SignalOrange
                    )
                },
                divider = { Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(GlassBorder)) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Saved (${savedArticles.size})",
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 0) com.example.ui.theme.SignalOrange else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "My Briefings (${userBriefings.size})",
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 1) com.example.ui.theme.SignalOrange else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            text = "Read Later (${readLaterArticles.size})",
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 2) com.example.ui.theme.SignalOrange else TextSecondary
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    // Saved Stories Tab
                    if (savedArticles.isEmpty()) {
                        EmptyVaultState("Nothing saved yet.", "Save stories from your briefing to revisit or reference later.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(savedArticles, key = { it.id }) { article ->
                                ArticleCard(
                                    article = article,
                                    onClick = { onArticleClick(article.id) },
                                    onSaveToggle = {
                                        coroutineScope.launch { articleRepository.toggleSave(article) }
                                    },
                                    onShare = { shareArticle(context, article) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(88.dp)) }
                        }
                    }
                }
                1 -> {
                    // User-Generated Briefings Tab (CRUD)
                    if (userBriefings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 70.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    tint = SignalCyan,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No user briefings created yet.",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Create your own structured executive intelligence notes.",
                                    fontSize = 13.sp,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        editingBriefing = null
                                        showBriefingDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalCyan),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Create First Briefing", color = Color(0xFF030712), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(userBriefings, key = { it.id }) { briefing ->
                                UserBriefingCard(
                                    briefing = briefing,
                                    onTogglePin = {
                                        coroutineScope.launch {
                                            userBriefingRepository.togglePin(briefing.id, briefing.isPinned)
                                        }
                                    },
                                    onEdit = {
                                        editingBriefing = briefing
                                        showBriefingDialog = true
                                    },
                                    onDelete = {
                                        briefingToDelete = briefing
                                    }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(88.dp)) }
                        }
                    }
                }
                2 -> {
                    // Read Later Queue Tab
                    if (readLaterArticles.isEmpty()) {
                        EmptyVaultState("No stories in queue.", "Mark stories as 'Read Later' to review when you have time.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(readLaterArticles, key = { it.id }) { article ->
                                ArticleCard(
                                    article = article,
                                    onClick = { onArticleClick(article.id) },
                                    onSaveToggle = {
                                        coroutineScope.launch { articleRepository.toggleSave(article) }
                                    },
                                    onShare = { shareArticle(context, article) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(88.dp)) }
                        }
                    }
                }
            }
        }

        // Dialog for Creating / Editing User Briefings
        if (showBriefingDialog) {
            BriefingEditDialog(
                initialBriefing = editingBriefing,
                onDismiss = {
                    showBriefingDialog = false
                    editingBriefing = null
                },
                onSave = { title, topic, summary, whyItMatters, takeaways, sourceNotes ->
                    coroutineScope.launch {
                        if (editingBriefing != null) {
                            val updated = editingBriefing!!.copy(
                                title = title,
                                topic = topic,
                                summary = summary,
                                whyItMatters = whyItMatters,
                                keyTakeaways = takeaways,
                                sourceNotes = sourceNotes,
                                updatedAt = System.currentTimeMillis()
                            )
                            userBriefingRepository.updateBriefing(updated)
                        } else {
                            userBriefingRepository.createBriefing(
                                title = title,
                                topic = topic,
                                summary = summary,
                                whyItMatters = whyItMatters,
                                keyTakeaways = takeaways,
                                sourceNotes = sourceNotes
                            )
                        }
                        showBriefingDialog = false
                        editingBriefing = null
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (briefingToDelete != null) {
            AlertDialog(
                onDismissRequest = { briefingToDelete = null },
                title = { Text("Delete Briefing?", color = TextPrimary) },
                text = {
                    Text(
                        "Are you sure you want to permanently delete \"${briefingToDelete?.title}\"? This action cannot be undone.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val target = briefingToDelete
                            if (target != null) {
                                coroutineScope.launch {
                                    userBriefingRepository.deleteBriefing(target)
                                    briefingToDelete = null
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBreaking)
                    ) {
                        Text("Delete", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { briefingToDelete = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceCard
            )
        }
    }
}

@Composable
private fun UserBriefingCard(
    briefing: UserBriefingEntity,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val formattedDate = remember(briefing.updatedAt) { dateFormat.format(Date(briefing.updatedAt)) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("user_briefing_card_${briefing.id}"),
        backgroundColor = SurfaceCard,
        borderColor = if (briefing.isPinned) SignalCyan.copy(alpha = 0.5f) else GlassBorder,
        borderWidth = if (briefing.isPinned) 1.5.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Topic badge, Pinned indicator, and Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SignalIndigo.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = briefing.topic.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SignalIndigo,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (briefing.isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SignalCyan.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "PINNED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SignalCyan
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (briefing.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin",
                            tint = if (briefing.isPinned) SignalCyan else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = AccentBreaking,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = briefing.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Why it matters section
            if (briefing.whyItMatters.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WhyReadBackground)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column {
                        Text(
                            text = "Why it matters:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SignalCyan
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = briefing.whyItMatters,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextPrimary.copy(alpha = 0.95f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Summary
            Text(
                text = briefing.summary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary
            )

            // Key Takeaways
            if (briefing.keyTakeaways.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    briefing.keyTakeaways.forEach { point ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(SignalCyan)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = point,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Footer: Date and Notes
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Updated: $formattedDate",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                if (briefing.sourceNotes.isNotBlank()) {
                    Text(
                        text = briefing.sourceNotes,
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyVaultState(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 70.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun BriefingEditDialog(
    initialBriefing: UserBriefingEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, topic: String, summary: String, whyItMatters: String, takeaways: List<String>, sourceNotes: String) -> Unit
) {
    var title by remember { mutableStateOf(initialBriefing?.title ?: "") }
    var topic by remember { mutableStateOf(initialBriefing?.topic ?: "AI & Architecture") }
    var summary by remember { mutableStateOf(initialBriefing?.summary ?: "") }
    var whyItMatters by remember { mutableStateOf(initialBriefing?.whyItMatters ?: "") }
    var takeawaysText by remember {
        mutableStateOf(initialBriefing?.keyTakeaways?.joinToString("\n") ?: "")
    }
    var sourceNotes by remember { mutableStateOf(initialBriefing?.sourceNotes ?: "") }

    val isEditMode = initialBriefing != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) "Edit Intelligence Briefing" else "Create News Intelligence Briefing",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Briefing Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic / Domain") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = whyItMatters,
                    onValueChange = { whyItMatters = it },
                    label = { Text("Why It Matters (Executive Impact)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Summary / Synthesis") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = takeawaysText,
                    onValueChange = { takeawaysText = it },
                    label = { Text("Key Takeaways (one per line)") },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sourceNotes,
                    onValueChange = { sourceNotes = it },
                    label = { Text("Source Notes / Attribution") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val takeaways = takeawaysText.lines().map { it.trim() }.filter { it.isNotBlank() }
                        onSave(title, topic, summary, whyItMatters, takeaways, sourceNotes)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SignalCyan)
            ) {
                Text(
                    text = if (isEditMode) "Save Changes" else "Create Briefing",
                    color = Color(0xFF030712),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = SurfaceCard
    )
}
