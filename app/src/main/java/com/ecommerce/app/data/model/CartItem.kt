package com.ecommerce.app.data.model

data class CartItem(
    val id: Long,
    val product: Product,
    val quantity: Int
)