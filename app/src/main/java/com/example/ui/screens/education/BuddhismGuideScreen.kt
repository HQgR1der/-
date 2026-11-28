package com.example.ui.screens.education

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.EducationalArticle
import com.example.domain.model.StudyLevel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuddhismGuideScreen(
    articles: List<EducationalArticle>,
    searchQuery: String,
    selectedLevel: StudyLevel?,
    onSearchChange: (String) -> Unit,
    onLevelSelect: (StudyLevel?) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warmBg = Color(0xFFFCFAF7)
    val cardBg = Color.White
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val buddhismAccent = Color(0xFF8B5A2B)
    val chipSelectedBg = Color(0xFFF3ECE4)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(warmBg)
            .testTag("buddhism_guide_screen"),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        // Top app bar with back navigation and title
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .testTag("buddhism_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = textPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Энциклопедия",
                        style = MaterialTheme.typography.labelLarge,
                        color = textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Буддизм",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                    ),
                    color = textPrimary,
                )

                Text(
                    text = "Путь Пробуждения, сострадания и освобождения ума",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        // Search Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("buddhism_search_input"),
                    placeholder = {
                        Text(
                            text = "Поиск тем, понятий и терминов...",
                            color = textSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = textSecondary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Очистить",
                                    tint = textSecondary,
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = buddhismAccent,
                        unfocusedBorderColor = Color(0xFFE5E5E5),
                    ),
                    singleLine = true,
                )
            }
        }

        // Level Filter Chips
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedLevel == null,
                        onClick = { onLevelSelect(null) },
                        label = { Text("Все уровни (${articles.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipSelectedBg,
                            selectedLabelColor = buddhismAccent,
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("filter_level_all"),
                    )
                }

                StudyLevel.entries.forEach { level ->
                    item {
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { onLevelSelect(if (selectedLevel == level) null else level) },
                            label = { Text(stringResource(level.labelRes)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipSelectedBg,
                                selectedLabelColor = buddhismAccent,
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("filter_level_${level.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // List of Articles
        if (articles.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "По вашему запросу ничего не найдено",
                            style = MaterialTheme.typography.bodyLarge,
                            color = textSecondary,
                        )
                    }
                }
            }
        } else {
            items(items = articles, key = { it.id }) { article ->
                BuddhismArticleCard(
                    article = article,
                    onClick = { onOpenArticle(article.id) },
                    onToggleBookmark = { onToggleBookmark(article.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuddhismArticleCard(
    article: EducationalArticle,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardBg = Color.White
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val accentBrown = Color(0xFF8B5A2B)
    val tagBg = Color(0xFFF7F5F2)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("article_card_${article.id}"),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            // Header: Category, Level & Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(tagBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = article.categoryRu,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = accentBrown,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(article.level.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (article.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Закладка",
                        tint = if (article.isBookmarked) accentBrown else textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = article.titleRu,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                ),
                color = textPrimary,
            )

            // Original Title
            if (article.originalTitle != null) {
                Text(
                    text = "${article.originalTitle} · ${article.transliteratedTitle ?: ""}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Serif),
                    color = accentBrown,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Summary
            Text(
                text = article.summaryRu,
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Key concepts preview
            if (article.keyConcepts.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    article.keyConcepts.take(2).forEach { concept ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFAF6F0))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = concept.term,
                                style = MaterialTheme.typography.labelSmall,
                                color = textPrimary,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Footer: Reading time
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = textSecondary,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${article.readingMinutes} мин чтения",
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondary,
                )
            }
        }
    }
}
