package com.example.domain.model

data class Article(
    val id: String = "",
    val title: String = "",
    val source: String = "",
    val url: String = "",
    val category: String = "AI",
    val topics: List<String> = emptyList(),
    val summary: String = "",
    val whyRead: String = "",
    val keyTakeaways: List<String> = emptyList(),
    val importanceScore: Int = 85,
    val relevanceScore: Int = 90,
    val noveltyScore: Int = 80,
    val finalScore: Float = 85f,
    val publishedAt: String = "",
    val publishedTimestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val isBreaking: Boolean = false,
    val isTodayImportant: Boolean = false,
    val readTimeMinutes: Int = 3,
    val relevanceReason: String = "Recommended for your profile",
    val isSaved: Boolean = false,
    val isRead: Boolean = false,
    val readLater: Boolean = false
)

data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Venky",
    val bio: String = "Software engineer interested in AI products, startups, developer tools and product management.",
    val selectedTopics: List<String> = listOf(
        "Artificial Intelligence",
        "Machine Learning",
        "Product Management",
        "Startups",
        "Software Engineering",
        "Developer Tools"
    ),
    val morningBriefEnabled: Boolean = true,
    val eveningBriefEnabled: Boolean = true,
    val breakingAlertsEnabled: Boolean = true,
    val briefingTime: String = "8:00 AM",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class NotificationItem(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "AI",
    val isBreaking: Boolean = false,
    val isRead: Boolean = false,
    val timestamp: String = "Just now",
    val articleId: String? = null
)

enum class ChatSender {
    USER, ASSISTANT
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String = "",
    val sender: ChatSender = ChatSender.ASSISTANT,
    val timestamp: Long = System.currentTimeMillis(),
    val isThinking: Boolean = false,
    val thinkingProcess: String? = null,
    val articleContext: String? = null
)
