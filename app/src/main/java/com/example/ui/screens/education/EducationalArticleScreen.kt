package com.example.ui.screens.education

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.source.BuddhismCatalogDataSource
import com.example.data.source.YogaCatalogDataSource
import com.example.domain.model.EducationalArticle
import com.example.domain.model.Tradition

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationalArticleScreen(
    article: EducationalArticle?,
    onNavigateBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenRelatedArticle: (String) -> Unit,
    onOpenChakra: (String) -> Unit,
    onOpenMantra: (String) -> Unit,
    onRecordRead: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (article == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFCFAF7)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Статья не найдена", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    LaunchedEffect(article.id) {
        onRecordRead(article.id)
    }

    val warmBg = Color(0xFFFCFAF7)
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val traditionAccent = if (article.tradition == Tradition.BUDDHISM) {
        Color(0xFF8B5A2B)
    } else {
        Color(0xFF4A6B53)
    }
    val highlightContainer = if (article.tradition == Tradition.BUDDHISM) {
        Color(0xFFF9F3EC)
    } else {
        Color(0xFFF1F6F2)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(warmBg)
            .testTag("educational_article_screen"),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        // Top Navigation Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .testTag("article_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = textPrimary,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleBookmark(article.id) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .testTag("article_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Закладка",
                            tint = if (article.isBookmarked) traditionAccent else textSecondary,
                        )
                    }
                }
            }
        }

        // Header Metadata: Tradition, Category, Level, Reading Time
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(highlightContainer)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = stringResource(article.tradition.labelRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                            ),
                            color = traditionAccent,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = article.categoryRu,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = textSecondary,
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${article.readingMinutes} мин",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Russian Title
                Text(
                    text = article.titleRu,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 36.sp,
                    ),
                    color = textPrimary,
                )

                // Original Title & Transliteration
                if (article.originalTitle != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${article.originalTitle}  ·  ${article.transliteratedTitle ?: ""}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            color = traditionAccent,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Summary Editorial Callout Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = highlightContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = article.summaryRu,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = textPrimary,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        }

        // Detailed Explanation
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Text(
                    text = "Суть и учение",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = textPrimary,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = article.detailedExplanation,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 27.sp,
                            color = textPrimary,
                        ),
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        }

        // Key Concepts Cards
        if (article.keyConcepts.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Ключевые термины и понятия",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            items(items = article.keyConcepts) { concept ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 5.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = concept.term,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = textPrimary,
                            )
                            if (concept.transliteration != null) {
                                Text(
                                    text = concept.transliteration,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Serif),
                                    color = traditionAccent,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = concept.definition,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = textSecondary,
                        )
                    }
                }
            }
        }

        // Historical Context
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = traditionAccent,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Исторический контекст",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.historicalContext,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Practical Significance
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 0.5.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = traditionAccent,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Значение для современной практики",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.practicalSignificance,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Associated Chakra Shortcut
        if (article.associatedChakraId != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenChakra(article.associatedChakraId) }
                        .testTag("article_associated_chakra_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF2E3D32),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FilterVintage,
                                contentDescription = null,
                                tint = Color(0xFFD4AF37),
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Связанный энергетический центр",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    ),
                                )
                                Text(
                                    text = "Исследовать янтра-символику, биджу и созерцание",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD0D7D2),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Associated Mantra Shortcut
        if (article.associatedMantraId != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenMantra(article.associatedMantraId) }
                        .testTag("article_associated_mantra_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF382E25),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = Color(0xFFE5C07B),
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Священная мантра и аудио",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    ),
                                )
                                Text(
                                    text = "Слушать традиционную речитацию и практику джапы",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD8D0C5),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Related Topics
        if (article.relatedTopicIds.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Text(
                        text = "Связанные темы для изучения",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = textPrimary,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        article.relatedTopicIds.forEach { topicId ->
                            val relatedArticle = BuddhismCatalogDataSource.findById(topicId)
                                ?: YogaCatalogDataSource.findById(topicId)
                            val title = relatedArticle?.titleRu ?: topicId

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                shadowElevation = 0.5.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onOpenRelatedArticle(topicId) }
                                    .testTag("related_topic_$topicId"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = traditionAccent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                        color = textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Further Reading Sources
        if (article.furtherReading.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Первоисточники и литература",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = textPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    article.furtherReading.forEach { source ->
                        Text(
                            text = "• $source",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
