package com.tobiasfu.whiteneyexplorer.data.repository

import com.tobiasfu.whiteneyexplorer.data.model.ArtworksResponse
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort

interface ArtworkRepository {
    suspend fun getArtworks(page: Int, sort: ArtworkSort): ArtworksResponse
    suspend fun searchArtworks(query: String, page: Int, sort: ArtworkSort): ArtworksResponse
}
