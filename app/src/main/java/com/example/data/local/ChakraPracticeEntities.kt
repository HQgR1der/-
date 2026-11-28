package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.ArticleSection
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.EncyclopediaArticle
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "chakra_practice_sessions")
data class ChakraPracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chakraId: String,
    val chakraNameRu: String,
    val mantraId: String?,
    val mantraTitleRu: String,
    val targetRepetitions: Int,
    val completedRepetitions: Int,
    val durationSeconds: Int,
    val usedMantraAudio: Boolean,
    val usedAmbientBowl: Boolean,
    val completedAtEpochMs: Long,
)

@Entity(tableName = "downloaded_encyclopedia_articles")
data class DownloadedArticleEntity(
    @PrimaryKey val articleId: String,
    val orderIndex: Int,
    val titleRu: String,
    val subtitleRu: String,
    val categoryRu: String,
    val readingMinutes: Int,
    val summaryRu: String,
    val sectionsJson: String,
    val sourcesJson: String,
    val traditionScope: String,
    val downloadedAtEpochMs: Long,
)

object ChakraCacheMapper {

    fun toDomain(entity: ChakraPracticeSessionEntity): ChakraPracticeSession {
        return ChakraPracticeSession(
            id = entity.id,
            chakraId = entity.chakraId,
            chakraNameRu = entity.chakraNameRu,
            mantraId = entity.mantraId,
            mantraTitleRu = entity.mantraTitleRu,
            targetRepetitions = entity.targetRepetitions,
            completedRepetitions = entity.completedRepetitions,
            durationSeconds = entity.durationSeconds,
            usedMantraAudio = entity.usedMantraAudio,
            usedAmbientBowl = entity.usedAmbientBowl,
            completedAtEpochMs = entity.completedAtEpochMs,
        )
    }

    fun toEntity(session: ChakraPracticeSession): ChakraPracticeSessionEntity {
        return ChakraPracticeSessionEntity(
            id = session.id,
            chakraId = session.chakraId,
            chakraNameRu = session.chakraNameRu,
            mantraId = session.mantraId,
            mantraTitleRu = session.mantraTitleRu,
            targetRepetitions = session.targetRepetitions,
            completedRepetitions = session.completedRepetitions,
            durationSeconds = session.durationSeconds,
            usedMantraAudio = session.usedMantraAudio,
            usedAmbientBowl = session.usedAmbientBowl,
            completedAtEpochMs = session.completedAtEpochMs,
        )
    }

    fun encodeSections(sections: List<ArticleSection>): String {
        val arr = JSONArray()
        sections.forEach { sec ->
            arr.put(
                JSONObject().apply {
                    put("headingRu", sec.headingRu)
                    put("bodyRu", sec.bodyRu)
                },
            )
        }
        return arr.toString()
    }

    fun decodeSections(rawJson: String): List<ArticleSection> {
        if (rawJson.isBlank()) return emptyList()
        val arr = JSONArray(rawJson)
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    ArticleSection(
                        headingRu = obj.getString("headingRu"),
                        bodyRu = obj.getString("bodyRu"),
                    ),
                )
            }
        }
    }

    fun encodeSources(sources: List<String>): String {
        val arr = JSONArray()
        sources.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeSources(rawJson: String): List<String> {
        if (rawJson.isBlank()) return emptyList()
        val arr = JSONArray(rawJson)
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                add(arr.getString(i))
            }
        }
    }

    fun toDownloadedEntity(article: EncyclopediaArticle, nowMs: Long): DownloadedArticleEntity {
        return DownloadedArticleEntity(
            articleId = article.id,
            orderIndex = article.order,
            titleRu = article.titleRu,
            subtitleRu = article.subtitleRu,
            categoryRu = article.categoryRu,
            readingMinutes = article.readingMinutes,
            summaryRu = article.summaryRu,
            sectionsJson = encodeSections(article.sections),
            sourcesJson = encodeSources(article.sources),
            traditionScope = article.traditionScope,
            downloadedAtEpochMs = nowMs,
        )
    }

    fun toDomain(entity: DownloadedArticleEntity): EncyclopediaArticle {
        return EncyclopediaArticle(
            id = entity.articleId,
            order = entity.orderIndex,
            titleRu = entity.titleRu,
            subtitleRu = entity.subtitleRu,
            categoryRu = entity.categoryRu,
            readingMinutes = entity.readingMinutes,
            summaryRu = entity.summaryRu,
            sections = decodeSections(entity.sectionsJson),
            sources = decodeSources(entity.sourcesJson),
            traditionScope = entity.traditionScope,
            isDownloadedOffline = true,
        )
    }
}
