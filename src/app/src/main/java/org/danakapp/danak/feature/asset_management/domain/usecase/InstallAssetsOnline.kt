package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.mapLatest
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.di.qualifiers.OnlineInstallation
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import javax.inject.Inject

/**
 * This class is responsible for installing assets online.
 * @param logger An instance of Logger used for logging errors.
 * @param assetDeliveryRepository An instance of AssetDeliveryRepository used for delivering assets.
 */
class InstallAssetsOnline @Inject constructor(
    private val logger: Logger,
    @OnlineInstallation private val assetDeliveryRepository: AssetDeliveryRepository
) {
    /**
     * Invokes the installation of assets online.
     * @return A ChannelFlow of State objects representing the progress of the installation.
     * The State object can be of type Preparing, Installing, Completed or Failed.
     * Preparing indicates that the installation is being prepared.
     * Installing indicates that the installation is in progress and includes the number of installed assets and total assets to be installed.
     * Completed indicates that the installation has completed successfully.
     * Failed indicates that the installation has failed and includes the error.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke() = channelFlow {
        try {
            send(State.Preparing)
            val assetsInfo = assetDeliveryRepository.retrieveAssetsInfo()
            assetDeliveryRepository.deleteAssets(assetsInfo.unneededAssets)
            assetDeliveryRepository.installAssets(assetsInfo.neededAssets)
                .mapLatest {
                    when (it) {
                        is AssetsInstallationState.Installing -> {
                            State.Installing(it.installedAssetsSize, it.totalAssetsSize)
                        }
                        AssetsInstallationState.Completed -> {
                            State.Completed
                        }
                        is AssetsInstallationState.Failed -> {
                            State.Failed(it.throwable)
                        }
                    }
                }
                .collectLatest {
                    send(it)
                }
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            send(State.Failed(e))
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
        data class Installing(val installedAssetsSize: Long, val totalAssetsSize: Long) : State()
        object Completed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}