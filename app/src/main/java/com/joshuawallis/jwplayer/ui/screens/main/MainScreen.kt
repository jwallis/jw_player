package com.joshuawallis.jwplayer.ui.screens.main

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.joshuawallis.jwplayer.data.DirectoryListing
import com.joshuawallis.jwplayer.playback.MAX_QUEUE_SIZE
import com.joshuawallis.jwplayer.playback.POSITION_TICK_MS
import com.joshuawallis.jwplayer.playback.PlaybackMode
import com.joshuawallis.jwplayer.playback.PlaybackViewModel
import com.joshuawallis.jwplayer.playback.QueueResult
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

@Composable
fun MainScreen(
    rootFolderDoc: DocumentFile?,
    currentFolderDoc: DocumentFile?,
    onFolderChange: (DocumentFile) -> Unit,
    folderScrollPositions: MutableMap<Uri, FolderScrollPosition>,
    listingCache: ConcurrentHashMap<Uri, DirectoryListing>,
    playbackViewModel: PlaybackViewModel,
    onAddFavorite: (DocumentFile) -> Boolean,
    onFavoritesClick: () -> Unit,
    onQueueClick: () -> Unit,
    onSettingsClick: () -> Unit,
    highlightOverrideUri: Uri?,
    onTrackTitleClick: () -> Unit,
    onTrackPlayed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by playbackViewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var queueToConfirm by remember { mutableStateOf<List<DocumentFile>?>(null) }

    // Ticks the elapsed time only while a library track is playing and this screen is visible.
    LaunchedEffect(lifecycleOwner, uiState.mode, uiState.isPlaying) {
        if (uiState.mode != PlaybackMode.LIBRARY) return@LaunchedEffect
        val isPlaying = uiState.isPlaying
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            playbackViewModel.refreshPosition()
            while (isPlaying) {
                delay(POSITION_TICK_MS)
                playbackViewModel.refreshPosition()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        Spacer(modifier = Modifier.fillMaxWidth().height(8.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LibraryBrowser(
                rootFolderDoc = rootFolderDoc,
                currentFolderDoc = currentFolderDoc,
                onFolderChange = onFolderChange,
                onAddFavorite = { folder ->
                    if (onAddFavorite(folder)) Toast.makeText(context, "Added to favorites", Toast.LENGTH_SHORT).show()
                },
                highlightedUri = highlightOverrideUri ?: uiState.currentFileUri,
                onFilePlay = { file, siblings ->
                    val previousQueue = playbackViewModel.playLibraryFile(file, siblings)
                    if (previousQueue.isNotEmpty()) queueToConfirm = previousQueue
                    onTrackPlayed()
                },
                onAddToQueue = { file, siblings ->
                    val result = playbackViewModel.addToQueue(file, siblings)
                    val message =
                        when (result) {
                            is QueueResult.Added -> "Added to queue (${result.count}/$MAX_QUEUE_SIZE)"
                            QueueResult.QueueFull -> "Queue is full ($MAX_QUEUE_SIZE/$MAX_QUEUE_SIZE)"
                            QueueResult.StartedPlaying -> null
                        }
                    if (message != null) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    if (result is QueueResult.StartedPlaying) onTrackPlayed()
                },
                scrollPositions = folderScrollPositions,
                listingCache = listingCache,
                modifier = Modifier.fillMaxSize(),
            )
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onQueueClick,
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp).testTag("queue_icon"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.InsertDriveFile, contentDescription = "Queue")
                }
                IconButton(
                    onClick = onFavoritesClick,
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp).testTag("favorites_icon"),
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = "Favorites")
                }
                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.padding(8.dp).testTag("settings_icon"),
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "Settings")
                }
            }
        }

        MiniPlayer(
            uiState = uiState,
            onTogglePlayPause = playbackViewModel::togglePlayPause,
            onRestartOrPrevious = playbackViewModel::restartOrPrevious,
            onNext = playbackViewModel::next,
            onSeekTo = playbackViewModel::seekTo,
            onBeginHoldSeek = playbackViewModel::beginHoldSeek,
            onHoldSeekTick = playbackViewModel::applyHoldSeekTick,
            onEndHoldSeekNormally = playbackViewModel::endHoldSeekNormally,
            onTitleClick = onTrackTitleClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    queueToConfirm?.let { previousQueue ->
        AlertDialog(
            onDismissRequest = { queueToConfirm = null },
            title = { Text("Clear queue?") },
            confirmButton = {
                TextButton(
                    onClick = { queueToConfirm = null },
                    modifier = Modifier.testTag("clear_queue_yes"),
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        playbackViewModel.restoreQueue(previousQueue)
                        queueToConfirm = null
                    },
                    modifier = Modifier.testTag("clear_queue_no"),
                ) {
                    Text("No")
                }
            },
        )
    }
}
