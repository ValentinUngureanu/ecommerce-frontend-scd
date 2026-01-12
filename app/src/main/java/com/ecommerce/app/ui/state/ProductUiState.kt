package com.ecommerce.app.ui.state

import com.ecommerce.app.data.model.Product

sealed interface ProductUiState {
    data class Success(val products: List<Product>) : ProductUiState
    data class Error(val message: String) : ProductUiState
    object Loading : ProductUiState
}