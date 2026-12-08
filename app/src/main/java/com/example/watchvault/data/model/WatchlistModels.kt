package com.example.watchvault.data.model

import kotlinx.serialization.Serializable


@Serializable
enum class WatchStatus(val label: String) {
    PLAN_TO_WATCH("Plan to Watch"),
    WATCHING("Watching"),
    COMPLETED("Completed"),
    ON_HOLD("On Hold")
}


enum class LibraryFilter(val label: String, val status: WatchStatus?) {
    ALL("All", null),
    WATCHING("Watching", WatchStatus.WATCHING),
    COMPLETED("Completed", WatchStatus.COMPLETED),
    PLAN_TO_WATCH("Plan to Watch", WatchStatus.PLAN_TO_WATCH),
    ON_HOLD("On Hold", WatchStatus.ON_HOLD)
}


@Serializable
data class WatchlistItem(
    val malId: Int,
    val title: String,
    val imageUrl: String? = null,
    val totalEpisodes: Int? = null,
    val episodesWatched: Int = 0,
    val status: WatchStatus = WatchStatus.PLAN_TO_WATCH,
    val score: Double? = null,
    val mediaType: String? = null,
    val genres: List<String> = emptyList(),
    val updatedAtMillis: Long = 0L
)


data class WatchlistStats(
    val totalAnime: Int = 0,
    val watchingCount: Int = 0,
    val completedCount: Int = 0,
    val planToWatchCount: Int = 0,
    val onHoldCount: Int = 0,
    val totalEpisodesWatched: Int = 0
)
