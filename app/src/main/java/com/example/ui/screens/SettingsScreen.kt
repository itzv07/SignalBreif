package com.example.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.data.repository.UserRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.SignalPulse
import com.example.ui.theme.AccentBreaking
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SignalIndigo
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    userRepository: UserRepository,
    onBack: () -> Unit,
    onManageTopics: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val profile by userRepository.userProfile.collectAsState()

    var showEditBioDialog by remember { mutableStateOf(false) }
    var editBioInput by remember { mutableStateOf(profile.bio) }
    var showAboutDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Intelligence Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User Profile Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(SignalCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = SignalCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = profile.displayName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = profile.email.ifBlank { "Personalized Profile" },
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Personalization
            Text(
                text = "Personalization",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SignalCyan,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Manage Interests
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onManageTopics)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = SignalCyan)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Manage Followed Topics",
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${profile.selectedTopics.size} topics ›",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Edit AI Bio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editBioInput = profile.bio
                                showEditBioDialog = true
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = SignalIndigo)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Edit AI Background Bio",
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Edit ›",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: Notifications Cadence
            Text(
                text = "Briefing Delivery",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SignalCyan,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Morning Briefing", fontSize = 15.sp, color = TextPrimary)
                            Text("8:00 AM daily digest", fontSize = 12.sp, color = TextMuted)
                        }
                        Switch(
                            checked = profile.morningBriefEnabled,
                            onCheckedChange = { checked ->
                                userRepository.updateBriefingPreferences(
                                    morning = checked,
                                    evening = profile.eveningBriefEnabled,
                                    breaking = profile.breakingAlertsEnabled
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SignalCyan,
                                checkedTrackColor = SignalCyan.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Evening Briefing", fontSize = 15.sp, color = TextPrimary)
                            Text("6:00 PM recap", fontSize = 12.sp, color = TextMuted)
                        }
                        Switch(
                            checked = profile.eveningBriefEnabled,
                            onCheckedChange = { checked ->
                                userRepository.updateBriefingPreferences(
                                    morning = profile.morningBriefEnabled,
                                    evening = checked,
                                    breaking = profile.breakingAlertsEnabled
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SignalCyan,
                                checkedTrackColor = SignalCyan.copy(alpha = 0.4f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Breaking News Alerts", fontSize = 15.sp, color = TextPrimary)
                            Text("Realtime high-signal alerts (>90 score)", fontSize = 12.sp, color = TextMuted)
                        }
                        Switch(
                            checked = profile.breakingAlertsEnabled,
                            onCheckedChange = { checked ->
                                userRepository.updateBriefingPreferences(
                                    morning = profile.morningBriefEnabled,
                                    evening = profile.eveningBriefEnabled,
                                    breaking = checked
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SignalCyan,
                                checkedTrackColor = SignalCyan.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section: About & Sign Out
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SurfaceCard
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAboutDialog = true }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = TextMuted)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("About SignalBrief", fontSize = 15.sp, color = TextPrimary)
                        }
                        Text("v1.0 ›", fontSize = 13.sp, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                coroutineScope.launch {
                                    Firebase.auth.signOut()
                                    try {
                                        credentialManager.clearCredentialState(ClearCredentialStateRequest())
                                    } catch (_: Exception) {}
                                    onSignOut()
                                }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AccentBreaking)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Sign Out", fontSize = 15.sp, color = AccentBreaking, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Edit Bio Dialog
        if (showEditBioDialog) {
            AlertDialog(
                onDismissRequest = { showEditBioDialog = false },
                title = { Text("Update Background Bio", color = TextPrimary) },
                text = {
                    Column {
                        Text(
                            "Update the description of your role and interests. SignalBrief uses this to personalize your feed.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = editBioInput,
                            onValueChange = { editBioInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SignalCyan,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            userRepository.updateBio(editBioInput)
                            showEditBioDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SignalCyan)
                    ) {
                        Text("Save", color = Color(0xFF030712))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditBioDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceCard
            )
        }

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SignalPulse(size = 20.dp, color = SignalCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SignalBrief", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            "«Your signal in the noise.»",
                            fontWeight = FontWeight.Bold,
                            color = SignalCyan,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "An AI-powered personalized intelligence briefing app that continuously discovers, filters, understands, ranks, explains, and notifies you about the technology updates that matter most.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Powered by Google Gemini 3.1 Pro & 3.5 Flash inference engines with Firebase cloud synchronization.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showAboutDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = SignalCyan)
                    ) {
                        Text("Close", color = Color(0xFF030712))
                    }
                },
                containerColor = SurfaceCard
            )
        }
    }
}
