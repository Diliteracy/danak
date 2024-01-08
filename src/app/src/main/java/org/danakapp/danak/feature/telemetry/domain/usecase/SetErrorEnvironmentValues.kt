package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import javax.inject.Inject

/**
 * The SetErrorEnvironmentValues class is responsible for setting error environment values.
 *
 */
class SetErrorEnvironmentValues @Inject constructor(
    private val logger: Logger
) {

    /**
     * This function is invoked to set error environment values.
     *
     * @param environmentValues A HashMap containing the environment values to be set.
     *
     */
    operator fun invoke(environmentValues: HashMap<String, String>): State {
        return try {
            environmentValues.map {
                logger.putErrorEnvironmentValue(it.key, it.value)
            }
            State.Succeed
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}