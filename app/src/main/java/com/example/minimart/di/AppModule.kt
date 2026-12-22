package com.example.minimart.di

import com.example.minimart.data.remote.ProductApi
import com.example.minimart.data.repository.ProductRepository
import com.example.minimart.data.repository.ProductRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private val BASEURL = "https://dummyjson.com/"

    @Provides
    @Singleton
    fun provideProductApi() : ProductApi {
        val json = Json {ignoreUnknownKeys = true}
        return Retrofit.Builder()
            .baseUrl(BASEURL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ProductApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProductRepository(impl : ProductRepositoryImpl) : ProductRepository
}