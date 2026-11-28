package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.data.remote.gemini.GeminiClient
import com.example.data.repository.ArticleRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.UserBriefingRepository
import com.example.data.repository.UserBriefingRepositoryImpl
import com.example.data.repository.UserRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.SignalBriefTheme
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class AppDestination {
    SPLASH, ONBOARDING, AUTH, MAIN
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val geminiClient = GeminiClient()
        val userRepository = UserRepository(applicationContext)
        val articleRepository = ArticleRepository(applicationContext, userRepository)
        val notificationRepository = NotificationRepository(applicationContext)
        val userBriefingRepository: UserBriefingRepository = UserBriefingRepositoryImpl(applicationContext)

        setContent {
            SignalBriefTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundDark
                ) {
                    AppRoot(
                        geminiClient = geminiClient,
                        userRepository = userRepository,
                        articleRepository = articleRepository,
                        notificationRepository = notificationRepository,
                        userBriefingRepository = userBriefingRepository
                    )
                }
            }
        }
    }
}

@Composable
fun AppRoot(
    geminiClient: GeminiClient,
    userRepository: UserRepository,
    articleRepository: ArticleRepository,
    notificationRepository: NotificationRepository,
    userBriefingRepository: UserBriefingRepository
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var destination by remember { mutableStateOf(AppDestination.SPLASH) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var hasCompletedOnboarding by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    // Attempt silent auto-sign in if credentials exist on device
    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            val credManager = CredentialManager.create(context)
            attemptAutoSignIn(
                context = context,
                credentialManager = credManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                },
                onUnauthenticated = {},
                scope = coroutineScope
            )
        }
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "root_navigation"
    ) { currentDest ->
        when (currentDest) {
            AppDestination.SPLASH -> {
                SplashScreen(
                    onNavigateNext = {
                        if (currentUser != null) {
                            destination = AppDestination.MAIN
                        } else if (!hasCompletedOnboarding) {
                            destination = AppDestination.ONBOARDING
                        } else {
                            destination = AppDestination.AUTH
                        }
                    }
                )
            }
            AppDestination.ONBOARDING -> {
                OnboardingScreen(
                    geminiClient = geminiClient,
                    onComplete = { profile ->
                        hasCompletedOnboarding = true
                        userRepository.saveUserProfile(profile)
                        if (currentUser != null) {
                            destination = AppDestination.MAIN
                        } else {
                            destination = AppDestination.AUTH
                        }
                    }
                )
            }
            AppDestination.AUTH -> {
                AuthScreen(
                    onAuthSuccess = {
                        destination = AppDestination.MAIN
                    },
                    onContinueAsGuest = {
                        destination = AppDestination.MAIN
                    }
                )
            }
            AppDestination.MAIN -> {
                MainScreen(
                    articleRepository = articleRepository,
                    userRepository = userRepository,
                    notificationRepository = notificationRepository,
                    userBriefingRepository = userBriefingRepository,
                    geminiClient = geminiClient,
                    onSignOut = {
                        destination = AppDestination.AUTH
                    }
                )
            }
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}
