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

    // Lista locală pentru a păstra produsele originale (folosită la reset/căutare locală)
    private var allProductsList: List<Product> = emptyList()

    // Starea UI principală pentru HomeScreen
    var uiState: ProductUiState by mutableStateOf(ProductUiState.Loading)
        private set

    // Flow pentru produsele încărcate de utilizatorul logat (Vânzător)
    private val _myProducts = MutableStateFlow<List<Product>>(emptyList())
    val myProducts: StateFlow<List<Product>> = _myProducts.asStateFlow()

    init {
        loadProducts()
    }

    // --- ÎNCĂRCARE GENERALĂ ---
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

    // --- LOGICA DE FILTRARE (APELURI SERVER) ---

    fun filterByCategory(category: String) {
        viewModelScope.launch {
            uiState = ProductUiState.Loading
            try {
                val response = repository.getByCategory(category)
                if (response.isSuccessful) {
                    uiState = ProductUiState.Success(response.body() ?: emptyList())
                } else {
                    uiState = ProductUiState.Error("Nu am găsit produse în categoria $category")
                }
            } catch (e: Exception) {
                uiState = ProductUiState.Error(e.message ?: "Eroare rețea")
            }
        }
    }

    fun filterByLocation(location: String) {
        viewModelScope.launch {
            uiState = ProductUiState.Loading
            try {
                val response = repository.getByLocation(location)
                if (response.isSuccessful) {
                    uiState = ProductUiState.Success(response.body() ?: emptyList())
                } else {
                    uiState = ProductUiState.Error("Nu am găsit produse în $location")
                }
            } catch (e: Exception) {
                uiState = ProductUiState.Error(e.message ?: "Eroare rețea")
            }
        }
    }

    fun filterByPrice(min: Double, max: Double) {
        viewModelScope.launch {
            uiState = ProductUiState.Loading
            try {
                val response = repository.getByPriceRange(min, max)
                if (response.isSuccessful) {
                    uiState = ProductUiState.Success(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                uiState = ProductUiState.Error(e.message ?: "Eroare rețea")
            }
        }
    }

    fun filterAdvanced(category: String, location: String) {
        viewModelScope.launch {
            uiState = ProductUiState.Loading
            try {
                val response = repository.getAdvancedFilter(category, location)
                if (response.isSuccessful) {
                    uiState = ProductUiState.Success(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                uiState = ProductUiState.Error(e.message ?: "Eroare rețea")
            }
        }
    }

    fun resetFilters() {
        uiState = ProductUiState.Success(allProductsList)
    }

    // --- CĂUTARE LOCALĂ (În lista deja descărcată) ---
    fun searchProducts(query: String) {
        if (query.isEmpty()) {
            uiState = ProductUiState.Success(allProductsList)
        } else {
            val filteredList = allProductsList.filter { product ->
                product.name.contains(query, ignoreCase = true)
            }
            uiState = ProductUiState.Success(filteredList)
        }
    }

    // --- MANAGEMENT PRODUSE (CRUD) ---

    fun saveProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = repository.addProduct(product)
                if (result.isSuccess) {
                    loadProducts()
                    onSuccess()
                } else {
                    onError(result.exceptionOrNull()?.message ?: "Eroare la salvare")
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
                    loadProducts()
                    loadMyProducts(userId)
                    onSuccess()
                }
                .onFailure { error ->
                    onError(error.message ?: "Eroare la actualizare")
                }
        }
    }

    fun removeProduct(productId: Long, userId: Long, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.deleteProduct(productId, userId)
                .onSuccess {
                    allProductsList = allProductsList.filter { it.id != productId }
                    _myProducts.value = _myProducts.value.filter { it.id != productId }
                    uiState = ProductUiState.Success(allProductsList)
                }
                .onFailure { error ->
                    onError(error.message ?: "Eroare la ștergere")
                }
        }
    }

    fun loadMyProducts(userId: Long) {
        viewModelScope.launch {
            repository.getProductsByUser(userId)
                .onSuccess { _myProducts.value = it }
                .onFailure { Log.e("ViewModel", "Eroare la încărcarea produselor mele") }
        }
    }
}