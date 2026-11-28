package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.audio.MantraAudioManager
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ChakraCenterRepository
import com.example.data.repository.CuratedSanctuaryRepository
import com.example.data.repository.SanctuaryRepository
import com.example.data.source.BuddhismCatalogDataSource
import com.example.data.source.ChakraCatalogDataSource
import com.example.data.source.EncyclopediaCatalogDataSource
import com.example.data.source.MantraCatalogDataSource
import com.example.data.source.YogaCatalogDataSource
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraDetail
import com.example.domain.model.ChakraInfo
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.DailyQuote
import com.example.domain.model.EducationalArticle
import com.example.domain.model.EncyclopediaArticle
import com.example.domain.model.MantraAudioAsset
import com.example.domain.model.MantraDetail
import com.example.domain.model.MantraInfo
import com.example.domain.model.MeditationPractice
import com.example.domain.model.StudyLevel
import com.example.domain.model.ThemePreference
import com.example.domain.model.Tradition
import com.example.domain.model.TraditionFilter
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val sanctuaryRepository: SanctuaryRepository = CuratedSanctuaryRepository(),
    private val chakraCenterRepository: ChakraCenterRepository? = null,
    private val mantraAudioManager: MantraAudioManager? = null,
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> =
        preferencesRepository.userPreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences(),
        )

    val playbackState: StateFlow<AudioPlaybackState> =
        (mantraAudioManager?.playbackState ?: MutableStateFlow(AudioPlaybackState()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AudioPlaybackState(),
            )

    // Educational Guide State: Buddhism
    private val _buddhismSearchQuery = MutableStateFlow("")
    val buddhismSearchQuery: StateFlow<String> = _buddhismSearchQuery.asStateFlow()

    private val _selectedStudyLevel = MutableStateFlow<StudyLevel?>(null)
    val selectedStudyLevel: StateFlow<StudyLevel?> = _selectedStudyLevel.asStateFlow()

    val filteredBuddhismArticles: StateFlow<List<EducationalArticle>> =
        combine(_buddhismSearchQuery, _selectedStudyLevel, userPreferences) { query, level, prefs ->
            var list = BuddhismCatalogDataSource.search(query)
            if (level != null) {
                list = list.filter { it.level == level }
            }
            list.map { it.copy(isBookmarked = prefs.bookmarkedArticleIds.contains(it.id)) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BuddhismCatalogDataSource.articles,
        )

    // Educational Guide State: Yoga
    private val _yogaSearchQuery = MutableStateFlow("")
    val yogaSearchQuery: StateFlow<String> = _yogaSearchQuery.asStateFlow()

    private val _selectedYogaCategory = MutableStateFlow<String?>(null)
    val selectedYogaCategory: StateFlow<String?> = _selectedYogaCategory.asStateFlow()

    val filteredYogaArticles: StateFlow<List<EducationalArticle>> =
        combine(_yogaSearchQuery, _selectedYogaCategory, userPreferences) { query, category, prefs ->
            var list = YogaCatalogDataSource.search(query)
            if (category != null) {
                list = list.filter { it.categoryRu.equals(category, ignoreCase = true) }
            }
            list.map { it.copy(isBookmarked = prefs.bookmarkedArticleIds.contains(it.id)) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = YogaCatalogDataSource.articles,
        )

    // Recommended topics for home
    val recommendedArticles: StateFlow<List<EducationalArticle>> =
        userPreferences.combine(MutableStateFlow(sanctuaryRepository.getRecommendedArticles())) { prefs, recs ->
            recs.map { it.copy(isBookmarked = prefs.bookmarkedArticleIds.contains(it.id)) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = sanctuaryRepository.getRecommendedArticles(),
        )

    // Recently read articles for continue studying
    val continueReadingArticles: StateFlow<List<EducationalArticle>> =
        userPreferences.combine(MutableStateFlow(sanctuaryRepository.getAllEducationalArticles())) { prefs, all ->
            val recentIds = prefs.recentArticleIds
            if (recentIds.isEmpty()) {
                // Fallback to top 2 introductory articles
                listOf(
                    BuddhismCatalogDataSource.findById("buddhism_foundations")!!,
                    YogaCatalogDataSource.findById("yoga_definition")!!,
                )
            } else {
                recentIds.mapNotNull { id -> all.firstOrNull { it.id == id } }
                    .take(4)
                    .map { it.copy(isBookmarked = prefs.bookmarkedArticleIds.contains(it.id)) }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    // Bookmarked articles for Profile
    val bookmarkedArticles: StateFlow<List<EducationalArticle>> =
        userPreferences.combine(MutableStateFlow(sanctuaryRepository.getAllEducationalArticles())) { prefs, all ->
            all.filter { prefs.bookmarkedArticleIds.contains(it.id) }
                .map { it.copy(isBookmarked = true) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val quotes: List<DailyQuote> = sanctuaryRepository.getDailyQuotes()
    val meditationPractices: List<MeditationPractice> = sanctuaryRepository.getMeditationPractices()
    val chakras: List<ChakraInfo> = sanctuaryRepository.getChakras()
    val mantras: List<MantraInfo> = sanctuaryRepository.getMantras()

    // Phase 4: Chakras, Mantras, Audio & Encyclopedia
    val detailedChakras: List<ChakraDetail> =
        chakraCenterRepository?.getAllChakras() ?: ChakraCatalogDataSource.chakras

    val detailedMantras: List<MantraDetail> =
        chakraCenterRepository?.getAllMantras() ?: MantraCatalogDataSource.mantras

    val ambientBowlAsset: MantraAudioAsset =
        chakraCenterRepository?.getAmbientBowlAudio() ?: MantraCatalogDataSource.ambientBowlAudio

    val quartzBowlsAsset: MantraAudioAsset =
        MantraCatalogDataSource.quartzBowlsAmbientAudio

    val encyclopediaArticles: StateFlow<List<EncyclopediaArticle>> =
        (chakraCenterRepository?.observeEncyclopediaArticles()
            ?: MutableStateFlow(EncyclopediaCatalogDataSource.articles))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = EncyclopediaCatalogDataSource.articles,
            )

    val practiceSessions: StateFlow<List<ChakraPracticeSession>> =
        (chakraCenterRepository?.observePracticeSessions() ?: MutableStateFlow(emptyList()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    // Educational Guide Controls
    fun setBuddhismSearchQuery(query: String) {
        _buddhismSearchQuery.update { query }
    }

    fun setStudyLevelFilter(level: StudyLevel?) {
        _selectedStudyLevel.update { level }
    }

    fun setYogaSearchQuery(query: String) {
        _yogaSearchQuery.update { query }
    }

    fun setYogaCategoryFilter(category: String?) {
        _selectedYogaCategory.update { category }
    }

    fun getArticleById(id: String): EducationalArticle? {
        val article = sanctuaryRepository.getArticleById(id) ?: return null
        val isBookmarked = userPreferences.value.bookmarkedArticleIds.contains(id)
        return article.copy(isBookmarked = isBookmarked)
    }

    fun toggleArticleBookmark(articleId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleArticleBookmark(articleId)
        }
    }

    fun recordArticleRead(articleId: String) {
        viewModelScope.launch {
            preferencesRepository.recordArticleRead(articleId)
        }
    }

    // Audio Playback & Meditation Synchronization
    fun playOrToggleMantra(mantra: MantraDetail) {
        mantraAudioManager?.playOrToggleMantra(mantra)
    }

    fun playOrToggleAsset(asset: MantraAudioAsset) {
        mantraAudioManager?.playOrToggleAsset(asset)
    }

    fun togglePlayPauseActiveAudio() {
        mantraAudioManager?.togglePlayPauseActive()
    }

    fun toggleAudioLoop() {
        mantraAudioManager?.toggleLooping()
    }

    fun setAudioLoop(enabled: Boolean) {
        mantraAudioManager?.setLooping(enabled)
    }

    fun setAudioSpeed(speed: Float) {
        mantraAudioManager?.setPlaybackSpeed(speed)
    }

    fun setAudioVolume(volume: Float) {
        mantraAudioManager?.setVolume(volume)
    }

    fun seekAudio(positionMs: Long) {
        mantraAudioManager?.seekTo(positionMs)
    }

    fun toggleAmbientBowl() {
        mantraAudioManager?.toggleAmbientBowl(ambientBowlAsset)
    }

    fun startAmbientBowl(asset: MantraAudioAsset = ambientBowlAsset) {
        mantraAudioManager?.startAmbientBowl(asset)
    }

    fun stopAmbientBowl() {
        mantraAudioManager?.stopAmbientBowl()
    }

    fun startMeditationSession(
        mantra: MantraDetail? = null,
        soundscape: MantraAudioAsset? = ambientBowlAsset,
        isLooping: Boolean = true,
    ) {
        mantraAudioManager?.startMeditationSession(mantra, soundscape, isLooping)
    }

    fun pauseMeditationSession() {
        mantraAudioManager?.pauseMeditationSession()
    }

    fun resumeMeditationSession() {
        mantraAudioManager?.resumeMeditationSession()
    }

    fun stopMeditationSession(playEndingBell: Boolean = true) {
        mantraAudioManager?.stopMeditationSession(playEndingBell)
    }

    fun playMeditationEndingBell() {
        mantraAudioManager?.playGradualEndingBell()
    }

    fun stopAllAudio() {
        mantraAudioManager?.stopAll()
    }

    // User Preferences & Goals
    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            preferencesRepository.setThemePreference(preference)
        }
    }

    fun setTraditionFilter(filter: TraditionFilter) {
        viewModelScope.launch {
            preferencesRepository.setTraditionFilter(filter)
        }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch {
            preferencesRepository.setLanguageCode(code)
        }
    }

    fun recordCompletedMeditation(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.recordCompletedMeditation(minutes)
        }
    }

    fun toggleFavoriteChakra(chakraId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoriteChakra(chakraId)
        }
    }

    fun toggleFavoriteMantra(mantraId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoriteMantra(mantraId)
        }
    }

    fun updateDailyPracticeGoals(sessionsGoal: Int, mantraRepsGoal: Int) {
        viewModelScope.launch {
            preferencesRepository.updateDailyPracticeGoals(sessionsGoal, mantraRepsGoal)
        }
    }

    fun recordPracticeSession(session: ChakraPracticeSession) {
        viewModelScope.launch {
            chakraCenterRepository?.recordPracticeSession(session)
        }
    }

    fun downloadArticleOffline(articleId: String) {
        viewModelScope.launch {
            chakraCenterRepository?.downloadArticleOffline(articleId)
        }
    }

    fun removeDownloadedArticle(articleId: String) {
        viewModelScope.launch {
            chakraCenterRepository?.removeDownloadedArticle(articleId)
        }
    }

    fun downloadAllArticlesOffline() {
        viewModelScope.launch {
            chakraCenterRepository?.downloadAllArticlesOffline()
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val sanctuaryRepository: SanctuaryRepository = CuratedSanctuaryRepository(),
        private val chakraCenterRepository: ChakraCenterRepository? = null,
        private val mantraAudioManager: MantraAudioManager? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                preferencesRepository = preferencesRepository,
                sanctuaryRepository = sanctuaryRepository,
                chakraCenterRepository = chakraCenterRepository,
                mantraAudioManager = mantraAudioManager,
            ) as T
        }
    }
}
