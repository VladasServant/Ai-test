package com.example.generator.templates

import com.example.generator.ArchitecturePreset
import com.example.generator.MviStyle
import com.example.generator.PresentationPattern
import com.example.generator.SideEffectStrategy
import com.example.generator.StateHolderType
import com.example.generator.UiStateStyle

fun generateHomeNav(packageName: String, isApiImplSplit: Boolean = false) = """
package $packageName.feature.home${if (isApiImplSplit) ".impl" else ""}

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import $packageName.feature.home.${if (isApiImplSplit) "api." else ""}HomeRoute
${if (!isApiImplSplit) "import kotlinx.serialization.Serializable\n\n@Serializable\ndata object HomeRoute : NavKey\n" else ""}
fun EntryProviderScope<NavKey>.homeScreen(
    onNavigateToAuth: () -> Unit
) {
    entry<HomeRoute> {
        HomeRouteScreen(onNavigateToAuth = onNavigateToAuth)
    }
}
"""

fun generateHomeRouteClass(packageName: String) = """
package $packageName.feature.home.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey
"""

fun generateHomeScreen(
    packageName: String, 
    presentationPattern: PresentationPattern = PresentationPattern.MVI,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    uiStateStyle: UiStateStyle = UiStateStyle.SealedHierarchy,
    sideEffectStrategy: SideEffectStrategy = SideEffectStrategy.ChannelFlow,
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
${if (sideEffectStrategy != SideEffectStrategy.StateEmbedded) "import kotlinx.coroutines.flow.collectLatest" else ""}

@Composable
fun HomeRouteScreen(
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    ${when (stateHolderType) {
        StateHolderType.StateFlow -> "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})"
        StateHolderType.ComposeMutableState -> "val uiState = viewModel.uiState"
    }}
    val context = LocalContext.current

    ${if (sideEffectStrategy != SideEffectStrategy.StateEmbedded) """
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }""" else ""}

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
        ${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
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
        """ else """
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            Text(text = uiState.message, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "MVI SingleState Counter: ${'$'}{uiState.count}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { onEvent(HomeEvent.IncrementCounter) }) { Text("Increment Counter") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { onEvent(HomeEvent.ResetCounter) }) { Text("Reset Counter") }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onNavigateToAuth) { Text("Go to Auth Feature") }
        }
        """}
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
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})"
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
        ${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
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
        """ else """
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            Text(text = uiState.message, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "MVVM SingleState Counter: ${'$'}{uiState.count}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onIncrementClick) { Text("Increment Counter") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onResetClick) { Text("Reset Counter") }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onNavigateToAuth) { Text("Go to Auth Feature") }
        }
        """}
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
    uiStateStyle: UiStateStyle = UiStateStyle.SealedHierarchy,
    sideEffectStrategy: SideEffectStrategy = SideEffectStrategy.ChannelFlow,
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
${when (sideEffectStrategy) {
    SideEffectStrategy.ChannelFlow -> """import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow"""
    SideEffectStrategy.SharedFlow -> """import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow"""
    SideEffectStrategy.StateEmbedded -> ""
}}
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

${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val count: Int = 0, val message: String = "Welcome to Clean Architecture MVI!") : HomeUiState
    data class Error(val message: String) : HomeUiState
}
""" else """
import androidx.compose.runtime.Immutable

@Immutable
data class HomeUiState(
    val isLoading: Boolean = false,
    val count: Int = 0,
    val message: String = "Welcome to Clean Architecture SingleState MVI!",
    val error: String? = null
)
"""}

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
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
    val uiState: LiveData<HomeUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
        private set"""
}}

${when (sideEffectStrategy) {
    SideEffectStrategy.ChannelFlow -> """    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()"""
    SideEffectStrategy.SharedFlow -> """    private val _effect = MutableSharedFlow<HomeEffect>()
    val effect: SharedFlow<HomeEffect> = _effect.asSharedFlow()"""
    SideEffectStrategy.StateEmbedded -> ""
}}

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
                    StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"} }"
                    StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"}"
                    StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"}"
                }}
            }
        }
    }

    private fun incrementCounter() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.increment()" else "incrementCounterUseCase()"}
            ${if (sideEffectStrategy == SideEffectStrategy.ChannelFlow) "_effect.send(HomeEffect.ShowToast(\"Counter incremented!\"))" else if (sideEffectStrategy == SideEffectStrategy.SharedFlow) "_effect.emit(HomeEffect.ShowToast(\"Counter incremented!\"))" else ""}
        }
    }

    private fun resetCounter() {
        viewModelScope.launch {
            ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "counterRepository.reset()" else "resetCounterUseCase()"}
            ${if (sideEffectStrategy == SideEffectStrategy.ChannelFlow) "_effect.send(HomeEffect.ShowToast(\"Counter reset!\"))" else if (sideEffectStrategy == SideEffectStrategy.SharedFlow) "_effect.emit(HomeEffect.ShowToast(\"Counter reset!\"))" else ""}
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

${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val count: Int = 0, val message: String = "Welcome to Clean Architecture MVVM!") : HomeUiState
    data class Error(val message: String) : HomeUiState
}
""" else """
import androidx.compose.runtime.Immutable

@Immutable
data class HomeUiState(
    val isLoading: Boolean = false,
    val count: Int = 0,
    val message: String = "Welcome to Clean Architecture SingleState MVVM!",
    val error: String? = null
)
"""}

@HiltViewModel
class HomeViewModel @Inject constructor(
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) """    private val counterRepository: CounterRepository""" else """    private val getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase"""}
) : ViewModel() {

${when (stateHolderType) {
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
    val uiState: LiveData<HomeUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<HomeUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Loading" else "HomeUiState(isLoading = true)"})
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
                    StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"} }"
                    StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"}"
                    StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "HomeUiState.Success(count = count)" else "HomeUiState(count = count, isLoading = false)"}"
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

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import $packageName.feature.auth.${if (isApiImplSplit) "api." else ""}AuthRoute
${if (!isApiImplSplit) "import kotlinx.serialization.Serializable\n\n@Serializable\ndata object AuthRoute : NavKey\n" else ""}
fun EntryProviderScope<NavKey>.authScreen(
    onNavigateBack: () -> Unit
) {
    entry<AuthRoute> {
        AuthRouteScreen(onNavigateBack = onNavigateBack)
    }
}
"""

fun generateAuthRouteClass(packageName: String) = """
package $packageName.feature.auth.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute : NavKey
"""

fun generateAuthScreen(
    packageName: String, 
    presentationPattern: PresentationPattern = PresentationPattern.MVI,
    stateHolderType: StateHolderType = StateHolderType.StateFlow,
    uiStateStyle: UiStateStyle = UiStateStyle.SealedHierarchy,
    sideEffectStrategy: SideEffectStrategy = SideEffectStrategy.ChannelFlow,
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
${if (sideEffectStrategy != SideEffectStrategy.StateEmbedded) "import kotlinx.coroutines.flow.collectLatest" else ""}

@Composable
fun AuthRouteScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    ${when (stateHolderType) {
        StateHolderType.StateFlow -> "val uiState by viewModel.uiState.collectAsStateWithLifecycle()"
        StateHolderType.LiveData -> "val uiState by viewModel.uiState.observeAsState(initial = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"})"
        StateHolderType.ComposeMutableState -> "val uiState = viewModel.uiState"
    }}
    val context = LocalContext.current

    ${if (sideEffectStrategy != SideEffectStrategy.StateEmbedded) """
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is AuthEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }""" else ""}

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

        ${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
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
        """ else """
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.userEmail != null) {
            Text(text = "Welcome, ${'$'}{uiState.userEmail}!", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { onEvent(AuthEvent.LogoutClicked) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign Out")
            }
        } else {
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
        """}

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
    uiStateStyle: UiStateStyle = UiStateStyle.SealedHierarchy,
    sideEffectStrategy: SideEffectStrategy = SideEffectStrategy.ChannelFlow,
    isApiImplSplit: Boolean = false
) = """
package $packageName.feature.auth${if (isApiImplSplit) ".impl" else ""}

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import $packageName.core.common.Result
${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "import $packageName.core.data.AuthRepository" else "import $packageName.core.domain.LoginUseCase"}
import dagger.hilt.android.lifecycle.HiltViewModel
${when (sideEffectStrategy) {
    SideEffectStrategy.ChannelFlow -> """import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow"""
    SideEffectStrategy.SharedFlow -> """import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow"""
    SideEffectStrategy.StateEmbedded -> ""
}}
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

${if (uiStateStyle == UiStateStyle.SealedHierarchy) """
sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val userEmail: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}
""" else """
import androidx.compose.runtime.Immutable

@Immutable
data class AuthUiState(
    val isLoading: Boolean = false,
    val userEmail: String? = null,
    val error: String? = null
)
"""}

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
    StateHolderType.StateFlow -> """    private val _uiState = MutableStateFlow<AuthUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"})
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()"""
    StateHolderType.LiveData -> """    private val _uiState = MutableLiveData<AuthUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"})
    val uiState: LiveData<AuthUiState> = _uiState"""
    StateHolderType.ComposeMutableState -> """    var uiState by mutableStateOf<AuthUiState>(${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"})
        private set"""
}}

${when (sideEffectStrategy) {
    SideEffectStrategy.ChannelFlow -> """    private val _effect = Channel<AuthEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()"""
    SideEffectStrategy.SharedFlow -> """    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect: SharedFlow<AuthEffect> = _effect.asSharedFlow()"""
    SideEffectStrategy.StateEmbedded -> ""
}}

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
                StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"} }"
                StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"}"
                StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"}"
            }}
            val res = ${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "authRepository.login(email)" else "loginUseCase(email)"}
            when (res) {
                is Result.Success -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Success(userEmail = res.data.email)" else "AuthUiState(userEmail = res.data.email)"} }"
                        StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Success(userEmail = res.data.email)" else "AuthUiState(userEmail = res.data.email)"}"
                        StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Success(userEmail = res.data.email)" else "AuthUiState(userEmail = res.data.email)"}"
                    }}
                    ${if (sideEffectStrategy == SideEffectStrategy.ChannelFlow) "_effect.send(AuthEffect.ShowToast(\"Signed in successfully!\"))" else if (sideEffectStrategy == SideEffectStrategy.SharedFlow) "_effect.emit(AuthEffect.ShowToast(\"Signed in successfully!\"))" else ""}
                }
                is Result.Error -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\")" else "AuthUiState(error = res.exception.message ?: \"Authentication failed\")"} }"
                        StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\")" else "AuthUiState(error = res.exception.message ?: \"Authentication failed\")"}"
                        StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Error(message = res.exception.message ?: \"Authentication failed\")" else "AuthUiState(error = res.exception.message ?: \"Authentication failed\")"}"
                    }}
                    ${if (sideEffectStrategy == SideEffectStrategy.ChannelFlow) "_effect.send(AuthEffect.ShowToast(\"Auth error: ${'$'}{res.exception.message}\"))" else if (sideEffectStrategy == SideEffectStrategy.SharedFlow) "_effect.emit(AuthEffect.ShowToast(\"Auth error: ${'$'}{res.exception.message}\"))" else ""}
                }
                Result.Loading -> {
                    ${when (stateHolderType) {
                        StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"} }"
                        StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"}"
                        StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Loading" else "AuthUiState(isLoading = true)"}"
                    }}
                }
            }
        }
    }

    private fun logout() {
        ${when (stateHolderType) {
            StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"} }"
            StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"}"
            StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"}"
        }}
    }

    private fun retry() {
        ${when (stateHolderType) {
            StateHolderType.StateFlow -> "_uiState.update { ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"} }"
            StateHolderType.LiveData -> "_uiState.value = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"}"
            StateHolderType.ComposeMutableState -> "uiState = ${if (uiStateStyle == UiStateStyle.SealedHierarchy) "AuthUiState.Idle" else "AuthUiState()"}"
        }}
    }
}
"""
