package com.example.template.core.data.di

import com.example.template.core.data.repository.Clock
import com.example.template.core.data.repository.DefaultUserPreferencesRepository
import com.example.template.core.data.repository.OfflineFirstPostsRepository
import com.example.template.core.data.repository.PostsRepository
import com.example.template.core.data.repository.SystemClock
import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.data.util.ConnectivityManagerNetworkMonitor
import com.example.template.core.data.util.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Public so instrumented tests can replace it with @TestInstallIn.
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    internal abstract fun bindsPostsRepository(impl: OfflineFirstPostsRepository): PostsRepository

    @Binds
    internal abstract fun bindsUserPreferencesRepository(
        impl: DefaultUserPreferencesRepository,
    ): UserPreferencesRepository

    @Binds
    internal abstract fun bindsNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor

    @Binds
    internal abstract fun bindsClock(impl: SystemClock): Clock
}
