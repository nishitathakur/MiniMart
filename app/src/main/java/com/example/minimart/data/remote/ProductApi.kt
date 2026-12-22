package com.example.minimart.data.remote

import com.example.minimart.data.model.Product
import com.example.minimart.data.model.ProductResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query


interface ProductApi {

    @GET("products")
    suspend fun getProducts(@Query("limit") limit : Int = 0) : ProductResponse

    @GET("products/search")
    suspend fun searchProducts(@Query("q") query : String) : ProductResponse

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id : Int) : Product
}