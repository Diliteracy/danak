package org.keepchildreninschool.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class CheckOfflineInstallationAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(assetManagementRepository.isOfflineInstallationAvailable())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_offline_installation_availability))
        }
    }
}