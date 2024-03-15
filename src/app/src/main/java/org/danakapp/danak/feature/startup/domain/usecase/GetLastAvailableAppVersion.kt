package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import javax.inject.Inject

/**
 * This class represents a use case for retrieving the last available app version from the in-app update repository and setting it as the available update version.
 *
 * It implements the [State] interface and provides a method for invoking the use case.
 *
 * @param logger The logger for reporting errors.
 * @param inAppUpdateRepository The repository for retrieving and setting the available update version.
 * @see State
 */
class GetLastAvailableAppVersion @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {

    /**
     * Invokes the use case to retrieve the last available app version and set it as the available update version.
     *
     * This method calls the [InAppUpdateRepository.retrieveLastAvailableAppVersion] method to retrieve the last available app version.
     * It then calls the [InAppUpdateRepository.setAvailableUpdateVersion] method to set the retrieved version as the available update version.
     *
     * @return The state of the invocation.
     * @throws CancellationException if the invocation is cancelled.
     * @see InAppUpdateRepository
     * @see State
     */
    suspend operator fun invoke(): State {
        return try {
            val lastAvailableAppVersion = inAppUpdateRepository.retrieveLastAvailableAppVersion()
            inAppUpdateRepository.setAvailableUpdateVersion(lastAvailableAppVersion)
            return State.Success(lastAvailableAppVersion.versionCode)
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e)
        }
    }

    sealed class State {
        data class Success(val lastAvailableAppVersionCode: Int) : State()
        data class Error(val error: Throwable) : State()
    }
}