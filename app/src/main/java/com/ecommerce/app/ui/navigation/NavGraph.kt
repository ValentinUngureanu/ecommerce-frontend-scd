package com.ecommerce.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ecommerce.app.ui.screens.AddProductScreen
import com.ecommerce.app.ui.screens.CartScreen
import com.ecommerce.app.ui.screens.EditProductScreen
import com.ecommerce.app.ui.screens.HomeScreen
import com.ecommerce.app.ui.screens.LoginScreen
import com.ecommerce.app.ui.screens.MyProductsScreen
import com.ecommerce.app.ui.screens.OrderHistoryScreen
import com.ecommerce.app.ui.screens.ProductDetailScreen
import com.ecommerce.app.ui.screens.ProfileScreen
import com.ecommerce.app.ui.screens.RegisterScreen
import com.ecommerce.app.ui.screens.SettingsScreen
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel
import com.ecommerce.app.viewmodel.CartViewModel
import com.ecommerce.app.viewmodel.ProductViewModel


@Composable
fun NavGraph(
    navController: NavHostController,
    productViewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    sessionManager: SessionManager
) {
    // Decidem de unde pornește aplicația
    val startRoute = if (sessionManager.isLoggedIn()) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {
        // --- AUTENTIFICARE ---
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
                authViewModel = authViewModel,
                cartViewModel = cartViewModel,
                sessionManager = sessionManager,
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

        // --- DETALII PRODUS ---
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
                    onAddToCart = {
                        cartViewModel.addToCart(product)
                    }
                )
            }
        }

        // --- COȘ DE CUMPĂRĂTURI ---
        composable(route = Screen.Cart.route) {
            CartScreen(
                cartItems = cartViewModel.cartItems,
                onBackClick = { navController.popBackStack() },
                onIncreaseQuantity = { item ->
                    cartViewModel.updateQuantity(
                        item.id,
                        item.quantity + 1
                    )
                },
                onDecreaseQuantity = { item ->
                    if (item.quantity > 1) cartViewModel.updateQuantity(item.id, item.quantity - 1)
                },
                onRemoveItem = { item -> cartViewModel.removeFromCart(item) },
                onCheckoutClick = {
                    // Aici chemăm funcția de checkout pe care am pregătit-o în ViewModel
                    cartViewModel.checkout(
                        onSuccess = { orderNumber ->
                            // Putem afișa un log sau naviga la un ecran de succes
                            println("Succes! Comanda nr: $orderNumber")
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        onError = { message ->
                            // Aici poți afișa un Snackbar sau un Toast cu eroarea
                            println("Eroare: $message")
                        }
                    )
                }
            )
        }

        // --- PROFIL ȘI SETĂRI ---
        composable(route = Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                sessionManager = sessionManager,
                authViewModel = authViewModel
            )
        }

        composable("settings") {
            SettingsScreen(
                navController = navController,
                authViewModel = authViewModel,
                sessionManager = sessionManager
            )
        }
        composable(route = "order_history") {
            OrderHistoryScreen(
                navController = navController,
                viewModel = cartViewModel // Trimitem doar cartViewModel (care conține deja sessionManager)
            )
        }

        // --- MANAGEMENT PRODUSE (VÂNZĂTOR) ---
        composable(Screen.MyProducts.route) {
            MyProductsScreen(navController, productViewModel, sessionManager)
        }

        composable(Screen.AddProduct.route) {
            AddProductScreen(
                navController = navController,
                productViewModel = productViewModel,
                sessionManager = sessionManager
            )
        }

        composable(
            route = "edit_product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val product =
                productViewModel.myProducts.collectAsState().value.find { it.id == productId }

            if (product != null) {
                EditProductScreen(
                    navController = navController,
                    productViewModel = productViewModel,
                    sessionManager = sessionManager,
                    product = product
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
    }
}