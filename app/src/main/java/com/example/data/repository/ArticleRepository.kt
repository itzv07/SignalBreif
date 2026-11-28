package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.dao.ArticleDao
import com.example.data.local.entity.ArticleEntity
import com.example.data.remote.MockNewsSource
import com.example.data.remote.firestore.OperationType
import com.example.data.remote.firestore.handleFirestoreError
import com.example.domain.model.Article
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ArticleRepository(
    private val context: Context,
    private val userRepository: UserRepository
) {
    private val database = AppDatabase.getInstance(context)
    private val articleDao: ArticleDao = database.articleDao()

    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            seedInitialArticlesIfEmpty()
            observeUserTopicsChange()
            syncSavedArticlesFromFirestore()
        }
    }

    private suspend fun seedInitialArticlesIfEmpty() = withContext(Dispatchers.IO) {
        val count = articleDao.getCount()
        if (count == 0) {
            val userTopics = userRepository.userProfile.value.selectedTopics
            val scored = MockNewsSource.getInitialArticles().map { article ->
                MockNewsSource.calculateScores(article, userTopics)
            }
            articleDao.insertArticles(scored.map { ArticleEntity.fromDomain(it) })
        }
    }

    private fun observeUserTopicsChange() {
        scope.launch {
            userRepository.userProfile.collect { profile ->
                reScoreAndRefresh(profile.selectedTopics)
            }
        }
    }

    private suspend fun reScoreAndRefresh(userTopics: List<String>) = withContext(Dispatchers.IO) {
        val existing = MockNewsSource.getInitialArticles().map { article ->
            val entity = articleDao.getArticleById(article.id)
            val scored = MockNewsSource.calculateScores(article, userTopics)
            scored.copy(
                isSaved = entity?.isSaved ?: false,
                isRead = entity?.isRead ?: false,
                readLater = entity?.readLater ?: false
            )
        }
        articleDao.insertArticles(existing.map { ArticleEntity.fromDomain(it) })
    }

    suspend fun refreshArticles(): Int = withContext(Dispatchers.IO) {
        val userTopics = userRepository.userProfile.value.selectedTopics
        val rawArticles = MockNewsSource.getInitialArticles()
        val scored = rawArticles.map { article ->
            val entity = articleDao.getArticleById(article.id)
            val computed = MockNewsSource.calculateScores(article, userTopics)
            computed.copy(
                isSaved = entity?.isSaved ?: false,
                isRead = entity?.isRead ?: false,
                readLater = entity?.readLater ?: false
            )
        }
        articleDao.insertArticles(scored.map { ArticleEntity.fromDomain(it) })
        scored.size
    }

    fun observeAllArticles(): Flow<List<Article>> =
        articleDao.getAllArticles().map { list -> list.map { it.toDomain() } }

    fun observeBreakingArticles(): Flow<List<Article>> =
        articleDao.getBreakingArticles().map { list -> list.map { it.toDomain() } }

    fun observeTodayImportant(): Flow<List<Article>> =
        articleDao.getTodayImportant().map { list -> list.map { it.toDomain() } }

    fun observeByCategory(category: String): Flow<List<Article>> =
        articleDao.getArticlesByCategory(category).map { list -> list.map { it.toDomain() } }

    fun observeSavedArticles(): Flow<List<Article>> =
        articleDao.getSavedArticles().map { list -> list.map { it.toDomain() } }

    fun observeReadLaterArticles(): Flow<List<Article>> =
        articleDao.getReadLaterArticles().map { list -> list.map { it.toDomain() } }

    fun searchArticles(query: String): Flow<List<Article>> =
        articleDao.searchArticles(query).map { list -> list.map { it.toDomain() } }

    suspend fun getArticleById(id: String): Article? = withContext(Dispatchers.IO) {
        articleDao.getArticleById(id)?.toDomain()
    }

    suspend fun toggleSave(article: Article) = withContext(Dispatchers.IO) {
        val newSaved = !article.isSaved
        articleDao.updateSavedStatus(article.id, newSaved)

        val uid = Firebase.auth.currentUser?.uid
        if (uid != null) {
            val docRef = firestore.collection("users").document(uid)
                .collection("saved_articles").document(article.id)

            if (newSaved) {
                val data = hashMapOf(
                    "articleId" to article.id,
                    "userId" to uid,
                    "title" to article.title,
                    "source" to article.source,
                    "url" to article.url,
                    "category" to article.category,
                    "summary" to article.summary,
                    "whyRead" to article.whyRead,
                    "isRead" to article.isRead,
                    "savedAt" to System.currentTimeMillis()
                )
                docRef.set(data).addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.CREATE, docRef.path)
                }
            } else {
                docRef.delete().addOnFailureListener { e ->
                    handleFirestoreError(e, OperationType.DELETE, docRef.path)
                }
            }
        }
    }

    suspend fun toggleReadLater(article: Article) = withContext(Dispatchers.IO) {
        val newStatus = !article.readLater
        articleDao.updateReadLaterStatus(article.id, newStatus)
    }

    suspend fun markAsRead(articleId: String) = withContext(Dispatchers.IO) {
        articleDao.updateReadStatus(articleId, true)
    }

    private fun syncSavedArticlesFromFirestore() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).collection("saved_articles")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, "users/$uid/saved_articles")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val savedIds = snapshot.documents.map { it.id }.toSet()
                    scope.launch(Dispatchers.IO) {
                        for (article in MockNewsSource.getInitialArticles()) {
                            val shouldBeSaved = savedIds.contains(article.id)
                            articleDao.updateSavedStatus(article.id, shouldBeSaved)
                        }
                    }
                }
            }
    }
}
