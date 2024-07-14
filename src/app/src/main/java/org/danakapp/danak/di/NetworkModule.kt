package org.danakapp.danak.di

import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.logging.HttpLoggingInterceptor
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.logger.ErrorLoggingInterceptor
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.feature.asset_management.data.data_source.remote.AssetApiService
import org.danakapp.danak.feature.settings.data.data_source.remote.ReportProgressApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.AppVersionApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.ProgressMonitoringApiService
import org.danakapp.danak.feature.user_management.data.data_source.RecoveryUserService
import org.danakapp.danak.feature.user_management.data.data_source.RegisterDeviceService
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Singleton
    @Provides
    @Api
    fun provideRetrofit(@Api client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.API_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()
    }

    @Singleton
    @Provides
    @Api
    fun provideOkHttpClient(): OkHttpClient {
        val httpClient = OkHttpClient.Builder()
        if (org.danakapp.core.BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BASIC
            httpClient.addInterceptor(logging)
        }
        httpClient.addInterceptor(ErrorLoggingInterceptor())
        return httpClient.build()
    }

    @Singleton
    @Provides
    @Api
    fun provideReportProgressApiService(@Api retrofit: Retrofit): ReportProgressApiService {
        return retrofit.create(ReportProgressApiService::class.java)
    }

    @Singleton
    @Provides
    @Api
    fun provideProgressMonitoringApiService(@Api retrofit: Retrofit): ProgressMonitoringApiService {
        return retrofit.create(ProgressMonitoringApiService::class.java)
    }

    @Singleton
    @Provides
    @Api
    fun provideAssetApiService(@Api retrofit: Retrofit): AssetApiService {
        return retrofit.create(AssetApiService::class.java)
    }

    @Singleton
    @Provides
    @Api
    fun provideAppVersionApiService(@Api retrofit: Retrofit): AppVersionApiService {
        return retrofit.create(AppVersionApiService::class.java)
    }

    @Singleton
    @Provides
    @Api
    fun provideRegisterDeviceService(@Api retrofit: Retrofit): RegisterDeviceService {
        return retrofit.create(RegisterDeviceService::class.java)
    }

    @Singleton
    @Provides
    @Api
    fun provideRecoveryUserService(@Api retrofit: Retrofit): RecoveryUserService {
        return retrofit.create(RecoveryUserService::class.java)
    }

    @Singleton
    @Provides
    @Download
    fun provideDownloadRetrofit(@Download client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.DOWNLOAD_BASE_URL)
            .client(client)
            .build()
    }

    @Singleton
    @Provides
    @Download
    fun provideDownloadOkHttpClient(): OkHttpClient {
        val httpClient = OkHttpClient.Builder()
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BASIC
            httpClient.addInterceptor(logging)
        }
        httpClient.addInterceptor(ErrorLoggingInterceptor())
        httpClient.protocols(listOf(Protocol.HTTP_1_1, Protocol.HTTP_2))
        httpClient.dispatcher(Dispatcher().apply { maxRequests = 100 })
        httpClient
            .writeTimeout(0, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
        return httpClient.build()
    }

    @Singleton
    @Provides
    @Download
    fun provideDownloadService(@Download retrofit: Retrofit): DownloadService {
        return retrofit.create(DownloadService::class.java)
    }
}