package com.example.template

import android.app.Application
import android.os.StrictMode
import com.example.template.core.common.AppConfig
import com.example.template.core.common.ApplicationScope
import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.monitoring.CrashReporter
import com.example.template.core.monitoring.TelemetryController
import com.example.template.core.monitoring.logging.CrashReportingTree
import com.example.template.core.monitoring.logging.TemplateDebugTree
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltAndroidApp
class TemplateApplication : Application() {

    @Inject lateinit var appConfig: AppConfig

    @Inject lateinit var crashReporter: CrashReporter

    @Inject lateinit var telemetryController: TelemetryController

    @Inject lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    @field:ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        initLogging()
        if (appConfig.isDebug) enableStrictMode()
        initMonitoring()
        Timber.i(
            "Started %s %s (%d) flavor=%s firebase=%s",
            appConfig.applicationId,
            appConfig.versionName,
            appConfig.versionCode,
            appConfig.flavor,
            appConfig.firebaseEnabled,
        )
    }

    private fun initLogging() {
        if (appConfig.isDebug) {
            Timber.plant(TemplateDebugTree())
        } else {
            Timber.plant(CrashReportingTree(crashReporter))
        }
    }

    private fun initMonitoring() {
        crashReporter.setCustomKey("flavor", appConfig.flavor)
        crashReporter.setCustomKey("build_type", appConfig.buildType)

        // Apply (and keep applying) the user's telemetry consent.
        applicationScope.launch {
            userPreferencesRepository.userPreferences
                .map { it.telemetryEnabled }
                .distinctUntilChanged()
                .collect { enabled ->
                    telemetryController.setEnabled(enabled)
                    Timber.i("Telemetry collection enabled=%s", enabled)
                }
        }
    }

    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectAll()
                .penaltyLog()
                .build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedRegistrationObjects()
                .detectActivityLeaks()
                .penaltyLog()
                .build(),
        )
    }
}
