package com.example.minimart.ui.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minimart.data.model.Product
import com.example.minimart.data.repository.PAGE_SIZE
import com.example.minimart.data.repository.ProductRepository
import com.example.minimart.ui.screens.common.UiState
import com.example.minimart.ui.screens.common.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var isLoadingMore by mutableStateOf(false)
        private set

    private val loadMoreRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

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

    fun loadMore() {
        loadMoreRequests.tryEmit(Unit)
    }

    val uiState: StateFlow<UiState<List<Product>>> =
        combine(searchQuery, retryCount) { query, _ -> query }
            .flatMapLatest { query ->
                flow {
                    isLoadingMore = false
                    if (!isRefreshing) emit(UiState.Loading)

                    val firstPage = loadProducts(query)
                    emit(firstPage)
                    isRefreshing = false

                    if (query.isNotEmpty() || firstPage !is UiState.Success) return@flow

                    var products = firstPage.data
                    var endReached = products.size < PAGE_SIZE

                    while (!endReached) {
                        loadMoreRequests.first()
                        isLoadingMore = true
                        try {
                            val page = repository.getProducts(skip = products.size)
                            products = products + page
                            endReached = page.size < PAGE_SIZE
                            emit(UiState.Success(products))
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            UiState.Error(e.toUserMessage())
                            return@flow
                        }
                        isLoadingMore = false
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, UiState.Loading)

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



