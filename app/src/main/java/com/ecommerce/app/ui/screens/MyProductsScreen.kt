package com.ecommerce.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ecommerce.app.ui.components.ProductCard
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProductsScreen(
    navController: NavController,
    productViewModel: ProductViewModel,
    sessionManager: SessionManager
) {
    val userId = sessionManager.getUserId()
    val products by productViewModel.myProducts.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var productToDeleteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        if (userId != -1L) {
            productViewModel.loadMyProducts(userId)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmă ștergerea", fontWeight = FontWeight.Bold) },
            text = { Text("Ești sigur că vrei să ștergi acest anunț? Această acțiune nu poate fi anulată.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        productToDeleteId?.let { id ->
                            productViewModel.removeProduct(id, userId) { error ->
                                // Logica eroare
                            }
                        }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Șterge", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Anulează")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // HEADER (Neschimbat, stil Profile)
            Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.8f)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                            ),
                            shape = RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp)
                        )
                )

                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.padding(top = 20.dp, start = 16.dp).size(40.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Icon(Icons.Default.Inventory, null, tint = Color.White, modifier = Modifier.padding(16.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Anunțurile Mele", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            if (products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nu ai publicat niciun anunț.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(products) { product ->
                        Box {
                            ProductCard(
                                product = product,
                                onClick = { /* Detalii */ },
                                onAddToCart = { }
                            )

                            Row(
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // --- BUTON EDITARE MODIFICAT ---
                                Surface(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable {
                                            // Navigăm către ruta cu ID
                                            navController.navigate("edit_product/${product.id}")
                                        },
                                    color = Color.White.copy(alpha = 0.9f),
                                    shape = CircleShape,
                                    shadowElevation = 4.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editează",
                                        tint = Color.DarkGray,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }

                                Surface(
                                    modifier = Modifier.size(32.dp).clickable {
                                        productToDeleteId = product.id
                                        showDeleteDialog = true
                                    },
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                                    shape = CircleShape,
                                    shadowElevation = 4.dp
                                ) {
                                    Icon(Icons.Default.Delete, "Șterge", tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}