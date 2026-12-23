package com.example.minimart.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CenterAlignedTopAppBar
import com.example.minimart.R
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
fun HomeScreen(
                onProductClick: (Int) -> Unit,
                darkTheme: Boolean, onToggleTheme: () -> Unit,
                viewModel: HomeViewModel = hiltViewModel(),
                favoritesViewModel: FavoritesViewModel = hiltViewModel()) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Home") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            painter = painterResource(
                                if (darkTheme) R.drawable.lightmode else R.drawable.darkmode
                            ),
                            contentDescription = if (darkTheme) "Switch to Light Mode" else "Dark Mode",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
            )
        })
    { paddingValues ->


        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {

            SearchField(viewModel.query, viewModel::onQueryChange)

            when (val state = uiState) {
                UiState.Loading -> LoadingState()
                UiState.Empty -> MessageState("No Product Found")
                is UiState.Error -> MessageState(state.message, onRetry = viewModel::retry)
                is UiState.Success -> PullToRefreshBox(
                    isRefreshing = viewModel.isRefreshing,
                    onRefresh = viewModel::refresh,
                ) {
                    ProductGrid(
                        state.data,
                        favoriteIds,
                        favoritesViewModel::toggle,
                        onProductClick,
                        isLoadingMore = viewModel.isLoadingMore,
                        onLoadMore = viewModel::loadMore,
                    )
                }
            }
        }
    }
}



