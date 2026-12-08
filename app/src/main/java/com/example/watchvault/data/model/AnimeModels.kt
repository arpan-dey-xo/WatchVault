package com.example.watchvault.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class AnimeListResponse(
    val pagination: PaginationDto? = null,
    val data: List<AnimeDto> = emptyList()
)


@Serializable
data class AnimeDetailResponse(
    val data: AnimeDto
)

@Serializable
data class PaginationDto(
    @SerialName("last_visible_page")
    val lastVisiblePage: Int? = null,
    @SerialName("has_next_page")
    val hasNextPage: Boolean = false,
    @SerialName("current_page")
    val currentPage: Int? = null
)

@Serializable
data class AnimeDto(
    @SerialName("mal_id")
    val malId: Int,
    val url: String? = null,
    val images: AnimeImagesDto? = null,
    val title: String = "",
    @SerialName("title_english")
    val titleEnglish: String? = null,
    @SerialName("title_japanese")
    val titleJapanese: String? = null,
    val type: String? = null,
    val source: String? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val airing: Boolean = false,
    val aired: AiredDto? = null,
    val duration: String? = null,
    val rating: String? = null,
    val score: Double? = null,
    @SerialName("scored_by")
    val scoredBy: Int? = null,
    val rank: Int? = null,
    val popularity: Int? = null,
    val synopsis: String? = null,
    val season: String? = null,
    val year: Int? = null,
    val studios: List<NamedEntityDto> = emptyList(),
    val genres: List<NamedEntityDto> = emptyList(),
    val themes: List<NamedEntityDto> = emptyList(),
    val demographics: List<NamedEntityDto> = emptyList()
) {
    val bestImageUrl: String?
        get() = images?.jpg?.largeImageUrl
            ?: images?.jpg?.imageUrl
            ?: images?.webp?.largeImageUrl
            ?: images?.webp?.imageUrl

    val displayTitle: String
        get() = title.ifBlank { titleEnglish ?: "Untitled Anime" }

    val genreNames: List<String>
        get() = genres.map { it.name }.filter { it.isNotBlank() }
}

@Serializable
data class AnimeImagesDto(
    val jpg: ImageFormatDto? = null,
    val webp: ImageFormatDto? = null
)

@Serializable
data class ImageFormatDto(
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("small_image_url")
    val smallImageUrl: String? = null,
    @SerialName("large_image_url")
    val largeImageUrl: String? = null
)

@Serializable
data class AiredDto(
    val string: String? = null
)

@Serializable
data class NamedEntityDto(
    @SerialName("mal_id")
    val malId: Int,
    val name: String = ""
)
