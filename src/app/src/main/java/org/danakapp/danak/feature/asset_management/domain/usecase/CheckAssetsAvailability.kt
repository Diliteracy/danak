package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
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
     *
     * @return A State object representing the result of the operation.
     */
    operator fun invoke(): State {
        try {
            // if dev variant is currently being used then assume all assets are already available.
            if (assetManagementRepository.getAvailableAssetsDeliveryTypes()
                    .contains(AssetsDeliveryType.DEV)
            )
                return State.AssetsAvailable

            return if (assetManagementRepository.areAssetsReady()) {
                State.AssetsAvailable
            } else {
                State.AssetsUnavailable
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        object AssetsAvailable : State()
        object AssetsUnavailable : State()
        data class Error(val errorMessage: String?) : State()
    }
}