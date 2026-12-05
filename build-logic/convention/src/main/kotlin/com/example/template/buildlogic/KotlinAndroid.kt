package com.example.template.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

private val JAVA_VERSION = JavaVersion.VERSION_17
private val JVM_TARGET = JvmTarget.JVM_17

/** Shared Android configuration for application and library modules. */
internal fun Project.configureKotlinAndroid(commonExtension: CommonExtension<*, *, *, *, *, *>) {
    commonExtension.apply {
        compileSdk = libs.versionOf("compileSdk").toInt()

        defaultConfig {
            minSdk = libs.versionOf("minSdk").toInt()
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions {
            sourceCompatibility = JAVA_VERSION
            targetCompatibility = JAVA_VERSION
        }

        testOptions {
            unitTests {
                isIncludeAndroidResources = true
            }
            animationsDisabled = true
        }

        packaging {
            resources {
                excludes += setOf(
                    "/META-INF/{AL2.0,LGPL2.1}",
                    "/META-INF/LICENSE.md",
                    "/META-INF/LICENSE-notice.md",
                )
            }
        }

        lint {
            abortOnError = true
            warningsAsErrors = false
            xmlReport = true
            htmlReport = true
            sarifReport = true
            // Version-freshness checks are handled by Dependabot, not lint.
            disable += setOf(
                "GradleDependency",
                "NewerVersionAvailable",
                "AndroidGradlePluginVersion",
                "ObsoleteLintCustomCheck",
                "OldTargetApi",
            )
        }
    }

    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions { applyTemplateDefaults(this@configureKotlinAndroid) }
    }
}

/** Shared configuration for pure Kotlin/JVM modules. */
internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions { applyTemplateDefaults(this@configureKotlinJvm) }
    }
}

private fun KotlinJvmCompilerOptions.applyTemplateDefaults(project: Project) {
    jvmTarget.set(JVM_TARGET)
    // Opt in to treating warnings as errors with -PwarningsAsErrors=true.
    allWarningsAsErrors.set(
        project.providers.gradleProperty("warningsAsErrors").map(String::toBoolean).orElse(false),
    )
}
