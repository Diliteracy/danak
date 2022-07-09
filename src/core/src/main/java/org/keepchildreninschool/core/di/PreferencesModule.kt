package org.keepchildreninschool.core.di

import android.app.Activity
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityScoped
import dagger.hilt.components.SingletonComponent
import org.keepchildreninschool.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.core.cache.PreferencesManager
import org.keepchildreninschool.core.cache.UnitExtraDataManager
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