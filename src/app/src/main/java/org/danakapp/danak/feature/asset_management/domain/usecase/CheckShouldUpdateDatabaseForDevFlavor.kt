package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import org.danakapp.danak.feature.asset_management.domain.repository.UnitListRepository
import javax.inject.Inject

class CheckShouldUpdateDatabaseForDevFlavor @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository,
    private val unitListRepository: UnitListRepository
) {
    operator fun invoke(): Resource<Boolean> {
        try {
            return Resource.Success(
                assetManagementRepository.getAvailableAssetsDeliveryTypes()
                    .contains(AssetsDeliveryType.DEV) && unitListRepository.shouldUpdateDatabaseInDevFlavor()
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_should_update_database_for_dev_flavor))
        }
    }
}