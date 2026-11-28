package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Article

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val source: String,
    val url: String,
    val category: String,
    val topics: List<String>,
    val summary: String,
    val whyRead: String,
    val keyTakeaways: List<String>,
    val importanceScore: Int,
    val relevanceScore: Int,
    val noveltyScore: Int,
    val finalScore: Float,
    val publishedAt: String,
    val publishedTimestamp: Long,
    val imageUrl: String?,
    val isBreaking: Boolean,
    val isTodayImportant: Boolean,
    val readTimeMinutes: Int,
    val relevanceReason: String,
    val isSaved: Boolean = false,
    val isRead: Boolean = false,
    val readLater: Boolean = false
) {
    fun toDomain(): Article = Article(
        id = id,
        title = title,
        source = source,
        url = url,
        category = category,
        topics = topics,
        summary = summary,
        whyRead = whyRead,
        keyTakeaways = keyTakeaways,
        importanceScore = importanceScore,
        relevanceScore = relevanceScore,
        noveltyScore = noveltyScore,
        finalScore = finalScore,
        publishedAt = publishedAt,
        publishedTimestamp = publishedTimestamp,
        imageUrl = imageUrl,
        isBreaking = isBreaking,
        isTodayImportant = isTodayImportant,
        readTimeMinutes = readTimeMinutes,
        relevanceReason = relevanceReason,
        isSaved = isSaved,
        isRead = isRead,
        readLater = readLater
    )

    companion object {
        fun fromDomain(article: Article): ArticleEntity = ArticleEntity(
            id = article.id,
            title = article.title,
            source = article.source,
            url = article.url,
            category = article.category,
            topics = article.topics,
            summary = article.summary,
            whyRead = article.whyRead,
            keyTakeaways = article.keyTakeaways,
            importanceScore = article.importanceScore,
            relevanceScore = article.relevanceScore,
            noveltyScore = article.noveltyScore,
            finalScore = article.finalScore,
            publishedAt = article.publishedAt,
            publishedTimestamp = article.publishedTimestamp,
            imageUrl = article.imageUrl,
            isBreaking = article.isBreaking,
            isTodayImportant = article.isTodayImportant,
            readTimeMinutes = article.readTimeMinutes,
            relevanceReason = article.relevanceReason,
            isSaved = article.isSaved,
            isRead = article.isRead,
            readLater = article.readLater
        )
    }
}
