package org.keepchildreninschool.danak.core.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.danak.core.cache.PreferencesManager
import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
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
}