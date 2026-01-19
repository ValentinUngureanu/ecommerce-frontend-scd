package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.ui.components.ProductCard
import com.ecommerce.app.ui.components.TopBar
import com.ecommerce.app.ui.state.ProductUiState
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel
import com.ecommerce.app.viewmodel.CartViewModel
import com.ecommerce.app.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ProductViewModel,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    sessionManager: SessionManager,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showNotificationsDialog by remember { mutableStateOf(false) }

    val currentUser = authViewModel.currentUser
    val profileUrl = currentUser?.profilePictureUrl ?: sessionManager.getProfilePictureUrl()
    val state = viewModel.uiState

    // Liste pentru filtre
    val categories = listOf("Electronice", "Fashion", "Casă", "Sport", "Auto")
    val locations = listOf("București", "Cluj", "Timișoara", "Iași", "Brașov")

    LaunchedEffect(Unit) {
        val savedId = sessionManager.getUserId()
        if (savedId != -1L && authViewModel.currentUser == null) {
            authViewModel.loadUserProfile(savedId)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp
            ) {
                Column {
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                    // 1. Bara de sus (Căutare & Profil)
                    TopBar(
                        profileImageUrl = profileUrl,
                        notificationCount = cartViewModel.notifications.size,
                        onSearch = { query -> viewModel.searchProducts(query) },
                        onProfileClick = onProfileClick,
                        onNotificationsClick = { showNotificationsDialog = true },
                        onCartClick = onCartClick
                    )

                    // 2. Secțiunea de Filtrare rapidă (Chips)
                    Column(modifier = Modifier.padding(bottom = 8.dp)) {
                        // Rând Categorii
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                SuggestionChip(
                                    onClick = { viewModel.loadProducts() }, // Reset
                                    label = { Text("Toate") }
                                )
                            }
                            items(categories) { cat ->
                                FilterChip(
                                    selected = false,
                                    onClick = { viewModel.filterByCategory(cat) },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        // Rând Locații
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            items(locations) { loc ->
                                AssistChip(
                                    onClick = { viewModel.filterByLocation(loc) },
                                    label = { Text(loc) },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (state) {
                is ProductUiState.Success -> {
                    if (state.products.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Nu am găsit produse.", color = Color.Gray)
                            TextButton(onClick = { viewModel.loadProducts() }) {
                                Text("Resetează filtrele")
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.products) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product) },
                                    onAddToCart = {
                                        cartViewModel.addToCart(product)
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(
                                                message = "${product.name} adăugat în coș!",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                )
                            }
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
        }
    }

    // --- DIALOG PENTRU LISTA DE NOTIFICĂRI ---
    if (showNotificationsDialog) {
        Dialog(onDismissRequest = { showNotificationsDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notificări", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { cartViewModel.clearNotifications() }) {
                            Text("Șterge tot", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    if (cartViewModel.notifications.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Nu ai notificări noi", color = Color.Gray)
                        }
                    } else {
                        LazyColumn {
                            items(cartViewModel.notifications) { notification ->
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(notification.message, style = MaterialTheme.typography.bodyMedium)
                                    Text(notification.time, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    HorizontalDivider(modifier = Modifier.padding(top = 12.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}