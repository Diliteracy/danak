package org.onebillion.onecourse.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.onebillion.onecourse.feature.about_us.data.repository.LocalAboutUsRepository
import org.onebillion.onecourse.feature.about_us.domain.repository.AboutUsRepository
import org.onebillion.onecourse.feature.asset_management.data.repository.DropboxAssetManagementRepository
import org.onebillion.onecourse.feature.asset_management.data.repository.LocalUnitListRepository
import org.onebillion.onecourse.feature.asset_management.domain.repository.AssetManagementRepository
import org.onebillion.onecourse.feature.asset_management.domain.repository.UnitListRepository
import org.onebillion.onecourse.feature.battery.data.repository.LocalBatteryRepository
import org.onebillion.onecourse.feature.battery.domain.repository.BatteryRepository
import org.onebillion.onecourse.feature.explore.data.repository.LocalExploreRepository
import org.onebillion.onecourse.feature.explore.domain.repository.ExploreRepository
import org.onebillion.onecourse.feature.library.data.repository.LocalLibraryRepository
import org.onebillion.onecourse.feature.library.domain.repository.LibraryRepository
import org.onebillion.onecourse.feature.list_management.data.repository.LocalListRepository
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import org.onebillion.onecourse.feature.night.data.repository.LocalNightRepository
import org.onebillion.onecourse.feature.night.domain.repository.NightRepository
import org.onebillion.onecourse.feature.play_zone.data.repository.LocalPlayZoneRepository
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import org.onebillion.onecourse.feature.settings.data.repository.LocalSettingsRepository
import org.onebillion.onecourse.feature.settings.domain.repository.SettingsRepository
import org.onebillion.onecourse.feature.study.data.repository.LocalStudyRepository
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import org.onebillion.onecourse.feature.unit.data.repository.LocalUnitRepository
import org.onebillion.onecourse.feature.unit.domain.repository.UnitRepository
import org.onebillion.onecourse.feature.user_management.data.repository.LocalUserRepository
import org.onebillion.onecourse.feature.user_management.domain.repository.UserRepository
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