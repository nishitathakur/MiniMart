package com.example.minimart.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minimart.data.model.Product
import com.example.minimart.data.repository.FavoritesRepository
import com.example.minimart.ui.screens.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: FavoritesRepository
) : ViewModel() {

    val uiState: StateFlow<UiState<List<Product>>> =
        repository.favorites
            .map<List<Product>, UiState<List<Product>>> { products ->
                if (products.isEmpty()) {
                    UiState.Empty
                } else {
                    UiState.Success(products)
                }
            }
            .catch {
                emit(UiState.Error("Couldn't load your favourites."))
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                UiState.Loading
            )

    val favoriteIds: StateFlow<Set<Int>> =
        repository.favorites
            .map { products ->
                products.map { it.id }.toSet()
            }
            .catch {
                emit(emptySet())
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptySet()
            )

    fun toggle(product: Product) {
        viewModelScope.launch { repository.toggle(product) }
    }
}