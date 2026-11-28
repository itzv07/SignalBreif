package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.gemini.GeneratedNewsSummary
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.SignalOrangeBorder
import com.example.ui.theme.SignalOrangeContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhyReadBackground
import com.example.ui.viewmodel.NewsBriefingViewModel
import kotlinx.coroutines.delay

@Composable
fun GeneratedBriefingsScreen(
    viewModel: NewsBriefingViewModel,
    onAskAI: ((prompt: String, context: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAddTopicDialog by remember { mutableStateOf(false) }

    // Auto-clear success toast after 3 seconds
    LaunchedEffect(uiState.successToast) {
        if (uiState.successToast != null) {
            delay(3000)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("generated_briefings_scrollable_list"),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
        ) {
            // 1. Earshot Device-Manual Technical Header
            item {
                EarshotHeaderSection(
                    topicsCount = uiState.selectedTopics.size,
                    isLoading = uiState.isLoading,
                    onSynthesize = { viewModel.generateSummaries() }
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            // 2. User-Defined Topics Filter & Selection Strip
            item {
                TopicSelectionStrip(
                    availableTopics = uiState.availableTopics,
                    selectedTopics = uiState.selectedTopics,
                    onToggleTopic = { viewModel.toggleTopic(it) },
                    onAddTopicClick = { showAddTopicDialog = true }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Toast feedback
            if (uiState.successToast != null) {
                item {
                    StatusToastBanner(
                        message = uiState.successToast ?: "",
                        isError = false,
                        onDismiss = { viewModel.clearToast() }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (uiState.errorMessage != null) {
                item {
                    StatusToastBanner(
                        message = uiState.errorMessage ?: "",
                        isError = true,
                        onDismiss = { viewModel.clearToast() }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // 3. Loading Indicator when synthesizing with Gemini
            if (uiState.isLoading) {
                item {
                    LoadingBriefingCard()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // 4. Scrollable List of Briefing Cards
            val displayedSummaries = if (uiState.activeFilterTopic != null) {
                uiState.summaries.filter { it.topic.equals(uiState.activeFilterTopic, ignoreCase = true) }
            } else {
                uiState.summaries
            }

            if (displayedSummaries.isEmpty() && !uiState.isLoading) {
                item {
                    EmptyBriefingsState(onGenerate = { viewModel.generateSummaries() })
                }
            } else {
                itemsIndexed(
                    items = displayedSummaries,
                    key = { index, summary -> "${summary.title}_$index" }
                ) { index, summary ->
                    val isSavedInRoom = uiState.savedTitles.contains(summary.title.trim().lowercase())

                    BriefingCardItem(
                        index = index + 1,
                        totalCount = displayedSummaries.size,
                        summary = summary,
                        isSaved = isSavedInRoom,
                        onSaveToggle = {
                            if (isSavedInRoom) {
                                viewModel.removeSavedBriefingByTitle(summary.title)
                            } else {
                                viewModel.saveBriefingToRoom(summary)
                            }
                        },
                        onShare = {
                            val shareText = "⚡ SignalBrief: ${summary.title}\n\n${summary.summary}\n\nWhy It Matters: ${summary.whyItMatters}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Intelligence Briefing"))
                        },
                        onAskAI = {
                            val prompt = "Provide a deep-dive executive analysis of '${summary.title}'"
                            val articleContext = "${summary.title}\n\n${summary.summary}\n\nWhy it matters: ${summary.whyItMatters}"
                            onAskAI?.invoke(prompt, articleContext)
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // Add Custom Topic Dialog
        if (showAddTopicDialog) {
            AddTopicDialog(
                currentInput = uiState.customTopicInput,
                onInputChange = { viewModel.updateCustomTopicInput(it) },
                onAdd = {
                    viewModel.addCustomTopic()
                    showAddTopicDialog = false
                },
                onDismiss = { showAddTopicDialog = false }
            )
        }
    }
}

/**
 * Technical Header styled after Earshot (refreshed-years-793981.framer.app)
 * Monospace running tape, mono labels, Signal Orange accent
 */
@Composable
private fun EarshotHeaderSection(
    topicsCount: Int,
    isLoading: Boolean,
    onSynthesize: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Monospace tape bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Signal Orange Record/Live Indicator
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isLoading) SignalOrange else SignalOrange.copy(alpha = 0.8f))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "[SIGNAL_INTEL v2.4]",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = SignalOrange
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "• SYS: READY",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextMuted
                )
            }

            Text(
                text = "$topicsCount TOPICS ACTIVE",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Title and Synthesize Button Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Executive Briefing",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Gemini AI personalized news summaries",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Primary Signal Orange Action Button
            Button(
                onClick = onSynthesize,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SignalOrange,
                    disabledContainerColor = SignalOrange.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag("synthesize_briefing_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Synthesize",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isLoading) "Synthesizing" else "Synthesize",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Scrollable horizontal chip selector for user-defined topics
 */
@Composable
private fun TopicSelectionStrip(
    availableTopics: List<String>,
    selectedTopics: Set<String>,
    onToggleTopic: (String) -> Unit,
    onAddTopicClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "INTEREST TOPICS",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted
            )
            Text(
                text = "Tap to toggle",
                fontSize = 11.sp,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Add custom topic chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onAddTopicClick)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("add_custom_topic_chip"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Topic",
                        tint = SignalOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Topic",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SignalOrange
                    )
                }
            }

            // Available Topics chips
            availableTopics.forEach { topic ->
                val isSelected = selectedTopics.contains(topic)
                val backgroundColor = if (isSelected) SignalOrangeContainer else SurfaceDark
                val borderColor = if (isSelected) SignalOrange else GlassBorder
                val textColor = if (isSelected) SignalOrange else TextSecondary

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(backgroundColor)
                        .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                        .clickable { onToggleTopic(topic) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("topic_chip_${topic.replace(" ", "_")}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = SignalOrange,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = topic,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card component for displaying each generated news briefing with title, snippet, and why-it-matters
 */
@Composable
private fun BriefingCardItem(
    index: Int,
    totalCount: Int,
    summary: GeneratedNewsSummary,
    isSaved: Boolean,
    onSaveToggle: () -> Unit,
    onShare: () -> Unit,
    onAskAI: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("briefing_card_$index"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Topic pill + Index Counter + Action Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Category pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SignalOrangeContainer)
                            .border(1.dp, SignalOrangeBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = summary.topic.uppercase(),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SignalOrange
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "[%02d/%02d]".format(index, totalCount),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onSaveToggle,
                        modifier = Modifier.size(32.dp).testTag("save_briefing_button_$index")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Saved" else "Save",
                            tint = if (isSaved) SignalOrange else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = summary.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 22.sp,
                modifier = Modifier.testTag("briefing_title_$index")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Snippet / Summary
            Text(
                text = summary.summary,
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp,
                modifier = Modifier.testTag("briefing_snippet_$index")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Why Read / Strategic Impact Callout Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WhyReadBackground)
                    .border(1.dp, SignalOrangeBorder, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(SignalOrange)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "STRATEGIC IMPACT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SignalOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = summary.whyItMatters,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        lineHeight = 18.sp
                    )
                }
            }

            // Key Takeaways bullets if present
            if (summary.keyTakeaways.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    summary.keyTakeaways.forEach { takeaway ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "• ",
                                fontSize = 12.sp,
                                color = SignalOrange,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = takeaway,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer info and AI Ask action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = summary.sourceNotes,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SurfaceDark)
                        .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
                        .clickable(onClick = onAskAI)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = SignalOrange,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Deep Dive",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SignalOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingBriefingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, SignalOrangeBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = SignalOrange,
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Synthesizing Personalized Briefing...",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gemini is analyzing multi-source signals against your active topics",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun EmptyBriefingsState(onGenerate: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SignalOrangeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = SignalOrange,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "No Briefings Generated Yet",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Select your topics above and tap Synthesize to generate your first AI news briefing.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onGenerate,
                colors = ButtonDefaults.buttonColors(containerColor = SignalOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Generate Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StatusToastBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isError) Color(0x33FF3333) else SignalOrangeContainer)
            .border(1.dp, if (isError) Color(0xFFFF3333) else SignalOrangeBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isError) Color(0xFFFF3333) else SignalOrange)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun AddTopicDialog(
    currentInput: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Add Custom Interest Topic",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter a technology, framework, or industry topic you'd like Gemini to track in your briefings.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = currentInput,
                    onValueChange = onInputChange,
                    placeholder = { Text("e.g. Autonomous Agents, WebAssembly", color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = SignalOrange,
                        unfocusedBorderColor = GlassBorder,
                        cursorColor = SignalOrange
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("custom_topic_input_field")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAdd,
                enabled = currentInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SignalOrange)
            ) {
                Text("Add Topic", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
