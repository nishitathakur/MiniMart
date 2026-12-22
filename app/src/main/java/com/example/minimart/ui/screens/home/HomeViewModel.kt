package com.example.minimart.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.network.HttpException
import com.example.minimart.data.model.Product
import com.example.minimart.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import okio.IOException
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val products : List<Product>) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message : String) : HomeUiState

}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts(){
        viewModelScope.launch {

            _uiState.value = HomeUiState.Loading
            _uiState.value = try {
                val products = repository.getProducts()
                if (products.isEmpty()) HomeUiState.Empty else HomeUiState.Success(products)
            } catch (e : IOException) {
                HomeUiState.Error("No internet connection. Check your network and try again.")
            } catch (e : HttpException) {
                HomeUiState.Error("Server error : ${e.message}")
            } catch (e : SerializationException) {
                HomeUiState.Error("We couldn't read the server's response.")
            }
        }
    }



}