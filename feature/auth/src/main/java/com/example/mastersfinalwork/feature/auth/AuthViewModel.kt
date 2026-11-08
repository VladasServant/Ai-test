package com.example.mastersfinalwork.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastersfinalwork.core.common.Result
import com.example.mastersfinalwork.core.domain.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val userEmail: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

sealed interface AuthEvent {
    data class LoginClicked(val email: String) : AuthEvent
    data object LogoutClicked : AuthEvent
    data object RetryClicked : AuthEvent
}

sealed interface AuthEffect {
    data class ShowToast(val message: String) : AuthEffect
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AuthEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.LoginClicked -> login(event.email)
            AuthEvent.LogoutClicked -> logout()
            AuthEvent.RetryClicked -> retry()
        }
    }

    private fun login(email: String) {
        viewModelScope.launch {
            _uiState.update { AuthUiState.Loading }
            when (val result = loginUseCase(email)) {
                is Result.Success -> {
                    _uiState.update { AuthUiState.Success(userEmail = result.data.email) }
                    _effect.send(AuthEffect.ShowToast("Signed in successfully!"))
                }
                is Result.Error -> {
                    _uiState.update { AuthUiState.Error(message = result.exception.message ?: "Authentication failed") }
                    _effect.send(AuthEffect.ShowToast("Auth error: ${result.exception.message}"))
                }
                Result.Loading -> {
                    _uiState.update { AuthUiState.Loading }
                }
            }
        }
    }

    private fun logout() {
        _uiState.update { AuthUiState.Idle }
    }

    private fun retry() {
        _uiState.update { AuthUiState.Idle }
    }
}
