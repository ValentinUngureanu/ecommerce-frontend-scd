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
import com.ecommerce.app.viewmodel.ProductViewModel


@Composable
fun HomeScreen(
    viewModel: ProductViewModel,
    authViewModel: AuthViewModel, // Adăugat pentru reactivitatea profilului
    sessionManager: SessionManager,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    // 1. Observăm utilizatorul curent. Când authViewModel.currentUser se schimbă,
    // HomeScreen se va recompune automat.
    val currentUser = authViewModel.currentUser

    // 2. Extragem URL-ul pozei. Dacă user-ul e încărcat în memorie, îl folosim pe acela.
    // Altfel, luăm valoarea salvată în sesiune (până când loadUserProfile termină treaba).
    val profileUrl = currentUser?.profilePictureUrl ?: sessionManager.getProfilePictureUrl()

    val state = viewModel.uiState

    // 3. Forțăm încărcarea profilului la pornire dacă avem ID dar nu avem datele în ViewModel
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
        // --- CONȚINUTUL PAGINII (Grid-ul de produse) ---
        when (state) {
            is ProductUiState.Success -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        top = 110.dp, // Spațiu suficient pentru TopBar-ul de deasupra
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
                            onAddToCart = { /* Implementare ulterioară */ }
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

        // --- TOP BAR (Fixat deasupra, cu fundal transparent/tonal) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            tonalElevation = 8.dp // Am redus puțin tonalElevation pentru un aspect mai curat
        ) {
            Column {
                // Respectăm bara de status a telefonului
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                TopBar(
                    profileImageUrl = profileUrl, // URL-ul reactiv
                    onSearch = { query -> viewModel.searchProducts(query) },
                    onProfileClick = onProfileClick,
                    onNotificationsClick = { /* Implementare ulterioară */ },
                    onCartClick = onCartClick
                )
            }
        }
    }
}