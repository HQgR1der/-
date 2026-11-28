package com.example.ui.screens.chakras

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraDetail
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.EncyclopediaArticle
import com.example.domain.model.MantraDetail
import com.example.domain.model.Tradition
import com.example.domain.model.TraditionFilter
import com.example.domain.model.UserPreferences
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.EditorialPillSearchBar
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.TraditionBadge
import com.example.ui.theme.LocalSanctuaryColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChakrasScreen(
    chakras: List<ChakraDetail>,
    mantras: List<MantraDetail>,
    articles: List<EncyclopediaArticle>,
    practiceSessions: List<ChakraPracticeSession>,
    preferences: UserPreferences,
    playbackState: AudioPlaybackState,
    onOpenChakraDetail: (String) -> Unit,
    onStartChakraMeditation: (chakraId: String, mantraId: String?) -> Unit,
    onToggleFavoriteChakra: (String) -> Unit,
    onToggleFavoriteMantra: (String) -> Unit,
    onPlayMantra: (MantraDetail) -> Unit,
    onToggleLoop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSeekAudio: (Long) -> Unit,
    onDownloadMantraAudio: (MantraDetail) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleArticleOffline: (EncyclopediaArticle) -> Unit,
    onDownloadAllArticlesOffline: () -> Unit,
    onUpdateDailyGoals: (sessionsGoal: Int, repsGoal: Int) -> Unit,
    modifier: Modifier = Modifier,
    requestedTab: Int? = null,
    onRequestedTabConsumed: () -> Unit = {},
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedChakraId by rememberSaveable { mutableStateOf("anahata") }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            selectedTab = requestedTab.coerceIn(0, 3)
            onRequestedTabConsumed()
        }
    }

    var mantraSearch by rememberSaveable { mutableStateOf("") }
    var mantraTraditionFilter by rememberSaveable { mutableStateOf(TraditionFilter.ALL) }
    var audioOnlyFilter by rememberSaveable { mutableStateOf(false) }

    val orderedChakras = remember(chakras) { chakras.sortedByDescending { it.order } }
    val activeChakra = remember(orderedChakras, selectedChakraId) {
        orderedChakras.firstOrNull { it.id == selectedChakraId } ?: orderedChakras.firstOrNull()
    }

    val filteredMantras = remember(mantras, mantraSearch, mantraTraditionFilter, audioOnlyFilter) {
        mantras.filter { m ->
            val matchesTradition = when (mantraTraditionFilter) {
                TraditionFilter.ALL -> true
                TraditionFilter.BUDDHISM -> m.tradition == Tradition.BUDDHISM
                TraditionFilter.YOGA -> m.tradition == Tradition.YOGA
            }
            val matchesAudio = !audioOnlyFilter || m.audioAsset != null
            val q = mantraSearch.trim()
            val matchesQuery = q.isEmpty() ||
                m.titleRu.contains(q, ignoreCase = true) ||
                m.transliterationIast.contains(q, ignoreCase = true) ||
                m.originalScript.contains(q, ignoreCase = true) ||
                m.russianTranslation.contains(q, ignoreCase = true)
            matchesTradition && matchesAudio && matchesQuery
        }
    }

    val tabTitles = listOf(
        R.string.chakras_tab_chakras,
        R.string.chakras_tab_mantras,
        R.string.chakras_tab_encyclopedia,
        R.string.chakras_tab_practice,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.chakras_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.chakras_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                EditorialUnderlineTabRow(
                    titles = tabTitles,
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                )
            }

            when (selectedTab) {
                0 -> {
                    item {
                        SanctuaryCard(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                TraditionBadge(tradition = Tradition.YOGA)
                                Text(
                                    text = stringResource(R.string.chakras_tradition_context),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.chakras_diagram_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            InteractiveChakraBodyDiagram(
                                chakras = orderedChakras,
                                selectedChakraId = selectedChakraId,
                                onSelectChakra = { chakra -> selectedChakraId = chakra.id },
                            )
                        }
                    }

                    if (activeChakra != null) {
                        item {
                            SelectedChakraSpotlightCard(
                                chakra = activeChakra,
                                isFavorite = preferences.favoriteChakraIds.contains(activeChakra.id),
                                onToggleFavorite = { onToggleFavoriteChakra(activeChakra.id) },
                                onOpenDetail = { onOpenChakraDetail(activeChakra.id) },
                                onStartMeditation = {
                                    onStartChakraMeditation(activeChakra.id, activeChakra.recommendedMantraId)
                                },
                            )
                        }
                    }

                    items(
                        items = orderedChakras,
                        key = { it.id },
                    ) { chakra ->
                        ChakraDirectoryCard(
                            chakra = chakra,
                            isSelected = chakra.id == selectedChakraId,
                            onClick = {
                                selectedChakraId = chakra.id
                                onOpenChakraDetail(chakra.id)
                            },
                        )
                    }
                }

                1 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            EditorialPillSearchBar(
                                value = mantraSearch,
                                onValueChange = { mantraSearch = it },
                                placeholder = stringResource(R.string.mantra_search_placeholder),
                                inputTestTag = "mantra_search_input",
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TraditionFilter.entries.forEach { filter ->
                                    EditorialPillChip(
                                        label = stringResource(filter.labelRes),
                                        selected = mantraTraditionFilter == filter,
                                        onClick = { mantraTraditionFilter = filter },
                                    )
                                }
                                EditorialPillChip(
                                    label = stringResource(R.string.mantra_filter_audio_only),
                                    selected = audioOnlyFilter,
                                    onClick = { audioOnlyFilter = !audioOnlyFilter },
                                    modifier = Modifier.testTag("mantra_audio_only_chip"),
                                )
                            }
                        }
                    }

                    items(
                        items = filteredMantras,
                        key = { it.id },
                    ) { mantra ->
                        MantraDetailCard(
                            mantra = mantra,
                            isFavorite = preferences.favoriteMantraIds.contains(mantra.id),
                            playbackState = playbackState,
                            onToggleFavorite = { onToggleFavoriteMantra(mantra.id) },
                            onPlayPause = { onPlayMantra(mantra) },
                            onToggleLoop = onToggleLoop,
                            onSpeedChange = onSpeedChange,
                            onVolumeChange = onVolumeChange,
                            onSeek = onSeekAudio,
                            onDownloadOffline = { onDownloadMantraAudio(mantra) },
                            onPracticeWithMantra = {
                                onStartChakraMeditation(mantra.associatedChakraId ?: "anahata", mantra.id)
                            },
                        )
                    }
                }

                2 -> {
                    item {
                        val allOffline = articles.isNotEmpty() && articles.all { it.isDownloadedOffline }
                        SanctuaryCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_editorial_lotus_study),
                                contentDescription = stringResource(R.string.chakras_tab_encyclopedia),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp),
                            )
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.encyclopedia_disclaimer),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onDownloadAllArticlesOffline,
                                    enabled = !allOffline,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(0.9.dp, LocalSanctuaryColors.current.hairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("encyclopedia_download_all_button"),
                                ) {
                                    Icon(
                                        imageVector = if (allOffline) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(
                                            if (allOffline) R.string.encyclopedia_all_downloaded else R.string.encyclopedia_download_all,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    items(
                        items = articles,
                        key = { it.id },
                    ) { article ->
                        EncyclopediaArticleCard(
                            article = article,
                            onOpenArticle = { onOpenArticle(article.id) },
                            onToggleOffline = { onToggleArticleOffline(article) },
                        )
                    }
                }

                else -> {
                    item {
                        PracticeAndGoalsSection(
                            chakras = orderedChakras,
                            mantras = mantras,
                            preferences = preferences,
                            sessions = practiceSessions,
                            onUpdateGoals = onUpdateDailyGoals,
                            onOpenChakra = onOpenChakraDetail,
                            onStartChakraMeditation = onStartChakraMeditation,
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun EditorialUnderlineTabRow(
    titles: List<Int>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val hairline = LocalSanctuaryColors.current.hairlineBorder
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            titles.forEachIndexed { index, titleRes ->
                val isSelected = selectedTab == index
                val color = if (isSelected) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectTab(index) }
                        .padding(vertical = 6.dp)
                        .testTag("chakras_tab_$index"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = color,
                    )
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(2.dp)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.8.dp, color = hairline)
    }
}

@Composable
private fun SelectedChakraSpotlightCard(
    chakra: ChakraDetail,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenDetail: () -> Unit,
    onStartMeditation: () -> Unit,
) {
    val accent = Color(chakra.colorHex)
    SanctuaryCard(
        borderColor = accent.copy(alpha = 0.55f),
        modifier = Modifier.testTag("selected_chakra_spotlight"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ChakraEmblem(
                chakra = chakra,
                size = 64.dp,
                isSelected = true,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${chakra.order}. ${chakra.nameRu} · ${chakra.sanskritNameDeva}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${chakra.transliterationIast} · ${chakra.bijaTranslitIast}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
                Text(
                    text = chakra.sanskritTranslationRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("spotlight_favorite_${chakra.id}"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = chakra.shortSummary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${chakra.elementRu} · ${chakra.traditionalLocation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onOpenDetail,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.9.dp, LocalSanctuaryColors.current.hairlineBorder),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("spotlight_open_details_${chakra.id}"),
            ) {
                Text(text = stringResource(R.string.chakras_open_details))
            }
            Button(
                onClick = onStartMeditation,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("spotlight_meditate_${chakra.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.SelfImprovement,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.meditation_start))
            }
        }
    }
}

@Composable
private fun ChakraDirectoryCard(
    chakra: ChakraDetail,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val accent = Color(chakra.colorHex)
    SanctuaryCard(
        onClick = onClick,
        borderColor = if (isSelected) accent else LocalSanctuaryColors.current.hairlineBorder,
        modifier = Modifier.testTag("chakra_card_${chakra.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ChakraEmblem(
                chakra = chakra,
                size = 48.dp,
                isSelected = isSelected,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${chakra.order}. ${chakra.nameRu}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (chakra.hasEstablishedBija) chakra.bijaTranslitIast else "Мауна",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = "${chakra.sanskritNameDeva} · ${chakra.transliterationIast}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "${chakra.elementRu} · ${chakra.shortSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
