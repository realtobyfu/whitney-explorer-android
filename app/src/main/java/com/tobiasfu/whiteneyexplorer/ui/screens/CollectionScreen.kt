package com.tobiasfu.whiteneyexplorer.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tobiasfu.whiteneyexplorer.data.remote.ArtworkSort
import com.tobiasfu.whiteneyexplorer.data.repository.ArtworkStore
import com.tobiasfu.whiteneyexplorer.ui.components.ArtworkGridItem
import com.tobiasfu.whiteneyexplorer.ui.components.PaginationControls
import com.tobiasfu.whiteneyexplorer.ui.components.SearchBar
import com.tobiasfu.whiteneyexplorer.viewmodel.ArtworksViewModel

@Composable
fun CollectionScreen(
    viewModel: ArtworksViewModel = viewModel(),
    onArtworkClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchText by viewModel.searchText.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadInitial()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "COLLECTION",
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp)
        )

        SearchBar(
            text = searchText,
            onTextChange = { viewModel.searchText.value = it },
            onSearch = { viewModel.search() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {
            is CollectionUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is CollectionUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Unable to load artworks",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = state.message,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(
                        onClick = { viewModel.loadInitial() },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("RETRY")
                    }
                }
            }

            is CollectionUiState.Success -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    WorksCountRow(
                        totalCount = state.totalCount,
                        currentSort = state.sort,
                        onSortChange = { viewModel.applySort(it) }
                    )

                    val chunked = state.artworks.chunked(2)
                    chunked.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            row.forEach { artwork ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            ArtworkStore.put(artwork)
                                            onArtworkClick(artwork.id)
                                        }
                                ) {
                                    ArtworkGridItem(artwork = artwork)
                                }
                            }
                            if (row.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    PaginationControls(
                        currentPage = state.currentPage,
                        totalPages = state.totalPages,
                        hasPrevious = state.currentPage > 1,
                        hasNext = state.currentPage < state.totalPages,
                        onPageClick = { viewModel.goToPage(it) },
                        onPrevious = { viewModel.navigateToPreviousPage() },
                        onNext = { viewModel.navigateToNextPage() }
                    )

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun WorksCountRow(
    totalCount: Int,
    currentSort: ArtworkSort,
    onSortChange: (ArtworkSort) -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (totalCount > 0) {
            Text(
                text = "$totalCount works",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Box {
            TextButton(onClick = { sortMenuExpanded = true }) {
                Text(
                    text = "SORT ▾",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color.Black
                )
            }
            DropdownMenu(
                expanded = sortMenuExpanded,
                onDismissRequest = { sortMenuExpanded = false }
            ) {
                ArtworkSort.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (option == currentSort) "✓ ${option.label}" else option.label
                            )
                        },
                        onClick = {
                            onSortChange(option)
                            sortMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}
