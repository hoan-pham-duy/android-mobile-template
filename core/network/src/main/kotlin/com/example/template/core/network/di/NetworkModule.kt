package com.example.template.core.network.di

import android.content.Context
import android.os.Build
import com.example.template.core.common.AppConfig
import com.example.template.core.network.PostsApi
import com.example.template.core.network.interceptor.NetworkMetricsInterceptor
import com.example.template.core.network.interceptor.RequestIdInterceptor
import com.example.template.core.network.interceptor.UserAgentInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TIMEOUT_SECONDS = 30L
    private const val CACHE_SIZE_BYTES = 10L * 1024 * 1024

    @Provides
    @Singleton
    fun providesJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun providesOkHttpClient(@ApplicationContext context: Context, config: AppConfig): OkHttpClient {
        val logging = HttpLoggingInterceptor { message -> Timber.tag("OkHttp").d(message) }.apply {
            level = if (config.isDebug) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
            redactHeader("Cookie")
        }
        val userAgent = "AndroidTemplate/${config.versionName} " +
            "(Android ${Build.VERSION.RELEASE}; build ${config.versionCode}; ${config.flavor})"

        return OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .cache(Cache(File(context.cacheDir, "http_cache"), CACHE_SIZE_BYTES))
            .addInterceptor(RequestIdInterceptor())
            .addInterceptor(UserAgentInterceptor(userAgent))
            .addInterceptor(NetworkMetricsInterceptor())
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    fun providesRetrofit(okHttpClient: OkHttpClient, json: Json, config: AppConfig): Retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun providesPostsApi(retrofit: Retrofit): PostsApi = retrofit.create(PostsApi::class.java)
}
