import com.example.template.buildlogic.configureKotlinJvm
import com.example.template.buildlogic.configureStaticAnalysis
import com.example.template.buildlogic.configureUnitTests
import com.example.template.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")
            configureKotlinJvm()
            configureStaticAnalysis()
            configureUnitTests()
            dependencies {
                "testImplementation"(libs.findBundle("unit-test").get())
            }
        }
    }
}
