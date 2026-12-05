package com.example.template.di

import com.example.template.core.data.di.DataModule
import com.example.template.core.data.repository.PostsRepository
import com.example.template.core.data.repository.UserPreferencesRepository
import com.example.template.core.data.util.NetworkMonitor
import com.example.template.core.testing.data.PostsTestData
import com.example.template.core.testing.repository.TestNetworkMonitor
import com.example.template.core.testing.repository.TestPostsRepository
import com.example.template.core.testing.repository.TestUserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** Replaces the real data layer with deterministic fakes in instrumented tests. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DataModule::class])
object TestDataModule {

    @Provides
    @Singleton
    fun providesPostsRepository(): PostsRepository =
        TestPostsRepository().apply { postsOnRefresh = PostsTestData.posts }

    @Provides
    @Singleton
    fun providesUserPreferencesRepository(): UserPreferencesRepository = TestUserPreferencesRepository()

    @Provides
    @Singleton
    fun providesNetworkMonitor(): NetworkMonitor = TestNetworkMonitor(online = true)
}
