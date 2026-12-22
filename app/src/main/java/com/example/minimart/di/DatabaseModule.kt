package com.example.minimart.di

import android.content.Context
import androidx.room.Room
import com.example.minimart.data.local.FavoriteDao
import com.example.minimart.data.local.FavoriteDatabase
import com.example.minimart.data.repository.FavoritesRepository
import com.example.minimart.data.repository.FavoritesRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FavoriteDatabase =
        Room.databaseBuilder(context, FavoriteDatabase::class.java, "minimart.db").build()

    @Provides
    fun provideFavoriteDao(database: FavoriteDatabase): FavoriteDao = database.favoriteDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class FavoritesModule {
    @Binds
    abstract fun bindFavorites(impl: FavoritesRepositoryImpl): FavoritesRepository
}