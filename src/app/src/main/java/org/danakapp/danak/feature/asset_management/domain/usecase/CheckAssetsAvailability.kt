package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class CheckAssetsAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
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