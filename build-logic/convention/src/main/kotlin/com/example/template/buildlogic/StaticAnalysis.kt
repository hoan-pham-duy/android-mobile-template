package com.example.template.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

/**
 * Applies Detekt (static analysis) and Spotless/ktlint (formatting) to a module.
 *
 * - `./gradlew detekt`        – run static analysis
 * - `./gradlew spotlessCheck` – verify formatting
 * - `./gradlew spotlessApply` – auto-format
 */
internal fun Project.configureStaticAnalysis() {
    pluginManager.apply("io.gitlab.arturbosch.detekt")
    pluginManager.apply("com.diffplug.spotless")

    val detektConfig = rootProject.layout.projectDirectory.file("config/detekt/detekt.yml")
    val editorConfig = rootProject.layout.projectDirectory.file(".editorconfig").asFile

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        parallel = true
        config.setFrom(detektConfig)
        source.setFrom(
            "src/main/kotlin",
            "src/main/java",
            "src/test/kotlin",
            "src/test/java",
            "src/androidTest/kotlin",
            "src/androidTest/java",
        )
    }

    tasks.withType<Detekt>().configureEach {
        jvmTarget = "17"
        reports {
            html.required.set(true)
            xml.required.set(true)
            sarif.required.set(true)
            txt.required.set(false)
            md.required.set(false)
        }
    }

    // Detekt embeds the Kotlin compiler; keep it on the version it was built with.
    val detektKotlin = libs.versionOf("detektKotlin")
    configurations.matching { it.name == "detekt" }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") {
                useVersion(detektKotlin)
            }
        }
    }

    val ktlintVersion = libs.versionOf("ktlint")
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            targetExclude("**/build/**")
            ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
        }
        kotlinGradle {
            target("*.gradle.kts")
            ktlint(ktlintVersion).setEditorConfigPath(editorConfig)
        }
        format("xml") {
            target("src/**/*.xml")
            targetExclude("**/build/**")
            trimTrailingWhitespace()
            endWithNewline()
        }
    }
}
