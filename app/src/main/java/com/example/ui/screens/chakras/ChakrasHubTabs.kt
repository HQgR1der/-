package com.example.ui.screens.chakras

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraDetail
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.EncyclopediaArticle
import com.example.domain.model.MantraDetail
import com.example.domain.model.UserPreferences
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.TraditionBadge
import com.example.ui.theme.LocalSanctuaryColors
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MantraDetailCard(
    mantra: MantraDetail,
    isFavorite: Boolean,
    playbackState: AudioPlaybackState,
    onToggleFavorite: () -> Unit,
    onPlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    onDownloadOffline: () -> Unit,
    onPracticeWithMantra: () -> Unit,
) {
    val hairline = LocalSanctuaryColors.current.hairlineBorder
    SanctuaryCard(
        modifier = Modifier.testTag("mantra_card_${mantra.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TraditionBadge(tradition = mantra.tradition)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mantra_fav_${mantra.id}"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = mantra.titleRu,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.8.dp, hairline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = mantra.originalScript,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = mantra.transliterationIast,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${stringResource(R.string.chakras_pronunciation_ru)}: ${mantra.phoneticGuideRu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = mantra.russianTranslation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${stringResource(R.string.mantra_context_label)}: ${mantra.religiousContext}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${stringResource(R.string.mantra_practice_label)}: ${mantra.associatedPractice}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${stringResource(R.string.mantra_source_label)}: ${mantra.sourceAttribution}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (mantra.audioAsset != null) {
            MantraAudioPlayerBox(
                asset = mantra.audioAsset,
                mantraId = mantra.id,
                playbackState = playbackState,
                onPlayPause = onPlayPause,
                onToggleLoop = onToggleLoop,
                onSpeedChange = onSpeedChange,
                onVolumeChange = onVolumeChange,
                onSeek = onSeek,
                onDownloadOffline = onDownloadOffline,
            )
            Spacer(modifier = Modifier.height(10.dp))
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.mantra_audio_unavailable_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Button(
            onClick = onPracticeWithMantra,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("mantra_practice_cta_${mantra.id}"),
        ) {
            Icon(
                imageVector = Icons.Filled.SelfImprovement,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.mantra_practice_cta))
        }
    }
}

@Composable
fun EncyclopediaArticleCard(
    article: EncyclopediaArticle,
    onOpenArticle: () -> Unit,
    onToggleOffline: () -> Unit,
) {
    SanctuaryCard(
        onClick = onOpenArticle,
        modifier = Modifier.testTag("encyclopedia_card_${article.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.8.dp, LocalSanctuaryColors.current.hairlineBorder),
            ) {
                Text(
                    text = article.categoryRu,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (article.isDownloadedOffline) {
                    Surface(
                        color = LocalSanctuaryColors.current.buddhismContainer,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = stringResource(R.string.encyclopedia_offline_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalSanctuaryColors.current.buddhismTint,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onToggleOffline,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("encyclopedia_download_${article.id}"),
                ) {
                    Icon(
                        imageVector = if (article.isDownloadedOffline) Icons.Filled.CloudDone else Icons.Outlined.CloudDownload,
                        contentDescription = stringResource(
                            if (article.isDownloadedOffline) R.string.encyclopedia_remove_offline else R.string.encyclopedia_download_article,
                        ),
                        tint = if (article.isDownloadedOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${article.order}. ${article.titleRu}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = article.summaryRu,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${article.traditionScope} · ${stringResource(R.string.meditation_minutes_format, article.readingMinutes)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeAndGoalsSection(
    chakras: List<ChakraDetail>,
    mantras: List<MantraDetail>,
    preferences: UserPreferences,
    sessions: List<ChakraPracticeSession>,
    onUpdateGoals: (sessionsGoal: Int, repsGoal: Int) -> Unit,
    onOpenChakra: (String) -> Unit,
    onStartChakraMeditation: (String, String?) -> Unit,
) {
    val todaySessionsCount = sessions.count { isToday(it.completedAtEpochMs) }
    val todayRepsCount = sessions.filter { isToday(it.completedAtEpochMs) }.sumOf { it.completedRepetitions }

    val favoriteChakras = chakras.filter { preferences.favoriteChakraIds.contains(it.id) }
    val favoriteMantras = mantras.filter { preferences.favoriteMantraIds.contains(it.id) }
    val hairline = LocalSanctuaryColors.current.hairlineBorder

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SanctuaryCard {
            Text(
                text = stringResource(R.string.practice_goals_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))

            GoalStepperRow(
                label = stringResource(R.string.practice_goals_sessions_label, preferences.dailyPracticeGoalSessions),
                current = todaySessionsCount,
                target = preferences.dailyPracticeGoalSessions,
                onDecrease = {
                    onUpdateGoals(
                        (preferences.dailyPracticeGoalSessions - 1).coerceAtLeast(1),
                        preferences.dailyMantraGoalReps,
                    )
                },
                onIncrease = {
                    onUpdateGoals(
                        (preferences.dailyPracticeGoalSessions + 1).coerceAtMost(20),
                        preferences.dailyMantraGoalReps,
                    )
                },
                testTagPrefix = "goal_sessions",
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = hairline)

            GoalStepperRow(
                label = stringResource(R.string.practice_goals_reps_label, preferences.dailyMantraGoalReps),
                current = todayRepsCount,
                target = preferences.dailyMantraGoalReps,
                onDecrease = {
                    onUpdateGoals(
                        preferences.dailyPracticeGoalSessions,
                        (preferences.dailyMantraGoalReps - 27).coerceAtLeast(9),
                    )
                },
                onIncrease = {
                    onUpdateGoals(
                        preferences.dailyPracticeGoalSessions,
                        (preferences.dailyMantraGoalReps + 27).coerceAtMost(1080),
                    )
                },
                testTagPrefix = "goal_reps",
            )
        }

        if (favoriteChakras.isNotEmpty()) {
            SanctuaryCard {
                Text(
                    text = stringResource(R.string.practice_favorites_chakras),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    favoriteChakras.forEach { chakra ->
                        EditorialPillChip(
                            label = "${chakra.nameRu} (${chakra.bijaTranslitIast})",
                            selected = true,
                            onClick = { onOpenChakra(chakra.id) },
                        )
                    }
                }
            }
        }

        if (favoriteMantras.isNotEmpty()) {
            SanctuaryCard {
                Text(
                    text = stringResource(R.string.practice_favorites_mantras),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                favoriteMantras.forEach { mantra ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mantra.titleRu,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = mantra.transliterationIast,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onStartChakraMeditation(mantra.associatedChakraId ?: "anahata", mantra.id)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, hairline),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Text(stringResource(R.string.meditation_start))
                        }
                    }
                }
            }
        }

        SanctuaryCard(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Text(
                text = stringResource(R.string.practice_history_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (sessions.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.practice_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                val formatter = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault())
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sessions.forEach { session ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, hairline),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${session.chakraNameRu} · ${session.mantraTitleRu}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = formatter.format(Date(session.completedAtEpochMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${session.completedRepetitions}/${session.targetRepetitions}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = formatAudioTime(session.durationSeconds * 1000L),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalStepperRow(
    label: String,
    current: Int,
    target: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    testTagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$current / $target",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onDecrease,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_dec"),
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = null)
                }
                IconButton(
                    onClick = onIncrease,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_inc"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                }
            }
        }
        LinearProgressIndicator(
            progress = { (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
        )
    }
}

private fun isToday(epochMs: Long): Boolean {
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = epochMs }
    return now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) &&
        now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)
}
