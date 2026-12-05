plugins {
    alias(libs.plugins.template.android.library)
}

android {
    namespace = "com.example.template.core.testing"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    api(projects.core.monitoring)

    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
    api(libs.truth)
    api(libs.turbine)
    api(libs.mockk)
    api(libs.hilt.android.testing)
    api(libs.androidx.test.core)
    api(libs.androidx.test.runner)
    api(libs.androidx.test.rules)
    api(libs.androidx.test.ext.junit)
}
