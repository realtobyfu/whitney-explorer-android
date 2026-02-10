package com.tobiasfu.whiteneyexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort
import com.tobiasfu.whiteneyexplorer.data.repository.ArtworkRepository
import com.tobiasfu.whiteneyexplorer.data.repository.DefaultArtworkRepository
import com.tobiasfu.whiteneyexplorer.ui.screens.CollectionUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArtworksViewModel(
    private val repository: ArtworkRepository = DefaultArtworkRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CollectionUiState>(CollectionUiState.Loading)
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    val searchText = MutableStateFlow("")

    private var currentSearchQuery = ""
    private var currentPage = 1
    private var currentSort = ArtworkSort.DEFAULT
    private var fetchJob: Job? = null

    fun loadInitial() {
        currentPage = 1
        fetchPage()
    }

    fun search() {
        currentSearchQuery = searchText.value.trim()
        currentPage = 1
        fetchPage()
    }

    fun applySort(newSort: ArtworkSort) {
        currentSort = newSort
        currentPage = 1
        fetchPage()
    }

    fun goToPage(page: Int) {
        if (page < 1 || page == currentPage) return
        currentPage = page
        fetchPage()
    }

    fun navigateToNextPage() {
        val state = _uiState.value
        if (state is CollectionUiState.Success && currentPage < state.totalPages) {
            goToPage(currentPage + 1)
        }
    }

    fun navigateToPreviousPage() {
        if (currentPage > 1) {
            goToPage(currentPage - 1)
        }
    }

    private fun fetchPage() {
        fetchJob?.cancel()

        fetchJob = viewModelScope.launch {
            _uiState.value = CollectionUiState.Loading

            try {
                val response = if (currentSearchQuery.isEmpty()) {
                    repository.getArtworks(currentPage, currentSort)
                } else {
                    repository.searchArtworks(currentSearchQuery, currentPage, currentSort)
                }

                val totalPages = if (response.meta.total > 0) {
                    (response.meta.total + PAGE_SIZE - 1) / PAGE_SIZE
                } else {
                    1
                }

                _uiState.value = CollectionUiState.Success(
                    artworks = response.data,
                    totalCount = response.meta.total,
                    currentPage = currentPage,
                    totalPages = totalPages,
                    sort = currentSort
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.value = CollectionUiState.Error(
                    message = e.localizedMessage ?: "Unknown error"
                )
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 30
    }
}
