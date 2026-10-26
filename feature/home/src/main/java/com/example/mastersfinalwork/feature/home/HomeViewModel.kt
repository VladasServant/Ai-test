package com.example.mastersfinalwork.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val count: Int = 0,
        val message: String = "Welcome to Clean Architecture MVI!"
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

sealed interface HomeEvent {
    data object IncrementCounter : HomeEvent
    data object ResetCounter : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.IncrementCounter -> incrementCounter()
            HomeEvent.ResetCounter -> resetCounter()
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Success(count = 0)
        }
    }

    private fun incrementCounter() {
        _uiState.update { currentState ->
            if (currentState is HomeUiState.Success) {
                currentState.copy(count = currentState.count + 1)
            } else currentState
        }
    }

    private fun resetCounter() {
        _uiState.update { currentState ->
            if (currentState is HomeUiState.Success) {
                currentState.copy(count = 0)
            } else currentState
        }
    }
}
