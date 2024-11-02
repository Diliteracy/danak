package org.danakapp.danak.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.core.database.ApplicationDatabase
import org.danakapp.danak.core.database.dao.*

@InstallIn(SingletonComponent::class)
@Module
object DatabaseModule {
    @Provides
    fun provideApplicationDatabase(
        @ApplicationContext context: Context
    ): ApplicationDatabase {
        return Room.databaseBuilder(
            context,
            ApplicationDatabase::class.java, ApplicationDatabase.DB_NAME
        )
            .addMigrations(
                ApplicationDatabase.MIGRATION_1_2,
                ApplicationDatabase.MIGRATION_2_3,
                ApplicationDatabase.MIGRATION_3_4,
                ApplicationDatabase.MIGRATION_4_5,
                ApplicationDatabase.MIGRATION_5_6,
                ApplicationDatabase.MIGRATION_6_7,
                ApplicationDatabase.MIGRATION_7_8,
                ApplicationDatabase.MIGRATION_8_9,
                ApplicationDatabase.MIGRATION_9_10
            )
            .build()
    }

    @Provides
    fun provideListDao(applicationDatabase: ApplicationDatabase): ListDAO {
        return applicationDatabase.listDAO()
    }

    @Provides
    fun provideUnitDao(applicationDatabase: ApplicationDatabase): UnitDAO {
        return applicationDatabase.unitDAO()
    }

    @Provides
    fun provideUnitListDao(applicationDatabase: ApplicationDatabase): UnitListDAO {
        return applicationDatabase.unitListDAO()
    }

    @Provides
    fun provideUserDao(applicationDatabase: ApplicationDatabase): UserDAO {
        return applicationDatabase.userDAO()
    }

    @Provides
    fun provideUserActivityDao(applicationDatabase: ApplicationDatabase): UserActivityDAO {
        return applicationDatabase.userActivityDAO()
    }

    @Provides
    fun provideRemedialUnitDao(applicationDatabase: ApplicationDatabase): RemedialUnitDAO {
        return applicationDatabase.remedialUnitDAO()
    }

    @Provides
    fun provideDiagnosticsActivityDao(applicationDatabase: ApplicationDatabase): DiagnosticsActivityDAO {
        return applicationDatabase.diagnosticsActivityDAO()
    }
}