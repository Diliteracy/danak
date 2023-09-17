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

/**
 * This class represents a repository for managing remote in-app updates.
 *
 * It implements the [InAppUpdateRepository] interface and provides methods for retrieving and managing app versions.
 *
 * @param appVersionApiService The API service for retrieving app versions.
 * @param appVersionExtraDataManager The data manager for app version extras.
 * @see InAppUpdateRepository
 */
class RemoteInAppUpdateRepository @Inject constructor(
    @Api private val appVersionApiService: AppVersionApiService,
    private val appVersionExtraDataManager: AppVersionExtraDataManager
) : InAppUpdateRepository {

    /**
     * Retrieves the last available app version from the remote API.
     *
     * This method authenticates with the API service using the provided credentials.
     * It then retrieves the last available app version and converts it to an [AppVersion] object.
     *
     * @return The last available [AppVersion].
     * @see AppVersionApiService
     * @see AppVersion
     */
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

    /**
     * Retrieves the available update version code.
     *
     * This method retrieves the available update version code from the [AppVersionExtraDataManager].
     * If the version code is -1, it returns null.
     *
     * @return The available update version code, or null if not available.
     * @see AppVersionExtraDataManager
     */
    override fun getAvailableUpdateVersionCode(): Int? {
        val updateVersionCode = appVersionExtraDataManager.availableUpdateVersionCode
        return if (updateVersionCode == -1) null else updateVersionCode
    }

    /**
     * Sets the available update version.
     *
     * This method sets the available update version in the [AppVersionExtraDataManager].
     *
     * @param version The [AppVersion] representing the available update version.
     * @see AppVersionExtraDataManager
     * @see AppVersion
     */
    override fun setAvailableUpdateVersion(version: AppVersion) {
        appVersionExtraDataManager.setAvailableUpdateVersion(
            version.versionCode,
            version.VersionName
        )
    }

    /**
     * Retrieves the ask to update reminder day.
     *
     * This method retrieves the ask to update reminder day from the [AppVersionExtraDataManager].
     * If the reminder day is -1, it returns null.
     *
     * @return The ask to update reminder day, or null if not set.
     * @see AppVersionExtraDataManager
     */
    override fun getAskToUpdateReminderDay(): Long? {
        val reminderDay = appVersionExtraDataManager.askToUpdateReminder
        return if (reminderDay == -1L) null else reminderDay
    }
}