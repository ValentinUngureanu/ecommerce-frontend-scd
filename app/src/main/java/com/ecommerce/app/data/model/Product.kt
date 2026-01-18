package com.ecommerce.app.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: Long? = null,
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val category: String,
    val location: String,
    @SerializedName("imageUrl") // Forțează numele exact ca în Java
    val imageUrl: String,
    @SerializedName("user")
    val user: User? = null
)