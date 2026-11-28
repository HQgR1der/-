package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.DailyQuote
import com.example.domain.model.EducationalArticle
import com.example.domain.model.MeditationPractice
import com.example.domain.model.Tradition
import com.example.domain.model.TraditionFilter

@Composable
fun HomeScreen(
    quotes: List<DailyQuote>,
    practices: List<MeditationPractice>,
    recommendedArticles: List<EducationalArticle>,
    continueReadingArticles: List<EducationalArticle>,
    traditionFilter: TraditionFilter,
    isWideLayout: Boolean,
    onOpenBuddhismGuide: () -> Unit,
    onOpenYogaGuide: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onStartMeditation: () -> Unit,
    onOpenChakras: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warmBg = Color(0xFFFCFAF7)
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)

    val filteredQuotes = remember(quotes, traditionFilter) {
        when (traditionFilter) {
            TraditionFilter.ALL -> quotes
            TraditionFilter.BUDDHISM -> quotes.filter { it.tradition == Tradition.BUDDHISM }
            TraditionFilter.YOGA -> quotes.filter { it.tradition == Tradition.YOGA }
        }.ifEmpty { quotes }
    }
    var quoteIndex by remember(traditionFilter) { mutableIntStateOf(0) }
    val activeQuote = filteredQuotes[quoteIndex % filteredQuotes.size]

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(warmBg)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        // 1. Sanctuary Peaceful Greeting
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "ОБИТЕЛЬ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                            ),
                            color = Color(0xFF8B5A2B),
                        )
                        Text(
                            text = "Мир и ясность ума",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                            ),
                            color = textPrimary,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onStartMeditation)
                            .testTag("home_top_meditation_shortcut"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SelfImprovement,
                            contentDescription = "Медитация",
                            tint = Color(0xFF8B5A2B),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // 2. Daily Inspirational Thought
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { quoteIndex++ }
                    .testTag("daily_quote_card"),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = 0.5.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.FormatQuote,
                                contentDescription = null,
                                tint = if (activeQuote.tradition == Tradition.BUDDHISM) Color(0xFF8B5A2B) else Color(0xFF4A6B53),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Мысль дня · ${stringResource(activeQuote.tradition.labelRes)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (activeQuote.tradition == Tradition.BUDDHISM) Color(0xFF8B5A2B) else Color(0xFF4A6B53),
                            )
                        }

                        Text(
                            text = "Нажмите для другой",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary.copy(alpha = 0.7f),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "«${activeQuote.text}»",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Serif,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = textPrimary,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${activeQuote.sourceTitle} · ${activeQuote.citation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                    )
                }
            }
        }

        // 3. TWO PROMINENT EDITORIAL HERO CARDS: БУДДИЗМ & ЙОГА
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Два пути познания",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = textPrimary,
                    modifier = Modifier.padding(bottom = 12.dp),
                )

                if (isWideLayout) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        BuddhismHeroEditorialCard(
                            onClick = onOpenBuddhismGuide,
                            modifier = Modifier.weight(1f),
                        )
                        YogaHeroEditorialCard(
                            onClick = onOpenYogaGuide,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        BuddhismHeroEditorialCard(
                            onClick = onOpenBuddhismGuide,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        YogaHeroEditorialCard(
                            onClick = onOpenYogaGuide,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // 4. "Продолжить изучение" (Continue Reading)
        if (continueReadingArticles.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Продолжить изучение",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.2).sp,
                            ),
                            color = textPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(items = continueReadingArticles, key = { it.id }) { article ->
                            ContinueReadingCard(
                                article = article,
                                onClick = { onOpenArticle(article.id) },
                            )
                        }
                    }
                }
            }
        }

        // 5. "Рекомендуемые темы" (Curated topics with difficulty badges)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Text(
                    text = "Рекомендуемые темы",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = textPrimary,
                )
                Text(
                    text = "Отобранные статьи по уровню погружения",
                    style = MaterialTheme.typography.bodySmall,
                    color = textSecondary,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp),
                )

                recommendedArticles.forEach { article ->
                    RecommendedTopicCard(
                        article = article,
                        onClick = { onOpenArticle(article.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                    )
                }
            }
        }

        // 6. Quick Meditation & Practice Shortcut Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onStartMeditation)
                    .testTag("home_meditation_shortcut_card"),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF2C3E50),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.SelfImprovement,
                                contentDescription = null,
                                tint = Color(0xFF85C1E9),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Практика осознанности",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF85C1E9),
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Таймер медитации и звуки чаш",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )

                        Text(
                            text = "Настройте длительность, выберите мантру или поющую чашу",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBDC3C7),
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Начать медитацию",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // 7. Interactive Chakras Hub Shortcut
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenChakras)
                    .testTag("home_chakras_shortcut_card"),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF2B3A30),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FilterVintage,
                                contentDescription = null,
                                tint = Color(0xFFD4AF37),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Интерактивный центр",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFD4AF37),
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Семь чакр и тонкая энергия",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )

                        Text(
                            text = "Янтры, биджа-мантры, локализация и медитативный резонанс",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCFD8D1),
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Открыть чакры",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BuddhismHeroEditorialCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_hero_buddhism"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF3B2E24),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "РАЗДЕЛ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFFE5C07B),
                        ),
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Буддизм",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                ),
            )

            Text(
                text = "Путь Пробуждения и сострадания",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFE5C07B),
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Четыре благородные истины, восьмеричный путь, анатта, зависимое происхождение, шуньята и дзен.",
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = 20.sp,
                    color = Color(0xFFD6CBC3),
                ),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Изучить 21 тему",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    ),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun YogaHeroEditorialCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_hero_yoga"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF26392D),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "РАЗДЕЛ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFFA3D9B1),
                        ),
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Йога",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                ),
            )

            Text(
                text = "Единство сознания и освобождение",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFA3D9B1),
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Йога-сутры Патанджали, яма и нияма, тонкая анатомия, чакры, пранаяма и традиционные пути.",
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = 20.sp,
                    color = Color(0xFFC7D8CB),
                ),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Изучить 32 темы",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    ),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    article: EducationalArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val accent = if (article.tradition == Tradition.BUDDHISM) Color(0xFF8B5A2B) else Color(0xFF4A6B53)

    Surface(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("continue_card_${article.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 0.5.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(article.tradition.labelRes).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ),
                    color = accent,
                )

                Text(
                    text = "${article.readingMinutes} мин",
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = article.titleRu,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = article.summaryRu,
                style = MaterialTheme.typography.bodySmall,
                color = textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecommendedTopicCard(
    article: EducationalArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textPrimary = Color(0xFF222222)
    val textSecondary = Color(0xFF717171)
    val accent = if (article.tradition == Tradition.BUDDHISM) Color(0xFF8B5A2B) else Color(0xFF4A6B53)
    val tagBg = if (article.tradition == Tradition.BUDDHISM) Color(0xFFF9F4EE) else Color(0xFFF0F5F1)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("recommended_article_${article.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 0.5.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(tagBg)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = stringResource(article.tradition.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(article.level.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "• ${article.readingMinutes} мин",
                        style = MaterialTheme.typography.labelSmall,
                        color = textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = article.titleRu,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = textPrimary,
                )

                Text(
                    text = article.summaryRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = textSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
