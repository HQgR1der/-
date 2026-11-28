package com.example.data.repository

import com.example.data.local.ChakraCacheMapper
import com.example.data.local.ChakraPracticeDao
import com.example.data.source.ChakraCatalogDataSource
import com.example.data.source.EncyclopediaCatalogDataSource
import com.example.data.source.MantraCatalogDataSource
import com.example.domain.model.ChakraDetail
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.EncyclopediaArticle
import com.example.domain.model.MantraAudioAsset
import com.example.domain.model.MantraDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChakraCenterRepository(
    private val dao: ChakraPracticeDao,
) {
    fun getAllChakras(): List<ChakraDetail> = ChakraCatalogDataSource.chakras

    fun getChakraById(chakraId: String): ChakraDetail? =
        ChakraCatalogDataSource.chakras.firstOrNull { it.id == chakraId }

    fun getAllMantras(): List<MantraDetail> = MantraCatalogDataSource.mantras

    fun getMantraById(mantraId: String): MantraDetail? =
        MantraCatalogDataSource.findById(mantraId)

    fun getAmbientBowlAudio(): MantraAudioAsset = MantraCatalogDataSource.ambientBowlAudio

    fun getAllAudioTracks(): List<MantraAudioAsset> = MantraCatalogDataSource.allAudioTracks

    fun observeEncyclopediaArticles(): Flow<List<EncyclopediaArticle>> {
        return dao.observeDownloadedArticles().map { downloadedEntities ->
            val downloadedMap = downloadedEntities.associateBy { it.articleId }
            EncyclopediaCatalogDataSource.articles.map { catalogArticle ->
                val cached = downloadedMap[catalogArticle.id]
                if (cached != null) {
                    ChakraCacheMapper.toDomain(cached)
                } else {
                    catalogArticle.copy(isDownloadedOffline = false)
                }
            }
        }
    }

    suspend fun getArticleById(articleId: String): EncyclopediaArticle? {
        val cached = dao.getDownloadedArticle(articleId)
        if (cached != null) {
            return ChakraCacheMapper.toDomain(cached)
        }
        return EncyclopediaCatalogDataSource.articles.firstOrNull { it.id == articleId }
    }

    suspend fun downloadArticleOffline(articleId: String) {
        val article = EncyclopediaCatalogDataSource.articles.firstOrNull { it.id == articleId } ?: return
        val entity = ChakraCacheMapper.toDownloadedEntity(article, System.currentTimeMillis())
        dao.upsertDownloadedArticle(entity)
    }

    suspend fun downloadAllArticlesOffline() {
        val now = System.currentTimeMillis()
        val entities = EncyclopediaCatalogDataSource.articles.map {
            ChakraCacheMapper.toDownloadedEntity(it, now)
        }
        dao.upsertDownloadedArticles(entities)
    }

    suspend fun removeDownloadedArticle(articleId: String) {
        dao.deleteDownloadedArticle(articleId)
    }

    fun observePracticeSessions(): Flow<List<ChakraPracticeSession>> {
        return dao.observePracticeSessions().map { entities ->
            entities.map(ChakraCacheMapper::toDomain)
        }
    }

    suspend fun recordPracticeSession(session: ChakraPracticeSession): Long {
        return dao.insertPracticeSession(ChakraCacheMapper.toEntity(session))
    }
}
