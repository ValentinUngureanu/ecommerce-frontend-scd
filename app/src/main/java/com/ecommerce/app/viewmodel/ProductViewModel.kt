package com.ecommerce.app.viewmodel

import android.util.Log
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
    private val _myProducts = MutableStateFlow<List<Product>>(emptyList())
    val myProducts: StateFlow<List<Product>> = _myProducts.asStateFlow()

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
    fun handleProductSave(product: Product, userId: Long) {
        viewModelScope.launch {
            try {
                if (product.id == null || product.id == 0L) {
                    repository.addProduct(product)
                } else {
                    repository.updateProduct(product.id, userId, product)
                }
                loadProducts()
            } catch (e: Exception) {
                Log.e("ProductViewModel", "Eroare la handleProductSave: ${e.message}")
            }
        }
    }

    fun removeProduct(productId: Long, userId: Long, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteProduct(productId, userId)
                .onSuccess {
                    _myProducts.value = _myProducts.value.filter { it.id != productId }

                    allProductsList = allProductsList.filter { it.id != productId }

                    uiState = ProductUiState.Success(allProductsList)
                }
                .onFailure { error ->
                    onError(error.message ?: "Eroare la ștergere")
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
    fun saveProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = repository.addProduct(product)
                if (result.isSuccess) {
                    loadProducts() // Reîncarcă lista pt Home
                    onSuccess()
                } else {
                    onError(result.exceptionOrNull()?.message ?: "Eroare la adăugare")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Eroare necunoscută")
            }
        }
    }
    fun updateProduct(productId: Long, userId: Long, product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.updateProduct(productId, userId, product)
                .onSuccess {
                    loadProducts() // Refresh lista principală
                    loadMyProducts(userId) // Refresh lista utilizatorului
                    onSuccess()
                }
                .onFailure { error ->
                    onError(error.message ?: "Eroare la actualizare")
                }
        }
    }

    fun loadMyProducts(userId: Long) {
        viewModelScope.launch {
            repository.getProductsByUser(userId)
                .onSuccess { _myProducts.value = it }
                .onFailure { /* Gestionare eroare */ }
        }
    }

}


