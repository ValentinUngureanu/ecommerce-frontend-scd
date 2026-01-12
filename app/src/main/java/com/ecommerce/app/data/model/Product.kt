package com.ecommerce.app.data.model

data class Product(
    val id: Long? = null,
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val category: String,
    val location: String,
    val imageUrl: String,
    val user: User? = null
)