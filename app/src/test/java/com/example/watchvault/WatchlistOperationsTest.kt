package com.example.watchvault

import com.example.watchvault.data.model.AnimeDto
import com.example.watchvault.data.model.LibraryFilter
import com.example.watchvault.data.model.WatchStatus
import com.example.watchvault.data.model.WatchlistItem
import com.example.watchvault.data.model.WatchlistOperations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchlistOperationsTest {

    private fun sampleAnime(
        malId: Int = 20,
        title: String = "Naruto",
        episodes: Int? = 220
    ): AnimeDto {
        return AnimeDto(
            malId = malId,
            title = title,
            episodes = episodes,
            score = 8.03,
            type = "TV"
        )
    }

    @Test
    fun addOrUpdateAnime_addsNewEntryWithoutDuplicates() {
        val naruto = sampleAnime(malId = 20, title = "Naruto", episodes = 220)
        val firstAdd = WatchlistOperations.addOrUpdateAnime(
            currentList = emptyList(),
            anime = naruto,
            status = WatchStatus.WATCHING
        )
        assertEquals(1, firstAdd.size)
        assertEquals(WatchStatus.WATCHING, firstAdd.first().status)
        assertEquals(0, firstAdd.first().episodesWatched)

        // Adding the same anime again updates existing entry instead of creating a duplicate
        val secondAdd = WatchlistOperations.addOrUpdateAnime(
            currentList = firstAdd,
            anime = naruto,
            status = WatchStatus.COMPLETED
        )
        assertEquals(1, secondAdd.size)
        assertEquals(WatchStatus.COMPLETED, secondAdd.first().status)
        assertEquals(220, secondAdd.first().episodesWatched)
    }

    @Test
    fun updateEpisodesWatched_clampsBetweenZeroAndTotalEpisodes() {
        val item = WatchlistItem(
            malId = 52991,
            title = "Frieren",
            totalEpisodes = 28,
            episodesWatched = 10,
            status = WatchStatus.WATCHING
        )

        val overMax = WatchlistOperations.updateEpisodesWatched(listOf(item), 52991, 45)
        assertEquals(28, overMax.first().episodesWatched)

        val belowZero = WatchlistOperations.updateEpisodesWatched(listOf(item), 52991, -5)
        assertEquals(0, belowZero.first().episodesWatched)

        val valid = WatchlistOperations.updateEpisodesWatched(listOf(item), 52991, 15)
        assertEquals(15, valid.first().episodesWatched)
    }

    @Test
    fun updateEpisodesWatched_allowsIncrementWhenTotalEpisodesUnknown() {
        val ongoing = WatchlistItem(
            malId = 21,
            title = "One Piece",
            totalEpisodes = null,
            episodesWatched = 1000,
            status = WatchStatus.WATCHING
        )

        val updated = WatchlistOperations.updateEpisodesWatched(listOf(ongoing), 21, 1001)
        assertEquals(1001, updated.first().episodesWatched)
    }

    @Test
    fun removeAnime_removesOnlyMatchingEntry() {
        val list = listOf(
            WatchlistItem(malId = 20, title = "Naruto", status = WatchStatus.WATCHING),
            WatchlistItem(malId = 52991, title = "Frieren", status = WatchStatus.COMPLETED)
        )

        val updated = WatchlistOperations.removeAnime(list, 20)
        assertEquals(1, updated.size)
        assertEquals(52991, updated.first().malId)
    }

    @Test
    fun filterWatchlist_returnsExpectedCategories() {
        val list = listOf(
            WatchlistItem(malId = 1, title = "A", status = WatchStatus.WATCHING),
            WatchlistItem(malId = 2, title = "B", status = WatchStatus.COMPLETED),
            WatchlistItem(malId = 3, title = "C", status = WatchStatus.PLAN_TO_WATCH),
            WatchlistItem(malId = 4, title = "D", status = WatchStatus.ON_HOLD)
        )

        assertEquals(4, WatchlistOperations.filterWatchlist(list, LibraryFilter.ALL).size)
        assertEquals(1, WatchlistOperations.filterWatchlist(list, LibraryFilter.WATCHING).size)
        assertEquals(1, WatchlistOperations.filterWatchlist(list, LibraryFilter.COMPLETED).size)
        assertEquals(1, WatchlistOperations.filterWatchlist(list, LibraryFilter.PLAN_TO_WATCH).size)
        assertEquals(1, WatchlistOperations.filterWatchlist(list, LibraryFilter.ON_HOLD).size)
    }

    @Test
    fun calculateStats_computesAccurateTotalsAndEpisodeCounts() {
        val list = listOf(
            WatchlistItem(malId = 1, title = "A", episodesWatched = 12, status = WatchStatus.WATCHING),
            WatchlistItem(malId = 2, title = "B", episodesWatched = 24, status = WatchStatus.COMPLETED),
            WatchlistItem(malId = 3, title = "C", episodesWatched = 26, status = WatchStatus.COMPLETED),
            WatchlistItem(malId = 4, title = "D", episodesWatched = 0, status = WatchStatus.PLAN_TO_WATCH),
            WatchlistItem(malId = 5, title = "E", episodesWatched = 4, status = WatchStatus.ON_HOLD)
        )

        val stats = WatchlistOperations.calculateStats(list)
        assertEquals(5, stats.totalAnime)
        assertEquals(1, stats.watchingCount)
        assertEquals(2, stats.completedCount)
        assertEquals(1, stats.planToWatchCount)
        assertEquals(1, stats.onHoldCount)
        assertEquals(66, stats.totalEpisodesWatched)
    }

    @Test
    fun calculateStats_emptyListReturnsZeroes() {
        val stats = WatchlistOperations.calculateStats(emptyList())
        assertEquals(0, stats.totalAnime)
        assertEquals(0, stats.totalEpisodesWatched)
        assertTrue(stats.watchingCount == 0 && stats.completedCount == 0)
    }
}
