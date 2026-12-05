package com.example.template.core.monitoring.di

import android.content.Context
import com.example.template.core.common.AppConfig
import com.example.template.core.monitoring.AnalyticsTracker
import com.example.template.core.monitoring.CrashReporter
import com.example.template.core.monitoring.PerformanceMonitor
import com.example.template.core.monitoring.firebase.FirebaseAnalyticsTracker
import com.example.template.core.monitoring.firebase.FirebaseCrashReporter
import com.example.template.core.monitoring.firebase.FirebasePerformanceMonitor
import com.example.template.core.monitoring.local.LogcatAnalyticsTracker
import com.example.template.core.monitoring.local.NoOpCrashReporter
import com.example.template.core.monitoring.local.TracingPerformanceMonitor
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Chooses Firebase-backed implementations when the app was built with a
 * `google-services.json`, otherwise local implementations. This keeps local builds,
 * forks and CI working without any Firebase project.
 */
@Module
@InstallIn(SingletonComponent::class)
object MonitoringModule {

    @Provides
    @Singleton
    fun providesCrashReporter(config: AppConfig): CrashReporter =
        if (config.firebaseEnabled) FirebaseCrashReporter() else NoOpCrashReporter()

    @Provides
    @Singleton
    fun providesAnalyticsTracker(@ApplicationContext context: Context, config: AppConfig): AnalyticsTracker =
        if (config.firebaseEnabled) {
            FirebaseAnalyticsTracker(FirebaseAnalytics.getInstance(context))
        } else {
            LogcatAnalyticsTracker()
        }

    @Provides
    @Singleton
    fun providesPerformanceMonitor(config: AppConfig): PerformanceMonitor =
        if (config.firebaseEnabled) FirebasePerformanceMonitor() else TracingPerformanceMonitor()
}
