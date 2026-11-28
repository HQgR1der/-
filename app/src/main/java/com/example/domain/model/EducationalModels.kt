package com.example.domain.model

import androidx.annotation.StringRes
import com.example.R

enum class StudyLevel(
    @StringRes val labelRes: Int,
    val order: Int,
) {
    BEGINNER(R.string.level_beginner, 1),
    INTERMEDIATE(R.string.level_intermediate, 2),
    ADVANCED(R.string.level_advanced, 3),
}

data class ConceptItem(
    val term: String,
    val transliteration: String? = null,
    val definition: String,
)

data class EducationalArticle(
    val id: String,
    val tradition: Tradition,
    val categoryRu: String,
    val level: StudyLevel,
    val titleRu: String,
    val originalTitle: String? = null,
    val transliteratedTitle: String? = null,
    val summaryRu: String,
    val readingMinutes: Int,
    val detailedExplanation: String,
    val keyConcepts: List<ConceptItem> = emptyList(),
    val historicalContext: String,
    val practicalSignificance: String,
    val relatedTopicIds: List<String> = emptyList(),
    val furtherReading: List<String> = emptyList(),
    val associatedChakraId: String? = null,
    val associatedMantraId: String? = null,
    val isBookmarked: Boolean = false,
)

data class ArticleReadingHistoryItem(
    val articleId: String,
    val titleRu: String,
    val categoryRu: String,
    val tradition: Tradition,
    val lastReadEpochMs: Long,
)
