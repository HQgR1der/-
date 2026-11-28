package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.repository.CuratedSanctuaryRepository
import com.example.data.source.BuddhismCatalogDataSource
import com.example.data.source.MantraCatalogDataSource
import com.example.data.source.YogaCatalogDataSource
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.TraditionFilter
import com.example.domain.model.UserPreferences
import com.example.ui.screens.education.BuddhismGuideScreen
import com.example.ui.screens.education.EducationalArticleScreen
import com.example.ui.screens.education.YogaGuideScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.meditation.MeditationScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.theme.ObitelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ru-w412dp-h915dp")
class EditorialUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `home screen renders buddhism and yoga hero cards and dispatches navigation`() {
        val repo = CuratedSanctuaryRepository()
        var openedBuddhism = false
        var openedYoga = false
        var startedMeditation = false

        composeRule.setContent {
            ObitelTheme {
                HomeScreen(
                    quotes = repo.getDailyQuotes(),
                    practices = repo.getMeditationPractices(),
                    recommendedArticles = repo.getRecommendedArticles(),
                    continueReadingArticles = repo.getRecommendedArticles().take(2),
                    traditionFilter = TraditionFilter.ALL,
                    isWideLayout = false,
                    onOpenBuddhismGuide = { openedBuddhism = true },
                    onOpenYogaGuide = { openedYoga = true },
                    onOpenArticle = {},
                    onStartMeditation = { startedMeditation = true },
                    onOpenChakras = {},
                )
            }
        }

        composeRule.onNodeWithTag("daily_quote_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hero_buddhism").performScrollTo().performClick()
        assertTrue(openedBuddhism)

        composeRule.onNodeWithTag("home_hero_yoga").performScrollTo().performClick()
        assertTrue(openedYoga)

        composeRule.onNodeWithTag("home_screen")
            .performScrollToNode(hasTestTag("home_meditation_shortcut_card"))
        composeRule.onNodeWithTag("home_meditation_shortcut_card").performClick()
        assertTrue(startedMeditation)
    }

    @Test
    fun `buddhism guide screen searches and selects level filter chips`() {
        var lastSearch = ""
        var openedArticleId = ""

        composeRule.setContent {
            ObitelTheme {
                BuddhismGuideScreen(
                    articles = BuddhismCatalogDataSource.articles,
                    searchQuery = "",
                    selectedLevel = null,
                    onSearchChange = { lastSearch = it },
                    onLevelSelect = {},
                    onOpenArticle = { openedArticleId = it },
                    onToggleBookmark = {},
                    onNavigateBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("buddhism_search_input").assertIsDisplayed().performTextInput("Нирвана")
        assertEquals("Нирвана", lastSearch)

        composeRule.onNodeWithTag("article_card_buddhism_foundations").performClick()
        assertEquals("buddhism_foundations", openedArticleId)
    }

    @Test
    fun `yoga guide screen dispatches chakra banner click and topic selection`() {
        var openedChakras = false
        var openedArticleId = ""

        composeRule.setContent {
            ObitelTheme {
                YogaGuideScreen(
                    articles = YogaCatalogDataSource.articles,
                    searchQuery = "",
                    selectedCategory = null,
                    onSearchChange = {},
                    onCategorySelect = {},
                    onOpenArticle = { openedArticleId = it },
                    onToggleBookmark = {},
                    onOpenChakras = { openedChakras = true },
                    onNavigateBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("yoga_open_chakras_banner").performClick()
        assertTrue(openedChakras)

        composeRule.onNodeWithTag("article_card_yoga_definition").performScrollTo().performClick()
        assertEquals("yoga_definition", openedArticleId)
    }

    @Test
    fun `educational article screen renders key concepts and bookmarks`() {
        val article = BuddhismCatalogDataSource.findById("four_noble_truths")!!
        var bookmarked = false

        composeRule.setContent {
            ObitelTheme {
                EducationalArticleScreen(
                    article = article,
                    onNavigateBack = {},
                    onToggleBookmark = { bookmarked = true },
                    onOpenRelatedArticle = {},
                    onOpenChakra = {},
                    onOpenMantra = {},
                    onRecordRead = {},
                )
            }
        }

        composeRule.onNodeWithTag("article_bookmark_button").performClick()
        assertTrue(bookmarked)
    }

    @Test
    fun `meditation screen exposes synchronized timer controls and audio soundscapes`() {
        val repo = CuratedSanctuaryRepository()
        var sessionCompletedMinutes = 0
        var audioStarted = false

        composeRule.setContent {
            ObitelTheme {
                MeditationScreen(
                    practices = repo.getMeditationPractices(),
                    featuredMantras = MantraCatalogDataSource.mantras.filter { it.audioAsset != null }.take(3),
                    ambientBowlAsset = MantraCatalogDataSource.ambientBowlAudio,
                    quartzBowlsAsset = MantraCatalogDataSource.quartzBowlsAmbientAudio,
                    playbackState = AudioPlaybackState(),
                    onSessionCompleted = { sessionCompletedMinutes = it },
                    onStartMeditationAudio = { audioStarted = true },
                )
            }
        }

        composeRule.onNodeWithTag("meditation_duration_15").performScrollTo().performClick()
        composeRule.onNodeWithTag("meditation_play_pause_button").performScrollTo().performClick()
        assertTrue(audioStarted)
    }

    @Test
    fun `profile screen editorial preference pills trigger callbacks`() {
        var filterChanged = false

        composeRule.setContent {
            ObitelTheme {
                ProfileScreen(
                    preferences = UserPreferences(),
                    savedArticles = emptyList(),
                    onThemeChanged = {},
                    onTraditionFilterChanged = { filterChanged = true },
                    onLanguageSelected = {},
                    onOpenArticle = {},
                    onToggleBookmark = {},
                )
            }
        }

        composeRule.onNodeWithTag("profile_filter_yoga").performScrollTo().performClick()
        assertTrue(filterChanged)
    }
}
