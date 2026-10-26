package com.example.generator

import com.android.tools.idea.wizard.template.Category
import com.android.tools.idea.wizard.template.CheckBoxWidget
import com.android.tools.idea.wizard.template.EnumParameter
import com.android.tools.idea.wizard.template.EnumWidget
import com.android.tools.idea.wizard.template.FormFactor
import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.PackageNameWidget
import com.android.tools.idea.wizard.template.StringParameter
import com.android.tools.idea.wizard.template.TemplateData
import com.android.tools.idea.wizard.template.TextFieldWidget
import com.android.tools.idea.wizard.template.WizardUiContext
import com.android.tools.idea.wizard.template.booleanParameter
import com.android.tools.idea.wizard.template.enumParameter
import com.android.tools.idea.wizard.template.stringParameter
import com.android.tools.idea.wizard.template.template

val cleanArchitectureTemplate
    get() = template {
        name = "Clean Architecture App (MVI + Hilt)"
        description = "Generates a complete multi-module Android project based on Clean Architecture, featuring MVI, Jetpack Compose, and Dagger Hilt."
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
            CheckBoxWidget(includeAuthFeature),
            EnumWidget(networkLibrary)
        )

        recipe = { data: TemplateData ->
            cleanArchitectureRecipe(
                moduleData = data as ModuleTemplateData,
                appName = appName.value,
                packageName = packageName.value,
                includeAuthFeature = includeAuthFeature.value,
                networkLibrary = networkLibrary.value
            )
        }
    }
    
enum class NetworkLibrary {
    Retrofit, Ktor
}
