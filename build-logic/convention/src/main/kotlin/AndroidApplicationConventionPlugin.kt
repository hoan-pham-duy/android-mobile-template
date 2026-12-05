import com.android.build.api.dsl.ApplicationExtension
import com.example.template.buildlogic.configureKotlinAndroid
import com.example.template.buildlogic.configureStaticAnalysis
import com.example.template.buildlogic.configureUnitTests
import com.example.template.buildlogic.libs
import com.example.template.buildlogic.versionOf
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("org.jetbrains.kotlin.android")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                defaultConfig.targetSdk = libs.versionOf("targetSdk").toInt()
                buildFeatures.buildConfig = true
                buildTypes.getByName("debug").enableUnitTestCoverage = true
                // Lint the whole dependency graph from the app module.
                lint.checkDependencies = true
            }

            configureStaticAnalysis()
            configureUnitTests()
        }
    }
}
