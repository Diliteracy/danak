package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onCompletion
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.di.qualifiers.OfflineInstallation
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import javax.inject.Inject

class InstallAssetsOffline @Inject constructor(
    private val logger: Logger,
    @OfflineInstallation private val assetDeliveryRepository: AssetDeliveryRepository
) {
    operator fun invoke() = channelFlow {
        try {
            send(State.Preparing)
            val assetsInfo = assetDeliveryRepository.retrieveAssetsInfo()
            assetDeliveryRepository.deleteUnneededAssets(assetsInfo.filter { it.shouldDelete })
            assetDeliveryRepository.installNeededAssets(assetsInfo.filter { !it.shouldDelete })
                .onCompletion {
                    if (it == null) {
                        send(State.Completed)
                    } else {
                        throw it
                    }
                }
                .collectLatest {
                    send(State.Installing(it.percentage))
                }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            send(State.Failed(e))
        }
    }

    sealed class State {
        object Preparing : State()
        data class Installing(val progressPercentage: Float) : State()
        object Completed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}