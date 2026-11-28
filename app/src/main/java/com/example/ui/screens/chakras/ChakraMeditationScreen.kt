package com.example.ui.screens.chakras

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AudioPlaybackState
import com.example.domain.model.ChakraDetail
import com.example.domain.model.ChakraPracticeSession
import com.example.domain.model.MantraAudioAsset
import com.example.domain.model.MantraDetail
import com.example.ui.components.EditorialPillChip
import com.example.ui.components.SanctuaryCard
import com.example.ui.theme.LocalSanctuaryColors
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChakraMeditationScreen(
    chakra: ChakraDetail,
    mantra: MantraDetail?,
    fallbackOmMantra: MantraDetail?,
    ambientBowlAsset: MantraAudioAsset,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onToggleMantraAudio: (MantraDetail) -> Unit,
    onToggleLoop: () -> Unit,
    onToggleAmbientBowl: () -> Unit,
    onStopAudio: () -> Unit,
    onPauseAudio: () -> Unit = {},
    onCompletePractice: (ChakraPracticeSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(chakra.colorHex)
    val hairline = LocalSanctuaryColors.current.hairlineBorder
    var targetReps by rememberSaveable { mutableIntStateOf(27) }
    var currentReps by rememberSaveable { mutableIntStateOf(0) }
    var isTimerRunning by rememberSaveable { mutableStateOf(false) }
    var elapsedSeconds by rememberSaveable { mutableIntStateOf(0) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("27") }
    var completedSummary by remember { mutableStateOf<ChakraPracticeSession?>(null) }

    val playableMantra = when {
        mantra?.audioAsset != null -> mantra
        fallbackOmMantra?.audioAsset != null -> fallbackOmMantra
        else -> null
    }
    val isUsingOmFallback = mantra?.audioAsset == null && playableMantra != null

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "chakra_meditation_breath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath_scale",
    )

    val repProgress = (currentReps.toFloat() / targetReps.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        onStopAudio()
                        onBack()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chakra_meditation_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.details_back),
                    )
                }

                Text(
                    text = "${chakra.nameRu} · ${stringResource(R.string.chakra_meditation_title)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.size(48.dp))
            }

            HorizontalDivider(thickness = 0.8.dp, color = hairline)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    SanctuaryCard(
                        borderColor = accent.copy(alpha = 0.4f),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .scale(if (isTimerRunning) breathScale else 1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                ChakraEmblem(
                                    chakra = chakra,
                                    size = 88.dp,
                                    isSelected = true,
                                )
                            }

                            Text(
                                text = mantra?.originalScript ?: chakra.bijaDevanagari,
                                style = MaterialTheme.typography.headlineMedium,
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = mantra?.titleRu ?: "${chakra.nameRu} (${chakra.bijaTranslitIast})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = mantra?.phoneticGuideRu ?: chakra.bijaPhoneticRu,
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                item {
                    SanctuaryCard {
                        Text(
                            text = stringResource(R.string.chakra_meditation_rep_target),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(9, 27, 54, 108).forEach { preset ->
                                EditorialPillChip(
                                    label = "$preset",
                                    selected = targetReps == preset,
                                    onClick = { targetReps = preset },
                                    modifier = Modifier.testTag("rep_preset_$preset"),
                                )
                            }
                            EditorialPillChip(
                                label = if (targetReps !in listOf(9, 27, 54, 108)) {
                                    "${stringResource(R.string.chakra_meditation_custom_target)}: $targetReps"
                                } else {
                                    stringResource(R.string.chakra_meditation_custom_target)
                                },
                                selected = targetReps !in listOf(9, 27, 54, 108),
                                onClick = {
                                    customInput = targetReps.toString()
                                    showCustomDialog = true
                                },
                                modifier = Modifier.testTag("rep_preset_custom"),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { repProgress },
                            color = accent,
                            trackColor = accent.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$currentReps / $targetReps",
                                style = MaterialTheme.typography.headlineLarge,
                                color = accent,
                                modifier = Modifier.testTag("meditation_rep_counter_text"),
                            )
                            Text(
                                text = formatTimerSeconds(elapsedSeconds),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("meditation_elapsed_timer"),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            onClick = {
                                currentReps += 1
                                if (!isTimerRunning) isTimerRunning = true
                            },
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.12f),
                            border = BorderStroke(1.5.dp, accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .testTag("meditation_rep_tap_button"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.chakra_meditation_tap_bead),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { if (currentReps > 0) currentReps -= 1 },
                                enabled = currentReps > 0,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, hairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                            ) {
                                Text(text = stringResource(R.string.chakra_meditation_undo_rep))
                            }
                            OutlinedButton(
                                onClick = {
                                    currentReps = 0
                                    elapsedSeconds = 0
                                    isTimerRunning = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, hairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = stringResource(R.string.chakra_meditation_reset_reps))
                            }
                        }
                    }
                }

                item {
                    SanctuaryCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (isTimerRunning) {
                                        isTimerRunning = false
                                        onPauseAudio()
                                    } else {
                                        isTimerRunning = true
                                        if (playableMantra != null && !playbackState.isPlaying) {
                                            onToggleMantraAudio(playableMantra)
                                        } else if (!playbackState.ambientBowlPlaying) {
                                            onToggleAmbientBowl()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, hairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("meditation_timer_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (isTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (isTimerRunning) R.string.meditation_pause else R.string.meditation_start,
                                    ),
                                )
                            }

                            Button(
                                onClick = {
                                    isTimerRunning = false
                                    onStopAudio()
                                    val session = ChakraPracticeSession(
                                        chakraId = chakra.id,
                                        chakraNameRu = chakra.nameRu,
                                        mantraId = mantra?.id,
                                        mantraTitleRu = mantra?.titleRu ?: chakra.bijaTranslitIast,
                                        targetRepetitions = targetReps,
                                        completedRepetitions = currentReps,
                                        durationSeconds = elapsedSeconds,
                                        usedMantraAudio = playbackState.activeMantraId != null,
                                        usedAmbientBowl = playbackState.ambientBowlEnabled,
                                        completedAtEpochMs = System.currentTimeMillis(),
                                    )
                                    onCompletePractice(session)
                                    completedSummary = session
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("meditation_complete_button"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = stringResource(R.string.chakra_meditation_finish))
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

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
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.chakra_meditation_sound_bowl),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${ambientBowlAsset.performerOrAuthor} · ${ambientBowlAsset.license}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = playbackState.ambientBowlEnabled,
                                onCheckedChange = { onToggleAmbientBowl() },
                                modifier = Modifier.testTag("meditation_bowl_switch"),
                            )
                        }

                        if (playableMantra != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val mantraActive = playbackState.activeMantraId == playableMantra.id && playbackState.isPlaying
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
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Column {
                                        Text(
                                            text = stringResource(
                                                if (isUsingOmFallback) {
                                                    R.string.chakra_meditation_sound_om_fallback
                                                } else {
                                                    R.string.chakra_meditation_sound_mantra
                                                },
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = playableMantra.audioAsset?.performerOrAuthor.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EditorialPillChip(
                                        label = stringResource(R.string.mantra_audio_loop),
                                        selected = playbackState.isLooping,
                                        onClick = onToggleLoop,
                                    )
                                    Button(
                                        onClick = { onToggleMantraAudio(playableMantra) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                if (mantraActive) R.string.mantra_audio_pause else R.string.mantra_audio_play,
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text(stringResource(R.string.chakra_meditation_custom_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { txt -> customInput = txt.filter { it.isDigit() } },
                    label = { Text(stringResource(R.string.chakra_meditation_custom_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = customInput.toIntOrNull()?.coerceIn(1, 1080)
                        if (parsed != null) targetReps = parsed
                        showCustomDialog = false
                    },
                ) {
                    Text(stringResource(R.string.meditation_start))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text(stringResource(R.string.texts_close))
                }
            },
        )
    }

    completedSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = {
                completedSummary = null
                onBack()
            },
            title = { Text(stringResource(R.string.chakra_meditation_completed_title)) },
            text = {
                Text(
                    text = stringResource(
                        R.string.chakra_meditation_completed_body,
                        summary.completedRepetitions,
                        formatTimerSeconds(summary.durationSeconds),
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        completedSummary = null
                        onBack()
                    },
                ) {
                    Text(stringResource(R.string.texts_close))
                }
            },
        )
    }
}

private fun formatTimerSeconds(totalSec: Int): String {
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
