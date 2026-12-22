package com.example.minimart.ui.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.network.HttpException
import com.example.minimart.data.model.Product
import com.example.minimart.data.repository.ProductRepository
import com.example.minimart.ui.screens.common.UiState
import com.example.minimart.ui.screens.common.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.SerializationException
import okio.IOException
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    private val retryCount = MutableStateFlow(0)

    private val searchQuery = snapshotFlow {
        query.trim()
    }.debounce { if (it.isEmpty()) 0L else 400L }
        .distinctUntilChanged()

    fun onQueryChange(query: String) {
        this.query = query
    }


    val uiState: StateFlow<UiState<List<Product>>> = combine(searchQuery,retryCount){ query, _ -> query }
        .flatMapLatest { query ->
            flow{
                if (!isRefreshing) emit(UiState.Loading)
                emit(UiState.Loading)
                emit(loadProducts(query))
                isRefreshing = false
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, UiState.Loading)

    fun retry() {
        retryCount.value++
    }

    fun refresh() {
            isRefreshing = true
            retryCount.value++

    }

    private suspend fun loadProducts(query : String) : UiState<List<Product>> = try{
        val products =  if (query.isEmpty())repository.getProducts()
        else repository.searchProducts(query)
        if (products.isEmpty()) UiState.Empty else UiState.Success(products)
        } catch (e : CancellationException) {
            throw e
        } catch (e : Exception) {
        UiState.Error(e.toUserMessage())
    }

}



