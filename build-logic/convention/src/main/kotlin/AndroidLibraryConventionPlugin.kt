import com.android.build.gradle.LibraryExtension
import com.example.template.buildlogic.configureKotlinAndroid
import com.example.template.buildlogic.configureStaticAnalysis
import com.example.template.buildlogic.configureUnitTests
import com.example.template.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply("org.jetbrains.kotlin.android")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                // Only modules with unit tests get a JaCoCo report task.
                buildTypes.getByName("debug").enableUnitTestCoverage = file("src/test").exists()
            }

            configureStaticAnalysis()
            configureUnitTests()

            dependencies {
                "implementation"(libs.findLibrary("timber").get())
                "testImplementation"(libs.findBundle("unit-test").get())
            }
        }
    }
}
