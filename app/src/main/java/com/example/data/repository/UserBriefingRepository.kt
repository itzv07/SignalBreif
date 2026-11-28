package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.dao.UserBriefingDao
import com.example.data.local.entity.UserBriefingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

interface UserBriefingRepository {
    fun getAllBriefings(): Flow<List<UserBriefingEntity>>
    fun getBriefingById(id: String): Flow<UserBriefingEntity?>
    suspend fun getBriefingByIdSync(id: String): UserBriefingEntity?
    suspend fun createBriefing(
        title: String,
        topic: String,
        summary: String,
        whyItMatters: String,
        keyTakeaways: List<String> = emptyList(),
        sourceNotes: String = ""
    ): String
    suspend fun updateBriefing(briefing: UserBriefingEntity)
    suspend fun deleteBriefing(briefing: UserBriefingEntity)
    suspend fun deleteBriefingById(id: String)
    suspend fun togglePin(id: String, currentPinned: Boolean)
}

class UserBriefingRepositoryImpl(
    context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : UserBriefingRepository {

    private val database = AppDatabase.getInstance(context)
    private val dao: UserBriefingDao = database.userBriefingDao()

    init {
        scope.launch {
            seedSampleBriefingsIfEmpty()
        }
    }

    private suspend fun seedSampleBriefingsIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.getCount() == 0) {
            val samples = listOf(
                UserBriefingEntity(
                    id = "ub-001",
                    title = "Analysis: Reasoning Models & Test-Time Compute Scaling",
                    topic = "AI & Research",
                    summary = "Deep dive into dynamic reasoning depths and test-time token budgets. Observed up to 3x problem-solving accuracy on difficult mathematical and systems architecture problems.",
                    whyItMatters = "Shifts the competitive advantage from parameter scale alone to runtime inference efficiency and verification loops.",
                    keyTakeaways = listOf(
                        "Test-time compute scaling laws exhibit predictable return curves.",
                        "Dynamic thinking tokens replace fragile chained prompt engineering.",
                        "System cost can be optimized by adjusting thinking level per query ambiguity."
                    ),
                    sourceNotes = "Personal synthesis from DeepMind & OpenAI whitepapers, Oct 2026.",
                    isPinned = true
                ),
                UserBriefingEntity(
                    id = "ub-002",
                    title = "Enterprise Notes: Modern Usage-Based AI Pricing Models",
                    topic = "Product Management",
                    summary = "Comparison of fixed SaaS seat licensing vs hybrid token consumption tiers. Best performing startups combine a base platform fee with outcome-based value metrics.",
                    whyItMatters = "Prevents margin erosion as automated software agents complete multi-worker tasks.",
                    keyTakeaways = listOf(
                        "Hybrid models protect gross margins at 70%+.",
                        "Customers prefer predictability with monthly token pools and tiered overages.",
                        "Telemetry for cost tracking must be surfaced directly in client dashboards."
                    ),
                    sourceNotes = "Notes from internal product strategy sync and market research.",
                    isPinned = false
                )
            )
            samples.forEach { dao.insertBriefing(it) }
        }
    }

    override fun getAllBriefings(): Flow<List<UserBriefingEntity>> =
        dao.getAllBriefings()

    override fun getBriefingById(id: String): Flow<UserBriefingEntity?> =
        dao.getBriefingById(id)

    override suspend fun getBriefingByIdSync(id: String): UserBriefingEntity? =
        withContext(Dispatchers.IO) {
            dao.getBriefingByIdSync(id)
        }

    override suspend fun createBriefing(
        title: String,
        topic: String,
        summary: String,
        whyItMatters: String,
        keyTakeaways: List<String>,
        sourceNotes: String
    ): String = withContext(Dispatchers.IO) {
        val newId = UUID.randomUUID().toString()
        val entity = UserBriefingEntity(
            id = newId,
            title = title.trim(),
            topic = topic.trim(),
            summary = summary.trim(),
            whyItMatters = whyItMatters.trim(),
            keyTakeaways = keyTakeaways.filter { it.isNotBlank() },
            sourceNotes = sourceNotes.trim(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.insertBriefing(entity)
        newId
    }

    override suspend fun updateBriefing(briefing: UserBriefingEntity) =
        withContext(Dispatchers.IO) {
            val updated = briefing.copy(updatedAt = System.currentTimeMillis())
            dao.updateBriefing(updated)
        }

    override suspend fun deleteBriefing(briefing: UserBriefingEntity) =
        withContext(Dispatchers.IO) {
            dao.deleteBriefing(briefing)
        }

    override suspend fun deleteBriefingById(id: String) =
        withContext(Dispatchers.IO) {
            dao.deleteBriefingById(id)
        }

    override suspend fun togglePin(id: String, currentPinned: Boolean) =
        withContext(Dispatchers.IO) {
            dao.updatePinStatus(id, !currentPinned)
        }
}
