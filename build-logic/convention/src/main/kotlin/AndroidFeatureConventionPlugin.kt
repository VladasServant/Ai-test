import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply {
                apply("mastersfinalwork.android.library")
                apply("mastersfinalwork.android.hilt")
                apply("mastersfinalwork.android.compose")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            dependencies {
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:domain"))
                add("implementation", project(":core:common"))
                
                add("api", libsCatalog.findLibrary("androidx-navigation3-runtime").get())
                add("api", libsCatalog.findLibrary("androidx-navigation3-ui").get())
                add("implementation", libsCatalog.findLibrary("androidx-lifecycle-viewmodel-navigation3").get())
                add("implementation", libsCatalog.findLibrary("hilt-navigation-compose").get())
                add("implementation", libsCatalog.findLibrary("androidx-lifecycle-runtime-ktx").get())
                add("implementation", libsCatalog.findLibrary("androidx-compose-runtime-livedata").get())
                add("implementation", libsCatalog.findLibrary("androidx-lifecycle-livedata-ktx").get())
                add("implementation", libsCatalog.findLibrary("kotlinx-serialization-json").get())
            }
        }
    }
}
