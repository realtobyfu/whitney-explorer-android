package com.tobiasfu.whiteneyexplorer.data.model

data class ArtworksResponse(
    val data: List<Artwork>,
    val meta: ResponseMeta,
    val links: PaginationLinks
)

data class ResponseMeta(
    val total: Int
)

data class PaginationLinks(
    val prev: String?,
    val next: String?,
    val first: String?,
    val last: String?
)
