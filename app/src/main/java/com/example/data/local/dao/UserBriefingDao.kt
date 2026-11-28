package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.UserBriefingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserBriefingDao {
    @Query("SELECT * FROM user_briefings ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllBriefings(): Flow<List<UserBriefingEntity>>

    @Query("SELECT * FROM user_briefings WHERE id = :id LIMIT 1")
    fun getBriefingById(id: String): Flow<UserBriefingEntity?>

    @Query("SELECT * FROM user_briefings WHERE id = :id LIMIT 1")
    suspend fun getBriefingByIdSync(id: String): UserBriefingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBriefing(briefing: UserBriefingEntity)

    @Update
    suspend fun updateBriefing(briefing: UserBriefingEntity)

    @Delete
    suspend fun deleteBriefing(briefing: UserBriefingEntity)

    @Query("DELETE FROM user_briefings WHERE id = :id")
    suspend fun deleteBriefingById(id: String)

    @Query("UPDATE user_briefings SET isPinned = :isPinned WHERE id = :id")
    suspend fun updatePinStatus(id: String, isPinned: Boolean)

    @Query("SELECT COUNT(*) FROM user_briefings")
    suspend fun getCount(): Int
}
