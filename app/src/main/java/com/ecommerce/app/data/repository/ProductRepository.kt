package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.Product

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
}