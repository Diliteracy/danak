package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class CheckOfflineInstallationAvailability @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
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