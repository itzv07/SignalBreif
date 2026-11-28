package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.UserBriefingEntity
import com.example.data.remote.MockNewsSource
import com.example.domain.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Unconfined)
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            val options = com.google.firebase.FirebaseOptions.Builder()
                .setApplicationId("com.aistudio.signalbrief.kpxrvz")
                .setApiKey("AIzaSyFakeKeyForRobolectricTesting12345")
                .setProjectId("signal-brief-test")
                .build()
            com.google.firebase.FirebaseApp.initializeApp(context, options)
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("SignalBrief", appName)
    }

    @Test
    fun `test intelligence scoring calculation`() {
        val rawArticle = Article(
            id = "test-1",
            title = "Agent Framework",
            category = "AI",
            topics = listOf("Artificial Intelligence", "AI Agents"),
            importanceScore = 90,
            noveltyScore = 85
        )
        val userTopics = listOf("Artificial Intelligence", "AI Agents")
        val scored = MockNewsSource.calculateScores(rawArticle, userTopics)

        assertTrue("Final score should be greater than 80", scored.finalScore > 80f)
        assertTrue("Relevance score should reflect followed topics", scored.relevanceScore >= 90)
    }

    @Test
    fun `test user briefing room entity CRUD operations`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val dao = db.userBriefingDao()

        val briefing = UserBriefingEntity(
            id = "test-briefing-1",
            title = "Test Intelligence Brief",
            topic = "AI Agents",
            summary = "Summary of test intelligence report.",
            whyItMatters = "Critical architectural benchmark for 2026.",
            keyTakeaways = listOf("Point 1", "Point 2"),
            sourceNotes = "Test note"
        )

        // Insert
        dao.insertBriefing(briefing)
        val fetched = dao.getBriefingByIdSync("test-briefing-1")
        assertNotNull(fetched)
        assertEquals("Test Intelligence Brief", fetched?.title)

        // Update
        val updated = fetched!!.copy(title = "Updated Intelligence Brief", isPinned = true)
        dao.updateBriefing(updated)
        val fetchedUpdated = dao.getBriefingByIdSync("test-briefing-1")
        assertEquals("Updated Intelligence Brief", fetchedUpdated?.title)
        assertTrue(fetchedUpdated?.isPinned == true)

        // Delete
        dao.deleteBriefingById("test-briefing-1")
        val fetchedDeleted = dao.getBriefingByIdSync("test-briefing-1")
        assertEquals(null, fetchedDeleted)
    }

    @Test
    fun `test NewsBriefingViewModel topic management and briefing generation`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val geminiClient = com.example.data.remote.gemini.GeminiClient()
        val userRepo = com.example.data.repository.UserRepository(context)
        val briefingRepo = com.example.data.repository.UserBriefingRepositoryImpl(context)
        val viewModel = com.example.ui.viewmodel.NewsBriefingViewModel(geminiClient, briefingRepo, userRepo)

        // Test topic toggle
        viewModel.toggleTopic("Autonomous Agents")
        assertTrue(viewModel.uiState.value.selectedTopics.contains("Autonomous Agents"))

        // Test custom topic addition
        viewModel.updateCustomTopicInput("Quantum ML")
        viewModel.addCustomTopic()
        assertTrue(viewModel.uiState.value.selectedTopics.contains("Quantum ML"))

        // Test saving generated summary to Room repository
        val sampleSummary = com.example.data.remote.gemini.GeneratedNewsSummary(
            title = "Test Micro-VM Sandbox",
            topic = "Developer Tools",
            summary = "Ephemerally sandboxed execution for agents.",
            whyItMatters = "Secures agent tools."
        )
        val createdId = briefingRepo.createBriefing(
            title = sampleSummary.title,
            topic = sampleSummary.topic,
            summary = sampleSummary.summary,
            whyItMatters = sampleSummary.whyItMatters
        )
        val fetched = briefingRepo.getBriefingByIdSync(createdId)
        assertNotNull(fetched)
        assertEquals("Test Micro-VM Sandbox", fetched?.title)
    }
}
