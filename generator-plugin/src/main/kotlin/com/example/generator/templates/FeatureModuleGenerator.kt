package com.example.generator.templates

import com.example.generator.ArchitecturePreset
import com.example.generator.PresentationPattern
import com.example.generator.StateHolderType

fun generateHomeNav(packageName: String, isApiImplSplit: Boolean = false) = """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import $packageName.feature.home.${if (isApiImplSplit) "api." else ""}HomeRoute
${if (!isApiImplSplit) "import kotlinx.serialization.Serializable\n\n@Serializable\ndata object HomeRoute\n" else ""}
fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    this.navigate(HomeRoute, navOptions)
}

fun NavGraphBuilder.homeScreen(
    onNavigateToAuth: () -> Unit
) {
    composable<HomeRoute> {
        HomeRouteScreen(onNavigateToAuth = onNavigateToAuth)
    }
}
"""

fun generateHomeRouteClass(packageName: String) = """
package $packageName.feature.home.api

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute
"""

fun generateHomeScreen(
    packageName: String, 
    presentationPattern: PresentationPattern = PresentationPattern.MVI,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    isApiImplSplit: Boolean = false
) = when (presentationPattern) {
    PresentationPattern.MVI -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
${when (stateHolderType) {
    StateHolderType.StateFlow -> "import androidx.lifecycle.compose.collectAsStateWithLifecycle"
    StateHolderType.LiveData -> "import androidx.compose.runtime.livedata.observeAsState"
    StateHolderType.ComposeMutableState -> ""
}}
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeRouteScreen(
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    ${when (stateHolderType) {
        StateHolderType.StateFlow -> "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = HomeUiState.Loading)"
        StateHolderType.ComposeMutableState -> "val uiState = viewModel.uiState"
    }}
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNavigateToAuth = onNavigateToAuth,
        modifier = modifier
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (uiState) {
            is HomeUiState.Loading -> CircularProgressIndicator()
            is HomeUiState.Success -> {
                Text(text = uiState.message, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "MVI Counter: ${'$'}{uiState.count}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onEvent(HomeEvent.IncrementCounter) }) { Text("Increment Counter") }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { onEvent(HomeEvent.ResetCounter) }) { Text("Reset Counter") }
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onNavigateToAuth) { Text("Go to Auth Feature") }
            }
            is HomeUiState.Error -> Text(text = "Error: ${'$'}{uiState.message}", color = MaterialTheme.colorScheme.error)
        }
    }
}
"""
    PresentationPattern.MVVM -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
${when (stateHolderType) {
    StateHolderType.StateFlow -> "import androidx.lifecycle.compose.collectAsStateWithLifecycle"
    StateHolderType.LiveData -> "import androidx.compose.runtime.livedata.observeAsState"
    StateHolderType.ComposeMutableState -> ""
}}

@Composable
fun HomeRouteScreen(
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    ${when (stateHolderType) {
        StateHolderType.StateFlow -> "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = HomeUiState.Loading)"
        StateHolderType.ComposeMutableState -> "val uiState = viewModel.uiState"
    }}

    HomeScreen(
        uiState = uiState,
        onIncrementClick = viewModel::onIncrementClick,
        onResetClick = viewModel::onResetClick,
        onNavigateToAuth = onNavigateToAuth,
        modifier = modifier
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onIncrementClick: () -> Unit,
    onResetClick: () -> Unit,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (uiState) {
            is HomeUiState.Loading -> CircularProgressIndicator()
            is HomeUiState.Success -> {
                Text(text = uiState.message, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "MVVM Counter: ${'$'}{uiState.count}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onIncrementClick) { Text("Increment Counter") }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onResetClick) { Text("Reset Counter") }
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onNavigateToAuth) { Text("Go to Auth Feature") }
            }
            is HomeUiState.Error -> Text(text = "Error: ${'$'}{uiState.message}", color = MaterialTheme.colorScheme.error)
        }
    }
}
"""
    PresentationPattern.ComposePresenter -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeRouteScreen(
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    presenter: HomePresenter = hiltViewModel()
) {
    val state = presenter.present()

    HomeScreen(
        state = state,
        onNavigateToAuth = onNavigateToAuth,
        modifier = modifier
    )
}

@Composable
internal fun HomeScreen(
    state: HomeState,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = state.message, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Presenter Counter: ${'$'}{state.count}", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = state.onIncrement) { Text("Increment Counter") }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = state.onReset) { Text("Reset Counter") }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onNavigateToAuth) { Text("Go to Auth Feature") }
    }
}
"""
}

fun generateHomeViewModel(
    packageName: String, 
    architecturePreset: ArchitecturePreset = ArchitecturePreset.CleanArchitecture,
    presentationPattern: PresentationPattern = PresentationPattern.MVI,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    isApiImplSplit: Boolean = false
) = when (presentationPattern) {
    PresentationPattern.MVI -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """import $packageName.core.data.CounterRepository""" else """import $packageName.core.domain.GetCounterUseCase
import $packageName.core.domain.IncrementCounterUseCase
import $packageName.core.domain.ResetCounterUseCase"""}
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
${when (stateHolderType) {
    StateHolderType.StateFlow -> """import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update"""
    StateHolderType.LiveData -> """import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData"""
    StateHolderType.ComposeMutableState -> """import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue"""
}}
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val count: Int = 0, val message: String = "Welcome to Clean Architecture MVI!") : HomeUiState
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
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """    private val counterRepository: CounterRepository""" else """    private val getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase"""}
) : ViewModel() {

${when (stateHolderType) {
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<HomeUiState>(HomeUiState.Loading)
    val uiState: LiveData<HomeUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<HomeUiState>(HomeUiState.Loading)
        private set"""
}}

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
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.getCounter()" else "getCounterUseCase()"}.collect { count ->
                ${when (stateHolderType) {
                    StateHolderType.StateFlow -> "_uiState.update { HomeUiState.Success(count = count) }"
                    StateHolderType.LiveData -> "_uiState.value = HomeUiState.Success(count = count)"
                    StateHolderType.ComposeMutableState -> "uiState = HomeUiState.Success(count = count)"
                }}
            }
        }
    }

    private fun incrementCounter() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.increment()" else "incrementCounterUseCase()"}
            _effect.send(HomeEffect.ShowToast("Counter incremented!"))
        }
    }

    private fun resetCounter() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.reset()" else "resetCounterUseCase()"}
            _effect.send(HomeEffect.ShowToast("Counter reset!"))
        }
    }
}
"""
    PresentationPattern.MVVM -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """import $packageName.core.data.CounterRepository""" else """import $packageName.core.domain.GetCounterUseCase
import $packageName.core.domain.IncrementCounterUseCase
import $packageName.core.domain.ResetCounterUseCase"""}
import dagger.hilt.android.lifecycle.HiltViewModel
${when (stateHolderType) {
    StateHolderType.StateFlow -> """import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update"""
    StateHolderType.LiveData -> """import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData"""
    StateHolderType.ComposeMutableState -> """import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue"""
}}
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val count: Int = 0, val message: String = "Welcome to Clean Architecture MVVM!") : HomeUiState
    data class Error(val message: String) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """    private val counterRepository: CounterRepository""" else """    private val getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase"""}
) : ViewModel() {

${when (stateHolderType) {
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<HomeUiState>(HomeUiState.Loading)
    val uiState: LiveData<HomeUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<HomeUiState>(HomeUiState.Loading)
        private set"""
}}

    init {
        observeCounter()
    }

    fun onIncrementClick() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.increment()" else "incrementCounterUseCase()"}
        }
    }

    fun onResetClick() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.reset()" else "resetCounterUseCase()"}
        }
    }

    private fun observeCounter() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.getCounter()" else "getCounterUseCase()"}.collect { count ->
                ${when (stateHolderType) {
                    StateHolderType.StateFlow -> "_uiState.update { HomeUiState.Success(count = count) }"
                    StateHolderType.LiveData -> "_uiState.value = HomeUiState.Success(count = count)"
                    StateHolderType.ComposeMutableState -> "uiState = HomeUiState.Success(count = count)"
                }}
            }
        }
    }
}
"""
    PresentationPattern.ComposePresenter -> """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """import $packageName.core.data.CounterRepository""" else """import $packageName.core.domain.GetCounterUseCase
import $packageName.core.domain.IncrementCounterUseCase
import $packageName.core.domain.ResetCounterUseCase"""}
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val count: Int,
    val message: String,
    val onIncrement: () -> Unit,
    val onReset: () -> Unit
)

@HiltViewModel
class HomePresenter @Inject constructor(
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """    private val counterRepository: CounterRepository""" else """    private val getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase"""}
) : ViewModel() {

    @Composable
    fun present(): HomeState {
        var count by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.getCounter()" else "getCounterUseCase()"}.collect {
                count = it
            }
        }

        return HomeState(
            count = count,
            message = "Welcome to Compose Presenter (Circuit-style)!",
            onIncrement = {
                viewModelScope.launch {
                    ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.increment()" else "incrementCounterUseCase()"}
                }
            },
            onReset = {
                viewModelScope.launch {
                    ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.reset()" else "resetCounterUseCase()"}
                }
            }
        )
    }
}
"""
}

fun generateAuthNav(packageName: String, isApiImplSplit: Boolean = false) = """
package $packageName.feature.auth${if (isApiImplSplit) ".impl" else ""}

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import $packageName.feature.auth.${if (isApiImplSplit) "api." else ""}AuthRoute
${if (!isApiImplSplit) "import kotlinx.serialization.Serializable\n\n@Serializable\ndata object AuthRoute\n" else ""}
fun NavController.navigateToAuth(navOptions: NavOptions? = null) {
    this.navigate(AuthRoute, navOptions)
}

fun NavGraphBuilder.authScreen(
    onNavigateBack: () -> Unit
) {
    composable<AuthRoute> {
        AuthRouteScreen(onNavigateBack = onNavigateBack)
    }
}
"""

fun generateAuthRouteClass(packageName: String) = """
package $packageName.feature.auth.api

import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute
"""

fun generateAuthScreen(
    packageName: String, 
    presentationPattern: PresentationPattern = PresentationPattern.MVI,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    isApiImplSplit: Boolean = false
) = """
package $packageName.feature.auth${if (isApiImplSplit) ".impl" else ""}

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
${when (stateHolderType) {
    StateHolderType.StateFlow -> "import androidx.lifecycle.compose.collectAsStateWithLifecycle"
    StateHolderType.LiveData -> "import androidx.compose.runtime.livedata.observeAsState"
    StateHolderType.ComposeMutableState -> ""
}}
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AuthRouteScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    ${when (stateHolderType) {
        StateHolderType.StateFlow -> "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = AuthUiState.Idle)"
        StateHolderType.ComposeMutableState -> "val uiState = viewModel.uiState"
    }}
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is AuthEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AuthScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@Composable
internal fun AuthScreen(
    uiState: AuthUiState,
    onEvent: (AuthEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var emailInput by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Authentication Feature", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        when (uiState) {
            is AuthUiState.Idle -> {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onEvent(AuthEvent.LoginClicked(emailInput)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign In")
                }
            }
            is AuthUiState.Loading -> CircularProgressIndicator()
            is AuthUiState.Success -> {
                Text(text = "Welcome, ${'$'}{uiState.userEmail}!", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { onEvent(AuthEvent.LogoutClicked) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign Out")
                }
            }
            is AuthUiState.Error -> {
                Text(text = "Auth Error: ${'$'}{uiState.message}", color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onEvent(AuthEvent.RetryClicked) }) {
                    Text("Try Again")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        OutlinedButton(onClick = onNavigateBack) {
            Text("Back to Home")
        }
    }
}
"""

fun generateAuthViewModel(
    packageName: String, 
    architecturePreset: ArchitecturePreset = ArchitecturePreset.CleanArchitecture,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    isApiImplSplit: Boolean = false
) = """
package $packageName.feature.auth${if (isApiImplSplit) ".impl" else ""}

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import $packageName.core.common.Result
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "import $packageName.core.data.AuthRepository" else "import $packageName.core.domain.LoginUseCase"}
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
${when (stateHolderType) {
    StateHolderType.StateFlow -> """import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update"""
    StateHolderType.LiveData -> """import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData"""
    StateHolderType.ComposeMutableState -> """import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue"""
}}
import kotlinx.coroutines.flow.receiveAsFlow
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
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "    private val authRepository: AuthRepository" else "    private val loginUseCase: LoginUseCase"}
) : ViewModel() {

${when (stateHolderType) {
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<AuthUiState>(AuthUiState.Idle)
    val uiState: LiveData<AuthUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<AuthUiState>(AuthUiState.Idle)
        private set"""
}}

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
            ${when (stateHolderType) {
                StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Loading }"
                StateHolderType.LiveData -> "_uiState.value = AuthUiState.Loading"
                StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Loading"
            }}
            val res = ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "authRepository.login(email)" else "loginUseCase(email)"}
            when (res) {
                is Result.Success -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Success(userEmail = res.data.email) }"
                        StateHolderType.LiveData -> "_uiState.value = AuthUiState.Success(userEmail = res.data.email)"
                        StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Success(userEmail = res.data.email)"
                    }}
                    _effect.send(AuthEffect.ShowToast("Signed in successfully!"))
                }
                is Result.Error -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\") }"
                        StateHolderType.LiveData -> "_uiState.value = AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\")"
                        StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\")"
                    }}
                    _effect.send(AuthEffect.ShowToast("Auth error: ${'$'}{res.exception.message}"))
                }
                Result.Loading -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Loading }"
                        StateHolderType.LiveData -> "_uiState.value = AuthUiState.Loading"
                        StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Loading"
                    }}
                }
            }
        }
    }

    private fun logout() {
        ${when (stateHolderType) {
            StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Idle }"
            StateHolderType.LiveData -> "_uiState.value = AuthUiState.Idle"
            StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Idle"
        }}
    }

    private fun retry() {
        ${when (stateHolderType) {
            StateHolderType.StateFlow -> "_uiState.update { AuthUiState.Idle }"
            StateHolderType.LiveData -> "_uiState.value = AuthUiState.Idle"
            StateHolderType.ComposeMutableState -> "uiState = AuthUiState.Idle"
        }}
    }
}
"""
