package org.keepchildreninschool.core.di

import android.app.Activity
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.components.SingletonComponent
import org.keepchildreninschool.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.core.cache.PreferencesManager
import org.keepchildreninschool.core.cache.UnitExtraDataManager
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class PreferencesModule {
    @Provides
    @Singleton
    fun providePreferencesManager(@ActivityContext activity: Activity): PreferencesManager {
        PreferencesManager.createInstance(activity)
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