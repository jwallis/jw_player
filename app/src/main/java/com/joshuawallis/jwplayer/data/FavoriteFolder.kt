package com.joshuawallis.jwplayer.data

/**
 * A folder saved to the favorites list. [folderChain] is the URI of the folder and each of its
 * ancestors up to the root, root first (see `FolderChain`) - a `DocumentFile` rebuilt from a bare
 * URI has no parent, so navigating to a favorite walks this chain down from the root instead.
 */
data class FavoriteFolder(
    val folderChain: List<String>,
    val folderName: String,
    val parentFolderName: String,
)

/** Packs/unpacks a list of [FavoriteFolder] into a single string for `SharedPreferences` storage. */
object FavoriteFolderCodec {
    private const val CHAIN_SEPARATOR = ""
    private const val FIELD_SEPARATOR = ""
    private const val ENTRY_SEPARATOR = ""

    fun encode(favorites: List<FavoriteFolder>): String =
        favorites.joinToString(ENTRY_SEPARATOR) { favorite ->
            listOf(
                favorite.folderChain.joinToString(CHAIN_SEPARATOR),
                favorite.folderName,
                favorite.parentFolderName,
            ).joinToString(FIELD_SEPARATOR)
        }

    fun decode(raw: String): List<FavoriteFolder> {
        if (raw.isEmpty()) return emptyList()
        return raw.split(ENTRY_SEPARATOR).map { entry ->
            val fields = entry.split(FIELD_SEPARATOR)
            FavoriteFolder(
                folderChain = fields[0].split(CHAIN_SEPARATOR),
                folderName = fields[1],
                parentFolderName = fields[2],
            )
        }
    }
}
