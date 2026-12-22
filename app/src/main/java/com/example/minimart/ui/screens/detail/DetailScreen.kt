package com.example.minimart.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.minimart.data.model.Product
import com.example.minimart.ui.screens.common.UiState
import com.example.minimart.ui.screens.components.FavoriteButton
import com.example.minimart.ui.screens.components.LoadingState
import com.example.minimart.ui.screens.components.MessageState
import com.example.minimart.ui.screens.favorites.FavoritesViewModel

import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
    favoritesViewModel: FavoritesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val product = (uiState as? UiState.Success)?.data
                    if (product != null) {
                        FavoriteButton(
                            isFavorite = product.id in favoriteIds,
                            onClick = { favoritesViewModel.toggle(product) },
                        )
                    }
                }
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)

        when (val state = uiState) {
            UiState.Loading -> LoadingState(modifier)
            is UiState.Error ->
                MessageState(state.message, modifier, viewModel::loadProduct)
            is UiState.Success -> ProductContent(state.data, modifier)
            UiState.Empty -> MessageState("No Product Found", modifier)
        }
    }
}

@Composable
private fun ProductContent(product: Product, modifier: Modifier = Modifier) {
    val images = product.images.ifEmpty { listOf(product.thumbnail) }
    val pagerState = rememberPagerState { images.size }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        HorizontalPager(state = pagerState) { page ->
            AsyncImage(
                model = images[page],
                contentDescription = product.title,
                modifier = Modifier.fillMaxWidth().height(320.dp),
            )
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(product.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                String.format(Locale.US, "$%.2f", product.price),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = "Rating")
                Spacer(Modifier.width(4.dp))
                Text(String.format(Locale.US, "%.1f", product.rating))
            }
            Text("Description", style = MaterialTheme.typography.titleMedium)
            Text(product.description)
        }
    }
}