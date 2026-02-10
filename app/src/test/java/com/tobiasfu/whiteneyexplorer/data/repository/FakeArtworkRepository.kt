package com.tobiasfu.whiteneyexplorer.data.repository

import com.tobiasfu.whiteneyexplorer.data.model.ArtworksResponse
import com.tobiasfu.whiteneyexplorer.data.model.PaginationLinks
import com.tobiasfu.whiteneyexplorer.data.model.ResponseMeta
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort

class FakeArtworkRepository : ArtworkRepository {

    var result: Result<ArtworksResponse> = Result.success(
        ArtworksResponse(
            data = emptyList(),
            meta = ResponseMeta(total = 0),
            links = PaginationLinks(null, null, null, null)
        )
    )

    override suspend fun getArtworks(page: Int, sort: ArtworkSort): ArtworksResponse {
        return result.getOrThrow()
    }

    override suspend fun searchArtworks(
        query: String,
        page: Int,
        sort: ArtworkSort
    ): ArtworksResponse {
        return result.getOrThrow()
    }
}
