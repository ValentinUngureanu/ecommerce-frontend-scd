package com.ecommerce.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.repository.ProductRepository
import com.ecommerce.app.ui.state.ProductUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    private var allProductsList: List<Product> = emptyList()
    var uiState: ProductUiState by mutableStateOf(ProductUiState.Loading)
        private set
    private val _cartItems = MutableStateFlow<List<Product>>(emptyList())
    val cartItems: StateFlow<List<Product>> = _cartItems.asStateFlow()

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
    fun handleProductSave(product: Product) {
        viewModelScope.launch {
            try {
                if (product.id == null || product.id == 0L) {
                    repository.addProduct(product)
                } else {
                    repository.updateProduct(product.id, product)
                }
                loadProducts()
            } catch (e: Exception) {
            }
        }
    }

    fun removeProduct(id: Long) {
        viewModelScope.launch {
            try {
                val success = repository.deleteProduct(id)
                if (success) {
                    loadProducts()
                }
            } catch (e: Exception) {
                // Gestionare eroare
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


    fun addToCart(product: Product) {
        val currentList = _cartItems.value.toMutableList()
        currentList.add(product)
        _cartItems.value = currentList

        println("Produs adăugat: ${product.name}. Total produse în coș: ${currentList.size}")
    }

    fun removeFromCart(product: Product) {
        val currentList = _cartItems.value.toMutableList()
        currentList.remove(product)
        _cartItems.value = currentList
    }


}