package com.joshuawallis.jwplayer.ui.navigation

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.documentfile.provider.DocumentFile
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.joshuawallis.jwplayer.data.AUDIO_EXTENSIONS
import com.joshuawallis.jwplayer.data.DirectoryLister
import com.joshuawallis.jwplayer.data.DirectoryListing
import com.joshuawallis.jwplayer.data.FavoriteFolder
import com.joshuawallis.jwplayer.data.SettingsRepository
import com.joshuawallis.jwplayer.playback.PlaybackViewModel
import com.joshuawallis.jwplayer.ui.screens.favorites.FavoritesScreen
import com.joshuawallis.jwplayer.ui.screens.main.FolderScrollPosition
import com.joshuawallis.jwplayer.ui.screens.main.MainScreen
import com.joshuawallis.jwplayer.ui.screens.queue.QueueScreen
import com.joshuawallis.jwplayer.ui.screens.settings.SettingsScreen
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object Route {
    const val MAIN = "main"
    const val SETTINGS = "settings"
    const val FAVORITES = "favorites"
    const val QUEUE = "queue"
}

@Composable
fun AppNavHost(
    playbackViewModel: PlaybackViewModel,
    settingsRepository: SettingsRepository,
    navController: NavHostController = rememberNavController(),
) {
    val context = LocalContext.current

    var rootFolderUri by remember { mutableStateOf(settingsRepository.getRootFolderUri()) }
    var whiteNoiseUri by remember { mutableStateOf(settingsRepository.getWhiteNoiseUri()) }
    val rootFolderDoc =
        remember(rootFolderUri) {
            rootFolderUri?.let { uri ->
                // A "file" scheme means the debug-only test backdoor set this
                // (see debug/TestSetRootFolderReceiver.kt) - a plain path, not
                // a real SAF tree grant, so it needs DocumentFile.fromFile
                // instead of fromTreeUri. Never happens in a release build,
                // since that receiver only exists in the debug source set.
                if (uri.scheme == "file") {
                    uri.path?.let { path -> DocumentFile.fromFile(File(path)) }
                } else {
                    DocumentFile.fromTreeUri(context, uri)
                }
            }
        }
    // Saved as the chain of folder URIs from the root, since a DocumentFile rebuilt
    // from a bare URI has no parentFile; restoring re-walks the chain from the root.
    val currentFolderSaver =
        Saver<DocumentFile?, ArrayList<String>>(
            save = { folder ->
                folder?.let { ArrayList(FolderChain.idsFromRoot(it, { doc -> doc.uri.toString() }, { doc -> doc.parentFile })) }
            },
            restore = { ids ->
                rootFolderDoc?.let { root ->
                    FolderChain.resolve(root, ids, { doc -> doc.uri.toString() }, { doc -> doc.listFiles().asList() })
                }
            },
        )
    var currentFolderDoc by rememberSaveable(rootFolderUri, stateSaver = currentFolderSaver) {
        mutableStateOf(rootFolderDoc)
    }

    // Plain in-memory map, deliberately not saved: every folder opens at the top on its
    // first visit in a fresh app session.
    val folderScrollPositions = remember { HashMap<Uri, FolderScrollPosition>() }

    // Hoisted above the NavHost (like folderScrollPositions) so it survives navigating to
    // Queue/Favorites and back - Route.MAIN's own composition is torn down while those
    // screens are shown, which would otherwise drop a cache remembered inside it and force
    // a slow synchronous re-list of the current folder on return.
    val listingCache = remember { ConcurrentHashMap<Uri, DirectoryListing>() }

    var favoriteFolders by remember { mutableStateOf(settingsRepository.getFavoriteFolders()) }

    // Set alongside currentFolderDoc when the user jumps to a track's folder (from the mini
    // player title or the Queue screen), so that track is highlighted even when it isn't the
    // one currently playing. Cleared on any ordinary folder navigation so it doesn't linger.
    var highlightOverrideUri by remember { mutableStateOf<Uri?>(null) }

    fun jumpToFile(file: DocumentFile) {
        file.parentFile?.let { currentFolderDoc = it }
        highlightOverrideUri = file.uri
    }

    NavHost(navController = navController, startDestination = Route.MAIN) {
        composable(Route.MAIN) {
            BackHandler(enabled = currentFolderDoc?.uri != rootFolderDoc?.uri) {
                currentFolderDoc?.parentFile?.let {
                    highlightOverrideUri = null
                    currentFolderDoc = it
                }
            }
            MainScreen(
                rootFolderDoc = rootFolderDoc,
                currentFolderDoc = currentFolderDoc,
                onFolderChange = {
                    highlightOverrideUri = null
                    currentFolderDoc = it
                },
                folderScrollPositions = folderScrollPositions,
                listingCache = listingCache,
                playbackViewModel = playbackViewModel,
                onAddFavorite = { folder ->
                    val chain = FolderChain.idsFromRoot(folder, { it.uri.toString() }, { it.parentFile })
                    val alreadyFavorited = favoriteFolders.any { it.folderChain.lastOrNull() == chain.lastOrNull() }
                    if (!alreadyFavorited) {
                        favoriteFolders =
                            favoriteFolders +
                            FavoriteFolder(
                                folderChain = chain,
                                folderName = folder.name.orEmpty(),
                                parentFolderName = folder.parentFile?.name.orEmpty(),
                            )
                        settingsRepository.setFavoriteFolders(favoriteFolders)
                    }
                    !alreadyFavorited
                },
                onFavoritesClick = { navController.navigate(Route.FAVORITES) },
                onQueueClick = { navController.navigate(Route.QUEUE) },
                onSettingsClick = { navController.navigate(Route.SETTINGS) },
                highlightOverrideUri = highlightOverrideUri,
                onTrackTitleClick = { playbackViewModel.currentLibraryFile()?.let(::jumpToFile) },
                onTrackPlayed = { highlightOverrideUri = null },
            )
        }
        composable(Route.QUEUE) {
            val queue by playbackViewModel.queue.collectAsState()
            QueueScreen(
                queue = queue,
                onRemoveFromQueue = { file -> playbackViewModel.removeFromQueue(file) },
                onSongClick = { file ->
                    jumpToFile(file)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.FAVORITES) {
            FavoritesScreen(
                favoriteFolders = favoriteFolders,
                onFolderSelected = { favorite ->
                    val folder =
                        rootFolderDoc?.let { root ->
                            FolderChain.resolve(root, favorite.folderChain, { it.uri.toString() }, { it.listFiles().asList() })
                        }
                    if (folder != null) {
                        highlightOverrideUri = null
                        currentFolderDoc = folder
                        val listing = DirectoryLister.list(folder, AUDIO_EXTENSIONS)
                        if (listing.files.isNotEmpty()) {
                            playbackViewModel.playLibraryFile(listing.files.first(), listing.files)
                        }
                    }
                    navController.popBackStack()
                },
                onRemoveFavorite = { favorite ->
                    favoriteFolders = favoriteFolders.filterNot { it.folderChain.lastOrNull() == favorite.folderChain.lastOrNull() }
                    settingsRepository.setFavoriteFolders(favoriteFolders)
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Route.SETTINGS) {
            SettingsScreen(
                rootFolderUri = rootFolderUri,
                onRootFolderChosen = { uri ->
                    rootFolderUri = uri
                    settingsRepository.setRootFolderUri(uri)
                },
                whiteNoiseUri = whiteNoiseUri,
                onWhiteNoiseChosen = { uri ->
                    whiteNoiseUri = uri
                    settingsRepository.setWhiteNoiseUri(uri)
                },
                playbackViewModel = playbackViewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
