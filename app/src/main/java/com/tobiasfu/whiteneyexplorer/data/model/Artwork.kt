package com.tobiasfu.whiteneyexplorer.data.model

data class Artwork(
    val id: String,
    val type: String,
    val attributes: ArtworkAttributes,
    val relationships: ArtworkRelationships?
)

data class ArtworkAttributes(
    val id: Int,
    val tmsId: Int,
    val title: String,
    val displayDate: String?,
    val accessionNumber: String?,
    val dimensions: String?,
    val medium: String?,
    val department: String?,
    val classification: String?,
    val creditLine: String?,
    val isVirtual: Boolean?,
    val isPortfolio: Boolean?,
    val edition: String?,
    val description: String?,
    val aiAltText: String?,
    val altText: String?,
    val onView: Boolean?,
    val displayArtistText: String?,
    val images: List<ArtworkImage>?
)

data class ArtworkImage(
    val id: Int,
    val url: String
)

data class ArtworkRelationships(
    val artists: RelationshipData?
)

data class RelationshipData(
    val data: List<RelationshipItem>
)

data class RelationshipItem(
    val id: String,
    val type: String
)
