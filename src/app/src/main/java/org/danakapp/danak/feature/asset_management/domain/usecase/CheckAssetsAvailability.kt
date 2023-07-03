package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

/**
 * This class is responsible for checking the availability of assets.
 * @param logger An instance of Logger used for logging errors.
 * @param assetManagementRepository An instance of AssetManagementRepository used for managing assets.
 */
class CheckAssetsAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {

    /**
     * Checks the availability of assets.
     * @return A Resource object containing a boolean indicating whether the assets are available or not.
     * If the assets are available, the Resource object will be of type Success and will contain true.
     * If the assets are not available, the Resource object will be of type Success and will contain false.
     * If an error occurs during the check, the Resource object will be of type Error and will contain an error message.
     */
    operator fun invoke(): Resource<Boolean> {
        try {
            // if dev variant is currently being used then assume all assets are already available.
            if (assetManagementRepository.getAvailableAssetsDeliveryTypes()
                    .contains(AssetsDeliveryType.DEV)
            )
                return Resource.Success(true)

            return Resource.Success(assetManagementRepository.areAssetsReady())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_assets_availability))
        }
    }
}