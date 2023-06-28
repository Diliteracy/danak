package org.danakapp.danak.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.core.asset.legacy.dbstorage.AssetService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AssetModule {
    @Provides
    @Singleton
    fun provideLegacyAssetService(@ApplicationContext context: Context) =
        AssetService(context)
}