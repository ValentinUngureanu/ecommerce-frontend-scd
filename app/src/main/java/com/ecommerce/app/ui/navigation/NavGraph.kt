package com.ecommerce.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ecommerce.app.ui.screens.*
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.ProductViewModel
import com.ecommerce.app.viewmodel.AuthViewModel


@Composable
fun NavGraph(
    navController: NavHostController,
    productViewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    sessionManager: SessionManager
) {
    val startRoute = if (sessionManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {

        composable(route = Screen.Login.route) {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        composable(route = Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }


        composable(route = Screen.Home.route) {
            HomeScreen(
                viewModel = productViewModel,
                onProductClick = { product ->
                    navController.navigate(Screen.Details.createRoute(product.id ?: 0))
                },
                onCartClick = {
                    navController.navigate(Screen.Cart.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = Screen.Details.route,
            arguments = listOf(
                navArgument(Screen.Details.ARG_PRODUCT_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong(Screen.Details.ARG_PRODUCT_ID)
            val product = (productViewModel.uiState as? ProductUiState.Success)
                ?.products?.find { it.id == productId }

            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    onBackClick = { navController.popBackStack() },
                    onAddToCart = { /* Logica de coș */ }
                )
            }
        }

        composable(route = Screen.Cart.route) {
            CartScreen(
                cartItems = emptyList(),
                onBackClick = { navController.popBackStack() },
                onRemoveItem = { /* Logica */ },
                onCheckoutClick = { /* Logica */ }
            )
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                sessionManager = sessionManager,
                authViewModel = authViewModel
            )
        }
    }
}