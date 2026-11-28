package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.gemini.GeminiClient
import com.example.domain.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.SignalPulse
import com.example.ui.theme.AccentAI
import com.example.ui.theme.AccentStartups
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SignalIndigo
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    geminiClient: GeminiClient,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    val scope = rememberCoroutineScope()

    val allTopics = listOf(
        "Artificial Intelligence",
        "Machine Learning",
        "Product Management",
        "Startups",
        "Software Engineering",
        "Developer Tools",
        "AI Agents",
        "Research",
        "Cloud",
        "Cybersecurity",
        "Business",
        "Technology"
    )

    val selectedTopics = remember {
        mutableStateListOf(
            "Artificial Intelligence",
            "Product Management",
            "Startups",
            "Developer Tools"
        )
    }

    var bioText by remember {
        mutableStateOf("I'm a software engineer interested in AI products, startups, developer tools and product management.")
    }
    var isGeneratingProfile by remember { mutableStateOf(false) }

    var briefingCadence by remember { mutableStateOf("Both") } // Morning Brief, Evening Brief, Both, Breaking News Only

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Step Progress Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 1..4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i <= step) com.example.ui.theme.SignalOrange else Color(0x33FFFFFF))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step Content
            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "step_content"
            ) { currentStep ->
                when (currentStep) {
                    1 -> Step1Intro()
                    2 -> Step2Topics(
                        allTopics = allTopics,
                        selectedTopics = selectedTopics,
                        onToggle = { topic ->
                            if (selectedTopics.contains(topic)) {
                                if (selectedTopics.size > 1) selectedTopics.remove(topic)
                            } else {
                                selectedTopics.add(topic)
                            }
                        }
                    )
                    3 -> Step3Bio(
                        bio = bioText,
                        onBioChange = { bioText = it },
                        isGenerating = isGeneratingProfile,
                        onGenerate = {
                            isGeneratingProfile = true
                            scope.launch {
                                val result = geminiClient.generateProfileFromBio(bioText)
                                result.onSuccess { topics ->
                                    selectedTopics.clear()
                                    selectedTopics.addAll(topics)
                                }
                                isGeneratingProfile = false
                            }
                        }
                    )
                    4 -> Step4Cadence(
                        selectedCadence = briefingCadence,
                        onSelectCadence = { briefingCadence = it }
                    )
                }
            }

            // Bottom Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Button(
                    onClick = {
                        if (step < 4) {
                            step++
                        } else {
                            val profile = UserProfile(
                                bio = bioText,
                                selectedTopics = selectedTopics.toList(),
                                morningBriefEnabled = briefingCadence == "Morning Brief" || briefingCadence == "Both",
                                eveningBriefEnabled = briefingCadence == "Evening Brief" || briefingCadence == "Both",
                                breakingAlertsEnabled = true
                            )
                            onComplete(profile)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.SignalOrange),
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == 4) "Build My Brief" else "Continue",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Step1Intro() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        com.example.ui.components.SignalCompleteLogo(symbolSize = 80.dp)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Stay informed.\nWithout the noise.",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 40.sp,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SignalBrief continuously analyzes thousands of engineering, product, and AI breakthroughs—filtering out the hype to deliver only the updates that deserve your attention.",
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceCard
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "«Don't give users more information. Give them the information that deserves their attention — and explain why.»",
                    fontSize = 13.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    lineHeight = 20.sp,
                    color = SignalCyan.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Step2Topics(
    allTopics: List<String>,
    selectedTopics: List<String>,
    onToggle: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Tell us what matters to you",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Select the technology domains you want in your personal intelligence feed.",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            allTopics.forEach { topic ->
                val isSelected = selectedTopics.contains(topic)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) SignalCyan.copy(alpha = 0.2f) else Color(0x1AFFFFFF)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) SignalCyan else GlassBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggle(topic) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("topic_chip_$topic")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = SignalCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = topic,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "${selectedTopics.size} topics selected",
            fontSize = 12.sp,
            color = SignalCyan
        )
    }
}

@Composable
private fun Step3Bio(
    bio: String,
    onBioChange: (String) -> Unit,
    isGenerating: Boolean,
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Tell us about yourself",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Describe your role, projects, or curiosity in natural language. Our AI converts this into a structured intelligence profile.",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = bio,
            onValueChange = onBioChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .testTag("bio_input_field"),
            placeholder = {
                Text(
                    "e.g. I'm a senior software engineer building autonomous agent architectures and AI developer platforms.",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SignalCyan,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onGenerate,
            enabled = !isGenerating && bio.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = SignalIndigo),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("generate_profile_button")
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyzing with Gemini AI...")
            } else {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate my profile with AI", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun Step4Cadence(
    selectedCadence: String,
    onSelectCadence: (String) -> Unit
) {
    val options = listOf(
        Pair("Morning Brief", "8:00 AM · Top 5 curated stories to kick off your day"),
        Pair("Evening Brief", "6:00 PM · Strategic recap and after-hours breakthroughs"),
        Pair("Both", "Twice daily · Complete executive coverage morning and evening"),
        Pair("Breaking News Only", "Immediate alerts for 90+ importance breakthroughs")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                tint = SignalCyan,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "How often should we brief you?",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Zero spam. Only high-signal intelligence delivery at times that respect your schedule.",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        options.forEach { (title, description) ->
            val isSelected = selectedCadence == title
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("cadence_option_$title"),
                borderColor = if (isSelected) SignalCyan else GlassBorder,
                borderWidth = if (isSelected) 1.5.dp else 1.dp,
                onClick = { onSelectCadence(title) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) SignalCyan else TextMuted,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(SignalCyan)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = description,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
