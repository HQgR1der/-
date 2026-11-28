package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.domain.model.EducationalArticle
import com.example.domain.model.ThemePreference
import com.example.domain.model.Tradition
import com.example.domain.model.TraditionFilter
import com.example.domain.model.UserPreferences
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.LotusOrnament
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SectionHeader

@Composable
fun ProfileScreen(
    preferences: UserPreferences,
    savedArticles: List<EducationalArticle>,
    onThemeChanged: (ThemePreference) -> Unit,
    onTraditionFilterChanged: (TraditionFilter) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val warmBg = Color(0xFFFCFAF7)
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(warmBg)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Profile Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = Color.White,
                        shape = CircleShape,
                        shadowElevation = 0.5.dp,
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            LotusOrnament(
                                modifier = Modifier.size(28.dp),
                                color = Color(0xFF8B5A2B),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.profile_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textSecondary,
                        )
                    }
                }
            }

            // Stats: Completed Sessions & Minutes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.profile_stats_section))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 0.5.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatColumn(
                                value = preferences.completedSessions.toString(),
                                label = stringResource(R.string.profile_sessions_label),
                                modifier = Modifier.weight(1f),
                            )
                            VerticalDivider(
                                thickness = 0.8.dp,
                                color = Color(0xFFEEEEEE),
                                modifier = Modifier.fillMaxHeight(),
                            )
                            StatColumn(
                                value = preferences.totalMeditationMinutes.toString(),
                                label = stringResource(R.string.profile_minutes_label),
                                modifier = Modifier.weight(1f),
                            )
                            VerticalDivider(
                                thickness = 0.8.dp,
                                color = Color(0xFFEEEEEE),
                                modifier = Modifier.fillMaxHeight(),
                            )
                            StatColumn(
                                value = savedArticles.size.toString(),
                                label = "Сохранено",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Saved Articles Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Сохранённые статьи (${savedArticles.size})")

                    if (savedArticles.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Вы пока не сохранили ни одной статьи",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        savedArticles.forEach { article ->
                            SavedArticleRow(
                                article = article,
                                onClick = { onOpenArticle(article.id) },
                                onRemoveBookmark = { onToggleBookmark(article.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Tradition Filter Settings
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.profile_tradition_focus_label))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TraditionFilter.entries.forEach { filter ->
                            EditorialPillChip(
                                selected = preferences.traditionFilter == filter,
                                onClick = { onTraditionFilterChanged(filter) },
                                label = stringResource(filter.labelRes),
                                modifier = Modifier.testTag("profile_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Theme Preference Settings
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.profile_theme_label))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreference.entries.forEach { theme ->
                            EditorialPillChip(
                                selected = preferences.themePreference == theme,
                                onClick = { onThemeChanged(theme) },
                                label = stringResource(theme.labelRes),
                                modifier = Modifier.testTag("profile_theme_${theme.key}"),
                            )
                        }
                    }
                }
            }

            // Language Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.profile_language_label))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Translate,
                                    contentDescription = null,
                                    tint = Color(0xFF8B5A2B),
                                    modifier = Modifier.size(22.dp),
                                )
                                Column {
                                    Text(
                                        text = "Русский язык",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = textPrimary,
                                    )
                                    Text(
                                        text = "Основной язык интерфейса и энциклопедии",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // About Sanctuary App
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Обитель",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                        )
                        Text(
                            text = "Энциклопедия буддизма, философии йоги, энергетических центров и созерцательных практик.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = textSecondary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF222222),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF717171),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SavedArticleRow(
    article: EducationalArticle,
    onClick: () -> Unit,
    onRemoveBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val accent = if (article.tradition == Tradition.BUDDHISM) Color(0xFF8B5A2B) else Color(0xFF4A6B53)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 0.5.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("saved_article_${article.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(article.tradition.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${article.readingMinutes} мин",
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.titleRu,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onRemoveBookmark) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Удалить из сохранённых",
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
