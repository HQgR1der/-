package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChakraPracticeDao {

    @Query("SELECT * FROM chakra_practice_sessions ORDER BY completedAtEpochMs DESC")
    fun observePracticeSessions(): Flow<List<ChakraPracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticeSession(session: ChakraPracticeSessionEntity): Long

    @Query("SELECT * FROM downloaded_encyclopedia_articles ORDER BY orderIndex ASC")
    fun observeDownloadedArticles(): Flow<List<DownloadedArticleEntity>>

    @Query("SELECT * FROM downloaded_encyclopedia_articles WHERE articleId = :articleId LIMIT 1")
    suspend fun getDownloadedArticle(articleId: String): DownloadedArticleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedArticle(article: DownloadedArticleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedArticles(articles: List<DownloadedArticleEntity>)

    @Query("DELETE FROM downloaded_encyclopedia_articles WHERE articleId = :articleId")
    suspend fun deleteDownloadedArticle(articleId: String)
}
