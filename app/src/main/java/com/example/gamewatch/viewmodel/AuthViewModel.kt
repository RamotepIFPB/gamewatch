
package com.example.gamewatch.viewmodel

import androidx.lifecycle.ViewModel
import com.example.gamewatch.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            isAuthenticated = repository.usuarioAtual() != null
        )
    }

    // Realizar login
    fun login(email: String, senha: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            successMessage = null
        )

        repository.login(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        successMessage = "Login realizado com sucesso!"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = task.exception?.localizedMessage
                            ?: "Não foi possível realizar o login."
                    )
                }
            }
    }

    // Criar uma nova conta
    fun cadastrar(email: String, senha: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            successMessage = null
        )

        repository.cadastrar(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        successMessage = "Conta criada com sucesso!"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = task.exception?.localizedMessage
                            ?: "Não foi possível criar a conta."
                    )
                }
            }
    }

    // Realizar logout
    fun logout() {
        repository.logout()

        _uiState.value = AuthUiState(
            isAuthenticated = false
        )
    }
}

