package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.ui.components.ProductCard
import com.ecommerce.app.ui.components.TopBar
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel
import com.ecommerce.app.viewmodel.CartViewModel
import com.ecommerce.app.viewmodel.ProductViewModel




@Composable
fun HomeScreen(
    viewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel, // Adăugat pentru gestionarea coșului
    sessionManager: SessionManager,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val currentUser = authViewModel.currentUser
    val profileUrl = currentUser?.profilePictureUrl ?: sessionManager.getProfilePictureUrl()
    val state = viewModel.uiState

    // Încărcăm profilul dacă este necesar
    LaunchedEffect(Unit) {
        val savedId = sessionManager.getUserId()
        if (savedId != -1L && authViewModel.currentUser == null) {
            authViewModel.loadUserProfile(savedId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- GRID PRODUSE ---
        when (state) {
            is ProductUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        top = 110.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.products) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product) },
                            onAddToCart = {
                                // ACȚIUNE: Adăugăm produsul în lista din CartViewModel
                                cartViewModel.addToCart(product)
                            }
                        )
                    }
                }
            }

            is ProductUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is ProductUiState.Error -> {
                Text(
                    text = "Eroare la încărcarea produselor",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // --- TOP BAR (Fixat sus) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            tonalElevation = 8.dp
        ) {
            Column {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                TopBar(
                    profileImageUrl = profileUrl,
                    // Opțional: Dacă TopBar suportă cartBadgeCount, pasăm mărimea listei
                    // cartBadgeCount = cartViewModel.cartItems.size,
                    onSearch = { query -> viewModel.searchProducts(query) },
                    onProfileClick = onProfileClick,
                    onNotificationsClick = { /* Implementare ulterioară */ },
                    onCartClick = onCartClick
                )
            }
        }
    }
}