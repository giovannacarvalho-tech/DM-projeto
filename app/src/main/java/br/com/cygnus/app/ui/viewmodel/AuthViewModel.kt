package br.com.cygnus.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.cygnus.app.data.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val user: FirebaseUser? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val isLoggedIn: Boolean
        get() = user != null
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(user = repository.currentUser)
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()


    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            updateError("Preencha todos os campos.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = repository.register(name, email, password)

            result.onSuccess { user ->
                _uiState.value = AuthUiState(
                    user = user,
                    successMessage = "Cadastro realizado com sucesso!"
                )
            }.onFailure { exception ->
                updateError(exception.message ?: "Erro ao realizar cadastro.")
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            updateError("Preencha todos os campos.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = repository.login(email, password)

            result.onSuccess { user ->
                _uiState.value = AuthUiState(
                    user = user,
                    successMessage = "Login realizado com sucesso!"
                )
            }.onFailure { exception ->
                updateError(exception.message ?: "Erro ao realizar login.")
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    private fun updateError(message: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = message,
            successMessage = null
        )
    }
}
