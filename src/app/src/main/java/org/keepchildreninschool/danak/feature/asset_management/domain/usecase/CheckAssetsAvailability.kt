package org.keepchildreninschool.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class CheckAssetsAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke(): Resource<Boolean> {
        try {
            // if dev variant is currently being used then assume all assets are already available.
            if (assetManagementRepository.getAssetsDeliveryType() == AssetsDeliveryType.DEV)
                return Resource.Success(true)

            return Resource.Success(assetManagementRepository.isAssetsAvailableOnDevice())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_assets_availability))
        }
    }
}