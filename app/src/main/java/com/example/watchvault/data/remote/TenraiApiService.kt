package com.example.watchvault.data.remote

import com.example.watchvault.data.model.AnimeDetailResponse
import com.example.watchvault.data.model.AnimeListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface TenraiApiService {

    @GET("top/anime")
    suspend fun getTopAnime(
        @Query("filter") filter: String = "bypopularity",
        @Query("sfw") sfw: String = "true",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): AnimeListResponse

    @GET("seasons/now")
    suspend fun getCurrentSeasonAnime(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 15
    ): AnimeListResponse

    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("sfw") sfw: String = "true",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): AnimeListResponse

    @GET("anime/{id}")
    suspend fun getAnimeDetails(
        @Path("id") animeId: Int
    ): AnimeDetailResponse
}
