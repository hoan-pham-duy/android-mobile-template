package com.example.template.di

import com.example.template.BuildConfig
import com.example.template.core.common.AppConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providesAppConfig(): AppConfig = AppConfig(
        applicationId = BuildConfig.APPLICATION_ID,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        buildType = BuildConfig.BUILD_TYPE,
        flavor = BuildConfig.FLAVOR,
        baseUrl = BuildConfig.BASE_URL,
        isDebug = BuildConfig.DEBUG,
        firebaseEnabled = BuildConfig.FIREBASE_ENABLED,
    )
}
