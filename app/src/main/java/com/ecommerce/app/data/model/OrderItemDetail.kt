package com.ecommerce.app.data.model

data class OrderItemDetail(
    val id: Long,
    val product: Product,
    val quantity: Int,
    val priceAtPurchase: Double
)