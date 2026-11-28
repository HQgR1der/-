package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SanctuaryDatabase
import com.example.data.repository.CuratedSanctuaryRepository
import com.example.data.source.BuddhismCatalogDataSource
import com.example.data.source.MantraCatalogDataSource
import com.example.data.source.YogaCatalogDataSource
import com.example.domain.model.StudyLevel
import com.example.domain.model.Tradition
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "ru")
class ExampleRobolectricTest {

    private lateinit var db: SanctuaryDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SanctuaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Obitel in Russian`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Обитель", appName)
    }

    @Test
    fun `repository preserves distinct Buddhism and Yoga traditions`() {
        val repo = CuratedSanctuaryRepository()
        val articles = repo.getAllEducationalArticles()
        assertTrue(articles.any { it.tradition == Tradition.BUDDHISM })
        assertTrue(articles.any { it.tradition == Tradition.YOGA })
        assertEquals(7, repo.getChakras().size)
    }

    @Test
    fun `buddhism catalog contains all 21 requested topics and supports filtering`() {
        val articles = BuddhismCatalogDataSource.articles
        assertEquals(21, articles.size)

        val beginner = BuddhismCatalogDataSource.filterByLevel(StudyLevel.BEGINNER)
        assertTrue(beginner.isNotEmpty())

        val searchResult = BuddhismCatalogDataSource.search("шуньята")
        assertTrue(searchResult.any { it.id == "shunyata" })
    }

    @Test
    fun `yoga catalog contains all 32 topics across all 5 categories`() {
        val articles = YogaCatalogDataSource.articles
        assertEquals(32, articles.size)

        val categories = YogaCatalogDataSource.getCategories()
        assertEquals(5, categories.size)
        categories.forEach { cat ->
            val items = YogaCatalogDataSource.filterByCategory(cat)
            assertTrue("Category $cat should not be empty", items.isNotEmpty())
        }

        val searchResult = YogaCatalogDataSource.search("патанджали")
        assertTrue(searchResult.any { it.id == "yoga_sutras_patanjali" })
    }

    @Test
    fun `bundled raw audio assets are attached to mantras and soundscapes`() {
        val om = MantraCatalogDataSource.findById("om_pranava")
        assertNotNull(om?.audioAsset?.rawResId)

        val lam = MantraCatalogDataSource.findById("bija_lam")
        assertNotNull(lam?.audioAsset?.rawResId)

        assertNotNull(MantraCatalogDataSource.ambientBowlAudio.rawResId)
        assertNotNull(MantraCatalogDataSource.meditationBellAudio.rawResId)
    }
}
