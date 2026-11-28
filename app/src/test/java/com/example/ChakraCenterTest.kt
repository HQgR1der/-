package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SanctuaryDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ChakraCenterRepository
import com.example.data.source.ChakraCatalogDataSource
import com.example.data.source.EncyclopediaCatalogDataSource
import com.example.data.source.MantraCatalogDataSource
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.UserPreferences
import com.example.ui.screens.chakras.ChakraMeditationScreen
import com.example.ui.screens.chakras.ChakrasScreen
import com.example.ui.theme.ObitelTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ru-w412dp-h915dp")
class ChakraCenterTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: SanctuaryDatabase
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SanctuaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `seven chakras catalog matches traditional bija and sahasrara silence`() {
        val chakras = ChakraCatalogDataSource.chakras
        assertEquals(7, chakras.size)
        assertEquals(listOf("LAṂ", "VAṂ", "RAṂ", "YAṂ", "HAṂ", "OṂ"), chakras.take(6).map { it.bijaTranslitIast })
        val sahasrara = chakras.last()
        assertEquals("sahasrara", sahasrara.id)
        assertFalse(sahasrara.hasEstablishedBija)
        assertTrue(sahasrara.bijaTranslitIast.contains("тишина", ignoreCase = true))
    }

    @Test
    fun `mantra library includes required Buddhist and Hindu mantras and verified Wikimedia audio`() {
        val mantras = MantraCatalogDataSource.mantras
        val ids = mantras.map { it.id }.toSet()
        assertTrue("om_pranava" in ids)
        assertTrue("om_mani_padme_hum" in ids)
        assertTrue("om_namah_shivaya" in ids)
        assertTrue("gayatri_mantra" in ids)
        assertTrue("mahamrityunjaya" in ids)
        assertTrue("ti_sarana" in ids)
        assertTrue("prajnaparamita_mantra" in ids)

        val audioTracks = mantras.mapNotNull { it.audioAsset }
        assertTrue(audioTracks.size >= 5)
        audioTracks.forEach { asset ->
            assertNotNull(asset.rawResId)
            assertTrue(asset.license.isNotBlank())
            assertTrue(asset.performerOrAuthor.isNotBlank())
        }
    }

    @Test
    fun `encyclopedia supports offline download and removal in Room`() = runTest {
        val repo = ChakraCenterRepository(db.chakraPracticeDao())
        val initial = repo.observeEncyclopediaArticles().first()
        assertEquals(10, initial.size)
        assertTrue(initial.none { it.isDownloadedOffline })

        repo.downloadArticleOffline("history_of_chakras")
        val afterOne = repo.observeEncyclopediaArticles().first()
        assertTrue(afterOne.first { it.id == "history_of_chakras" }.isDownloadedOffline)
        assertNotNull(repo.getArticleById("history_of_chakras"))

        repo.downloadAllArticlesOffline()
        val afterAll = repo.observeEncyclopediaArticles().first()
        assertTrue(afterAll.all { it.isDownloadedOffline })

        repo.removeDownloadedArticle("history_of_chakras")
        val afterDelete = repo.observeEncyclopediaArticles().first()
        assertFalse(afterDelete.first { it.id == "history_of_chakras" }.isDownloadedOffline)
    }

    @Test
    fun `chakra practice sessions and goals persist in Room and DataStore`() = runTest {
        val repo = ChakraCenterRepository(db.chakraPracticeDao())
        val prefsRepo = PreferencesRepository(context)

        repo.recordPracticeSession(
            ChakraPracticeSession(
                chakraId = "anahata",
                chakraNameRu = "Анахата",
                mantraId = "bija_yam",
                mantraTitleRu = "Биджа-мантра Анахаты: ЯМ",
                targetRepetitions = 108,
                completedRepetitions = 108,
                durationSeconds = 320,
                usedMantraAudio = false,
                usedAmbientBowl = true,
                completedAtEpochMs = 1_700_000_000_000L,
            ),
        )

        val sessions = repo.observePracticeSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(108, sessions.first().completedRepetitions)
        assertTrue(sessions.first().usedAmbientBowl)

        prefsRepo.toggleFavoriteChakra("anahata")
        prefsRepo.toggleFavoriteMantra("om_mani_padme_hum")
        prefsRepo.updateDailyPracticeGoals(sessionsGoal = 3, mantraRepsGoal = 216)

        val prefs = prefsRepo.userPreferences.first()
        assertTrue("anahata" in prefs.favoriteChakraIds)
        assertTrue("om_mani_padme_hum" in prefs.favoriteMantraIds)
        assertEquals(3, prefs.dailyPracticeGoalSessions)
        assertEquals(216, prefs.dailyMantraGoalReps)
    }

    @Test
    fun `chakras screen diagram selection and tab switching works`() {
        var openedDetailId: String? = null
        composeRule.setContent {
            ObitelTheme {
                ChakrasScreen(
                    chakras = ChakraCatalogDataSource.chakras,
                    mantras = MantraCatalogDataSource.mantras,
                    articles = EncyclopediaCatalogDataSource.articles,
                    practiceSessions = emptyList(),
                    preferences = UserPreferences(),
                    playbackState = AudioPlaybackState(),
                    onOpenChakraDetail = { openedDetailId = it },
                    onStartChakraMeditation = { _, _ -> },
                    onToggleFavoriteChakra = {},
                    onToggleFavoriteMantra = {},
                    onPlayMantra = {},
                    onToggleLoop = {},
                    onSpeedChange = {},
                    onVolumeChange = {},
                    onSeekAudio = {},
                    onDownloadMantraAudio = {},
                    onOpenArticle = {},
                    onToggleArticleOffline = {},
                    onDownloadAllArticlesOffline = {},
                    onUpdateDailyGoals = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithTag("chakra_node_muladhara").performScrollTo().performClick()
        composeRule.onNodeWithTag("spotlight_open_details_muladhara").performScrollTo().performClick()
        assertEquals("muladhara", openedDetailId)

        composeRule.onNodeWithTag("chakras_tab_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("mantra_search_input").assertIsDisplayed()

        composeRule.onNodeWithTag("chakras_tab_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("encyclopedia_download_all_button").assertIsDisplayed()
    }

    @Test
    fun `chakra meditation screen counts repetitions and saves session`() {
        val chakra = ChakraCatalogDataSource.chakras.first { it.id == "anahata" }
        val mantra = MantraCatalogDataSource.findById("bija_yam")
        val omFallback = MantraCatalogDataSource.findById("om_pranava")
        var savedSession: ChakraPracticeSession? = null

        composeRule.setContent {
            ObitelTheme {
                ChakraMeditationScreen(
                    chakra = chakra,
                    mantra = mantra,
                    fallbackOmMantra = omFallback,
                    ambientBowlAsset = MantraCatalogDataSource.ambientBowlAudio,
                    playbackState = AudioPlaybackState(),
                    onBack = {},
                    onToggleMantraAudio = {},
                    onToggleLoop = {},
                    onToggleAmbientBowl = {},
                    onStopAudio = {},
                    onCompletePractice = { savedSession = it },
                )
            }
        }

        composeRule.onNodeWithTag("rep_preset_108").performScrollTo().performClick()
        composeRule.onNodeWithTag("meditation_rep_tap_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("meditation_rep_tap_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("meditation_rep_counter_text").performScrollTo().assertTextContains("2 / 108")

        composeRule.onNodeWithTag("meditation_complete_button").performScrollTo().performClick()
        assertNotNull(savedSession)
        assertEquals(108, savedSession?.targetRepetitions)
        assertEquals(2, savedSession?.completedRepetitions)
        assertEquals("anahata", savedSession?.chakraId)
    }
}
