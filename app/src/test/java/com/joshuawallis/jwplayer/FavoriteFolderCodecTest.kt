package com.joshuawallis.jwplayer

import com.joshuawallis.jwplayer.data.FavoriteFolder
import com.joshuawallis.jwplayer.data.FavoriteFolderCodec
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteFolderCodecTest {
    @Test
    fun `round trips a single favorite`() {
        val favorite =
            FavoriteFolder(
                folderChain = listOf("content://root", "content://root/music"),
                folderName = "music",
                parentFolderName = "root",
            )
        assertEquals(listOf(favorite), FavoriteFolderCodec.decode(FavoriteFolderCodec.encode(listOf(favorite))))
    }

    @Test
    fun `round trips multiple favorites in order`() {
        val favorites =
            listOf(
                FavoriteFolder(listOf("root", "a"), "a", "root"),
                FavoriteFolder(listOf("root", "b", "c"), "c", "b"),
            )
        assertEquals(favorites, FavoriteFolderCodec.decode(FavoriteFolderCodec.encode(favorites)))
    }

    @Test
    fun `encodes an empty list as an empty string`() {
        assertEquals("", FavoriteFolderCodec.encode(emptyList()))
    }

    @Test
    fun `decodes an empty string as an empty list`() {
        assertEquals(emptyList<FavoriteFolder>(), FavoriteFolderCodec.decode(""))
    }
}
