package com.example.watchvault.data.model

object WatchlistOperations {

    fun clampEpisodes(episodesWatched: Int, totalEpisodes: Int?): Int {
        val nonNegative = episodesWatched.coerceAtLeast(0)
        return if (totalEpisodes != null && totalEpisodes >= 0) {
            nonNegative.coerceAtMost(totalEpisodes)
        } else {
            nonNegative
        }
    }

    fun addOrUpdateAnime(
        currentList: List<WatchlistItem>,
        anime: AnimeDto,
        status: WatchStatus,
        timestampMillis: Long = System.currentTimeMillis()
    ): List<WatchlistItem> {
        val existing = currentList.find { it.malId == anime.malId }
        return if (existing != null) {
            val targetEpisodes = if (status == WatchStatus.COMPLETED && anime.episodes != null) {
                anime.episodes
            } else {
                clampEpisodes(existing.episodesWatched, anime.episodes ?: existing.totalEpisodes)
            }
            currentList.map { item ->
                if (item.malId == anime.malId) {
                    item.copy(
                        title = anime.displayTitle,
                        imageUrl = anime.bestImageUrl ?: item.imageUrl,
                        totalEpisodes = anime.episodes ?: item.totalEpisodes,
                        episodesWatched = targetEpisodes,
                        status = status,
                        score = anime.score ?: item.score,
                        mediaType = anime.type ?: item.mediaType,
                        genres = anime.genreNames.ifEmpty { item.genres },
                        updatedAtMillis = timestampMillis
                    )
                } else {
                    item
                }
            }
        } else {
            val initialEpisodes = if (status == WatchStatus.COMPLETED && anime.episodes != null) {
                anime.episodes
            } else {
                0
            }
            val newItem = WatchlistItem(
                malId = anime.malId,
                title = anime.displayTitle,
                imageUrl = anime.bestImageUrl,
                totalEpisodes = anime.episodes,
                episodesWatched = clampEpisodes(initialEpisodes, anime.episodes),
                status = status,
                score = anime.score,
                mediaType = anime.type,
                genres = anime.genreNames,
                updatedAtMillis = timestampMillis
            )
            listOf(newItem) + currentList
        }
    }

    fun updateStatus(
        currentList: List<WatchlistItem>,
        malId: Int,
        newStatus: WatchStatus,
        timestampMillis: Long = System.currentTimeMillis()
    ): List<WatchlistItem> {
        return currentList.map { item ->
            if (item.malId == malId) {
                val updatedEpisodes = if (newStatus == WatchStatus.COMPLETED && item.totalEpisodes != null) {
                    item.totalEpisodes
                } else {
                    clampEpisodes(item.episodesWatched, item.totalEpisodes)
                }
                item.copy(
                    status = newStatus,
                    episodesWatched = updatedEpisodes,
                    updatedAtMillis = timestampMillis
                )
            } else {
                item
            }
        }
    }

    fun updateEpisodesWatched(
        currentList: List<WatchlistItem>,
        malId: Int,
        newEpisodes: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ): List<WatchlistItem> {
        return currentList.map { item ->
            if (item.malId == malId) {
                item.copy(
                    episodesWatched = clampEpisodes(newEpisodes, item.totalEpisodes),
                    updatedAtMillis = timestampMillis
                )
            } else {
                item
            }
        }
    }

    fun removeAnime(currentList: List<WatchlistItem>, malId: Int): List<WatchlistItem> {
        return currentList.filterNot { it.malId == malId }
    }

    fun filterWatchlist(items: List<WatchlistItem>, filter: LibraryFilter): List<WatchlistItem> {
        val targetStatus = filter.status ?: return items
        return items.filter { it.status == targetStatus }
    }

    fun calculateStats(items: List<WatchlistItem>): WatchlistStats {
        return WatchlistStats(
            totalAnime = items.size,
            watchingCount = items.count { it.status == WatchStatus.WATCHING },
            completedCount = items.count { it.status == WatchStatus.COMPLETED },
            planToWatchCount = items.count { it.status == WatchStatus.PLAN_TO_WATCH },
            onHoldCount = items.count { it.status == WatchStatus.ON_HOLD },
            totalEpisodesWatched = items.sumOf { it.episodesWatched }
        )
    }
}
