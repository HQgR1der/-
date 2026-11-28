package com.example.domain.model

data class ChakraDetail(
    val id: String,
    val order: Int,
    val nameRu: String,
    val sanskritNameDeva: String,
    val transliterationIast: String,
    val sanskritTranslationRu: String,
    val petalsCount: Int,
    val bijaDevanagari: String,
    val bijaTranslitIast: String,
    val bijaPhoneticRu: String,
    val hasEstablishedBija: Boolean,
    val elementRu: String,
    val colorHex: Long,
    val traditionalColorNameRu: String,
    val traditionalLocation: String,
    val shortSummary: String,
    val symbolismDescription: String,
    val meaningExplanation: String,
    val roleInTraditions: String,
    val classicalVsModernDistinction: String,
    val associatedPractices: List<String>,
    val historicalBackground: String,
    val scholarlySources: List<String>,
    val recommendedMantraId: String,
)

data class MantraAudioAsset(
    val id: String,
    val titleRu: String,
    val url: String = "",
    val sourcePageUrl: String = "",
    val performerOrAuthor: String = "",
    val license: String = "",
    val mimeType: String = "application/ogg",
    val durationSecondsEstimate: Int = 10,
    val fileExtension: String = "ogg",
    val rawResId: Int? = null,
)

data class MantraDetail(
    val id: String,
    val titleRu: String,
    val tradition: Tradition,
    val associatedChakraId: String?,
    val isBija: Boolean,
    val originalScript: String,
    val scriptName: String,
    val transliterationIast: String,
    val phoneticGuideRu: String,
    val russianTranslation: String,
    val meaningAndExplanation: String,
    val religiousContext: String,
    val associatedPractice: String,
    val sourceAttribution: String,
    val audioAsset: MantraAudioAsset? = null,
)

data class ArticleSection(
    val headingRu: String,
    val bodyRu: String,
)

data class EncyclopediaArticle(
    val id: String,
    val order: Int,
    val titleRu: String,
    val subtitleRu: String,
    val categoryRu: String,
    val readingMinutes: Int,
    val summaryRu: String,
    val sections: List<ArticleSection>,
    val sources: List<String>,
    val traditionScope: String,
    val isDownloadedOffline: Boolean = false,
)

data class ChakraPracticeSession(
    val id: Long = 0L,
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

data class AudioPlaybackState(
    val activeTrackId: String? = null,
    val activeMantraId: String? = null,
    val activeTitle: String = "",
    val activeSubtitle: String = "",
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val isLooping: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 0.85f,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val ambientBowlEnabled: Boolean = false,
    val ambientBowlLoading: Boolean = false,
    val ambientBowlPlaying: Boolean = false,
    val cachedTrackIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
)
