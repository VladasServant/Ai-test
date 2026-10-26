import com.android.build.api.dsl.ApplicationExtension
import com.android.build.gradle.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.findByType

class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            
            val appExtension = extensions.findByType(ApplicationExtension::class)
            appExtension?.apply {
                buildFeatures {
                    compose = true
                }
            }
            
            val libExtension = extensions.findByType(LibraryExtension::class)
            libExtension?.apply {
                buildFeatures {
                    compose = true
                }
            }

            dependencies {
                val bom = libsCatalog.findLibrary("androidx-compose-bom").get()
                add("implementation", platform(bom))
                add("androidTestImplementation", platform(bom))
                
                add("implementation", libsCatalog.findLibrary("androidx-ui").get())
                add("implementation", libsCatalog.findLibrary("androidx-ui-graphics").get())
                add("implementation", libsCatalog.findLibrary("androidx-ui-tooling-preview").get())
                add("implementation", libsCatalog.findLibrary("androidx-material3").get())
                
                add("debugImplementation", libsCatalog.findLibrary("androidx-ui-tooling").get())
                add("debugImplementation", libsCatalog.findLibrary("androidx-ui-test-manifest").get())
            }
        }
    }
}
