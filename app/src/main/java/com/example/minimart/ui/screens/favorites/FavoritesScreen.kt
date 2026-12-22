package com.example.minimart.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.minimart.ui.screens.common.UiState
import com.example.minimart.ui.screens.components.LoadingState
import com.example.minimart.ui.screens.components.MessageState
import com.example.minimart.ui.screens.components.ProductGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onProductClick: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Favourites")
                    }
                }
            )
        }
    ) { paddingValues ->

        val modifier = Modifier.fillMaxSize().padding(paddingValues)

        when (val state = uiState) {

            UiState.Loading -> LoadingState(modifier)
            UiState.Empty -> MessageState("No Product Found", modifier)
            is UiState.Error -> MessageState(state.message, modifier)
            is UiState.Success ->
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    modifier = modifier,
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(
                        items = state.data,
                        key = { it.id }
                    ) { product ->

                        ProductGrid(
                            product = product,
                            favoriteIds = favoriteIds,
                            onFavoriteClick = viewModel::toggle,
                            onProductClick = onProductClick
                        )
                    }
                }

        }
    }
}

