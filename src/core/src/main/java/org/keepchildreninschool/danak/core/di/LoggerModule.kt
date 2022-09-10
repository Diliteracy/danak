package org.keepchildreninschool.danak.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.keepchildreninschool.danak.core.logger.AppMetricaLogger
import org.keepchildreninschool.danak.core.logger.Logger
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggerModule {
    @Binds
    @Singleton
    abstract fun bindLogger(
        appMetricaLogger: AppMetricaLogger
    ): Logger
}