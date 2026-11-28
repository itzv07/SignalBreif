# SignalBrief

**SignalBrief** is an AI-powered news intelligence and personalized executive briefing Android application built with **Kotlin**, **Jetpack Compose**, **Room**, **Firebase**, and the **Gemini API**.

Designed with a high-contrast dark paper aesthetic (`#0C0D0E`) and Signal Orange (`#FF5500`) accents, SignalBrief filters out noise and synthesizes concise, topic-driven intelligence briefings tailored to your interests.

---

## Features

- **Personalized AI News Briefings**
  - Select from curated technology topics (AI, Developer Tools, Product Management, Startups, Cybersecurity, Research, etc.) or add custom topics.
  - `NewsBriefingViewModel` synthesizes personalized executive summaries with titles, snippets, *"Why it matters"* analysis, and key takeaways via `GeminiClient`.
  - Resilient HTTP/1.1 client with strict timeouts and automatic local fallback synthesis when offline or experiencing network latency.

- **Firebase Authentication & Google Sign-In**
  - Native Google Sign-In powered by Jetpack **Credential Manager** (`GetSignInWithGoogleOption`) and Firebase Authentication, plus guest exploration mode.
  - Syncs user preferences and reading interests via Cloud Firestore.

- **Offline-First Briefing Vault (Room Database)**
  - `UserBriefingEntity`, `UserBriefingDao`, and `UserBriefingRepository` provide full CRUD persistence (save, read, update, pin, and delete) for user-generated briefings and saved articles.

- **Curated Radar & Intelligence Assistant**
  - Segmented Home view switching between **AI Briefings** and **Live Radar**.
  - Discover feed, saved vault, topic management, notifications, and an interactive intelligence assistant.

- **Adaptive Branding & Launcher Icons**
  - Complete `SignalCompleteLogo` wordmark on the Splash and Onboarding screens.
  - Standalone S-and-signal vector (`ic_signal_s_symbol`) configured as the Android adaptive launcher icon.

---

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3 (`enableEdgeToEdge`)
- **Architecture:** MVVM + Repository pattern (`StateFlow` / `ViewModel`)
- **Local Persistence:** Room Database (`ksp` compiler)
- **Cloud & Auth:** Firebase Authentication, Cloud Firestore, Credential Manager (`googleid`)
- **Networking & AI:** OkHttp, Retrofit/Moshi, Gemini API (`GeminiClient`)
- **Testing:** JUnit, Robolectric, Kotlin Coroutines Test

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── Converters.kt
│   │   ├── dao/ (ArticleDao, NotificationDao, UserBriefingDao)
│   │   └── entity/ (ArticleEntity, NotificationEntity, UserBriefingEntity)
│   ├── remote/
│   │   ├── MockNewsSource.kt
│   │   ├── firestore/FirestoreErrorHandler.kt
│   │   └── gemini/GeminiClient.kt
│   └── repository/ (ArticleRepository, NotificationRepository, UserBriefingRepository, UserRepository)
├── domain/
│   └── model/Models.kt
├── ui/
│   ├── components/ (ArticleCard, GlassCard, SectionHeader, SignalBrandLogo, SignalPulse)
│   ├── screens/ (SplashScreen, OnboardingScreen, AuthScreen, MainScreen, HomeScreen,
│   │             GeneratedBriefingsScreen, DiscoverScreen, SavedScreen, ArticleDetailScreen,
│   │             AssistantScreen, NotificationsScreen, TopicsScreen, SettingsScreen)
│   ├── theme/ (Color.kt, Theme.kt, Type.kt)
│   └── viewmodel/NewsBriefingViewModel.kt
└── utils/ShareUtils.kt
```

---

## Setup & Configuration

1. **Clone the repository**
   ```bash
   git clone https://github.com/itzv07/SignalBreif.git
   cd SignalBreif
   ```

2. **Configure Secrets**
   - Copy `.env.example` to `.env` (already ignored by `.gitignore`) and set your Gemini API key:
     ```env
     GEMINI_API_KEY=your_gemini_api_key_here
     ```
   - Alternatively, in Google AI Studio, add `GEMINI_API_KEY` via the **Secrets** panel.

3. **Firebase Configuration**
   - Add your `google-services.json` under `app/` for Firebase Authentication and Cloud Firestore.

4. **Build & Run Tests**
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```
