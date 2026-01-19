package com.ecommerce.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ecommerce.app.R
import com.ecommerce.app.ui.components.InfoField
import com.ecommerce.app.util.SessionManager
import com.ecommerce.app.viewmodel.AuthViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    sessionManager: SessionManager
) {
    val context = LocalContext.current
    val user = authViewModel.currentUser
    val userId = sessionManager.getUserId()

    // Controlul modului de editare
    var isEditing by remember { mutableStateOf(false) }

    // State-uri pentru date (inițializate din ViewModel sau SessionManager)
    var username by remember { mutableStateOf(user?.username ?: sessionManager.getUsername()) }
    var email by remember { mutableStateOf(user?.email ?: sessionManager.getEmail()) }
    var profileUrl by remember {
        mutableStateOf(
            user?.profilePictureUrl ?: sessionManager.getProfilePictureUrl() ?: ""
        )
    }
    var phone by remember { mutableStateOf(user?.phone ?: sessionManager.getPhone()) }
    var location by remember { mutableStateOf(user?.location ?: sessionManager.getLocation()) }

    // State-uri pentru parole
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // Launcher pentru alegerea pozei din galerie
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val contentResolver = context.contentResolver
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(uri, takeFlags)

                profileUrl = uri.toString()
                authViewModel.updateProfilePicture(userId, uri.toString())
            } catch (e: Exception) {
                Log.e("SettingsScreen", "Eroare permisiune foto: ${e.message}")
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // --- HEADER SECTION ---
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)) {
                // Background colorat (Curbat)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )

                // Buton Înapoi
                IconButton(
                    onClick = {
                        if (isEditing) isEditing = false else navController.popBackStack()
                    },
                    modifier = Modifier.padding(top = 40.dp, start = 16.dp)
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White)
                }

                // POZA DE PROFIL (overlapping header)
                Box(modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(120.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isEditing) Modifier.clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                } else Modifier
                            ),
                        shape = CircleShape,
                        border = BorderStroke(4.dp, Color.White),
                        shadowElevation = 8.dp
                    ) {
                        AsyncImage(
                            model = profileUrl.ifEmpty { R.drawable.ic_launcher_background },
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Iconița de Editare Foto
                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // --- FORMULAR DATE ---
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoField(
                    label = "Username", value = username, isEditing = isEditing,
                    onValueChange = { username = it }, icon = Icons.Default.Person
                )
                InfoField(
                    label = "Email", value = email, isEditing = isEditing,
                    onValueChange = { email = it }, icon = Icons.Default.Email
                )
                InfoField(
                    label = "Telefon", value = phone, isEditing = isEditing,
                    onValueChange = { phone = it }, icon = Icons.Default.Phone
                )
                InfoField(
                    label = "Locație", value = location, isEditing = isEditing,
                    onValueChange = { location = it }, icon = Icons.Default.LocationOn
                )

                // Secțiune Parolă (doar în mod editare)
                if (isEditing) {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        "Securitate cont",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = oldPassword, onValueChange = { oldPassword = it },
                        label = { Text("Parolă Actuală") }, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newPassword, onValueChange = { newPassword = it },
                        label = { Text("Parolă Nouă") }, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = confirmPassword, onValueChange = { confirmPassword = it },
                        label = { Text("Confirmă Parola") }, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        isError = newPassword != confirmPassword && confirmPassword.isNotEmpty()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BUTON SALVARE / EDITARE
                Button(
                    onClick = {
                        if (isEditing) {
                            val updatedUser = user?.copy(
                                username = username,
                                email = email,
                                profilePictureUrl = profileUrl,
                                phone = phone,
                                location = location,
                                password = if (newPassword.isNotEmpty()) newPassword else user.password
                            )

                            if (updatedUser != null && userId != -1L) {
                                authViewModel.updateAccount(userId, updatedUser) {
                                    isEditing = false
                                    oldPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                }
                            }
                        } else {
                            isEditing = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !authViewModel.isLoading && (if (isEditing) (newPassword == confirmPassword) else true),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEditing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (authViewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(if (isEditing) Icons.Default.Check else Icons.Default.Edit, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEditing) "Salvează Modificările" else "Editează Profilul")
                    }
                }
            }
        }
    }
}