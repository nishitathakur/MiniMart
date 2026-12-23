package com.example.minimart.ui.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.minimart.data.model.Product
import com.example.minimart.ui.theme.MiniMartTheme
import java.util.Locale

@Composable
fun ProductCard(product: Product,isFavorite: Boolean,onFavoriteClick: () -> Unit,onClick: () -> Unit,modifier: Modifier = Modifier){

    Column(modifier.clickable(onClick = onClick)) {

        Box {
            AsyncImage(
                model = product.thumbnail,
                contentDescription = product.title,
                modifier = Modifier.fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            FavoriteButton(isFavorite, onFavoriteClick, Modifier.align(Alignment.TopEnd))
        }
        Spacer(Modifier.height(8.dp))

        Text(
            text = product.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = String.format(Locale.US, "$%.2f", product.price),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

}

@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
            tint = if (isFavorite) Color.Red else Color.Gray,
        )
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun ProductCardPreview() {
    MiniMartTheme {
        ProductCard(
            product = Product(1, "Ceramic Vase", "A vase", 45.0, 4.5, ""),
            isFavorite = true,
            onFavoriteClick = {},
            onClick = {},
        )
    }
}