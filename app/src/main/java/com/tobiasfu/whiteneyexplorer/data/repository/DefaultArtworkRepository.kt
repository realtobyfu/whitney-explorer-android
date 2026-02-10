package com.tobiasfu.whiteneyexplorer.data.repository

import com.tobiasfu.whiteneyexplorer.data.model.ArtworksResponse
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkApi
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort
import com.tobiasfu.whiteneyexplorer.data.remote.RetrofitInstance

class DefaultArtworkRepository(
    private val api: ArtworkApi = RetrofitInstance.api
) : ArtworkRepository {

    override suspend fun getArtworks(page: Int, sort: ArtworkSort): ArtworksResponse {
        return api.fetchArtworks(
            page = page,
            sort = sort.value.ifEmpty { null }
        )
    }

    override suspend fun searchArtworks(
        query: String,
        page: Int,
        sort: ArtworkSort
    ): ArtworksResponse {
        return api.searchArtworks(
            query = query,
            page = page,
            sort = sort.value.ifEmpty { null }
        )
    }
}
