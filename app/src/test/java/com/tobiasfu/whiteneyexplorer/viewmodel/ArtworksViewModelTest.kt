package com.tobiasfu.whiteneyexplorer.viewmodel

import com.tobiasfu.whiteneyexplorer.data.model.Artwork
import com.tobiasfu.whiteneyexplorer.data.model.ArtworkAttributes
import com.tobiasfu.whiteneyexplorer.data.model.ArtworksResponse
import com.tobiasfu.whiteneyexplorer.data.model.PaginationLinks
import com.tobiasfu.whiteneyexplorer.data.model.ResponseMeta
import com.tobiasfu.whiteneyexplorer.data.repository.FakeArtworkRepository
import com.tobiasfu.whiteneyexplorer.ui.screens.CollectionUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArtworksViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadInitial emits Success with artworks`() = runTest {
        val fakeRepo = FakeArtworkRepository()
        val testArtwork = makeTestArtwork(id = "1", title = "Test Painting")
        fakeRepo.result = Result.success(
            ArtworksResponse(
                data = listOf(testArtwork),
                meta = ResponseMeta(total = 1),
                links = PaginationLinks(null, null, null, null)
            )
        )
        val viewModel = ArtworksViewModel(repository = fakeRepo)

        viewModel.loadInitial()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CollectionUiState.Success)
        assertEquals(1, (state as CollectionUiState.Success).artworks.size)
        assertEquals("Test Painting", state.artworks[0].attributes.title)
    }

    @Test
    fun `loadInitial emits Error on network failure`() = runTest {
        val fakeRepo = FakeArtworkRepository()
        fakeRepo.result = Result.failure(RuntimeException("Network error"))
        val viewModel = ArtworksViewModel(repository = fakeRepo)

        viewModel.loadInitial()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CollectionUiState.Error)
        assertEquals("Network error", (state as CollectionUiState.Error).message)
    }

    @Test
    fun `search updates state with filtered results`() = runTest {
        val fakeRepo = FakeArtworkRepository()
        fakeRepo.result = Result.success(
            ArtworksResponse(
                data = listOf(makeTestArtwork(id = "2", title = "Sunset")),
                meta = ResponseMeta(total = 1),
                links = PaginationLinks(null, null, null, null)
            )
        )
        val viewModel = ArtworksViewModel(repository = fakeRepo)

        viewModel.searchText.value = "Sunset"
        viewModel.search()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is CollectionUiState.Success)
        assertEquals("Sunset", (state as CollectionUiState.Success).artworks[0].attributes.title)
    }

    private fun makeTestArtwork(id: String, title: String): Artwork {
        return Artwork(
            id = id,
            type = "artworks",
            attributes = ArtworkAttributes(
                id = id.toIntOrNull() ?: 0,
                tmsId = 0,
                title = title,
                displayDate = null,
                accessionNumber = null,
                dimensions = null,
                medium = null,
                department = null,
                classification = null,
                creditLine = null,
                isVirtual = null,
                isPortfolio = null,
                edition = null,
                description = null,
                aiAltText = null,
                altText = null,
                onView = null,
                displayArtistText = null,
                images = null
            ),
            relationships = null
        )
    }
}
