package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.NotificationItem

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val category: String,
    val isBreaking: Boolean,
    val isRead: Boolean,
    val timestamp: String,
    val articleId: String?
) {
    fun toDomain(): NotificationItem = NotificationItem(
        id = id,
        userId = userId,
        title = title,
        body = body,
        category = category,
        isBreaking = isBreaking,
        isRead = isRead,
        timestamp = timestamp,
        articleId = articleId
    )

    companion object {
        fun fromDomain(item: NotificationItem): NotificationEntity = NotificationEntity(
            id = item.id,
            userId = item.userId,
            title = item.title,
            body = item.body,
            category = item.category,
            isBreaking = item.isBreaking,
            isRead = item.isRead,
            timestamp = item.timestamp,
            articleId = item.articleId
        )
    }
}
