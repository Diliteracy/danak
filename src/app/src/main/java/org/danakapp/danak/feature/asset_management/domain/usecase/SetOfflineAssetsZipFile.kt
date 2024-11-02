package org.danakapp.danak.feature.asset_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import java.net.URI
import javax.inject.Inject

/**
 * This class is responsible for setting the offline assets zip file to be used later
 * for offline assets installation.
 * @param logger An instance of Logger used for logging errors.
 * @param assetManagementRepository An instance of AssetManagementRepository used for managing assets.
 */
class SetOfflineAssetsZipFile @Inject constructor(
    private val logger: Logger,
    private val assetManagementRepository: AssetManagementRepository
) {
    /**
     * Sets assets zip file for offline assets installation.
     *
     * @param zipFileURI The URI of the zip file.
     * @return A State object indicating result of operation.
     */
    operator fun invoke(zipFileURI: URI) = flow {
        try {
            emit(State.Loading)
            val isChecksumMatch =
                assetManagementRepository.isOfflineAssetsZipFileChecksumMatch(zipFileURI)
            if (isChecksumMatch) {
                assetManagementRepository.setOfflineAssetsZipFile(zipFileURI)
                emit(State.ZipFileSetSuccessfully)
            } else {
                emit(State.ZipFileChecksumMismatched)
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.Failed(e))
        }
    }

    sealed class State {
        object Loading : State()
        object ZipFileSetSuccessfully : State()
        object ZipFileChecksumMismatched : State()
        data class Failed(val throwable: Throwable) : State()
    }
}