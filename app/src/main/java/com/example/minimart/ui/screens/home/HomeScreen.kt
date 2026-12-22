package com.example.minimart.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.minimart.ui.screens.common.UiState
import com.example.minimart.ui.screens.components.LoadingState
import com.example.minimart.ui.screens.components.MessageState
import com.example.minimart.ui.screens.components.ProductGrid
import com.example.minimart.ui.screens.components.SearchField
import com.example.minimart.ui.screens.favorites.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onProductClick: (Int) -> Unit,
               viewModel: HomeViewModel = hiltViewModel(),
               favoritesViewModel: FavoritesViewModel = hiltViewModel(),){

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {TopAppBar (title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = "Home") }
        }) }

    )
    { paddingValues ->

        val modifier = Modifier.padding(paddingValues)

        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {

            SearchField(viewModel.query, viewModel::onQueryChange)

            when (val state = uiState) {
                UiState.Loading -> LoadingState(modifier)
                UiState.Empty -> MessageState("No Product Found", modifier)
                is UiState.Error -> MessageState(state.message, modifier, viewModel::retry)
                is UiState.Success -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(
                        state.data,
                        key = { it.id }) { product ->
                        ProductGrid(state.data, favoriteIds, favoritesViewModel::toggle, onProductClick)                    }
                }
            }

        }
    }

}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen({})
}