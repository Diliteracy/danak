package org.keepchildreninschool.danak.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.keepchildreninschool.danak.feature.about_us.data.repository.LocalAboutUsRepository
import org.keepchildreninschool.danak.feature.about_us.domain.repository.AboutUsRepository
import org.keepchildreninschool.danak.feature.asset_management.data.repository.DropboxAssetManagementRepository
import org.keepchildreninschool.danak.feature.asset_management.data.repository.LocalUnitListRepository
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.AssetManagementRepository
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.UnitListRepository
import org.keepchildreninschool.danak.feature.battery.data.repository.LocalBatteryRepository
import org.keepchildreninschool.danak.feature.battery.domain.repository.BatteryRepository
import org.keepchildreninschool.danak.feature.explore.data.repository.LocalExploreRepository
import org.keepchildreninschool.danak.feature.explore.domain.repository.ExploreRepository
import org.keepchildreninschool.danak.feature.library.data.repository.LocalLibraryRepository
import org.keepchildreninschool.danak.feature.library.domain.repository.LibraryRepository
import org.keepchildreninschool.danak.feature.list_management.data.repository.LocalListRepository
import org.keepchildreninschool.danak.feature.list_management.domain.repository.ListRepository
import org.keepchildreninschool.danak.feature.night.data.repository.LocalNightRepository
import org.keepchildreninschool.danak.feature.night.domain.repository.NightRepository
import org.keepchildreninschool.danak.feature.play_zone.data.repository.LocalPlayZoneRepository
import org.keepchildreninschool.danak.feature.play_zone.domain.repository.PlayZoneRepository
import org.keepchildreninschool.danak.feature.settings.data.repository.LocalSettingsRepository
import org.keepchildreninschool.danak.feature.settings.domain.repository.SettingsRepository
import org.keepchildreninschool.danak.feature.study.data.repository.LocalStudyRepository
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import org.keepchildreninschool.danak.feature.unit.data.repository.LocalUnitRepository
import org.keepchildreninschool.danak.feature.unit.domain.repository.UnitRepository
import org.keepchildreninschool.danak.feature.user_management.data.repository.LocalUserRepository
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindListRepository(
        localListRepository: LocalListRepository
    ): ListRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        localUserRepository: LocalUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindStudyRepository(
        localStudyRepository: LocalStudyRepository
    ): StudyRepository

    @Binds
    @Singleton
    abstract fun bindUnitRepository(
        localUnitRepository: LocalUnitRepository
    ): UnitRepository

    @Binds
    @Singleton
    abstract fun bindPlayZoneRepository(
        localPlayZoneRepository: LocalPlayZoneRepository
    ): PlayZoneRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(
        localLibraryRepository: LocalLibraryRepository
    ): LibraryRepository

    @Binds
    @Singleton
    abstract fun bindNightRepository(
        localNightRepository: LocalNightRepository
    ): NightRepository

    @Binds
    @Singleton
    abstract fun bindBatteryRepository(
        localBatteryRepository: LocalBatteryRepository
    ): BatteryRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        localSettingsRepository: LocalSettingsRepository
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindExploreRepository(
        localExploreRepository: LocalExploreRepository
    ): ExploreRepository

    @Binds
    @Singleton
    abstract fun bindAboutUsRepository(
        localAboutUsRepository: LocalAboutUsRepository
    ): AboutUsRepository

    @Binds
    @Singleton
    abstract fun bindAssetManagementRepository(
        dropboxAssetManagementRepository: DropboxAssetManagementRepository
    ): AssetManagementRepository

    @Binds
    @Singleton
    abstract fun bindUnitListRepository(
        localUnitListRepository: LocalUnitListRepository
    ): UnitListRepository
}