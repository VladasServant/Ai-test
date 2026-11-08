package com.example.mastersfinalwork.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastersfinalwork.core.domain.GetCounterUseCase
import com.example.mastersfinalwork.core.domain.IncrementCounterUseCase
import com.example.mastersfinalwork.core.domain.ResetCounterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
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

sealed interface HomeEffect {
    data class ShowToast(val message: String) : HomeEffect
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeCounter()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.IncrementCounter -> incrementCounter()
            HomeEvent.ResetCounter -> resetCounter()
        }
    }

    private fun observeCounter() {
        viewModelScope.launch {
            getCounterUseCase().collect { count ->
                _uiState.update {
                    HomeUiState.Success(count = count)
                }
            }
        }
    }

    private fun incrementCounter() {
        viewModelScope.launch {
            incrementCounterUseCase()
            _effect.send(HomeEffect.ShowToast("Counter incremented!"))
        }
    }

    private fun resetCounter() {
        viewModelScope.launch {
            resetCounterUseCase()
            _effect.send(HomeEffect.ShowToast("Counter reset!"))
        }
    }
}
