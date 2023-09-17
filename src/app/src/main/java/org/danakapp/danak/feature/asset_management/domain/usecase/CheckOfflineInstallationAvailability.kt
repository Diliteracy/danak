package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

/**
 * This class is responsible for checking the availability of offline installation.
 * @param logger An instance of Logger used for logging errors.
 * @param assetManagementRepository An instance of AssetManagementRepository used for managing assets.
 */
class CheckOfflineInstallationAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
    /**
     * Checks the availability of offline installation.
     * @return A State object indicating the availability of offline installation.
     * If offline installation is available, the State object will be of type OfflineInstallationAvailable.
     * If offline installation is not available, the State object will be of type OfflineInstallationUnAvailable.
     * If an error occurs during the check, the State object will be of type CheckingFailed and will contain the error.
     */
    operator fun invoke(): State {
        return try {
            val isOfflineInstallationAvailable =
                assetManagementRepository.getAvailableAssetsDeliveryTypes()
                    .contains(AssetsDeliveryType.DEVICE_STORAGE)
            if (isOfflineInstallationAvailable) {
                State.OfflineInstallationAvailable
            } else {
                State.OfflineInstallationUnAvailable
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.CheckingFailed(e)
        }
    }

    sealed class State {
        object OfflineInstallationAvailable : State()
        object OfflineInstallationUnAvailable : State()
        data class CheckingFailed(val error: Throwable) : State()
    }
}