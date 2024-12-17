package org.danakapp.danak.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.danakapp.danak.di.qualifiers.OfflineInstallation
import org.danakapp.danak.di.qualifiers.OnlineInstallation
import org.danakapp.danak.feature.about_us.data.repository.LocalAboutUsRepository
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import org.danakapp.danak.feature.asset_management.data.repository.DeviceStorageAssetDeliveryRepository
import org.danakapp.danak.feature.asset_management.data.repository.Http2AssetDeliveryRepository
import org.danakapp.danak.feature.asset_management.data.repository.LocalAssetManagementRepository
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import org.danakapp.danak.feature.battery.data.repository.LocalBatteryRepository
import org.danakapp.danak.feature.battery.domain.repository.BatteryRepository
import org.danakapp.danak.feature.explore.data.repository.LocalExploreRepository
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import org.danakapp.danak.feature.library.data.repository.LocalLibraryRepository
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
import org.danakapp.danak.feature.list_management.data.repository.LocalListRepository
import org.danakapp.danak.feature.list_management.data.repository.LocalUnitListRepository
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import org.danakapp.danak.feature.media_management.data.repository.LocalMediaManagerRepository
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import org.danakapp.danak.feature.night.data.repository.LocalNightRepository
import org.danakapp.danak.feature.night.domain.repository.NightRepository
import org.danakapp.danak.feature.play_zone.data.repository.LocalPlayZoneRepository
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import org.danakapp.danak.feature.settings.data.repository.LocalAssetsRepository
import org.danakapp.danak.feature.settings.data.repository.LocalUserListRepository
import org.danakapp.danak.feature.settings.domain.repository.AssetsRepository
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import org.danakapp.danak.feature.startup.data.repository.RemoteInAppUpdateRepository
import org.danakapp.danak.feature.startup.data.repository.RemoteProgressMonitoringRepository
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import org.danakapp.danak.feature.study.data.repository.LocalStudyRepository
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import org.danakapp.danak.feature.unit.data.repository.LocalUnitRepository
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import org.danakapp.danak.feature.user_management.data.repository.LocalDeviceDataRepository
import org.danakapp.danak.feature.user_management.data.repository.LocalUserRepository
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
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
    abstract fun bindStartupUserRepository(
        localUserRepository: org.danakapp.danak.feature.startup.data.repository.LocalUserRepository
    ): org.danakapp.danak.feature.startup.domain.repository.UserRepository

    @Binds
    @Singleton
    abstract fun bindStudyRepository(
        localStudyRepository: LocalStudyRepository
    ): StudyRepository

    @Binds
    @Singleton
    abstract fun bindStartupStudyRepository(
        localStudyRepository: org.danakapp.danak.feature.startup.data.repository.LocalStudyRepository
    ): org.danakapp.danak.feature.startup.domain.repository.StudyRepository

    @Binds
    @Singleton
    abstract fun bindUnitRepository(
        localUnitRepository: LocalUnitRepository
    ): UnitRepository

    @Binds
    @Singleton
    abstract fun bindSettingsUnitRepository(
        localUnitRepository: org.danakapp.danak.feature.settings.data.repository.LocalUnitRepository
    ): org.danakapp.danak.feature.settings.domain.repository.UnitRepository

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
    abstract fun bindStartupNightRepository(
        localNightRepository: org.danakapp.danak.feature.startup.data.repository.LocalNightRepository
    ): org.danakapp.danak.feature.startup.domain.repository.NightRepository

    @Binds
    @Singleton
    abstract fun bindBatteryRepository(
        localBatteryRepository: LocalBatteryRepository
    ): BatteryRepository

    @Binds
    @Singleton
    abstract fun bindUserListRepository(
        localUserListRepository: LocalUserListRepository
    ): UserListRepository

    @Binds
    @Singleton
    abstract fun bindExploreRepository(
        localExploreRepository: LocalExploreRepository
    ): ExploreRepository

    @Binds
    @Singleton
    abstract fun bindAssetManagementRepository(
        localAssetManagementRepository: LocalAssetManagementRepository
    ): AssetManagementRepository

    @Binds
    @Singleton
    abstract fun bindStartupAssetManagementRepository(
        localAssetManagementRepository: org.danakapp.danak.feature.startup.data.repository.LocalAssetManagementRepository
    ): org.danakapp.danak.feature.startup.domain.repository.AssetManagementRepository

    @Binds
    @Singleton
    @OfflineInstallation
    abstract fun bindOfflineAssetDeliveryRepository(
        deviceStorageAssetDeliveryRepository: DeviceStorageAssetDeliveryRepository
    ): AssetDeliveryRepository

    @Binds
    @Singleton
    @OnlineInstallation
    abstract fun bindOnlineAssetDeliveryRepository(
        http2AssetDeliveryRepository: Http2AssetDeliveryRepository
    ): AssetDeliveryRepository

    @Binds
    @Singleton
    abstract fun bindUnitListRepository(
        localUnitListRepository: LocalUnitListRepository
    ): UnitListRepository

    @Binds
    @Singleton
    abstract fun bindStartupUnitListRepository(
        localUnitListRepository: org.danakapp.danak.feature.startup.data.repository.LocalUnitListRepository
    ): org.danakapp.danak.feature.startup.domain.repository.UnitListRepository

    @Binds
    @Singleton
    abstract fun bindProgressMonitoringRepository(
        remoteProgressMonitoringRepository: RemoteProgressMonitoringRepository
    ): ProgressMonitoringRepository

    @Binds
    @Singleton
    abstract fun bindStartUpInAppUpdateRepository(
        remoteInAppUpdateRepository: RemoteInAppUpdateRepository
    ): InAppUpdateRepository

    @Binds
    @Singleton
    abstract fun bindInAppUpdateRepository(
        remoteInAppUpdateRepository: org.danakapp.danak.feature.in_app_update.data.repository.RemoteInAppUpdateRepository
    ): org.danakapp.danak.feature.in_app_update.domain.repository.InAppUpdateRepository

    @Binds
    @Singleton
    abstract fun bindDeviceDataRepository(
        localDeviceDataRepository: LocalDeviceDataRepository
    ): DeviceDataRepository

    @Binds
    @Singleton
    abstract fun bindAssetsRepository(
        localAssetsRepository: LocalAssetsRepository
    ): AssetsRepository

    @Binds
    @Singleton
    abstract fun bindTelemetryDeviceDataRepository(
        localDeviceDataRepository: org.danakapp.danak.feature.telemetry.data.repository.LocalDeviceDataRepository
    ): org.danakapp.danak.feature.telemetry.domain.repository.DeviceDataRepository

    @Binds
    @Singleton
    abstract fun bindMediaManager(
        mediaManagerRepository: LocalMediaManagerRepository
    ): MediaManagerRepository

    @Binds
    @Singleton
    abstract fun bindAboutUsRepository(
        localAboutUsRepository: LocalAboutUsRepository
    ): AboutUsRepository

    @Binds
    @Singleton
    abstract fun bindStartUpAboutUsRepository(
        localAboutUsRepository: org.danakapp.danak.feature.startup.data.repository.LocalAboutUsRepository
    ): org.danakapp.danak.feature.startup.domain.repository.AboutUsRepository

    @Binds
    @Singleton
    abstract fun bindSettingsDeviceDataRepository(
        localDeviceDataRepository: org.danakapp.danak.feature.settings.data.repository.LocalDeviceDataRepository
    ): org.danakapp.danak.feature.settings.domain.repository.DeviceDataRepository
}