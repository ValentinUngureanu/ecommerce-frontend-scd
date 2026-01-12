package com.ecommerce.app.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")

    object Details : Screen("details/{productId}") {
        const val ARG_PRODUCT_ID = "productId"

        fun createRoute(productId: Long) = "details/$productId"
    }
}