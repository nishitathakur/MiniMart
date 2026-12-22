package com.example.minimart.data.repository

import com.example.minimart.data.local.FavoriteDao
import com.example.minimart.data.local.toEntity
import com.example.minimart.data.local.toProduct
import com.example.minimart.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface FavoritesRepository {
    val favorites: Flow<List<Product>>
    suspend fun toggle(product: Product)
}

class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoritesRepository {

    override val favorites = favoriteDao.observeAll().map {
        list -> list.map { it.toProduct() }
    }

    override suspend fun toggle(product: Product) = favoriteDao.toggle(product.toEntity())

}