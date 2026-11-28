package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.dao.NotificationDao
import com.example.data.local.entity.NotificationEntity
import com.example.domain.model.NotificationItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificationRepository(context: Context) {
    private val database = AppDatabase.getInstance(context)
    private val notificationDao: NotificationDao = database.notificationDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            seedDefaultNotifications()
        }
    }

    private suspend fun seedDefaultNotifications() = withContext(Dispatchers.IO) {
        val notifications = listOf(
            NotificationItem(
                id = "notif-001",
                userId = "current",
                title = "🔴 Breaking AI Update",
                body = "OpenAI announces a major developer platform with agent sandboxing.\nWhy it matters: High significance for AI application developers.",
                category = "AI",
                isBreaking = true,
                isRead = false,
                timestamp = "2 min ago",
                articleId = "art-001"
            ),
            NotificationItem(
                id = "notif-002",
                userId = "current",
                title = "☀️ Morning Brief Ready",
                body = "5 prioritized stories curated for your AI & Product focus · ~3 min read.",
                category = "Product",
                isBreaking = false,
                isRead = false,
                timestamp = "8:00 AM",
                articleId = "art-002"
            ),
            NotificationItem(
                id = "notif-003",
                userId = "current",
                title = "🚀 Autonomous Agents Funding",
                body = "Cognition secures Series C at \$4B valuation for enterprise software engineering fleets.",
                category = "Startups",
                isBreaking = false,
                isRead = true,
                timestamp = "1 hr ago",
                articleId = "art-004"
            )
        )
        notificationDao.insertNotifications(notifications.map { NotificationEntity.fromDomain(it) })
    }

    fun observeNotifications(): Flow<List<NotificationItem>> =
        notificationDao.getAllNotifications().map { list -> list.map { it.toDomain() } }

    fun observeUnreadCount(): Flow<Int> = notificationDao.getUnreadCount()

    suspend fun markAsRead(id: String) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllAsRead() = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead()
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        notificationDao.clearAll()
    }
}
