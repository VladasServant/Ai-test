package com.example.generator

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.CheckBoxWidget
import com.android.tools.idea.wizard.template.EnumWidget
import com.android.tools.idea.wizard.template.FormFactor
import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.PackageNameWidget
import com.android.tools.idea.wizard.template.TemplateData
import com.android.tools.idea.wizard.template.TextFieldWidget
import com.android.tools.idea.wizard.template.WizardUiContext
import com.android.tools.idea.wizard.template.booleanParameter
import com.android.tools.idea.wizard.template.enumParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template

enum class ArchitecturePreset {
    CleanArchitecture,
    GoogleModernArchitecture,
    FeatureApiImplMultiModule
}

enum class PresentationPattern {
    MVI,
    MVVM,
    ComposePresenter
}

enum class StateHolderType {
    StateFlow,
    LiveData,
    ComposeMutableState
}

enum class UiStateStyle {
    SealedHierarchy,
    SingleDataClass
}

enum class MviStyle {
    Compact,
    StrictReducer
}

enum class SideEffectStrategy {
    ChannelFlow,
    SharedFlow,
    StateEmbedded
}

enum class StorageType {
    InMemory,
    PreferencesDataStore
}

enum class NetworkLibrary {
    Retrofit,
    Ktor
}

val cleanArchitectureTemplate
    get() = template {
        name = "Clean Architecture App Generator"
        description = "Generates a complete multi-module Android project based on Clean Architecture, MVI/MVVM/Presenter, customizable state holders, and storage engines."
        minApi = 24
        category = Category.Application
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.NewProject, WizardUiContext.NewProjectExtraDetail)

        val appName = stringParameter {
            name = "Application Name"
            default = "My Clean App"
            help = "The name of your application."
            constraints = listOf(com.android.tools.idea.wizard.template.Constraint.NONEMPTY)
        }

        val packageName = stringParameter {
            name = "Package name"
            visible = { !isNewModule }
            default = "com.example.mycleanapp"
            constraints = listOf(com.android.tools.idea.wizard.template.Constraint.PACKAGE)
            suggest = { packageName }
        }

        val architecturePreset = enumParameter<ArchitecturePreset> {
            name = "Architecture Preset"
            default = ArchitecturePreset.CleanArchitecture
            help = "Choose Clean Architecture (:core:domain + UseCases), Pragmatic Google Architecture (direct ViewModel -> Repository), or API/Impl Multi-Module."
        }

        val presentationPattern = enumParameter<PresentationPattern> {
            name = "Presentation Pattern"
            default = PresentationPattern.MVI
            help = "Choose presentation pattern: MVI (single State/Event), MVVM (StateFlow + action callbacks), or Compose Presenter (Circuit-style)."
        }

        val showAdvancedSettings = booleanParameter {
            name = "▼ Show Advanced Architecture & UI Options"
            default = false
            help = "Check to expand advanced options: UI State Holders, State Modeling, Reducers, Side-Effects, and Storage Engine."
        }

        val stateHolderType = enumParameter<StateHolderType> {
            name = "UI State Holder (for MVI / MVVM)"
            visible = { showAdvancedSettings.value && presentationPattern.value != PresentationPattern.ComposePresenter }
            default = StateHolderType.StateFlow
            help = "Choose state holder implementation: StateFlow (Flow API), LiveData (Jetpack LiveData + observeAsState), or Compose MutableState (mutableStateOf)."
        }

        val uiStateStyle = enumParameter<UiStateStyle> {
            name = "UI State Modeling Style"
            visible = { showAdvancedSettings.value }
            default = UiStateStyle.SealedHierarchy
            help = "Choose state modeling style: SealedHierarchy (Loading/Success/Error states) or SingleDataClass (@Immutable data class with flags)."
        }

        val mviStyle = enumParameter<MviStyle> {
            name = "MVI Reducer Style"
            visible = { showAdvancedSettings.value && presentationPattern.value == PresentationPattern.MVI }
            default = MviStyle.Compact
            help = "Choose MVI style: Compact (ViewModel internal events) or StrictReducer (pure (State, Action) -> State Reducer class + Contract)."
        }

        val sideEffectStrategy = enumParameter<SideEffectStrategy> {
            name = "Side-Effect Event Strategy"
            visible = { showAdvancedSettings.value && presentationPattern.value != PresentationPattern.ComposePresenter }
            default = SideEffectStrategy.ChannelFlow
            help = "Choose side-effect strategy: ChannelFlow (buffered Channel), SharedFlow (MutableSharedFlow), or StateEmbedded (embedded in UI State)."
        }

        val storageType = enumParameter<StorageType> {
            name = "Local Storage Engine"
            visible = { showAdvancedSettings.value }
            default = StorageType.InMemory
            help = "Choose local storage engine: InMemory (MutableStateFlow) or PreferencesDataStore (DataStore Preferences)."
        }

        val includeAuthFeature = booleanParameter {
            name = "Include Authentication Feature Module"
            default = true
            help = "If true, generates a complete :feature:auth module."
        }

        val networkLibrary = enumParameter<NetworkLibrary> {
            name = "Network Library"
            default = NetworkLibrary.Retrofit
            help = "Choose the networking library to include in the :core:network module."
        }

        widgets(
            TextFieldWidget(appName),
            PackageNameWidget(packageName),
            EnumWidget(architecturePreset),
            EnumWidget(presentationPattern),
            CheckBoxWidget(showAdvancedSettings),
            EnumWidget(stateHolderType),
            EnumWidget(uiStateStyle),
            EnumWidget(mviStyle),
            EnumWidget(sideEffectStrategy),
            EnumWidget(storageType),
            CheckBoxWidget(includeAuthFeature),
            EnumWidget(networkLibrary)
        )

        recipe = { data: TemplateData ->
            cleanArchitectureRecipe(
                moduleData = data as ModuleTemplateData,
                appName = appName.value,
                packageName = packageName.value,
                architecturePreset = architecturePreset.value,
                presentationPattern = presentationPattern.value,
                stateHolderType = stateHolderType.value,
                uiStateStyle = uiStateStyle.value,
                mviStyle = mviStyle.value,
                sideEffectStrategy = sideEffectStrategy.value,
                storageType = storageType.value,
                includeAuthFeature = includeAuthFeature.value,
                networkLibrary = networkLibrary.value
            )
        }
    }

val cleanArchitectureFeatureTemplate
    get() = template {
        name = "New Feature Module Generator"
        description = "Generates a new feature module (or API/Impl pair) with selected presentation pattern and state holder."
        minApi = 24
        category = Category.Other
        formFactor = FormFactor.Mobile
        screens = listOf(WizardUiContext.MenuEntry, WizardUiContext.NewModule)

        val featureName = stringParameter {
            name = "Feature Name"
            default = "Profile"
            help = "The name of the feature (e.g. Profile, Settings, Details)."
            constraints = listOf(com.android.tools.idea.wizard.template.Constraint.NONEMPTY)
        }

        val packageName = stringParameter {
            name = "Package name"
            visible = { !isNewModule }
            default = "com.example.mastersfinalwork"
            constraints = listOf(com.android.tools.idea.wizard.template.Constraint.PACKAGE)
            suggest = { packageName }
        }

        val presentationPattern = enumParameter<PresentationPattern> {
            name = "Presentation Pattern"
            default = PresentationPattern.MVI
            help = "Choose presentation pattern for this feature."
        }

        val architecturePreset = enumParameter<ArchitecturePreset> {
            name = "Architecture Style"
            default = ArchitecturePreset.CleanArchitecture
            help = "Choose architecture style for this feature module."
        }

        val showAdvancedSettings = booleanParameter {
            name = "▼ Show Advanced Architecture & UI Options"
            default = false
            help = "Check to expand advanced options for this feature."
        }

        val stateHolderType = enumParameter<StateHolderType> {
            name = "UI State Holder (for MVI / MVVM)"
            visible = { showAdvancedSettings.value && presentationPattern.value != PresentationPattern.ComposePresenter }
            default = StateHolderType.StateFlow
            help = "Choose state holder implementation for this feature."
        }

        val uiStateStyle = enumParameter<UiStateStyle> {
            name = "UI State Modeling Style"
            visible = { showAdvancedSettings.value }
            default = UiStateStyle.SealedHierarchy
        }

        val mviStyle = enumParameter<MviStyle> {
            name = "MVI Reducer Style"
            visible = { showAdvancedSettings.value && presentationPattern.value == PresentationPattern.MVI }
            default = MviStyle.Compact
        }

        val sideEffectStrategy = enumParameter<SideEffectStrategy> {
            name = "Side-Effect Event Strategy"
            visible = { showAdvancedSettings.value && presentationPattern.value != PresentationPattern.ComposePresenter }
            default = SideEffectStrategy.ChannelFlow
        }

        widgets(
            TextFieldWidget(featureName),
            PackageNameWidget(packageName),
            EnumWidget(presentationPattern),
            EnumWidget(architecturePreset),
            CheckBoxWidget(showAdvancedSettings),
            EnumWidget(stateHolderType),
            EnumWidget(uiStateStyle),
            EnumWidget(mviStyle),
            EnumWidget(sideEffectStrategy)
        )

        recipe = { data: TemplateData ->
            featureModuleRecipe(
                moduleData = data as ModuleTemplateData,
                featureName = featureName.value,
                packageName = packageName.value,
                presentationPattern = presentationPattern.value,
                stateHolderType = stateHolderType.value,
                uiStateStyle = uiStateStyle.value,
                mviStyle = mviStyle.value,
                sideEffectStrategy = sideEffectStrategy.value,
                architecturePreset = architecturePreset.value
            )
        }
    }
