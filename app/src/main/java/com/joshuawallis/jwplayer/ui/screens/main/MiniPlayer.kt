package com.joshuawallis.jwplayer.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.joshuawallis.jwplayer.playback.PlaybackUiState
import com.joshuawallis.jwplayer.playback.SeekDirection
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun MiniPlayer(
    uiState: PlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onRestartOrPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onBeginHoldSeek: () -> Unit,
    onHoldSeekTick: (SeekDirection, Long) -> Boolean,
    onEndHoldSeekNormally: () -> Unit,
    onTitleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        val titleLine = if (uiState.artist.isNotBlank()) "${uiState.artist} - ${uiState.title}" else uiState.title
        Text(
            text = titleLine,
            maxLines = 1,
            style = MaterialTheme.typography.titleMedium,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_text")
                    .clickable(onClick = onTitleClick)
                    .semantics { contentDescription = "Now playing: $titleLine" }
                    .basicMarquee(),
        )

        Spacer(Modifier.height(4.dp))

        val elapsed = formatTime(uiState.positionMs, uiState.durationMs)
        val elapsedDisplay =
            if (uiState.durationMs > 0) {
                "$elapsed / ${formatTime(uiState.durationMs, uiState.durationMs)}"
            } else {
                elapsed
            }
        Text(
            text = elapsedDisplay,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("elapsed_time_text")
                    .semantics { contentDescription = "Elapsed time $elapsedDisplay" },
        )

        Spacer(Modifier.height(4.dp))

        val progress =
            if (uiState.durationMs > 0) {
                (uiState.positionMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

        SeekBar(
            progress = progress,
            onSeek = { fraction -> onSeekTo((fraction * uiState.durationMs).toLong()) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onRestartOrPrevious, modifier = Modifier.testTag("previous_button")) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Restart or previous track")
            }

            HoldSeekButton(
                icon = Icons.Filled.FastRewind,
                contentDescription = "Seek backward",
                testTag = "seek_backward_button",
                direction = SeekDirection.BACKWARD,
                onBegin = onBeginHoldSeek,
                onTick = onHoldSeekTick,
                onEndNormally = onEndHoldSeekNormally,
            )

            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.testTag(if (uiState.isPlaying) "pause_button" else "play_button"),
            ) {
                Icon(
                    imageVector = if (uiState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                )
            }

            HoldSeekButton(
                icon = Icons.Filled.FastForward,
                contentDescription = "Seek forward",
                testTag = "seek_forward_button",
                direction = SeekDirection.FORWARD,
                onBegin = onBeginHoldSeek,
                onTick = onHoldSeekTick,
                onEndNormally = onEndHoldSeekNormally,
            )

            IconButton(onClick = onNext, modifier = Modifier.testTag("next_button")) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next track")
            }
        }
    }
}

private const val ONE_HOUR_MS = 60 * 60 * 1000L

/**
 * Formats a playback time for display.
 *
 * Uses `MM:SS` when both the time and the track's duration are under one hour,
 * and `H:MM:SS` once either one reaches an hour. Basing the choice on the duration too
 * keeps elapsed and total times in the same format, and keeps the format steady for the
 * whole of a long track instead of switching mid-play.
 * A [durationMs] of 0 means the duration is unknown, so only the time itself decides.
 *
 * Examples:
 * - `formatTime(42_000)` -> `"00:42"`
 * - `formatTime(3_599_000)` -> `"59:59"`
 * - `formatTime(3_909_000)` -> `"1:05:09"`
 * - `formatTime(positionMs = 125_000, durationMs = 4_000_000)` -> `"0:02:05"`
 */
internal fun formatTime(
    positionMs: Long,
    durationMs: Long = 0L,
): String {
    val totalSeconds = (positionMs / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val showHours = positionMs >= ONE_HOUR_MS || durationMs >= ONE_HOUR_MS
    return if (showHours) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

@Composable
private fun SeekBar(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragProgress by remember { mutableStateOf<Float?>(null) }
    val displayProgress = (dragProgress ?: progress).coerceIn(0f, 1f)
    val currentOnSeek by rememberUpdatedState(onSeek)

    BoxWithConstraints(
        modifier =
            modifier
                .height(24.dp)
                .testTag("seek_bar")
                .semantics { contentDescription = "Seek bar" }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        currentOnSeek((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }.pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragProgress = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDrag = { change, _ ->
                            dragProgress = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            dragProgress?.let(currentOnSeek)
                            dragProgress = null
                        },
                        onDragCancel = { dragProgress = null },
                    )
                },
    ) {
        val trackWidth = maxWidth
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant),
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = trackWidth * displayProgress - 6.dp)
                    .size(12.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
    }
}

@Composable
private fun HoldSeekButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    direction: SeekDirection,
    onBegin: () -> Unit,
    onTick: (SeekDirection, Long) -> Boolean,
    onEndNormally: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val description = contentDescription
    Box(
        modifier =
            Modifier
                .size(48.dp)
                .testTag(testTag)
                .semantics(mergeDescendants = true) {
                    this.contentDescription = description
                    role = Role.Button
                }.pointerInput(direction) {
                    detectTapGestures(
                        onPress = {
                            var endedAtEdge = false
                            val job =
                                scope.launch {
                                    onBegin()
                                    var lastTick = System.currentTimeMillis()
                                    while (isActive) {
                                        delay(30)
                                        val now = System.currentTimeMillis()
                                        val elapsed = now - lastTick
                                        lastTick = now
                                        if (onTick(direction, elapsed)) {
                                            endedAtEdge = true
                                            break
                                        }
                                    }
                                }
                            try {
                                awaitRelease()
                            } finally {
                                job.cancel()
                                if (!endedAtEdge) onEndNormally()
                            }
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null)
    }
}
