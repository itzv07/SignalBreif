package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles ORDER BY finalScore DESC")
    fun getAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isBreaking = 1 ORDER BY publishedTimestamp DESC")
    fun getBreakingArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isTodayImportant = 1 ORDER BY finalScore DESC")
    fun getTodayImportant(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE category = :category ORDER BY finalScore DESC")
    fun getArticlesByCategory(category: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isSaved = 1 ORDER BY publishedTimestamp DESC")
    fun getSavedArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE readLater = 1 ORDER BY publishedTimestamp DESC")
    fun getReadLaterArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: String): ArticleEntity?

    @Query("""
        SELECT * FROM articles 
        WHERE title LIKE '%' || :query || '%' 
           OR summary LIKE '%' || :query || '%' 
           OR whyRead LIKE '%' || :query || '%'
        ORDER BY finalScore DESC
    """)
    fun searchArticles(query: String): Flow<List<ArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Query("UPDATE articles SET isSaved = :isSaved WHERE id = :articleId")
    suspend fun updateSavedStatus(articleId: String, isSaved: Boolean)

    @Query("UPDATE articles SET readLater = :readLater WHERE id = :articleId")
    suspend fun updateReadLaterStatus(articleId: String, readLater: Boolean)

    @Query("UPDATE articles SET isRead = :isRead WHERE id = :articleId")
    suspend fun updateReadStatus(articleId: String, isRead: Boolean)

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getCount(): Int
}
