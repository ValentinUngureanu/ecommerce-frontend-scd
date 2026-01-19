package com.ecommerce.app.data.model

data class OrderHistoryItem(
    val id: Long,
    val orderNumber: String,
    val totalAmount: Double,
    val createdAt: String,
    val items: List<OrderItemDetail>
)