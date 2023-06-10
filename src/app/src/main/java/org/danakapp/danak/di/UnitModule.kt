package org.danakapp.danak.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.core.database.ApplicationDatabase
import org.danakapp.danak.core.unit.UnitManager
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UnitModule {
    @Provides
    @Singleton
    fun provideUnitManager(@ApplicationContext context: Context, database: ApplicationDatabase) =
        UnitManager(
            database = database,
            masterlistsDirectory = File(context.filesDir, "assets/masterlists")
        )
}