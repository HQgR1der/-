package com.example.ui.screens.chakras

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraDetail
import com.example.domain.model.MantraDetail
import com.example.ui.components.OrnamentalSectionDivider
import com.example.ui.components.SanctuaryCard
import com.example.ui.theme.LocalSanctuaryColors

@Composable
fun ChakraDetailScreen(
    chakra: ChakraDetail,
    recommendedMantra: MantraDetail?,
    isFavorite: Boolean,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartMeditation: (chakraId: String, mantraId: String?) -> Unit,
    onPlayMantra: (MantraDetail) -> Unit,
    onToggleLoop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    onDownloadAudio: (MantraDetail) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(chakra.colorHex)
    val hairline = LocalSanctuaryColors.current.hairlineBorder

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chakra_detail_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.details_back),
                    )
                }

                Text(
                    text = "${chakra.order}. ${chakra.nameRu}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chakra_detail_favorite"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.chakras_favorite_remove else R.string.chakras_favorite_add,
                        ),
                        tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(thickness = 0.8.dp, color = hairline)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    SanctuaryCard(
                        borderColor = accent.copy(alpha = 0.45f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ChakraEmblem(
                                chakra = chakra,
                                size = 76.dp,
                                isSelected = true,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = chakra.sanskritNameDeva,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                )
                                Text(
                                    text = "${chakra.nameRu} · ${chakra.transliterationIast}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = chakra.sanskritTranslationRu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onStartMeditation(chakra.id, recommendedMantra?.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("chakra_detail_meditate_cta"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.chakras_start_meditation))
                        }
                    }
                }

                item {
                    SanctuaryCard {
                        DetailFactRow(
                            label = stringResource(R.string.chakras_element_label),
                            value = chakra.elementRu,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = hairline)
                        DetailFactRow(
                            label = stringResource(R.string.chakras_location_label),
                            value = chakra.traditionalLocation,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = hairline)
                        DetailFactRow(
                            label = stringResource(R.string.chakras_traditional_color_label),
                            value = chakra.traditionalColorNameRu,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = hairline)
                        val petalsText = if (chakra.petalsCount >= 1000) {
                            stringResource(R.string.chakras_petals_thousand)
                        } else {
                            stringResource(R.string.chakras_petals_format, chakra.petalsCount)
                        }
                        DetailFactRow(
                            label = stringResource(R.string.chakras_symbolism_section),
                            value = petalsText,
                        )
                    }
                }

                item {
                    SanctuaryCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Text(
                            text = stringResource(R.string.chakras_bija_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = chakra.bijaDevanagari,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${stringResource(R.string.chakras_pronunciation_latin)}: ${chakra.bijaTranslitIast}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${stringResource(R.string.chakras_pronunciation_ru)}: ${chakra.bijaPhoneticRu}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (recommendedMantra?.audioAsset != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            MantraAudioPlayerBox(
                                asset = recommendedMantra.audioAsset,
                                mantraId = recommendedMantra.id,
                                playbackState = playbackState,
                                onPlayPause = { onPlayMantra(recommendedMantra) },
                                onToggleLoop = onToggleLoop,
                                onSpeedChange = onSpeedChange,
                                onVolumeChange = onVolumeChange,
                                onSeek = onSeek,
                                onDownloadOffline = { onDownloadAudio(recommendedMantra) },
                            )
                        }
                    }
                }

                item {
                    DetailNarrativeBlock(
                        title = stringResource(R.string.chakras_symbolism_section),
                        body = chakra.symbolismDescription,
                    )
                }

                item {
                    DetailNarrativeBlock(
                        title = stringResource(R.string.chakras_meaning_section),
                        body = chakra.meaningExplanation,
                    )
                }

                item {
                    DetailNarrativeBlock(
                        title = stringResource(R.string.chakras_traditions_role_section),
                        body = chakra.roleInTraditions,
                    )
                }

                item {
                    SanctuaryCard(
                        containerColor = LocalSanctuaryColors.current.sandSurface,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.chakras_classical_vs_modern_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = chakra.classicalVsModernDistinction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                item {
                    SanctuaryCard {
                        Text(
                            text = stringResource(R.string.chakras_practices_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        chakra.associatedPractices.forEach { practice ->
                            Text(
                                text = "• $practice",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 3.dp),
                            )
                        }
                    }
                }

                item {
                    DetailNarrativeBlock(
                        title = stringResource(R.string.chakras_history_section),
                        body = chakra.historicalBackground,
                    )
                }

                item {
                    SanctuaryCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Text(
                            text = stringResource(R.string.chakras_sources_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        chakra.scholarlySources.forEach { src ->
                            Text(
                                text = "• $src",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OrnamentalSectionDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.encyclopedia_disclaimer),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailFactRow(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DetailNarrativeBlock(
    title: String,
    body: String,
) {
    SanctuaryCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
