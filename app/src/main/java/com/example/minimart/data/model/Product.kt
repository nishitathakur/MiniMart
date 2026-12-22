package com.example.minimart.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
    val images: List<String> = emptyList()
)

@Serializable
data class ProductResponse(
    val products: List<Product>
)