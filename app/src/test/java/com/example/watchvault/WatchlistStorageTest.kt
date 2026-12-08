package com.example.watchvault

import com.example.watchvault.data.local.WatchlistStorage
import com.example.watchvault.data.model.WatchStatus
import com.example.watchvault.data.model.WatchlistItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class WatchlistStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun loadWatchlist_missingFileReturnsEmptyList() {
        val file = File(tempFolder.root, "missing_watchlist.json")
        val storage = WatchlistStorage(file)

        val loaded = storage.loadWatchlist()
        assertTrue(loaded.isEmpty())
    }

    @Test
    fun loadWatchlist_corruptedJsonReturnsEmptyListSafely() {
        val file = tempFolder.newFile("corrupt_watchlist.json")
        file.writeText("{not valid json!!!")
        val storage = WatchlistStorage(file)

        val loaded = storage.loadWatchlist()
        assertTrue(loaded.isEmpty())
    }

    @Test
    fun saveAndLoadWatchlist_persistsAllFieldsAccurately() {
        val file = File(tempFolder.root, "watchlist.json")
        val storage = WatchlistStorage(file)

        val items = listOf(
            WatchlistItem(
                malId = 20,
                title = "Naruto",
                imageUrl = "https://cdn.myanimelist.net/images/anime/1141/142503l.jpg",
                totalEpisodes = 220,
                episodesWatched = 42,
                status = WatchStatus.WATCHING,
                score = 8.03,
                mediaType = "TV",
                genres = listOf("Action", "Adventure"),
                updatedAtMillis = 123456L
            )
        )

        storage.saveWatchlist(items)
        val restored = storage.loadWatchlist()

        assertEquals(1, restored.size)
        assertEquals(items.first(), restored.first())
    }
}
