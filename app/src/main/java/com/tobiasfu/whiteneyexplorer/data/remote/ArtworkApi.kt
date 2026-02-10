package com.tobiasfu.whiteneyexplorer.data.remote

import com.tobiasfu.whiteneyexplorer.data.model.ArtworksResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ArtworkApi {

    @GET("artworks")
    suspend fun fetchArtworks(
        @Query("page") page: Int,
        @Query("q[s]") sort: String? = null
    ): ArtworksResponse

    @GET("artworks")
    suspend fun searchArtworks(
        @Query("q[title_cont]") query: String,
        @Query("page") page: Int,
        @Query("q[s]") sort: String? = null
    ): ArtworksResponse
}
