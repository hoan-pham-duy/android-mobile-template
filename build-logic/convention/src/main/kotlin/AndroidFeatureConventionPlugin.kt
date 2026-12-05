import com.android.build.gradle.LibraryExtension
import com.example.template.buildlogic.library
import com.example.template.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * A feature module = Android library + Compose + Hilt + the core modules every
 * screen needs. Features must not depend on each other; the app module wires them.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("template.android.library")
            pluginManager.apply("template.android.library.compose")
            pluginManager.apply("template.android.hilt")
            pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

            extensions.configure<LibraryExtension> {
                defaultConfig {
                    testInstrumentationRunner = "com.example.template.core.testing.HiltTestRunner"
                }
            }

            dependencies {
                "implementation"(project(":core:common"))
                "implementation"(project(":core:data"))
                "implementation"(project(":core:designsystem"))
                "implementation"(project(":core:model"))
                "implementation"(project(":core:monitoring"))

                "implementation"(libs.library("androidx-hilt-navigation-compose"))
                "implementation"(libs.library("androidx-lifecycle-runtime-compose"))
                "implementation"(libs.library("androidx-lifecycle-viewmodel-compose"))
                "implementation"(libs.library("androidx-navigation-compose"))
                "implementation"(libs.library("kotlinx-serialization-json"))

                "testImplementation"(project(":core:testing"))
                "testImplementation"(libs.library("robolectric"))
                "testImplementation"(libs.library("androidx-compose-ui-test-junit4"))
                "testImplementation"(libs.library("androidx-test-core"))

                "androidTestImplementation"(project(":core:testing"))
                "androidTestImplementation"(libs.library("androidx-compose-ui-test-junit4"))
            }
        }
    }
}
