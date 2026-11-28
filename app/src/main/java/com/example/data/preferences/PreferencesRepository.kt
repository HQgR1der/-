package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemePreference
import com.example.domain.model.TraditionFilter
import com.example.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sanctuaryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "obitel_preferences",
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TRADITION_FILTER = stringPreferencesKey("tradition_filter")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val COMPLETED_SESSIONS = intPreferencesKey("completed_sessions")
        val TOTAL_MINUTES = intPreferencesKey("total_minutes")
        val BOOKMARKED_ARTICLES = stringSetPreferencesKey("bookmarked_articles")
        val RECENT_ARTICLES = stringPreferencesKey("recent_articles")
        val FAVORITE_CHAKRAS = stringSetPreferencesKey("favorite_chakras")
        val FAVORITE_MANTRAS = stringSetPreferencesKey("favorite_mantras")
        val DAILY_GOAL_SESSIONS = intPreferencesKey("daily_goal_sessions")
        val DAILY_GOAL_REPS = intPreferencesKey("daily_goal_reps")
    }

    val userPreferences: Flow<UserPreferences> = context.sanctuaryDataStore.data.map { prefs ->
        val themeKey = prefs[Keys.THEME_MODE] ?: ThemePreference.LIGHT.key
        val theme = ThemePreference.entries.firstOrNull { it.key == themeKey } ?: ThemePreference.LIGHT

        val filterName = prefs[Keys.TRADITION_FILTER] ?: TraditionFilter.ALL.name
        val filter = TraditionFilter.entries.firstOrNull { it.name == filterName } ?: TraditionFilter.ALL

        val recentList = (prefs[Keys.RECENT_ARTICLES] ?: "")
            .split(",")
            .filter { it.isNotBlank() }

        UserPreferences(
            themePreference = theme,
            traditionFilter = filter,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ru",
            completedSessions = prefs[Keys.COMPLETED_SESSIONS] ?: 0,
            totalMeditationMinutes = prefs[Keys.TOTAL_MINUTES] ?: 0,
            bookmarkedArticleIds = prefs[Keys.BOOKMARKED_ARTICLES] ?: emptySet(),
            recentArticleIds = recentList,
            favoriteChakraIds = prefs[Keys.FAVORITE_CHAKRAS] ?: emptySet(),
            favoriteMantraIds = prefs[Keys.FAVORITE_MANTRAS] ?: emptySet(),
            dailyPracticeGoalSessions = (prefs[Keys.DAILY_GOAL_SESSIONS] ?: 1).coerceIn(1, 20),
            dailyMantraGoalReps = (prefs[Keys.DAILY_GOAL_REPS] ?: 108).coerceIn(9, 1080),
        )
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = preference.key
        }
    }

    suspend fun setTraditionFilter(filter: TraditionFilter) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.TRADITION_FILTER] = filter.name
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = code
        }
    }

    suspend fun toggleArticleBookmark(articleId: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_ARTICLES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(articleId)) {
                current.remove(articleId)
            }
            prefs[Keys.BOOKMARKED_ARTICLES] = current
        }
    }

    suspend fun recordArticleRead(articleId: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val existing = (prefs[Keys.RECENT_ARTICLES] ?: "")
                .split(",")
                .filter { it.isNotBlank() && it != articleId }
                .toMutableList()
            existing.add(0, articleId)
            val trimmed = existing.take(10).joinToString(",")
            prefs[Keys.RECENT_ARTICLES] = trimmed
        }
    }

    suspend fun recordCompletedMeditation(minutes: Int) {
        if (minutes <= 0) return
        context.sanctuaryDataStore.edit { prefs ->
            val currentSessions = prefs[Keys.COMPLETED_SESSIONS] ?: 0
            val currentMinutes = prefs[Keys.TOTAL_MINUTES] ?: 0
            prefs[Keys.COMPLETED_SESSIONS] = currentSessions + 1
            prefs[Keys.TOTAL_MINUTES] = currentMinutes + minutes
        }
    }

    suspend fun toggleFavoriteChakra(chakraId: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CHAKRAS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(chakraId)) {
                current.remove(chakraId)
            }
            prefs[Keys.FAVORITE_CHAKRAS] = current
        }
    }

    suspend fun toggleFavoriteMantra(mantraId: String) {
        context.sanctuaryDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_MANTRAS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(mantraId)) {
                current.remove(mantraId)
            }
            prefs[Keys.FAVORITE_MANTRAS] = current
        }
    }

    suspend fun updateDailyPracticeGoals(sessionsGoal: Int, mantraRepsGoal: Int) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_SESSIONS] = sessionsGoal.coerceIn(1, 20)
            prefs[Keys.DAILY_GOAL_REPS] = mantraRepsGoal.coerceIn(9, 1080)
        }
    }
}
