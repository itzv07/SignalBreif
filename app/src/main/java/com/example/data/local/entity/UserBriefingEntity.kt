package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "user_briefings")
data class UserBriefingEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val topic: String,
    val summary: String,
    val whyItMatters: String,
    val keyTakeaways: List<String> = emptyList(),
    val sourceNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)
