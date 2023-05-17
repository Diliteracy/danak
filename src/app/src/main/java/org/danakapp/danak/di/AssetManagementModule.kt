package org.danakapp.danak.di

import android.content.Context
import android.os.Looper
import androidx.core.os.HandlerCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.database.ApplicationDatabase
import org.danakapp.danak.core.download.AssetManager
import org.danakapp.danak.core.unit.UnitManager
import java.io.File
import java.util.concurrent.Executors
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AssetManagementModule {
    @Provides
    @Singleton
    fun provideAssetManager(@ApplicationContext context: Context) = AssetManager(
        context,
        HandlerCompat.createAsync(Looper.getMainLooper()),
        Executors.newFixedThreadPool(32),
        BuildConfig.ASSETS_SERVER,
        BuildConfig.VERSION_CODE,
        BuildConfig.ASSETS_TYPE
    )

    @Provides
    @Singleton
    fun provideUnitManager(@ApplicationContext context: Context, database: ApplicationDatabase) =
        UnitManager(
            database = database,
            masterlistsDirectory = File(context.filesDir, "assets/masterlists")
        )
}