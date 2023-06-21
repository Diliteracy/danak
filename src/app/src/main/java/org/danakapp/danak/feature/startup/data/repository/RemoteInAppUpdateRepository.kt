package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.cache.AppVersionExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.startup.data.data_source.remote.AppVersionApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.toAppVersion
import org.danakapp.danak.feature.startup.domain.model.AppVersion
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import javax.inject.Inject

class RemoteInAppUpdateRepository @Inject constructor(
    @Api private val appVersionApiService: AppVersionApiService,
    private val appVersionExtraDataManager: AppVersionExtraDataManager
) : InAppUpdateRepository {
    override suspend fun retrieveLastAvailableAppVersion(): AppVersion {
        val authenticationToken = appVersionApiService.authenticate(
            CredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        )

        return appVersionApiService.getLastAvailableAppVersion(
            "Bearer ${authenticationToken.token}"
        ).toAppVersion()
    }

    override fun getAvailableUpdateVersionCode(): Int? {
        val updateVersionCode = appVersionExtraDataManager.availableUpdateVersionCode
        return if (updateVersionCode == -1) null else updateVersionCode
    }

    override fun setAvailableUpdateVersion(version: AppVersion) {
        appVersionExtraDataManager.setAvailableUpdateVersion(
            version.versionCode,
            version.VersionName
        )
    }

    override fun getAskToUpdateReminderDay(): Long? {
        val reminderDay = appVersionExtraDataManager.askToUpdateReminder
        return if (reminderDay == -1L) null else reminderDay
    }
}