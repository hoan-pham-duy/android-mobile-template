package com.example.template.core.database.di

import android.content.Context
import androidx.room.Room
import com.example.template.core.database.TemplateDatabase
import com.example.template.core.database.dao.PostDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): TemplateDatabase =
        Room.databaseBuilder(context, TemplateDatabase::class.java, TemplateDatabase.NAME)
            .build()

    @Provides
    fun providesPostDao(database: TemplateDatabase): PostDao = database.postDao()
}
