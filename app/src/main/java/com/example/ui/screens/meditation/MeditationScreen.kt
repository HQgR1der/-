package com.example.ui.screens.meditation

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.source.MantraCatalogDataSource
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.MantraAudioAsset
import com.example.domain.model.MantraDetail
import com.example.domain.model.MeditationPractice
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.MandalaHalo
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TraditionBadge
import com.example.ui.theme.LocalSanctuaryColors
import kotlinx.coroutines.delay

@Composable
fun MeditationScreen(
    practices: List<MeditationPractice>,
    featuredMantras: List<MantraDetail> = MantraCatalogDataSource.mantras.filter { it.audioAsset != null }.take(4),
    ambientBowlAsset: MantraAudioAsset = MantraCatalogDataSource.ambientBowlAudio,
    quartzBowlsAsset: MantraAudioAsset = MantraCatalogDataSource.quartzBowlsAmbientAudio,
    playbackState: AudioPlaybackState = AudioPlaybackState(),
    onSessionCompleted: (Int) -> Unit,
    onPlayEndingBell: () -> Unit = {},
    onToggleAmbientBowl: () -> Unit = {},
    onToggleQuartzBowls: () -> Unit = {},
    onPlayMantra: (MantraDetail) -> Unit = {},
    onOpenMantraMeditation: (MantraDetail) -> Unit = {},
    onStartMeditationAudio: (MantraAudioAsset?) -> Unit = {},
    onPauseMeditationAudio: () -> Unit = {},
    onResumeMeditationAudio: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val durations = remember { listOf(5, 10, 15, 20) }
    var selectedPractice by remember(practices) { mutableStateOf(practices.first()) }
    var selectedMinutes by remember { mutableIntStateOf(10) }
    var remainingSeconds by remember { mutableIntStateOf(10 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var endingBellEnabled by remember { mutableStateOf(true) }
    var justCompletedMinutes by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                justCompletedMinutes = selectedMinutes
                onStopAudio()
                if (endingBellEnabled) {
                    onPlayEndingBell()
                }
                onSessionCompleted(selectedMinutes)
            }
        }
    }

    val totalSeconds = selectedMinutes * 60
    val progress = if (totalSeconds > 0) {
        1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400),
        label = "timer_progress",
    )

    val breathCycleDurationMs = (selectedPractice.inhaleSeconds + selectedPractice.exhaleSeconds) * 1000
    val infiniteTransition = rememberInfiniteTransition(label = "breath_halo")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathCycleDurationMs / 2),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath_scale",
    )

    val isInhalePhase = remember(remainingSeconds, selectedPractice) {
        val elapsed = totalSeconds - remainingSeconds
        val cycleSec = selectedPractice.inhaleSeconds + selectedPractice.exhaleSeconds
        (elapsed % cycleSec) < selectedPractice.inhaleSeconds
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 800.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.meditation_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.meditation_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Minimalist Serene Circular Meditation Timer
            item {
                SanctuaryCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentPadding = PaddingValues(22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TraditionBadge(tradition = selectedPractice.tradition)
                            Text(
                                text = selectedPractice.sanskritOrPaliName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }

                        Text(
                            text = selectedPractice.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Box(
                            modifier = Modifier.size(220.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val activeScale = if (isRunning) breathScale else 1f
                            MandalaHalo(
                                modifier = Modifier.size((202 * activeScale).dp),
                                color = if (isRunning) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                } else {
                                    LocalSanctuaryColors.current.hairlineBorder
                                },
                            )
                            TimerRing(
                                progress = animatedProgress,
                                trackColor = LocalSanctuaryColors.current.hairlineBorder,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(188.dp),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatSeconds(remainingSeconds),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = when {
                                        justCompletedMinutes != null && remainingSeconds == 0 ->
                                            stringResource(R.string.meditation_completed_toast, justCompletedMinutes!!)
                                        isRunning && isInhalePhase -> stringResource(R.string.meditation_phase_breathe_in)
                                        isRunning -> stringResource(R.string.meditation_phase_breathe_out)
                                        else -> stringResource(R.string.meditation_phase_ready)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            durations.forEach { mins ->
                                EditorialPillChip(
                                    label = stringResource(R.string.meditation_minutes_format, mins),
                                    selected = selectedMinutes == mins,
                                    onClick = {
                                        isRunning = false
                                        justCompletedMinutes = null
                                        selectedMinutes = mins
                                        remainingSeconds = mins * 60
                                    },
                                    modifier = Modifier.testTag("meditation_duration_$mins"),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = {
                                    justCompletedMinutes = null
                                    if (remainingSeconds == 0) {
                                        remainingSeconds = selectedMinutes * 60
                                    }
                                    if (isRunning) {
                                        isRunning = false
                                        onPauseMeditationAudio()
                                    } else {
                                        isRunning = true
                                        if (remainingSeconds < totalSeconds) {
                                            onResumeMeditationAudio()
                                        } else {
                                            onStartMeditationAudio(ambientBowlAsset)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("meditation_play_pause_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            ) {
                                Icon(
                                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(
                                        when {
                                            isRunning -> R.string.meditation_pause
                                            remainingSeconds < totalSeconds && remainingSeconds > 0 -> R.string.meditation_resume
                                            else -> R.string.meditation_start
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    isRunning = false
                                    justCompletedMinutes = null
                                    remainingSeconds = selectedMinutes * 60
                                    onStopAudio()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("meditation_reset_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, LocalSanctuaryColors.current.hairlineBorder),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.meditation_reset),
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.meditation_reset),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        HorizontalDivider(color = LocalSanctuaryColors.current.hairlineBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.meditation_ending_bell_label),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.meditation_ending_bell_sub),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = endingBellEnabled,
                                onCheckedChange = { endingBellEnabled = it },
                                modifier = Modifier.testTag("meditation_ending_bell_switch"),
                            )
                        }
                    }
                }
            }

            // Nature & Singing Bowl Sounds (Real Wikimedia Audio Playback)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = stringResource(R.string.meditation_sounds_section))

                    SoundscapeEditorialCard(
                        ambientBowlAsset = ambientBowlAsset,
                        quartzBowlsAsset = quartzBowlsAsset,
                        playbackState = playbackState,
                        onToggleAmbientBowl = onToggleAmbientBowl,
                        onToggleQuartzBowls = onToggleQuartzBowls,
                        onStopAudio = onStopAudio,
                    )
                }
            }

            // Mantra Meditation Editorial Card
            if (featuredMantras.isNotEmpty()) {
                item {
                    MantraMeditationEditorialCard(
                        mantras = featuredMantras,
                        playbackState = playbackState,
                        onPlayMantra = onPlayMantra,
                        onOpenMantraMeditation = onOpenMantraMeditation,
                    )
                }
            }

            // Guided Meditation Methods
            item {
                SectionHeader(title = stringResource(R.string.meditation_practices_section))
            }

            items(
                items = practices,
                key = { it.id },
            ) { practice ->
                val isSelected = practice.id == selectedPractice.id
                SanctuaryCard(
                    onClick = {
                        isRunning = false
                        justCompletedMinutes = null
                        selectedPractice = practice
                        selectedMinutes = practice.recommendedMinutes
                        remainingSeconds = practice.recommendedMinutes * 60
                    },
                    modifier = Modifier.testTag("meditation_practice_${practice.id}"),
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    borderColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    } else {
                        LocalSanctuaryColors.current.hairlineBorder
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TraditionBadge(tradition = practice.tradition)
                        Text(
                            text = "${practice.inhaleSeconds}с вдох · ${practice.exhaleSeconds}с выдох",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = practice.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = practice.sanskritOrPaliName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = practice.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SoundscapeEditorialCard(
    ambientBowlAsset: MantraAudioAsset,
    quartzBowlsAsset: MantraAudioAsset,
    playbackState: AudioPlaybackState,
    onToggleAmbientBowl: () -> Unit,
    onToggleQuartzBowls: () -> Unit,
    onStopAudio: () -> Unit,
) {
    val bowlActive = playbackState.ambientBowlPlaying || playbackState.ambientBowlLoading
    val quartzActive = playbackState.activeTrackId == quartzBowlsAsset.id && (playbackState.isPlaying || playbackState.isLoading)

    SanctuaryCard(
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.testTag("meditation_sounds_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_editorial_nature_sound),
                contentDescription = stringResource(R.string.meditation_sounds_section),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.meditation_sounds_attribution),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SoundTrackRow(
                thumbnailRes = R.drawable.img_meditation_bowl,
                title = stringResource(R.string.meditation_sounds_tibetan_title),
                subtitle = "${ambientBowlAsset.performerOrAuthor} · ${ambientBowlAsset.license}",
                isLoading = playbackState.ambientBowlLoading,
                isPlaying = playbackState.ambientBowlPlaying,
                onToggle = onToggleAmbientBowl,
                testTag = "meditation_tibetan_bowl_button",
            )

            HorizontalDivider(color = LocalSanctuaryColors.current.hairlineBorder)

            SoundTrackRow(
                thumbnailRes = R.drawable.img_editorial_nature_sound,
                title = stringResource(R.string.meditation_sounds_quartz_title),
                subtitle = "${quartzBowlsAsset.performerOrAuthor} · ${quartzBowlsAsset.license}",
                isLoading = playbackState.activeTrackId == quartzBowlsAsset.id && playbackState.isLoading,
                isPlaying = playbackState.activeTrackId == quartzBowlsAsset.id && playbackState.isPlaying,
                onToggle = onToggleQuartzBowls,
                testTag = "meditation_quartz_bowls_button",
            )

            if (bowlActive || quartzActive) {
                OutlinedButton(
                    onClick = onStopAudio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.9.dp, LocalSanctuaryColors.current.hairlineBorder),
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.mantra_audio_stop))
                }
            }
        }
    }
}

@Composable
private fun SoundTrackRow(
    thumbnailRes: Int,
    title: String,
    subtitle: String,
    isLoading: Boolean,
    isPlaying: Boolean,
    onToggle: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(id = thumbnailRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Button(
            onClick = onToggle,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = title,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MantraMeditationEditorialCard(
    mantras: List<MantraDetail>,
    playbackState: AudioPlaybackState,
    onPlayMantra: (MantraDetail) -> Unit,
    onOpenMantraMeditation: (MantraDetail) -> Unit,
) {
    SanctuaryCard(contentPadding = PaddingValues(0.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_editorial_mantra_beads),
                contentDescription = stringResource(R.string.meditation_mantra_card_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.meditation_mantra_card_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.meditation_mantra_card_sub),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = mantras, key = { it.id }) { mantra ->
                    val active = playbackState.activeMantraId == mantra.id && playbackState.isPlaying
                    Surface(
                        onClick = { onPlayMantra(mantra) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            0.8.dp,
                            if (active) MaterialTheme.colorScheme.primary else LocalSanctuaryColors.current.hairlineBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = mantra.titleRu,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { onOpenMantraMeditation(mantras.first()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.9.dp, LocalSanctuaryColors.current.hairlineBorder),
            ) {
                Text(stringResource(R.string.mantra_practice_cta))
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun TimerRing(
    progress: Float,
    trackColor: Color,
    indicatorColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 4.dp.toPx()
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
            color = indicatorColor,
            startAngle = -90f,
            sweepAngle = progress * 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
