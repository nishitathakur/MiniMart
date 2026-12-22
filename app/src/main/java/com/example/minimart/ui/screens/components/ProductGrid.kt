package com.example.minimart.ui.screens.components

import androidx.compose.runtime.Composable
import com.example.minimart.data.model.Product

@Composable
fun ProductGrid(
    product: Product,
    favoriteIds: Set<Int>,
    onFavoriteClick: (Product) -> Unit,
    onProductClick: (Int) -> Unit,
) {

    ProductCard(
                product = product,
                isFavorite = product.id in favoriteIds,
                onFavoriteClick = { onFavoriteClick(product) },
                onClick = { onProductClick(product.id) }
    )

}