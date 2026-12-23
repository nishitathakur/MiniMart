package com.example.minimart.data.repository

import com.example.minimart.data.model.Product
import com.example.minimart.data.remote.ProductApi
import javax.inject.Inject

const val PAGE_SIZE = 5
interface ProductRepository {
    suspend fun getProducts(skip : Int = 0) : List<Product>
    suspend fun searchProducts(query: String) : List<Product>
    suspend fun getProduct(id: Int) : Product
}

class ProductRepositoryImpl @Inject constructor(
    private val api : ProductApi
) : ProductRepository {

    override suspend fun getProducts(skip : Int) = api.getProducts(limit = PAGE_SIZE,skip = skip).products

    override suspend fun searchProducts(query: String) =
        api.searchProducts(query).products.filter {
            it.title.contains(query, ignoreCase = true)
        }

    override suspend fun getProduct(id: Int) = api.getProduct(id)

}