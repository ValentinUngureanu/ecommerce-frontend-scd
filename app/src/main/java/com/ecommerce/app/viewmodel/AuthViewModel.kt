package com.ecommerce.app.viewmodel

import androidx.compose.runtime.currentRecomposeScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecommerce.app.data.model.User
import com.ecommerce.app.data.repository.AuthRepository
import com.ecommerce.app.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var isSuccess by mutableStateOf(false)
    var currentUser by mutableStateOf<User?>(null)
        private set

    init {
        val savedUserId = sessionManager.getUserId()
        if (savedUserId != -1L) {
            // Forțăm încărcarea imediată
            loadUserProfile(savedUserId)
        }
    }

    fun login(email: String, pass: String, onNavigateToHome: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val loginDetails = User(email = email, password = pass)
                val response = repository.login(loginDetails)

                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    currentUser = user

                    // --- MODIFICARE AICI ---
                    user.id?.let { sessionManager.saveUserId(it) }
                    // Salvăm URL-ul pozei în sesiune imediat după login
                    sessionManager.saveProfilePictureUrl(user.profilePictureUrl)

                    onNavigateToHome()
                } else {
                    errorMessage = "Email sau parolă incorectă."
                }
            } catch (e: Exception) {
                errorMessage = "Eroare de conexiune la server."
            } finally {
                isLoading = false
            }
        }
    }

    fun loadUserProfile(id: Long) {
        if (isLoading) return

        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val response = repository.getUserById(id)
                if (response.isSuccessful) {
                    val userData = response.body()
                    withContext(Dispatchers.Main) {
                        currentUser = userData

                        // Sincronizăm SessionManager cu TOATE datele noi de pe server
                        userData?.let {
                            sessionManager.saveProfilePictureUrl(it.profilePictureUrl)
                            // Salvăm și restul datelor pentru a le avea offline la următorul start
                            sessionManager.saveUsername(it.username ?: "")
                            sessionManager.saveEmail(it.email ?: "")

                            // Dacă ai creat metode în SessionManager pentru phone și location:
                             sessionManager.savePhone(it.phone ?: "")
                             sessionManager.saveLocation(it.location ?: "")
                        }

                        isLoading = false
                        errorMessage = null // Resetăm eroarea dacă a reușit
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        errorMessage = "Utilizatorul nu a fost găsit."
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    isLoading = false
                    errorMessage = "Eroare la încărcarea profilului: ${e.message}"
                }
            }
        }
    }

    fun register(user: User, onNavigateToLogin: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = repository.register(user)
                if (response.isSuccessful) {
                    isSuccess = true
                    onNavigateToLogin()
                } else {
                    errorMessage = "Eroare la înregistrare. Email-ul ar putea fi deja folosit."
                }
            } catch (e: Exception) {
                errorMessage = "Eroare de rețea."
            } finally {
                isLoading = false
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun updateProfilePicture(userId: Long, newUrl: String) {
        viewModelScope.launch(Dispatchers.IO) { // Mutăm pe IO thread
            try {
                val updateData = User(profilePictureUrl = newUrl)
                val response = repository.updateUser(userId, updateData)

                if (response.isSuccessful) {
                    val updatedUser = response.body()
                    withContext(Dispatchers.Main) {
                        currentUser = updatedUser
                        isSuccess = true
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    errorMessage = "Eroare rețea: ${e.message}"
                }
            }
        }
    }
    fun updateAccount(id: Long, user: User, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.updateUser(id, user)
                if (response.isSuccessful) {
                    val updatedUser = response.body()
                    currentUser = updatedUser

                    // SALVĂM TOTUL ÎN SESSION MANAGER
                    updatedUser?.let {
                        sessionManager.saveUsername(it.username)
                        sessionManager.saveEmail(it.email)
                        sessionManager.savePhone(it.phone)
                        sessionManager.saveLocation(it.location)
                        sessionManager.saveProfilePictureUrl(it.profilePictureUrl)
                    }

                    onSuccess()
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

}