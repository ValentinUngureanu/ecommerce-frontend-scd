package com.ecommerce.app.data.model

data class OrderResponse(
    val message: String,
    val orderNumber: String,
    val total: Double? = null
)