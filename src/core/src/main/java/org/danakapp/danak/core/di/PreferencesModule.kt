package org.danakapp.danak.core.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.core.cache.AppVersionExtraDataManager
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.core.cache.PlayZoneMediaManager
import org.danakapp.danak.core.cache.PreferencesManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object PreferencesModule {
    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        PreferencesManager.createInstance(context)
        return PreferencesManager.getInstance()
    }

    @Provides
    @Singleton
    fun providePlayZoneMediaManager(preferencesManager: PreferencesManager): PlayZoneMediaManager {
        return preferencesManager.playZoneMediaManager
    }

    @Provides
    @Singleton
    fun provideUnitExtraDataManager(preferencesManager: PreferencesManager): UnitExtraDataManager {
        return preferencesManager.unitExtraDataManager
    }

    @Provides
    @Singleton
    fun provideAssetsExtraDataManager(preferencesManager: PreferencesManager): AssetsExtraDataManager {
        return preferencesManager.assetsExtraDataManager
    }

    @Provides
    @Singleton
    fun provideAppVersionExtraDataManager(preferencesManager: PreferencesManager): AppVersionExtraDataManager {
        return preferencesManager.appVersionExtraDataManager
    }

    @Provides
    @Singleton
    fun provideDeviceExtraDataManager(preferencesManager: PreferencesManager): DeviceExtraDataManager {
        return preferencesManager.deviceExtraDataManager
    }
}