package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class CheckOfflineInstallationAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(
                assetManagementRepository.getAvailableAssetsDeliveryTypes()
                    .contains(AssetsDeliveryType.DEVICE_STORAGE)
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_offline_installation_availability))
        }
    }
}