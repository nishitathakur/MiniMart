package com.example.minimart.ui.screens.favorites

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Box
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

    Scaffold(topBar = { TopAppBar(title = { Text("Favourites") }) }) { padding ->
        Box(Modifier.padding(padding)) {
            when (val state = uiState) {
                UiState.Loading -> LoadingState()
                UiState.Empty -> MessageState("No Product Found")
                is UiState.Error -> MessageState(state.message)
                is UiState.Success ->
                    ProductGrid(state.data, favoriteIds, viewModel::toggle, onProductClick)
            }
        }
    }
}
