package com.example.ui.screens.chakras

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.MantraAudioAsset
import com.example.ui.components.EditorialPillChip
import com.example.ui.theme.LocalSanctuaryColors
import java.util.Locale

@Composable
fun MantraAudioPlayerBox(
    asset: MantraAudioAsset,
    mantraId: String?,
    playbackState: AudioPlaybackState,
    onPlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    onDownloadOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isThisTrackActive = playbackState.activeTrackId == asset.id &&
        (mantraId == null || playbackState.activeMantraId == mantraId)
    val isPlaying = isThisTrackActive && playbackState.isPlaying
    val isLoading = isThisTrackActive && playbackState.isLoading
    val isCached = playbackState.cachedTrackIds.contains(asset.id)
    var showSoundControls by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (isThisTrackActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else LocalSanctuaryColors.current.hairlineBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPlayPause,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("audio_play_button_${asset.id}"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(
                                if (isPlaying) R.string.mantra_audio_pause else R.string.mantra_audio_play,
                            ),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isPlaying) R.string.mantra_audio_pause else R.string.mantra_audio_play,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                IconButton(
                    onClick = onToggleLoop,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("audio_loop_button_${asset.id}"),
                ) {
                    Icon(
                        imageVector = if (playbackState.isLooping) Icons.Filled.Repeat else Icons.Outlined.Repeat,
                        contentDescription = stringResource(R.string.mantra_audio_loop),
                        tint = if (playbackState.isLooping) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                IconButton(
                    onClick = { showSoundControls = !showSoundControls },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Speed,
                        contentDescription = stringResource(R.string.mantra_audio_speed),
                        tint = if (showSoundControls) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (isCached) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = stringResource(R.string.mantra_audio_cached),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.encyclopedia_offline_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    IconButton(
                        onClick = onDownloadOffline,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("audio_download_${asset.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDownload,
                            contentDescription = stringResource(R.string.mantra_audio_download),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            if (isThisTrackActive && playbackState.durationMs > 0L) {
                val totalMs = playbackState.durationMs.coerceAtLeast(1L)
                val progress = (playbackState.currentPositionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                Column {
                    Slider(
                        value = progress,
                        onValueChange = { frac ->
                            onSeek((frac * totalMs).toLong())
                        },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatAudioTime(playbackState.currentPositionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatAudioTime(totalMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (showSoundControls) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.mantra_audio_speed),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        listOf(0.75f, 1.0f, 1.25f).forEach { spd ->
                            EditorialPillChip(
                                label = "${spd}x",
                                selected = kotlin.math.abs(playbackState.playbackSpeed - spd) < 0.05f,
                                onClick = { onSpeedChange(spd) },
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = stringResource(R.string.mantra_audio_volume),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Slider(
                            value = playbackState.volume,
                            onValueChange = onVolumeChange,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (isThisTrackActive && playbackState.errorMessage != null) {
                Text(
                    text = playbackState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Text(
                text = "${asset.performerOrAuthor} · ${asset.license} · ~${formatAudioTime(asset.durationSecondsEstimate * 1000L)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StickyMiniAudioPlayer(
    playbackState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onStopAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = playbackState.activeTrackId != null || playbackState.ambientBowlPlaying
    if (!active) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("sticky_mini_audio_player"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(0.8.dp, LocalSanctuaryColors.current.hairlineBorder),
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playbackState.activeTitle.ifBlank { stringResource(R.string.chakra_meditation_sound_bowl) },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (playbackState.isLoading) {
                        stringResource(R.string.reader_loading_chapter)
                    } else if (playbackState.durationMs > 0L) {
                        "${formatAudioTime(playbackState.currentPositionMs)} / ${formatAudioTime(playbackState.durationMs)}"
                    } else {
                        playbackState.activeSubtitle
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (playbackState.activeTrackId != null) {
                IconButton(
                    onClick = onToggleLoop,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = if (playbackState.isLooping) Icons.Filled.Repeat else Icons.Outlined.Repeat,
                        contentDescription = stringResource(R.string.mantra_audio_loop),
                        tint = if (playbackState.isLooping) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(
                            if (playbackState.isPlaying) R.string.mantra_audio_pause else R.string.mantra_audio_play,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            IconButton(
                onClick = onStopAll,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_player_stop_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = stringResource(R.string.mantra_audio_stop),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

fun formatAudioTime(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
