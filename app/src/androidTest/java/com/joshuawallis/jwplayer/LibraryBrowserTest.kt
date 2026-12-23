package com.joshuawallis.jwplayer

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.joshuawallis.jwplayer.ui.screens.main.LibraryBrowser
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.ConcurrentHashMap

@RunWith(AndroidJUnit4::class)
class LibraryBrowserTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun showsFriendlyPlaceholderWhenNoRootFolderSelected() {
        composeTestRule.setContent {
            LibraryBrowser(
                rootFolderDoc = null,
                currentFolderDoc = null,
                onFolderChange = {},
                onAddFavorite = {},
                highlightedUri = null,
                onFilePlay = { _, _ -> },
                onAddToQueue = { _, _ -> },
                scrollPositions = mutableMapOf(),
                listingCache = ConcurrentHashMap(),
            )
        }

        composeTestRule.onNodeWithText("Please choose a root folder ").assertExists()
    }
}
