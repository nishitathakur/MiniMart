package com.example.minimart.ui.screens.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.minimart.data.model.Product

@Composable
fun ProductGrid(
    products: List<Product>,
    favoriteIds: Set<Int>,
    onFavoriteClick: (Product) -> Unit,
    onProductClick: (Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                isFavorite = product.id in favoriteIds,
                onFavoriteClick = { onFavoriteClick(product) },
                onClick = { onProductClick(product.id) },
            )
        }
    }
}