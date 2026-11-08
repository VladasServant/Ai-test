package com.example.generator

import com.android.tools.idea.wizard.template.Template
import com.android.tools.idea.wizard.template.WizardTemplateProvider

class CleanArchitectureTemplateProvider : WizardTemplateProvider() {
    override fun getTemplates(): List<Template> = listOf(
        cleanArchitectureTemplate,
        cleanArchitectureFeatureTemplate
    )
}
