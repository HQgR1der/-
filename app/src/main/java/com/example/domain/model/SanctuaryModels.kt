package com.example.domain.model

import androidx.annotation.StringRes
import com.example.R

enum class Tradition(
    @StringRes val labelRes: Int,
    val key: String,
) {
    BUDDHISM(labelRes = R.string.tradition_buddhism, key = "buddhism"),
    YOGA(labelRes = R.string.tradition_yoga, key = "yoga"),
}

enum class TraditionFilter(@StringRes val labelRes: Int) {
    ALL(R.string.tradition_all),
    BUDDHISM(R.string.tradition_buddhism),
    YOGA(R.string.tradition_yoga),
}

enum class ThemePreference(@StringRes val labelRes: Int, val key: String) {
    LIGHT(R.string.profile_theme_light, "light"),
    DARK(R.string.profile_theme_dark, "dark"),
    SYSTEM(R.string.profile_theme_system, "system"),
}

data class DailyQuote(
    val id: String,
    val text: String,
    val sourceTitle: String,
    val citation: String,
    val tradition: Tradition,
)

data class MeditationPractice(
    val id: String,
    val title: String,
    val sanskritOrPaliName: String,
    val tradition: Tradition,
    val description: String,
    val recommendedMinutes: Int,
    val inhaleSeconds: Int,
    val exhaleSeconds: Int,
)

data class ChakraInfo(
    val id: String,
    val order: Int,
    val nameRu: String,
    val sanskritName: String,
    val bijaMantra: String,
    val sanskritGlyph: String,
    val element: String,
    val location: String,
    val contemplativeFocus: String,
    val colorHex: Long,
)

data class MantraInfo(
    val id: String,
    val title: String,
    val originalScript: String,
    val transliteration: String,
    val tradition: Tradition,
    val lineageNote: String,
    val meaning: String,
)

data class UserPreferences(
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val traditionFilter: TraditionFilter = TraditionFilter.ALL,
    val languageCode: String = "ru",
    val completedSessions: Int = 0,
    val totalMeditationMinutes: Int = 0,
    val bookmarkedArticleIds: Set<String> = emptySet(),
    val recentArticleIds: List<String> = emptyList(),
    val favoriteChakraIds: Set<String> = emptySet(),
    val favoriteMantraIds: Set<String> = emptySet(),
    val dailyPracticeGoalSessions: Int = 1,
    val dailyMantraGoalReps: Int = 108,
)
