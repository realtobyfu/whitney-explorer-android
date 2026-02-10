package com.tobiasfu.whiteneyexplorer.ui.screens

import com.tobiasfu.whiteneyexplorer.data.model.Artwork
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort

sealed interface CollectionUiState {
    data object Loading : CollectionUiState
    data class Success(
        val artworks: List<Artwork>,
        val totalCount: Int,
        val currentPage: Int,
        val totalPages: Int,
        val sort: ArtworkSort
    ) : CollectionUiState
    data class Error(val message: String) : CollectionUiState
}
