package com.example.mastersfinalwork.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
}

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.LoginClicked -> login(event.email)
            AuthEvent.LogoutClicked -> logout()
        }
    }

    private fun login(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            // Simulating auth call
            _uiState.value = AuthUiState.Success(userEmail = if (email.isBlank()) "user@example.com" else email)
        }
    }

    private fun logout() {
        _uiState.value = AuthUiState.Idle
    }
}
