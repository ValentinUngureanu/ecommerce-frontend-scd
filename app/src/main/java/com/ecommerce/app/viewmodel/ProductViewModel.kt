package com.ecommerce.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.repository.ProductRepository
import com.ecommerce.app.ui.state.ProductUiState
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    private var allProductsList: List<Product> = emptyList()
    var uiState: ProductUiState by mutableStateOf(ProductUiState.Loading)
        private set

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            uiState = ProductUiState.Loading
            repository.getAllProducts()
                .onSuccess { list ->
                    allProductsList = list
                    uiState = ProductUiState.Success(list)
                }
                .onFailure { error ->
                    uiState = ProductUiState.Error(error.message ?: "Eroare necunoscută")
                }


        }
    }

    fun searchProducts(query: String) {
        val currentState = uiState
        if (allProductsList.isNotEmpty()) {
            if (query.isEmpty()) {
                uiState = ProductUiState.Success(allProductsList)
            } else {
                val filteredList = allProductsList.filter { product ->
                    product.name.contains(query, ignoreCase = true)
                }
                uiState = ProductUiState.Success(filteredList)
            }
        }
    }


}